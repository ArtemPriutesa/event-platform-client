package ua.education.eventplatform.data.repository

import com.russhwolf.settings.Settings
import ua.education.eventplatform.domain.repository.OnboardingRepository

class SettingsOnboardingRepository(
    private val settings: Settings,
) : OnboardingRepository {
    override fun isCompleted(): Boolean = settings.getBoolean(KEY_ONBOARDING_COMPLETED, false)

    override fun setCompleted() {
        settings.putBoolean(KEY_ONBOARDING_COMPLETED, true)
    }

    private companion object {
        const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    }
}
