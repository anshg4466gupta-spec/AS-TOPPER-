package com.astopper.app

import android.content.Context

/** Local storage (SharedPreferences). Real cross-device login/referral needs a backend, see README. */
class Store(ctx: Context) {
    private val p = ctx.getSharedPreferences("astopper", Context.MODE_PRIVATE)

    val isLoggedIn: Boolean get() = phone.isNotEmpty()
    var phone: String
        get() = p.getString("phone", "") ?: ""
        set(v) = p.edit().putString("phone", v).apply()
    var name: String
        get() = p.getString("name", "") ?: ""
        set(v) = p.edit().putString("name", v).apply()
    var place: String
        get() = p.getString("place", "") ?: ""
        set(v) = p.edit().putString("place", v).apply()
    var points: Int
        get() = p.getInt("points", 0)
        set(v) = p.edit().putInt("points", v).apply()
    var referralUsed: Boolean
        get() = p.getBoolean("referralUsed", false)
        set(v) = p.edit().putBoolean("referralUsed", v).apply()
    var quizzesPlayed: Int
        get() = p.getInt("quizzesPlayed", 0)
        set(v) = p.edit().putInt("quizzesPlayed", v).apply()

    /** Your own shareable code: AST + last 5 digits of phone. */
    val referralCode: String get() = "AST" + phone.takeLast(5)

    fun register(phone: String, name: String, place: String) {
        this.phone = phone
        this.name = name
        this.place = place
        points = WELCOME_BONUS
    }

    /** Friend's code gives the new user a reward. Returns an error message or null on success. */
    fun applyReferral(codeInput: String): String? {
        val code = codeInput.trim().uppercase()
        return when {
            referralUsed -> "Referral code pehle hi use ho chuka hai"
            code == referralCode -> "Apna khud ka code use nahi kar sakte"
            !Regex("AST\\d{5}").matches(code) -> "Code galat hai (jaise AST12345)"
            else -> {
                points += REFERRAL_BONUS
                referralUsed = true
                null
            }
        }
    }

    fun logout() = p.edit().clear().apply()

    companion object {
        const val WELCOME_BONUS = 50
        const val REFERRAL_BONUS = 100
        const val POINTS_PER_CORRECT = 10
    }
}
