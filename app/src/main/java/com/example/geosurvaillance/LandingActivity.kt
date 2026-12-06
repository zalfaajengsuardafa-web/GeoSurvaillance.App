package com.example.geosurvaillance

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.geosurvaillance.data.SessionManager
import com.example.geosurvaillance.model.GeoDummyData
import com.example.geosurvaillance.model.RiskLevel
import com.example.geosurvaillance.model.SurveillancePoint
import com.example.geosurvaillance.ui.components.*
import com.example.geosurvaillance.ui.theme.*
import kotlinx.coroutines.launch
import org.maplibre.android.geometry.LatLng

class LandingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initMapEngine(this)

        setContent {
            val isLoggedIn = SessionManager.isLoggedIn(this)
            LandingScreenContent(
                isLoggedIn = isLoggedIn,
                onOpenInteractiveMap = { pointId ->
                    val intent = Intent(this, MapActivity::class.java).apply {
                        if (pointId != null) putExtra("SELECTED_POINT_ID", pointId)
                    }
                    startActivity(intent)
                },
                onLoginClick = {
                    if (SessionManager.isLoggedIn(this)) {
                        startActivity(Intent(this, MainActivity::class.java))
                    } else {
                        startActivity(Intent(this, LoginActivity::class.java))
                    }
                },
                onBottomTabClick = { tabIndex ->
                    when (tabIndex) {
                        0 -> { /* Sudah di Beranda Publik */ }
                        1 -> startActivity(Intent(this, MapActivity::class.java))
                        2, 3 -> {
                            if (SessionManager.isLoggedIn(this)) {
                                startActivity(Intent(this, MainActivity::class.java).apply {
                                    putExtra("INITIAL_TAB", tabIndex)
                                })
                            } else {
                                startActivity(Intent(this, LoginActivity::class.java).apply {
                                    putExtra("TARGET_TAB", tabIndex)
                                })
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun LandingScreenContent(
    isLoggedIn: Boolean,
    onOpenInteractiveMap: (String?) -> Unit,
    onLoginClick: () -> Unit,
    onBottomTabClick: (Int) -> Unit
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var activePoint by remember { mutableStateOf<SurveillancePoint?>(null) }
    val points = remember { GeoDummyData.surveillancePoints }

    Scaffold(
        topBar = {
            GeoTopBar(title = "GeoSurveillance") {
                Button(
                    onClick = onLoginClick,
                    colors = ButtonDefaults.buttonColors(containerColor = GeoGreenPrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isLoggedIn) "Dashboard" else "Log in",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = Color.White
                    )
                }
            }
        },
        bottomBar = {
            GeoFloatingBottomBar(
                selectedIndex = 0,
                onTabClick = onBottomTabClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(top = innerPadding.calculateTopPadding())
                .verticalScroll(scrollState)
        ) {
            // Hero + Peta MapLibre (Vector + Satelit) + Plotting Merah langsung di bagian atas
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFF2FBF6), Color.White)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "Selamat Datang di",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = GeoGreenDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "GEOSURVEILLANCE",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    color = GeoGreenPrimary,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Platform geospasial real-time yang memadukan data transmisi zoonosis, vektor penyakit menular, dan potensi bencana di Indonesia.",
                    textAlign = TextAlign.Center,
                    fontSize = 12.5.sp,
                    color = GeoTextMuted,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    InteractiveSurveillanceMap(
                        points = points,
                        selectedPoint = activePoint,
                        onPointSelected = { activePoint = it },
                        showRecommendationOverlay = false,
                        showCoordinateBadge = false,
                        showLegend = false,
                        showHalos = false,
                        redPinOnly = true,
                        initialCenter = LatLng(-2.2, 117.5),
                        initialZoom = 3.35,
                        focusZoom = 7.5,
                        animateOnSelect = true,
                        modifier = Modifier.height(275.dp),
                        bottomEndContent = {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.95f),
                                shadowElevation = 3.dp,
                                border = BorderStroke(1.dp, GeoBorderLight),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                                    .clickable { onOpenInteractiveMap(activePoint?.id) }
                            ) {
                                Text(
                                    text = "Peta Lengkap →",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GeoGreenPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    )

                    // Legend ringkas di kiri bawah
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.95f),
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, GeoBorderLight),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(RiskLevel.TINGGI.color)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Rawan", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = GeoTextDark)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(RiskLevel.RENDAH.color)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Terkendali", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = GeoTextDark)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (activePoint != null) {
                    SurveillanceRecommendationCard(
                        point = activePoint!!,
                        onClose = { activePoint = null },
                        onOpenMapDetail = { onOpenInteractiveMap(activePoint?.id) }
                    )
                } else {
                    Text(
                        text = "Ketuk plottingan merah atau hijau pada peta untuk melihat rekomendasi tindakan.",
                        fontSize = 11.5.sp,
                        color = GeoTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Section: Bagaimana GeoSurveillance Bekerja
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(
                    text = "Bagaimana GeoSurveillance Bekerja",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = GeoTextDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mengubah miliaran data mentah lapangan menjadi keputusan taktis mitigasi dalam hitungan detik.",
                    fontSize = 11.5.sp,
                    color = GeoTextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))

                WorkStepCard(
                    number = "01",
                    title = "Agregasi Multisektor",
                    description = "Konsolidasi otomatis data rekam medis epidemiologi Kemenkes, curah hujan BMKG, status darurat BNPB, dan laporan vektor lapang oleh kader Puskesmas.",
                    icon = Icons.Default.Share,
                    iconTint = GeoGreenPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                WorkStepCard(
                    number = "02",
                    title = "Analisis Buffer Spasial",
                    description = "Algoritma pemodelan spasial menghitung radius terbang vektor nyamuk, aliran limpasan banjir DAS, dan memetakan populasi rentan dalam radius bahaya.",
                    icon = Icons.Default.Language,
                    iconTint = Color(0xFF2563EB)
                )
                Spacer(modifier = Modifier.height(10.dp))
                WorkStepCard(
                    number = "03",
                    title = "Aksi & Mitigasi Presisi",
                    description = "Diseminasi notifikasi darurat kepada dinas terkait, rekomendasi fogging terarah, logistik faskes rujukan, serta informasi terbuka untuk masyarakat umum.",
                    icon = Icons.Outlined.Notifications,
                    iconTint = GeoGreenPrimary
                )
            }

            GeoPublicGuideSection(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            // Section CTA Hijau Tua
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = GeoGreenDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "INFRASTRUKTUR DATA TERBUKA",
                                color = Color(0xFF6EE7B7),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Mulai Pantau Wilayah Anda Sekarang",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Akses peta spasial terbuka gratis untuk seluruh masyarakat, relawan lapangan, akademisi, dan institusi riset tanpa birokrasi rumit.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onOpenInteractiveMap(null) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = GeoGreenDark
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Buka Peta Interaktif", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onLoginClick,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isLoggedIn) "Masuk ke Dashboard" else "Masuk / Buat Proyek",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            GeoPublicFooter(
                onHomeClick = { coroutineScope.launch { scrollState.animateScrollTo(0) } },
                onMapClick = { onOpenInteractiveMap(null) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            Spacer(modifier = Modifier.height(96.dp))
        }
    }
}

@Composable
private fun WorkStepCard(
    number: String,
    title: String,
    description: String,
    icon: ImageVector,
    iconTint: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, GeoBorderLight),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = number,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = GeoGreenPrimary
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconTint.copy(alpha = 0.12f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = GeoTextDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                fontSize = 12.sp,
                color = GeoTextMuted,
                lineHeight = 17.sp
            )
        }
    }
}
