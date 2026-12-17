package com.example.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesomeMosaic
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.ImportScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MachineScreen
import com.example.ui.screens.MakeItSheet
import com.example.ui.screens.QrCodeScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TutorialsScreen

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopDestinations = listOf(
    NavDestination("studio", R.string.nav_studio, Icons.Filled.AutoAwesomeMosaic, Icons.Outlined.AutoAwesomeMosaic, "nav_studio"),
    NavDestination("library", R.string.nav_library, Icons.Filled.GridView, Icons.Outlined.GridView, "nav_library"),
    NavDestination("import", R.string.nav_import, Icons.Filled.FileUpload, Icons.Outlined.FileUpload, "nav_import"),
    NavDestination("tutorials", R.string.nav_tutorials, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_tutorials"),
    NavDestination("machine", R.string.nav_machine, Icons.Filled.Bluetooth, Icons.Outlined.Bluetooth, "nav_machine"),
    NavDestination("qr", R.string.nav_qr, Icons.Filled.QrCode2, Icons.Outlined.QrCode2, "nav_qr")
)

@Composable
fun CutCraftApp(viewModel: StudioViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "studio"

    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val bluetoothState by viewModel.bluetoothState.collectAsStateWithLifecycle()
    val allDesigns by viewModel.allDesigns.collectAsStateWithLifecycle()
    val filteredDesigns by viewModel.filteredDesigns.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val favoritesOnly by viewModel.favoritesOnly.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val cutHistory by viewModel.cutHistory.collectAsStateWithLifecycle()
    val tutorialProgress by viewModel.tutorialProgress.collectAsStateWithLifecycle()
    val traceDraft by viewModel.traceDraft.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    val configuration = LocalConfiguration.current
    val useNavRail = configuration.screenWidthDp >= 600 ||
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!useNavRail) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    TopDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        val label = stringResource(dest.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTop(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    TopDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        val label = stringResource(dest.labelRes)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTop(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = navController,
                    startDestination = "studio"
                ) {
                    composable("studio") {
                        StudioScreen(
                            studioState = studioState,
                            preferences = preferences,
                            bluetoothState = bluetoothState,
                            viewModel = viewModel,
                            onNavigateToLibrary = { navigateTop("library") },
                            onNavigateToMachine = { navigateTop("machine") }
                        )
                    }
                    composable("library") {
                        LibraryScreen(
                            designs = filteredDesigns,
                            totalDesignCount = allDesigns.size,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            favoritesOnly = favoritesOnly,
                            sortOrder = sortOrder,
                            viewModel = viewModel,
                            onOpenInStudio = { design ->
                                viewModel.openDesignInStudio(design)
                                navigateTop("studio")
                            },
                            onNavigateToImport = { navigateTop("import") }
                        )
                    }
                    composable("import") {
                        ImportScreen(
                            allDesigns = allDesigns,
                            traceDraft = traceDraft,
                            viewModel = viewModel,
                            onOpenDesignInStudio = { design ->
                                viewModel.openDesignInStudio(design)
                                navigateTop("studio")
                            },
                            onNavigateToStudio = { navigateTop("studio") }
                        )
                    }
                    composable("tutorials") {
                        TutorialsScreen(
                            tutorials = viewModel.tutorials,
                            progressMap = tutorialProgress,
                            viewModel = viewModel,
                            onPracticeInStudio = { designId ->
                                viewModel.openDesignByIdInStudio(designId)
                                navigateTop("studio")
                            }
                        )
                    }
                    composable("machine") {
                        MachineScreen(
                            bluetoothState = bluetoothState,
                            cutHistory = cutHistory,
                            viewModel = viewModel,
                            onOpenQrTab = { navigateTop("qr") }
                        )
                    }
                    composable("qr") {
                        QrCodeScreen(
                            onCopied = { viewModel.showMessage("Copied APK link to clipboard") }
                        )
                    }
                }
            }
        }
    }

    if (studioState.showMakeItSheet) {
        MakeItSheet(
            studioState = studioState,
            bluetoothState = bluetoothState,
            viewModel = viewModel,
            onConnectMachineClick = { navigateTop("machine") }
        )
    }
}
