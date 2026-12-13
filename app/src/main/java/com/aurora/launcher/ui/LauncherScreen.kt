package com.aurora.launcher.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.TvLazyRow
import androidx.tv.foundation.lazy.list.items
import com.aurora.launcher.domain.AppEntry
import com.aurora.launcher.domain.MediaItem
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val RailNames = listOf("Continuar assistindo", "Destaques", "Entretenimento", "Jogos")

@Composable
private fun mediaAccent(item: MediaItem): Color {
    val colors = MaterialTheme.colorScheme
    return when (item.category) {
        "Continuar assistindo" -> colors.secondary
        "Destaques" -> colors.primary
        "Entretenimento" -> colors.tertiary
        "Jogos" -> colors.secondaryContainer
        else -> colors.primaryContainer
    }
}

@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    onLaunchApp: (AppEntry) -> Unit,
    onAppSettings: (AppEntry) -> Unit,
    onUninstall: (AppEntry) -> Unit,
    onSystemSettings: () -> Unit,
    onNetworkSettings: () -> Unit,
    onBluetoothSettings: () -> Unit,
    onDisplaySettings: () -> Unit,
    onAppsSettings: () -> Unit,
    onExportOrder: () -> Unit,
    onImportOrder: () -> Unit,
    onChooseWallpaper: () -> Unit,
    onUseAuroraGradient: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableStateOf("Para você") }
    var searchOpen by remember { mutableStateOf(false) }
    var drawerOpen by remember { mutableStateOf(false) }
    var contextApp by remember { mutableStateOf<AppEntry?>(null) }
    var addAppsOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = drawerOpen) { drawerOpen = false }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        state.preferences.wallpaperUri?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.background.copy(alpha = 0.72f), BlendMode.Darken),
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(Modifier.fillMaxSize()) {
            TopBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                onSearch = { searchOpen = true },
                onSettings = { drawerOpen = true }
            )
            Crossfade(
                targetState = selectedTab,
                animationSpec = AuroraMotion.transition(AuroraMotion.ScreenTransitionMillis),
                label = "launcher screen"
            ) { tab -> when (tab) {
                "Para você" -> HomeScreen(
                    state = state,
                    onLaunchApp = onLaunchApp,
                    onAppContext = { contextApp = it },
                    onAddApps = { addAppsOpen = true },
                    onExplore = { selectedTab = "Biblioteca" }
                )
                "Apps" -> AppsScreen(
                    apps = state.apps,
                    showMobile = state.preferences.showMobileApps,
                    onShowMobile = viewModel::setShowMobileApps,
                    onLaunchApp = onLaunchApp,
                    onAppContext = { contextApp = it }
                )
                "Biblioteca" -> LibraryScreen(state.media)
                else -> LauncherSettingsScreen(
                    heroEnabled = state.preferences.heroEnabled,
                    visibleRails = state.preferences.visibleRails,
                    onHeroEnabled = viewModel::setHeroEnabled,
                    onRailsChanged = viewModel::setVisibleRails,
                    onSystemSettings = onSystemSettings,
                    onExportOrder = onExportOrder,
                    onImportOrder = onImportOrder,
                    onChooseWallpaper = onChooseWallpaper,
                    onUseAuroraGradient = onUseAuroraGradient
                )
            } }
        }

        AnimatedVisibility(
            visible = drawerOpen,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(AuroraMotion.transition(AuroraMotion.DrawerEnterMillis)) +
                slideInHorizontally(animationSpec = AuroraMotion.transition(AuroraMotion.DrawerEnterMillis), initialOffsetX = { it / 5 }),
            exit = fadeOut(AuroraMotion.transition(AuroraMotion.DrawerExitMillis)) +
                slideOutHorizontally(animationSpec = AuroraMotion.transition(AuroraMotion.DrawerExitMillis), targetOffsetX = { it / 5 })
        ) {
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.62f)).onKeyEvent {
                    if (it.key == Key.Back && it.type == KeyEventType.KeyUp) { drawerOpen = false; true } else false
                })
                QuickDrawer(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    onDismiss = { drawerOpen = false },
                    onSystemSettings = onSystemSettings,
                    onNetworkSettings = onNetworkSettings,
                    onBluetoothSettings = onBluetoothSettings,
                    onDisplaySettings = onDisplaySettings,
                    onAppsSettings = onAppsSettings,
                    onAuroraSettings = { drawerOpen = false; selectedTab = "Configurações" }
                )
            }
        }
    }

    if (searchOpen) {
        SearchDialog(state.apps, state.media, onDismiss = { searchOpen = false }, onLaunchApp = {
            searchOpen = false
            onLaunchApp(it)
        })
    }
    contextApp?.let { app ->
        AppContextDialog(
            app = app,
            isFavorite = app.packageName in state.preferences.favoritePackages,
            onDismiss = { contextApp = null },
            onToggleFavorite = { viewModel.toggleFavorite(app.packageName); contextApp = null },
            onMove = { viewModel.moveFavorite(app.packageName, it) },
            onAppSettings = { onAppSettings(app); contextApp = null },
            onUninstall = { onUninstall(app); contextApp = null }
        )
    }
    if (addAppsOpen) {
        AddAppsDialog(
            apps = state.apps.filterNot { it.packageName in state.preferences.favoritePackages },
            onDismiss = { addAppsOpen = false },
            onAdd = { viewModel.toggleFavorite(it.packageName) }
        )
    }
}

