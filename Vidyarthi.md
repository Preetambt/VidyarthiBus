# Vidyarthi-Bus SOP & Technical Blueprint



---

## Page 1


Vidyarthi -Bus 
Complete SOP & Technical Blueprint  
Version 1.0 | Startup -Grade Development Document  
 
         STANDARD OPERATING PROCEDURE (SOP)  
Executive Summary  
Project Name:  Vidyarthi -Bus 
Type:  Crowdsourced Rural Bus Alert Android App  
Domain:  EdTech / Rural Transport  
Target Users:  College students in rural Karnataka  
Core Value Proposition:  Real -time bus crowd visibility through community intelligence  
 
1. PROJECT OVERVIEW  
1.1 Problem Statement  
Students in remote Karnataka villages depend entirely on college bus routes. When buses reach 
capacity before their stop, students miss critical exams and practicals with  zero advance warning . 
There is no real -time visibility into bus crowd levels, leaving students waiting in complete uncertainty.  
Core Pain Points:  
•   Students miss exams when buses are full — no warning system  
•   No real -time crowd data — students wait blindly  
•   No alternative transport information available  
•   Rural connectivity gaps require offline fallback  
1.2 Solution Vision  
Vidyarthi -Bus transforms every student on the bus into a real -time data reporter. Students waiting at 
upcoming stops see a  live Crowd Meter  before the bus arrives, enabling informed decisions: wait, 
arrange alternatives, or leave early.  
Impact Goals:  
•     Educational Equity:  No student misses exams due to transport uncertainty  
•          Smart Transit:  Community data fills infrastructure gaps  
•    Reliability:  Auto -expiring reports + location validation = trustworthy data  
 
2. SCOPE DEFINITION  
2.1 In Scope  


---

## Page 2


   Real -time crowd reporting (Empty/Seated/Standing/Full)  
   Route selection by bus number  
   Color -coded Crowd Meter (Green/Yellow/Red progress bar)  
   15-minute auto -expiry of reports  
   GPS location validation within 500m before reporting  
   Alternative shared auto contact numbers  
   Firebase Realtime Database for sub -second sync  
   Lightweight offline -capable UI  
   AI-generated travel tips via Google Gemini API  
2.2 Out of Scope  
  GPS bus tracking / live map  
  Payment or ticketing system  
  College admin backend portal  
  Bus cancellation push notifications  
  Multi -college / state -wide deployment (MVP is single -college)  
  Driver -side app  
  Biometric attendance integration  
  Web or iOS versions  
 
3. FUNCTIONAL REQUIREMENTS  
ID Requirement  Actor  
FR-01 Select college bus route by number  Student  
FR-02 Display real -time Crowd Meter as color -coded progress bar  System  
FR-03 Color coding: Green=Empty, Yellow=Filling, Red=Full  System  
FR-04 One-tap report: "I'm on the bus — No more seats"  Student  
FR-05 Validate reporter is within 500m of bus route (GPS check)  System  
FR-06 Auto -expire reports after 15 minutes  System  
FR-07 Firebase Realtime DB syncs crowd status to all route viewers  System  
FR-08 Display alternative shared auto contact numbers per stop  System  
FR-09 Crowd Meter updates in <1 second for all viewers  System  
FR-10 Students report status: Empty/Seated/Standing/Full  Student  
FR-11 Show last updated timestamp next to Crowd Meter  System  
FR-12 Handle no -data state: "No reports yet" message  System  
FR-13 GenAI suggests alternative travel tip based on crowd level  System  


---

## Page 3


 
4. NON -FUNCTIONAL REQUIREMENTS  
Category  Requirement  Target Metric  
Performance  Crowd Meter update latency  < 1 second via Firebase RTDB  
Performance  App cold launch time  < 2.5 seconds on mid -range device  
Reliability  Report auto -expiry  15 minutes — stale data removed automatically  
Reliability  Offline fallback  Last known crowd status cached locally  
Security  Location validation before report  GPS within 500m of bus route corridor  
Security  Anonymous reporting  No personal data stored with report  
Scalability  Concurrent users per route  Up to 200 simultaneous listeners  
Usability  UI must be lightweight  APK < 10MB, minimal data usage  
Usability  Color -blind friendly  Use icons alongside color coding  
Compatibility  Android version support  Android 8.0 (API 26) and above  
Maintainability  Architecture pattern  MVVM with Firebase Realtime DB listeners  
 
5. USER FLOW  
5.1 Primary User Journey  
text 
┌─────────────────────────────────────────────────────────────┐  
│ STUDENT WAITING AT BUS STOP                                  │  
└─────────────────────────────────────────────────────────────┘  
                            │ 
                            ▼ 
                    Open Vidyarthi -Bus 
                            │ 
                            ▼ 
                 ┌──────────────────────┐  
                 │  Splash Screen       │  
                 │  (< 2.5s load time)  │  
                 └──────────────────────┘  


---

## Page 4


                            │ 
                            ▼ 
                 ┌──────────────────────┐  
                 │ Route Selection      │  
                 │ Select: Route 7B     │  
                 └──────────────────────┘  
                            │ 
                            ▼ 
                 ┌──────────────────────┐  
                 │  Crowd Meter Screen  │  
                 │  [████████░░ ] 80%    │ 
                 │  Status: STANDING    │  
                 │  Color: YELLOW       │  
                 │  Updated: 2 min ago  │  
                 └──────────────────────┘  
                            │ 
                ┌─────────── ┴───────────┐  
                ▼                       ▼ 
        Bus is FULL           Bus has SPACE  
                │                       │  
                ▼                       ▼ 
    View Alternative       Wait at stop  
    Auto Contacts          + Board bus  
                │                       │  
                ▼                       ▼ 
        Call Shared Auto    Report crowd status  
        + GenAI tip         (if within 500m)  
5.2 Crowd Reporting Flow  
text 
┌─────────────────────────────────────────────────────────────┐  
│ STUDENT ON THE BUS                                           │  


---

## Page 5


└─────────────────────────────────────────────────────────────┘  
                            │ 
                            ▼ 
                Open Vidyarthi -Bus 
                            │ 
                            ▼ 
                Select current route  
                            │ 
                            ▼ 
                Tap "Report Crowd" button  
                            │ 
                            ▼ 
                 ┌──────────────────────┐  
                 │ GPS Location Check   │  
                 │ (500m validation)    │  
                 └──────────────────────┘  
                            │ 
                ┌─────────── ┴───────────┐  
                ▼                       ▼ 
          WITHIN 500m            OUTSIDE 500m  
                │                       │  
                ▼                       ▼ 
    ┌──────────────────────┐   Show error:  
    │ Report Bottom Sheet  │   "You must be near  
    │ Select:              │    the bus route"  
    │ ○ Empty              │  
    │ ○ Seated             │  
    │ ● Standing           │  
    │ ○ Full               │  
    └──────────────────────┘  
                │ 


---

## Page 6


                ▼ 
        Submit to Firebase RTDB  
                │ 
                ▼ 
    All route viewers see update  
    within < 1 second  
                │ 
                ▼ 
    Report auto -expires after 15 min  
 
6. SCREEN -BY-SCREEN UI DESIGN  
6.1 Screen 1: Splash Screen  
File:  SplashActivity.kt  
Visual Design:  
text 
╔═══════════════════════════════════════╗  
║                                       ║ 
║                                       ║ 
║                  Vidyarthi -Bus             ║ 
║     Crowdsourced Bus Alert            ║ 
║                                       ║ 
║         [Loading indicator]           ║ 
║                                       ║ 
║                                       ║ 
╚═══════════════════════════════════════╝  
Technical Specs:  
• Duration:  Max 2.5 seconds  
• Background:  Primary color gradient  
• Actions:  
• Initialize Firebase  
• Check cached route selection  


---

## Page 7


• Verify Firebase Auth (Anonymous)  
• Navigate to Route Selection or last viewed route  
Layout XML:  
XML  
<!-- activity_splash.xml --> 
<androidx.constraintlayout.widget.ConstraintLayout>  
    <ImageView  
        android:id="@+id/ivLogo"  
        android:src="@drawable/ic_bus_logo"  
        android:contentDescription="Bus Logo"  
        app:layout_constraintTop_toTopOf="parent"  
        app:layout_constraintBottom_toTopOf="@id/tvAppName" />  
     
    <TextView  
        android:id="@+id/tvAppName"  
        android:text="Vidyarthi -Bus"  
        android:textSize="28sp"  
        android:textStyle="bold"  
        app:layout_constraintTop_toBottomOf="@id/ivLogo" />  
     
    <ProgressBar  
        android:id="@+id/progressBar"  
        style="@style/Widget.Material3.CircularProgressIndicator"  
        app:layout_constraintBottom_toBottomOf="parent" />  
</androidx.constraintlayout.widget.ConstraintLayout>  
 
6.2 Screen 2: Route Selection Screen  
File:  RouteSelectionActivity.kt  
Visual Design:  
text 
╔═══════════════════════════════════════╗  


---

## Page 8


║ ← Back        Select Your Route       ║ 
╠═══════════════════════════════════════╣  
║                                       ║ 
║      Your College: ABC Engineering     ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │     Search routes...             │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │         Route 1A - Kengeri Loop      │ ║ 
║  │    15 stops · 22 km              │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │         Route 7B - Tumkur Highway    │ ║ 
║  │    12 stops · 18 km            │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │         Route 12 - Mysore Road       │ ║ 
║  │    18 stops · 25 km              │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
╚═══════════════════════════════════════╝  
Components:  
• SearchView:  Filter routes by number/name  
• RecyclerView:  Scrollable list of routes  
• Star icon:  Mark favorite routes  
Item Layout:  
XML  


---

## Page 9


<!-- item_route.xml --> 
<MaterialCardView  
    android:layout_margin="8dp"  
    app:cardElevation="2dp">  
     
    <LinearLayout  
        android:orientation="horizontal"  
        android:padding="16dp">  
         
        <ImageView  
            android:src="@drawable/ic_bus"  
            android:contentDescription="Bus icon" />  
         
        <LinearLayout  
            android:orientation="vertical"  
            android:layout_weight="1">  
             
            <TextView  
                android:id="@+id/tvRouteName"  
                android:text="Route 7B - Tumkur Highway"  
                android:textSize="16sp"  
                android:textStyle="bold" />  
             
            <TextView  
                android:id="@+id/tvRouteDetails"  
                android:text="12 stops · 18 km"  
                android:textSize="12sp"  
                android:textColor="@color/gray" />  
        </LinearLayout>  
         
        <ImageView  


---

## Page 10


            android:id="@+id/ivFavorite"  
            android:src="@drawable/ic_star_outline"  
            android:contentDescription="Favorite" />  
    </LinearLayout>  
</MaterialCardView>  
Navigation:  
• OnClick:  Navigate to Crowd Meter Screen with  routeId  
• OnLongPress:  Show route details dialog  
 
6.3 Screen 3: Crowd Meter Screen (MAIN)  
File:  CrowdMeterActivity.kt  
Visual Design:  
text 
╔═══════════════════════════════════════╗  
║ ← Back     Route 7B - Tumkur Hwy     ║ 
╠═══════════════════════════════════════╣  
║                                       ║ 
║          Live Crowd Status                 ║ 
║                                       ║ 
║  ┌───────────────────────────────────┐ ║ 
║  │ ████████████████░░░░░░░░░░  65%   │║ 
║  │ Status: STANDING                  │║ 
║  │       Updated 3 minutes ago          │ ║ 
║  └───────────────────────────────────┘ ║ 
║                                       ║ 
║  Color Legend:                        ║ 
║    Empty (0 -40%)                     ║ 
║    Seated (40 -80%)                   ║ 
║    Full (80 -100%)                    ║ 
║                                       ║ 
║  ┌───────────────────────────────────┐ ║ 


