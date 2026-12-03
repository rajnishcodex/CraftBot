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

    fun getClaudeApiKey(): String = encryptedPrefs.getString(KEY_CLAUDE_API, "") ?: ""

    fun setClaudeApiKey(key: String) {
        encryptedPrefs.edit().putString(KEY_CLAUDE_API, key.trim()).apply()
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

    private companion object {
        const val KEY_CLAUDE_API = "claude_api_key"
        const val KEY_AI_MODE = "ai_mode_enabled"
        const val KEY_SPEED = "step_speed_multiplier"
        const val KEY_P1_GX = "cal_p1_gx"
        const val KEY_P1_GZ = "cal_p1_gz"
        const val KEY_P1_SX = "cal_p1_sx"
        const val KEY_P1_SY = "cal_p1_sy"
        const val KEY_P2_GX = "cal_p2_gx"
        const val KEY_P2_GZ = "cal_p2_gz"
        const val KEY_P2_SX = "cal_p2_sx"
        const val KEY_P2_SY = "cal_p2_sy"
        const val KEY_CALIBRATED = "cal_done"
    }
}