@Composable
private fun TopBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    onSearch: () -> Unit,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    Row(
        Modifier.fillMaxWidth().height(78.dp).padding(horizontal = 54.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FocusButton("⌕", onClick = onSearch, contentDescription = "Buscar", compact = true)
        Spacer(Modifier.width(32.dp))
        listOf("Para você", "Apps", "Biblioteca", "Configurações").forEach { tab ->
            NavTab(tab, selectedTab == tab) { onTabSelected(tab) }
        }
        Spacer(Modifier.weight(1f))
        Text(networkLabel(context), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.width(18.dp))
        ClockText()
        Spacer(Modifier.width(18.dp))
        FocusButton("⚙", onClick = onSettings, contentDescription = "Configurações rápidas", compact = true)
    }
}

@Composable
private fun NavTab(label: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (focused) AuroraMotion.SubtleFocusScale else 1f,
        animationSpec = AuroraMotion.FocusSpring,
        label = "navigation focus scale"
    )
    Text(
        text = label,
        color = if (selected || focused) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = if (selected || focused) FontWeight.SemiBold else FontWeight.Normal,
        modifier = Modifier.scale(scale)
            .shadow(
                if (focused) 12.dp else 0.dp,
                shape = CircleShape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.26f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.26f)
            )
            .onFocusChanged { focused = it.isFocused }
            .combinedClickable(onClick = onClick)
            .focusable()
            .border(if (focused) 2.5.dp else 0.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (focused) 0.9f else 0f), CircleShape)
            .background(if (selected || focused) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.background.copy(alpha = 0f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 11.dp)
    )
}

@Composable
private fun ClockText() {
    var currentTime by remember { mutableStateOf("--:--") }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
            delay(30_000)
        }
    }
    Text(currentTime, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
}

@Suppress("MissingPermission")
private fun networkLabel(context: Context): String {
    val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return ""
    val capabilities = connectivity.getNetworkCapabilities(connectivity.activeNetwork) ?: return "Offline"
    return when {
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        else -> "Online"
    }
}

@Composable
private fun HomeScreen(
    state: LauncherUiState,
    onLaunchApp: (AppEntry) -> Unit,
    onAppContext: (AppEntry) -> Unit,
    onAddApps: () -> Unit,
    onExplore: () -> Unit
) {
    val heroItems = (state.media + state.media).take(4)
    var ambientColor by remember { mutableStateOf(MaterialTheme.colorScheme.primary) }
    val animatedAmbient by animateColorAsState(
        targetValue = ambientColor,
        animationSpec = AuroraMotion.transition(AuroraMotion.AmbientTransitionMillis),
        label = "ambient expressive backdrop"
    )
    val backgroundColor = MaterialTheme.colorScheme.background
    var heroIndex by remember { mutableIntStateOf(0) }
    var heroFocused by remember { mutableStateOf(false) }
    LaunchedEffect(heroIndex, heroFocused, state.preferences.heroEnabled) {
        if (state.preferences.heroEnabled && !heroFocused) {
            delay(AuroraMotion.HeroAdvanceMillis)
            heroIndex = (heroIndex + 1) % heroItems.size.coerceAtLeast(1)
        }
    }

    Box(Modifier.fillMaxSize().drawBehind {
        drawRect(Brush.radialGradient(
            colors = listOf(animatedAmbient.copy(alpha = 0.21f), backgroundColor.copy(alpha = 0f)),
            center = Offset(size.width * 0.76f, size.height * 0.16f),
            radius = size.maxDimension * 1.05f
        ))
    }) {
      TvLazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(bottom = 48.dp),
          verticalArrangement = Arrangement.spacedBy(15.dp)
      ) {
        if (state.preferences.heroEnabled && heroItems.isNotEmpty()) {
            item {
                HeroBanner(
                    item = heroItems[heroIndex],
                    page = heroIndex,
                    pageCount = heroItems.size,
                    onPrevious = { heroIndex = (heroIndex - 1 + heroItems.size) % heroItems.size },
                    onNext = { heroIndex = (heroIndex + 1) % heroItems.size },
                    onFocusChanged = { heroFocused = it },
                    onAmbientColor = { ambientColor = it },
                    onExplore = onExplore
                )
            }
        }
        item {
            AppsRail(
                apps = state.favorites,
                onLaunchApp = onLaunchApp,
                onAppContext = onAppContext,
                onAddApps = onAddApps,
                onAmbientColor = { ambientColor = it }
            )
        }
        items(RailNames.filter { it in state.preferences.visibleRails }) { rail ->
            MediaRail(rail, state.media.filter { it.category == rail }.ifEmpty { state.media }) { ambientColor = it }
        }
      }
    }
}

