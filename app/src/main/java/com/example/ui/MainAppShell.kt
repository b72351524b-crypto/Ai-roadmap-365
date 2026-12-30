package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.curriculum.PersianUtils
import com.example.data.model.AppScreen
import com.example.data.model.DayProgress
import com.example.data.model.MainUiState
import com.example.data.model.SubjectType
import com.example.ui.components.AmbientObsidianBackground
import com.example.ui.components.AppConfirmDialog
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.LessonDetailModal
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DailyLessonsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.ResourcesScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBorder
import com.example.ui.theme.BrandOrangeHover
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSidebar
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSubtle
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun MainAppShell(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { toast ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = toast.message)
        }
    }

    // Layered BackHandler: Confirm Dialog -> Lesson Modal -> Drawer -> Non-Dashboard screen
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
    BackHandler(
        enabled = !drawerState.isOpen &&
            state.activeLessonModal == null &&
            state.confirmDialog == null &&
            state.currentScreen != AppScreen.DASHBOARD
    ) {
        viewModel.navigateTo(AppScreen.DASHBOARD)
    }

    val nextExamPair = remember(state.selectedDay) {
        viewModel.getNextExamInfo(state.selectedDay)
    }

    AmbientObsidianBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isTabletOrWide = maxWidth >= 760.dp

                if (isTabletOrWide) {
                    // Wide Screen / Tablet: Persistent RTL Sidebar + Content Area
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(top = 14.dp)
                    ) {
                        SidebarContent(
                            state = state,
                            onSelectScreen = { screen -> viewModel.navigateTo(screen) },
                            showCloseButton = false,
                            onClose = {},
                            modifier = Modifier
                                .width(268.dp)
                                .fillMaxHeight()
                                .background(ObsidianSidebar)
                                .border(width = 1.dp, color = ObsidianBorder)
                        )

                        Scaffold(
                            containerColor = Color.Transparent,
                            snackbarHost = { AppSnackbarHost(snackbarHostState) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .imePadding()
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                ScreenContentArea(
                                    state = state,
                                    nextExamPair = nextExamPair,
                                    viewModel = viewModel,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 960.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Phone: Modal Drawer + Top Header + 5-item Bottom Navigation Bar
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet(
                                drawerContainerColor = ObsidianSidebar,
                                drawerContentColor = TextPrimary,
                                modifier = Modifier
                                    .width(292.dp)
                                    .fillMaxHeight()
                            ) {
                                SidebarContent(
                                    state = state,
                                    onSelectScreen = { screen ->
                                        viewModel.navigateTo(screen)
                                        scope.launch { drawerState.close() }
                                    },
                                    showCloseButton = true,
                                    onClose = { scope.launch { drawerState.close() } },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .windowInsetsPadding(WindowInsets.statusBars)
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                )
                            }
                        }
                    ) {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            topBar = {
                                MobileTopBar(
                                    state = state,
                                    onOpenDrawer = { scope.launch { drawerState.open() } }
                                )
                            },
                            bottomBar = {
                                MobileBottomBar(
                                    currentScreen = state.currentScreen,
                                    onSelectScreen = { viewModel.navigateTo(it) }
                                )
                            },
                            snackbarHost = { AppSnackbarHost(snackbarHostState) },
                            modifier = Modifier.fillMaxSize()
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .imePadding()
                            ) {
                                ScreenContentArea(
                                    state = state,
                                    nextExamPair = nextExamPair,
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            // Tiny non-intrusive, non-interactive (pointer-events: none) top-left LTR watermark
            TopLeftWatermark(
                modifier = Modifier
                    .align(AbsoluteAlignment.TopLeft)
                    .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                    .absolutePadding(left = 14.dp, top = 2.dp)
            )
        }
    }

    // Active Lesson Detail Modal
    state.activeLessonModal?.let { lesson ->
        val dayProg = state.progressMap[lesson.day] ?: DayProgress(lesson.day)
        val isCompleted = when (lesson.subject) {
            SubjectType.MATH -> dayProg.math
            SubjectType.PYTHON -> dayProg.python
            SubjectType.ENGLISH -> dayProg.english
        }
        LessonDetailModal(
            lesson = lesson,
            isCompleted = isCompleted,
            onDismiss = { viewModel.closeLessonModal() },
            onMarkLearned = { viewModel.markSubjectLearned(lesson.day, lesson.subject) }
        )
    }

    // Confirmation Dialog
    state.confirmDialog?.let { dialog ->
        AppConfirmDialog(
            state = dialog,
            onDismiss = { viewModel.dismissConfirmDialog() }
        )
    }
}

@Composable
private fun ScreenContentArea(
    state: MainUiState,
    nextExamPair: Pair<String, Int>,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = state.currentScreen,
        animationSpec = tween(durationMillis = 180),
        label = "screen_crossfade",
        modifier = modifier
    ) { screen ->
        when (screen) {
            AppScreen.DASHBOARD -> DashboardScreen(
                state = state,
                nextExamPair = nextExamPair,
                onOpenDaily = { viewModel.navigateTo(AppScreen.DAILY) },
                onSelectDay = { day, openDaily -> viewModel.selectDay(day, openDaily) },
                onToggleSubject = { subj -> viewModel.toggleSubject(state.selectedDay, subj) },
                onToggleReview = { viewModel.toggleReview(state.selectedDay) },
                onToggleOptional = { viewModel.toggleOptionalGerman(state.selectedDay) },
                onOpenLessonModal = { lesson -> viewModel.openLessonModal(lesson) },
                onSelectTimerPreset = { mins -> viewModel.selectTimerPreset(mins) },
                onToggleTimer = { viewModel.toggleTimer() },
                onResetTimer = { viewModel.resetTimer() },
                onNavigate = { target -> viewModel.navigateTo(target) }
            )
            AppScreen.DAILY -> DailyLessonsScreen(
                state = state,
                onSelectDay = { day -> viewModel.selectDay(day, false) },
                onToggleSubject = { subj -> viewModel.toggleSubject(state.selectedDay, subj) },
                onToggleReview = { viewModel.toggleReview(state.selectedDay) },
                onToggleOptional = { viewModel.toggleOptionalGerman(state.selectedDay) },
                onOpenLessonModal = { lesson -> viewModel.openLessonModal(lesson) },
                onMarkFullDayComplete = { viewModel.markFullDayComplete(state.selectedDay) },
                onClearDayTicks = { viewModel.requestClearDayTicks(state.selectedDay) },
                onUpdateNotes = { notes -> viewModel.updateDayNotes(state.selectedDay, notes) }
            )
            AppScreen.CALENDAR -> CalendarScreen(
                state = state,
                onSelectMonthFilter = { f -> viewModel.setMonthFilter(f) },
                onOpenDay = { day -> viewModel.selectDay(day, true) }
            )
            AppScreen.ROADMAP -> RoadmapScreen(
                onOpenMonthStartDay = { startDay -> viewModel.selectDay(startDay, true) }
            )
            AppScreen.EXAMS -> ExamsScreen(
                state = state,
                onSaveExam = { exam -> viewModel.saveExamRecord(exam) }
            )
            AppScreen.PROJECTS -> ProjectsScreen(
                state = state,
                onUpdateStatus = { id, status -> viewModel.updateProjectStatus(id, status) },
                onUpdateNotes = { id, notes -> viewModel.updateProjectNotes(id, notes) }
            )
            AppScreen.ANALYTICS -> AnalyticsScreen(
                state = state,
                onStartStudying = { viewModel.navigateTo(AppScreen.DAILY) }
            )
            AppScreen.RESOURCES -> ResourcesScreen(
                onToast = { msg, warn -> viewModel.emitToast(msg, warn) }
            )
            AppScreen.SETTINGS -> SettingsScreen(
                state = state,
                onSaveSettings = { s -> viewModel.saveSettings(s) },
                onBuildBackupJson = { viewModel.buildBackupJson() },
                onImportBackupJson = { json -> viewModel.importBackupJson(json) },
                onRequestFullReset = { viewModel.requestFullReset() },
                onToast = { msg, warn -> viewModel.emitToast(msg, warn) }
            )
        }
    }
}

