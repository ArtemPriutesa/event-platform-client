package ua.education.eventplatform.domain.repository

interface OnboardingRepository {
    fun isCompleted(): Boolean
    fun setCompleted()
}