---

## Page 11


║  │       AI Travel Tip:                 │ ║ 
║  │ "Bus is moderately full. Consider │║ 
║  │  leaving 5 min early or check     │║ 
║  │  shared auto options below."      │║ 
║  └───────────────────────────────────┘ ║ 
║                                       ║ 
║  ┌───────────────────────────────────┐ ║ 
║  │          Alternative Transport          │ ║ 
║  │ Shared Auto: +91 98765 43210      │║ 
║  │              +91 98765 43211  [   ]│║ 
║  └───────────────────────────────────┘ ║ 
║                                       ║ 
║  ───────────────────────────────────── ║ 
║                                       ║ 
║      [Report Crowd Status] ────────── ║ 
║                                       ║ 
╚═══════════════════════════════════════╝  
Components:  
1. Horizontal Progress Bar (Custom)  
Kotlin  
// CrowdMeterProgressBar.kt  
class CrowdMeterProgressBar @JvmOverloads constructor(  
    context: Context,  
    attrs: AttributeSet? = null  
) : ProgressBar(context, attrs) {  
     
    fun updateCrowdLevel(percentage: Int) {  
        progress = percentage  
         
        // Color coding  
        progressDrawable.setTint(when (percentage) {  


---

## Page 12


            in 0..40 -> ContextCompat.getColor(context, R.color.green_empty)  
            in 41..80 -> ContextCompat.getColor(context, R.color.yellow_seated)  
            else -> ContextCompat.getColor(context, R.color.red_full)  
        }) 
    } 
} 
2. Status Text  
• Empty:  "Plenty of seats available"  
• Seated:  "Bus is filling up"  
• Standing:  "Limited standing room"  
• Full:  "Bus is at capacity"  
3. Floating Action Button  
XML  
<com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton  
    android:id="@+id/fabReportCrowd"  
    android:text="Report Crowd Status"  
    android:icon="@drawable/ic_report"  
    app:layout_anchor="@id/crowdMeterCard"  
    app:layout_anchorGravity="bottom|end" />  
Firebase Realtime Listener:  
Kotlin  
// In CrowdMeterViewModel.kt  
private val crowdStatusRef = database.getReference("routes/$routeId/currentStatus")  
 
fun observeCrowdStatus() {  
    crowdStatusRef.addValueEventListener(object : ValueEventListener {  
        override fun onDataChange(snapshot: DataSnapshot) {  
            val status = snapshot.getValue(CrowdStatus::class.java)  
            _crowdLiveData.postValue(status)  
        } 
         


---

## Page 13


        override fun onCancelled(error: DatabaseError) {  
            _errorLiveData.postValue(error.message)  
        } 
    }) 
} 
 
6.4 Screen 4: Report Crowd Bottom Sheet  
File:  ReportCrowdBottomSheet.kt  
Visual Design:  
text 
╔═══════════════════════════════════════╗  
║       Report Current Crowd Level      ║ 
╠═══════════════════════════════════════╣  
║                                       ║ 
║  Select the current bus status:       ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │ ○   Empty                       │ ║ 
║  │   Plenty of seats available      │ ║ 
║  └──────────── ─────────────────────┘ ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │ ○   Seated                      │ ║ 
║  │   Most seats taken, some left    │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │ ●   Standing                    │ ║ 
║  │   All seats full, standing room  │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 


---

## Page 14


║  ┌─────────────────────────────────┐  ║ 
║  │ ○   Full                        │ ║ 
║  │   No space left                  │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
║  [Cancel]          [Submit Report]   ║ 
║                                       ║ 
╚═══════════════════════════════════════╝  
Logic Flow:  
Kotlin  
// ReportCrowdBottomSheet.kt  
class ReportCrowdBottomSheet : BottomSheetDialogFragment() {  
     
    private val viewModel: CrowdMeterViewModel by activityViewModels()  
     
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {  
        super.onViewCreated(view, savedInstanceState)  
         
        binding.btnSubmit.setOnClickListener {  
            // Step 1: Get current location  
            getCurrentLocation { location -> 
                // Step 2: Validate within 500m  
                if (isWithinRouteGeofence(location, routeId)) {  
                    // Step 3: Submit report  
                    val report = CrowdReport(  
                        routeId = routeId,  
                        status = selectedStatus,  
                        timestamp = System.currentTimeMillis(),  
                        reporterId = FirebaseAuth.getInstance().currentUser?.uid  
                    ) 
                    viewModel.submitCrowdReport(report)  


---

## Page 15


                    dismiss()  
                } else {  
                    showLocationError()  
                } 
            } 
        } 
    } 
     
    private fun isWithinRouteGeofence(  
        userLocation: Location,  
        routeId: String  
    ): Boolean {  
        val routeGeofence = RouteGeofenceHelper.getRoutePolygon(routeId)  
        return routeGeofence.contains(userLocation) &&  
               userLocation.distanceTo(routeGeofence.nearestPoint) <= 500  
    } 
} 
 
6.5 Screen 5: Alternative Transport Screen  
File:  AlternativeTransportFragment.kt  
Visual Design:  
text 
╔═══════════════════════════════════════╗  
║         Alternative Transport         ║ 
╠═══════════════════════════════════════╣  
║                                       ║ 
║           Shared Auto Contacts              ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │ Ravi Auto (Tumkur Route)        │ ║ 
║  │    +91 98765 43210         [   ] │ ║ 


---

## Page 16


║  │      (42 students used)      │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │ Kumar Shared Taxi               │ ║ 
║  │    +91 98765 43211         [   ] │ ║ 
║  │       (67 students used)    │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
║        Community Tip:                    ║ 
║  "These drivers are verified by       ║ 
║   students. Average cost: ₹30-40"     ║ 
║                                       ║ 
║  [Add New Contact]                    ║ 
║                                       ║ 
╚═══════════════════════════════════════╝  
Data Structure:  
Kotlin  
data class AlternativeTransport(  
    val id: String,  
    val name: String,  
    val phoneNumber: String,  
    val routeId: String,  
    val rating: Float,  
    val usageCount: Int,  
    val verified: Boolean = false  
) 
Firebase Structure:  
text 
alternative_transport/  
  route_7b/  


---

## Page 17


    auto_001/  
      name: "Ravi Auto"  
      phone: "+919876543210"  
      rating: 4.2  
      usage_count: 42  
      verified: true  
    auto_002/  
      ... 
 
6.6 Screen 6: Favorites Screen  
File:  FavoritesActivity.kt  
Visual Design:  
text 
╔═══════════════════════════════════════╗  
║ ← Back        Favorite Routes         ║ 
╠═══════════════════════════════════════╣  
║                                       ║ 
║  Quick access to your saved routes:   ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │         Route 7B - Tumkur Highway    │ ║ 
║  │ [██████████░░ ] 65% Standing     │ ║ 
║  │ Updated 3 min ago              │ ║ 
║  └─────────────────────────────────┘ ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │         Route 1A - Kengeri Loop      │ ║ 
║  │ [████░░░░░░░░ ] 30% Empty        │ ║ 
║  │ Updated 8 min ago              │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 


---

## Page 18


╚═══════════════════════════════════════╝  
Storage:  
Kotlin  
// FavoritesManager.kt  
class FavoritesManager(private val context: Context) {  
     
    private val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)  
     
    fun addFavorite(routeId: String) {  
        val favorites = getFavorites().toMutableSet()  
        favorites.add(routeId)  
        prefs.edit().putStringSet("favorite_routes", favorites).apply()  
    } 
     
    fun getFavorites(): Set<String> {  
        return prefs.getStringSet("favorite_routes", emptySet()) ?: emptySet()  
    } 
} 
 
6.7 Screen 7: Settings Screen  
File:  SettingsActivity.kt  
Visual Design:  
text 
╔═══════════════════════════════════════╗  
║ ← Back           Settings             ║ 
╠═══════════════════════════════════════╣  
║                                       ║ 
║  NOTIFICATIONS                        ║ 
║  ┌─────────────────────────────────┐ ║ 
║  │ Route Full Alerts          [ON] │ ║ 
║  └─────────────────────────────────┘  ║ 


---

## Page 19


║                                       ║ 
║  DATA & STORAGE                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │ Offline Mode              [ON]  │ ║ 
║  │ Cache Duration: 24 hours        │ ║ 
║  └─────────────────────────────────┘  ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │ Clear Cache (2.3 MB)            │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
║  LOCATION                             ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │ Location Permission: Granted    │ ║ 
║  │ [Change Settings]               │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
║  ABOUT                                ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │ Version: 1.0.0                  │ ║ 
║  │ [Privacy Policy] [Terms]        │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
╚═══════════════════════════════════════╝  
 
6.8 Screen 8: Offline Warning Screen  
File:  OfflineWarningDialog.kt  
Visual Design:  
text 
╔═══════════════════════════════════════╗  
║                    No Internet                ║ 
╠═══════════════════════════════════════╣  


---

## Page 20


║                                       ║ 
║  You're currently offline.            ║ 
║                                       ║ 
║  Showing last known crowd status:     ║ 
║                                       ║ 
║  ┌─────────────────────────────────┐  ║ 
║  │ Route 7B                         │ ║ 
║  │ [████████░░░░ ] 60% Seated        │ ║ 
║  │     Last updated 12 min ago       │ ║ 
║  │ (Data may be outdated)           │ ║ 
║  └─────────────────────────────────┘  ║ 
║                                       ║ 
║      You cannot submit new reports    ║ 
║     while offline.                    ║ 
║                                       ║ 
║  [Retry]              [OK]            ║ 
║                                       ║ 
╚═══════════════════════════════════════╝  
Implementation:  
Kotlin  
// NetworkMonitor.kt  
class NetworkMonitor(private val context: Context) {  
     
    val isOnline: LiveData<Boolean> = liveData {  
        val connectivityManager = context.getSystemService(  
            Context.CONNECTIVITY_SERVICE  
        ) as ConnectivityManager  
         
        val callback = object : ConnectivityManager.NetworkCallback() {  
            override fun onAvailable(network: Network) {  
                emit(true)  


---

## Page 21


            } 
             
            override fun onLost(network: Network) {  
                emit(false)  
            } 
        } 
         
        connectivityManager.registerDefaultNetworkCallback(callback)  
        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }  
    } 
} 
 
7. NAVIGATION FLOW  
7.1 Navigation Graph  
text 
SplashActivity  
    │ 
    ├──> [First Launch] ──> OnboardingActivity ──> RouteSelectionActivity  
    │ 
    └──> [Returning User] ──> Last Viewed Route (CrowdMeterActivity)  
 
RouteSelectionActivity  
    │ 
    ├──> CrowdMeterActivity (selected route)  
    │ 
    ├──> FavoritesActivity (toolbar action)  
    │ 
    └──> SettingsActivity (toolbar action)  
 
CrowdMeterActivity  
    │ 


---

## Page 22


    ├──> ReportCrowdBottomSheet (FAB click)  
    │ 
    ├──> AlternativeTransportFragment (when crowd > 80%)  
    │ 
    ├──> RouteSelectionActivity (back button)  
    │ 
    └──> OfflineWarningDialog (on network loss)  
7.2 Navigation Implementation  
Kotlin  
// MainActivity.kt (Navigation Host)  
class MainActivity : AppCompatActivity() {  
     
    private lateinit var navController: NavController  
     
    override fun onCreate(savedInstanceState: Bundle?) {  
        super.onCreate(savedInstanceState)  
        setContentView(R.layout.activity_main)  
         
        val navHostFragment = supportFragmentManager  
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment  
        navController = navHostFragment.navController  
         
        setupBottomNavigation()  
    } 
     
