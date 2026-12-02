package com.example.livingroom

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.livingroom.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var activeScene = Scene.HOME
    private var roomState = MockRepository.stateFor(Scene.HOME)
    private var rendering = false

    private val sceneViews by lazy {
        linkedMapOf(
            Scene.HOME to binding.sceneHome,
            Scene.MOVIE to binding.sceneMovie,
            Scene.GUESTS to binding.sceneGuests,
            Scene.SLEEP to binding.sceneSleep
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureSystemBars()
        bindEnvironment()
        setupSceneListeners()
        setupDeviceListeners()
        setupGlobalControl()
        renderAll()
    }

    private fun configureSystemBars() {
        window.statusBarColor = color(R.color.screen_top)
        window.navigationBarColor = color(R.color.surface)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                window.decorView.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                window.decorView.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
    }

    private fun bindEnvironment() {
        val environment = MockRepository.environment

        binding.environmentTemperature.text = "${environment.temperature}°C"
        binding.environmentHumidity.text = "${environment.humidity}%"
        binding.environmentAirQuality.text = environment.airQuality
        binding.environmentPm25.text = "PM2.5 · ${environment.pm25}"
        binding.onlineDeviceBadge.text = "${environment.onlineDevices} 台设备在线"
    }

    private fun setupSceneListeners() {
        sceneViews.forEach { (scene, view) ->
            view.setOnClickListener {
                applyScene(scene)
            }
        }
    }

    private fun setupDeviceListeners() {
        binding.lampSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!rendering) {
                roomState = roomState.copy(
                    lampOn = isChecked,
                    lampBrightness = if (isChecked && roomState.lampBrightness == 0) {
                        DEFAULT_LAMP_BRIGHTNESS
                    } else {
                        roomState.lampBrightness
                    }
                )
                renderAll()
            }
        }

        binding.seekBrightness.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser && !rendering) {
                        roomState = roomState.copy(
                            lampOn = progress > 0,
                            lampBrightness = progress
                        )
                        renderAll()
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            }
        )

        binding.acSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!rendering) {
                roomState = roomState.copy(acOn = isChecked)
                renderAll()
            }
        }

        binding.acMinus.setOnClickListener {
            changeAcTemperature(-1)
        }

        binding.acPlus.setOnClickListener {
            changeAcTemperature(1)
        }

        binding.curtainOpen.setOnClickListener {
            updateCurtain(CurtainMode.OPEN)
        }

        binding.curtainClose.setOnClickListener {
            updateCurtain(CurtainMode.CLOSED)
        }

        binding.curtainPause.setOnClickListener {
            updateCurtain(CurtainMode.PAUSED)
        }

        binding.purifierSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!rendering) {
                roomState = roomState.copy(purifierOn = isChecked)
                renderAll()
            }
        }

        binding.purifierLevelOne.setOnClickListener {
            updatePurifierLevel(1)
        }

        binding.purifierLevelTwo.setOnClickListener {
            updatePurifierLevel(2)
        }

        binding.purifierLevelThree.setOnClickListener {
            updatePurifierLevel(3)
        }
    }

    private fun setupGlobalControl() {
        binding.globalPowerButton.setOnClickListener {
            if (hasRunningDevices()) {
                roomState = roomState.copy(
                    lampOn = false,
                    acOn = false,
                    purifierOn = false,
                    curtainMode = CurtainMode.PAUSED
                )
            } else {
                activeScene = Scene.HOME
                roomState = MockRepository.stateFor(Scene.HOME)
            }
            renderAll()
        }
    }

    private fun applyScene(scene: Scene) {
        activeScene = scene
        roomState = MockRepository.stateFor(scene)
        renderAll()
    }

    private fun changeAcTemperature(delta: Int) {
        if (!roomState.acOn) return

        val newTemperature = (roomState.acTargetTemperature + delta)
            .coerceIn(MIN_AC_TEMPERATURE, MAX_AC_TEMPERATURE)

        if (newTemperature != roomState.acTargetTemperature) {
            roomState = roomState.copy(acTargetTemperature = newTemperature)
            renderAll()
        }
    }

    private fun updateCurtain(mode: CurtainMode) {
        roomState = roomState.copy(curtainMode = mode)
        renderAll()
    }

    private fun updatePurifierLevel(level: Int) {
        if (!roomState.purifierOn) return

        roomState = roomState.copy(purifierLevel = level)
        renderAll()
    }

    private fun renderAll() {
        rendering = true
        try {
            renderScenes()
            renderLamp()
            renderAirConditioner()
            renderCurtain()
            renderPurifier()
            renderGlobalControl()
        } finally {
            rendering = false
        }
    }

    private fun renderScenes() {
        sceneViews.forEach { (scene, view) ->
            val selected = scene == activeScene
            view.isSelected = selected
            view.isActivated = selected
            view.setTextColor(
                color(
                    if (selected) R.color.accent_dark else R.color.text_secondary
                )
            )
            view.setTypeface(
                view.typeface,
                if (selected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
            )
            setBackground(
                view,
                if (selected) R.drawable.bg_scene_selected else R.drawable.bg_scene
            )
        }

        binding.sceneDescription.text = activeScene.description
    }

    private fun renderLamp() {
        binding.lampSwitch.isChecked = roomState.lampOn
        binding.seekBrightness.progress = roomState.lampBrightness
        binding.lampBrightnessValue.text = "${roomState.lampBrightness}%"

        binding.lampStatus.text = if (roomState.lampOn) {
            when {
                roomState.lampBrightness <= 25 -> "已开启 · 静谧微光"
                roomState.lampBrightness >= 90 -> "已开启 · 明亮照明"
                else -> "已开启 · 柔和暖光"
            }
        } else {
            "已关闭 · 亮度已记忆"
        }

        binding.lampHint.text = if (roomState.lampOn) {
            "拖动滑块，实时调节明暗"
        } else {
            "开启后恢复 ${roomState.lampBrightness}% 亮度"
        }

        binding.seekBrightness.isEnabled = roomState.lampOn
        binding.seekBrightness.alpha = if (roomState.lampOn) 1f else 0.35f
        binding.lampBrightnessValue.alpha = if (roomState.lampOn) 1f else 0.45f
    }

    private fun renderAirConditioner() {
        binding.acSwitch.isChecked = roomState.acOn
        binding.acTargetTemperature.text = "${roomState.acTargetTemperature}°"
        binding.acStatus.text = if (roomState.acOn) {
            if (roomState.acTargetTemperature >= 26) "静音送风运行中" else "制冷运行中"
        } else {
            "已关闭 · 当前为待机状态"
        }

        binding.acHint.text = if (roomState.acOn) {
            "可调范围 16–30°C"
        } else {
            "开启空调后可调节温度"
        }

        val controlsEnabled = roomState.acOn
        setEnabledWithAlpha(binding.acMinus, controlsEnabled)
        setEnabledWithAlpha(binding.acPlus, controlsEnabled)
        binding.acMinus.isEnabled =
            controlsEnabled && roomState.acTargetTemperature > MIN_AC_TEMPERATURE
        binding.acPlus.isEnabled =
            controlsEnabled && roomState.acTargetTemperature < MAX_AC_TEMPERATURE

        binding.acMinus.alpha = if (binding.acMinus.isEnabled) 1f else 0.35f
        binding.acPlus.alpha = if (binding.acPlus.isEnabled) 1f else 0.35f
        binding.acTargetTemperature.alpha = if (controlsEnabled) 1f else 0.45f
    }

    private fun renderCurtain() {
        when (roomState.curtainMode) {
            CurtainMode.OPEN -> {
                binding.curtainStatus.text = "窗帘已打开"
                binding.curtainDetail.text = "自然采光中 · 开度 100%"
            }

            CurtainMode.CLOSED -> {
                binding.curtainStatus.text = "窗帘已关闭"
                binding.curtainDetail.text = "遮光隐私模式 · 开度 0%"
            }

            CurtainMode.PAUSED -> {
                binding.curtainStatus.text = "窗帘已暂停"
                binding.curtainDetail.text = "停留在当前位置 · 开度 46%"
            }
        }

        renderActionButton(
            binding.curtainOpen,
            roomState.curtainMode == CurtainMode.OPEN
        )
        renderActionButton(
            binding.curtainClose,
            roomState.curtainMode == CurtainMode.CLOSED
        )
        renderActionButton(
            binding.curtainPause,
            roomState.curtainMode == CurtainMode.PAUSED
        )
    }

    private fun renderPurifier() {
        binding.purifierSwitch.isChecked = roomState.purifierOn
        binding.purifierStatus.text = if (roomState.purifierOn) {
            "${roomState.purifierLevel} 档运行中"
        } else {
            "净化器已关闭"
        }

        binding.purifierDetail.text = if (roomState.purifierOn) {
            when (roomState.purifierLevel) {
                1 -> "静音净化 · 适合夜间使用"
                3 -> "强劲净化 · 快速循环空气"
                else -> "PM2.5 ${MockRepository.environment.pm25} · 空气质量优"
            }
        } else {
            "空气质量数据仍会持续监测"
        }

        val levelButtons = listOf(
            binding.purifierLevelOne,
            binding.purifierLevelTwo,
            binding.purifierLevelThree
        )

        levelButtons.forEachIndexed { index, button ->
            val level = index + 1
            val selected = roomState.purifierOn && roomState.purifierLevel == level
            renderActionButton(button, selected)
            button.isEnabled = roomState.purifierOn
            button.alpha = if (roomState.purifierOn) 1f else 0.4f
        }
    }

    private fun renderGlobalControl() {
        val running = hasRunningDevices()
        val runningCount = countRunningDevices()

        binding.globalSummary.text = when {
            !running -> "客厅核心设备已待机"
            runningCount > 0 -> "$runningCount 台核心设备运行中"
            else -> "窗帘与传感器保持联动"
        }

        binding.globalPowerButton.text = if (running) "一键全关" else "一键开启"
        setBackground(
            binding.globalPowerButton,
            if (running) R.drawable.bg_master_button else R.drawable.bg_master_button_off
        )
    }

    private fun renderActionButton(view: TextView, selected: Boolean) {
        view.isSelected = selected
        view.setTextColor(
            color(if (selected) R.color.white else R.color.text_secondary)
        )
        view.setTypeface(
            view.typeface,
            if (selected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
        )
        setBackground(
            view,
            if (selected) {
                R.drawable.bg_soft_button_selected
            } else {
                R.drawable.bg_soft_button
            }
        )
    }

    private fun hasRunningDevices(): Boolean {
        return roomState.lampOn ||
            roomState.acOn ||
            roomState.purifierOn ||
            roomState.curtainMode != CurtainMode.PAUSED
    }

    private fun countRunningDevices(): Int {
        var count = 0
        if (roomState.lampOn) count++
        if (roomState.acOn) count++
        if (roomState.purifierOn) count++
        if (roomState.curtainMode == CurtainMode.OPEN) count++
        return count
    }

    private fun setEnabledWithAlpha(view: View, enabled: Boolean) {
        view.isEnabled = enabled
        view.alpha = if (enabled) 1f else 0.35f
    }

    private fun color(@ColorRes colorRes: Int): Int {
        return ContextCompat.getColor(this, colorRes)
    }

    private fun setBackground(view: View, @DrawableRes drawableRes: Int) {
        view.background = ContextCompat.getDrawable(this, drawableRes)
    }

    companion object {
        private const val MIN_AC_TEMPERATURE = 16
        private const val MAX_AC_TEMPERATURE = 30
        private const val DEFAULT_LAMP_BRIGHTNESS = 72
    }
}

private enum class Scene(val description: String) {
    HOME("暖光 72% · 空调 24°C · 窗帘打开"),
    MOVIE("微光 18% · 空调 25°C · 窗帘关闭"),
    GUESTS("灯光全亮 · 空调 23°C · 净化强劲"),
    SLEEP("主灯关闭 · 空调 26°C · 净化静音")
}

private enum class CurtainMode {
    OPEN,
    CLOSED,
    PAUSED
}

private data class EnvironmentSnapshot(
    val temperature: Int,
    val humidity: Int,
    val pm25: Int,
    val airQuality: String,
    val onlineDevices: Int
)

private data class RoomState(
    val lampOn: Boolean,
    val lampBrightness: Int,
    val acOn: Boolean,
    val acTargetTemperature: Int,
    val curtainMode: CurtainMode,
    val purifierOn: Boolean,
    val purifierLevel: Int
)

private object MockRepository {

    val environment = EnvironmentSnapshot(
        temperature = 24,
        humidity = 52,
        pm25 = 12,
        airQuality = "优",
        onlineDevices = 8
    )

    fun stateFor(scene: Scene): RoomState {
        return when (scene) {
            Scene.HOME -> RoomState(
                lampOn = true,
                lampBrightness = 72,
                acOn = true,
                acTargetTemperature = 24,
                curtainMode = CurtainMode.OPEN,
                purifierOn = true,
                purifierLevel = 2
            )

            Scene.MOVIE -> RoomState(
                lampOn = true,
                lampBrightness = 18,
                acOn = true,
                acTargetTemperature = 25,
                curtainMode = CurtainMode.CLOSED,
                purifierOn = true,
                purifierLevel = 1
            )

            Scene.GUESTS -> RoomState(
                lampOn = true,
                lampBrightness = 100,
                acOn = true,
                acTargetTemperature = 23,
                curtainMode = CurtainMode.OPEN,
                purifierOn = true,
                purifierLevel = 3
            )

            Scene.SLEEP -> RoomState(
                lampOn = false,
                lampBrightness = 10,
                acOn = true,
                acTargetTemperature = 26,
                curtainMode = CurtainMode.CLOSED,
                purifierOn = true,
                purifierLevel = 1
            )
        }
    }
}
