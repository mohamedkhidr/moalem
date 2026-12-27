package com.moalim.app.ui.shell

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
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
import com.moalim.app.ui.classdetail.ClassDetailScreen
import com.moalim.app.ui.classdetail.ClassDetailViewModel
import com.moalim.app.ui.groups.GroupDetailsScreen
import com.moalim.app.ui.groups.GroupDetailsViewModel
import com.moalim.app.ui.groups.GroupFormScreen
import com.moalim.app.ui.groups.GroupFormViewModel
import com.moalim.app.ui.groups.GroupsScreen
import com.moalim.app.ui.payments.PaymentsScreen
import com.moalim.app.ui.schedule.AddExceptionalClassScreen
import com.moalim.app.ui.schedule.ScheduleScreen
import com.moalim.app.ui.settings.SettingsScreen
import com.moalim.app.ui.statistics.StatisticsScreen
import com.moalim.app.ui.students.AddStudentScreen
import com.moalim.app.ui.students.StudentsScreen
import com.moalim.app.ui.theme.MoallemTheme
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.app_name
import moalim.composeapp.generated.resources.live_class_pill
import moalim.composeapp.generated.resources.nav_settings
import moalim.composeapp.generated.resources.nav_statistics
import moalim.composeapp.generated.resources.teacher_badge
import moalim.composeapp.generated.resources.toggle_theme_dark
import moalim.composeapp.generated.resources.toggle_theme_light
import org.jetbrains.compose.resources.stringResource

private val DESKTOP_BREAKPOINT = 840.dp

@Composable
fun MoallemShell(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
    teacherBadgeText: String? = null,
    onSignOut: (() -> Unit)? = null,
    navController: NavHostController = rememberNavController(),
    scheduleRepository: ScheduleRepository = koinInject(),
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val allSessions by scheduleRepository.sessions.collectAsStateWithLifecycle()
    val liveSession = allSessions.firstOrNull { it.status == ClassSessionStatus.LIVE }

    val activeDestination = when {
        currentDestination?.hasRoute<GroupsRoute>() == true ||
            currentDestination?.hasRoute<GroupDetailsRoute>() == true ||
            currentDestination?.hasRoute<GroupFormRoute>() == true -> TopLevelDestination.GROUPS
        currentDestination?.hasRoute<StudentsRoute>() == true ||
            currentDestination?.hasRoute<AddStudentRoute>() == true -> TopLevelDestination.STUDENTS
        currentDestination?.hasRoute<PaymentsRoute>() == true -> TopLevelDestination.PAYMENTS
        currentDestination?.hasRoute<StatisticsRoute>() == true -> TopLevelDestination.STATISTICS
        currentDestination?.hasRoute<SettingsRoute>() == true -> TopLevelDestination.SETTINGS
        else -> TopLevelDestination.SCHEDULE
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
                    DesktopTopBar(
                        activeDestination = activeDestination,
                        isDarkTheme = isDarkTheme,
                        teacherBadgeText = teacherBadgeText,
                        liveSession = liveSession,
                        onOpenLiveClass = { session ->
                            navController.navigate(ClassDetailRoute(session.id)) {
                                launchSingleTop = true
                            }
                        },
                        onSelectDestination = ::navigateTo,
                        onToggleTheme = onToggleTheme,
                        onOpenSettings = { navigateTo(TopLevelDestination.SETTINGS) },
                    )
                } else {
                    MobileTopBar(
                        activeDestination = activeDestination,
                        isDarkTheme = isDarkTheme,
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
                    startDestination = ScheduleRoute,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    composable<ScheduleRoute> {
                        ScheduleScreen(
                            onClassClick = { classId ->
                                navController.navigate(ClassDetailRoute(classId))
                            },
                            onAddExceptionalClass = {
                                navController.navigate(AddExceptionalClassRoute)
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
                                navController.navigate(GroupFormRoute(groupId = null))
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
                                navController.navigate(ClassDetailRoute(classId))
                            },
                            onEditGroup = { groupId ->
                                navController.navigate(GroupFormRoute(groupId = groupId))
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
                                navController.navigate(AddStudentRoute)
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
            }
        }
    }
}

@Composable
private fun DesktopTopBar(
    activeDestination: TopLevelDestination,
    isDarkTheme: Boolean,
    teacherBadgeText: String?,
    liveSession: ClassSession?,
    onOpenLiveClass: (ClassSession) -> Unit,
    onSelectDestination: (TopLevelDestination) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MoallemTheme.colors.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    BrandMark()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        TopLevelDestination.desktopTabs.forEach { destination ->
                            val selected = destination == activeDestination
                            DesktopTabItem(
                                label = destination.desktopLabel,
                                icon = destination.icon(),
                                selected = selected,
                                onClick = { onSelectDestination(destination) },
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (liveSession != null) {
                        LiveClassPill(
                            onClick = { onOpenLiveClass(liveSession) },
                        )
                    }
                    ThemeToggleButton(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                    )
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
private fun MobileTopBar(
    activeDestination: TopLevelDestination,
    isDarkTheme: Boolean,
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
                BrandMark()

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
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectDestination(destination) },
                        icon = {
                            Icon(
                                imageVector = destination.icon(),
                                contentDescription = destination.mobileLabel,
                            )
                        },
                        label = {
                            Text(
                                text = destination.mobileLabel,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MoallemTheme.colors.surfaceContainerLow,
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
                imageVector = Icons.Outlined.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun DesktopTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            MoallemTheme.colors.surfaceContainerLow
        } else {
            MoallemTheme.colors.surfaceContainerLowest
        },
        border = if (selected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
        } else {
            null
        },
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LiveClassPill(
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MoallemTheme.colors.livePillContainer,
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
                    .background(MoallemTheme.colors.livePillContent),
            )
            Text(
                text = stringResource(Res.string.live_class_pill),
                style = MaterialTheme.typography.labelMedium,
                color = MoallemTheme.colors.livePillContent,
                maxLines = 1,
            )
        }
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
        shape = RoundedCornerShape(12.dp),
        color = MoallemTheme.colors.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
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
