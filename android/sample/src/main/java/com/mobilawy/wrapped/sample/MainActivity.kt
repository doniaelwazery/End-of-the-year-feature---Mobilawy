package com.mobilawy.wrapped.sample

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mobilawy.wrapped.WrappedBanner
import com.mobilawy.wrapped.WrappedConfig
import com.mobilawy.wrapped.WrappedCover
import com.mobilawy.wrapped.WrappedData

/**
 * Demo host app. Shows how the real Mobilawy app should wire the feature:
 * the same banner on Home and on More, opening the Wrap-up with the user's data.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { SampleApp() }
    }
}

@Composable
private fun SampleApp() {
    val context = LocalContext.current
    var sampleFile by rememberSaveable { mutableStateOf("wrapped_full.json") }
    var isMoreTab by rememberSaveable { mutableStateOf(false) }
    var showWrapUp by rememberSaveable { mutableStateOf(false) }
    // The real app already knows if the KM card should show.
    var showsKm by rememberSaveable { mutableStateOf(true) }

    // In the real app: fetch from the API, then WrappedData.decode(json).
    val data = remember(sampleFile) {
        WrappedData.decode(context.assets.open(sampleFile).bufferedReader().use { it.readText() })
    }
    val config = remember {
        WrappedConfig(onEvent = {
            // Forward to your analytics SDK here.
            Log.d("Wrap-up", it.toString())
        })
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFFF1F2F2))
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            val banner: @Composable (Dp) -> Unit = { height ->
                WrappedBanner(data = data, onClick = { showWrapUp = true }, height = height, config = config)
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (isMoreTab) {
                    MoreScreen { banner(98.dp) }
                } else {
                    Column(Modifier.fillMaxSize().padding(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        BasicText("Home", Modifier.padding(horizontal = 20.dp), style = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold))
                        Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SampleChip("Heavy user", sampleFile == "wrapped_full.json") { sampleFile = "wrapped_full.json" }
                            SampleChip("Light user", sampleFile == "wrapped_minimal.json") { sampleFile = "wrapped_minimal.json" }
                        }
                        if (showsKm) {
                            HomeCarousel(banner = { banner(CarouselCardHeight) }, onDismissKm = { showsKm = false })
                        } else {
                            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                                banner(98.dp)
                                SampleChip("Show the KM card again", false) { showsKm = true }
                            }
                        }
                        BasicText(
                            "This screen stands in for Mobilawy Home. Pick a sample user, then tap the banner here or in More.",
                            Modifier.padding(horizontal = 20.dp),
                            style = TextStyle(fontSize = 13.sp, color = Color(0xFF5B6475)),
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth().background(Color.White)) {
                SampleTab("Home", !isMoreTab, Modifier.weight(1f)) { isMoreTab = false }
                SampleTab("More", isMoreTab, Modifier.weight(1f)) { isMoreTab = true }
            }
        }
        WrappedCover(isPresented = showWrapUp, data = data, onClose = { showWrapUp = false }, config = config)
    }
}

@Composable
private fun SampleChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .border(1.dp, Color(0xFF0C479D), RoundedCornerShape(20.dp))
            .background(if (selected) Color(0xFF0C479D) else Color.Transparent, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        BasicText(label, style = TextStyle(fontSize = 14.sp, color = if (selected) Color.White else Color(0xFF0C479D)))
    }
}

@Composable
private fun SampleTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.clickable(onClick = onClick).padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
        BasicText(
            label,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) Color(0xFF0C479D) else Color(0xFF6B7280),
            ),
        )
    }
}
