package com.wooya.mobile.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ligoDataStore by preferencesDataStore(name = "ligo_prefs")

data class UserPrefsSnapshot(
    val isLoggedIn: Boolean = false,
    val needsProfileCompletion: Boolean = false,
    val nickname: String = "Tariq Nova",
    val bio: String = "Late night music, KTV sessions & Ludo champions",
    val countryCode: String = "+971",
    val boundPhone: String = "+971 501234567",
    val savedPassword: String = "ligo2026",
    val gender: String = "Prefer not to say",
    val birthday: String = "1999-05-14",
    val interestsCsv: String = "Music,Party,Ludo",
    val avatarUri: String? = null,
    val voiceBioPath: String? = null,
    val voiceBioSec: Int = 0,
    val coins: Long = 5200L,
    val diamonds: Long = 1480L,
    val vipExp: Int = 2450,
    val checkInStreak: Int = 2,
    val lastCheckInEpochDay: Long = 0L,
    val claimedReferralCode: String? = null,
    val darkTheme: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val languageCode: String = "en",
    val cpPartnerName: String? = "Layla ✨",
    val cpHeartPoints: Int = 2450,
    val youthModeEnabled: Boolean = false,
    val youthModePin: String = "0000",
    val giftStockCsv: String = "",
    val tasksStateCsv: String = ""
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val NEEDS_PROFILE = booleanPreferencesKey("needs_profile_completion")
        val NICKNAME = stringPreferencesKey("nickname")
        val BIO = stringPreferencesKey("bio")
        val COUNTRY_CODE = stringPreferencesKey("country_code")
        val BOUND_PHONE = stringPreferencesKey("bound_phone")
        val SAVED_PASSWORD = stringPreferencesKey("saved_password")
        val GENDER = stringPreferencesKey("gender")
        val BIRTHDAY = stringPreferencesKey("birthday")
        val INTERESTS = stringPreferencesKey("interests_csv")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
        val VOICE_BIO_PATH = stringPreferencesKey("voice_bio_path")
        val VOICE_BIO_SEC = intPreferencesKey("voice_bio_sec")
        val COINS = longPreferencesKey("coins")
        val DIAMONDS = longPreferencesKey("diamonds")
        val VIP_EXP = intPreferencesKey("vip_exp")
        val CHECKIN_STREAK = intPreferencesKey("checkin_streak")
        val LAST_CHECKIN_DAY = longPreferencesKey("last_checkin_day")
        val CLAIMED_REFERRAL = stringPreferencesKey("claimed_referral")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val LANGUAGE = stringPreferencesKey("language_code")
        val CP_PARTNER_NAME = stringPreferencesKey("cp_partner_name")
        val CP_HEART_POINTS = intPreferencesKey("cp_heart_points")
        val YOUTH_MODE_ENABLED = booleanPreferencesKey("youth_mode_enabled")
        val YOUTH_MODE_PIN = stringPreferencesKey("youth_mode_pin")
        val GIFT_STOCK_CSV = stringPreferencesKey("gift_stock_csv")
        val TASKS_STATE_CSV = stringPreferencesKey("tasks_state_csv")
    }

    val prefsFlow: Flow<UserPrefsSnapshot> = context.ligoDataStore.data.map { prefs ->
        UserPrefsSnapshot(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            needsProfileCompletion = prefs[Keys.NEEDS_PROFILE] ?: false,
            nickname = prefs[Keys.NICKNAME] ?: "Tariq Nova",
            bio = prefs[Keys.BIO] ?: "Late night music, KTV sessions & Ludo champions",
            countryCode = prefs[Keys.COUNTRY_CODE] ?: "+971",
            boundPhone = prefs[Keys.BOUND_PHONE] ?: "+971 501234567",
            savedPassword = prefs[Keys.SAVED_PASSWORD] ?: "ligo2026",
            gender = prefs[Keys.GENDER] ?: "Prefer not to say",
            birthday = prefs[Keys.BIRTHDAY] ?: "1999-05-14",
            interestsCsv = prefs[Keys.INTERESTS] ?: "Music,Party,Ludo",
            avatarUri = prefs[Keys.AVATAR_URI],
            voiceBioPath = prefs[Keys.VOICE_BIO_PATH],
            voiceBioSec = prefs[Keys.VOICE_BIO_SEC] ?: 0,
            coins = prefs[Keys.COINS] ?: 5200L,
            diamonds = prefs[Keys.DIAMONDS] ?: 1480L,
            vipExp = prefs[Keys.VIP_EXP] ?: 2450,
            checkInStreak = prefs[Keys.CHECKIN_STREAK] ?: 2,
            lastCheckInEpochDay = prefs[Keys.LAST_CHECKIN_DAY] ?: 0L,
            claimedReferralCode = prefs[Keys.CLAIMED_REFERRAL],
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            cpPartnerName = if (prefs.contains(Keys.CP_PARTNER_NAME)) prefs[Keys.CP_PARTNER_NAME]?.takeIf { it.isNotBlank() } else "Layla ✨",
            cpHeartPoints = prefs[Keys.CP_HEART_POINTS] ?: 2450,
            youthModeEnabled = prefs[Keys.YOUTH_MODE_ENABLED] ?: false,
            youthModePin = prefs[Keys.YOUTH_MODE_PIN] ?: "0000",
            giftStockCsv = prefs[Keys.GIFT_STOCK_CSV] ?: "",
            tasksStateCsv = prefs[Keys.TASKS_STATE_CSV] ?: ""
        )
    }

    suspend fun setLoggedIn(loggedIn: Boolean, needsProfile: Boolean = false, countryCode: String? = null, phone: String? = null) {
        context.ligoDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = loggedIn
            prefs[Keys.NEEDS_PROFILE] = needsProfile
            if (countryCode != null) prefs[Keys.COUNTRY_CODE] = countryCode
            if (!phone.isNullOrBlank()) prefs[Keys.BOUND_PHONE] = phone
        }
    }

    suspend fun updatePassword(newPassword: String) {
        context.ligoDataStore.edit { prefs -> prefs[Keys.SAVED_PASSWORD] = newPassword }
    }

    suspend fun updateBoundPhone(phone: String) {
        context.ligoDataStore.edit { prefs -> prefs[Keys.BOUND_PHONE] = phone }
    }

    suspend fun updateProfile(
        nickname: String,
        bio: String,
        avatarUri: String? = null,
        gender: String? = null,
        birthday: String? = null,
        interestsCsv: String? = null,
        completeOnboarding: Boolean = false
    ) {
        context.ligoDataStore.edit { prefs ->
            prefs[Keys.NICKNAME] = nickname
            prefs[Keys.BIO] = bio
            if (avatarUri != null) prefs[Keys.AVATAR_URI] = avatarUri
            if (gender != null) prefs[Keys.GENDER] = gender
            if (birthday != null) prefs[Keys.BIRTHDAY] = birthday
            if (interestsCsv != null) prefs[Keys.INTERESTS] = interestsCsv
            if (completeOnboarding) prefs[Keys.NEEDS_PROFILE] = false
        }
    }

    suspend fun saveVoiceBio(path: String, durationSec: Int) {
        context.ligoDataStore.edit { prefs ->
            prefs[Keys.VOICE_BIO_PATH] = path
            prefs[Keys.VOICE_BIO_SEC] = durationSec
        }
    }

    suspend fun updateBalance(coins: Long, diamonds: Long, addVipExp: Int = 0) {
        context.ligoDataStore.edit { prefs ->
            prefs[Keys.COINS] = coins.coerceAtLeast(0L)
            prefs[Keys.DIAMONDS] = diamonds.coerceAtLeast(0L)
            if (addVipExp > 0) {
                prefs[Keys.VIP_EXP] = (prefs[Keys.VIP_EXP] ?: 2450) + addVipExp
            }
        }
    }

    suspend fun saveCheckIn(streak: Int, epochDay: Long) {
        context.ligoDataStore.edit { prefs ->
            prefs[Keys.CHECKIN_STREAK] = streak
            prefs[Keys.LAST_CHECKIN_DAY] = epochDay
        }
    }

    suspend fun saveClaimedReferral(code: String) {
        context.ligoDataStore.edit { prefs -> prefs[Keys.CLAIMED_REFERRAL] = code }
    }

    suspend fun saveCpState(partnerName: String?, heartPoints: Int) {
        context.ligoDataStore.edit { prefs ->
            prefs[Keys.CP_PARTNER_NAME] = partnerName.orEmpty()
            prefs[Keys.CP_HEART_POINTS] = heartPoints.coerceAtLeast(0)
        }
    }

    suspend fun saveYouthMode(enabled: Boolean, pin: String) {
        context.ligoDataStore.edit { prefs ->
            prefs[Keys.YOUTH_MODE_ENABLED] = enabled
            prefs[Keys.YOUTH_MODE_PIN] = pin.ifBlank { "0000" }
        }
    }

    suspend fun saveGiftStockCsv(csv: String) {
        context.ligoDataStore.edit { prefs -> prefs[Keys.GIFT_STOCK_CSV] = csv }
    }

    suspend fun saveTasksStateCsv(csv: String) {
        context.ligoDataStore.edit { prefs -> prefs[Keys.TASKS_STATE_CSV] = csv }
    }

    suspend fun clearAccountData() {
        context.ligoDataStore.edit { it.clear() }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.ligoDataStore.edit { prefs -> prefs[Keys.DARK_THEME] = enabled }
    }

    suspend fun setNotifications(enabled: Boolean) {
        context.ligoDataStore.edit { prefs -> prefs[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setLanguage(code: String) {
        context.ligoDataStore.edit { prefs -> prefs[Keys.LANGUAGE] = code }
    }
}