    private fun setupBottomNavigation() {  
        binding.bottomNav.setupWithNavController(navController)  
    } 
} 
 
8. FRONTEND ARCHITECTURE  


---

## Page 23


8.1 MVVM Architecture Pattern  
text 
┌─────────────────────────────────────────────────────────┐  
│                      VIEW LAYER                          │  
│  (Activities, Fragments, Adapters, XML Layouts)         │  
└─────────────────────────────────────────────────────────┘  
                            │ 
                            │ observes LiveData  
                            ▼ 
┌─────────────────────────────────────────────────────────┐  
│                   VIEWMODEL LAYER                        │  
│  (CrowdMeterViewModel, RouteViewModel, etc.)            │  
│  - Holds UI state                                        │  
│  - Exposes LiveData to View                             │  
│  - Calls Repository methods                             │  
└─────────────────────────────────────────────────────────┘  
                            │ 
                            │ requests data  
                            ▼ 
┌─────────────────────────────────────────────────────────┐  
│                   REPOSITORY LAYER                       │  
│  (CrowdRepository, RouteRepository)                     │  
│  - Single source of truth                               │  
│  - Manages Firebase + Local Cache                       │  
│  - Handles offline logic                                │  
└─────────────────────────────────────────────────────────┘  
                            │ 
                ┌─────────── ┴───────────┐  
                ▼                       ▼ 
┌───────────────────────┐   ┌──────────────────────┐  
│   FIREBASE RTDB       │   │  LOCAL CACHE         │  


---

## Page 24


│   (Remote Source)     │   │  (SharedPreferences) │  
└───────────────────────┘   └──────────────────────┘  
8.2 Key Components  
ViewModel Example:  
Kotlin  
// CrowdMeterViewModel.kt  
class CrowdMeterViewModel(  
    private val repository: CrowdRepository,  
    private val locationProvider: LocationProvider  
) : ViewModel() {  
     
    private val _crowdStatus = MutableLiveData<CrowdStatus>()  
    val crowdStatus: LiveData<CrowdStatus> = _crowdStatus  
     
    private val _aiTip = MutableLiveData<String>()  
    val aiTip: LiveData<String> = _aiTip  
     
    fun observeRouteStatus(routeId: String) {  
        viewModelScope.launch {  
            repository.observeCrowdStatus(routeId)  
                .collect { status -> 
                    _crowdStatus.postValue(status)  
                    generateAITip(status)  
                } 
        } 
    } 
     
    fun submitCrowdReport(report: CrowdReport) {  
        viewModelScope.launch {  
            try { 
                val location = locationProvider.getCurrentLocation()  


---

## Page 25


                if (validateLocation(location, report.routeId)) {  
                    repository.submitReport(report)  
                } else {  
                    _error.postValue("You must be near the bus route")  
                } 
            } catch (e: Exception) {  
                _error.postValue(e.message)  
            } 
        } 
    } 
     
    private suspend fun generateAITip(status: CrowdStatus) {  
        val tip = GeminiAPIHelper.generateTravelTip(status)  
        _aiTip.postValue(tip)  
    } 
} 
Repository Example:  
Kotlin  
// CrowdRepository.kt  
class CrowdRepository(  
    private val firebaseDb: FirebaseDatabase,  
    private val localCache: CrowdCacheManager  
) { 
     
    fun observeCrowdStatus(routeId: String): Flow<CrowdStatus> = callbackFlow {  
        val ref = firebaseDb.getReference("routes/$routeId/currentStatus")  
         
        val listener = object : ValueEventListener {  
            override fun onDataChange(snapshot: DataSnapshot) {  
                val status = snapshot.getValue(CrowdStatus::class.java)  
                if (status != null) {  


---

## Page 26


                    // Cache for offline use  
                    localCache.save(routeId, status)  
                    trySend(status)  
                } 
            } 
             
            override fun onCancelled(error: DatabaseError) {  
                // Fallback to cached data  
                val cached = localCache.get(routeId)  
                if (cached != null) {  
                    trySend(cached.copy(isStale = true))  
                } 
            } 
        } 
         
        ref.addValueEventListener(listener)  
         
        awaitClose { ref.removeEventListener(listener) }  
    } 
     
    suspend fun submitReport(report: CrowdReport) {  
        val ref = firebaseDb.getReference("reports").push()  
        report.id = ref.key ?: ""  
        report.expiryTime = System.currentTimeMillis() + (15 * 60 * 1000) // 15 min  
         
        ref.setValue(report).await()  
         
        // Update route aggregate status  
        updateRouteStatus(report.routeId)  
    } 
} 


---

## Page 27


 
9. BACKEND ARCHITECTURE  
9.1 Firebase Realtime Database Structure  
text 
vidyarthi_bus_db/  
│ 
├── routes/  
│   ├── route_1a/  
│   │   ├── name: "Kengeri Loop"  
│   │   ├── stops: ["Stop1", "Stop2", ...]  
│   │   ├── geofence: { coordinates: [...] }  
│   │   └── currentStatus/  
│   │       ├── crowdLevel: 65  
│   │       ├── status: "STANDING"  
│   │       ├── lastUpdated: 1704067200000  
│   │       └── activeReports: 3  
│   │ 
│   ├── route_7b/  
│   │   └── ...  
│   │ 
│ 
├── reports/  
│   ├── report_001/  
│   │   ├── id: "report_001"  
│   │   ├── routeId: "route_7b"  
│   │   ├── status: "STANDING"  
│   │   ├── timestamp: 1704067200000  
│   │   ├── expiryTime: 1704068100000  
│   │   ├── reporterId: "anonymous_user_123"  
│   │   └── location: { lat: 12.9716, lng: 77.5946 }  


---

## Page 28


│   │ 
│   ├── report_002/  
│   │   └── ...  
│   │ 
│ 
├── alternative_transport/  
│   ├── route_7b/  
│   │   ├── auto_001/  
│   │   │   ├── name: "Ravi Auto"  
│   │   │   ├── phone: "+919876543210"  
│   │   │   ├── rating: 4.2  
│   │   │   ├── usageCount: 42  
│   │   │   └── verified: true  
│   │   │  
│   │   └── auto_002/  
│   │       └── ...  
│   │ 
│ 
├── users/  
│   ├── anonymous_user_123/  
│   │   ├── favoriteRoutes: ["route_7b", "route_1a"]  
│   │   ├── reportCount: 15  
│   │   └── lastActive: 1704067200000  
│   │ 
│ 
└── metadata/  
    ├── appVersion: "1.0.0"  
    ├── minSupportedVersion: "1.0.0"  
    └── maintenanceMode: false  
9.2 Data Models  


---

## Page 29


Kotlin  
// CrowdStatus.kt  
data class CrowdStatus(  
    val crowdLevel: Int = 0,        // 0 -100 
    val status: CrowdStatusEnum = CrowdStatusEnum.EMPTY ,  
    val lastUpdated: Long = 0,  
    val activeReports: Int = 0,  
    val isStale: Boolean = false     // Client -side flag for offline data  
) 
 
enum class CrowdStatusEnum(val percentage: IntRange) {  
    EMPTY(0..40),  
    SEATED(41..80),  
    STANDING(81..95),  
    FULL(96..100)  
} 
 
// CrowdReport.kt  
data class CrowdReport(  
    var id: String = "",  
    val routeId: String = "",  
    val status: CrowdStatusEnum = CrowdStatusEnum.EMPTY ,  
    val timestamp: Long = System.currentTimeMillis(),  
    var expiryTime: Long = 0,  
    val reporterId: String? = null,  
    val location: LocationData? = null  
) 
 
data class LocationData(  
    val latitude: Double = 0.0,  
    val longitude: Double = 0.0,  


---

## Page 30


    val accuracy: Float = 0f  
) 
 
// Route.kt  
data class Route(  
    val id: String = "",  
    val name: String = "",  
    val number: String = "",  
    val stops: List<String> = emptyList(),  
    val geofence: RouteGeofence? = null,  
    val currentStatus: CrowdStatus? = null  
) 
 
data class RouteGeofence(  
    val coordinates: List<LatLng> = emptyList(),  
    val bufferRadius: Double = 500.0  // meters  
) 
9.3 Firebase Security Rules  
JSON  
{ 
  "rules": {  
    "routes": {  
      ".read": true,  
      "$routeId": {  
        "currentStatus": {  
          ".write": "auth != null"  
        } 
      } 
    }, 
     
    "reports": {  


---

## Page 31


      ".read": "auth != null",  
      "$reportId": {  
        ".write": "auth != null && !data.exists()",  
        ".validate": "newData.hasChildren(['routeId', 'status', 'timestamp'])",  
         
        "routeId": {  
          ".validate": "newData.isString()"  
        }, 
        "status": {  
          ".validate": "newData.isString() &&  
                        (newData.val() == 'EMPTY' ||  
                         newData.val() == 'SEATED' ||  
                         newData.val() == 'STANDING' ||  
                         newData.val() == 'FULL')"  
        }, 
        "timestamp": {  
          ".validate": "newData.isNumber() &&  
                        newData.val() <= now + 10000"  
        }, 
        "expiryTime": {  
          ".validate": "newData.isNumber() &&  
                        newData.val() == newData.parent().child('timestamp').val() + 900000"  
        } 
      } 
    }, 
     
    "alternative_transport": {  
      ".read": true,  
      ".write": "auth != null && root.child('users').child(auth.uid).child('isAdmin').val() == true"  
    }, 
     


---

## Page 32


    "users": {  
      "$uid": {  
        ".read": "auth != null && auth.uid == $uid",  
        ".write": "auth != null && auth.uid == $uid",  
         
        "favoriteRoutes": {  
          ".validate": "newData.hasChildren()"  
        } 
      } 
    } 
  } 
} 
 
10. FIREBASE CLOUD FUNCTIONS  
10.1 Auto -Expiry of Reports  
JavaScript  
// functions/index.js  
const functions = require('firebase -functions');  
const admin = require('firebase -admin');  
admin.initializeApp();  
 
// Cleanup expired reports every 5 minutes  
exports.cleanupExpiredReports = functions.pubsub  
  .schedule('every 5 minutes')  
  .onRun(async (context) => {  
    const db = admin.database();  
    const reportsRef = db.ref('reports');  
    const now = Date.now (); 
     
    const snapshot = await reportsRef.once('value');  
    const expiredReports = [];  


---

## Page 33


     
    snapshot.forEach((child) => {  
      const report = child.val();  
      if (report.expiryTime && report.expiryTime < now) {  
        expiredReports.push(child.key);  
      } 
    }); 
     
    // Delete expired reports  
    const deletePromises = expiredReports.map((reportId) =>  
      reportsRef.child(reportId).remove()  
    ); 
     
    await Promise.all(deletePromises);  
     
    console.log(`Deleted ${expiredReports.length} expired reports`);  
    return null;  
  }); 
10.2 Aggregate Route Status  
JavaScript  
// Update route crowd level when new report is added  
exports.updateRouteCrowdStatus = functions.database  
  .ref('/reports/{reportId}')  
  .onCreate(async (snapshot, context) => {  
    const report = snapshot.val();  
    const routeId = report.routeId;  
    const now = Date.now();  
    const fifteenMinutesAgo = now - (15 * 60 * 1000);  
     
    // Get all active reports for this route  
    const reportsRef = admin.database().ref('reports');  


---

## Page 34


    const activeReportsSnapshot = await reportsRef  
      .orderByChild('routeId')  
      .equalTo(routeId)  
      .once('value');  
     
    let totalReports = 0;  
    let statusSum = 0;  
     
    activeReportsSnapshot.forEach((child) => {  
      const r = child.val();  
      if (r.timestamp > fifteenMinutesAgo) {  
        totalReports++;  
        // Convert status to percentage  
        statusSum += statusToPercentage(r.status);  
      } 
    }); 
     
    const averageCrowdLevel = totalReports > 0  
      ? Math.round(statusSum / totalReports)  
      : 0; 
     
    // Update route current status  
    const routeStatusRef = admin. database()  
      .ref(`routes/${routeId}/currentStatus`);  
     
    await routeStatusRef.update({  
      crowdLevel: averageCrowdLevel,  
      status: percentageToStatus(averageCrowdLevel),  
      lastUpdated: now,  
      activeReports: totalReports  
    }); 


---

## Page 35


     
    return null;  
  }); 
 
