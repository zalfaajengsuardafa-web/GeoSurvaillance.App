package com.example.geosurvaillance

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.geosurvaillance.data.SessionManager
import com.example.geosurvaillance.model.GeoDummyData
import com.example.geosurvaillance.model.ProjectItem
import com.example.geosurvaillance.model.RiskLevel
import com.example.geosurvaillance.model.SurveillancePoint
import com.example.geosurvaillance.ui.components.*
import com.example.geosurvaillance.ui.theme.*
import org.maplibre.android.geometry.LatLng

enum class MainNavTab(val index: Int, val title: String) {
    BERANDA(0, "Beranda"),
    PETA(1, "Peta"),
    PROYEK(2, "Proyek"),
    AKUN(3, "Akun")
}

class MainActivity : ComponentActivity() {
    private var initialTabState by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initialTabState = intent.getIntExtra("INITIAL_TAB", 0)

        setContent {
            MainDashboardContent(
                requestedTabIndex = initialTabState,
                onOpenFullMapActivity = { selectedPointId ->
                    val intent = Intent(this, MapActivity::class.java).apply {
                        if (selectedPointId != null) putExtra("SELECTED_POINT_ID", selectedPointId)
                    }
                    startActivity(intent)
                },
                onLogout = {
                    SessionManager.setLoggedIn(this, false)
                    val intent = Intent(this, LandingActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        initialTabState = intent.getIntExtra("INITIAL_TAB", 0)
    }
}

@Composable
fun MainDashboardContent(
    requestedTabIndex: Int,
    onOpenFullMapActivity: (String?) -> Unit,
    onLogout: () -> Unit
) {
    var currentTab by remember {
        mutableStateOf(
            when (requestedTabIndex) {
                2 -> MainNavTab.PROYEK
                3 -> MainNavTab.AKUN
                else -> MainNavTab.BERANDA
            }
        )
    }

    LaunchedEffect(requestedTabIndex) {
        when (requestedTabIndex) {
            0 -> currentTab = MainNavTab.BERANDA
            2 -> currentTab = MainNavTab.PROYEK
            3 -> currentTab = MainNavTab.AKUN
        }
    }

    val projectList = SessionManager.projects

    Scaffold(
        topBar = {
            GeoTopBar(title = "GeoSurveillance")
        },
        bottomBar = {
            GeoFloatingBottomBar(
                selectedIndex = currentTab.index,
                onTabClick = { index ->
                    when (index) {
                        0 -> currentTab = MainNavTab.BERANDA
                        1 -> onOpenFullMapActivity(null)
                        2 -> currentTab = MainNavTab.PROYEK
                        3 -> currentTab = MainNavTab.AKUN
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GeoBgLight)
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            when (currentTab) {
                MainNavTab.BERANDA -> DashboardHomeTab(
                    onOpenFullMap = onOpenFullMapActivity,
                    onAddProject = { projectList.add(0, it) },
                    onGoToProjects = { currentTab = MainNavTab.PROYEK }
                )
                MainNavTab.PROYEK -> DashboardProjectsTab(
                    projects = projectList,
                    onAddProject = { projectList.add(0, it) },
                    onDeleteProject = { item -> projectList.remove(item) },
                    onOpenMap = { onOpenFullMapActivity(null) }
                )
                MainNavTab.AKUN -> DashboardAccountTab(
                    onLogout = onLogout
                )
                MainNavTab.PETA -> Unit
            }
        }
    }
}

@Composable
private fun DashboardHomeTab(
    onOpenFullMap: (String?) -> Unit,
    onAddProject: (ProjectItem) -> Unit,
    onGoToProjects: () -> Unit
) {
    val context = LocalContext.current
    var selectedMapPoint by remember { mutableStateOf<SurveillancePoint?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .padding(bottom = 96.dp)
    ) {
        Text(
            text = "Selamat datang di",
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            color = GeoTextDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "GeoSurveillance",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 25.sp,
            color = GeoGreenPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Pantau Persebaran Penyakit & Potensi Bencana\nData contoh untuk demonstrasi",
            fontSize = 12.sp,
            color = GeoTextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 17.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showCreateDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = GeoGreenDark),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Buat Proyek", fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = { showJoinDialog = true },
            border = BorderStroke(1.2.dp, GeoGreenPrimary),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = GeoGreenDark
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = GeoGreenPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Gabung Proyek", fontWeight = FontWeight.SemiBold, color = GeoTextDark)
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2x2 Grid 4 Kartu Statistik Utama dari Data Riil 38 Provinsi
        val insight = remember { GeoDummyData.calculateInsight(GeoDummyData.surveillancePoints) }
        val totalBencana = remember { GeoDummyData.surveillancePoints.count { it.kategori == "Bencana" } }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            DashboardStatCard(
                label = "TOTAL TERPANTAU",
                value = "${insight.totalWilayah}",
                subtitle = "Titik Pantau di 38 Provinsi",
                footer = "✓ 100% Cakupan Wilayah",
                valueColor = GeoTextDark,
                footerColor = GeoGreenPrimary,
                borderColor = GeoBorderLight,
                modifier = Modifier.weight(1f)
            )
            DashboardStatCard(
                label = "TITIK WASPADA",
                value = "${insight.titikTinggi}",
                subtitle = "Klaster Kasus >= 50 (Merah)",
                footer = "↗ Membutuhkan respon",
                valueColor = Color(0xFFDC2626),
                footerColor = Color(0xFFDC2626),
                borderColor = Color(0xFFFECACA),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            DashboardStatCard(
                label = "SIAGA BENCANA",
                value = "$totalBencana",
                subtitle = "Wilayah Rawan BNPB/BMKG",
                footer = "🕒 Status Siaga Nasional",
                valueColor = Color(0xFFD97706),
                footerColor = Color(0xFFD97706),
                borderColor = Color(0xFFFDE68A),
                modifier = Modifier.weight(1f)
            )
            DashboardStatCard(
                label = "STATUS AMAN",
                value = "${insight.titikRendah}",
                subtitle = "Zona Hijau (< 50 Kasus)",
                footer = "✓ Transmisi rendah",
                valueColor = Color(0xFF15803D),
                footerColor = Color(0xFF15803D),
                borderColor = Color(0xFFBBF7D0),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        InteractiveSurveillanceMap(
            points = GeoDummyData.surveillancePoints,
            selectedPoint = selectedMapPoint,
            onPointSelected = { selectedMapPoint = it },
            showRecommendationOverlay = false,
            showCoordinateBadge = true,
            showLegend = false,
            showHalos = false,
            redPinOnly = true,
            initialCenter = LatLng(-2.2, 117.5),
            initialZoom = 3.35,
            focusZoom = 7.5,
            modifier = Modifier.height(265.dp)
        )

        if (selectedMapPoint != null) {
            Spacer(modifier = Modifier.height(10.dp))
            SurveillanceRecommendationCard(
                point = selectedMapPoint!!,
                onClose = { selectedMapPoint = null },
                onOpenMapDetail = { onOpenFullMap(selectedMapPoint?.id) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { onOpenFullMap(selectedMapPoint?.id) },
            colors = ButtonDefaults.buttonColors(containerColor = GeoGreenPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Text("Buka Peta Layar Penuh & Filter Wilayah", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Insight Wilayah & Grafik Tren
        Text("Insight Wilayah", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GeoTextDark)
        Text("Lihat perubahan signifikan di wilayah yang perlu diperhatikan.", fontSize = 11.5.sp, color = GeoTextMuted)
        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("WILAYAH", fontSize = 9.5.sp, color = GeoTextMuted, fontWeight = FontWeight.SemiBold)
                    Text("Kab. Lampung Tengah", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = GeoTextDark)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("INDIKATOR", fontSize = 9.5.sp, color = GeoTextMuted, fontWeight = FontWeight.SemiBold)
                    Text("Demam Berdarah (DBD)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = GeoTextDark)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("TOTAL", fontSize = 9.5.sp, color = GeoTextMuted, fontWeight = FontWeight.SemiBold)
                    Text("248 kasus", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = GeoGreenPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tren kasus DBD Bar Chart
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, GeoBorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Tren kasus DBD", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GeoTextDark)
                Text("Jumlah laporan mingguan wilayah fokus", fontSize = 11.sp, color = GeoTextMuted)
                Spacer(modifier = Modifier.height(14.dp))
                val weeklyData = listOf(
                    "Pekan 1" to 48,
                    "Pekan 2" to 56,
                    "Pekan 3" to 63,
                    "Pekan 4" to 81
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    weeklyData.forEachIndexed { idx, (week, count) ->
                        val fraction = count / 85f
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = count.toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GeoTextDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height((80 * fraction).dp)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(if (idx == 3) GeoGreenDark else Color(0xFF16A34A))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(week, fontSize = 10.5.sp, color = GeoTextMuted)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Laporan terbanyak
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, GeoBorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Laporan terbanyak", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GeoTextDark)
                Text("Tiga kecamatan dengan kasus tertinggi", fontSize = 11.sp, color = GeoTextMuted)
                Spacer(modifier = Modifier.height(12.dp))
                val topAreas = listOf(
                    Triple("Sendang Retno", 52, 1.0f),
                    Triple("Seputih Banyak", 44, 0.84f),
                    Triple("Trimurjo", 36, 0.69f)
                )
                topAreas.forEach { (name, count, ratio) ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = GeoTextDark)
                        Text("$count kasus", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GeoGreenPrimary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(GeoBgLight)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF16A34A))
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Kategori Pemantauan
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kategori Pemantauan", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GeoTextDark)
            Button(
                onClick = { onOpenFullMap(null) },
                colors = ButtonDefaults.buttonColors(containerColor = GeoGreenDark),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Lihat Selengkapnya >", fontSize = 11.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        MonitoringCategoryCard(
            title = "Persebaran Penyakit Menular",
            desc = "Surveilans epidemiologis DBD, ISPA, Malaria, TBC & Zoonosis",
            footerLabel = "Laporan Aktif Mingguan:",
            footerValue = "1.340 Kasus Terkonfirmasi",
            valueColor = RiskLevel.TINGGI.color,
            badgeBg = Color(0xFFE0F2FE),
            badgeTint = Color(0xFF0284C7),
            onClick = { onOpenFullMap("1") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        MonitoringCategoryCard(
            title = "Persebaran Bencana Alam",
            desc = "Pemantauan banjir, longsor, aktivitas seismik & hidrometeorologi",
            footerLabel = "Peringatan Dini Cuaca Ekstrem:",
            footerValue = "14 Wilayah Pesisir",
            valueColor = GeoTextDark,
            badgeBg = Color(0xFFFEF3C7),
            badgeTint = Color(0xFFD97706),
            onClick = { onOpenFullMap("2") }
        )

        Spacer(modifier = Modifier.height(14.dp))
        GeoPublicGuideSection()
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Penyakit Menular") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Buat Proyek Surveilans", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nama Proyek") },
                        placeholder = { Text("Contoh: Pemetaan DBD Sleman") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Kategori") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddProject(
                                ProjectItem(
                                    id = System.currentTimeMillis().toString(),
                                    title = title.trim(),
                                    category = category.ifBlank { "Penyakit Menular" },
                                    daysLeft = 14,
                                    collaborators = 1
                                )
                            )
                            showCreateDialog = false
                            Toast.makeText(context, "Proyek berhasil dibuat", Toast.LENGTH_SHORT).show()
                            onGoToProjects()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GeoGreenPrimary)
                ) { Text("Buat", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showJoinDialog) {
        var inviteCode by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            title = { Text("Gabung Proyek Kolaborasi", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "Masukkan kode undangan proyek dari koordinator tim surveilans.",
                        fontSize = 12.5.sp,
                        color = GeoTextMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = inviteCode,
                        onValueChange = { inviteCode = it.uppercase() },
                        label = { Text("Kode Proyek") },
                        placeholder = { Text("Contoh: GEO-2025") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val code = inviteCode.trim().ifBlank { "GEO-2025" }
                        onAddProject(
                            ProjectItem(
                                id = System.currentTimeMillis().toString(),
                                title = "Kolaborasi Surveilans ($code)",
                                category = "Zoonosis & Vektor",
                                daysLeft = 9,
                                collaborators = 4
                            )
                        )
                        showJoinDialog = false
                        Toast.makeText(context, "Berhasil bergabung ke proyek $code", Toast.LENGTH_SHORT).show()
                        onGoToProjects()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GeoGreenPrimary)
                ) { Text("Gabung", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showJoinDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun DashboardStatCard(
    label: String,
    value: String,
    subtitle: String,
    footer: String,
    valueColor: Color,
    footerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GeoTextMuted)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 10.5.sp, color = GeoTextMuted, maxLines = 2, minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = GeoBorderLight, thickness = 0.7.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(footer, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = footerColor)
        }
    }
}

@Composable
private fun MonitoringCategoryCard(
    title: String,
    desc: String,
    footerLabel: String,
    footerValue: String,
    valueColor: Color,
    badgeBg: Color,
    badgeTint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, GeoBorderLight),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg)
                ) {
                    Icon(
                        imageVector = Icons.Default.Coronavirus,
                        contentDescription = null,
                        tint = badgeTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GeoTextDark)
                    Text(desc, fontSize = 11.sp, color = GeoTextMuted)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = GeoBorderLight, thickness = 0.7.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(footerLabel, fontSize = 11.sp, color = GeoTextMuted)
                Text(footerValue, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = valueColor)
            }
        }
    }
}

@Composable
private fun DashboardProjectsTab(
    projects: List<ProjectItem>,
    onAddProject: (ProjectItem) -> Unit,
    onDeleteProject: (ProjectItem) -> Unit,
    onOpenMap: () -> Unit
) {
    val context = LocalContext.current
    var searchProject by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("Semua Status") }
    var filterExpanded by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedProjectDetail by remember { mutableStateOf<ProjectItem?>(null) }

    val statusOptions = listOf(
        "Semua Status",
        "Zoonosis & Vektor",
        "Penyakit Menular",
        "Zoonosis",
        "Bencana Hidrometeorologi"
    )

    val filtered = projects.filter { item ->
        val matchesSearch = item.title.contains(searchProject, ignoreCase = true) ||
            item.category.contains(searchProject, ignoreCase = true)
        val matchesStatus = selectedStatusFilter == "Semua Status" ||
            item.category.equals(selectedStatusFilter, ignoreCase = true)
        matchesSearch && matchesStatus
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .padding(bottom = 96.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Manajemen Proyek", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = GeoTextDark)
            IconButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GeoGreenPrimary)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Proyek", tint = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Pantau dan kelola seluruh pemetaan surveilans spasial penyakit",
            fontSize = 12.5.sp,
            color = GeoTextMuted,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = searchProject,
            onValueChange = { searchProject = it },
            placeholder = { Text("Cari proyek surveilans...", fontSize = 13.5.sp, color = GeoTextMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GeoTextMuted) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                unfocusedBorderColor = GeoBorderLight
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filter dropdown kanan sesuai screenshot
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Box {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GeoBorderLight),
                    modifier = Modifier.clickable { filterExpanded = true }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FilterAlt,
                            contentDescription = null,
                            tint = GeoTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(selectedStatusFilter, fontSize = 12.sp, color = GeoTextDark, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = GeoTextMuted, modifier = Modifier.size(16.dp))
                    }
                }
                DropdownMenu(
                    expanded = filterExpanded,
                    onDismissRequest = { filterExpanded = false }
                ) {
                    statusOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, fontSize = 13.sp) },
                            onClick = {
                                selectedStatusFilter = option
                                filterExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GeoBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text("Tidak ada proyek ditemukan", fontWeight = FontWeight.Bold, color = GeoTextDark)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Ubah kata kunci pencarian atau tambah proyek baru.", fontSize = 12.sp, color = GeoTextMuted)
                }
            }
        } else {
            filtered.forEach { project ->
                var menuExpanded by remember { mutableStateOf(false) }
                val initialChar = project.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GeoBorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = project.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = GeoTextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Box {
                                IconButton(
                                    onClick = { menuExpanded = true },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Opsi Proyek", tint = GeoTextMuted)
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Buka Peta") },
                                        onClick = {
                                            menuExpanded = false
                                            onOpenMap()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Detail Proyek") },
                                        onClick = {
                                            menuExpanded = false
                                            selectedProjectDetail = project
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Hapus Proyek", color = RiskLevel.TINGGI.color) },
                                        onClick = {
                                            menuExpanded = false
                                            onDeleteProject(project)
                                            Toast.makeText(context, "Proyek dihapus", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Banner hijau muda dengan lingkaran hijau tua berisi huruf awal proyek
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(126.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GeoGreenCard)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(GeoGreenDark)
                            ) {
                                Text(
                                    text = initialChar,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = GeoTextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${project.daysLeft} Days Left",
                                    fontSize = 12.sp,
                                    color = GeoTextDark,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.PersonOutline,
                                    contentDescription = null,
                                    tint = GeoGreenPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${project.collaborators} Kolaborator",
                                    fontSize = 12.sp,
                                    color = GeoGreenPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { selectedProjectDetail = project },
                            colors = ButtonDefaults.buttonColors(containerColor = GeoGreenDark),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Text("Lihat Proyek", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Zoonosis & Vektor") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Proyek Baru", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nama Proyek") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Kategori") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddProject(
                                ProjectItem(
                                    id = System.currentTimeMillis().toString(),
                                    title = title.trim(),
                                    category = category.ifBlank { "Penyakit Menular" },
                                    daysLeft = 14,
                                    collaborators = 1
                                )
                            )
                            showCreateDialog = false
                            Toast.makeText(context, "Proyek ditambahkan", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GeoGreenPrimary)
                ) { Text("Simpan", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Batal") }
            }
        )
    }

    selectedProjectDetail?.let { project ->
        AlertDialog(
            onDismissRequest = { selectedProjectDetail = null },
            title = { Text(project.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Kategori: ${project.category}", fontSize = 13.sp, color = GeoTextDark)
                    Text("Sisa Waktu: ${project.daysLeft} hari", fontSize = 13.sp, color = GeoTextMuted)
                    Text("Kolaborator Aktif: ${project.collaborators} orang", fontSize = 13.sp, color = GeoGreenPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GeoGreenSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Dataset spasial (CSV/GeoJSON/SHP) siap dipetakan dengan indikator kerawanan merah & hijau.",
                            fontSize = 11.5.sp,
                            color = GeoGreenDark,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedProjectDetail = null
                        onOpenMap()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GeoGreenPrimary)
                ) { Text("Buka Peta Proyek", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { selectedProjectDetail = null }) { Text("Tutup") }
            }
        )
    }
}

@Composable
private fun DashboardAccountTab(onLogout: () -> Unit) {
    val context = LocalContext.current
    var username by remember { mutableStateOf(SessionManager.getUsername(context)) }
    var displayName by remember { mutableStateOf(SessionManager.getDisplayName(context)) }
    var email by remember { mutableStateOf(SessionManager.getEmail(context)) }
    var phone by remember { mutableStateOf(SessionManager.getPhone(context)) }
    var password by remember { mutableStateOf(SessionManager.getPassword(context)) }
    var isEditMode by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .padding(bottom = 96.dp)
    ) {
        // Kartu Profil Atas sesuai Screenshot
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, GeoBorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 22.dp, horizontal = 16.dp)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEDE9FE))
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar Profil",
                            tint = Color(0xFF7C3AED),
                            modifier = Modifier.size(50.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, GeoBorderLight),
                        modifier = Modifier
                            .size(28.dp)
                            .clickable {
                                isEditMode = true
                                Toast.makeText(context, "Mode edit profil aktif", Toast.LENGTH_SHORT).show()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit Profil",
                                tint = GeoTextDark,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(displayName, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = GeoTextDark)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Kontributor", fontSize = 12.5.sp, color = GeoTextMuted)
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = { isEditMode = !isEditMode },
                    border = BorderStroke(1.2.dp, GeoGreenPrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Badge,
                        contentDescription = null,
                        tint = GeoGreenPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEditMode) "Selesai Edit" else "Informasi Personal",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GeoGreenPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Kartu Personal Information sesuai Screenshot
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, GeoBorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Personal Information",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = GeoTextDark
                )
                Spacer(modifier = Modifier.height(14.dp))

                ProfileFieldLabel("Username")
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    readOnly = !isEditMode,
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = GeoBorderLight,
                        focusedBorderColor = GeoGreenPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                ProfileFieldLabel("Email")
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    readOnly = !isEditMode,
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = GeoBorderLight,
                        focusedBorderColor = GeoGreenPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                ProfileFieldLabel("No. Telp")
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    readOnly = !isEditMode,
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = GeoBorderLight,
                        focusedBorderColor = GeoGreenPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    Text("Password", fontSize = 12.sp, color = GeoTextMuted, fontWeight = FontWeight.Medium)
                    Text(
                        text = "Ganti Password",
                        fontSize = 12.sp,
                        color = GeoTextDark,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { showChangePasswordDialog = true }
                    )
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    readOnly = true,
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = GeoBorderLight,
                        focusedBorderColor = GeoGreenPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isEditMode) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            SessionManager.saveProfile(context, username, email, phone, password)
                            displayName = SessionManager.getDisplayName(context)
                            isEditMode = false
                            Toast.makeText(context, "Profil disimpan", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GeoGreenPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Simpan Perubahan", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onLogout,
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Keluar Akun", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showChangePasswordDialog) {
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showChangePasswordDialog = false },
            title = { Text("Ganti Password", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("Password Baru") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it },
                        label = { Text("Konfirmasi Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            newPass.length < 6 -> Toast.makeText(context, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show()
                            newPass != confirmPass -> Toast.makeText(context, "Konfirmasi password tidak cocok", Toast.LENGTH_SHORT).show()
                            else -> {
                                password = newPass
                                SessionManager.saveProfile(context, username, email, phone, password)
                                showChangePasswordDialog = false
                                Toast.makeText(context, "Password berhasil diperbarui", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GeoGreenPrimary)
                ) { Text("Simpan", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showChangePasswordDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun ProfileFieldLabel(label: String) {
    Text(
        text = label,
        fontSize = 12.sp,
        color = GeoTextMuted,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}
