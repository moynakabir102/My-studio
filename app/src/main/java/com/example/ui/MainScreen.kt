package com.example.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ActivityEntry
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.ReportPeriod
import com.example.ui.components.ActiveCategoryLogSection
import com.example.ui.components.DashboardTilesSection
import com.example.ui.components.DeveloperWatermark
import com.example.ui.components.HowToInstallSection
import com.example.ui.components.RainbowHeader
import com.example.ui.components.ReportsAndBackupSection
import com.example.ui.components.ShareAppDialog
import com.example.ui.components.SpotRoadMapSection
import com.example.ui.components.VisualMapSection
import com.example.ui.theme.RainbowBrush
import com.example.ui.theme.RainbowCyan
import com.example.util.ReportExportHelper
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    val allEntries by viewModel.allEntries.collectAsStateWithLifecycle()
    val selectedCat by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val currentPeriod by viewModel.currentPeriod.collectAsStateWithLifecycle()
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
    val lastLocation by viewModel.currentLocationCoords.collectAsStateWithLifecycle()
    val snackMsg by viewModel.snackBarMessage.collectAsStateWithLifecycle()

    var activeBottomNav by remember { mutableIntStateOf(0) }
    var showShareDialog by remember { mutableStateOf(false) }

    // Filter entries by current period (daily, weekly, monthly, yearly)
    val periodEntries by remember(allEntries, currentPeriod) {
        derivedStateOf {
            val cutoff = System.currentTimeMillis() - currentPeriod.getDurationMillis()
            allEntries.filter { it.timestamp >= cutoff }
        }
    }

    // Permission Launcher for Location and Notifications
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val locationGranted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locationGranted) {
            viewModel.fetchAndNotifyCurrentLocation()
        }
    }

    // File Picker for JSON import
    val jsonFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { inputStream ->
                    val reader = BufferedReader(InputStreamReader(inputStream))
                    val jsonString = reader.readText()
                    viewModel.importFromJson(jsonString)
                }
            } catch (e: Exception) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("ফাইল পড়তে ব্যর্থ হয়েছে: ${e.message}")
                }
            }
        }
    }

    // Show Snackbar messages from ViewModel
    LaunchedEffect(snackMsg) {
        snackMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackBarMessage()
        }
    }

    fun requestLocationAndNotify() {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val permissionsToAsk = mutableListOf<String>()
        if (!fineGranted && !coarseGranted) {
            permissionsToAsk.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permissionsToAsk.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val notifGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!notifGranted) {
                permissionsToAsk.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissionsToAsk.isNotEmpty()) {
            permissionLauncher.launch(permissionsToAsk.toTypedArray())
        } else {
            viewModel.fetchAndNotifyCurrentLocation()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            RainbowHeader(
                currentLang = currentLang,
                onLangSelected = { viewModel.setLanguage(it) },
                currentTheme = currentTheme,
                onThemeSelected = { viewModel.setTheme(it) },
                lastLocation = lastLocation,
                onShareAppClicked = { showShareDialog = true },
                modifier = Modifier.statusBarsPadding()
            )
        },
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showShareDialog = true },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .border(2.dp, RainbowBrush, CircleShape)
                    .testTag("fab_share_app")
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(RainbowBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = AppStrings.shareApp(currentLang),
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        bottomBar = {
            CustomBottomNav(
                activeIndex = activeBottomNav,
                onNavSelected = { index ->
                    activeBottomNav = index
                    coroutineScope.launch {
                        when (index) {
                            0 -> listState.animateScrollToItem(0) // Dashboards
                            1 -> listState.animateScrollToItem(1) // Log
                            2 -> listState.animateScrollToItem(2) // Reports & Backup
                            3 -> listState.animateScrollToItem(4) // Spot Road Maps
                            4 -> listState.animateScrollToItem(5) // How to Install
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // 1. All Dashboards Overview Grid
                DashboardTilesSection(
                    entries = allEntries,
                    selectedCategory = selectedCat,
                    onCategorySelected = { catId ->
                        viewModel.selectCategory(catId)
                        coroutineScope.launch {
                            listState.animateScrollToItem(1)
                        }
                    },
                    onNotifyLocationClicked = { requestLocationAndNotify() },
                    onShareAppClicked = { showShareDialog = true },
                    lang = currentLang
                )
            }

            item {
                // 2. Selected Category Log & Entry Form
                ActiveCategoryLogSection(
                    selectedCategoryId = selectedCat,
                    entries = allEntries,
                    onAddEntry = { label, valueStr, loc ->
                        viewModel.addEntry(label, valueStr, loc)
                    },
                    onDeleteEntry = { id -> viewModel.deleteEntry(id) },
                    currentLocation = lastLocation,
                    onFetchLocation = { requestLocationAndNotify() },
                    lang = currentLang
                )
            }

            item {
                // 3. Reports, Visual Flow Map & Stats
                ReportsAndBackupSection(
                    period = currentPeriod,
                    onPeriodChanged = { viewModel.setPeriod(it) },
                    periodEntries = periodEntries,
                    allEntries = allEntries,
                    onPrintPdf = {
                        ReportExportHelper.printOrSavePdf(context, currentPeriod, periodEntries, currentLang)
                    },
                    onGmailBackup = {
                        val json = viewModel.exportToJson()
                        val summary = "Period: ${currentPeriod.name}\nTotal Entries: ${periodEntries.size}\nTotal Hours: ${periodEntries.sumOf { it.value }}"
                        ReportExportHelper.shareToGmail(context, json, summary)
                    },
                    onExportJson = {
                        val json = viewModel.exportToJson()
                        ReportExportHelper.shareJsonBackup(context, json)
                    },
                    onImportJson = {
                        jsonFilePickerLauncher.launch("application/json")
                    },
                    onClearAll = {
                        viewModel.clearAll()
                    },
                    onShareAppClicked = { showShareDialog = true },
                    lang = currentLang
                )
            }

            item {
                // 4. Interactive Visual Journey & Flow Map
                VisualMapSection(
                    entries = periodEntries,
                    lang = currentLang
                )
            }

            item {
                // 5. Individual Spot Road Maps (প্রতিটি স্পটের জন্য আলাদা রোড ম্যাপ)
                SpotRoadMapSection(
                    entries = allEntries,
                    lang = currentLang,
                    onShowMessage = { msg ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(msg)
                        }
                    }
                )
            }

            item {
                // 6. How to Install (PWA One-Tap Home Screen Guide)
                HowToInstallSection(
                    lang = currentLang,
                    onShowQrClicked = { showShareDialog = true }
                )
            }

            item {
                // 7. Developer Watermark
                DeveloperWatermark(lang = currentLang)
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }

    if (showShareDialog) {
        ShareAppDialog(
            lang = currentLang,
            onDismiss = { showShareDialog = false },
            onCopied = { msg ->
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(msg)
                }
            }
        )
    }
}

@Composable
fun CustomBottomNav(
    activeIndex: Int,
    onNavSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = MaterialTheme.colorScheme.surface,
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val navItems = listOf(
                Pair("🌈", "Dashboards"),
                Pair("✍️", "Log"),
                Pair("📊", "Reports"),
                Pair("🛣️", "Road Map"),
                Pair("📲", "Install")
            )

            navItems.forEachIndexed { index, (emoji, title) ->
                val isSelected = activeIndex == index

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onNavSelected(index) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("nav_item_$index"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = emoji, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = title,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (isSelected) RainbowCyan else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
