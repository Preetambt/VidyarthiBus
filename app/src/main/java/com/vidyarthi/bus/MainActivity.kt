package com.vidyarthi.bus

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.location.LocationServices
import com.vidyarthi.bus.data.AlternativeTransport
import com.vidyarthi.bus.data.CrowdSnapshot
import com.vidyarthi.bus.data.CrowdStatus
import com.vidyarthi.bus.data.FirebaseBusRepository
import com.vidyarthi.bus.data.Route
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: VidyarthiBusViewModel by viewModels {
        VidyarthiBusViewModelFactory(FirebaseBusRepository(this))
    }
    private val locationClient by lazy { LocationServices.getFusedLocationProviderClient(this) }
    private var pendingReportLevel: Int? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingReportLevel?.let { submitReportWithLocation(it) }
        } else {
            toast("Location permission is needed for validated reports.")
        }
        pendingReportLevel = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderSplash()
        viewModel.start()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (state.selectedRoute == null) {
                        renderRouteSelection(state.routes, state.searchQuery, state.favoriteRouteIds, state.isLoading)
                    } else {
                        renderCrowdMeter(state.selectedRoute, state.crowd, state.alternatives, state.lastKnownStale)
                    }
                    state.message?.let {
                        toast(it)
                        viewModel.consumeMessage()
                    }
                }
            }
        }
    }

    private fun renderSplash() {
        setContentView(
            vertical {
                gravity = Gravity.CENTER
                setBackgroundColor(color(R.color.primary))
                addView(text("Vidyarthi-Bus", 30, Color.WHITE, bold = true))
                addView(text("Crowdsourced Bus Alert", 16, Color.WHITE))
                addView(ProgressBar(this@MainActivity).apply {
                    indeterminateTintList = ColorStateList.valueOf(Color.WHITE)
                    layoutParams = margins(width = 72, height = 72, top = 28)
                })
            }
        )
    }

    private fun renderRouteSelection(
        routes: List<Route>,
        query: String,
        favoriteIds: Set<String>,
        loading: Boolean
    ) {
        val filtered = routes
            .filter { route ->
                query.isBlank() ||
                    route.number.contains(query, ignoreCase = true) ||
                    route.name.contains(query, ignoreCase = true)
            }
            .sortedWith(compareByDescending<Route> { favoriteIds.contains(it.id) }.thenBy { it.number })

        setContentView(screen {
            addView(header("Select Your Route", "ABC Engineering College"))
            val search = EditText(this@MainActivity).apply {
                hint = "Search routes"
                setSingleLine(true)
                setText(query)
                setPadding(dp(14), dp(8), dp(14), dp(8))
                background = ContextCompat.getDrawable(this@MainActivity, R.drawable.card_bg)
                layoutParams = margins(top = 18)
                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                        viewModel.search(s?.toString().orEmpty())
                    }
                    override fun afterTextChanged(s: Editable?) = Unit
                })
                setSelection(text.length)
            }
            addView(search)

            if (loading) {
                addView(text("Loading routes...", 16, color(R.color.text_secondary)).apply {
                    layoutParams = margins(top = 24)
                })
            } else {
                filtered.forEach { route ->
                    addView(routeCard(route, favoriteIds.contains(route.id)))
                }
            }
        })
    }

    private fun renderCrowdMeter(
        route: Route,
        crowd: CrowdSnapshot,
        alternatives: List<AlternativeTransport>,
        stale: Boolean
    ) {
        val status = if (stale) CrowdStatus.EMPTY else crowd.enumStatus
        val statusColor = if (stale) color(R.color.text_secondary) else crowdColor(status)
        val currentLevel = if (crowd.lastUpdated == 0L || stale) 0 else crowd.crowdLevel

        setContentView(screen {
            addView(horizontal {
                gravity = Gravity.CENTER_VERTICAL
                addView(actionButton("Back", secondary = true) { viewModel.clearSelectedRoute() })
                addView(text("Route ${route.number}", 22, color(R.color.text_primary), bold = true).apply {
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).also {
                        it.marginStart = dp(12)
                    }
                })
            })

            addView(card {
                addView(text("${route.name} crowd meter", 21, color(R.color.text_primary), bold = true))
                addView(ProgressBar(this@MainActivity, null, android.R.attr.progressBarStyleHorizontal).apply {
                    max = 100
                    progress = currentLevel
                    progressTintList = ColorStateList.valueOf(statusColor)
                    progressBackgroundTintList = ColorStateList.valueOf(Color.rgb(230, 230, 230))
                    layoutParams = margins(height = dp(18), top = 18)
                })
                
                val statusText = if (stale) "No fresh data" else "${statusIcon(status)} ${status.label}"
                val levelText = if (stale) "" else " - $currentLevel%"
                
                addView(text("$statusText$levelText", 20, statusColor, bold = true).apply {
                    layoutParams = margins(top = 12)
                })
                addView(text(lastUpdatedText(crowd, stale), 14, color(R.color.text_secondary)).apply {
                    layoutParams = margins(top = 8)
                })
                addView(text(tipFor(if (stale) CrowdStatus.EMPTY else status), 15, color(R.color.text_primary)).apply {
                    layoutParams = margins(top = 16)
                })

                // INTERACTIVE SLIDER REPORTING
                addView(text("Report Current Crowd", 16, color(R.color.text_primary), bold = true).apply {
                    layoutParams = margins(top = 24)
                })

                val liveInfoText = text("Move slider to adjust level", 15, color(R.color.text_secondary)).apply {
                    gravity = Gravity.CENTER
                    layoutParams = margins(top = 8)
                }
                addView(liveInfoText)

                val reportSlider = SeekBar(this@MainActivity).apply {
                    max = 100
                    progress = if (stale) 0 else crowd.crowdLevel
                    
                    val updateText = { level: Int ->
                        val s = CrowdStatus.fromLevel(level)
                        liveInfoText.text = "${statusIcon(s)} ${s.label} ($level%)"
                        liveInfoText.setTextColor(crowdColor(s))
                        progressTintList = ColorStateList.valueOf(crowdColor(s))
                        thumbTintList = ColorStateList.valueOf(crowdColor(s))
                    }
                    
                    updateText(progress)

                    setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                            if (fromUser) updateText(p)
                        }
                        override fun onStartTrackingTouch(s: SeekBar?) {}
                        override fun onStopTrackingTouch(s: SeekBar?) {}
                    })
                    layoutParams = margins(top = 12, bottom = 12)
                }
                addView(reportSlider)

                addView(horizontal {
                    layoutParams = margins(top = 8)
                    addView(actionButton("Submit Report") { 
                        requestReport(reportSlider.progress) 
                    }.apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    })
                    addView(View(this@MainActivity).apply { layoutParams = margins(width = dp(8)) })
                    addView(actionButton("FULL", secondary = true) { 
                        requestReport(100) 
                    }.apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.4f)
                        setBackgroundResource(R.drawable.button_full)
                        setTextColor(Color.WHITE)
                    })
                })
            })

            addView(card {
                addView(text("Stops", 18, color(R.color.text_primary), bold = true))
                route.stops.forEachIndexed { index, stop ->
                    addView(text("${index + 1}. $stop", 15, color(R.color.text_primary)).apply {
                        layoutParams = margins(top = 8)
                    })
                }
            })

            addView(card {
                addView(text("Alternative transport", 18, color(R.color.text_primary), bold = true))
                if (alternatives.isEmpty()) {
                    addView(text("No verified contacts available yet.", 15, color(R.color.text_secondary)).apply {
                        layoutParams = margins(top = 8)
                    })
                } else {
                    alternatives.forEach { addView(transportRow(it)) }
                }
            })

            addView(actionButton("Clear local cache", secondary = true) { viewModel.clearCache() }.apply {
                layoutParams = margins(top = 8, bottom = 20)
            })
        })
    }

    private fun routeCard(route: Route, favorite: Boolean): View = card {
        setOnClickListener { viewModel.selectRoute(route) }
        addView(horizontal {
            gravity = Gravity.CENTER_VERTICAL
            addView(text("Bus", 13, Color.WHITE, bold = true).apply {
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.circle_primary)
                layoutParams = margins(width = 48, height = 48, right = 14)
            })
            addView(vertical {
                addView(text("Route ${route.number} - ${route.name}", 17, color(R.color.text_primary), bold = true))
                addView(text("${route.stops.size} stops", 14, color(R.color.text_secondary)).apply {
                    layoutParams = margins(top = 4)
                })
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(actionButton(if (favorite) "Saved" else "Save", secondary = true) {
                viewModel.toggleFavorite(route)
            })
        })
    }

    private fun transportRow(transport: AlternativeTransport): View = vertical {
        layoutParams = margins(top = 12)
        addView(text(transport.name, 16, color(R.color.text_primary), bold = true))
        addView(text("${transport.phone}  Rating ${transport.rating}  ${if (transport.verified) "Verified" else "Unverified"}", 14, color(R.color.text_secondary)).apply {
            layoutParams = margins(top = 4)
        })
        addView(actionButton("Call") {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${transport.phone}")))
        }.apply { layoutParams = margins(top = 8) })
    }

    private fun showReportDialog() {
        val container = vertical {
            setPadding(dp(24), dp(16), dp(24), dp(16))
            
            val statusDisplay = text("${statusIcon(CrowdStatus.EMPTY)} ${CrowdStatus.EMPTY.label} (0%)", 20, crowdColor(CrowdStatus.EMPTY), bold = true).apply {
                gravity = Gravity.CENTER
                layoutParams = margins(bottom = 20)
            }
            addView(statusDisplay)
            
            val seekBar = SeekBar(this@MainActivity).apply {
                max = 100
                progress = 0
                
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                        val status = CrowdStatus.fromLevel(p)
                        statusDisplay.text = "${statusIcon(status)} ${status.label} ($p%)"
                        statusDisplay.setTextColor(crowdColor(status))
                        progressTintList = ColorStateList.valueOf(crowdColor(status))
                        thumbTintList = ColorStateList.valueOf(crowdColor(status))
                    }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
            }
            addView(seekBar)
        }

        AlertDialog.Builder(this)
            .setTitle("Adjust Crowd Level")
            .setView(container)
            .setPositiveButton("Submit") { _, _ ->
                val progress = (container.getChildAt(1) as SeekBar).progress
                requestReport(progress)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun requestReport(level: Int) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            submitReportWithLocation(level)
        } else {
            pendingReportLevel = level
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun submitReportWithLocation(level: Int) {
        lifecycleScope.launch {
            val location: Location? = runCatching { locationClient.lastLocation.await() }.getOrNull()
            viewModel.report(level, location)
        }
    }

    private fun screen(content: LinearLayout.() -> Unit): View =
        ScrollView(this).apply {
            setBackgroundColor(color(R.color.surface))
            addView(vertical {
                setPadding(dp(18), dp(22), dp(18), dp(22))
                content()
            })
        }

    private fun header(title: String, subtitle: String): View = vertical {
        addView(text("Vidyarthi-Bus", 15, color(R.color.primary), bold = true))
        addView(text(title, 28, color(R.color.text_primary), bold = true).apply {
            layoutParams = margins(top = 5)
        })
        addView(text(subtitle, 15, color(R.color.text_secondary)).apply {
            layoutParams = margins(top = 4)
        })
    }

    private fun card(content: LinearLayout.() -> Unit): LinearLayout =
        vertical {
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.card_bg)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = margins(top = 16)
            content()
        }

    private fun actionButton(label: String, secondary: Boolean = false, onClick: () -> Unit): TextView =
        text(label, 15, if (secondary) color(R.color.text_primary) else Color.WHITE, bold = true).apply {
            gravity = Gravity.CENTER
            setBackgroundResource(if (secondary) R.drawable.button_secondary else R.drawable.button_primary)
            setOnClickListener { onClick() }
            minHeight = dp(44)
            setPadding(dp(14), dp(8), dp(14), dp(8))
        }

    private fun vertical(content: LinearLayout.() -> Unit = {}): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            content()
        }

    private fun horizontal(content: LinearLayout.() -> Unit = {}): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            content()
        }

    private fun text(value: String, sp: Int, textColor: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = sp.toFloat()
            setTextColor(textColor)
            includeFontPadding = true
            if (bold) typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

    private fun margins(
        width: Int = ViewGroup.LayoutParams.MATCH_PARENT,
        height: Int = ViewGroup.LayoutParams.WRAP_CONTENT,
        left: Int = 0,
        top: Int = 0,
        right: Int = 0,
        bottom: Int = 0
    ): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(width, height).apply {
            setMargins(left, top, right, bottom)
        }

    private fun color(id: Int): Int = ContextCompat.getColor(this, id)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun toast(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()

    private fun crowdColor(status: CrowdStatus): Int = when (status) {
        CrowdStatus.EMPTY -> color(R.color.green_empty)
        CrowdStatus.SEATED -> color(R.color.yellow_seated)
        CrowdStatus.STANDING -> color(R.color.orange_standing)
        CrowdStatus.FULL -> color(R.color.red_full)
    }

    private fun statusIcon(status: CrowdStatus): String = when (status) {
        CrowdStatus.EMPTY -> "E"
        CrowdStatus.SEATED -> "S"
        CrowdStatus.STANDING -> "!"
        CrowdStatus.FULL -> "X"
    }

    private fun lastUpdatedText(crowd: CrowdSnapshot, stale: Boolean): String {
        if (crowd.lastUpdated == 0L) return "No reports yet"
        val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(crowd.lastUpdated))
        return if (stale) "Last known at $time - stale" else "Updated at $time"
    }

    private fun tipFor(status: CrowdStatus): String = when (status) {
        CrowdStatus.EMPTY -> "Travel tip: Seats are likely available. Stay ready near your stop."
        CrowdStatus.SEATED -> "Travel tip: Board normally, but keep an alternate contact handy."
        CrowdStatus.STANDING -> "Travel tip: Bus is filling up. Leave early or coordinate with classmates."
        CrowdStatus.FULL -> "Travel tip: Arrange shared auto now and avoid waiting blindly."
    }
}
