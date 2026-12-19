package ua.education.eventplatform.domain.model

/**
 * Represents the authenticated user's identity, roles, and effective permissions
 * matching the backend authorization rules in:
 * - Platform.ServiceDefaults.Authorization.PermissionPolicies
 * - EventCatalog.Api (EventsController, CatalogController)
 * - Ticketing.Api (ReservationsController, TicketsController, TicketTypesController)
 * - Reviews.Api (ReviewsController)
 * - Payments.Api (PaymentsController)
 * - Auth.Api (UsersController)
 */
data class UserAccessProfile(
    val userId: String? = null,
    val userName: String? = null,
    val email: String? = null,
    val organizerId: Long? = null,
    val roles: Set<UserRole> = emptySet(),
    val grantedPermissions: Set<AppPermission> = emptySet(),
    val rawPermissions: Set<String> = emptySet(),
    val isAuthenticated: Boolean = false
) {
    val isAdmin: Boolean
        get() = UserRole.ADMIN in roles

    val isManager: Boolean
        get() = UserRole.MANAGER in roles

    val isOrganizer: Boolean
        get() = UserRole.ORGANIZER in roles

    val isElevated: Boolean
        get() = isAdmin || isManager

    val effectivePermissions: Set<AppPermission>
        get() = if (isAdmin) AppPermission.entries.toSet() else grantedPermissions

    fun hasPermission(permission: AppPermission): Boolean {
        if (!isAuthenticated) return false
        return isAdmin || permission in grantedPermissions
    }

    fun hasAnyRole(vararg required: UserRole): Boolean {
        if (!isAuthenticated) return false
        return required.any { it in roles }
    }

    // === EventCatalog.Api ===

    /** GET /api/events, /api/events/{id}, /api/categories, /api/organizers, /api/tags — public for guests */
    val canBrowseCatalog: Boolean
        get() = !isAuthenticated || hasPermission(AppPermission.PRODUCTS_READ)

    /** Local offline storage (Room / Settings saved tickets) requires authentication */
    val canUseLocalStorage: Boolean
        get() = isAuthenticated

    /** POST /api/events — requires products.write AND Admin role */
    val canCreateEvent: Boolean
        get() = isAdmin && hasPermission(AppPermission.PRODUCTS_WRITE)

    /** PUT /api/events/{id}, /publish, /finish, /cancel, DELETE, tags */
    fun canManageEvent(eventOrganizerId: Long? = null): Boolean {
        if (!hasPermission(AppPermission.PRODUCTS_WRITE)) return false
        if (isAdmin) return true
        if (!isOrganizer) return false
        return organizerId == null || eventOrganizerId == null || organizerId == eventOrganizerId
    }

    val canManageAnyEvent: Boolean
        get() = hasPermission(AppPermission.PRODUCTS_WRITE) && (isAdmin || isOrganizer)

    // === Ticketing.Api ===

    /** GET /api/reservations, /api/ticket-types */
    val canViewOrders: Boolean
        get() = hasPermission(AppPermission.ORDERS_READ)

    /** ReservationsController.GetAll returns all users' orders for Admin/Manager */
    val canViewAllOrders: Boolean
        get() = isElevated && hasPermission(AppPermission.ORDERS_READ)

    /** POST/PUT/DELETE /api/reservations, /confirm, /cancel */
    val canBookTickets: Boolean
        get() = hasPermission(AppPermission.ORDERS_WRITE)

    /** POST /api/tickets/{publicId}/use — staff/organizer/admin validation tool */
    val canScanTickets: Boolean
        get() = hasPermission(AppPermission.ORDERS_WRITE) && (isAdmin || isOrganizer || isManager)

    /** POST /api/ticket-types, PUT /api/ticket-types/{id}/price */
    val canManageTicketTypes: Boolean
        get() = hasPermission(AppPermission.PRODUCTS_WRITE)

    // === Reviews.Api ===

    /** GET /api/reviews, /api/reviews/{id} */
    val canReadReviews: Boolean
        get() = hasPermission(AppPermission.REVIEWS_READ)

    /** POST/PUT/DELETE /api/reviews */
    val canWriteReviews: Boolean
        get() = hasPermission(AppPermission.REVIEWS_WRITE)

    /** Admin/Manager can edit/delete reviews of any user */
    val canModerateReviews: Boolean
        get() = isElevated && hasPermission(AppPermission.REVIEWS_WRITE)

    // === Payments.Api ===

    /** GET /payments — requires Roles = Admin,Manager AND payments.read */
    val canViewPayments: Boolean
        get() = isElevated && hasPermission(AppPermission.PAYMENTS_READ)

    /** POST /payments/process — requires payments.process */
    val canProcessPayments: Boolean
        get() = hasPermission(AppPermission.PAYMENTS_PROCESS)

    /** POST /payments/refund — requires payments.refund */
    val canRefundPayments: Boolean
        get() = hasPermission(AppPermission.PAYMENTS_REFUND)

    val canAccessPayments: Boolean
        get() = canViewPayments || canProcessPayments || canRefundPayments

    // === Auth.Api (UsersController) ===

    /** GET /users, DELETE /users/{id}, POST/DELETE /users/{id}/roles — Admin only */
    val canManageUsers: Boolean
        get() = isAuthenticated && isAdmin

    // === Aggregated UI Section Access ===

    /** Whether user should see the dedicated Management Hub tab */
    val canAccessManagement: Boolean
        get() = canCreateEvent || canManageAnyEvent || canManageTicketTypes || canScanTickets || canAccessPayments || canManageUsers

    val primaryRoleLabel: String
        get() = when {
            isAdmin -> UserRole.ADMIN.displayName
            isManager -> UserRole.MANAGER.displayName
            isOrganizer -> UserRole.ORGANIZER.displayName
            UserRole.USER in roles -> UserRole.USER.displayName
            isAuthenticated -> "Авторизований користувач"
            else -> "Гість"
        }

    val displayName: String
        get() = userName?.takeIf { it.isNotBlank() }
            ?: email?.substringBefore('@')?.takeIf { it.isNotBlank() }
            ?: if (isAuthenticated) "Користувач" else "Гість"

    companion object {
        val Anonymous = UserAccessProfile()
    }
}
