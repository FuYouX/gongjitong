package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FactoryDatabase
import com.example.data.FactoryRepository
import com.example.ui.AdjustmentsScreen
import com.example.ui.GlassNavItem
import com.example.ui.LiquidGlassBackdrop
import com.example.ui.LiquidGlassBottomDock
import com.example.ui.LiquidGlassNavRail
import com.example.ui.LiquidGlassPill
import com.example.ui.LiquidGlassSplashOverlay
import com.example.ui.ProfileSettingsScreen
import com.example.ui.ReportsScreen
import com.example.ui.WorkLogScreen
import com.example.ui.theme.GongJiTongTheme
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.FactoryViewModel
import com.example.viewmodel.PersonalDashboardData
import com.example.viewmodel.UiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            var themeMode by remember { mutableStateOf(ThemeMode.load(context)) }
            var themeStyle by remember { mutableStateOf(AppThemeStyle.load(context)) }
            val systemDark = isSystemInDarkTheme()
            val modeDark = when (themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // DEEP_SEA is inherently dark and overrides light/dark mode
            val isDark = themeStyle == AppThemeStyle.DEEP_SEA || modeDark

            DisposableEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
                onDispose {}
            }

            var showSplash by remember { mutableStateOf(true) }

            GongJiTongTheme(style = themeStyle, darkTheme = modeDark) {
                Box(modifier = Modifier.fillMaxSize()) {
                    PersonalWorkLogShell(
                        isDark = isDark,
                        onToggleDarkMode = {
                            val next = if (modeDark) ThemeMode.LIGHT else ThemeMode.DARK
                            themeMode = next
                            ThemeMode.save(context, next)
                        },
                        themeStyle = themeStyle,
                        onThemeStyleChange = { style ->
                            themeStyle = style
                            AppThemeStyle.save(context, style)
                        },
                        themeMode = themeMode,
                        onThemeModeChange = { mode ->
                            themeMode = mode
                            ThemeMode.save(context, mode)
                        }
                    )

                    AnimatedVisibility(
                        visible = showSplash,
                        exit = fadeOut(animationSpec = tween(durationMillis = 360))
                    ) {
                        LiquidGlassSplashOverlay(
                            isDark = isDark,
                            onFinished = { showSplash = false }
                        )
                    }
                }
            }
        }
    }
}

private data class NavDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val DESTINATIONS = listOf(
    NavDestination(R.string.tab_worklog, Icons.Filled.EditCalendar, Icons.Outlined.EditCalendar, "nav_tab_worklog"),
    NavDestination(R.string.tab_adjustments, Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard, "nav_tab_adjustments"),
    NavDestination(R.string.tab_reports, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_tab_reports"),
    NavDestination(R.string.tab_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_tab_profile")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalWorkLogShell(
    isDark: Boolean,
    onToggleDarkMode: () -> Unit,
    themeStyle: AppThemeStyle,
    onThemeStyleChange: (AppThemeStyle) -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    val viewModel: FactoryViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dao = FactoryDatabase.getInstance(app).factoryDao()
                FactoryViewModel(repository = FactoryRepository(dao))
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }
    val glass = LocalGlassPalette.current

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val activeData = (uiState as? UiState.Success<PersonalDashboardData>)?.data
    val navItems = DESTINATIONS.map {
        GlassNavItem(
            label = stringResource(it.labelRes),
            selectedIcon = it.selectedIcon,
            unselectedIcon = it.unselectedIcon,
            testTag = it.testTag
        )
    }

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Living optical mesh behind all frosted Liquid Glass cards
            LiquidGlassBackdrop()

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 700.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                            SnackbarHost(snackbarHostState) { snackbarData ->
                                Snackbar(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                                    contentColor = MaterialTheme.colorScheme.inverseOnSurface
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(snackbarData.visuals.message)
                                    }
                                }
                            }
                        },
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = when (selectedTab) {
                                            0 -> "个人记工"
                                            1 -> "补贴与扣罚"
                                            2 -> "月度工资条"
                                            else -> "工价与设置"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            actions = {
                                // One-tap Liquid Glass Day / Night switcher
                                LiquidGlassPill(
                                    onClick = onToggleDarkMode,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .testTag("theme_mode_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = if (isDark) "切换到白天模式" else "切换到黑夜模式",
                                        tint = if (isDark) glass.amberFg else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(20.dp)
                                    )
                                }

                                activeData?.let { data ->
                                    LiquidGlassPill(
                                        onClick = { selectedTab = 3 },
                                        shape = RoundedCornerShape(20.dp),
                                        selected = selectedTab == 3,
                                        modifier = Modifier
                                            .padding(end = 10.dp)
                                            .widthIn(max = 120.dp)
                                            .testTag("profile_quick_chip")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Person,
                                                contentDescription = "进入我的设置",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = data.profile.workerName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent,
                                scrolledContainerColor = Color.Transparent,
                                titleContentColor = MaterialTheme.colorScheme.onBackground,
                                actionIconContentColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    },
                bottomBar = {
                    if (!useNavRail) {
                        LiquidGlassBottomDock(
                            items = navItems,
                            selectedIndex = selectedTab,
                            onSelect = { selectedTab = it }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        LiquidGlassNavRail(
                            items = navItems,
                            selectedIndex = selectedTab,
                            onSelect = { selectedTab = it }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 860.dp)
                        ) {
                            when (val state = uiState) {
                                is UiState.Loading -> {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator()
                                        Text(
                                            text = "正在加载个人记工数据...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 12.dp)
                                        )
                                    }
                                }

                                is UiState.Error -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "本地数据读取失败",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = state.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 8.dp)
                                        )
                                    }
                                }

                                is UiState.Success -> {
                                    val data = state.data
                                    AnimatedContent(
                                        targetState = selectedTab,
                                        transitionSpec = {
                                            val direction = if (targetState > initialState) 1 else -1
                                            (slideInHorizontally(tween(260)) { direction * it / 6 } + fadeIn(tween(260)))
                                                .togetherWith(
                                                    slideOutHorizontally(tween(220)) { -direction * it / 6 } +
                                                        androidx.compose.animation.fadeOut(tween(180))
                                                )
                                        },
                                        label = "tab_content"
                                    ) { tab ->
                                    when (tab) {
                                        0 -> WorkLogScreen(
                                            data = data,
                                            onStepDate = viewModel::stepDate,
                                            onSelectDate = viewModel::selectDate,
                                            onSelectToday = viewModel::selectToday,
                                            onSaveWorkLog = viewModel::saveWorkLog,
                                            onDeleteWorkLog = viewModel::deleteWorkLog,
                                            onSaveExpense = viewModel::saveExpense,
                                            onDeleteExpense = viewModel::deleteExpense
                                        )

                                        1 -> AdjustmentsScreen(
                                            data = data,
                                            onStepMonth = viewModel::stepMonth,
                                            onSaveAdjustment = viewModel::saveAdjustment,
                                            onDeleteAdjustment = viewModel::deleteAdjustment
                                        )

                                        2 -> ReportsScreen(
                                            data = data,
                                            onStepMonth = viewModel::stepMonth,
                                            onFeedbackMessage = viewModel::emitMessage
                                        )

                                        3 -> ProfileSettingsScreen(
                                            data = data,
                                            onSaveProfile = viewModel::saveProfile,
                                            onSavePieceItem = viewModel::savePieceItem,
                                            onDeletePieceItem = viewModel::deletePieceItem,
                                            themeStyle = themeStyle,
                                            onThemeStyleChange = onThemeStyleChange,
                                            themeMode = themeMode,
                                            onThemeModeChange = onThemeModeChange
                                        )
                                    }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
