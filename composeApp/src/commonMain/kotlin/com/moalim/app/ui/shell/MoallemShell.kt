package com.moalim.app.ui.shell

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.data.repository.StudentsRepository
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.navigation.AddExceptionalClassRoute
import com.moalim.app.navigation.AddStudentRoute
import com.moalim.app.navigation.AttendanceRoute
import com.moalim.app.navigation.ClassDetailRoute
import com.moalim.app.navigation.GroupDetailsRoute
import com.moalim.app.navigation.GroupFormRoute
import com.moalim.app.navigation.GroupsRoute
import com.moalim.app.navigation.PaymentsRoute
import com.moalim.app.navigation.ScheduleRoute
import com.moalim.app.navigation.SettingsRoute
import com.moalim.app.navigation.StatisticsRoute
import com.moalim.app.navigation.StudentsRoute
import com.moalim.app.navigation.TopLevelDestination
import com.moalim.app.ui.attendance.AttendanceScreen
import com.moalim.app.ui.attendance.AttendanceViewModel
import com.moalim.app.ui.classdetail.ClassDetailModal
import com.moalim.app.ui.classdetail.ClassDetailScreen
import com.moalim.app.ui.classdetail.ClassDetailViewModel
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.localizedDesktopLabel
import com.moalim.app.ui.components.localizedMobileLabel
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.groups.GroupDetailsScreen
import com.moalim.app.ui.groups.GroupDetailsViewModel
import com.moalim.app.ui.groups.GroupFormModal
import com.moalim.app.ui.groups.GroupFormScreen
import com.moalim.app.ui.groups.GroupFormViewModel
import com.moalim.app.ui.groups.GroupsScreen
import com.moalim.app.ui.payments.PaymentsScreen
import com.moalim.app.ui.schedule.AddExceptionalClassModal
import com.moalim.app.ui.schedule.AddExceptionalClassScreen
import com.moalim.app.ui.schedule.AddExceptionalClassViewModel
import com.moalim.app.ui.schedule.ScheduleScreen
import com.moalim.app.ui.settings.SettingsScreen
import com.moalim.app.ui.statistics.StatisticsScreen
import com.moalim.app.ui.students.AddStudentModal
import com.moalim.app.ui.students.AddStudentScreen
import com.moalim.app.ui.students.AddStudentViewModel
import com.moalim.app.ui.students.StudentsScreen
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.app_name
import moalim.composeapp.generated.resources.ic_moallem_logo
import moalim.composeapp.generated.resources.live_class_prefix
import moalim.composeapp.generated.resources.nav_settings
import moalim.composeapp.generated.resources.nav_statistics
import moalim.composeapp.generated.resources.teacher_badge
import moalim.composeapp.generated.resources.toggle_theme_dark
import moalim.composeapp.generated.resources.toggle_theme_light
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val DESKTOP_BREAKPOINT = 840.dp

/**
 * Adaptive RTL Navigation Shell matched to Stitch:
 * - Desktop (`node_11184677409735693312`): Browser-style raised tabs on `surfaceContainerLow`,
 *   overdue payments badge, detailed live session pill, teacher badge, and theme toggle.
 * - Mobile (`node_17662694448777027267`): Crisp top header + fixed bottom navigation bar with bottom clearance.
 */
