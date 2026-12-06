package com.example.geosurvaillance

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.geosurvaillance.data.GeoSurveillanceDatabase
import com.example.geosurvaillance.data.SessionManager
import com.example.geosurvaillance.data.SurveillanceRepository
import com.example.geosurvaillance.model.GeoDummyData
import com.example.geosurvaillance.model.IndonesiaRegions
import com.example.geosurvaillance.model.RiskLevel
import com.example.geosurvaillance.model.SurveillancePoint
import com.example.geosurvaillance.ui.components.*
import com.example.geosurvaillance.ui.theme.*
import kotlinx.coroutines.launch
import org.maplibre.android.geometry.LatLng
import kotlin.math.ceil

class MapActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initMapEngine(this)

        val initialPointId = intent.getStringExtra("SELECTED_POINT_ID")
        val repository = SurveillanceRepository(
            GeoSurveillanceDatabase.getDatabase(this).surveillanceDao()
        )

        setContent {
            MapScreenContent(
                repository = repository,
                initialPointId = initialPointId,
                onBack = { finish() },
                onBottomTabClick = { tabIndex ->
                    val loggedIn = SessionManager.isLoggedIn(this)
                    when (tabIndex) {
                        0 -> {
                            val target = if (loggedIn) MainActivity::class.java else LandingActivity::class.java
                            startActivity(Intent(this, target).apply {
                                putExtra("INITIAL_TAB", 0)
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            })
                            if (loggedIn) finish()
                        }
                        1 -> { /* Sudah di Peta */ }
                        2, 3 -> {
                            if (loggedIn) {
                                startActivity(Intent(this, MainActivity::class.java).apply {
                                    putExtra("INITIAL_TAB", tabIndex)
                                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                })
                                finish()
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
fun MapScreenContent(
    repository: SurveillanceRepository,
    initialPointId: String?,
    onBack: () -> Unit,
    onBottomTabClick: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedKategori by remember { mutableStateOf("Semua Kategori") }
    var selectedProvinsi by remember { mutableStateOf("Semua Provinsi") }
    var selectedKabupaten by remember { mutableStateOf("Semua Kabupaten") }

    var activeKategori by remember { mutableStateOf("Semua Kategori") }
    var activeProvinsi by remember { mutableStateOf("Semua Provinsi") }
    var activeKabupaten by remember { mutableStateOf("Semua Kabupaten") }
    var activeQuery by remember { mutableStateOf("") }

    var selectedPoint by remember { mutableStateOf<SurveillancePoint?>(null) }
    var currentPage by remember { mutableIntStateOf(1) }
    val pageSize = 3

    LaunchedEffect(Unit) {
        repository.seedIfEmpty()
    }

    val kategoriOptions = listOf("Semua Kategori", "Penyakit", "Bencana")
    val provinsiOptions = remember { listOf("Semua Provinsi") + IndonesiaRegions.provinces }
    val kabupatenOptions = remember(selectedProvinsi) {
        if (selectedProvinsi == "Semua Provinsi") {
            listOf("Semua Kabupaten") + IndonesiaRegions.allRegencies()
        } else {
            listOf("Semua Kabupaten") + (IndonesiaRegions.regenciesByProvince[selectedProvinsi] ?: emptyList())
        }
    }

    LaunchedEffect(selectedProvinsi) {
        if (selectedKabupaten != "Semua Kabupaten") {
            val allowed = IndonesiaRegions.regenciesByProvince[selectedProvinsi].orEmpty()
            if (selectedProvinsi != "Semua Provinsi" && selectedKabupaten !in allowed) {
                selectedKabupaten = "Semua Kabupaten"
            }
        }
    }

    val filteredPoints by repository.getFilteredPoints(
        kategori = activeKategori,
        provinsi = activeProvinsi,
        kabupaten = activeKabupaten,
        query = activeQuery
    ).collectAsState(initial = GeoDummyData.surveillancePoints)

    val totalPages = remember(filteredPoints) {
        maxOf(1, ceil(filteredPoints.size / pageSize.toFloat()).toInt())
    }

    LaunchedEffect(filteredPoints) {
        if (currentPage > totalPages) currentPage = 1
        if (selectedPoint == null && initialPointId != null && filteredPoints.isNotEmpty()) {
            selectedPoint = filteredPoints.find { it.id == initialPointId }
        } else if (selectedPoint != null && filteredPoints.none { it.id == selectedPoint?.id }) {
            selectedPoint = filteredPoints.firstOrNull()
        }
    }

    val pagedPoints = remember(filteredPoints, currentPage) {
        val fromIndex = ((currentPage - 1) * pageSize).coerceAtLeast(0)
        val toIndex = (fromIndex + pageSize).coerceAtMost(filteredPoints.size)
        if (fromIndex < toIndex) filteredPoints.subList(fromIndex, toIndex) else emptyList()
    }

    fun applyFilters() {
        activeKategori = selectedKategori
        activeProvinsi = selectedProvinsi
        activeKabupaten = selectedKabupaten
        activeQuery = searchQuery
        currentPage = 1
    }

    fun focusOnPoint(point: SurveillancePoint) {
        selectedPoint = point
        coroutineScope.launch {
            listState.animateScrollToItem(2)
        }
    }

    Scaffold(
        topBar = {
            GeoTopBar(
                title = "GeoSurveillance",
                showBackButton = true,
                onBackClick = onBack
            )
        },
        bottomBar = {
            GeoFloatingBottomBar(
                selectedIndex = 1,
                onTabClick = onBottomTabClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 12.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            // Search Row
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            activeQuery = it
                            currentPage = 1
                        },
                        placeholder = {
                            Text("Cari Provinsi atau Kabupaten", fontSize = 13.sp, color = GeoTextMuted)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = GeoTextMuted)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    activeQuery = ""
                                    currentPage = 1
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Hapus", tint = GeoTextMuted)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = GeoBorderLight,
                            focusedBorderColor = GeoGreenPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { applyFilters() },
                        colors = ButtonDefaults.buttonColors(containerColor = GeoGreenDark),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Text("Cari", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // 3 Compact Dropdowns in 1 Row + Full-Width Terapkan Button
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompactFilterChipDropdown(
                            displayText = if (selectedKategori == "Semua Kategori") "Pilih Kategori" else selectedKategori,
                            options = kategoriOptions,
                            onSelect = {
                                selectedKategori = it
                                activeKategori = it
                                currentPage = 1
                            },
                            modifier = Modifier.weight(1.1f)
                        )
                        CompactFilterChipDropdown(
                            displayText = if (selectedProvinsi == "Semua Provinsi") "Provinsi" else selectedProvinsi,
                            options = provinsiOptions,
                            onSelect = {
                                selectedProvinsi = it
                                activeProvinsi = it
                                currentPage = 1
                            },
                            modifier = Modifier.weight(1f)
                        )
                        CompactFilterChipDropdown(
                            displayText = if (selectedKabupaten == "Semua Kabupaten") "Kabupaten" else selectedKabupaten,
                            options = kabupatenOptions,
                            onSelect = {
                                selectedKabupaten = it
                                activeKabupaten = it
                                currentPage = 1
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = { applyFilters() },
                        colors = ButtonDefaults.buttonColors(containerColor = GeoGreenDark),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text("Terapkan", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Peta MapLibre (Vector + Satelit) + Overlay Rekomendasi + Keterangan Peta
            item {
                val initialLatLng = selectedPoint?.let { LatLng(it.latitude, it.longitude) }
                    ?: LatLng(-2.2, 117.5)
                InteractiveSurveillanceMap(
                    points = filteredPoints,
                    selectedPoint = selectedPoint,
                    onPointSelected = { selectedPoint = it },
                    showRecommendationOverlay = true,
                    showCoordinateBadge = false,
                    showLegend = true,
                    initialCenter = initialLatLng,
                    initialZoom = if (initialPointId != null) 7.0 else 3.4,
                    focusZoom = 8.5,
                    animateOnSelect = true,
                    modifier = Modifier.height(370.dp)
                )
            }

            // Status Strip Pemantauan Spasial Aktif
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GeoBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(RiskLevel.TINGGI.color)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PEMANTAUAN SPASIAL AKTIF",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = RiskLevel.TINGGI.color
                            )
                            Text(
                                text = "  |  Fokus: ${if (activeKabupaten == "Semua Kabupaten") "Kabupaten" else activeKabupaten}",
                                fontSize = 11.sp,
                                color = GeoTextDark,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = GeoGreenPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Sinkronisasi BNPB/Kemenkes: ${selectedPoint?.updatedAt ?: "10 mnt lalu"}",
                                    fontSize = 10.5.sp,
                                    color = GeoTextMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.OpenInFull,
                                contentDescription = "Fokus Wilayah",
                                tint = GeoTextMuted,
                                modifier = Modifier
                                    .size(15.dp)
                                    .clickable {
                                        selectedPoint = filteredPoints.firstOrNull()
                                    }
                            )
                        }
                    }
                }
            }

            // Pill Hasil Pencarian
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GeoBorderLight)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ListAlt,
                            contentDescription = null,
                            tint = GeoGreenPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hasil Pencarian (${filteredPoints.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = GeoTextDark
                        )
                    }
                }
            }

            // List Kartu Wilayah Hasil Pencarian
            if (pagedPoints.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GeoBgLight,
                        border = BorderStroke(1.dp, GeoBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text("Tidak ada wilayah yang sesuai filter", fontWeight = FontWeight.Bold, color = GeoTextDark)
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(onClick = {
                                searchQuery = ""
                                selectedKategori = "Semua Kategori"
                                selectedProvinsi = "Semua Provinsi"
                                selectedKabupaten = "Semua Kabupaten"
                                applyFilters()
                            }) {
                                Text("Reset Filter", color = GeoGreenPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(pagedPoints, key = { it.id }) { point ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(
                            width = if (selectedPoint?.id == point.id) 1.5.dp else 1.dp,
                            color = if (selectedPoint?.id == point.id) GeoGreenPrimary else GeoBorderLight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(point.riskLevel.color)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = point.kecamatan,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = GeoTextDark
                                        )
                                        Text(
                                            text = "${point.kabupaten}, ${point.provinsi}",
                                            fontSize = 11.5.sp,
                                            color = GeoTextMuted
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = point.riskLevel.color
                                ) {
                                    Text(
                                        text = point.riskLevel.label,
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (point.kategori == "Bencana") Icons.Default.Warning else Icons.Default.Coronavirus,
                                        contentDescription = null,
                                        tint = point.riskLevel.color,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = point.jenisKasus,
                                        fontSize = 12.5.sp,
                                        color = GeoTextDark,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = point.riskLevel.color,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            )
                                        ) {
                                            append("${point.jumlahKasus} ")
                                        }
                                        withStyle(SpanStyle(color = GeoTextMuted, fontSize = 11.sp)) {
                                            append(point.satuan)
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { focusOnPoint(point) },
                                colors = ButtonDefaults.buttonColors(containerColor = GeoGreenDark),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                            ) {
                                Text("Lihat Aksi", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Pagination Card
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GeoBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Menampilkan ${pagedPoints.size} dari ${filteredPoints.size} total",
                                fontSize = 11.sp,
                                color = GeoTextMuted
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = GeoGreenPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Valid Kemenkes RI",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GeoGreenPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = GeoBorderLight, thickness = 0.7.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Sebelumnya",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (currentPage > 1) GeoGreenPrimary else GeoTextMuted,
                                modifier = Modifier.clickable(enabled = currentPage > 1) {
                                    currentPage -= 1
                                }
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = GeoBgLight,
                                border = BorderStroke(1.dp, GeoBorderLight)
                            ) {
                                Text(
                                    text = "$currentPage / $totalPages",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GeoTextDark,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Berikutnya",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (currentPage < totalPages) GeoGreenPrimary else GeoTextMuted,
                                modifier = Modifier.clickable(enabled = currentPage < totalPages) {
                                    currentPage += 1
                                }
                            )
                        }
                    }
                }
            }

            item {
                GeoPublicFooter(
                    onHomeClick = { onBottomTabClick(0) },
                    onMapClick = {
                        coroutineScope.launch { listState.animateScrollToItem(0) }
                    }
                )
            }
        }
    }
}

@Composable
private fun CompactFilterChipDropdown(
    displayText: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            border = BorderStroke(1.dp, GeoBorderLight),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Text(
                    text = displayText,
                    fontSize = 11.5.sp,
                    color = GeoTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = GeoTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 13.sp) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