function statusToPercentage(status) {  
  switch(status) {  
    case 'EMPTY': return 20;  
    case 'SEATED': return 60;  
    case 'STANDING': return 85;  
    case 'FULL': return 100;  
    default: return 0;  
  } 
} 
 
function percentageToStatus(percentage) {  
  if (percentage <= 40) return 'EMPTY';  
  if (percentage <= 80) return 'SEATED';  
  if (percentage <= 95) return 'STANDING';  
  return 'FULL';  
} 
 
11. GPS VALIDATION LOGIC  
11.1 Location Permission & Provider  
Kotlin  
// LocationProvider.kt  
class LocationProvider(private val context: Context) {  
     
    private val fusedLocationClient = LocationServices  
        .getFusedLocationProviderClient(context)  
     
    suspend fun getCurrentLocation(): Location? = suspendCoroutine { continuation -> 


---

## Page 36


        if (ActivityCompat.checkSelfPermission(  
                context,  
                Manifest.permission.ACCESS_FINE_LOCATION  
            ) != PackageManager.PERMISSION_GRANTED  
        ) { 
            continuation.resume(null)  
            return@suspendCoroutine  
        } 
         
        fusedLocationClient.lastLocation  
            .addOnSuccessListener { location -> 
                continuation.resume(location)  
            } 
            .addOnFailureListener {  
                continuation.resume(null)  
            } 
    } 
     
    fun requestLocationPermission(activity: Activity) {  
        ActivityCompat.requestPermissions(  
            activity,  
            arrayOf(  
                Manifest.permission.ACCESS_FINE_LOCATION,  
                Manifest.permission.ACCESS_COARSE_LOCATION  
            ), 
            LOCATION_PERMISSION_REQUEST_CODE  
        ) 
    } 
     
    companion object {  
        const val LOCATION_PERMISSION_REQUEST_CODE = 1001  


---

## Page 37


    } 
} 
11.2 Geofence Validation  
Kotlin  
// RouteGeofenceValidator.kt  
class RouteGeofenceValidator {  
     
    /** 
     * Validates if user location is within 500m of any point on the route  
     */ 
    fun isWithinRouteGeofence(  
        userLocation: Location,  
        routeGeofence: RouteGeofence  
    ): Boolean {  
        // Check if within 500m of route corridor  
        val nearestPoint = findNearestPointOnRoute(  
            userLocation.toLatLng(),  
            routeGeofence.coordinates  
        ) 
         
        val distance = FloatArray(1)  
        Location.distanceBetween(  
            userLocation.latitude,  
            userLocation.longitude,  
            nearestPoint.latitude,  
            nearestPoint.longitude,  
            distance  
        ) 
         
        return distance[0] <= routeGeofence.bufferRadius  
    } 


---

## Page 38


     
    private fun findNearestPointOnRoute(  
        userLatLng: LatLng,  
        routeCoordinates: List<LatLng>  
    ): LatLng {  
        var minDistance = Float.MAX_VALUE  
        var nearestPoint = routeCoordinates.first()  
         
        for (i in 0 until routeCoordinates.size - 1) { 
            val segmentStart = routeCoordinates[i]  
            val segmentEnd = routeCoordinates[i + 1]  
             
            val nearestOnSegment = findNearestPointOnSegment(  
                userLatLng,  
                segmentStart,  
                segmentEnd  
            ) 
             
            val distance = FloatArray(1)  
            Location.distanceBetween(  
                userLatLng.latitude,  
                userLatLng.longitude,  
                nearestOnSegment.latitude,  
                nearestOnSegment.longitude,  
                distance  
            ) 
             
            if (distance[0] < minDistance) {  
                minDistance = distance[0]  
                nearestPoint = nearestOnSegment  
            } 


---

## Page 39


        } 
         
        return nearestPoint  
    } 
     
    private fun findNearestPointOnSegment(  
        point: LatLng,  
        segmentStart: LatLng,  
        segmentEnd: LatLng  
    ): LatLng {  
        // Project point onto line segment  
        val dx = segmentEnd.longitude - segmentStart.longitude  
        val dy = segmentEnd.latitude - segmentStart.latitude  
         
        val t = ((point.longitude - segmentStart.longitude) * dx +  
                 (point.latitude - segmentStart.latitude) * dy) /  
                (dx * dx + dy * dy)  
         
        return when {  
            t < 0 -> segmentStart  
            t > 1 -> segmentEnd  
            else -> LatLng(  
                segmentStart.latitude + t * dy,  
                segmentStart.longitude + t * dx  
            ) 
        } 
    } 
} 
 
private fun Location.toLatLng() = LatLng(latitude, longitude)  
 


---

## Page 40


12. AUTO -EXPIRY IMPLEMENTATION  
12.1 Client -Side TTL Check  
Kotlin  
// CrowdCacheManager.kt  
class CrowdCacheManager(private val context: Context) {  
     
    private val prefs = context.getSharedPreferences(  
        "crowd_cache",  
        Context.MODE_PRIVATE  
    ) 
     
    fun save(routeId: String, status: CrowdStatus) {  
        val json = Gson().toJson(status)  
        prefs.edit()  
            .putString("route_$routeId", json)  
            .putLong("route_${routeId}_timestamp", System.currentTimeMillis())  
            .apply()  
    } 
     
    fun get(routeId: String): CrowdStatus? {  
        val json = prefs.getString("route_$routeId", null) ?: return null  
        val timestamp = prefs.getLong("route_${routeId}_timestamp", 0)  
        val age = System.currentTimeMillis() - timestamp  
         
        return if (age < CACHE_EXPIRY_MS) {  
            Gson().fromJson(json, CrowdStatus::class.java)  
        } else {  
            // Cache expired  
            null 
        } 
    } 


---

## Page 41


     
    fun isStale(routeId: String): Boolean {  
        val timestamp = prefs.getLong("route_${routeId}_timestamp", 0)  
        val age = System.currentTimeMillis() - timestamp  
        return age > STALE_THRESHOLD_MS  
    } 
     
    companion object {  
        const val CACHE_EXPIRY_MS = 15 * 60 * 1000L  // 15 minutes  
        const val STALE_THRESHOLD_MS = 5 * 60 * 1000L  // 5 minutes  
    } 
} 
12.2 ViewModel Auto -Refresh Logic  
Kotlin  
// CrowdMeterViewModel.kt (continued)  
class CrowdMeterViewModel : ViewModel() {  
     
    private val expiryCheckJob = viewModelScope.launch {  
        while (isActive) {  
            delay(60_000) // Check every minute  
            checkReportExpiry()  
        } 
    } 
     
    private fun checkReportExpiry() {  
        val currentStatus = _crowdStatus.value ?: return  
        val age = System.currentTimeMillis() - currentStatus.lastUpdated  
         
        if (age > 15 * 60 * 1000) {  
            // Mark as stale  
            _crowdStatus.postValue(currentStatus.copy(isStale = true))  


---

## Page 42


        } 
    } 
     
    override fun onCleared() {  
        super.onCleared()  
        expiryCheckJob.cancel()  
    } 
} 
 
13. GOOGLE GEMINI AI INTEGRATION  
13.1 API Setup  
Kotlin  
// GeminiAPIHelper.kt  
class GeminiAPIHelper {  
     
    private val client = OkHttpClient()  
    private val gson = Gson()  
     
    suspend fun generateTravelTip(crowdStatus: CrowdStatus): String {  
        return withContext(Dispatchers.IO) {  
            val prompt = buildPrompt(crowdStatus)  
            val response = callGeminiAPI(prompt)  
            parseResponse(response)  
        } 
    } 
     
    private fun buildPrompt(status: CrowdStatus): String {  
        val context = when (status.status) {  
            CrowdStatusEnum.EMPTY -> "The bus has plenty of empty seats."  
            CrowdStatusEnum.SEATED -> "The bus is filling up with most seats taken."  
            CrowdStatusEnum.STANDING -> "The bus is full with standing room only."  


---

## Page 43


            CrowdStatusEnum.FULL -> "The bus is at full capacity."  
        } 
         
        return """  
            You are a helpful travel assistant for rural college students in India.  
             
            Current bus status: $context  
            Crowd level: ${status.crowdLevel}%  
             
            Provide a brief, helpful travel tip (max 2 sentences) suggesting:  
            - Whether to wait for the bus or consider alternatives  
            - Any time -saving or comfort suggestions  
             
            Keep it simple, friendly, and under 100 words.  
        """.trimIndent()  
    } 
     
