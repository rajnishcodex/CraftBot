package com.craftbot.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.craftbot.app.calibration.CalibrationData

class BotPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("craftbot_prefs", Context.MODE_PRIVATE)

    private val encryptedPrefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "craftbot_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun getBridgeUrl(): String =
        prefs.getString(KEY_BRIDGE_URL, DEFAULT_BRIDGE_URL) ?: DEFAULT_BRIDGE_URL

    fun setBridgeUrl(url: String) {
        prefs.edit().putString(KEY_BRIDGE_URL, url.trim().trimEnd('/')).apply()
    }

    fun getBridgeToken(): String = encryptedPrefs.getString(KEY_BRIDGE_TOKEN, "") ?: ""

    fun setBridgeToken(token: String) {
        encryptedPrefs.edit().putString(KEY_BRIDGE_TOKEN, token.trim()).apply()
    }

    fun getAgyEmail(): String = prefs.getString(KEY_AGY_EMAIL, "") ?: ""

    fun setAgyEmail(email: String) {
        prefs.edit().putString(KEY_AGY_EMAIL, email.trim()).apply()
    }

    fun isAiModeEnabled(): Boolean = prefs.getBoolean(KEY_AI_MODE, false)

    fun setAiModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AI_MODE, enabled).apply()
    }

    fun getSpeedMultiplier(): Float = prefs.getFloat(KEY_SPEED, 1.0f).coerceIn(0.5f, 2.5f)

    fun setSpeedMultiplier(multiplier: Float) {
        prefs.edit().putFloat(KEY_SPEED, multiplier.coerceIn(0.5f, 2.5f)).apply()
    }

    fun getCalibration(): CalibrationData {
        return CalibrationData(
            p1GridX = prefs.getFloat(KEY_P1_GX, 0f).toDouble(),
            p1GridZ = prefs.getFloat(KEY_P1_GZ, 0f).toDouble(),
            p1ScreenX = prefs.getFloat(KEY_P1_SX, 540f),
            p1ScreenY = prefs.getFloat(KEY_P1_SY, 540f),
            p2GridX = prefs.getFloat(KEY_P2_GX, 10f).toDouble(),
            p2GridZ = prefs.getFloat(KEY_P2_GZ, 10f).toDouble(),
            p2ScreenX = prefs.getFloat(KEY_P2_SX, 840f),
            p2ScreenY = prefs.getFloat(KEY_P2_SY, 840f),
            isCalibrated = prefs.getBoolean(KEY_CALIBRATED, false)
        )
    }

    fun saveCalibration(data: CalibrationData) {
        prefs.edit()
            .putFloat(KEY_P1_GX, data.p1GridX.toFloat())
            .putFloat(KEY_P1_GZ, data.p1GridZ.toFloat())
            .putFloat(KEY_P1_SX, data.p1ScreenX)
            .putFloat(KEY_P1_SY, data.p1ScreenY)
            .putFloat(KEY_P2_GX, data.p2GridX.toFloat())
            .putFloat(KEY_P2_GZ, data.p2GridZ.toFloat())
            .putFloat(KEY_P2_SX, data.p2ScreenX)
            .putFloat(KEY_P2_SY, data.p2ScreenY)
            .putBoolean(KEY_CALIBRATED, data.isCalibrated)
            .apply()
    }

    companion object {
        const val DEFAULT_BRIDGE_URL = "http://127.0.0.1:1236"
        const val DEBUG_BRIDGE_URL = "http://127.0.0.1:1238"

        private const val KEY_BRIDGE_URL = "agy_bridge_url"
        private const val KEY_BRIDGE_TOKEN = "agy_bridge_token"
        private const val KEY_AGY_EMAIL = "agy_email"
        private const val KEY_AI_MODE = "ai_mode_enabled"
        private const val KEY_SPEED = "step_speed_multiplier"
        private const val KEY_P1_GX = "cal_p1_gx"
        private const val KEY_P1_GZ = "cal_p1_gz"
        private const val KEY_P1_SX = "cal_p1_sx"
        private const val KEY_P1_SY = "cal_p1_sy"
        private const val KEY_P2_GX = "cal_p2_gx"
        private const val KEY_P2_GZ = "cal_p2_gz"
        private const val KEY_P2_SX = "cal_p2_sx"
        private const val KEY_P2_SY = "cal_p2_sy"
        private const val KEY_CALIBRATED = "cal_done"
    }
}
