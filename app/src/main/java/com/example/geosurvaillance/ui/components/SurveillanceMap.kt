package com.example.geosurvaillance.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.util.Log
import android.view.MotionEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.geosurvaillance.model.RiskLevel
import com.example.geosurvaillance.model.SurveillancePoint
import com.example.geosurvaillance.ui.theme.*
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import kotlin.math.abs

private const val TAG = "GeoMapLibre"

// Peta Jalan lengkap (Esri World Street Map) dengan label kota, pulau, jalan raya, sungai, & batas wilayah
private const val STREET_ESRI_STYLE_JSON = """
{
  "version": 8,
  "name": "GeoSurveillance World Street",
  "sources": {
    "esri-street": {
      "type": "raster",
      "tiles": [
        "https://services.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}"
      ],
      "tileSize": 256,
      "maxzoom": 19
    }
  },
  "layers": [
    {
      "id": "esri-street-layer",
      "type": "raster",
      "source": "esri-street"
    }
  ]
}
"""

private const val STREET_CARTO_FALLBACK_JSON = """
{
  "version": 8,
  "name": "GeoSurveillance Carto Fallback",
  "sources": {
    "carto-street": {
      "type": "raster",
      "tiles": [
        "https://a.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}.png",
        "https://b.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}.png",
        "https://c.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}.png"
      ],
      "tileSize": 256,
      "maxzoom": 19
    }
  },
  "layers": [
    {
      "id": "carto-street-layer",
      "type": "raster",
      "source": "carto-street"
    }
  ]
}
"""

private const val SATELLITE_HYBRID_STYLE_JSON = """
{
  "version": 8,
  "name": "GeoSurveillance Satellite Hybrid",
  "sources": {
    "esri-satellite": {
      "type": "raster",
      "tiles": [
        "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
      ],
      "tileSize": 256,
      "maxzoom": 18
    },
    "esri-labels": {
      "type": "raster",
      "tiles": [
        "https://services.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/{z}/{y}/{x}"
      ],
      "tileSize": 256,
      "maxzoom": 18
    }
  },
  "layers": [
    {
      "id": "esri-satellite-layer",
      "type": "raster",
      "source": "esri-satellite"
    },
    {
      "id": "esri-labels-layer",
      "type": "raster",
      "source": "esri-labels"
    }
  ]
}
"""

private const val SOURCE_SURVEILLANCE = "surveillance-points-source"
private const val LAYER_HALO_OUTER_HIGH = "surveillance-halo-outer-high"
private const val LAYER_HALO_OUTER_LOW = "surveillance-halo-outer-low"
private const val LAYER_HALO_INNER_HIGH = "surveillance-halo-inner-high"
private const val LAYER_HALO_INNER_LOW = "surveillance-halo-inner-low"
private const val LAYER_PIN_HIGH = "surveillance-pin-high"
private const val LAYER_PIN_LOW = "surveillance-pin-low"
private const val LAYER_PIN_HIGH_SELECTED = "surveillance-pin-high-selected"
private const val LAYER_PIN_LOW_SELECTED = "surveillance-pin-low-selected"

private const val IMG_PIN_RED = "pin-red"
private const val IMG_PIN_RED_SELECTED = "pin-red-selected"
private const val IMG_PIN_GREEN = "pin-green"
private const val IMG_PIN_GREEN_SELECTED = "pin-green-selected"

fun initMapEngine(context: Context) {
    MapLibre.getInstance(context.applicationContext)
}

