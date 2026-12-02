package com.novamusic.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.novamusic.app.data.prefs.AppSettings
import com.novamusic.app.ui.components.MiniPlayer
import com.novamusic.app.ui.components.NovaBackground
import com.novamusic.app.ui.components.NovaBottomBar
import com.novamusic.app.ui.components.PlaybackErrorBanner
import com.novamusic.app.ui.navigation.NovaRoute
import com.novamusic.app.ui.screens.details.AlbumDetailScreen
import com.novamusic.app.ui.screens.details.ArtistDetailScreen
import com.novamusic.app.ui.screens.details.DownloadsScreen
import com.novamusic.app.ui.screens.details.FavoritesScreen
import com.novamusic.app.ui.screens.details.HistoryScreen
import com.novamusic.app.ui.screens.details.LocalLibraryScreen
import com.novamusic.app.ui.screens.details.MixDetailScreen
import com.novamusic.app.ui.screens.details.PlaylistDetailScreen
import com.novamusic.app.ui.screens.equalizer.EqualizerScreen
import com.novamusic.app.ui.screens.home.HomeScreen
import com.novamusic.app.ui.screens.info.AboutScreen
import com.novamusic.app.ui.screens.info.PrivacyScreen
import com.novamusic.app.ui.screens.library.LibraryScreen
import com.novamusic.app.ui.screens.player.PlayerScreen
import com.novamusic.app.ui.screens.queue.QueueScreen
import com.novamusic.app.ui.screens.search.SearchScreen
import com.novamusic.app.ui.screens.settings.SettingsScreen

@Composable
fun NovaApp(
    settings: AppSettings,
    shellViewModel: NovaShellViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val playback by shellViewModel.playbackState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTab = NovaRoute.tabs.any { it.path == currentRoute }
    val isPlayer = currentRoute == NovaRoute.Player.path
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val openUrl: (String) -> Unit = remember {
        { url ->
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }.onFailure {
                Toast.makeText(context, "No app can open this link.", Toast.LENGTH_SHORT).show()
            }
        }
    }
    val openPlayer = { navController.navigate(NovaRoute.Player.path) }
    val back: () -> Unit = { navController.popBackStack() }
    val openAlbum: (com.novamusic.app.core.model.Album) -> Unit = { album ->
        navController.navigate(NovaRoute.AlbumDetail.of(album.providerId, album.id, album.title))
    }
    val openArtist: (com.novamusic.app.core.model.Artist) -> Unit = { artist ->
        navController.navigate(NovaRoute.ArtistDetail.of(artist.providerId, artist.name))
    }
    val openMix: (com.novamusic.app.core.model.NovaMix) -> Unit = { mix ->
        navController.navigate(NovaRoute.Mix.of(mix.id))
    }

    NovaBackground {
        NavHost(
            navController = navController,
            startDestination = NovaRoute.Home.path,
            enterTransition = {
                fadeIn(tween(240)) + slideInHorizontally(tween(260)) { it / 14 }
            },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { fadeIn(tween(200)) },
            popExitTransition = {
                fadeOut(tween(180)) + slideOutHorizontally(tween(260)) { it / 14 }
            },
            modifier = Modifier.fillMaxSize(),
        ) {
            composable(NovaRoute.Home.path) {
                HomeScreen(
                    onOpenSearch = {
                        navController.navigate(NovaRoute.Search.path) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenLibrary = {
                        navController.navigate(NovaRoute.Library.path) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenPlaylist = { id -> navController.navigate(NovaRoute.Playlist.of(id)) },
                    onOpenAlbum = openAlbum,
                    onOpenArtist = openArtist,
                    onOpenMix = openMix,
                )
            }
            composable(NovaRoute.Search.path) {
                SearchScreen(
                    onOpenAlbum = openAlbum,
                    onOpenArtist = openArtist,
                )
            }
            composable(NovaRoute.Library.path) {
                LibraryScreen(
                    onOpenFavorites = { navController.navigate(NovaRoute.Favorites.path) },
                    onOpenHistory = { navController.navigate(NovaRoute.History.path) },
                    onOpenDownloads = { navController.navigate(NovaRoute.Downloads.path) },
                    onOpenLocal = { navController.navigate("local") },
                    onOpenPlaylist = { id -> navController.navigate(NovaRoute.Playlist.of(id)) },
                )
            }
            composable(NovaRoute.Settings.path) {
                SettingsScreen(
                    onOpenEqualizer = { navController.navigate(NovaRoute.Equalizer.path) },
                    onOpenAbout = { navController.navigate(NovaRoute.About.path) },
                    onOpenPrivacy = { navController.navigate(NovaRoute.Privacy.path) },
                    onOpenUrl = openUrl,
                )
            }
            composable(NovaRoute.Player.path) {
                PlayerScreen(
                    onBack = back,
                    onOpenQueue = { navController.navigate(NovaRoute.Queue.path) },
                    onOpenEqualizer = { navController.navigate(NovaRoute.Equalizer.path) },
                    onOpenSource = openUrl,
                )
            }
            composable(NovaRoute.Queue.path) {
                QueueScreen(onBack = back)
            }
            composable(NovaRoute.Equalizer.path) {
                EqualizerScreen(onBack = back)
            }
            composable(NovaRoute.About.path) {
                AboutScreen(onBack = back, onOpenUrl = openUrl)
            }
            composable(NovaRoute.Privacy.path) {
                PrivacyScreen(onBack = back)
            }
            composable(NovaRoute.Favorites.path) {
                FavoritesScreen(onBack = back)
            }
            composable(NovaRoute.History.path) {
                HistoryScreen(onBack = back)
            }
            composable(NovaRoute.Downloads.path) {
                DownloadsScreen(onBack = back)
            }
            composable("local") {
                LocalLibraryScreen(onBack = back)
            }
            composable(
                route = NovaRoute.Playlist.path,
                arguments = listOf(navArgument("playlistId") { type = NavType.StringType }),
            ) {
                PlaylistDetailScreen(onBack = back)
            }
            composable(
                route = NovaRoute.Mix.path,
                arguments = listOf(navArgument("mixId") { type = NavType.StringType }),
            ) {
                MixDetailScreen(onBack = back)
            }
            composable(
                route = NovaRoute.AlbumDetail.path,
                arguments = listOf(
                    navArgument("providerId") { type = NavType.StringType },
                    navArgument("albumId") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType },
                ),
            ) {
                AlbumDetailScreen(onBack = back)
            }
            composable(
                route = NovaRoute.ArtistDetail.path,
                arguments = listOf(
                    navArgument("providerId") { type = NavType.StringType },
                    navArgument("name") { type = NavType.StringType },
                ),
            ) {
                ArtistDetailScreen(onBack = back)
            }
        }

        if (!isPlayer) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
            ) {
                playback.error?.let { error ->
                    PlaybackErrorBanner(
                        message = error,
                        onDismiss = shellViewModel::openErrorDismiss,
                    )
                }
                MiniPlayer(
                    state = playback,
                    onOpenPlayer = openPlayer,
                    onTogglePlay = shellViewModel::togglePlayPause,
                    onNext = shellViewModel::next,
                )
                if (isTab) {
                    NovaBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route.path) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                } else {
                    Box(Modifier.navigationBarsPadding().padding(top = 4.dp))
                }
            }
        }
    }
}