    private fun callGeminiAPI(prompt: String): String {  
        val request = Request.Builder()  
            .url("https://generativelanguage.googleapis.com/v1/models/gemini -
pro:generateContent?key=${BuildConfig.GEMINI_API_KEY}")  
            .post(  
                JSONObject().apply {  
                    put("contents", JSONArray().apply {  
                        put(JSONObject().apply {  
                            put("parts", JSONArray().apply {  
                                put(JSONObject().apply {  
                                    put("text", prompt)  
                                }) 
                            }) 
                        }) 


---

## Page 44


                    }) 
                }.toString().toRequestBody("application/json".toMediaType())  
            ) 
            .build()  
         
        client.newCall(request).execute().use { response -> 
            return response.body?.string() ?: ""  
        } 
    } 
     
    private fun parseResponse(jsonResponse: String): String {  
        return try {  
            val json = JSONObject(jsonResponse)  
            val candidates = json.getJSONArray("candidates")  
            val content = candidates.getJSONObject(0)  
                .getJSONObject("content")  
            val parts = content.getJSONArray("parts")  
            parts.getJSONObject(0).getString("text")  
        } catch (e: Exception) {  
            "Bus status updated. Plan your commute accordingly."  
        } 
    } 
} 
13.2 ViewModel Integration  
Kotlin  
// CrowdMeterViewModel.kt (AI Integration)  
class CrowdMeterViewModel(  
    private val geminiHelper: GeminiAPIHelper  
) : ViewModel() {  
     
    private val _aiTip = MutableLiveData<String>()  


---

## Page 45


    val aiTip: LiveData<String> = _aiTip  
     
    private val _aiLoading = MutableLiveData(false)  
    val aiLoading: LiveData<Boolean> = _aiLoading  
     
    private fun generateAITip(status: CrowdStatus) {  
        viewModelScope.launch {  
            _aiLoading.postValue(true)  
            try { 
                val tip = geminiHelper.generateTravelTip(status)  
                _aiTip.postValue(tip)  
            } catch (e: Exception) {  
                _aiTip.postValue(getDefaultTip(status))  
            } finally {  
                _aiLoading.postValue(false)  
            } 
        } 
    } 
     
    private fun getDefaultTip(status: CrowdStatus): String {  
        return when (status.status) {  
            CrowdStatusEnum.EMPTY ->  
                "  Bus has plenty of space. Good time to board!"  
            CrowdStatusEnum.SEATED ->  
                "  Bus is filling up. You may still get a seat if you're early."  
            CrowdStatusEnum.STANDING ->  
                "  Bus is crowded. Consider leaving earlier or check shared autos."  
            CrowdStatusEnum.FULL ->  
                "  Bus is at capacity. Check alternative transport options below."  
        } 
    } 


---

## Page 46


} 
 
14. OFFLINE CACHING STRATEGY  
14.1 Cache Architecture  
text 
┌─────────────────────────────────────────┐  
│          USER OPENS APP                  │  
└─────────────────────────────────────────┘  
                  │ 
                  ▼ 
        ┌──────────────────┐  
        │ Network Available?│  
        └──────────────────┘  
                  │ 
        ┌───────── ┴─────────┐  
        ▼                   ▼ 
     YES                  NO  
        │                   │  
        ▼                   ▼ 
┌──────────────────┐  ┌──────────────────┐  
│ Fetch from       │  │ Load from        │  
│ Firebase RTDB    │  │ Local Cache      │  
└──────────────────┘  └──────────────────┘  
        │                   │  
        ▼                   ▼ 
┌──────────────────┐  ┌──────────────────┐  
│ Update Cache     │  │ Show "Stale      │  
│ + Display        │  │  Data" Warning   │  
└──────────────────┘  └──────────────────┘  
14.2 Implementation  
Kotlin  


---

## Page 47


// OfflineCacheRepository.kt  
class OfflineCacheRepository(  
    private val firebaseDb: FirebaseDatabase,  
    private val cacheManager: CrowdCacheManager,  
    private val networkMonitor: NetworkMonitor  
) { 
     
    fun getCrowdStatus(routeId: String): Flow<Resource<CrowdStatus>> = flow {  
        // Emit loading state  
        emit(Resource.Loading())  
         
        // Check network availability  
        val isOnline = networkMonitor.isOnline.value ?: false  
         
        if (isOnline) {  
            // Try to fetch from Firebase  
            try { 
                firebaseDb.getReference("routes/$routeId/currentStatus")  
                    .get()  
                    .await()  
                    .getValue(CrowdStatus::class.java)  
                    ?.let { status -> 
                        // Cache for offline use  
                        cacheManager.save(routeId, status)  
                        emit(Resource.Success(status))  
                    } 
            } catch (e: Exception) {  
                // Fallback to cache  
                emitCachedData(routeId)  
            } 
        } else {  


---

## Page 48


            // Offline mode — use cache  
            emitCachedData(routeId)  
        } 
    } 
     
    private suspend fun FlowCollector<Resource<CrowdStatus>>.emitCachedData(  
        routeId: String  
    ) { 
        val cached = cacheManager.get(routeId)  
        if (cached != null) {  
            val isStale = cacheManager.isStale(routeId)  
            emit(Resource.Success(  
                cached.copy(isStale = isStale)  
            )) 
        } else {  
            emit(Resource.Error("No cached data available"))  
        } 
    } 
} 
 
sealed class Resource<T> {  
    class Loading<T> : Resource<T>()  
    data class Success<T>(val data: T) : Resource<T>()  
    data class Error<T>(val message: String) : Resource<T>()  
} 
14.3 UI Handling  
Kotlin  
// CrowdMeterActivity.kt (Offline UI)  
class CrowdMeterActivity : AppCompatActivity() {  
     
    override fun onCreate(savedInstanceState: Bundle?) {  


---

## Page 49


        super.onCreate(savedInstanceState)  
         
        viewModel.crowdStatus.observe(this) { resource -> 
            when (resource) {  
                is Resource.Loading -> { 
                    binding.progressBar.visibility = View.VISIBLE  
                } 
                is Resource.Success -> { 
                    binding.progressBar.visibility = View.GONE  
                    updateCrowdMeter(resource.data)  
                     
                    if (resource.data.isStale) {  
                        showStaleDataWarning(resource.data.lastUpdated)  
                    } 
                } 
                is Resource.Error -> { 
                    binding.progressBar.visibility = View.GONE  
                    showOfflineDialog()  
                } 
            } 
        } 
    } 
     
    private fun showStaleDataWarning(lastUpdated: Long) {  
        val age = (System.currentTimeMillis() - lastUpdated) / 60000 // minutes  
         
        binding.tvStaleWarning.apply {  
            visibility = View.VISIBLE  
            text = "    Last updated $age minutes ago (offline data)"  
            setBackgroundColor(ContextCompat.getColor(  
                context,  


---

## Page 50


                R.color.warning_yellow  
            )) 
        } 
    } 
} 
 
15. COMPLETE FOLDER STRUCTURE  
text 
VidyarthiBus/  
│ 
├── app/  
│   ├── src/ 
│   │   ├── main/  
│   │   │   ├── java/com/vidyarthi/bus/  
│   │   │   │   │  
│   │   │   │   ├── ui/ 
│   │   │   │   │   ├── splash/  
│   │   │   │   │   │   ├── SplashActivity.kt  
│   │   │   │   │   │   └── SplashViewModel.kt  
│   │   │   │   │   │  
│   │   │   │   │   ├── routes/  
│   │   │   │   │   │   ├── RouteSelectionActivity.kt  
│   │   │   │   │   │   ├── RouteSelectionViewModel.kt  
│   │   │   │   │   │   └── RouteAdapter.kt  
│   │   │   │   │   │  
│   │   │   │   │   ├── crowdmeter/  
│   │   │   │   │   │   ├── CrowdMeterActivity.kt  
│   │   │   │   │   │   ├── CrowdMeterViewModel.kt  
│   │   │   │   │   │   ├── CrowdMeterProgressBar.kt  
│   │   │   │   │   │   └── ReportCrowdBottomSheet.kt  


---

## Page 51


│   │   │   │   │   │  
│   │   │   │   │   ├── alternative/  
│   │   │   │   │   │   ├── AlternativeTransportFragment.kt  
│   │   │   │   │   │   ├── AlternativeTransportViewModel.kt  
│   │   │   │   │   │   └── AutoContactAdapter.kt  
│   │   │   │   │   │  
│   │   │   │   │   ├── favorites/  
│   │   │   │   │   │   ├── FavoritesActivity.kt  
│   │   │   │   │   │   └── FavoritesViewModel.kt  
│   │   │   │   │   │  
│   │   │   │   │   ├── settings/  
│   │   │   │   │   │   ├── SettingsActivity.kt  
│   │   │   │   │   │   └── SettingsViewModel.kt  
│   │   │   │   │   │  
│   │   │   │   │   └── common/  
│   │   │   │   │       ├── OfflineWarningDialog.kt  
│   │   │   │   │       └── BaseActivity.kt  
│   │   │   │   │  
│   │   │   │   ├── data/  
│   │   │   │   │   ├── model/  
│   │   │   │   │   │   ├── CrowdStatus.kt  
│   │   │   │   │   │   ├── CrowdReport.kt  
│   │   │   │   │   │   ├── Route.kt  
│   │   │   │   │   │   ├── AlternativeTransport.kt  
│   │   │   │   │   │   └── User.kt  
│   │   │   │   │   │  
│   │   │   │   │   ├── repository/  
│   │   │   │   │   │   ├── CrowdRepository.kt  
│   │   │   │   │   │   ├── RouteRepository.kt  
│   │   │   │   │   │   ├── AlternativeTransportRepository.kt  


---

## Page 52


│   │   │   │   │   │   └── OfflineCacheRepository.kt  
│   │   │   │   │   │  
│   │   │   │   │   └── remote/  
│   │   │   │   │       ├── FirebaseManager.kt  
│   │   │   │   │       └── GeminiAPIHelper.kt  
│   │   │   │   │  
│   │   │   │   ├── utils/  
│   │   │   │   │   ├── LocationProvider.kt  
│   │   │   │   │   ├── RouteGeofenceValidator.kt  
│   │   │   │   │   ├── CrowdCacheManager.kt  
│   │   │   │   │   ├── NetworkMonitor.kt  
│   │   │   │   │   ├── FavoritesManager.kt  
│   │   │   │   │   ├── Constants.kt  
│   │   │   │   │   └── Extensions.kt  
│   │   │   │   │  
│   │   │   │   └── di/  
│   │   │   │       ├── AppModule.kt  
│   │   │   │       ├── ViewModelModule.kt  
│   │   │   │       └── RepositoryModule.kt  
│   │   │   │  
│   │   │   ├── res/ 
│   │   │   │   ├── layout/  
│   │   │   │   │   ├── activity_splash.xml  
│   │   │   │   │   ├── activity_route_selection.xml  
│   │   │   │   │   ├── activity_crowd_meter.xml  
│   │   │   │   │   ├── activity_favorites.xml  
│   │   │   │   │   ├── activity_settings.xml  
│   │   │   │   │   ├── fragment_alternative_transport.xml  
│   │   │   │   │   ├── bottom_sheet_report_crowd.xml  
│   │   │   │   │   ├── dialog_offline_warning.xml  


---

## Page 53


│   │   │   │   │   ├── item_route.xml  
│   │   │   │   │   └── item_auto_contact.xml  
│   │   │   │   │  
│   │   │   │   ├── drawable/  
│   │   │   │   │   ├── ic_bus.xml  
│   │   │   │   │   ├── ic_report.xml  
│   │   │   │   │   ├── ic_star_filled.xml  
│   │   │   │   │   ├── ic_star_outline.xml  
│   │   │   │   │   ├── ic_phone.xml  
│   │   │   │   │   ├── crowd_meter_green.xml  
│   │   │   │   │   ├── crowd_meter_yellow.xml  
│   │   │   │   │   └── crowd_meter_red.xml  
│   │   │   │   │  
│   │   │   │   ├── values/  
│   │   │   │   │   ├── colors.xml  
│   │   │   │   │   ├── strings.xml  
│   │   │   │   │   ├── themes.xml  
│   │   │   │   │   └── dimens.xml  
│   │   │   │   │  
│   │   │   │   └── navigation/  
│   │   │   │       └── nav_graph.xml  
│   │   │   │  
│   │   │   ├── AndroidManifest.xml  
│   │   │   └── google -services.json  
│   │   │  
│   │   └── test/  
│   │       └── java/com/vidyarthi/bus/  
│   │           ├── viewmodel/  
│   │           │   ├── CrowdMeterViewModelTest.kt  
│   │           │   └── RouteSelectionViewModelTest.kt  


---

## Page 54


│   │           │  
│   │           ├── repository/  
│   │           │   └── CrowdRepositoryTest.kt  
│   │           │  
│   │           └── utils/  
│   │               └── GeofenceValidatorTest.kt  
│   │ 
│   ├── build.gradle (app -level)  
│   └── proguard -rules.pro  
│ 
├── firebase/  
│   ├── functions/  
│   │   ├── index.js  
│   │   └── package.json  
│   │ 
│   ├── database.rules.json  
│   └── firebase.json  
│ 
├── build.gradle (project -level)  
├── gradle.properties  
├── settings.gradle  
└── README.md  
 
16. DEPENDENCY CONFIGURATION  
16.1 Project -Level build.gradle  
gradle  
// build.gradle (Project)  
buildscript {  
    ext.kotlin_version = "1.9.20"  
    ext.hilt_version = "2.48"  
     


---

## Page 55


    repositories {  
        google()  
        mavenCentral()  
    } 
     
    dependencies {  
        classpath 'com.android.tools.build:gradle:8.1.4'  
        classpath "org.jetbrains.kotlin:kotlin -gradle -plugin:$kotlin_version"  
        classpath 'com.google.gms:google -services:4.4.0'  
        classpath "com.google.dagger:hilt -android -gradle -plugin:$hilt_version"  
    } 
} 
 
allprojects {  
    repositories {  
        google()  
        mavenCentral()  
    } 
} 
16.2 App -Level build.gradle  
gradle  
// build.gradle (app)  
plugins {  
    id 'com.android.application'  
    id 'kotlin -android'  
    id 'kotlin -kapt'  
    id 'com.google.gms.google -services'  
    id 'dagger.hilt.android.plugin'  
} 
 
android {  


---

## Page 56


    namespace 'com.vidyarthi.bus'  
    compileSdk 34  
     
    defaultConfig {  
        applicationId "com.vidyarthi.bus"  
        minSdk 26  
        targetSdk 34  
        versionCode 1  
        versionName "1.0.0"  
         
        // Gemini API Key  
        buildConfigField "String", "GEMINI_API_KEY", " \"${project.findProperty("GEMINI_API_KEY")} \"" 
    } 
     
    buildTypes {  
        release {  
            minifyEnabled true  
            shrinkResources true  
            proguardFiles getDefaultProguardFile('proguard -android -optimize.txt'), 'proguard -rules.pro'  
        } 
        debug {  
            minifyEnabled false  
        } 
    } 
     
    buildFeatures {  
        viewBinding true  
        buildConfig true  
    } 
     
    compileOptions {  


---

## Page 57


        sourceCompatibility JavaVersion.VERSION_17  
        targetCompatibility JavaVersion.VERSION_17  
    } 
     
    kotlinOptions {  
        jvmTarget = '17'  
    } 
} 
 
dependencies {  
    // Kotlin  
    implementation "org.jetbrains.kotlin:kotlin -stdlib:$kotlin_version"  
    implementation 'androidx.core:core -ktx:1.12.0'  
     
    // Android UI  
    implementation 'androidx.appcompat:appcompat:1.6.1'  
    implementation 'com.google.android.material:material:1.11.0'  
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'  
     
    // Lifecycle & ViewModel  
    implementation 'androidx.lifecycle:lifecycle -viewmodel -ktx:2.6.2'  
    implementation 'androidx.lifecycle:lifecycle -livedata -ktx:2.6.2'  
    implementation 'androidx.lifecycle:lifecycle -runtime -ktx:2.6.2'  
     
    // Navigation  
    implementation 'androidx.navigation:navigation -fragment -ktx:2.7.6'  
    implementation 'androidx.navigation:navigation -ui-ktx:2.7.6'  
     
    // Firebase  
    implementation platform('com.google.firebase:firebase -bom:32.7.0')  
    implementation 'com.google.firebase:firebase -database -ktx' 


---

## Page 58


    implementation 'com.google.firebase:firebase -auth -ktx' 
    implementation 'com.google.firebase:firebase -functions -ktx' 
     
    // Google Play Services - Location  
    implementation 'com.google.android.gms:play -services -location:21.0.1'  
     
    // Dependency Injection - Hilt 
    implementation "com.google.dagger:hilt -android:$hilt_version"  
    kapt "com.google.dagger:hilt -compiler:$hilt_version"  
     
    // Networking  
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'  
    implementation 'com.google.code.gson:gson:2.10.1'  
     
    // Coroutines  
    implementation 'org.jetbrains.kotlinx:kotlinx -coroutines -android:1.7.3'  
    implementation 'org.jetbrains.kotlinx:kotlinx -coroutines -play-services:1.7.3'  
     
    // Testing  
    testImplementation 'junit:junit:4.13.2'  
    testImplementation 'org.mockito:mockito -core:5.7.0'  
    testImplementation 'androidx.arch.core:core -testing:2.2.0'  
    testImplementation 'org.jetbrains.kotlinx:kotlinx -coroutines -test:1.7.3'  
     
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'  
    androidTestImplementation 'androidx.test.espresso:espresso -core:3.5.1'  
} 
 
17. AUTHENTICATION FLOW  
17.1 Firebase Anonymous Auth  
Kotlin  


---

## Page 59


// AuthManager.kt  
class AuthManager {  
     