@Composable
private fun HeroBanner(
    item: MediaItem,
    page: Int,
    pageCount: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    onAmbientColor: (Color) -> Unit,
    onExplore: () -> Unit
) {
    val accent = mediaAccent(item)
    val backdrop by animateColorAsState(accent, animationSpec = AuroraMotion.transition(AuroraMotion.AmbientTransitionMillis), label = "hero backdrop")
    var actionFocused by remember { mutableStateOf(false) }
    val actionScale by animateFloatAsState(
        if (actionFocused) AuroraMotion.SubtleFocusScale else 1f,
        animationSpec = AuroraMotion.FocusSpring,
        label = "hero action focus scale"
    )
    Box(
        Modifier.fillMaxWidth().height(365.dp).padding(horizontal = 38.dp, vertical = 12.dp)
            .clip(MaterialTheme.shapes.large)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)), MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.large)
            .onFocusChanged {
                onFocusChanged(it.hasFocus)
                if (it.hasFocus) onAmbientColor(accent)
            }
    ) {
        Crossfade(
            targetState = item.artworkUri,
            animationSpec = AuroraMotion.transition(AuroraMotion.DialogEnterMillis),
            label = "hero artwork"
        ) { artwork ->
            artwork?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.background.copy(alpha = 0.52f), BlendMode.Darken),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    listOf(backdrop.copy(alpha = 0.38f), MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.84f), MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
                ),
                MaterialTheme.shapes.large
            )
        )
        Column(Modifier.align(Alignment.CenterStart).padding(start = 54.dp).width(600.dp)) {
            Crossfade(
                targetState = item.category,
                animationSpec = AuroraMotion.transition(AuroraMotion.DialogEnterMillis),
                label = "hero category"
            ) { category ->
                Text(category.uppercase(), color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Crossfade(
                targetState = item.title,
                animationSpec = AuroraMotion.transition(AuroraMotion.DialogEnterMillis),
                label = "hero title"
            ) { title ->
                Text(title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.displaySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(10.dp))
            Crossfade(
                targetState = item.subtitle,
                animationSpec = AuroraMotion.transition(AuroraMotion.DialogEnterMillis),
                label = "hero subtitle"
            ) { subtitle ->
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onExplore,
                    modifier = Modifier.scale(actionScale).onFocusChanged { actionFocused = it.isFocused }
                        .shadow(
                            if (actionFocused) 14.dp else 0.dp,
                            shape = CircleShape,
                            ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                        .border(if (actionFocused) 2.5.dp else 0.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Text("Explorar biblioteca")
                }
                Spacer(Modifier.width(22.dp))
                Text("${page + 1}  /  $pageCount", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
        }
        Row(Modifier.align(Alignment.CenterEnd).padding(end = 34.dp), verticalAlignment = Alignment.CenterVertically) {
            FocusButton("‹", onClick = onPrevious, contentDescription = "Anterior", compact = true)
            Spacer(Modifier.width(12.dp))
            FocusButton("›", onClick = onNext, contentDescription = "Próximo", compact = true)
        }
    }
}

@Composable
private fun AppsRail(
    apps: List<AppEntry>,
    onLaunchApp: (AppEntry) -> Unit,
    onAppContext: (AppEntry) -> Unit,
    onAddApps: () -> Unit,
    onAmbientColor: (Color) -> Unit
) {
    Column {
        Text("Seus apps", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 58.dp, bottom = 10.dp))
        TvLazyRow(
            contentPadding = PaddingValues(horizontal = 52.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                AppTile(app, onClick = { onLaunchApp(app) }, onLongClick = { onAppContext(app) }, onAmbientColor = onAmbientColor)
            }
            item { AddAppTile(onAddApps) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppTile(
    app: AppEntry,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAmbientColor: (Color) -> Unit = {}
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (focused) AuroraMotion.FocusedScale else 1f,
        animationSpec = AuroraMotion.FocusSpring,
        label = "app focus scale"
    )
    val bitmap = remember(app.icon) { app.icon.toBitmap(96, 96) }
    val icon = remember(bitmap) { bitmap.asImageBitmap() }
    val fallbackColor = MaterialTheme.colorScheme.primary.toArgb()
    var iconColor by remember(app.packageName) { mutableIntStateOf(fallbackColor) }
    LaunchedEffect(bitmap) {
        iconColor = withContext(Dispatchers.Default) {
            Palette.from(bitmap).generate().getVibrantColor(fallbackColor)
        }
        if (focused) onAmbientColor(Color(iconColor))
    }
    Column(
        Modifier.width(132.dp).height(126.dp).scale(scale)
            .shadow(
                if (focused) 18.dp else 0.dp,
                shape = MaterialTheme.shapes.medium,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onAmbientColor(Color(iconColor))
            }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .focusable()
            .border(if (focused) 2.5.dp else 1.dp, if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.36f), MaterialTheme.shapes.medium)
            .background(Color(iconColor).copy(alpha = 0.36f), MaterialTheme.shapes.medium)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(icon, contentDescription = app.label, modifier = Modifier.size(58.dp))
        Spacer(Modifier.height(8.dp))
        Text(app.label, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AddAppTile(onClick: () -> Unit) {
    FocusButton("+", onClick, contentDescription = "Adicionar app", compact = false, modifier = Modifier.size(132.dp, 126.dp))
}

@Composable
private fun MediaRail(title: String, mediaItems: List<MediaItem>, onAmbientColor: (Color) -> Unit = {}) {
    Column {
        Text(title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 58.dp, bottom = 10.dp))
        TvLazyRow(contentPadding = PaddingValues(horizontal = 52.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(mediaItems) { item -> MediaCard(item, onAmbientColor) }
        }
    }
}

@Composable
private fun MediaCard(item: MediaItem, onAmbientColor: (Color) -> Unit = {}) {
    val color = mediaAccent(item)
    val portrait = item.category == "Entretenimento"
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (focused) AuroraMotion.FocusedScale else 1f,
        animationSpec = AuroraMotion.FocusSpring,
        label = "media focus scale"
    )
    Box(
        Modifier.width(if (portrait) 140.dp else 250.dp)
            .height(if (portrait) 210.dp else 156.dp).scale(scale)
            .shadow(
                if (focused) 18.dp else 0.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onAmbientColor(color)
            }
            .focusable()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.48f), MaterialTheme.colorScheme.surfaceContainerLow)), RoundedCornerShape(20.dp))
            .border(if (focused) 2.5.dp else 1.dp, if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
    ) {
        item.artworkUri?.let { artwork ->
            AsyncImage(
                model = artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.background.copy(alpha = 0.38f), BlendMode.Darken),
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.92f)))
        ))
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(15.dp)) {
            Text(item.title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (item.progress > 0) {
                Spacer(Modifier.height(9.dp))
                Box(Modifier.fillMaxWidth().height(3.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f), CircleShape)) {
                    Box(Modifier.fillMaxWidth(item.progress.coerceIn(0f, 1f)).fillMaxHeight().background(MaterialTheme.colorScheme.primary, CircleShape))
                }
            }
        }
    }
}

