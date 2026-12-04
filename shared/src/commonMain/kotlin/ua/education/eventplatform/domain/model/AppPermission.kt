package ua.education.eventplatform.domain.model

enum class PermissionGroup(val title: String) {
    CATALOG("Каталог подій"),
    ORDERS("Замовлення та квитки"),
    REVIEWS("Відгуки"),
    PAYMENTS("Платежі"),
    USERS("Користувачі та ролі")
}

/**
 * Mirrors all permission scopes enforced by Event Platform backend services:
 * - EventCatalog.Api: products.read, products.write
 * - Ticketing.Api: orders.read, orders.write, products.write
 * - Reviews.Api: reviews.read, reviews.write
 * - Payments.Api: payments.read, payments.process, payments.refund
 * - Auth.Api: users.read, users.manage
 */
enum class AppPermission(
    val value: String,
    val title: String,
    val group: PermissionGroup
) {
    PRODUCTS_READ("products.read", "Перегляд каталогу подій", PermissionGroup.CATALOG),
    PRODUCTS_WRITE("products.write", "Керування подіями та типами квитків", PermissionGroup.CATALOG),

    ORDERS_READ("orders.read", "Перегляд замовлень і квитків", PermissionGroup.ORDERS),
    ORDERS_WRITE("orders.write", "Бронювання, підтвердження та сканування квитків", PermissionGroup.ORDERS),

    REVIEWS_READ("reviews.read", "Перегляд відгуків", PermissionGroup.REVIEWS),
    REVIEWS_WRITE("reviews.write", "Публікація та редагування відгуків", PermissionGroup.REVIEWS),

    PAYMENTS_READ("payments.read", "Перегляд платежів", PermissionGroup.PAYMENTS),
    PAYMENTS_PROCESS("payments.process", "Проведення платежів", PermissionGroup.PAYMENTS),
    PAYMENTS_REFUND("payments.refund", "Повернення коштів", PermissionGroup.PAYMENTS),

    USERS_READ("users.read", "Перегляд користувачів", PermissionGroup.USERS),
    USERS_MANAGE("users.manage", "Керування користувачами та ролями", PermissionGroup.USERS);

    companion object {
        private val byValue = entries.associateBy { it.value }

        fun fromValue(raw: String): AppPermission? = byValue[raw.trim()]
    }
}
