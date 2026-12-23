package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CameraRoll
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CameraRoll
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ai.configureAppCheck
import com.example.data.ai.ensureFirebaseAppInitialized
import com.example.ui.FiftyMmViewModel
import com.example.ui.screens.CameraViewfinderScreen
import com.example.ui.screens.FilmRollScreen
import com.example.ui.screens.FrameCritiqueDetailScreen
import com.example.ui.screens.InspirationGalleryScreen
import com.example.ui.screens.SettingsAndShareScreen
import com.example.ui.theme.FiftyMmTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object FiftyMmRoutes {
    const val CAMERA = "camera"
    const val FILM_ROLL = "film_roll"
    const val INSPIRATION = "inspiration"
    const val SETTINGS = "settings"
    const val CRITIQUE = "critique/{frameId}"

    fun critique(frameId: Long) = "critique/$frameId"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    NavDestinationItem(
        route = FiftyMmRoutes.CAMERA,
        label = "Máy ảnh",
        selectedIcon = Icons.Rounded.CameraAlt,
        unselectedIcon = Icons.Outlined.CameraAlt
    ),
    NavDestinationItem(
        route = FiftyMmRoutes.FILM_ROLL,
        label = "Cuộn phim",
        selectedIcon = Icons.Rounded.CameraRoll,
        unselectedIcon = Icons.Outlined.CameraRoll
    ),
    NavDestinationItem(
        route = FiftyMmRoutes.INSPIRATION,
        label = "Cảm hứng",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    NavDestinationItem(
        route = FiftyMmRoutes.SETTINGS,
        label = "Cài đặt",
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch Intent before UI or ViewModels
        configureAppCheck(this, intent)
        val firebaseReady = ensureFirebaseAppInitialized(this)

        enableEdgeToEdge()
        setContent {
            var currentUser by remember {
                mutableStateOf(
                    if (firebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
                )
            }
            DisposableEffect(firebaseReady) {
                if (!firebaseReady) {
                    onDispose { }
                } else {
                    val listener = FirebaseAuth.AuthStateListener { auth ->
                        currentUser = auth.currentUser
                    }
                    Firebase.auth.addAuthStateListener(listener)
                    onDispose { Firebase.auth.removeAuthStateListener(listener) }
                }
            }

            val uid = currentUser?.uid?.takeIf { it.isNotBlank() }
            val sessionKey = uid ?: "guest"
            key(sessionKey) {
                val db = remember(uid, firebaseReady) {
                    if (firebaseReady && uid != null) {
                        runCatching {
                            FirebaseFirestore.getInstance(
                                applicationContext.getString(R.string.firestore_database_id)
                            )
                        }.getOrNull()
                    } else {
                        null
                    }
                }
                val viewModel: FiftyMmViewModel = viewModel(
                    key = sessionKey,
                    factory = FiftyMmViewModel.factory(application, db)
                )
                val prefs by viewModel.preferences.collectAsStateWithLifecycle()

                FiftyMmTheme(themeMode = prefs.themeMode) {
                    FiftyMmAppShell(
                        viewModel = viewModel,
                        onAuthChanged = {
                            currentUser = if (firebaseReady) {
                                runCatching { Firebase.auth.currentUser }.getOrNull()
                            } else {
                                null
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FiftyMmAppShell(
    viewModel: FiftyMmViewModel,
    onAuthChanged: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topLevelDestinations.map { it.route }
    val isCameraRoute = currentRoute == FiftyMmRoutes.CAMERA
    var isCameraToolbarOpen by remember { mutableStateOf(false) }

    LaunchedEffect(currentRoute) {
        if (currentRoute != FiftyMmRoutes.CAMERA) {
            isCameraToolbarOpen = false
        }
    }

    BackHandler(enabled = isCameraRoute && isCameraToolbarOpen) {
        isCameraToolbarOpen = false
    }

    val navVisible = showTopLevelNav && (!isCameraRoute || isCameraToolbarOpen)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val isShortHeight = maxHeight < 480.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                AnimatedVisibility(
                    visible = navVisible && !useRail,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        androidx.compose.material3.HorizontalDivider(
                            thickness = 0.8.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        isCameraToolbarOpen = false
                                        navController.navigate(dest.route) {
                                            popUpTo(FiftyMmRoutes.CAMERA) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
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
                AnimatedVisibility(
                    visible = navVisible && useRail,
                    enter = expandHorizontally() + fadeIn(),
                    exit = shrinkHorizontally() + fadeOut()
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        isCameraToolbarOpen = false
                                        navController.navigate(dest.route) {
                                            popUpTo(FiftyMmRoutes.CAMERA) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = if (isShortHeight) null else {
                                        { Text(dest.label) }
                                    },
                                    alwaysShowLabel = !isShortHeight,
                                    modifier = Modifier.testTag("rail_${dest.route}")
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = FiftyMmRoutes.CAMERA,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(FiftyMmRoutes.CAMERA) {
                            CameraViewfinderScreen(
                                viewModel = viewModel,
                                isToolbarOpen = isCameraToolbarOpen,
                                onToggleToolbar = { isCameraToolbarOpen = !isCameraToolbarOpen },
                                onNavigateToFrameCritique = { frameId ->
                                    isCameraToolbarOpen = false
                                    navController.navigate(FiftyMmRoutes.critique(frameId))
                                },
                                onNavigateToInspiration = {
                                    isCameraToolbarOpen = false
                                    navController.navigate(FiftyMmRoutes.INSPIRATION) {
                                        popUpTo(FiftyMmRoutes.CAMERA) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateToFilmRoll = {
                                    isCameraToolbarOpen = false
                                    navController.navigate(FiftyMmRoutes.FILM_ROLL) {
                                        popUpTo(FiftyMmRoutes.CAMERA) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable(FiftyMmRoutes.FILM_ROLL) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.statusBars)
                            ) {
                                FilmRollScreen(
                                    viewModel = viewModel,
                                    onOpenFrame = { frameId ->
                                        navController.navigate(FiftyMmRoutes.critique(frameId))
                                    }
                                )
                            }
                        }

                        composable(FiftyMmRoutes.INSPIRATION) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.statusBars)
                            ) {
                                InspirationGalleryScreen(
                                    viewModel = viewModel,
                                    onApplySampleInCamera = { sample ->
                                        viewModel.applyInspirationSample(sample)
                                        navController.navigate(FiftyMmRoutes.CAMERA) {
                                            popUpTo(FiftyMmRoutes.CAMERA) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onTryGridDirectly = { grid ->
                                        viewModel.updatePreferences {
                                            it.copy(gridType = grid, contextAwareGridEnabled = false)
                                        }
                                        navController.navigate(FiftyMmRoutes.CAMERA) {
                                            popUpTo(FiftyMmRoutes.CAMERA) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }

                        composable(FiftyMmRoutes.SETTINGS) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.statusBars)
                            ) {
                                SettingsAndShareScreen(
                                    viewModel = viewModel,
                                    onAuthChanged = onAuthChanged
                                )
                            }
                        }

                        composable(
                            route = FiftyMmRoutes.CRITIQUE,
                            arguments = listOf(
                                navArgument("frameId") { type = NavType.LongType }
                            )
                        ) { entry ->
                            val frameId = entry.arguments?.getLong("frameId") ?: 0L
                            FrameCritiqueDetailScreen(
                                frameId = frameId,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
