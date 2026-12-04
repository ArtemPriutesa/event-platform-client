package ua.education.eventplatform.domain.model

/**
 * Backend roles defined across Auth.Api (RoleSeeder), Keycloak realm, and service controllers.
 */
enum class UserRole(
    val claimName: String,
    val displayName: String
) {
    ADMIN("Admin", "Адміністратор"),
    MANAGER("Manager", "Менеджер"),
    ORGANIZER("Organizer", "Організатор"),
    USER("User", "Користувач");

    companion object {
        fun fromClaim(raw: String): UserRole? {
            return when (raw.trim().lowercase()) {
                "admin" -> ADMIN
                "manager" -> MANAGER
                "organizer" -> ORGANIZER
                "user" -> USER
                else -> null
            }
        }
    }
}