private fun createPinBitmap(isHighRisk: Boolean, isSelected: Boolean): Bitmap {
    val widthPx = if (isSelected) 96 else 78
    val heightPx = if (isSelected) 120 else 98
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val pinColor = if (isHighRisk) {
        AndroidColor.parseColor("#DC2626")
    } else {
        AndroidColor.parseColor("#15803D")
    }

    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#55000000")
        style = Paint.Style.FILL
    }
    canvas.drawOval(widthPx * 0.24f, heightPx - 14f, widthPx * 0.76f, heightPx - 2f, shadowPaint)

    val cx = widthPx / 2f
    val headCy = heightPx * 0.34f
    val r = widthPx * 0.31f

    val pinPath = Path().apply {
        addCircle(cx, headCy, r, Path.Direction.CW)
        moveTo(cx - r * 0.78f, headCy + r * 0.62f)
        lineTo(cx, heightPx - 9f)
        lineTo(cx + r * 0.78f, headCy + r * 0.62f)
        close()
    }

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = pinColor
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.STROKE
        strokeWidth = if (isSelected) 5.5f else 4f
    }

    canvas.drawPath(pinPath, fillPaint)
    canvas.drawPath(pinPath, strokePaint)

    val innerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, headCy, r * 0.36f, innerDotPaint)

    return bitmap
}

private fun buildSurveillanceFeatureCollection(
    points: List<SurveillancePoint>,
    selectedPointId: String?
): FeatureCollection {
    val features = points.map { point ->
        val isSelected = point.id == selectedPointId
        Feature.fromGeometry(Point.fromLngLat(point.longitude, point.latitude)).apply {
            addStringProperty("id", point.id)
            addStringProperty("risk", point.riskLevel.name)
            addBooleanProperty("selected", isSelected)
        }
    }
    return FeatureCollection.fromFeatures(features)
}

