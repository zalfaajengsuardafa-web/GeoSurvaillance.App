package com.example.geosurvaillance.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.geosurvaillance.model.RiskLevel
import com.example.geosurvaillance.ui.theme.*

@Composable
fun GeoTopBar(
    title: String = "GeoSurveillance",
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    Surface(
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali",
                            tint = GeoTextDark
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = GeoGreenPrimary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = GeoGreenPrimary
                )
            }
            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailingContent
                )
            }
        }
    }
}

@Composable
fun GeoFloatingBottomBar(
    selectedIndex: Int,
    onTabClick: (Int) -> Unit
) {
    val navItems = listOf(
        "Beranda" to Icons.Outlined.Home,
        "Peta" to Icons.Outlined.Map,
        "Proyek" to Icons.Outlined.Folder,
        "Akun" to Icons.Outlined.Person
    )

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = Color.White,
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, GeoBorderLight),
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
            ) {
                navItems.forEachIndexed { index, (title, icon) ->
                    val isSelected = index == selectedIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onTabClick(index) }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 40.dp else 28.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) GeoGreenPrimary else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = if (isSelected) Color.White else GeoTextMuted,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) GeoGreenPrimary else GeoTextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GeoPublicGuideSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = GeoGreenSoft,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Panduan Akses & Tindakan Publik",
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                color = GeoTextDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Tiga langkah mudah memahami data spasial kewaspadaan mandiri warga masyarakat.",
                fontSize = 11.5.sp,
                color = GeoTextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            GuideStepItem(
                step = "1",
                title = "Pilih Wilayah Anda",
                desc = "Gunakan kotak pencarian atau peta interaktif untuk menyorot provinsi, kota, atau kecamatan domisili keluarga Anda."
            )
            Spacer(modifier = Modifier.height(8.dp))
            GuideStepItem(
                step = "2",
                title = "Cek Kode Warna Indikator",
                desc = "Identifikasi status risiko: Titik Merah (Waspada Tinggi / Kedaruratan) dan Titik Hijau (Terkendali / Aman)."
            )
            Spacer(modifier = Modifier.height(8.dp))
            GuideStepItem(
                step = "3",
                title = "Ikuti Rekomendasi Cepat",
                desc = "Dapatkan petunjuk mitigasi resmi dari BPBD dan faskes terdekat jika wilayah Anda masuk dalam zona peringatan aktif."
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GeoBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Perlu Bantuan atau Ingin Melaporkan Kasus?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = GeoTextDark
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Akses saluran siaga 24 jam penanggulangan darurat terintegrasi nasional.",
                        fontSize = 11.sp,
                        color = GeoTextMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GeoBgLight,
                            border = BorderStroke(1.dp, GeoBorderLight),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:117")))
                                }
                        ) {
                            Text(
                                text = "BNPB 117",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = GeoTextDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:119")))
                                }
                        ) {
                            Text(
                                text = "Kemenkes 119",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFF1D4ED8),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideStepItem(
    step: String,
    title: String,
    desc: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEFF6FF))
            ) {
                Text(
                    text = step,
                    color = Color(0xFF2563EB),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = GeoTextDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = desc,
                    fontSize = 11.5.sp,
                    color = GeoTextMuted,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun GeoPublicFooter(
    onHomeClick: () -> Unit,
    onMapClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, GeoBorderLight),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(GeoGreenPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "GeoSurveillance Indonesia",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = GeoTextDark
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Platform geospasial terpadu untuk pemantauan persebaran penyakit menular dan potensi bencana regional seluruh provinsi dan kabupaten/kota di Indonesia.",
                fontSize = 11.5.sp,
                color = GeoTextMuted,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Pusat Kontak & Darurat",
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = GeoTextDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text("▲ Darurat Bencana (BNPB): 117", fontSize = 11.5.sp, color = RiskLevel.TINGGI.color, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text("✚ Kedaruratan Medis (Kemenkes): 119", fontSize = 11.5.sp, color = RiskLevel.TINGGI.color, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text("✉ kontak@geosurveillance.go.id", fontSize = 11.5.sp, color = GeoTextMuted)

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Beranda Utama",
                    fontSize = 11.5.sp,
                    color = GeoTextDark,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onHomeClick() }
                )
                Text(
                    text = "Peta Sebaran Spasial",
                    fontSize = 11.5.sp,
                    color = GeoGreenPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onMapClick() }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Statistik & Tren Wilayah • Protokol Tanggap Darurat",
                fontSize = 11.sp,
                color = GeoTextMuted
            )
        }
    }
}
