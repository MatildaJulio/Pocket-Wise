package com.example.malawiserviceconnect1.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.R
import com.example.malawiserviceconnect1.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onTimeout: () -> Unit,
    isDarkMode: Boolean = false
) {
    LaunchedEffect(Unit) {
        delay(1200L)
        onTimeout()
    }

    val bg = if (isDarkMode) NavyDeep else SoftIceBlue
    val titleColor = if (isDarkMode) White else DarkText
    val subColor = if (isDarkMode) SoftIceBlue else BlueMedium

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.msc_logo),
                contentDescription = "Malawi Service Connect Logo",
                modifier = Modifier.size(130.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Malawi Service Connect",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Connecting Communities & Professionals",
                fontSize = 14.sp,
                color = PumpkinOrange,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(36.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = if (isDarkMode) AccentBlue else NavyDark,
                strokeWidth = 3.dp
            )
        }
    }
}
