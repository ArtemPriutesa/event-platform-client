package ua.education.eventplatform.data.auth

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import ua.education.eventplatform.domain.model.AppPermission
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.model.UserRole
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi


object JwtAccessProfileParser {

    private const val MS_ROLE_CLAIM = "http://schemas.microsoft.com/ws/2008/06/identity/claims/role"
    private const val MS_NAME_ID_CLAIM = "http://schemas.xmlsoap.org/ws/2005/05/identity/claims/nameidentifier"
    private const val MS_EMAIL_CLAIM = "http://schemas.xmlsoap.org/ws/2005/05/identity/claims/emailaddress"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun parse(accessToken: String?): UserAccessProfile {
        if (accessToken.isNullOrBlank()) return UserAccessProfile.Anonymous

        val parts = accessToken.split('.')
        if (parts.size < 2) return UserAccessProfile.Anonymous

        val payloadJson = runCatching {
            val payloadSegment = padBase64Url(parts[1])
            val decodedBytes = Base64.UrlSafe.decode(payloadSegment)
            json.parseToJsonElement(decodedBytes.decodeToString()).jsonObject
        }.getOrNull() ?: return UserAccessProfile.Anonymous

        val userId = payloadJson.firstString("sub", MS_NAME_ID_CLAIM)
        val userName = payloadJson.firstString("unique_name", "preferred_username", "name")
        val email = payloadJson.firstString("email", MS_EMAIL_CLAIM)
        val organizerId = payloadJson.firstString("organizer_id")?.toLongOrNull()

        val rawRoles = mutableSetOf<String>()
        rawRoles += payloadJson.extractStringValues("role")
        rawRoles += payloadJson.extractStringValues(MS_ROLE_CLAIM)
        rawRoles += payloadJson.extractKeycloakRealmRoles()

        val roles = rawRoles.mapNotNull(UserRole::fromClaim).toSet()

        val rawPermissions = mutableSetOf<String>()
        rawPermissions += payloadJson.extractScopes()
        rawPermissions += payloadJson.extractAuthorizationPermissions()

        val permissions = rawPermissions.mapNotNull(AppPermission::fromValue).toSet()

        return UserAccessProfile(
            userId = userId,
            userName = userName,
            email = email,
            organizerId = organizerId,
            roles = roles,
            grantedPermissions = permissions,
            rawPermissions = rawPermissions,
            isAuthenticated = true
        )
    }

    private fun padBase64Url(segment: String): String {
        val remainder = segment.length % 4
        return if (remainder == 0) segment else segment + "=".repeat(4 - remainder)
    }

    private fun JsonObject.firstString(vararg keys: String): String? {
        for (key in keys) {
            val value = (this[key] as? JsonPrimitive)?.contentOrNull
            if (!value.isNullOrBlank()) return value
        }
        return null
    }

    private fun JsonObject.extractStringValues(key: String): Set<String> {
        val element = this[key] ?: return emptySet()
        return when (element) {
            is JsonPrimitive -> element.contentOrNull?.takeIf { it.isNotBlank() }?.let { setOf(it) } ?: emptySet()
            is JsonArray -> element.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.takeIf { s -> s.isNotBlank() } }.toSet()
            else -> emptySet()
        }
    }

    private fun JsonObject.extractKeycloakRealmRoles(): Set<String> {
        val realmAccess = this["realm_access"] as? JsonObject ?: return emptySet()
        return realmAccess.extractStringValues("roles")
    }

    private fun JsonObject.extractScopes(): Set<String> {
        val result = mutableSetOf<String>()
        val scopeElement = this["scope"] ?: return result
        when (scopeElement) {
            is JsonPrimitive -> {
                scopeElement.contentOrNull
                    ?.split(' ')
                    ?.map(String::trim)
                    ?.filter(String::isNotEmpty)
                    ?.let(result::addAll)
            }
            is JsonArray -> {
                scopeElement.forEach { item ->
                    (item as? JsonPrimitive)?.contentOrNull
                        ?.split(' ')
                        ?.map(String::trim)
                        ?.filter(String::isNotEmpty)
                        ?.let(result::addAll)
                }
            }
            else -> Unit
        }
        return result
    }

    private fun JsonObject.extractAuthorizationPermissions(): Set<String> {
        val result = mutableSetOf<String>()
        val direct = this["authorization.permissions"]
        if (direct != null) {
            collectPermissionsFromElement(direct, result)
        }
        val nestedAuth = this["authorization"] as? JsonObject
        nestedAuth?.get("permissions")?.let { collectPermissionsFromElement(it, result) }
        return result
    }

    private fun collectPermissionsFromElement(element: JsonElement, target: MutableSet<String>) {
        when (element) {
            is JsonPrimitive -> {
                val raw = element.contentOrNull?.trim() ?: return
                if (raw.isEmpty()) return
                if (raw.startsWith("[") || raw.startsWith("{")) {
                    val parsed = runCatching { json.parseToJsonElement(raw) }.getOrNull()
                    if (parsed != null) {
                        collectPermissionsFromElement(parsed, target)
                        return
                    }
                }
                target += raw
            }
            is JsonArray -> {
                element.forEach { collectPermissionsFromElement(it, target) }
            }
            is JsonObject -> {
                val scopes = element["scopes"] as? JsonArray
                scopes?.forEach { scopeItem ->
                    (scopeItem as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }?.let(target::add)
                }
                element.forEach { (key, value) ->
                    if (key == "scopes") return@forEach
                    if (value is JsonPrimitive && value.booleanOrNull == true) {
                        target += key
                    } else if (value is JsonArray || value is JsonObject) {
                        collectPermissionsFromElement(value, target)
                    } else if (value is JsonPrimitive && value.booleanOrNull == null) {
                        val content = value.contentOrNull?.trim()
                        if (!content.isNullOrEmpty() && (content.startsWith("[") || content.startsWith("{"))) {
                            collectPermissionsFromElement(value, target)
                        }
                    }
                }
            }
        }
    }
}
