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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mobilawy.wrapped.WrappedBanner
import com.mobilawy.wrapped.WrappedConfig
import com.mobilawy.wrapped.WrappedCover
import com.mobilawy.wrapped.WrappedData
import com.mobilawy.wrapped.WrappedEvent

/**
 * Demo host app. Shows how the real Mobilawy app should wire the feature:
 * a banner on Home that opens the Wrap-up with the user's data.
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
    var showWrapUp by rememberSaveable { mutableStateOf(false) }
    // The real app should store this per user (e.g. DataStore), so the banner stays small.
    var isAnswered by rememberSaveable { mutableStateOf(false) }

    // In the real app: fetch from the API, then WrappedData.decode(json).
    val data = remember(sampleFile) {
        WrappedData.decode(context.assets.open(sampleFile).bufferedReader().use { it.readText() })
    }
    val config = remember {
        WrappedConfig(onEvent = {
            // Forward to your analytics SDK here.
            Log.d("Wrap-up", it.toString())
            if (it is WrappedEvent.QuizAnswered) isAnswered = true
        })
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFFF1F2F2))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            BasicText("Home", style = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SampleChip("Heavy user", sampleFile == "wrapped_full.json") { sampleFile = "wrapped_full.json" }
                SampleChip("Light user", sampleFile == "wrapped_minimal.json") { sampleFile = "wrapped_minimal.json" }
            }
            WrappedBanner(data = data, onClick = { showWrapUp = true }, isAnswered = isAnswered, config = config)
            if (isAnswered) SampleChip("Reset the quiz state", false) { isAnswered = false }
            BasicText(
                "This screen stands in for Mobilawy Home. Pick a sample user, then tap the banner.",
                style = TextStyle(fontSize = 13.sp, color = Color(0xFF5B6475)),
            )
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
