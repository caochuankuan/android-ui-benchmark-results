package com.example.livingroom

import android.app.Activity
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.SeekBar
import com.example.livingroom.databinding.ActivityMainBinding

class MainActivity : Activity() {

    private data class Environment(
        val temperature: Int,
        val humidity: Int,
        val airQuality: String,
        val onlineDevices: Int
    )

    private enum class Curtain(val label: String) {
        OPEN("已打开"), CLOSED("已合上"), PAUSED("已暂停")
    }

    private enum class Fan(val label: String) {
        AUTO("自动"), LOW("低"), MEDIUM("中"), HIGH("高");

        fun next(): Fan = entries[(ordinal + 1) % entries.size]
    }

    private data class Devices(
        val lightOn: Boolean,
        val brightness: Int,
        val acOn: Boolean,
        val targetTemp: Int,
        val curtain: Curtain,
        val purifierOn: Boolean,
        val fan: Fan
    ) {
        // 暂停的窗帘也纳入全关操作，确保全关后窗帘一定合上。
        val needsShutdown: Boolean
            get() = lightOn || acOn || purifierOn || curtain != Curtain.CLOSED
    }

    private enum class Scene(val preset: Devices) {
        HOME(Devices(true, 72, true, 24, Curtain.OPEN, true, Fan.AUTO)),
        MOVIE(Devices(true, 18, true, 24, Curtain.CLOSED, false, Fan.AUTO)),
        GUEST(Devices(true, 95, true, 23, Curtain.OPEN, true, Fan.MEDIUM)),
        SLEEP(Devices(false, 12, true, 26, Curtain.CLOSED, true, Fan.LOW))
    }

