package ro.sensoriulian.expirari.ui

import android.content.res.Resources
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.PermIdentity
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.Home as OHome
import androidx.compose.material.icons.outlined.Speed as OSpeed
import androidx.compose.material.icons.outlined.Subscriptions as OSubscriptions
import androidx.compose.material.icons.outlined.VerifiedUser as OVerifiedUser
import androidx.compose.material.icons.outlined.Whatshot as OWhatshot
import androidx.compose.material.icons.outlined.AccountBox as OAccountBox
import androidx.compose.material.icons.outlined.Build as OBuild
import androidx.compose.material.icons.outlined.CreditCard as OCreditCard
import androidx.compose.material.icons.outlined.Description as ODescription
import androidx.compose.material.icons.outlined.DirectionsCar as ODirectionsCar
import androidx.compose.material.icons.outlined.Flight as OFlight
import androidx.compose.material.icons.outlined.LocalHospital as OLocalHospital
import androidx.compose.material.icons.outlined.PermIdentity as OPermIdentity
import androidx.compose.material.icons.outlined.Toll as OToll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.data.DocumentCategory
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.ui.theme.AppColors
import ro.sensoriulian.expirari.util.Dates
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class Urgency(val color: Color, val labelRes: Int) {
    EXPIRED(AppColors.Red, R.string.status_expired),
    URGENT(AppColors.Red, R.string.status_urgent),
    SOON(AppColors.Amber, R.string.status_soon),
    SAFE(AppColors.Green, R.string.status_safe)
}

fun urgencyOf(days: Long): Urgency = when {
    days < 0 -> Urgency.EXPIRED
    days <= 14 -> Urgency.URGENT
    days <= 45 -> Urgency.SOON
    else -> Urgency.SAFE
}

fun DocumentEntity.daysLeft(): Long = Dates.daysUntil(expiryDateMillis)

/** Fracțiunea rămasă din valabilitate (1 = nou, 0 = expirat). */
fun DocumentEntity.remainingFraction(): Float {
    val now = System.currentTimeMillis()
    val issue = issueDateMillis
    val total = if (issue != null && expiryDateMillis > issue) {
        (expiryDateMillis - issue).toFloat()
    } else {
        365f * 24 * 3600 * 1000
    }
    return ((expiryDateMillis - now) / total).coerceIn(0f, 1f)
}

private fun q(res: Resources, id: Int, n: Int): String = res.getQuantityString(id, n, n)

/** Urgent → zile, Atenție → săptămâni + zile, Normal → luni / ani. */
fun remainingLabel(res: Resources, doc: DocumentEntity): String {
    val days = doc.daysLeft()
    return when {
        days < 0 -> res.getString(R.string.expired_since, q(res, R.plurals.days, (-days).toInt()))
        days == 0L -> res.getString(R.string.expires_today)
        days <= 14 -> q(res, R.plurals.days, days.toInt())
        days <= 45 -> {
            q(res, R.plurals.weeks, (days / 7).toInt())
        }
        else -> {
            val p = Period.between(Dates.today(), Dates.toLocalDate(doc.expiryDateMillis))
            val y = p.years
            val m = p.months
            when {
                y > 0 && m > 0 -> q(res, R.plurals.years, y) + " " + q(res, R.plurals.months, m)
                y > 0 -> q(res, R.plurals.years, y)
                else -> q(res, R.plurals.months, m.coerceAtLeast(1))
            }
        }
    }
}

fun categoryLabel(c: DocumentCategory): Int = when (c) {
    DocumentCategory.AUTO -> R.string.cat_auto
    DocumentCategory.ACTE -> R.string.cat_acte
    DocumentCategory.CARDURI -> R.string.cat_carduri
    DocumentCategory.CASA -> R.string.cat_casa
    DocumentCategory.ALTELE -> R.string.cat_altele
}