    private val auth = FirebaseAuth.getInstance()  
     
    suspend fun ensureAuthenticated(): Result<FirebaseUser> {  
        return suspendCoroutine { continuation -> 
            val currentUser = auth.currentUser  
             
            if (currentUser != null) {  
                continuation.resume(Result.success(currentUser))  
            } else {  
                // Sign in anonymously  
                auth.signInAnonymously()  
                    .addOnSuccessListener { authResult -> 
                        authResult.user?.let {  
                            continuation.resume(Result.success(it))  
                        } 
                    } 
                    .addOnFailureListener { exception -> 
                        continuation.resume(Result.failure(exception))  
                    } 
            } 
        } 
    } 
     
    fun getUserId(): String? {  
        return auth.currentUser?.uid  
    } 
} 
17.2 Integration in Splash Screen  


---

## Page 60


Kotlin  
// SplashViewModel.kt  
class SplashViewModel(  
    private val authManager: AuthManager,  
    private val routeRepository: RouteRepository  
) : ViewModel() {  
     
    private val _navigationEvent = MutableLiveData<NavigationEvent>()  
    val navigationEvent: LiveData<NavigationEvent> = _navigationEvent  
     
    init {  
        viewModelScope.launch {  
            delay(1000) // Minimum splash duration  
             
            // Ensure user is authenticated  
            authManager.ensureAuthenticated()  
                .onSuccess {  
                    checkLastViewedRoute()  
                } 
                .onFailure {  
                    _navigationEvent.postValue(NavigationEvent.ShowError("Auth failed"))  
                } 
        } 
    } 
     
    private suspend fun checkLastViewedRoute() {  
        val lastRouteId = routeRepository.getLastViewedRoute()  
         
        if (lastRouteId != null) {  
            _navigationEvent.postValue(  
                NavigationEvent.NavigateToCrowdMeter(lastRouteId)  


---

## Page 61


            ) 
        } else {  
            _navigationEvent.postValue(  
                NavigationEvent.NavigateToRouteSelection  
            ) 
        } 
    } 
} 
 
sealed class NavigationEvent {  
    object NavigateToRouteSelection : NavigationEvent()  
    data class NavigateToCrowdMeter(val routeId: String) : NavigationEvent()  
    data class ShowError(val message: String) : NavigationEvent()  
} 
 
18. DATABASE SCHEMA  
18.1 Complete Firebase RTDB Schema  
JSON  
{ 
  "routes": {  
    "route_1a": {  
      "id": "route_1a",  
      "name": "Kengeri Loop",  
      "number": "1A",  
      "stops": [  
        "College Gate",  
        "Kengeri Main Road",  
        "Deepanjali Nagar",  
        "...more stops"  
      ], 
      "geofence": {  


---

## Page 62


        "coordinates": [  
          { "lat": 12.9716, "lng": 77.5946 },  
          { "lat": 12.9800, "lng": 77.6000 },  
          "...more coordinates"  
        ], 
        "bufferRadius": 500  
      }, 
      "currentStatus": {  
        "crowdLevel": 65,  
        "status": "STANDING",  
        "lastUpdated": 1704067200000,  
        "activeReports": 3  
      } 
    }, 
     
    "route_7b": {  
      "id": "route_7b",  
      "name": "Tumkur Highway",  
      "number": "7B",  
      "stops": ["..."],  
      "geofence": { "..." },  
      "currentStatus": { "..." }  
    } 
  }, 
   
  "reports": {  
    "report_abc123": {  
      "id": "report_abc123",  
      "routeId": "route_7b",  
      "status": "STANDING",  
      "timestamp": 1704067200000,  


---

## Page 63


      "expiryTime": 1704068100000,  
      "reporterId": "anonymous_user_xyz",  
      "location": {  
        "latitude": 12.9716,  
        "longitude": 77.5946,  
        "accuracy": 15.0  
      } 
    } 
  }, 
   
  "alternative_transport": {  
    "route_7b": {  
      "auto_001": {  
        "id": "auto_001",  
        "name": "Ravi Auto Services",  
        "phone": "+919876543210",  
        "rating": 4.2,  
        "usageCount": 42,  
        "verified": true,  
        "route": "Tumkur Highway"  
      }, 
      "auto_002": {  
        "id": "auto_002",  
        "name": "Kumar Shared Taxi",  
        "phone": "+919876543211",  
        "rating": 4.5,  
        "usageCount": 67,  
        "verified": true,  
        "route": "Tumkur Highway"  
      } 
    } 


---

## Page 64


  }, 
   
  "users": {  
    "anonymous_user_xyz": {  
      "userId": "anonymous_user_xyz",  
      "favoriteRoutes": ["route_7b", "route_1a"],  
      "reportCount": 15,  
      "lastActive": 1704067200000,  
      "createdAt": 1700000000000  
    } 
  }, 
   
  "metadata": {  
    "appVersion": "1.0.0",  
    "minSupportedVersion": "1.0.0",  
    "maintenanceMode": false,  
    "announcementMessage": null  
  } 
} 
 
19. API FLOW DIAGRAMS  
19.1 Report Submission Flow  
text 
┌──────────┐  
│  User    │  
│ on Bus   │  
└────┬─────┘  
     │ 
     │ 1. Tap "Report Crowd"  
     ▼ 
┌────────────────────────┐  


---

## Page 65


│ ReportCrowdBottomSheet │  
│ Select: STANDING       │  
└──────── ┬───────────────┘  
         │ 
         │ 2. Submit  
         ▼ 
┌────────────────────────┐  
│   LocationProvider     │  
│ getCurrentLocation()   │  
└──────── ┬───────────────┘  
         │ 
         │ 3. Return LatLng  
         ▼ 
┌────────────────────────┐  
│ RouteGeofenceValidator │  
│ isWithinRouteGeofence()│  
└──────── ┬───────────────┘  
         │ 
     ┌───┴───┐  
     │       │  
   Valid   Invalid  
     │       │  
     │       └──> Show Error Dialog  
     │ 
     │ 4. Valid location  
     ▼ 
┌────────────────────────┐  
│  CrowdRepository       │  
│ submitReport()         │  
└──────── ┬───────────────┘  
         │ 


---

## Page 66


         │ 5. Write to Firebase  
         ▼ 
┌────────────────────────┐  
│  Firebase RTDB         │  
│  /reports/{id}         │  
└──────── ┬───────────────┘  
         │ 
         │ 6. Trigger Cloud Function  
         ▼ 
┌────────────────────────┐  
│ updateRouteCrowdStatus │  
│ (Cloud Function)       │  
└──────── ┬───────────────┘  
         │ 
         │ 7. Calculate aggregate  
         │    crowd level  
         ▼ 
┌────────────────────────┐  
│  Firebase RTDB         │  
│  /routes/{id}/         │  
│   currentStatus        │  
└──────── ┬───────────────┘  
         │ 
         │ 8. Real -time sync  
         ▼ 
┌────────────────────────┐  
│ All listening clients  │  
│ ValueEventListener     │  
│ triggers                │  
└──────── ┬───────────────┘  
         │ 


---

## Page 67


         │ 9. Update UI  
         ▼ 
┌────────────────────────┐  
│   CrowdMeterActivity   │  
│   Progress bar updates │  
│   Color changes        │  
└────────────────────────┘  
19.2 Real -time Listener Flow  
text 
┌────────────────────────┐  
│   App Launches         │  
└──────── ┬───────────────┘  
         │ 
         ▼ 
┌────────────────────────┐  
│ User selects route     │  
└──────── ┬───────────────┘  
         │ 
         ▼ 
┌────────────────────────┐  
│ CrowdMeterViewModel    │  
│ observeRouteStatus()   │  
└──────── ┬───────────────┘  
         │ 
         ▼ 
┌────────────────────────┐  
│   CrowdRepository      │  
│ observeCrowdStatus()   │  
└──────── ┬───────────────┘  
         │ 
         │ Set up listener  


---

## Page 68


