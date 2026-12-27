package com.moalim.app.navigation

import kotlinx.serialization.Serializable

// Root entry flow routes
@Serializable
data object SplashRoute

@Serializable
data object OnboardingRoute

@Serializable
data object AuthRoute

@Serializable
data object MainShellRoute

// Main shell top-level routes
@Serializable
data object ScheduleRoute

@Serializable
data object GroupsRoute

@Serializable
data object StudentsRoute

@Serializable
data object PaymentsRoute

@Serializable
data object StatisticsRoute

@Serializable
data object SettingsRoute

@Serializable
data class ClassDetailRoute(
    val classId: String,
)

@Serializable
data class AttendanceRoute(
    val classId: String,
)

@Serializable
data class GroupDetailsRoute(
    val groupId: String,
)

@Serializable
data class GroupFormRoute(
    val groupId: String? = null,
)

@Serializable
data object AddStudentRoute

@Serializable
data object AddExceptionalClassRoute

enum class TopLevelDestination(
    val route: Any,
    val desktopLabel: String,
    val mobileLabel: String,
    val showInDesktopBar: Boolean,
    val showInMobileBar: Boolean,
) {
    SCHEDULE(
        route = ScheduleRoute,
        desktopLabel = "الجدول والحصص",
        mobileLabel = "الرئيسية",
        showInDesktopBar = true,
        showInMobileBar = true,
    ),
    GROUPS(
        route = GroupsRoute,
        desktopLabel = "المجموعات",
        mobileLabel = "المجموعات",
        showInDesktopBar = true,
        showInMobileBar = true,
    ),
    STUDENTS(
        route = StudentsRoute,
        desktopLabel = "الطلاب",
        mobileLabel = "الطلاب",
        showInDesktopBar = true,
        showInMobileBar = true,
    ),
    PAYMENTS(
        route = PaymentsRoute,
        desktopLabel = "المالية",
        mobileLabel = "المالية",
        showInDesktopBar = true,
        showInMobileBar = true,
    ),
    STATISTICS(
        route = StatisticsRoute,
        desktopLabel = "الإحصائيات",
        mobileLabel = "الإحصائيات",
        showInDesktopBar = true,
        showInMobileBar = false,
    ),
    SETTINGS(
        route = SettingsRoute,
        desktopLabel = "الإعدادات",
        mobileLabel = "الإعدادات",
        showInDesktopBar = false,
        showInMobileBar = false,
    ),
    ;

    companion object {
        val desktopTabs: List<TopLevelDestination> = entries.filter { it.showInDesktopBar }
        val mobileTabs: List<TopLevelDestination> = entries.filter { it.showInMobileBar }
    }
}
