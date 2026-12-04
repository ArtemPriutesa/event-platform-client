package ua.education.eventplatform.domain.auth

import ua.education.eventplatform.data.auth.JwtAccessProfileParser
import ua.education.eventplatform.domain.model.AppPermission
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.model.UserRole
import ua.education.eventplatform.presentation.navigation.MainTab
import ua.education.eventplatform.presentation.screen.allowedMainTabs
import ua.education.eventplatform.presentation.screen.defaultMainTab
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AccessControlTest {

    @Test
    fun authApiStandardUserToken_hasReadOnlyCatalogOrdersReviewsAndNoPaymentsOrAdmin() {
        val jwt = buildJwt(
            """
            {
              "sub": "u-100",
              "unique_name": "user",
              "email": "user@eventplatform.local",
              "http://schemas.microsoft.com/ws/2008/06/identity/claims/role": "User",
              "scope": ["orders.read", "products.read", "reviews.read", "payments.read"]
            }
            """.trimIndent()
        )

        val profile = JwtAccessProfileParser.parse(jwt)

        assertTrue(profile.isAuthenticated)
        assertEquals("u-100", profile.userId)
        assertEquals("user", profile.userName)
        assertEquals("user@eventplatform.local", profile.email)
        assertEquals(setOf(UserRole.USER), profile.roles)

        assertTrue(profile.canBrowseCatalog)
        assertTrue(profile.canViewOrders)
        assertTrue(profile.canReadReviews)

        assertFalse(profile.canBookTickets)
        assertFalse(profile.canWriteReviews)
        assertFalse(profile.canCreateEvent)
        assertFalse(profile.canManageAnyEvent)
        assertFalse(profile.canManageTicketTypes)
        assertFalse(profile.canScanTickets)
        // PaymentsController.GetAll requires Admin or Manager role in addition to payments.read
        assertFalse(profile.canViewPayments)
        assertFalse(profile.canAccessPayments)
        assertFalse(profile.canManageUsers)
        assertFalse(profile.canAccessManagement)

        assertEquals(
            listOf(MainTab.Home, MainTab.Search, MainTab.Tickets, MainTab.Profile),
            allowedMainTabs(profile)
        )
    }

    @Test
    fun authApiAdminToken_grantsAllPermissionsAndManagementTabs() {
        val jwt = buildJwt(
            """
            {
              "sub": "u-1",
              "unique_name": "admin",
              "email": "admin@eventplatform.local",
              "http://schemas.microsoft.com/ws/2008/06/identity/claims/role": ["Admin", "User"],
              "scope": ["orders.read", "orders.write", "products.read", "products.write", "reviews.read", "reviews.write", "payments.read", "payments.process", "payments.refund", "users.read", "users.manage"]
            }
            """.trimIndent()
        )

        val profile = JwtAccessProfileParser.parse(jwt)

        assertTrue(profile.isAdmin)
        assertTrue(profile.canBrowseCatalog)
        assertTrue(profile.canCreateEvent)
        assertTrue(profile.canManageEvent(999L))
        assertTrue(profile.canManageTicketTypes)
        assertTrue(profile.canViewOrders)
        assertTrue(profile.canViewAllOrders)
        assertTrue(profile.canBookTickets)
        assertTrue(profile.canScanTickets)
        assertTrue(profile.canReadReviews)
        assertTrue(profile.canWriteReviews)
        assertTrue(profile.canModerateReviews)
        assertTrue(profile.canViewPayments)
        assertTrue(profile.canProcessPayments)
        assertTrue(profile.canRefundPayments)
        assertTrue(profile.canManageUsers)
        assertTrue(profile.canAccessManagement)

        assertEquals(
            listOf(MainTab.Home, MainTab.Search, MainTab.Tickets, MainTab.Management, MainTab.Profile),
            allowedMainTabs(profile)
        )
    }

    @Test
    fun keycloakOrganizerToken_enforcesOwnershipAndBlocksAdminEndpoints() {
        val jwt = buildJwt(
            """
            {
              "sub": "kc-org-1",
              "preferred_username": "demo-organizer",
              "email": "demo-organizer@example.test",
              "organizer_id": "42",
              "realm_access": { "roles": ["organizer"] },
              "authorization.permissions": "[\"orders.read\",\"orders.write\",\"products.read\",\"products.write\",\"reviews.read\",\"reviews.write\"]"
            }
            """.trimIndent()
        )

        val profile = JwtAccessProfileParser.parse(jwt)

        assertTrue(profile.isOrganizer)
        assertFalse(profile.isAdmin)
        assertEquals(42L, profile.organizerId)

        assertFalse(profile.canCreateEvent) // EventsController.Create is Admin-only
        assertTrue(profile.canManageEvent(42L))
        assertFalse(profile.canManageEvent(99L))
        assertTrue(profile.canManageTicketTypes)
        assertTrue(profile.canBookTickets)
        assertTrue(profile.canScanTickets)
        assertTrue(profile.canWriteReviews)

        assertFalse(profile.canViewAllOrders)
        assertFalse(profile.canModerateReviews)
        assertFalse(profile.canAccessPayments)
        assertFalse(profile.canManageUsers)
        assertTrue(profile.canAccessManagement)
    }

    @Test
    fun identityServerManagerToken_supportsSpaceSeparatedScopesAndNestedPermissions() {
        val jwt = buildJwt(
            """
            {
              "sub": "mgr-1",
              "unique_name": "manager",
              "role": "Manager",
              "scope": "orders.read orders.write reviews.read reviews.write",
              "authorization.permissions": {
                "payments-api": { "scopes": ["payments.read"] },
                "payments.refund": false
              }
            }
            """.trimIndent()
        )

        val profile = JwtAccessProfileParser.parse(jwt)

        assertTrue(profile.isManager)
        assertTrue(profile.isElevated)
        assertFalse(profile.canBrowseCatalog) // no products.read
        assertTrue(profile.canViewOrders)
        assertTrue(profile.canViewAllOrders)
        assertTrue(profile.canScanTickets)
        assertTrue(profile.canModerateReviews)
        assertTrue(profile.canViewPayments)
        assertFalse(profile.canProcessPayments)
        assertFalse(profile.canRefundPayments)
        assertFalse(profile.canManageUsers)

        // Default tab falls back to Tickets when products.read is absent
        assertEquals(MainTab.Tickets, defaultMainTab(profile))
        assertEquals(
            listOf(MainTab.Tickets, MainTab.Management, MainTab.Profile),
            allowedMainTabs(profile)
        )
    }

    @Test
    fun invalidToken_returnsAnonymousProfileWithNoPermissions() {
        val profile = JwtAccessProfileParser.parse("not-a-valid-jwt")
        assertEquals(UserAccessProfile.Anonymous, profile)
        assertFalse(profile.isAuthenticated)
        assertFalse(profile.hasPermission(AppPermission.PRODUCTS_READ))
        assertEquals(listOf(MainTab.Profile), allowedMainTabs(profile))
    }

    @OptIn(ExperimentalEncodingApi::class)
    private fun buildJwt(payloadJson: String): String {
        val header = Base64.UrlSafe.encode("""{"alg":"HS256","typ":"JWT"}""".encodeToByteArray()).trimEnd('=')
        val payload = Base64.UrlSafe.encode(payloadJson.encodeToByteArray()).trimEnd('=')
        return "$header.$payload.signature"
    }
}
