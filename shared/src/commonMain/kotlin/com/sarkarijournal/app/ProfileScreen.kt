package com.sarkarijournal.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(BrandColors.Background)) {
        Row(
            Modifier.fillMaxWidth().background(BrandColors.Yellow).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { JournalIcon(icon = SJIcon.Back) }
            Text("Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = BrandColors.Black)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandColors.White)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(84.dp).background(BrandColors.LightYellow, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        JournalIcon(icon = SJIcon.Profile, color = BrandColors.GoldText, size = 42.dp)
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Your Profile", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                        color = BrandColors.Black)
                    Text("Account details coming soon", fontSize = 13.sp, color = BrandColors.Gray)
                }
            }
            Spacer(Modifier.height(24.dp))
            ProfileGroup("ACCOUNT", listOf("Edit Profile", "Exam Interests"))
            Spacer(Modifier.height(20.dp))
            ProfileGroup("PREFERENCES", listOf("Notification Preferences", "Language Settings"))
            Spacer(Modifier.height(20.dp))
            ProfileGroup("SUPPORT & INFORMATION", listOf("Help & Support", "Privacy Policy", "Terms & Conditions"))
            Spacer(Modifier.height(24.dp))
            OutlinedButton(onClick = {}, enabled = false,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)) { Text("Logout") }
            Spacer(Modifier.height(16.dp))
            Text("Sarkari Journal", Modifier.align(Alignment.CenterHorizontally),
                fontSize = 13.sp, color = BrandColors.Gray)
        }
    }
}

@Composable
private fun ProfileGroup(title: String, options: List<String>) {
    Text(title, Modifier.padding(start = 4.dp, bottom = 10.dp),
        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandColors.Gray)
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BrandColors.White)) {
        Column {
            options.forEachIndexed { index, option ->
                Row(Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(option, Modifier.weight(1f), fontSize = 15.sp, color = BrandColors.Black)
                    Text("›", fontSize = 24.sp, color = BrandColors.Gray)
                }
                if (index < options.lastIndex) {
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = BrandColors.Background)
                }
            }
        }
    }
}