package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AerialViewModel
import com.example.ui.components.tvFocusScale
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FullscreenScreensaver
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.DeepNight
import com.example.ui.theme.GlacierDeep
import com.example.ui.theme.GlacierIce
import com.example.ui.theme.MutedCloud
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SkydriftTheme
import com.example.ui.theme.SoftMist

enum class AppDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    EXPLORE(
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_explore"
    ),
    FAVORITES(
        labelRes = R.string.nav_favorites,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_favorites"
    ),
    SETTINGS(
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            SkydriftTheme {
                SkydriftTvApp()
            }
        }
    }
}

@Composable
private fun SkydriftTvApp(
    viewModel: AerialViewModel = viewModel()
) {
    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val filteredAssets by viewModel.filteredAssets.collectAsStateWithLifecycle()
    val favoriteAssets by viewModel.favoriteAssets.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.EXPLORE) }

    val session = activeSession
    if (session != null) {
        FullscreenScreensaver(
            playlist = session.playlist,
            startIndex = session.startIndex,
            settings = settings,
            favoriteIds = favoriteIds,
            onToggleFavorite = viewModel::toggleFavorite,
            onExit = viewModel::exitScreensaver
        )
        return
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF0A101B), ObsidianVoid, Color(0xFF080C14))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        NavigationRail(
            modifier = Modifier
                .fillMaxHeight()
                .width(108.dp),
            containerColor = DeepNight.copy(alpha = 0.96f),
            contentColor = SoftMist,
            header = {
                Column(
                    modifier = Modifier.padding(top = 22.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tv,
                        contentDescription = "Android TV",
                        tint = GlacierIce,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "TV",
                        style = MaterialTheme.typography.labelSmall,
                        color = GlacierIce.copy(alpha = 0.85f)
                    )
                }
            }
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppDestination.entries.forEach { dest ->
                    val selected = currentDestination == dest
                    NavigationRailItem(
                        selected = selected,
                        onClick = { currentDestination = dest },
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = stringResource(dest.labelRes)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(dest.labelRes),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = GlacierIce,
                            selectedTextColor = GlacierIce,
                            indicatorColor = GlacierDeep,
                            unselectedIconColor = MutedCloud,
                            unselectedTextColor = MutedCloud
                        ),
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .tvFocusScale(
                                shape = RoundedCornerShape(18.dp),
                                focusedBorderColor = GlacierIce,
                                unfocusedBorderColor = Color.Transparent,
                                scaleFocused = 1.07f
                            )
                            .testTag(dest.testTag)
                    )
                }
            }
        }

        // Subtle vertical divider separating navigation rail from content canvas
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(BorderHairline.copy(alpha = 0.45f))
        )

        Box(modifier = Modifier.weight(1f)) {
            Crossfade(
                targetState = currentDestination,
                animationSpec = tween(durationMillis = 220),
                label = "tv_tab_crossfade"
            ) { destination ->
                when (destination) {
                    AppDestination.EXPLORE -> ExploreScreen(
                        catalogState = catalogState,
                        filteredAssets = filteredAssets,
                        selectedCategory = selectedCategory,
                        favoriteIds = favoriteIds,
                        activeQuality = settings.quality,
                        onSelectCategory = viewModel::selectCategory,
                        onStartScreensaver = viewModel::startScreensaver,
                        onPlayAsset = viewModel::startScreensaverFromAsset,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onRetry = viewModel::refreshCatalog
                    )
                    AppDestination.FAVORITES -> FavoritesScreen(
                        favoriteAssets = favoriteAssets,
                        onStartFavorites = viewModel::startScreensaver,
                        onPlayAsset = viewModel::startScreensaverFromAsset,
                        onToggleFavorite = viewModel::toggleFavorite
                    )
                    AppDestination.SETTINGS -> SettingsScreen(
                        settings = settings,
                        onQualityChange = viewModel::setQuality,
                        onAutoShuffleChange = viewModel::setAutoShuffle,
                        onLoopCurrentChange = viewModel::setLoopCurrent,
                        onShowClockChange = viewModel::setShowClock,
                        onShowDateChange = viewModel::setShowDate,
                        onShowLocationCaptionsChange = viewModel::setShowLocationCaptions,
                        onOledDriftChange = viewModel::setOledDrift,
                        onRefreshFeed = viewModel::refreshCatalog
                    )
                }
            }
        }
    }
}