         ▼ 
┌────────────────────────┐  
│  Firebase RTDB         │  
│  addValueEventListener │  
│  on /routes/{id}/      │  
│      currentStatus     │  
└──────── ┬───────────────┘  
         │ 
         │ Initial snapshot  
         ▼ 
┌────────────────────────┐  
│ onDataChange()         │  
│ called with current    │  
│ crowd status           │  
└──────── ┬───────────────┘  
         │ 
         ▼ 
┌────────────────────────┐  
│ Cache data locally     │  
└──────── ┬───────────────┘  
         │ 
         ▼ 
┌────────────────────────┐  
│ Emit to LiveData       │  
└──────── ┬───────────────┘  
         │ 
         ▼ 
┌────────────────────────┐  
│ UI observes LiveData   │  
│ Updates crowd meter    │  
└────────────────────────┘  


---

## Page 69


         │ 
         │ When data changes  
         │ in Firebase...  
         ▼ 
┌────────────────────────┐  
│ onDataChange()         │  
│ called again           │  
│ (automatic push)       │  
└──────── ┬───────────────┘  
         │ 
         └──> Repeat from cache step  
 
20. TESTING STRATEGY  
20.1 Unit Tests  
Kotlin  
// CrowdMeterViewModelTest.kt  
@ExperimentalCoroutinesTest  
class CrowdMeterViewModelTest {  
     
    @get:Rule  
    val instantExecutorRule = InstantTaskExecutorRule()  
     
    @get:Rule  
    val coroutineRule = MainCoroutineRule()  
     
    private lateinit var viewModel: CrowdMeterViewModel  
    private lateinit var repository: CrowdRepository  
     
    @Before  
    fun setup() {  
        repository = mockk()  


---

## Page 70


        viewModel = CrowdMeterViewModel(repository)  
    } 
     
    @Test  
    fun `observeRouteStatus emits crowd status`() = runTest {  
        // Given  
        val routeId = "route_7b"  
        val expectedStatus = CrowdStatus(  
            crowdLevel = 65,  
            status = CrowdStatusEnum.STANDING,  
            lastUpdated = System.currentTimeMillis()  
        ) 
         
        coEvery { repository.observeCrowdStatus(routeId) } returns flowOf(expectedStatus)  
         
        // When  
        viewModel.observeRouteStatus(routeId)  
         
        // Then  
        assertEquals(expectedStatus, viewModel.crowdStatus.getOrAwaitValue())  
    } 
     
    @Test  
    fun `submitReport fails when location is invalid`() = runTest {  
        // Given  
        val report = CrowdReport(routeId = "route_7b", status = CrowdStatusEnum.FULL)  
        val invalidLocation = Location("test").apply {  
            latitude = 0.0  
            longitude = 0.0  
        } 
         


---

## Page 71


        coEvery { locationProvider.getCurrentLocation() } returns invalidLocation  
         
        // When  
        viewModel.submitCrowdReport(report)  
         
        // Then  
        assertTrue(viewModel.error.getOrAwaitValue().contains("near the bus route"))  
    } 
} 
20.2 Integration Tests  
Kotlin  
// CrowdRepositoryTest.kt  
@RunWith(AndroidJUnit4::class)  
class CrowdRepositoryIntegrationTest {  
     
    private lateinit var repository: CrowdRepository  
    private lateinit var firebaseDb: FirebaseDatabase  
     
    @Before  
    fun setup() {  
        // Use Firebase emulator for testing  
        firebaseDb = FirebaseDatabase.getInstance()  
        firebaseDb.useEmulator("10.0.2.2", 9000)  
         
        repository = CrowdRepository(firebaseDb, mockk())  
    } 
     
    @Test  
    fun `submitReport writes to Firebase and triggers status update`() = runTest {  
        // Given  
        val report = CrowdReport(  


---

## Page 72


            routeId = "test_route",  
            status = CrowdStatusEnum.FULL,  
            timestamp = System.currentTimeMillis()  
        ) 
         
        // When  
        repository.submitReport(report)  
         
        // Wait for Cloud Function to execute  
        delay(2000)  
         
        // Then  
        val status = repository.getCurrentStatus("test_route")  
        assertNotNull(status)  
        assertTrue(status.crowdLevel > 80)  
    } 
} 
20.3 UI Tests  
Kotlin  
// CrowdMeterActivityTest.kt  
@RunWith(AndroidJUnit4::class)  
class CrowdMeterActivityTest {  
     
    @get:Rule  
    val activityRule = ActivityScenarioRule(CrowdMeterActivity::class.java)  
     
    @Test  
    fun `crowd meter updates color when status changes`() {  
        // Setup mock ViewModel  
        val viewModel = mockk<CrowdMeterViewModel>()  
        val crowdStatus = MutableLiveData<CrowdStatus>()  


---

## Page 73


         
        every { viewModel.crowdStatus } returns crowdStatus  
         
        // Launch activity  
        activityRule.scenario.onActivity { activity -> 
            activity.viewModel = viewModel  
        } 
         
        // Emit FULL status  
        crowdStatus.postValue(CrowdStatus(  
            crowdLevel = 95,  
            status = CrowdStatusEnum.FULL  
        )) 
         
        // Verify progress bar is red  
        onView(withId(R.id.crowdMeterProgress))  
            .check(matches(withProgressBarColor(R.color.red_full)))  
    } 
} 
 
21. DEPLOYMENT GUIDE  
21.1 Pre -Deployment Checklist  
text 
□ All API keys configured in gradle.properties  
□ Firebase project created and google -services.json added  
□ Firebase Anonymous Auth enabled  
□ Firebase Realtime Database created with security rules  
□ Cloud Functions deployed  
□ ProGuard rules configured  
□ Version code and name updated  
□ APK size verified (< 10MB)  


---

## Page 74


□ All unit tests passing  
□ Manual testing on mid -range device completed  
□ Offline mode tested  
□ Location permission flow tested  
21.2 Firebase Setup Steps  
Step 1: Create Firebase Project  
Bash  
# Using Firebase CLI  
npm install -g firebase -tools  
firebase login  
firebase init  
Step 2: Configure Realtime Database  
Bash  
# In Firebase Console:  
1. Go to Realtime Database  
2. Create database in test mode  
3. Replace rules with database.rules.json  
4. Import initial route data (routes.json)  
Step 3: Deploy Cloud Functions  
Bash  
cd firebase/functions  
npm install  
firebase deploy --only functions  
Step 4: Enable Authentication  
Bash  
# In Firebase Console:  
1. Go to Authentication  
2. Enable Anonymous sign -in method  
21.3 APK Build Process  
Bash  
# Release build  


---

## Page 75


./gradlew assembleRelease  
 
# Check APK size  
ls -lh app/build/outputs/apk/release/app -release.apk  
 
# Expected output: ~8 -9 MB  
 
# Install on device for testing  
adb install app/build/outputs/apk/release/app -release.apk  
21.4 ProGuard Configuration  
proguard  
# proguard -rules.pro  
 
# Keep Firebase classes  
-keep class com.google.firebase.** { *; }  
-keep class com.google.android.gms.** { *; }  
 
# Keep data models  
-keep class com.vidyarthi.bus.data.model.** { *; }  
 
# OkHttp  
-dontwarn okhttp3.**  
-keep class okhttp3.** { *; }  
 
# Gson  
-keepattributes Signature  
-keep class com.google.gson.** { *; }  
 
# Keep location classes  
-keep class com.google.android.gms.location.** { *; }  
 


---

## Page 76


22. PERFORMANCE OPTIMIZATION  
22.1 App Launch Optimization  
Kotlin  
// SplashActivity.kt (Optimized)  
class SplashActivity : AppCompatActivity() {  
     
    override fun onCreate(savedInstanceState: Bundle?) {  
        // Use splash screen theme (no layout inflation)  
        setTheme(R.style.Theme_VidyarthiBus)  
         
        super.onCreate(savedInstanceState)  
         
        // Minimal UI — just brand logo in theme  
        // No setContentView() call  
         
        lifecycleScope.launch {  
            // Parallel initialization  
            val authDeferred = async { authManager.ensureAuthenticated() }  
            val routesDeferred = async { preloadFavoriteRoutes() }  
             
            authDeferred.await()  
            routesDeferred.await()  
             
            navigateToMain()  
            finish()  
        } 
    } 
     
    private suspend fun preloadFavoriteRoutes() {  
        // Warm up Firebase connection  
        FirebaseDatabase.getInstance()  


---

## Page 77


            .getReference(".info/connected")  
            .get()  
            .await()  
    } 
} 
22.2 Firebase Listener Optimization  
Kotlin  
// Efficient listener management  
class CrowdRepository {  
     
    private val activeListeners = mutableMapOf<String, ValueEventListener>()  
     
    fun observeCrowdStatus(routeId: String): Flow<CrowdStatus> = callbackFlow {  
        val listener = object : ValueEventListener {  
            override fun onDataChange(snapshot: DataSnapshot) {  
                snapshot.getValue(CrowdStatus::class.java)?.let {  
                    trySend(it)  
                } 
            } 
            override fun onCancelled(error: DatabaseError) {}  
        } 
         
        val ref = firebaseDb.getReference("routes/$routeId/currentStatus")  
        ref.addValueEventListener(listener)  
         
        // Store listener reference  
        activeListeners[routeId] = listener  
         
        awaitClose {  
            // Clean up when Flow is cancelled  
            ref.removeEventListener(listener)  


---

## Page 78


            activeListeners.remove(routeId)  
        } 
    } 
     
    fun cleanup() {  
        // Remove all listeners when app goes to background  
        activeListeners.forEach { (routeId, listener) -> 
            firebaseDb.getReference("routes/$routeId/currentStatus")  
                .removeEventListener(listener)  
        } 
        activeListeners.clear()  
    } 
} 
22.3 Image & Asset Optimization  
text 
drawable/  
├── ic_bus.xml (Vector - 2KB)  
├── ic_report.xml (Vector - 1.5KB)  
└── splash_logo.webp (WebP - 15KB max)  
 
# Convert all PNGs to WebP:  
find res/drawable -name "*.png" -exec cwebp -q 80 {} -o {}.webp \; 
 
23. SECURITY CONSIDERATIONS  
23.1 API Key Protection  
Kotlin  
// build.gradle  
android {  
    defaultConfig {  
        buildConfigField "String", "GEMINI_API_KEY",  
            "\"${project.findProperty("GEMINI_API_KEY")} \"" 


---

## Page 79


    } 
} 
 
// gradle.properties (NOT committed to Git)  
GEMINI_API_KEY=your_actual_api_key_here  
 
// .gitignore  
gradle.properties  
google -services.json  
23.2 Report Spam Prevention  
Kotlin  
// ReportValidator.kt  
class ReportValidator(private val context: Context) {  
     
    private val prefs = context.getSharedPreferences("report_limits", Context.MODE_PRIVATE)  
     
    fun canSubmitReport(userId: String): Boolean {  
        val lastReportTime = prefs.getLong("last_report_$userId", 0)  
        val timeSinceLastReport = System.currentTimeMillis() - lastReportTime  
         
        // Limit: 1 report per 5 minutes per user  
        return timeSinceLastReport > 5 * 60 * 1000  
    } 
     
