package com.mobilawy.wrapped.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF0C479D)
private val Page = Color(0xFFF1F2F2)
private val Grey = Color(0xFF6B7280)
private val Card = RoundedCornerShape(12.dp)

/**
 * Stands in for Mobilawy's More tab (the user profile). It shows where the banner
 * goes: under the user card, above "General", with 24dp around it.
 */
@Composable
internal fun MoreScreen(banner: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        UserCard()
        banner()
        Section("General", listOf("My vehicles", "Maintenance logs", "Spare Parts"))
        Column(
            Modifier.fillMaxWidth().background(Blue, Card).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Label("Find Your Perfect Oil", 15.sp, Color.White, FontWeight.SemiBold)
            Label("Find the right oil match for your car.", 13.sp, Color.White)
        }
        Section("Settings", listOf("Notifications", "Change Language", "Terms & Conditions", "Privacy Policy"))
    }
}

@Composable
private fun UserCard() {
    Row(
        Modifier.fillMaxWidth().background(Color.White, Card).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            Modifier.size(68.dp).background(Page, CircleShape).border(2.dp, Blue, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Label("MR", 22.sp, Blue, FontWeight.SemiBold)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Label("Mohamad Rashed", 16.sp, Blue, FontWeight.SemiBold)
            Label("01000000000", 14.sp, Grey)
            Box(Modifier.background(Color(0xFFD9B560), CircleShape).padding(horizontal = 10.dp, vertical = 3.dp)) {
                Label("Gold", 11.sp, Color.Black, FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun Section(title: String, rows: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Label(title, 14.sp, Color.Black, FontWeight.SemiBold)
        Column(Modifier.fillMaxWidth().background(Color.White, Card)) {
            for (row in rows) {
                Row(
                    Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Label(row, 14.sp, Color.Black)
                    Label("\u203A", 22.sp, Grey)
                }
            }
        }
    }
}

@Composable
private fun Label(text: String, size: TextUnit, color: Color, weight: FontWeight = FontWeight.Normal) {
    BasicText(text, style = TextStyle(fontSize = size, color = color, fontWeight = weight))
}