@Composable
private fun AppsScreen(
    apps: List<AppEntry>,
    showMobile: Boolean,
    onShowMobile: (Boolean) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onAppContext: (AppEntry) -> Unit
) {
    var category by remember { mutableStateOf("Todos") }
    val visible = apps.filter { app ->
        when (category) {
            "TV" -> app.hasLeanbackActivity
            "Mobile" -> !app.hasLeanbackActivity
            "0–9" -> app.label.firstOrNull()?.isDigit() == true
            else -> showMobile || app.hasLeanbackActivity
        }
    }
        .sortedBy { it.label.lowercase() }
    Column(Modifier.fillMaxSize().padding(horizontal = 54.dp)) {
        Row(Modifier.fillMaxWidth().height(74.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Aplicativos", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.width(30.dp))
            listOf("Todos", "TV", "Mobile", "0–9").forEach { option ->
                FilterChip(option, category == option) { category = option }
                Spacer(Modifier.width(8.dp))
            }
            Spacer(Modifier.weight(1f))
            Text("Apps mobile", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            Switch(checked = showMobile, onCheckedChange = onShowMobile)
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(6),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            gridItems(visible, key = { it.packageName }) { app ->
                AppTile(app, onClick = { onLaunchApp(app) }, onLongClick = { onAppContext(app) })
            }
        }
    }
}

@Composable
private fun LibraryScreen(mediaItems: List<MediaItem>) {
    Column(Modifier.fillMaxSize().padding(start = 58.dp, top = 36.dp)) {
        Text("Biblioteca", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(18.dp))
        Text("Sua mídia e seus canais", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(24.dp))
        TvLazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) { items(mediaItems) { MediaCard(it) } }
    }
}

@Composable
private fun LauncherSettingsScreen(
    heroEnabled: Boolean,
    visibleRails: Set<String>,
    onHeroEnabled: (Boolean) -> Unit,
    onRailsChanged: (Set<String>) -> Unit,
    onSystemSettings: () -> Unit,
    onExportOrder: () -> Unit,
    onImportOrder: () -> Unit,
    onChooseWallpaper: () -> Unit,
    onUseAuroraGradient: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 64.dp, vertical = 28.dp)) {
        Text("Configurações do Aurora", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(24.dp))
        SettingToggle("Banner em destaque", "Exibir carrossel principal", heroEnabled, onHeroEnabled)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), modifier = Modifier.padding(vertical = 10.dp))
        Text("Fileiras da tela inicial", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
        RailNames.forEach { rail ->
            SettingToggle(rail, "Mostrar na página Para você", rail in visibleRails) { enabled ->
                onRailsChanged(if (enabled) visibleRails + rail else visibleRails - rail)
            }
        }
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionButton("Papel de parede", onChooseWallpaper)
            ActionButton("Gradiente Aurora", onUseAuroraGradient)
            ActionButton("Exportar favoritos", onExportOrder)
            ActionButton("Importar favoritos", onImportOrder)
            ActionButton("Configurações do sistema", onSystemSettings)
        }
    }
}

