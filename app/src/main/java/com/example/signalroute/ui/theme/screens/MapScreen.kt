package com.example.signalroute.ui.theme.screens

import android.Manifest
import android.content.pm.PackageManager
import android.preference.PreferenceManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.example.signalroute.BuildConfig
import com.example.signalroute.viewmodel.IncidentViewModel
import org.osmdroid.api.IMapController
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

fun createStadiaTileSource(
    apiKey: String,
    style: String = "alidade_smooth"
): OnlineTileSourceBase {
    return object : OnlineTileSourceBase(
        "Stadia_$style",
        0, 20, 256, ".png",
        arrayOf("https://tiles.stadiamaps.com/tiles/$style/")
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val z = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            return if (apiKey.isNotBlank()) {
                "$baseUrl$z/$x/$y$mImageFilenameEnding?api_key=$apiKey"
            } else {
                "$baseUrl$z/$x/$y$mImageFilenameEnding"
            }
        }
    }
}

@Composable
fun MapScreen(
    navController: NavHostController,
    incidentViewModel: IncidentViewModel
) {
    val context = LocalContext.current

    val kaolackPoint = GeoPoint(14.1554, -16.0738)
    var mapViewController by remember { mutableStateOf<IMapController?>(null) }
    var myLocationOverlay by remember { mutableStateOf<MyLocationNewOverlay?>(null) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
    }

    LaunchedEffect(hasLocationPermission) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val incidents by incidentViewModel.allIncidents.collectAsState(initial = emptyList())

    val quartiersCoords = mapOf(
        "Médina Baye" to GeoPoint(14.1633, -16.0750),
        "Léona" to GeoPoint(14.1500, -16.0800),
        "Parcelle" to GeoPoint(14.1450, -16.0650),
        "Darou Ridwane" to GeoPoint(14.1580, -16.0700),
        "Keur Socé" to GeoPoint(14.1520, -16.0900),
        "Ndorong" to GeoPoint(14.1400, -16.0700)
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxSize(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            Configuration.getInstance().load(
                                ctx,
                                PreferenceManager.getDefaultSharedPreferences(ctx)
                            )
                            Configuration.getInstance().userAgentValue = ctx.packageName
                            MapView(ctx).apply {
                                val stadiaKey = BuildConfig.STADIA_API_KEY.trim()
                                setTileSource(createStadiaTileSource(stadiaKey))
                                setMultiTouchControls(true)
                                controller.setZoom(14.0)
                                controller.setCenter(kaolackPoint)
                                mapViewController = controller

                                if (
                                    ContextCompat.checkSelfPermission(
                                        ctx,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                ) {
                                    val locationOverlay = MyLocationNewOverlay(
                                        GpsMyLocationProvider(ctx),
                                        this
                                    ).apply {
                                        enableMyLocation()
                                    }
                                    overlays.add(locationOverlay)
                                    myLocationOverlay = locationOverlay
                                }
                            }
                        },
                        update = { view ->
                            val existingLocationOverlay = myLocationOverlay
                            view.overlays.clear()
                            if (existingLocationOverlay != null) {
                                view.overlays.add(existingLocationOverlay)
                            }

                            incidents.forEach { incident ->
                                val marker = Marker(view).apply {
                                    position = GeoPoint(incident.latitude, incident.longitude)
                                    title = incident.quartier
                                    subDescription = incident.description
                                }
                                view.overlays.add(marker)
                            }
                            view.invalidate()
                        }
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        FloatingActionButton(
                            onClick = {
                                val lOverlay = myLocationOverlay
                                if (lOverlay != null && lOverlay.myLocation != null) {
                                    mapViewController?.animateTo(lOverlay.myLocation)
                                    mapViewController?.setZoom(16.0)
                                } else {
                                    lOverlay?.enableMyLocation()
                                    lOverlay?.myLocation?.let {
                                        mapViewController?.animateTo(it)
                                        mapViewController?.setZoom(16.0)
                                    }
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = "Ma position exacte"
                            )
                        }

                        FloatingActionButton(
                            onClick = {
                                mapViewController?.animateTo(kaolackPoint)
                                mapViewController?.setZoom(14.0)
                            },
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Centrer sur Kaolack"
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Quartiers de Kaolack",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quartiersCoords.keys.toList()) { quartier ->
                    AssistChip(
                        onClick = {
                            quartiersCoords[quartier]?.let { coords ->
                                mapViewController?.animateTo(coords)
                                mapViewController?.setZoom(16.0)
                            }
                        },
                        label = { Text(quartier) }
                    )
                }
            }
        }
    }
}