    private lateinit var binding: ActivityMainBinding
    private val environment = Environment(24, 52, "优", 4)
    private var selectedScene: Scene? = Scene.HOME
    private var devices = Scene.HOME.preset
    private var rendering = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setDecorFitsSystemWindows(false)
        window.insetsController?.setSystemBarsAppearance(
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        binding.root.setOnApplyWindowInsetsListener { view, insets ->
            val safe = insets.getInsets(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
            )
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        setContentView(binding.root)
        binding.root.requestApplyInsets()

        if (savedInstanceState != null) {
            devices = with(savedInstanceState) {
                Devices(
                    getBoolean("lightOn"),
                    getInt("brightness").coerceIn(1, 100),
                    getBoolean("acOn"),
                    getInt("targetTemp").coerceIn(MIN_TEMP, MAX_TEMP),
                    Curtain.entries.getOrElse(getInt("curtain")) { Curtain.CLOSED },
                    getBoolean("purifierOn"),
                    Fan.entries.getOrElse(getInt("fan")) { Fan.AUTO }
                )
            }
            selectedScene = Scene.entries.getOrNull(savedInstanceState.getInt("scene", -1))
        }

        renderEnvironment()
        bindControls()
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        with(outState) {
            putBoolean("lightOn", devices.lightOn)
            putInt("brightness", devices.brightness)
            putBoolean("acOn", devices.acOn)
            putInt("targetTemp", devices.targetTemp)
            putInt("curtain", devices.curtain.ordinal)
            putBoolean("purifierOn", devices.purifierOn)
            putInt("fan", devices.fan.ordinal)
            putInt("scene", selectedScene?.ordinal ?: -1)
        }
        super.onSaveInstanceState(outState)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        // 系统还会恢复控件自身的值，阻止它们反向覆盖已恢复的设备状态。
        rendering = true
        try {
            super.onRestoreInstanceState(savedInstanceState)
        } finally {
            rendering = false
        }
        render()
    }

    private fun renderEnvironment() = with(binding) {
        temperature.text = "${environment.temperature}°C"
        temperature.contentDescription = "室内温度 ${environment.temperature} 摄氏度"
        humidity.text = "相对湿度\n${environment.humidity}%"
        airQuality.text = "空气质量\nPM2.5 ${environment.airQuality}"
        onlineCount.text = "在线设备\n${environment.onlineDevices} 台"
    }

    private fun sceneButtons() = with(binding) {
        listOf(
            Scene.HOME to sceneHome,
            Scene.MOVIE to sceneMovie,
            Scene.GUEST to sceneGuest,
            Scene.SLEEP to sceneSleep
        )
    }

    private fun bindControls() = with(binding) {
        sceneButtons().forEach { (scene, button) ->
            button.setOnClickListener {
                selectedScene = scene
                devices = scene.preset
                render()
            }
        }

        lightPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) updateDevices(devices.copy(lightOn = checked))
        }
        acPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) updateDevices(devices.copy(acOn = checked))
        }
        purifierPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) updateDevices(devices.copy(purifierOn = checked))
        }

        brightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(view: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser && !rendering && devices.lightOn) {
                    updateDevices(devices.copy(brightness = progress))
                }
            }

            override fun onStartTrackingTouch(view: SeekBar) = Unit
            override fun onStopTrackingTouch(view: SeekBar) = Unit
        })

        acMinus.setOnClickListener { adjustTemperature(-1) }
        acPlus.setOnClickListener { adjustTemperature(1) }

        curtainOpen.setOnClickListener { updateDevices(devices.copy(curtain = Curtain.OPEN)) }
        curtainClose.setOnClickListener { updateDevices(devices.copy(curtain = Curtain.CLOSED)) }
        curtainPause.setOnClickListener { updateDevices(devices.copy(curtain = Curtain.PAUSED)) }

        purifierMode.setOnClickListener {
            updateDevices(devices.copy(fan = devices.fan.next()))
        }

        globalPower.setOnClickListener {
            val turnOn = !devices.needsShutdown
            updateDevices(
                devices.copy(
                    lightOn = turnOn,
                    acOn = turnOn,
                    curtain = if (turnOn) Curtain.OPEN else Curtain.CLOSED,
                    purifierOn = turnOn
                )
            )
        }
    }

    private fun adjustTemperature(delta: Int) {
        if (!devices.acOn) return
        val target = (devices.targetTemp + delta).coerceIn(MIN_TEMP, MAX_TEMP)
        updateDevices(devices.copy(targetTemp = target))
    }

    private fun updateDevices(next: Devices) {
        if (next == devices) return
        devices = next
        selectedScene = null
        render()
    }

    private fun render() = with(binding) {
        rendering = true
        try {
            sceneButtons().forEach { (scene, button) ->
                button.isSelected = selectedScene == scene
            }

            lightPower.isChecked = devices.lightOn
            brightness.isEnabled = devices.lightOn
            if (brightness.progress != devices.brightness) brightness.progress = devices.brightness
            brightnessValue.text = "亮度 ${devices.brightness}%"

            acPower.isChecked = devices.acOn
            acTarget.text = "目标 ${devices.targetTemp}°C"
            acMinus.isEnabled = devices.acOn && devices.targetTemp > MIN_TEMP
            acPlus.isEnabled = devices.acOn && devices.targetTemp < MAX_TEMP

            curtainState.text = devices.curtain.label
            curtainOpen.isSelected = devices.curtain == Curtain.OPEN
            curtainClose.isSelected = devices.curtain == Curtain.CLOSED
            curtainPause.isSelected = devices.curtain == Curtain.PAUSED

            purifierPower.isChecked = devices.purifierOn
            purifierMode.isEnabled = devices.purifierOn
            purifierLevel.text = if (devices.purifierOn) {
                "当前档位：${devices.fan.label}"
            } else {
                "预设档位：${devices.fan.label}"
            }

            globalPower.text = if (devices.needsShutdown) "一键关闭" else "一键开启"
        } finally {
            rendering = false
        }
    }

    private companion object {
        const val MIN_TEMP = 16
        const val MAX_TEMP = 30
    }
}
