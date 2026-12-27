package com.moalim.app

import com.moalim.app.data.preferences.SessionPreferences
import com.moalim.app.data.preferences.SessionState
import com.moalim.app.data.preferences.TeacherProfile
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.domain.validation.AuthValidator
import com.moalim.app.ui.auth.AuthMode
import com.moalim.app.ui.auth.AuthViewModel
import com.moalim.app.ui.onboarding.OnboardingViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthAndOnboardingTest {

    private class FakeSessionPreferences(
        initialState: SessionState = SessionState(),
    ) : SessionPreferences {
        var state: SessionState = initialState

        override fun loadSession(): SessionState = state

        override fun setOnboardingCompleted(completed: Boolean) {
            state = state.copy(hasCompletedOnboarding = completed)
        }

        override fun saveAuthenticatedSession(profile: TeacherProfile) {
            state = SessionState(
                hasCompletedOnboarding = true,
                isAuthenticated = true,
                teacherProfile = profile,
            )
        }

        override fun clearAuthenticatedSession() {
            state = state.copy(isAuthenticated = false)
        }
    }

    @Test
    fun onboardingStepsForwardBackwardAndPersistsCompletion() {
        val prefs = FakeSessionPreferences()
        val repository = SessionRepository(prefs)
        val viewModel = OnboardingViewModel(repository)

        assertEquals(0, viewModel.uiState.value.currentStep)
        assertTrue(viewModel.uiState.value.isFirstStep)

        viewModel.nextStep()
        assertEquals(1, viewModel.uiState.value.currentStep)

        viewModel.previousStep()
        assertEquals(0, viewModel.uiState.value.currentStep)

        viewModel.nextStep()
        viewModel.nextStep()
        viewModel.nextStep()
        assertTrue(viewModel.uiState.value.isLastStep)

        viewModel.nextStep() // completes on last step (step 4 of 4)
        assertTrue(viewModel.uiState.value.isCompleted)
        assertTrue(repository.sessionState.value.hasCompletedOnboarding)
        assertTrue(prefs.loadSession().hasCompletedOnboarding)
    }

    @Test
    fun skippingOnboardingPersistsCompletionImmediately() {
        val prefs = FakeSessionPreferences()
        val repository = SessionRepository(prefs)
        val viewModel = OnboardingViewModel(repository)

        viewModel.skip()

        assertTrue(viewModel.uiState.value.isCompleted)
        assertTrue(prefs.loadSession().hasCompletedOnboarding)
        assertFalse(prefs.loadSession().isAuthenticated)
    }

    @Test
    fun validatorSupportsEmailsLatinPhonesAndArabicIndicPhones() {
        assertNull(AuthValidator.validateIdentifier("teacher@moallem.edu"))
        assertNull(AuthValidator.validateIdentifier("01012345678"))
        assertNull(AuthValidator.validateIdentifier("+20 101 234 5678"))
        assertNull(AuthValidator.validateIdentifier("٠١٠١٢٣٤٥٦٧٨"))

        assertNotNull(AuthValidator.validateIdentifier(""))
        assertNotNull(AuthValidator.validateIdentifier("invalid@"))
        assertNotNull(AuthValidator.validateIdentifier("12345"))

        assertNotNull(AuthValidator.validatePassword(""))
        assertNotNull(AuthValidator.validatePassword("12345"))
        assertNull(AuthValidator.validatePassword("123456"))

        assertNotNull(AuthValidator.validateConfirmPassword("123456", "654321"))
        assertNull(AuthValidator.validateConfirmPassword("123456", "123456"))
    }

    @Test
    fun loginValidationBlocksInvalidCredentialsAndClearsErrorsOnModeSwitch() {
        val prefs = FakeSessionPreferences()
        val repository = SessionRepository(prefs)
        val viewModel = AuthViewModel(repository)

        assertFalse(viewModel.submit())
        assertNotNull(viewModel.uiState.value.identifierError)
        assertNotNull(viewModel.uiState.value.passwordError)
        assertFalse(repository.sessionState.value.isAuthenticated)

        viewModel.switchMode(AuthMode.REGISTER)
        assertEquals(AuthMode.REGISTER, viewModel.uiState.value.mode)
        assertNull(viewModel.uiState.value.identifierError)
        assertNull(viewModel.uiState.value.passwordError)
    }

    @Test
    fun loginPersistsSessionAndReturningUserBootsAuthenticated() {
        val prefs = FakeSessionPreferences()
        val repository = SessionRepository(prefs)
        val viewModel = AuthViewModel(repository)

        viewModel.onIdentifierChange("01012345678")
        viewModel.onPasswordChange("secret123")

        assertTrue(viewModel.submit())
        assertTrue(viewModel.uiState.value.isAuthenticated)

        // Simulate restart with persisted storage
        val restartedRepo = SessionRepository(prefs)
        assertTrue(restartedRepo.sessionState.value.isAuthenticated)
        assertTrue(restartedRepo.sessionState.value.hasCompletedOnboarding)
        assertEquals(
            "أ. كريم المنصور • رياضيات",
            restartedRepo.sessionState.value.teacherProfile?.badgeLabel,
        )
    }

    @Test
    fun registrationValidatesFieldsSavesTeacherProfileAndSignOutPreservesOnboarding() {
        val prefs = FakeSessionPreferences()
        val repository = SessionRepository(prefs)
        val viewModel = AuthViewModel(repository)

        viewModel.switchMode(AuthMode.REGISTER)
        viewModel.onFullNameChange("أ. سارة محمود")
        viewModel.onSubjectChange("فيزياء")
        viewModel.onIdentifierChange("sara@moallem.app")
        viewModel.onPasswordChange("pass1234")
        viewModel.onConfirmPasswordChange("mismatch")

        assertFalse(viewModel.submit())
        assertNotNull(viewModel.uiState.value.confirmPasswordError)

        viewModel.onConfirmPasswordChange("pass1234")
        assertTrue(viewModel.submit())
        assertEquals(
            "أ. سارة محمود • فيزياء",
            repository.sessionState.value.teacherProfile?.badgeLabel,
        )

        repository.signOut()
        assertFalse(repository.sessionState.value.isAuthenticated)
        assertTrue(repository.sessionState.value.hasCompletedOnboarding)
    }
}