@Composable
fun MoallemShell(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
    teacherBadgeText: String? = null,
    initialDestination: TopLevelDestination = TopLevelDestination.SCHEDULE,
    onDestinationChanged: (TopLevelDestination) -> Unit = {},
    onSignOut: (() -> Unit)? = null,
    navController: NavHostController = rememberNavController(),
    scheduleRepository: ScheduleRepository = koinInject(),
    studentsRepository: StudentsRepository = koinInject(),
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val allSessions by scheduleRepository.sessions.collectAsStateWithLifecycle()
    val allStudents by studentsRepository.students.collectAsStateWithLifecycle()
    val liveSession = allSessions.firstOrNull { it.status == ClassSessionStatus.LIVE }
    val overdueCount = allStudents.count { it.paymentStatus == PaymentStatus.OVERDUE }

    // Stitch Modal/Bottom-Sheet Overlay States (Issue #2)
    var modalSessionCounter by rememberSaveable { mutableIntStateOf(0) }
    var showAddExceptionalClassModal by rememberSaveable { mutableStateOf(false) }
    var showAddStudentModal by rememberSaveable { mutableStateOf(false) }
    var showGroupFormModal by rememberSaveable { mutableStateOf(false) }
    var editingGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeClassDetailId by rememberSaveable { mutableStateOf<String?>(null) }

    val activeDestination = when {
        currentDestination == null -> initialDestination
        currentDestination.hasRoute<GroupsRoute>() ||
            currentDestination.hasRoute<GroupDetailsRoute>() ||
            currentDestination.hasRoute<GroupFormRoute>() -> TopLevelDestination.GROUPS
        currentDestination.hasRoute<StudentsRoute>() ||
            currentDestination.hasRoute<AddStudentRoute>() -> TopLevelDestination.STUDENTS
        currentDestination.hasRoute<PaymentsRoute>() -> TopLevelDestination.PAYMENTS
        currentDestination.hasRoute<StatisticsRoute>() -> TopLevelDestination.STATISTICS
        currentDestination.hasRoute<SettingsRoute>() -> TopLevelDestination.SETTINGS
        else -> TopLevelDestination.SCHEDULE
    }

    LaunchedEffect(currentDestination, activeDestination) {
        if (currentDestination != null) {
            onDestinationChanged(activeDestination)
        }
    }

    fun navigateTo(destination: TopLevelDestination) {
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isDesktopLayout = maxWidth >= DESKTOP_BREAKPOINT

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (isDesktopLayout) {
                    DesktopBrowserTabHeader(
                        activeDestination = activeDestination,
                        isDarkTheme = isDarkTheme,
                        teacherBadgeText = teacherBadgeText,
                        liveSession = liveSession,
                        overdueCount = overdueCount,
                        onOpenLiveClass = { session ->
                            activeClassDetailId = session.id
                        },
                        onSelectDestination = ::navigateTo,
                        onToggleTheme = onToggleTheme,
                        onOpenSettings = { navigateTo(TopLevelDestination.SETTINGS) },
                    )
                } else {
                    MobileTopHeader(
                        activeDestination = activeDestination,
                        isDarkTheme = isDarkTheme,
                        teacherBadgeText = teacherBadgeText,
                        onToggleTheme = onToggleTheme,
                        onOpenStatistics = { navigateTo(TopLevelDestination.STATISTICS) },
                        onOpenSettings = { navigateTo(TopLevelDestination.SETTINGS) },
                    )
                }
            },
            bottomBar = {
                if (!isDesktopLayout) {
                    MobileBottomNavigationBar(
                        activeDestination = activeDestination,
                        overdueCount = overdueCount,
                        onSelectDestination = ::navigateTo,
                    )
                }
            },
        ) { innerPadding ->
            val bottomClearance = if (isDesktopLayout) 0.dp else 16.dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(bottom = bottomClearance),
            ) {
                NavHost(
                    navController = navController,
                    startDestination = initialDestination.route,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    composable<ScheduleRoute> {
                        ScheduleScreen(
                            onClassClick = { classId ->
                                activeClassDetailId = classId
                            },
                            onStartAttendance = { classId ->
                                navController.navigate(AttendanceRoute(classId))
                            },
                            onAddExceptionalClass = {
                                modalSessionCounter += 1
                                showAddExceptionalClassModal = true
                            },
                        )
                    }
                    composable<AddExceptionalClassRoute> {
                        AddExceptionalClassScreen(
                            onBack = { navController.popBackStack() },
                            onCreated = { navController.popBackStack() },
                        )
                    }
                    composable<ClassDetailRoute> { backStackEntry ->
                        val route = backStackEntry.toRoute<ClassDetailRoute>()
                        val detailViewModel: ClassDetailViewModel = koinViewModel(
                            key = "class-detail-${route.classId}",
                            parameters = { parametersOf(route.classId) },
                        )
                        ClassDetailScreen(
                            viewModel = detailViewModel,
                            onBack = { navController.popBackStack() },
                            onOpenAttendance = { id ->
                                navController.navigate(AttendanceRoute(id))
                            },
                            onOpenClass = { id ->
                                navController.navigate(ClassDetailRoute(id))
                            },
                        )
                    }
                    composable<AttendanceRoute> { backStackEntry ->
                        val route = backStackEntry.toRoute<AttendanceRoute>()
                        val attendanceViewModel: AttendanceViewModel = koinViewModel(
                            key = "attendance-${route.classId}",
                            parameters = { parametersOf(route.classId) },
                        )
                        AttendanceScreen(
                            viewModel = attendanceViewModel,
                            onBack = { navController.popBackStack() },
                            onFinished = { navController.popBackStack() },
                        )
                    }
                    composable<GroupsRoute> {
                        GroupsScreen(
                            onOpenGroup = { groupId ->
                                navController.navigate(GroupDetailsRoute(groupId))
                            },
                            onAddGroup = {
                                editingGroupId = null
                                modalSessionCounter += 1
                                showGroupFormModal = true
                            },
                            onEditGroup = { groupId ->
                                editingGroupId = groupId
                                modalSessionCounter += 1
                                showGroupFormModal = true
                            },
                            onOpenClass = { classId ->
                                activeClassDetailId = classId
                            },
                            onStartAttendance = { classId ->
                                navController.navigate(AttendanceRoute(classId))
                            },
                            onAddExceptionalClass = {
                                modalSessionCounter += 1
                                showAddExceptionalClassModal = true
                            },
                        )
                    }
                    composable<GroupDetailsRoute> { backStackEntry ->
                        val route = backStackEntry.toRoute<GroupDetailsRoute>()
                        val groupDetailsVm: GroupDetailsViewModel = koinViewModel(
                            key = "group-details-${route.groupId}",
                            parameters = { parametersOf(route.groupId) },
                        )
                        GroupDetailsScreen(
                            viewModel = groupDetailsVm,
                            onBack = { navController.popBackStack() },
                            onOpenClass = { classId ->
                                activeClassDetailId = classId
                            },
                            onStartAttendance = { classId ->
                                navController.navigate(AttendanceRoute(classId))
                            },
                            onAddExceptionalClass = {
                                modalSessionCounter += 1
                                showAddExceptionalClassModal = true
                            },
                            onSwitchGroup = { newGroupId ->
                                navController.navigate(GroupDetailsRoute(newGroupId)) {
                                    popUpTo<GroupDetailsRoute> { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onEditGroup = { groupId ->
                                editingGroupId = groupId
                                modalSessionCounter += 1
                                showGroupFormModal = true
                            },
                        )
                    }
                    composable<GroupFormRoute> { backStackEntry ->
                        val route = backStackEntry.toRoute<GroupFormRoute>()
                        val formVm: GroupFormViewModel = koinViewModel(
                            key = "group-form-${route.groupId ?: "new"}",
                            parameters = { parametersOf(route.groupId) },
                        )
                        GroupFormScreen(
                            viewModel = formVm,
                            onBack = { navController.popBackStack() },
                            onSaved = { navController.popBackStack() },
                        )
                    }
                    composable<StudentsRoute> {
                        StudentsScreen(
                            onAddStudent = {
                                modalSessionCounter += 1
                                showAddStudentModal = true
                            },
                        )
                    }
                    composable<AddStudentRoute> {
                        AddStudentScreen(
                            onBack = { navController.popBackStack() },
                            onSaved = { navController.popBackStack() },
                        )
                    }
                    composable<PaymentsRoute> {
                        PaymentsScreen()
                    }
                    composable<StatisticsRoute> {
                        StatisticsScreen()
                    }
                    composable<SettingsRoute> {
                        SettingsScreen(
                            onSignOut = onSignOut,
                        )
                    }
                }

                // Stitch Adaptive Modals / Bottom Sheets over the Active Shell
                if (showAddExceptionalClassModal) {
                    val addClassVm: AddExceptionalClassViewModel = koinViewModel(
                        key = "modal-add-exceptional-$modalSessionCounter",
                    )
                    AddExceptionalClassModal(
                        viewModel = addClassVm,
                        onDismiss = { showAddExceptionalClassModal = false },
                        onCreated = { showAddExceptionalClassModal = false },
                    )
                }

                if (showGroupFormModal) {
                    val groupFormVm: GroupFormViewModel = koinViewModel(
                        key = "modal-group-form-${editingGroupId ?: "new"}-$modalSessionCounter",
                        parameters = { parametersOf(editingGroupId) },
                    )
                    GroupFormModal(
                        viewModel = groupFormVm,
                        onDismiss = { showGroupFormModal = false },
                        onSaved = { showGroupFormModal = false },
                    )
                }

                if (showAddStudentModal) {
                    val addStudentVm: AddStudentViewModel = koinViewModel(
                        key = "modal-add-student-$modalSessionCounter",
                    )
                    AddStudentModal(
                        viewModel = addStudentVm,
                        onDismiss = { showAddStudentModal = false },
                        onSaved = { showAddStudentModal = false },
                    )
                }

                activeClassDetailId?.let { classId ->
                    val detailModalVm: ClassDetailViewModel = koinViewModel(
                        key = "modal-class-detail-$classId",
                        parameters = { parametersOf(classId) },
                    )
                    ClassDetailModal(
                        viewModel = detailModalVm,
                        onDismiss = { activeClassDetailId = null },
                        onOpenAttendance = { id ->
                            activeClassDetailId = null
                            navController.navigate(AttendanceRoute(id))
                        },
                        onOpenClass = { nextId ->
                            activeClassDetailId = nextId
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopBrowserTabHeader(
    activeDestination: TopLevelDestination,
    isDarkTheme: Boolean,
    teacherBadgeText: String?,
    liveSession: ClassSession?,
    overdueCount: Int,
    onOpenLiveClass: (ClassSession) -> Unit,
    onSelectDestination: (TopLevelDestination) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MoallemTheme.colors.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(modifier = Modifier.padding(bottom = 10.dp)) {
                        BrandMark()
                    }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        TopLevelDestination.desktopTabs.forEach { destination ->
                            val selected = destination == activeDestination
                            BrowserTabItem(
                                label = destination.localizedDesktopLabel(),
                                icon = destination.icon(),
                                selected = selected,
                                badgeCount = if (destination == TopLevelDestination.PAYMENTS && overdueCount > 0) {
                                    overdueCount
                                } else {
                                    null
                                },
                                onClick = { onSelectDestination(destination) },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (liveSession != null) {
                        StitchLiveSessionPill(
                            liveSession = liveSession,
                            onClick = { onOpenLiveClass(liveSession) },
                        )
                    }
                    ThemeToggleButton(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (activeDestination == TopLevelDestination.SETTINGS) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MoallemTheme.colors.surfaceContainerLowest
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (activeDestination == TopLevelDestination.SETTINGS) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenSettings),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(Res.string.nav_settings),
                                tint = if (activeDestination == TopLevelDestination.SETTINGS) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(17.dp),
                            )
                            Text(
                                text = stringResource(Res.string.nav_settings),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (activeDestination == TopLevelDestination.SETTINGS) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                            )
                        }
                    }
                    TeacherBadge(
                        badgeText = teacherBadgeText ?: stringResource(Res.string.teacher_badge),
                        isSelected = activeDestination == TopLevelDestination.SETTINGS,
                        onClick = onOpenSettings,
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun BrowserTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int?,
    onClick: () -> Unit,
) {
    val tabShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
    Surface(
        shape = tabShape,
        color = if (selected) MaterialTheme.colorScheme.background else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        modifier = Modifier
            .clip(tabShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
            )
            if (badgeCount != null) {
                StitchNumericBadge(
                    text = badgeCount.toString(),
                    containerColor = MoallemTheme.colors.warningContainer,
                    contentColor = MoallemTheme.colors.onWarningContainer,
                )
            }
        }
    }
}

@Composable
private fun StitchLiveSessionPill(
    liveSession: ClassSession,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MoallemTheme.colors.success),
            )
            Text(
                text = "${stringResource(Res.string.live_class_prefix)} ${liveSession.grade.localizedShortLabel()} — ${liveSession.startTimeLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MobileTopHeader(
    activeDestination: TopLevelDestination,
    isDarkTheme: Boolean,
    teacherBadgeText: String?,
    onToggleTheme: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MoallemTheme.colors.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_moallem_logo),
                            contentDescription = stringResource(Res.string.app_name),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = activeDestination.localizedDesktopLabel(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = teacherBadgeText ?: stringResource(Res.string.teacher_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(onClick = onOpenStatistics) {
                        Icon(
                            imageVector = Icons.Outlined.BarChart,
                            contentDescription = stringResource(Res.string.nav_statistics),
                            tint = if (activeDestination == TopLevelDestination.STATISTICS) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    ThemeToggleButton(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                    )
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(Res.string.nav_settings),
                            tint = if (activeDestination == TopLevelDestination.SETTINGS) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun MobileBottomNavigationBar(
    activeDestination: TopLevelDestination,
    overdueCount: Int,
    onSelectDestination: (TopLevelDestination) -> Unit,
) {
    Surface(
        color = MoallemTheme.colors.surfaceContainerLowest,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            NavigationBar(
                containerColor = MoallemTheme.colors.surfaceContainerLowest,
                tonalElevation = 0.dp,
            ) {
                TopLevelDestination.mobileTabs.forEach { destination ->
                    val selected = destination == activeDestination
                    val showOverdueBadge = destination == TopLevelDestination.PAYMENTS && overdueCount > 0
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectDestination(destination) },
                        icon = {
                            if (showOverdueBadge) {
                                BadgedBox(
                                    badge = {
                                        StitchNumericBadge(
                                            text = overdueCount.toString(),
                                            containerColor = MoallemTheme.colors.warningContainer,
                                            contentColor = MoallemTheme.colors.onWarningContainer,
                                        )
                                    },
                                ) {
                                    Icon(
                                        imageVector = destination.icon(),
                                        contentDescription = destination.localizedMobileLabel(),
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = destination.icon(),
                                    contentDescription = destination.localizedMobileLabel(),
                                )
                            }
                        },
                        label = {
                            Text(
                                text = destination.localizedMobileLabel(),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun BrandMark() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_moallem_logo),
                contentDescription = stringResource(Res.string.app_name),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ThemeToggleButton(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    IconButton(onClick = onToggleTheme) {
        Icon(
            imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
            contentDescription = stringResource(
                if (isDarkTheme) Res.string.toggle_theme_light else Res.string.toggle_theme_dark,
            ),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TeacherBadge(
    badgeText: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
            )
        }
    }
}

private fun TopLevelDestination.icon(): ImageVector = when (this) {
    TopLevelDestination.SCHEDULE -> Icons.Outlined.CalendarMonth
    TopLevelDestination.GROUPS -> Icons.Outlined.Groups
    TopLevelDestination.STUDENTS -> Icons.Outlined.School
    TopLevelDestination.PAYMENTS -> Icons.Outlined.AccountBalanceWallet
    TopLevelDestination.STATISTICS -> Icons.Outlined.BarChart
    TopLevelDestination.SETTINGS -> Icons.Outlined.Settings
}
