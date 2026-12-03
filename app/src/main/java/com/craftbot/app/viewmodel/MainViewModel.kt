package com.craftbot.app.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import com.craftbot.app.accessibility.CraftBotService
import com.craftbot.app.calibration.CalibrationData
import com.craftbot.app.data.BotPreferences
import com.craftbot.app.data.LogStore
import com.craftbot.app.overlay.OverlayService
import com.craftbot.app.runner.StepRunner
import com.craftbot.app.spec.MapSpec
import com.craftbot.app.spec.SpecParser
import com.craftbot.app.spec.SpecValidator
import com.craftbot.app.spec.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val preferences = BotPreferences(application)

    private val _specFiles = MutableStateFlow<List<String>>(emptyList())
    val specFiles: StateFlow<List<String>> = _specFiles.asStateFlow()

    private val _selectedSpecName = MutableStateFlow("")
    val selectedSpecName: StateFlow<String> = _selectedSpecName.asStateFlow()

    private val _selectedSpec = MutableStateFlow<MapSpec?>(null)
    val selectedSpec: StateFlow<MapSpec?> = _selectedSpec.asStateFlow()

    private val _validation = MutableStateFlow<ValidationResult?>(null)
    val validation: StateFlow<ValidationResult?> = _validation.asStateFlow()

    private val _calibration = MutableStateFlow(preferences.getCalibration())
    val calibration: StateFlow<CalibrationData> = _calibration.asStateFlow()

    val runnerState = StepRunner.state
    val serviceInstance = CraftBotService.instance
    val logs = LogStore.logs

    init {
        val files = SpecParser.listAssetSpecs(application)
        _specFiles.value = files
        if (files.isNotEmpty()) {
            selectSpec(files.first())
        }
    }

    fun selectSpec(fileName: String) {
        _selectedSpecName.value = fileName
        val parsed = SpecParser.loadFromAssets(getApplication(), fileName).getOrNull()
        _selectedSpec.value = parsed
        OverlayService.selectedSpec = parsed
        _validation.value = parsed?.let { SpecValidator.validate(it) }
    }

    fun validateCurrentSpec() {
        val spec = _selectedSpec.value ?: return
        val result = SpecValidator.validate(spec)
        _validation.value = result
        if (result.isValid) {
            LogStore.info("Spec '${spec.name}' validated: OK")
        } else {
            LogStore.warn("Spec '${spec.name}' has ${result.errors.size} error(s)")
        }
    }

    fun saveCalibration(data: CalibrationData) {
        preferences.saveCalibration(data)
        _calibration.value = data
        LogStore.info("Saved 2-point calibration")
    }

    fun canDrawOverlays(): Boolean = Settings.canDrawOverlays(getApplication())

    fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        getApplication<Application>().startActivity(intent)
    }

    fun openOverlaySettings() {
        val ctx = getApplication<Application>()
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${ctx.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
    }

    fun startOverlayAndRunner() {
        val spec = _selectedSpec.value ?: return
        val ctx = getApplication<Application>()
        OverlayService.selectedSpec = spec
        if (canDrawOverlays()) {
            val intent = Intent(ctx, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ctx.startForegroundService(intent)
            } else {
                ctx.startService(intent)
            }
        }
        StepRunner.start(spec, preferences)
    }

    fun stopAll() {
        StepRunner.stop()
        val ctx = getApplication<Application>()
        ctx.stopService(Intent(ctx, OverlayService::class.java))
    }
}