    fun recordReport(userId: String) {  
        prefs.edit()  
            .putLong("last_report_$userId", System.currentTimeMillis())  
            .apply()  
    } 
} 
23.3 Firebase Security Rules (Enhanced)  


---

## Page 80


JSON  
{ 
  "rules": {  
    "reports": {  
      "$reportId": {  
        ".write": "auth != null &&  
                   !data.exists() &&  
                   newData.child('timestamp').val() <= now + 10000 &&  
                   root.child('users').child(auth.uid).child('lastReport').val() < now - 300000"  
      } 
    } 
  } 
} 
 
24. ACCEPTANCE CRITERIA  
ID Acceptance Criterion  Test Method  
AC-01 Crowd Meter updates for all users on the same route within 1 second  Manual: 2 devices, submit report, measure time  
AC-02 Location validation prevents reports outside 500m radius  Unit test + manual test outside route  
AC-03 Reports auto -expire after 15 minutes  Wait test + Cloud Function logs  
AC-04 App launches in under 2.5 seconds on mid -range device  Profiler measurement on Redmi Note 10  
AC-05 Empty state shows "No reports yet" message  UI test  
AC-06 Color changes: Green (<40%), Yellow (40 -80%), Red (>80%)  Unit test for ProgressBar color logic  
AC-07 Shared Auto numbers are tappable and open dialer  UI test with intent verification  
AC-08 AI tip displayed within 3 seconds of status load  Integration test with Gemini API mock  
AC-09 Offline mode shows cached data with "stale data" warning  Airplane mode test  
AC-10 APK size under 10MB  Build output verification  
AC-11 No crashes on network loss during report submission  Error handling test  
AC-12 Anonymous auth completes silently on first launch  Integration test  
 
25. FUTURE SCALABILITY PLAN  


---

## Page 81


25.1 Phase 1: Current MVP (Single College)  
text 
   1 college  
   10-15 bus routes  
   ~500 active students  
   Firebase Free Tier  
   Manual route data entry  
25.2 Phase 2: Multi -College Expansion  
text 
    Add college selection screen  
    Introduce college admin portal (web)  
    College -specific route management  
    Upgrade to Firebase Blaze Plan  
    Add college verification system  
Technical Changes:  
Kotlin  
// Updated data model  
data class Route(  
    val id: String,  
    val collegeId: String,  // New field  
    val name: String,  
    // ... rest of fields  
) 
 
// Firebase structure  
routes/  
  college_abc/  
    route_1a/  
      ... 
  college_xyz/  


---

## Page 82


    route_7b/  
      ... 
25.3 Phase 3: Advanced Features  
text 
        Push notifications when route goes "FULL"  
        Historical crowd analytics dashboard  
        Integration with college timetable  
        Voice -based crowd reporting  
        Gamification leaderboard  
        Driver -side app for real -time updates  
25.4 Phase 4: Smart Infrastructure Integration  
text 
      GPS tracker integration (if buses get equipped)  
      IoT seat sensors for automated crowd detection  
      Bluetooth beacon check -ins at bus stops  
      ML-based crowd prediction (time -of-day patterns)  
 
26. DEVELOPMENT TIMELINE  
Week 1 -2: Foundation  
•    Firebase project setup  
•    Project structure & folder setup  
•    MVVM architecture implementation  
•    Data models creation  
•    Firebase Realtime DB integration  
•    Anonymous authentication  
Week 3 -4: Core Features  
•    Splash & Route Selection screens  
•    Crowd Meter screen with real -time updates  
•    Report Crowd bottom sheet  
•    Location validation logic  


---

## Page 83


•    Auto -expiry Cloud Function  
Week 5: Secondary Features  
•    Alternative transport screen  
•    Favorites functionality  
•    Settings screen  
•    Offline caching  
Week 6: Polish & Testing  
•    UI refinements  
•    Gemini AI integration  
•    Performance optimization  
•    Unit tests  
•    Integration tests  
•    Manual testing  
Week 7 -8: Deployment  
•    Beta testing with 20 students  
•    Bug fixes  
•    Firebase security rules hardening  
•    Final APK build  
•    Deployment to college pilot group  
 
27. COLOR SCHEME & DESIGN TOKENS  
XML  
<!-- res/values/colors.xml --> 
<resources>  
    <!-- Brand Colors --> 
    <color name="primary">#1976D2</color>  
    <color name="primary_dark">#0D47A1</color>  
    <color name="accent">#FF9800</color>  
     
    <!-- Crowd Status Colors --> 


---

## Page 84


    <color name="green_empty">#4CAF50</color>  
    <color name="yellow_seated">#FFC107</color>  
    <color name="orange_standing">#FF9800</color>  
    <color name="red_full">#F44336</color>  
     
    <!-- UI Colors --> 
    <color name="background">#FFFFFF</color>  
    <color name="surface">#F5F5F5</color>  
    <color name="text_primary">#212121</color>  
    <color name="text_secondary">#757575</color>  
    <color name="divider">#BDBDBD</color>  
     
    <!-- Status Colors --> 
    <color name="warning_yellow">#FFF9C4</color>  
    <color name="error_red">#FFCDD2</color>  
    <color name="success_green">#C8E6C9</color>  
</resources>  
 
28. SAMPLE ROUTE DATA (Firebase Import)  
JSON  
{ 
  "routes": {  
    "route_1a": {  
      "id": "route_1a",  
      "name": "Kengeri Loop",  
      "number": "1A",  
      "stops": [  
        "College Main Gate",  
        "Kengeri Main Road",  
        "Deepanjali Nagar",  
        "Rajarajeshwari Nagar",  


---

## Page 85


        "Jnanabharathi",  
        "Vijayanagar",  
        "City Railway Station"  
      ], 
      "geofence": {  
        "coordinates": [  
          { "lat": 12.9081, "lng": 77.4977 },  
          { "lat": 12.9121, "lng": 77.5001 },  
          { "lat": 12.9201, "lng": 77.5145 },  
          { "lat": 12.9312, "lng": 77.5289 },  
          { "lat": 12.9456, "lng": 77.5412 },  
          { "lat": 12.9582, "lng": 77.5556 }  
        ], 
        "bufferRadius": 500  
      }, 
      "currentStatus": {  
        "crowdLevel": 0,  
        "status": "EMPTY",  
        "lastUpdated": 0,  
        "activeReports": 0  
      } 
    }, 
     
    "route_7b": {  
      "id": "route_7b",  
      "name": "Tumkur Highway",  
      "number": "7B",  
      "stops": [  
        "College Main Gate",  
        "Yeshwantpur",  
        "Jalahalli",  


---

## Page 86


        "Hesaraghatta Road",  
        "Tumkur Road Junction"  
      ], 
      "geofence": {  
        "coordinates": [  
          { "lat": 12.9081, "lng": 77.4977 },  
          { "lat": 12.9801, "lng": 77.5456 },  
          { "lat": 13.0201, "lng": 77.5889 }  
        ], 
        "bufferRadius": 500  
      }, 
      "currentStatus": {  
        "crowdLevel": 0,  
        "status": "EMPTY",  
        "lastUpdated": 0,  
        "activeReports": 0  
      } 
    } 
  }, 
   
  "alternative_transport": {  
    "route_7b": {  
      "auto_001": {  
        "id": "auto_001",  
        "name": "Ravi Auto Services",  
        "phone": "+919876543210",  
        "rating": 4.2,  
        "usageCount": 42,  
        "verified": true,  
        "route": "Tumkur Highway"  
      }, 


---

## Page 87


      "auto_002": {  
        "id": "auto_002",  
        "name": "Kumar Shared Taxi",  
        "phone": "+919876543211",  
        "rating": 4.5,  
        "usageCount": 67,  
        "verified": true,  
        "route": "Tumkur Highway"  
      } 
    } 
  } 
} 
 
29. TROUBLESHOOTING GUIDE  
Common Issues & Solutions  
Issue 1: Firebase RTDB Connection Timeout  
Symptom:  App shows "No reports yet" even when data exists  
Solution:  
Kotlin  
// Enable offline persistence  
FirebaseDatabase.getInstance().setPersistenceEnabled(true)  
 
// Check Firebase connection status  
val connectedRef = FirebaseDatabase.getInstance().getReference(".info/connected")  
connectedRef.addValueEventListener(object : ValueEventListener {  
    override fun onDataChange(snapshot: DataSnapshot) {  
        val connected = snapshot.getValue(Boolean::class.java) ?: false  
        Log.d("Firebase", "Connected: $connected")  
    } 
    override fun onCancelled(error: DatabaseError) {}  
}) 


---

## Page 88


Issue 2: Location Permission Denied  
Symptom:  "You must be near the bus route" always shows  
Solution:  
Kotlin  
// Check permission status  
if (ContextCompat.checkSelfPermission(  
        this,  
        Manifest.permission.ACCESS_FINE_LOCATION  
    ) != PackageManager.PERMISSION_GRANTED  
) { 
    // Request permission with rationale  
    if (shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {  
        showLocationRationaleDialog()  
    } else {  
        requestPermissions(  
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),  
            LOCATION_PERMISSION_CODE  
        ) 
    } 
} 
Issue 3: APK Size Exceeds 10MB  
Solution:  
gradle  
android {  
    buildTypes {  
        release {  
            minifyEnabled true  
            shrinkResources true  
             
            // Use APK splits  
            splits {  


---

## Page 89


                abi {  
                    enable true  
                    reset()  
                    include 'armeabi -v7a', 'arm64 -v8a' 
                } 
            } 
        } 
    } 
} 
 
30. MAINTENANCE & SUPPORT PLAN  
Daily Monitoring  
•    Check Firebase usage metrics  
•    Monitor Cloud Function execution logs  
•    Review user -reported issues  
Weekly Tasks  
•    Analyze crowd reporting patterns  
•    Verify auto -expiry function health  
•    Update alternative transport contacts if needed  
Monthly Tasks  
•    Review app crash reports  
•    Update route data if bus schedules change  
•    Optimize Firebase Realtime DB rules based on usage  
Quarterly Tasks  
•    Major feature releases  
•    Performance optimization review  
•    Security audit  
 
     FINAL CHECKLIST FOR DEVELOPERS  
Before considering the app  production -ready , verify:  


---

## Page 90


text 
□ All 8 screens implemented and tested  
□ Firebase RTDB real -time updates working (<1s latency)  
□ GPS validation prevents fake reports (500m check)  
□ Reports auto -expire after 15 minutes  
□ Offline mode caches last known status  
□ Gemini API generates travel tips successfully  
□ APK size under 10MB  
□ App launches under 2.5 seconds  
□ All acceptance criteria (AC -01 to AC -12) passing  
□ Anonymous authentication works silently  
□ Location permission flow is smooth  
□ Color -coded crowd meter updates correctly  
□ Alternative transport contacts are tappable  
□ Favorites persist across app restarts  
□ Settings screen allows cache clearing  
□ No memory leaks (LeakCanary verified)  
□ ProGuard rules prevent crashes in release build  
□ Firebase security rules prevent unauthorized writes  
□ Cloud Functions deploy successfully  
□ Unit tests coverage > 70%  
□ Manual testing on 3+ different devices completed  
□ README.md and documentation finalized  
 
       PROJECT SUMMARY  
Vidyarthi -Bus is a crowdsourced bus alert app  built with  Kotlin, Firebase Realtime Database, and 
Google Gemini AI . It empowers rural college students with real -time bus crowd visibility, location -
validated reporting, and AI -powered travel suggestions.  
Core Differentiators:  
•   Sub-second real -time updates  
•     GPS-validated crowd reports (500m geofence)  


---

## Page 91


•        Auto -expiring data (15 -min TTL)  
•        Offline -first architecture  
•          AI-generated travel tips  
•         Lightweight (<10MB APK)  
Impact:  
No student should miss an exam due to transport uncertainty. This app bridges the infrastructure gap 
in rural areas through  community intelligence , making transit predictable and equitable.  
 
     Document Metadata  
Document Version:  1.0 
Last Updated:  January 2025  
Authors:  Technical Architecture Team  
Target Audience:  Android Developers, Firebase Engineers, QA Teams  
Review Status:     Ready for Development  
 
End of SOP & Technical Blueprint  
This document is production -ready and contains everything needed to build Vidyarthi -Bus without 
additional clarification. All architecture decisions, code samples, and implementation details are 
deployment -grade.  
 