@Composable
private fun SettingToggle(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val switchScale by animateFloatAsState(
        if (focused) AuroraMotion.FocusedScale else 1f,
        animationSpec = AuroraMotion.FocusSpring,
        label = "setting switch focus scale"
    )
    Row(Modifier.fillMaxWidth().height(54.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.scale(switchScale).onFocusChanged { focused = it.isFocused }
                .border(if (focused) 2.5.dp else 0.dp, MaterialTheme.colorScheme.primary, CircleShape)
        )
    }
}

@Composable
private fun QuickDrawer(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onSystemSettings: () -> Unit,
    onNetworkSettings: () -> Unit,
    onBluetoothSettings: () -> Unit,
    onDisplaySettings: () -> Unit,
    onAppsSettings: () -> Unit,
    onAuroraSettings: () -> Unit
) {
    Column(
        modifier.fillMaxHeight().width(390.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp))
            .padding(26.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Acesso rápido", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(4.dp))
        ActionButton("Rede e Wi-Fi", onNetworkSettings)
        ActionButton("Bluetooth", onBluetoothSettings)
        ActionButton("Tela e som", onDisplaySettings)
        ActionButton("Aplicativos", onAppsSettings)
        ActionButton("Configurações do Android", onSystemSettings)
        ActionButton("Aurora Launcher", onAuroraSettings)
        Spacer(Modifier.weight(1f))
        ActionButton("Fechar", onDismiss)
    }
}