@Composable
private fun MobileTopBar(
    state: MainUiState,
    onOpenDrawer: () -> Unit
) {
    Surface(
        color = ObsidianSidebar.copy(alpha = 0.96f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                    .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    BrandLogoMark(size = 38.dp, fontSize = 13)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مسیر ۳۶۵ روزه هوش مصنوعی",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "روز ${PersianUtils.toFa(state.selectedDay)} • ${state.currentScreen.title}",
                            style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                        .testTag("mobile_drawer_open_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = stringResource(R.string.cd_open_drawer),
                        tint = TextPrimary
                    )
                }
            }
            HorizontalDivider(color = ObsidianBorder)
        }
    }
}

@Composable
private fun MobileBottomBar(
    currentScreen: AppScreen,
    onSelectScreen: (AppScreen) -> Unit
) {
    val bottomScreens = remember { AppScreen.entries.filter { it.showInBottomBar } }
    Surface(
        color = ObsidianSidebar,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        NavigationBar(
            containerColor = ObsidianSidebar,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars,
            modifier = Modifier.fillMaxWidth()
        ) {
            bottomScreens.forEach { screen ->
                val selected = currentScreen == screen
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectScreen(screen) },
                    icon = {
                        Icon(
                            imageVector = screenIcon(screen, selected),
                            contentDescription = screen.shortTitle,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = screen.shortTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandOrange,
                        selectedTextColor = BrandOrangeHover,
                        unselectedIconColor = TextSubtle,
                        unselectedTextColor = TextSubtle,
                        indicatorColor = BrandOrangeSoft
                    ),
                    modifier = Modifier.testTag("bottom_nav_${screen.id}")
                )
            }
        }
    }
}