fun categoryIcon(c: DocumentCategory): ImageVector = when (c) {
    DocumentCategory.AUTO -> Icons.Filled.DirectionsCar
    DocumentCategory.ACTE -> Icons.Filled.AccountBox
    DocumentCategory.CARDURI -> Icons.Filled.CreditCard
    DocumentCategory.CASA -> Icons.Filled.Home
    DocumentCategory.ALTELE -> Icons.Filled.Description
}

fun docIcon(templateKey: String, category: DocumentCategory): ImageVector = when (templateKey) {
    "rca", "casco" -> Icons.Filled.Security
    "itp" -> Icons.Filled.Build
    "rovinieta" -> Icons.Filled.Toll
    "trusa" -> Icons.Filled.LocalHospital
    "ci" -> Icons.Filled.AccountBox
    "permis" -> Icons.Filled.PermIdentity
    "pasaport" -> Icons.Filled.Flight
    "card" -> Icons.Filled.CreditCard
    "revizie" -> Icons.Filled.Speed
    "pad", "locuinta" -> Icons.Filled.Home
    "iscir", "gaze_verif", "gaze_rev" -> Icons.Filled.Whatshot
    "garantie" -> Icons.Filled.VerifiedUser
    "abonament" -> Icons.Filled.Subscriptions
    else -> categoryIcon(category)
}

fun subtitleHint(c: DocumentCategory): Int = when (c) {
    DocumentCategory.AUTO -> R.string.hint_plate
    DocumentCategory.ACTE -> R.string.hint_holder
    DocumentCategory.CARDURI -> R.string.hint_card
    DocumentCategory.CASA -> R.string.hint_address
    DocumentCategory.ALTELE -> R.string.hint_details
}

fun docIconOutlined(templateKey: String, category: DocumentCategory): ImageVector = when (templateKey) {
    "rca", "casco" -> Icons.Outlined.ODirectionsCar
    "itp" -> Icons.Outlined.OBuild
    "rovinieta" -> Icons.Outlined.OToll
    "trusa" -> Icons.Outlined.OLocalHospital
    "ci" -> Icons.Outlined.OAccountBox
    "permis" -> Icons.Outlined.OPermIdentity
    "pasaport" -> Icons.Outlined.OFlight
    "card" -> Icons.Outlined.OCreditCard
    "revizie" -> Icons.Outlined.OSpeed
    "pad", "locuinta" -> Icons.Outlined.OHome
    "iscir", "gaze_verif", "gaze_rev" -> Icons.Outlined.OWhatshot
    "garantie" -> Icons.Outlined.OVerifiedUser
    "abonament" -> Icons.Outlined.OSubscriptions
    else -> when (category) {
        DocumentCategory.AUTO -> Icons.Outlined.ODirectionsCar
        DocumentCategory.ACTE -> Icons.Outlined.OAccountBox
        DocumentCategory.CARDURI -> Icons.Outlined.OCreditCard
        DocumentCategory.CASA -> Icons.Outlined.OHome
        DocumentCategory.ALTELE -> Icons.Outlined.ODescription
    }
}

/** „15 Dec 2026” în limba aplicației (fără punctul din abrevierile românești). */
fun formatShortDate(millis: Long, locale: Locale): String {
    val raw = Dates.toLocalDate(millis).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
    return raw.replace(".", "").split(" ").joinToString(" ") { part ->
        part.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }
}

/** „1.250 lei” / „1,250.5 lei”, în formatul limbii curente. */
fun formatMoney(value: Double, locale: Locale): String {
    val nf = java.text.NumberFormat.getNumberInstance(locale).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }
    return nf.format(value) + " lei"
}

fun parseMoney(text: String): Double? =
    text.trim().replace(" ", "").replace(",", ".").takeIf { it.isNotEmpty() }?.toDoubleOrNull()?.takeIf { it >= 0 }

/** Anul căruia îi aparține costul unui termen: data emiterii, altfel data adăugării. */
fun DocumentEntity.costYear(): Int = Dates.toLocalDate(issueDateMillis ?: createdAtMillis).year
