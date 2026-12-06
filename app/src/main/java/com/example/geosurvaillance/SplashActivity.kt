package com.example.geosurvaillance

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.geosurvaillance.ui.theme.GeoGreenPrimary
import kotlinx.coroutines.delay

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SplashScreenContent(
                onSplashFinished = {
                    startActivity(Intent(this, LandingActivity::class.java))
                    finish()
                }
            )
        }
    }
}

@Composable
fun SplashScreenContent(onSplashFinished: () -> Unit) {
    var phase by remember { mutableStateOf(0) }

    val iconOffsetX by animateDpAsState(
        targetValue = if (phase == 0) (-150).dp else 0.dp,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "iconOffsetX"
    )

    val showBrandText = phase >= 2

    LaunchedEffect(Unit) {
        delay(120)
        phase = 1
        delay(750)
        phase = 2
        delay(1150)
        onSplashFinished()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.offset(x = iconOffsetX)
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = "Logo GeoSurveillance",
                tint = if (phase >= 2) GeoGreenPrimary else GeoGreenPrimary.copy(alpha = 0.55f),
                modifier = Modifier.size(44.dp)
            )

            AnimatedVisibility(
                visible = showBrandText,
                enter = fadeIn(tween(450)) + expandHorizontally(tween(450)),
                exit = fadeOut()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "GeoSurveillance",
                        color = GeoGreenPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.2.sp
                    )
                }
            }
        }
    }
}