@Composable
private fun SidebarContent(
    state: MainUiState,
    onSelectScreen: (AppScreen) -> Unit,
    showCloseButton: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Brand Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                BrandLogoMark(size = 42.dp, fontSize = 14)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مهندسی هوش مصنوعی",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1
                    )
                }
            }
            if (showCloseButton) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_drawer),
                        tint = TextMuted
                    )
                }
            }
        }

        HorizontalDivider(color = ObsidianBorder)

        // All 9 Sections
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AppScreen.entries.forEach { screen ->
                val selected = state.currentScreen == screen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) BrandOrangeSoft else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (selected) BrandOrangeBorder else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectScreen(screen) }
                        .padding(horizontal = 14.dp)
                        .testTag("drawer_nav_${screen.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = screenIcon(screen, selected),
                        contentDescription = screen.title,
                        tint = if (selected) BrandOrange else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = screen.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) BrandOrangeHover else TextMuted,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(color = ObsidianBorder)

        // Yearly Progress Footer Card
        Box(modifier = Modifier.padding(14.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("پیشرفت سالانه", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(
                        text = PersianUtils.toFaPercent(state.analytics.yearPercent),
                        style = MaterialTheme.typography.labelMedium.merge(TabularNumberStyle),
                        color = BrandOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { state.analytics.completedDays / 365f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = BrandOrange,
                    trackColor = ObsidianCardElevated
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${PersianUtils.toFa(state.analytics.completedDays)} از ۳۶۵ روز تکمیل شده",
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                    color = TextSubtle
                )
            }
        }
    }
}

@Composable
private fun AppSnackbarHost(hostState: SnackbarHostState) {
    SnackbarHost(hostState = hostState) { data ->
        Snackbar(
            snackbarData = data,
            containerColor = ObsidianCardElevated,
            contentColor = TextPrimary,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .border(1.dp, BrandOrangeBorder, RoundedCornerShape(14.dp))
        )
    }
}

private fun screenIcon(screen: AppScreen, selected: Boolean): ImageVector = when (screen) {
    AppScreen.DASHBOARD -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
    AppScreen.DAILY -> if (selected) Icons.Rounded.School else Icons.Outlined.School
    AppScreen.CALENDAR -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
    AppScreen.ROADMAP -> if (selected) Icons.Rounded.Map else Icons.Outlined.Map
    AppScreen.EXAMS -> if (selected) Icons.Rounded.Quiz else Icons.Outlined.Quiz
    AppScreen.PROJECTS -> if (selected) Icons.Rounded.FolderSpecial else Icons.Outlined.FolderSpecial
    AppScreen.ANALYTICS -> if (selected) Icons.Rounded.BarChart else Icons.Outlined.BarChart
    AppScreen.RESOURCES -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
    AppScreen.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
}

@Composable
private fun TopLeftWatermark(modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = stringResource(R.string.watermark_author),
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            letterSpacing = 0.35.sp,
            color = TextPrimary.copy(alpha = 0.34f),
            maxLines = 1,
            softWrap = false,
            modifier = modifier.testTag("author_watermark")
        )
    }
}

