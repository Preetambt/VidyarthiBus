package com.vidyarthi.bus.data

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

interface BusRepository {
    suspend fun ensureAnonymousUser()
    suspend fun routes(): List<Route>
    fun observeCrowd(route: Route): Flow<CrowdSnapshot>
    suspend fun reportCrowd(route: Route, level: Int): Result<Unit>
    suspend fun alternatives(routeId: String): List<AlternativeTransport>
    fun cachedRouteId(): String?
    fun setCachedRoute(routeId: String)
    fun favoriteRouteIds(): Set<String>
    fun toggleFavorite(routeId: String)
    fun canSubmitReport(): Boolean
    fun recordReport()
    fun clearCache()
}

class FirebaseBusRepository(context: Context) : BusRepository {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("vidyarthi_bus", Context.MODE_PRIVATE)
    private val db by lazy { FirebaseDatabase.getInstance().reference }
    private val auth by lazy { FirebaseAuth.getInstance() }

    override suspend fun ensureAnonymousUser() {
        runCatching {
            if (auth.currentUser == null) auth.signInAnonymously().await()
        }
    }

    override suspend fun routes(): List<Route> {
        return runCatching {
            val snapshot = db.child("routes").get().await()
            snapshot.children.mapNotNull { it.toRoute() }.ifEmpty { SampleData.routes }
        }.getOrDefault(SampleData.routes)
    }

    override fun observeCrowd(route: Route): Flow<CrowdSnapshot> = callbackFlow {
        val cacheKey = "crowd_${route.id}"
        val cached = prefs.getString(cacheKey, null)?.toCrowdSnapshot()
        if (cached != null) trySend(cached.copy(activeReports = cached.activeReports))

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val crowd = snapshot.getValue(CrowdSnapshot::class.java)
                    ?: route.currentStatus
                prefs.edit().putString(cacheKey, crowd.serialize()).apply()
                trySend(crowd)
            }

            override fun onCancelled(error: DatabaseError) {
                val fallback = cached ?: route.currentStatus
                trySend(fallback)
            }
        }
        val ref = runCatching { db.child("routes").child(route.id).child("currentStatus") }
            .getOrElse {
                trySend(cached ?: route.currentStatus)
                close()
                return@callbackFlow
            }
        runCatching { ref.addValueEventListener(listener) }
            .onFailure { trySend(cached ?: route.currentStatus) }

        awaitClose { runCatching { ref.removeEventListener(listener) } }
    }

    override suspend fun reportCrowd(route: Route, level: Int): Result<Unit> {
        if (!canSubmitReport()) return Result.failure(IllegalStateException("Please wait 5 minutes before reporting again."))
        
        return runCatching {
            ensureAnonymousUser()
            val now = System.currentTimeMillis()
            val reportId = db.child("reports").child(route.id).push().key ?: "${now}"
            
            // 1. Save individual report
            val report = mapOf(
                "id" to reportId,
                "level" to level,
                "timestamp" to now,
                "userId" to (auth.currentUser?.uid ?: "anon")
            )
            db.child("reports").child(route.id).child(reportId).setValue(report).await()

            // 2. Fetch all reports for this route to calculate average
            val reportsSnapshot = db.child("reports").child(route.id).get().await()
            val allReports = reportsSnapshot.children.mapNotNull { 
                val rLevel = it.child("level").getValue(Int::class.java)
                val rTime = it.child("timestamp").getValue(Long::class.java)
                if (rLevel != null && rTime != null) rLevel to rTime else null
            }

            // 3. Filter "fresh" reports (last 15 minutes)
            val freshReports = allReports.filter { now - it.second < REPORT_TTL_MS }
            
            if (freshReports.isNotEmpty()) {
                val avgLevel = freshReports.map { it.first }.average().toInt()
                val status = CrowdStatus.fromLevel(avgLevel)
                
                val crowdSnapshot = CrowdSnapshot(
                    crowdLevel = avgLevel,
                    status = status.name,
                    lastUpdated = now,
                    activeReports = freshReports.size
                )

                // 4. Update the aggregate route status for everyone
                db.child("routes").child(route.id).child("currentStatus").setValue(crowdSnapshot).await()
            }

            // 5. Cleanup old reports (Maintenance)
            val expiredReports = reportsSnapshot.children.filter { 
                val rTime = it.child("timestamp").getValue(Long::class.java) ?: 0L
                now - rTime > REPORT_TTL_MS
            }
            expiredReports.forEach { it.ref.removeValue() }

            recordReport()
        }
    }

    override suspend fun alternatives(routeId: String): List<AlternativeTransport> {
        return runCatching {
            db.child("alternative_transport").child(routeId).get().await()
                .children.mapNotNull { it.getValue(AlternativeTransport::class.java) }
                .ifEmpty { SampleData.alternatives[routeId].orEmpty() }
        }.getOrDefault(SampleData.alternatives[routeId].orEmpty())
    }

    override fun cachedRouteId(): String? = prefs.getString("selected_route_id", null)

    override fun setCachedRoute(routeId: String) {
        prefs.edit().putString("selected_route_id", routeId).apply()
    }

    override fun favoriteRouteIds(): Set<String> =
        prefs.getStringSet("favorite_route_ids", emptySet()).orEmpty()

    override fun toggleFavorite(routeId: String) {
        val updated = favoriteRouteIds().toMutableSet().apply {
            if (!add(routeId)) remove(routeId)
        }
        prefs.edit().putStringSet("favorite_route_ids", updated).apply()
    }

    override fun canSubmitReport(): Boolean =
        System.currentTimeMillis() - prefs.getLong("last_report_at", 0L) > REPORT_COOLDOWN_MS

    override fun recordReport() {
        prefs.edit().putLong("last_report_at", System.currentTimeMillis()).apply()
    }

    override fun clearCache() {
        prefs.edit().clear().apply()
    }

    private fun DataSnapshot.toRoute(): Route? {
        val id = child("id").getValue(String::class.java) ?: key ?: return null
        val geofence = child("geofence")
        val points = geofence.child("coordinates").children.mapNotNull {
            val lat = it.child("lat").getValue(Double::class.java)
            val lng = it.child("lng").getValue(Double::class.java)
            if (lat != null && lng != null) LatLngPoint(lat, lng) else null
        }
        return Route(
            id = id,
            number = child("number").getValue(String::class.java).orEmpty(),
            name = child("name").getValue(String::class.java).orEmpty(),
            stops = child("stops").children.mapNotNull { it.getValue(String::class.java) },
            corridor = points,
            bufferRadiusMeters = geofence.child("bufferRadius").getValue(Double::class.java) ?: 500.0,
            currentStatus = child("currentStatus").getValue(CrowdSnapshot::class.java) ?: CrowdSnapshot()
        )
    }

    private fun CrowdSnapshot.serialize(): String =
        listOf(crowdLevel, status, lastUpdated, activeReports).joinToString("|")

    private fun String.toCrowdSnapshot(): CrowdSnapshot? {
        val parts = split("|")
        return if (parts.size == 4) {
            CrowdSnapshot(
                crowdLevel = parts[0].toIntOrNull() ?: 0,
                status = parts[1],
                lastUpdated = parts[2].toLongOrNull() ?: 0L,
                activeReports = parts[3].toIntOrNull() ?: 0
            )
        } else {
            null
        }
    }
}