private fun attachSurveillanceLayers(
    style: Style,
    points: List<SurveillancePoint>,
    selectedPointId: String?,
    showHalos: Boolean = true,
    redPinOnly: Boolean = false
) {
    style.addImage(IMG_PIN_RED, createPinBitmap(isHighRisk = true, isSelected = false))
    style.addImage(IMG_PIN_RED_SELECTED, createPinBitmap(isHighRisk = true, isSelected = true))
    style.addImage(IMG_PIN_GREEN, createPinBitmap(isHighRisk = false, isSelected = false))
    style.addImage(IMG_PIN_GREEN_SELECTED, createPinBitmap(isHighRisk = false, isSelected = true))

    val geoJsonSource = GeoJsonSource(
        SOURCE_SURVEILLANCE,
        buildSurveillanceFeatureCollection(points, selectedPointId)
    )
    style.addSource(geoJsonSource)

    if (showHalos) {
        // Halo merah (Risiko Tinggi)
    style.addLayer(
        CircleLayer(LAYER_HALO_OUTER_HIGH, SOURCE_SURVEILLANCE)
            .withFilter(Expression.eq(Expression.get("risk"), Expression.literal(RiskLevel.TINGGI.name)))
            .withProperties(
                PropertyFactory.circleRadius(28f),
                PropertyFactory.circleColor(AndroidColor.parseColor("#DC2626")),
                PropertyFactory.circleOpacity(0.18f),
                PropertyFactory.circleStrokeColor(AndroidColor.parseColor("#DC2626")),
                PropertyFactory.circleStrokeWidth(1.5f),
                PropertyFactory.circleStrokeOpacity(0.65f),
                PropertyFactory.circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_MAP)
            )
    )
    style.addLayer(
        CircleLayer(LAYER_HALO_INNER_HIGH, SOURCE_SURVEILLANCE)
            .withFilter(Expression.eq(Expression.get("risk"), Expression.literal(RiskLevel.TINGGI.name)))
            .withProperties(
                PropertyFactory.circleRadius(14f),
                PropertyFactory.circleColor(AndroidColor.parseColor("#DC2626")),
                PropertyFactory.circleOpacity(0.30f),
                PropertyFactory.circleStrokeColor(AndroidColor.parseColor("#DC2626")),
                PropertyFactory.circleStrokeWidth(2.0f),
                PropertyFactory.circleStrokeOpacity(0.85f),
                PropertyFactory.circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_MAP)
            )
    )

    // Halo hijau (Risiko Rendah)
    style.addLayer(
        CircleLayer(LAYER_HALO_OUTER_LOW, SOURCE_SURVEILLANCE)
            .withFilter(Expression.eq(Expression.get("risk"), Expression.literal(RiskLevel.RENDAH.name)))
            .withProperties(
                PropertyFactory.circleRadius(20f),
                PropertyFactory.circleColor(AndroidColor.parseColor("#15803D")),
                PropertyFactory.circleOpacity(0.16f),
                PropertyFactory.circleStrokeColor(AndroidColor.parseColor("#15803D")),
                PropertyFactory.circleStrokeWidth(1.5f),
                PropertyFactory.circleStrokeOpacity(0.55f),
                PropertyFactory.circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_MAP)
            )
    )
    style.addLayer(
        CircleLayer(LAYER_HALO_INNER_LOW, SOURCE_SURVEILLANCE)
            .withFilter(Expression.eq(Expression.get("risk"), Expression.literal(RiskLevel.RENDAH.name)))
            .withProperties(
                PropertyFactory.circleRadius(10f),
                PropertyFactory.circleColor(AndroidColor.parseColor("#15803D")),
                PropertyFactory.circleOpacity(0.26f),
                PropertyFactory.circleStrokeColor(AndroidColor.parseColor("#15803D")),
                PropertyFactory.circleStrokeWidth(2.0f),
                PropertyFactory.circleStrokeOpacity(0.80f),
                PropertyFactory.circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_MAP)
            )
    )
    }

    if (redPinOnly) {
        style.addLayer(
            SymbolLayer(LAYER_PIN_HIGH, SOURCE_SURVEILLANCE)
                .withFilter(Expression.eq(Expression.get("selected"), Expression.literal(false)))
                .withProperties(
                    PropertyFactory.iconImage(IMG_PIN_RED),
                    PropertyFactory.iconAllowOverlap(true),
                    PropertyFactory.iconIgnorePlacement(true),
                    PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM)
                )
        )
        style.addLayer(
            SymbolLayer(LAYER_PIN_HIGH_SELECTED, SOURCE_SURVEILLANCE)
                .withFilter(Expression.eq(Expression.get("selected"), Expression.literal(true)))
                .withProperties(
                    PropertyFactory.iconImage(IMG_PIN_RED_SELECTED),
                    PropertyFactory.iconAllowOverlap(true),
                    PropertyFactory.iconIgnorePlacement(true),
                    PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM)
                )
        )
    } else {
        // Pin hijau & merah (literal iconImage supaya selalu tampil di Vector & Satelit)
    style.addLayer(
        SymbolLayer(LAYER_PIN_LOW, SOURCE_SURVEILLANCE)
            .withFilter(
                Expression.all(
                    Expression.eq(Expression.get("risk"), Expression.literal(RiskLevel.RENDAH.name)),
                    Expression.eq(Expression.get("selected"), Expression.literal(false))
                )
            )
            .withProperties(
                PropertyFactory.iconImage(IMG_PIN_GREEN),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM)
            )
    )
    style.addLayer(
        SymbolLayer(LAYER_PIN_HIGH, SOURCE_SURVEILLANCE)
            .withFilter(
                Expression.all(
                    Expression.eq(Expression.get("risk"), Expression.literal(RiskLevel.TINGGI.name)),
                    Expression.eq(Expression.get("selected"), Expression.literal(false))
                )
            )
            .withProperties(
                PropertyFactory.iconImage(IMG_PIN_RED),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM)
            )
    )
    style.addLayer(
        SymbolLayer(LAYER_PIN_LOW_SELECTED, SOURCE_SURVEILLANCE)
            .withFilter(
                Expression.all(
                    Expression.eq(Expression.get("risk"), Expression.literal(RiskLevel.RENDAH.name)),
                    Expression.eq(Expression.get("selected"), Expression.literal(true))
                )
            )
            .withProperties(
                PropertyFactory.iconImage(IMG_PIN_GREEN_SELECTED),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM)
            )
    )
    style.addLayer(
        SymbolLayer(LAYER_PIN_HIGH_SELECTED, SOURCE_SURVEILLANCE)
            .withFilter(
                Expression.all(
                    Expression.eq(Expression.get("risk"), Expression.literal(RiskLevel.TINGGI.name)),
                    Expression.eq(Expression.get("selected"), Expression.literal(true))
                )
            )
            .withProperties(
                PropertyFactory.iconImage(IMG_PIN_RED_SELECTED),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM)
            )
    )
    }
}

