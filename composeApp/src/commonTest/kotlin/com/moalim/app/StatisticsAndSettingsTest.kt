package com.moalim.app

import com.moalim.app.data.preferences.AppLanguage
import com.moalim.app.data.preferences.AppThemeMode
import com.moalim.app.data.preferences.LanguagePreferences
import com.moalim.app.data.preferences.SessionPreferences
import com.moalim.app.data.preferences.SessionState
import com.moalim.app.data.preferences.TeacherProfile
import com.moalim.app.data.preferences.ThemePreferences
import com.moalim.app.data.repository.InMemoryGroupsRepository
import com.moalim.app.data.repository.InMemoryScheduleRepository
import com.moalim.app.data.repository.InMemoryStudentsRepository
import com.moalim.app.data.repository.LanguageRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.data.repository.ThemeRepository
import com.moalim.app.domain.model.EducationStage
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.ui.settings.SettingsViewModel
import com.moalim.app.ui.statistics.StatisticsViewModel
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StatisticsAndSettingsTest {

    private class FakeDateProvider(private val fixedDate: LocalDate) : DateProvider {
        override fun today(): LocalDate = fixedDate
    }

    private class FakeThemePreferences(
        var storedMode: AppThemeMode = AppThemeMode.DARK,
    ) : ThemePreferences {
        override fun getThemeMode(): AppThemeMode = storedMode
        override fun setThemeMode(mode: AppThemeMode) {
            storedMode = mode
        }
    }

    private class FakeLanguagePreferences(
        var storedLanguage: AppLanguage = AppLanguage.ARABIC,
    ) : LanguagePreferences {
        override fun getLanguage(): AppLanguage = storedLanguage
        override fun setLanguage(language: AppLanguage) {
            storedLanguage = language
        }
    }

    private class FakeSessionPreferences(
        var state: SessionState = SessionState(),
    ) : SessionPreferences {
        override fun loadSession(): SessionState = state
        override fun setOnboardingCompleted(completed: Boolean) {
            state = state.copy(hasCompletedOnboarding = completed)
        }

        override fun saveAuthenticatedSession(profile: TeacherProfile) {
            state = SessionState(
                hasCompletedOnboarding = true,
                isAuthenticated = true,
                teacherProfile = profile,
                supportedGrades = profile.supportedGrades,
            )
        }

        override fun saveSupportedGrades(grades: Set<SecondaryGrade>) {
            state = state.copy(
                supportedGrades = grades,
                teacherProfile = state.teacherProfile?.copy(supportedGrades = grades),
            )
        }

        override fun clearAuthenticatedSession() {
            state = state.copy(isAuthenticated = false)
        }
    }

    @Test
    fun statisticsReflectLivePaymentsAndClassOutcomes() {
        // 2026-12-30 is Wednesday (todayIndex = 4), so both Sunday missed and Tuesday cancelled sessions exist.
        val scheduleRepo = InMemoryScheduleRepository(FakeDateProvider(LocalDate(2026, 12, 30)))
        val groupsRepo = InMemoryGroupsRepository()
        val studentsRepo = InMemoryStudentsRepository()

        val vm = StatisticsViewModel(scheduleRepo, groupsRepo, studentsRepo)
        val initial = vm.uiState.value

        assertEquals(3, initial.gradeAnalytics.size)
        assertTrue(initial.overallAttendancePercent in 1..100)
        assertTrue(initial.classOutcome.completedCount >= 1)
        assertTrue(initial.classOutcome.missedOrCancelledCount >= 2)
        assertEquals(studentsRepo.students.value.size, initial.totalStudents)

        val overdueStudent = studentsRepo.students.value.first { it.paymentStatus == PaymentStatus.OVERDUE }
        studentsRepo.markStudentPaid(overdueStudent.id, "إيصال #901 • 27 ديسمبر 2026")
        vm.refresh()

        val updated = vm.uiState.value
        assertEquals(initial.totalCollectedEgp + overdueStudent.monthlyFeeEgp, updated.totalCollectedEgp)
        val gradeBefore = initial.gradeAnalytics.first { it.grade == overdueStudent.grade }
        val gradeAfter = updated.gradeAnalytics.first { it.grade == overdueStudent.grade }
        assertEquals(gradeBefore.collectedEgp + overdueStudent.monthlyFeeEgp, gradeAfter.collectedEgp)
    }

    @Test
    fun settingsPersistsThemeModeAndUpdatesPreferences() {
        val themePrefs = FakeThemePreferences(AppThemeMode.DARK)
        val sessionPrefs = FakeSessionPreferences(
            SessionState(
                hasCompletedOnboarding = true,
                isAuthenticated = true,
                teacherProfile = TeacherProfile(
                    fullName = "أ. كريم المنصور",
                    subject = "رياضيات",
                    identifier = "karim@moallem.edu",
                ),
            ),
        )
        val themeRepo = ThemeRepository(themePrefs)
        val langPrefs = FakeLanguagePreferences(AppLanguage.ARABIC)
        val langRepo = LanguageRepository(langPrefs)
        val sessionRepo = SessionRepository(sessionPrefs)
        val vm = SettingsViewModel(themeRepo, sessionRepo, langRepo)

        assertTrue(vm.uiState.value.isDarkTheme)
        assertEquals(AppLanguage.ARABIC, vm.uiState.value.language)
        assertEquals("أ. كريم المنصور • رياضيات", vm.uiState.value.teacherBadge)

        vm.setLanguage(AppLanguage.ENGLISH)
        assertEquals(AppLanguage.ENGLISH, vm.uiState.value.language)
        assertEquals(AppLanguage.ENGLISH, langPrefs.storedLanguage)
        assertEquals(AppLanguage.ENGLISH, langRepo.language.value)

        vm.setDarkTheme(false)
        assertFalse(vm.uiState.value.isDarkTheme)
        assertEquals(AppThemeMode.LIGHT, themePrefs.storedMode)

        vm.setClassRemindersEnabled(false)
        vm.setOverdueAlertsEnabled(false)
        vm.setQrAudioFeedbackEnabled(false)

        assertFalse(vm.uiState.value.classRemindersEnabled)
        assertFalse(vm.uiState.value.overdueAlertsEnabled)
        assertFalse(vm.uiState.value.qrAudioFeedbackEnabled)

        // Editable profile & session defaults persist on Save Changes
        vm.onTeacherNameChange("أ. محمد خضر")
        vm.onTeacherSubjectChange("فيزياء")
        vm.onTeacherIdentifierChange("01099887766")
        vm.onDefaultDurationSelected(120)
        vm.onCurrencySelected("ر.س")
        vm.saveChanges()

        assertTrue(vm.uiState.value.showSavedBanner)
        assertEquals("أ. محمد خضر • فيزياء", vm.uiState.value.teacherBadge)
        assertEquals("أ. محمد خضر", sessionRepo.sessionState.value.teacherProfile?.fullName)
        assertEquals("فيزياء", sessionRepo.sessionState.value.teacherProfile?.subject)
        assertEquals("01099887766", sessionRepo.sessionState.value.teacherProfile?.identifier)
        assertEquals(120, vm.uiState.value.defaultDurationMinutes)
        assertEquals("ر.س", vm.uiState.value.currencyCode)

        // Changing supported grades in Settings updates persisted session grades immediately
        vm.toggleSupportedStage(EducationStage.PREPARATORY)
        assertTrue(EducationStage.PREPARATORY.grades.all { it in sessionRepo.sessionState.value.supportedGrades })
        vm.toggleSupportedGrade(SecondaryGrade.PRIMARY_FOUR)
        assertTrue(SecondaryGrade.PRIMARY_FOUR in sessionPrefs.loadSession().supportedGrades)
    }
}