@Composable
private fun SearchDialog(apps: List<AppEntry>, media: List<MediaItem>, onDismiss: () -> Unit, onLaunchApp: (AppEntry) -> Unit) {
    var query by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(AuroraMotion.transition(AuroraMotion.DialogEnterMillis)) +
                    scaleIn(AuroraMotion.transition(AuroraMotion.DialogEnterMillis), initialScale = 0.96f)
            ) {
                Column(Modifier.fillMaxWidth(0.78f).background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.large).padding(30.dp)) {
            Text("Buscar", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineLarge)
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp).background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(18.dp)).padding(15.dp),
                decorationBox = { inner -> if (query.isEmpty()) Text("Nome do aplicativo", color = MaterialTheme.colorScheme.onSurfaceVariant); inner() }
            )
            val matches = apps.filter { it.label.contains(query, ignoreCase = true) }.take(8)
            val matchingMedia = media.filter {
                it.title.contains(query, ignoreCase = true) || it.subtitle.contains(query, ignoreCase = true)
            }.take(6)
            matches.forEach { app ->
                ActionButton(app.label) { onLaunchApp(app) }
            }
            if (matchingMedia.isNotEmpty()) {
                Text("Conteúdos", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                matchingMedia.forEach { item ->
                    Text("${item.title}  ·  ${item.subtitle}", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 7.dp))
                }
            }
            if (matches.isEmpty() && matchingMedia.isEmpty()) Text("Nenhum resultado encontrado", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
}

@Composable
private fun AppContextDialog(
    app: AppEntry,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onMove: (Int) -> Unit,
    onAppSettings: () -> Unit,
    onUninstall: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(AuroraMotion.transition(AuroraMotion.DialogEnterMillis)) +
                    scaleIn(AuroraMotion.transition(AuroraMotion.DialogEnterMillis), initialScale = 0.96f)
            ) {
                Column(Modifier.width(430.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.large).padding(26.dp)) {
            Text(app.label, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(18.dp))
            ActionButton("Mover para a esquerda", { onMove(-1) })
            ActionButton("Mover para a direita", { onMove(1) })
            ActionButton(if (isFavorite) "Remover dos favoritos" else "Adicionar aos favoritos", onToggleFavorite)
            ActionButton("Informações do app", onAppSettings)
            ActionButton("Desinstalar", onUninstall)
            ActionButton("Fechar", onDismiss)
        }
      }
    }
}

@Composable
private fun AddAppsDialog(apps: List<AppEntry>, onDismiss: () -> Unit, onAdd: (AppEntry) -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(AuroraMotion.transition(AuroraMotion.DialogEnterMillis)) +
                    scaleIn(AuroraMotion.transition(AuroraMotion.DialogEnterMillis), initialScale = 0.96f)
            ) {
                Column(Modifier.width(640.dp).background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.large).padding(26.dp)) {
            Text("Adicionar aos favoritos", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(14.dp))
            TvLazyColumn(Modifier.height(440.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(apps, key = { it.packageName }) { app ->
                    ActionButton(app.label) { onAdd(app) }
                }
            }
            ActionButton("Concluir", onDismiss)
        }
      }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (focused) AuroraMotion.SubtleFocusScale else 1f,
        animationSpec = AuroraMotion.FocusSpring,
        label = "filter focus scale"
    )
    Surface(
        onClick = onClick,
        modifier = Modifier.scale(scale).onFocusChanged { focused = it.isFocused },
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        border = if (focused) BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary) else null
    ) { Text(label, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium) }
}

@Composable
private fun FocusButton(
    label: String,
    onClick: () -> Unit,
    contentDescription: String,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val buttonShape = if (compact) CircleShape else MaterialTheme.shapes.medium
    val scale by animateFloatAsState(
        if (focused) AuroraMotion.FocusedScale else 1f,
        animationSpec = AuroraMotion.FocusSpring,
        label = "button focus scale"
    )
    Surface(
        onClick = onClick,
        modifier = modifier.scale(scale).onFocusChanged { focused = it.isFocused }
            .shadow(
                if (focused) 14.dp else 0.dp,
                shape = buttonShape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            )
            .semantics { this.contentDescription = contentDescription },
        shape = buttonShape,
        color = if (focused) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = if (focused) BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Box(Modifier.padding(horizontal = if (compact) 15.dp else 20.dp, vertical = if (compact) 11.dp else 18.dp), contentAlignment = Alignment.Center) {
            Text(label, color = MaterialTheme.colorScheme.onSurface, style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineLarge)
        }
    }
}

@Composable
private fun ActionButton(label: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = MaterialTheme.shapes.medium
    val scale by animateFloatAsState(
        if (focused) AuroraMotion.SubtleFocusScale else 1f,
        animationSpec = AuroraMotion.FocusSpring,
        label = "action focus scale"
    )
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp).scale(scale)
            .onFocusChanged { focused = it.isFocused }
            .shadow(
                if (focused) 14.dp else 0.dp,
                shape = shape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            ),
        shape = shape,
        color = if (focused) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = if (focused) BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
            Text(label, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Normal)
        }
    }
}
