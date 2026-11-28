package com.example.payments

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.firebase.auth.FirebaseUser

object WavePaymentService {
    const val MERCHANT_WAVE_NUMBER = "0150604314"
    const val MERCHANT_WAVE_INTL = "+225 01 50 60 43 14"
    const val MERCHANT_ADMIN_EMAIL = "marwanafolabi@gmail.com"
    private const val WAVE_PACKAGE_NAME = "com.wave.personal"
    private const val WAVE_PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.wave.personal"

    val ALLOWED_PRICES_FCFA = setOf(300, 500, 700)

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
}