private fun formatDms(lat: Double, lon: Double): String {
    fun toDms(value: Double, posDir: String, negDir: String): String {
        val dir = if (value >= 0) posDir else negDir
        val absVal = abs(value)
        val deg = absVal.toInt()
        val minFloat = (absVal - deg) * 60.0
        val min = minFloat.toInt()
        val sec = ((minFloat - min) * 60.0).toInt()
        return "%d°%02d'%02d\" %s".format(deg, min, sec, dir)
    }
    return "WGS 84 • ${toDms(lat, "N", "S")}, ${toDms(lon, "E", "W")}"
}

@Composable
fun SurveillanceRecommendationCard(
    point: SurveillancePoint,
    onClose: () -> Unit,
    onOpenMapDetail: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 6.dp,
        border = BorderStroke(1.2.dp, point.riskLevel.color.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = GeoGreenPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Rekomendasi Tindakan Publik",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = GeoTextDark
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = point.riskLevel.color
                    ) {
                        Text(
                            text = point.riskLevel.label,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = GeoTextMuted,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onClose() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${point.kecamatan}, ${point.kabupaten}, ${point.provinsi}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = GeoTextDark
            )
            Text(
                text = "${point.jenisKasus} • ${point.jumlahKasus} ${point.satuan} • Update ${point.updatedAt}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = point.riskLevel.color
            )

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = point.riskLevel.bgColor,
                border = BorderStroke(1.dp, point.riskLevel.color.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = point.rekomendasiUtama,
                    color = point.riskLevel.color,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            point.rekomendasiDetail.forEachIndexed { index, step ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Icon(
                        imageVector = if (index == 0) Icons.Default.Check else Icons.Default.LocalHospital,
                        contentDescription = null,
                        tint = if (index == 0) GeoGreenPrimary else RiskLevel.TINGGI.color,
                        modifier = Modifier
                            .size(14.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = step,
                        fontSize = 11.sp,
                        color = Color(0xFF374151),
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Faskes Rujukan: ${point.faskesTerdekat}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = GeoGreenPrimary
            )
            Text(
                text = "Sumber: ${point.sumberData}",
                fontSize = 10.sp,
                color = GeoTextMuted
            )

            if (onOpenMapDetail != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onOpenMapDetail,
                    colors = ButtonDefaults.buttonColors(containerColor = GeoGreenPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                ) {
                    Text("Lihat di Peta Lengkap →", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun InteractiveSurveillanceMap(
    points: List<SurveillancePoint>,
    selectedPoint: SurveillancePoint?,
    onPointSelected: (SurveillancePoint?) -> Unit,
    modifier: Modifier = Modifier,
    showRecommendationOverlay: Boolean = true,
    showCoordinateBadge: Boolean = false,
    showLegend: Boolean = true,
    showHalos: Boolean = true,
    redPinOnly: Boolean = false,
    initialCenter: LatLng = LatLng(-5.7, 107.6),
    initialZoom: Double = 5.4,
    focusZoom: Double = 8.4,
    animateOnSelect: Boolean = true,
    bottomEndContent: (@Composable BoxScope.() -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    initMapEngine(context)

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var mapLibreRef by remember { mutableStateOf<MapLibreMap?>(null) }
    var isSatelliteMode by remember { mutableStateOf(false) }

    val latestPoints by rememberUpdatedState(points)
    val latestSelectedPoint by rememberUpdatedState(selectedPoint)
    val latestOnPointSelected by rememberUpdatedState(onPointSelected)
    val latestIsSatellite by rememberUpdatedState(isSatelliteMode)

    fun applyStyle(map: MapLibreMap, satellite: Boolean, useFallbackStreet: Boolean = false) {
        val builder = when {
            satellite -> Style.Builder().fromJson(SATELLITE_HYBRID_STYLE_JSON)
            useFallbackStreet -> Style.Builder().fromJson(STREET_CARTO_FALLBACK_JSON)
            else -> Style.Builder().fromJson(STREET_ESRI_STYLE_JSON)
        }
        Log.d(TAG, "Loading map style: satellite=$satellite fallback=$useFallbackStreet")
        map.setStyle(builder) { style ->
            Log.d(TAG, "Map style loaded, attaching ${latestPoints.size} pins & halos")
            attachSurveillanceLayers(
                style = style,
                points = latestPoints,
                selectedPointId = latestSelectedPoint?.id,
                showHalos = showHalos,
                redPinOnly = redPinOnly
            )
        }
    }

    LaunchedEffect(points, selectedPoint?.id, mapLibreRef) {
        mapLibreRef?.getStyle { style ->
            val source = style.getSourceAs<GeoJsonSource>(SOURCE_SURVEILLANCE)
            if (source != null) {
                source.setGeoJson(buildSurveillanceFeatureCollection(points, selectedPoint?.id))
            }
        }
    }

    LaunchedEffect(isSatelliteMode, mapLibreRef) {
        mapLibreRef?.let { map ->
            applyStyle(map, isSatelliteMode)
        }
    }

    LaunchedEffect(selectedPoint?.id, mapLibreRef) {
        if (animateOnSelect && selectedPoint != null && mapLibreRef != null) {
            mapLibreRef?.animateCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(selectedPoint.latitude, selectedPoint.longitude),
                    focusZoom
                ),
                650
            )
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapViewRef?.onStart()
                Lifecycle.Event.ON_RESUME -> mapViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE -> mapViewRef?.onPause()
                Lifecycle.Event.ON_STOP -> mapViewRef?.onStop()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .shadow(3.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .border(1.5.dp, Color(0xFFA7F3D0), RoundedCornerShape(18.dp))
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                initMapEngine(ctx)
                val options = MapLibreMapOptions.createFromAttributes(ctx)
                    .textureMode(true)
                    .attributionEnabled(false)
                    .logoEnabled(false)
                    .compassEnabled(false)

                MapView(ctx, options).apply {
                    onCreate(null)
                    onStart()
                    onResume()

                    setOnTouchListener { v, event ->
                        when (event.actionMasked) {
                            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                                v.parent?.requestDisallowInterceptTouchEvent(true)
                            }
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                v.parent?.requestDisallowInterceptTouchEvent(false)
                            }
                        }
                        false
                    }

                    addOnDidFailLoadingMapListener { errorMessage ->
                        Log.e(TAG, "MapLibre failed loading map: $errorMessage")
                        if (!latestIsSatellite) {
                            mapLibreRef?.let { map ->
                                applyStyle(map, satellite = false, useFallbackStreet = true)
                            }
                        }
                    }

                    getMapAsync { map ->
                        map.uiSettings.isRotateGesturesEnabled = true
                        map.uiSettings.isTiltGesturesEnabled = true
                        map.uiSettings.isZoomGesturesEnabled = true
                        map.uiSettings.isScrollGesturesEnabled = true
                        map.setMinZoomPreference(3.0)
                        map.setMaxZoomPreference(18.0)

                        map.cameraPosition = CameraPosition.Builder()
                            .target(initialCenter)
                            .zoom(initialZoom)
                            .build()

                        map.addOnMapClickListener { latLng ->
                            val screenPoint = map.projection.toScreenLocation(latLng)
                            val hitFeatures = map.queryRenderedFeatures(
                                screenPoint,
                                LAYER_PIN_HIGH_SELECTED,
                                LAYER_PIN_LOW_SELECTED,
                                LAYER_PIN_HIGH,
                                LAYER_PIN_LOW,
                                LAYER_HALO_INNER_HIGH,
                                LAYER_HALO_INNER_LOW,
                                LAYER_HALO_OUTER_HIGH,
                                LAYER_HALO_OUTER_LOW
                            )
                            val clickedId = hitFeatures.firstOrNull()?.getStringProperty("id")
                            if (clickedId != null) {
                                val matched = latestPoints.find { it.id == clickedId }
                                if (matched != null) {
                                    latestOnPointSelected(matched)
                                    return@addOnMapClickListener true
                                }
                            }
                            false
                        }

                        mapLibreRef = map
                    }

                    mapViewRef = this
                }
            },
            onRelease = { view ->
                view.onPause()
                view.onStop()
                view.onDestroy()
                mapViewRef = null
                mapLibreRef = null
            }
        )

        if (showCoordinateBadge && !showRecommendationOverlay) {
            val activeCoordPoint = selectedPoint ?: points.firstOrNull()
            val coordText = if (activeCoordPoint != null) {
                formatDms(activeCoordPoint.latitude, activeCoordPoint.longitude)
            } else {
                "WGS 84 • 4°55'22\" S, 105°11'38\" E"
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.95f),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, GeoBorderLight),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = null,
                        tint = GeoGreenPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = coordText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GeoTextDark
                    )
                }
            }
        }

        if (showRecommendationOverlay) {
            AnimatedVisibility(
                visible = selectedPoint != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .fillMaxWidth(0.79f)
            ) {
                selectedPoint?.let { point ->
                    SurveillanceRecommendationCard(
                        point = point,
                        onClose = { onPointSelected(null) }
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSatelliteMode) GeoGreenPrimary else Color.White,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, if (isSatelliteMode) GeoGreenPrimary else GeoBorderLight),
                modifier = Modifier.clickable { isSatelliteMode = !isSatelliteMode }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isSatelliteMode) Icons.Default.Map else Icons.Default.SatelliteAlt,
                        contentDescription = "Ganti Mode Peta",
                        tint = if (isSatelliteMode) Color.White else GeoGreenPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSatelliteMode) "Peta" else "Satelit",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSatelliteMode) Color.White else GeoTextDark
                    )
                }
            }

            MapControlButton(icon = Icons.Default.Add) {
                mapLibreRef?.animateCamera(CameraUpdateFactory.zoomIn(), 300)
            }
            MapControlButton(icon = Icons.Default.Remove) {
                mapLibreRef?.animateCamera(CameraUpdateFactory.zoomOut(), 300)
            }
            MapControlButton(icon = Icons.Default.MyLocation) {
                val target = selectedPoint?.let { LatLng(it.latitude, it.longitude) } ?: initialCenter
                val zoom = if (selectedPoint != null) focusZoom else initialZoom
                mapLibreRef?.animateCamera(CameraUpdateFactory.newLatLngZoom(target, zoom), 600)
            }
        }

        if (showLegend) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.96f),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, GeoBorderLight),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(
                        text = "Keterangan Peta",
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        color = GeoTextDark
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    LegendItem("Tinggi (Waspada)", RiskLevel.TINGGI.color)
                    LegendItem("Rendah (Aman)", RiskLevel.RENDAH.color)
                }
            }
        }

        if (bottomEndContent != null) {
            bottomEndContent()
        }
    }
}

@Composable
private fun MapControlButton(
    icon: ImageVector,
    tint: Color = GeoTextDark,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, GeoBorderLight),
        modifier = Modifier
            .size(34.dp)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 1.5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 10.sp, color = GeoTextMuted)
    }
}
