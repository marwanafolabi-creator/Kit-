package com.example.payments

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.firebase.auth.FirebaseUser

import java.util.Calendar
import java.util.Locale

enum class PaymentMethod {
    BANK_CARD,
    WAVE_MOBILE,
    ORANGE_MONEY
}

object WavePaymentService {
    const val MERCHANT_WAVE_NUMBER = "0150604314"
    const val MERCHANT_WAVE_INTL = "+225 01 50 60 43 14"
    const val MERCHANT_ORANGE_NUMBER = "0712607092"
    const val MERCHANT_ORANGE_DISPLAY = "07 12 60 70 92"
    const val MERCHANT_ORANGE_INTL = "+225 07 12 60 70 92"
    val ALLOWED_RECIPIENT_NUMBERS = setOf(MERCHANT_WAVE_NUMBER, MERCHANT_ORANGE_NUMBER)
    const val MERCHANT_ADMIN_EMAIL = "marwanafolabi@gmail.com"
    const val FCFA_PER_EUR = 686
    private const val WAVE_PACKAGE_NAME = "com.wave.personal"
    private const val WAVE_PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.wave.personal"
    private const val ORANGE_MONEY_PACKAGE_NAME = "com.orange.money.android"
    private const val MAX_IT_PACKAGE_NAME = "com.orange.myorange.os"
    private const val ORANGE_PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.orange.money.android"

    val ALLOWED_PRICES_FCFA = setOf(300, 500, 700)

    fun estimateEurLabel(amountFcfa: Int): String {
        val eur = amountFcfa.toDouble() / FCFA_PER_EUR.toDouble()
        return String.format(Locale.US, "%.2f EUR", eur)
    }

    fun isMerchantAdmin(user: FirebaseUser?): Boolean {
        if (user == null || !user.isEmailVerified) return false
        return user.email?.trim()?.equals(MERCHANT_ADMIN_EMAIL, ignoreCase = true) == true
    }

    fun normalizeWaveSenderNumber(raw: String): String {
        return raw.filter { it.isDigit() || it == '+' }.take(16)
    }

    fun isValidWaveSenderNumber(raw: String): Boolean {
        val digits = raw.filter { it.isDigit() }
        return digits.length in 8..15
    }

    fun isValidWaveOrCardSender(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.startsWith("CB_")) {
            return trimmed.length in 8..20 && trimmed.matches(Regex("^CB_[A-Z]+_[0-9]{4}$"))
        }
        return isValidWaveSenderNumber(trimmed)
    }

    fun digitsOnly(raw: String): String = raw.filter { it.isDigit() }

    fun detectCardBrand(rawNumber: String): String {
        val digits = digitsOnly(rawNumber)
        if (digits.startsWith("4")) return "VISA"
        if (digits.length >= 2) {
            val p2 = digits.substring(0, 2).toIntOrNull() ?: 0
            if (p2 in 51..55) return "MASTERCARD"
        }
        if (digits.length >= 4) {
            val p4 = digits.substring(0, 4).toIntOrNull() ?: 0
            if (p4 in 2221..2720) return "MASTERCARD"
        }
        return "CARTE"
    }

    fun formatCardNumberGrouped(raw: String): String {
        val digits = digitsOnly(raw).take(19)
        return digits.chunked(4).joinToString(" ")
    }

    fun formatExpiryInput(raw: String): String {
        val digits = digitsOnly(raw).take(4)
        return if (digits.length <= 2) digits else "${digits.substring(0, 2)}/${digits.substring(2)}"
    }

    fun isValidCardHolder(raw: String): Boolean {
        return raw.trim().length in 2..48
    }

    fun isValidCardNumberLuhn(rawNumber: String): Boolean {
        val digits = digitsOnly(rawNumber)
        if (digits.length !in 13..19) return false
        var sum = 0
        var doubleDigit = false
        for (i in digits.length - 1 downTo 0) {
            var d = digits[i] - '0'
            if (doubleDigit) {
                d *= 2
                if (d > 9) d -= 9
            }
            sum += d
            doubleDigit = !doubleDigit
        }
        return sum % 10 == 0
    }

    fun isValidExpiryMmYy(rawExpiry: String): Boolean {
        val digits = digitsOnly(rawExpiry)
        if (digits.length != 4) return false
        val month = digits.substring(0, 2).toIntOrNull() ?: return false
        val yearShort = digits.substring(2, 4).toIntOrNull() ?: return false
        if (month !in 1..12) return false
        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH) + 1
        val fullYear = 2000 + yearShort
        return fullYear > currentYear || (fullYear == currentYear && month >= currentMonth)
    }

    fun isValidCvv(rawCvv: String): Boolean {
        return digitsOnly(rawCvv).length in 3..4
    }

    fun maskCardSender(brand: String, rawNumber: String): String {
        val cleanBrand = brand.uppercase(Locale.US).filter { it.isLetter() }.ifBlank { "CARTE" }.take(10)
        val last4 = digitsOnly(rawNumber).takeLast(4).padStart(4, '0')
        return "CB_${cleanBrand}_$last4"
    }

    fun generateCardOrderRef(brand: String): String {
        val cleanBrand = brand.uppercase(Locale.US).filter { it.isLetter() }.ifBlank { "CB" }.take(6)
        val suffix = (System.currentTimeMillis() % 1_000_000L).toString().padStart(6, '0')
        return "CB-$cleanBrand-$suffix"
    }

    fun sanitizeTransactionRef(raw: String): String {
        return raw.trim().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(64)
    }

    fun isValidTransactionRef(raw: String): Boolean {
        val clean = sanitizeTransactionRef(raw)
        return clean.length in 4..64 && clean.matches(Regex("^[a-zA-Z0-9_\\-]+$"))
    }

    fun maskSenderNumber(raw: String): String {
        val clean = raw.filter { it.isDigit() }
        return if (clean.length <= 4) "****" else "***${clean.takeLast(4)}"
    }

    fun copyMerchantNumber(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText("Wave", MERCHANT_WAVE_NUMBER))
    }

    fun copyOrangeNumber(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText("Orange Money", MERCHANT_ORANGE_NUMBER))
    }

    fun openWaveApp(context: Context): Boolean {
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(WAVE_PACKAGE_NAME)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                true
            } else {
                val storeIntent = Intent(Intent.ACTION_VIEW, Uri.parse(WAVE_PLAY_STORE_URL)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(storeIntent)
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun openOrangeMoneyApp(context: Context): Boolean {
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(ORANGE_MONEY_PACKAGE_NAME)
                ?: context.packageManager.getLaunchIntentForPackage(MAX_IT_PACKAGE_NAME)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                true
            } else {
                val storeIntent = Intent(Intent.ACTION_VIEW, Uri.parse(ORANGE_PLAY_STORE_URL)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(storeIntent)
                false
            }
        } catch (_: Exception) {
            false
        }
    }
}
