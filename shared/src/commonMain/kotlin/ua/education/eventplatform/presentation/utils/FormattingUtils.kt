package ua.education.eventplatform.presentation.utils

import kotlin.math.roundToLong

fun formatIsoDateTime(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    val datePart = iso.substringBefore("T")
    val timePart = iso.substringAfter("T", "")
        .substringBefore(".")
        .substringBefore("Z")
        .substringBefore("+")
        .substringBefore("-")
        .take(5)
    val segments = datePart.split("-")
    val formattedDate = if (segments.size == 3) {
        "${segments[2]}.${segments[1]}.${segments[0]}"
    } else {
        datePart
    }
    return if (timePart.isNotBlank()) "$formattedDate, $timePart" else formattedDate
}

fun formatMoney(amount: Double, currency: String = "UAH"): String {
    val cents = (amount * 100.0).roundToLong()
    val whole = cents / 100
    val frac = kotlin.math.abs(cents % 100)
    val formattedNumber = if (frac == 0L) {
        whole.toString()
    } else {
        "$whole.${frac.toString().padStart(2, '0')}"
    }
    val symbol = when (currency.uppercase()) {
        "UAH" -> "₴"
        "USD" -> "$"
        "EUR" -> "€"
        else -> currency.uppercase()
    }
    return "$formattedNumber $symbol"
}

fun localizedEventStatus(status: String): String = when (status.lowercase()) {
    "draft" -> "Чернетка"
    "published" -> "Опубліковано"
    "finished" -> "Завершено"
    "cancelled", "canceled" -> "Скасовано"
    else -> status.ifBlank { "Невідомо" }
}

fun localizedReservationStatus(status: String): String = when (status.lowercase()) {
    "held" -> "Очікує підтвердження"
    "confirmed" -> "Підтверджено"
    "expired" -> "Термін вийшов"
    "cancelled", "canceled" -> "Скасовано"
    else -> status
}

fun localizedTicketStatus(status: String): String = when (status.lowercase()) {
    "valid" -> "Дійсний"
    "used" -> "Використаний"
    "refunded" -> "Повернений"
    else -> status
}
