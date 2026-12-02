package com.example.smarthome

import android.app.Activity
import android.os.Bundle
import android.widget.SeekBar
import android.widget.TextView
import com.example.smarthome.databinding.ActivityMainBinding

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private enum class Scene { HOME, MOVIE, GUEST, SLEEP }
    private enum class Curtain { OPEN, CLOSED, PAUSED }

    private data class DeviceState(
        var lightOn: Boolean,
        var brightness: Int,
        var acOn: Boolean,
        var targetTemperature: Int,
        var curtain: Curtain,
        var purifierOn: Boolean,
        var fanLevel: Int
    )

    private val sceneStates = mutableMapOf(
        Scene.HOME to DeviceState(true, 75, true, 25, Curtain.OPEN, true, 1),
        Scene.MOVIE to DeviceState(true, 25, true, 24, Curtain.CLOSED, true, 1),
        Scene.GUEST to DeviceState(true, 100, true, 24, Curtain.OPEN, true, 2),
        Scene.SLEEP to DeviceState(false, 10, true, 26, Curtain.CLOSED, true, 1)
    )

    private var selectedScene = Scene.HOME
    private var rendering = false

    private val state: DeviceState
        get() = requireNotNull(sceneStates[selectedScene])

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.statusBarColor = getColor(R.color.page_background)
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        binding.onlineCount.text = "4 台设备在线"

        binding.sceneHome.setOnClickListener { selectScene(Scene.HOME) }
        binding.sceneMovie.setOnClickListener { selectScene(Scene.MOVIE) }
        binding.sceneGuest.setOnClickListener { selectScene(Scene.GUEST) }
        binding.sceneSleep.setOnClickListener { selectScene(Scene.SLEEP) }

        binding.lightSwitch.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                state.lightOn = checked
                render()
            }
        }

        binding.brightnessSeekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser && !rendering) {
                        state.brightness = progress
                        render()
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
            }
        )

        binding.acSwitch.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                state.acOn = checked
                render()
            }
        }
        binding.acMinus.setOnClickListener {
            if (state.acOn) {
                state.targetTemperature = (state.targetTemperature - 1).coerceAtLeast(16)
                render()
            }
        }
        binding.acPlus.setOnClickListener {
            if (state.acOn) {
                state.targetTemperature = (state.targetTemperature + 1).coerceAtMost(30)
                render()
            }
        }

        binding.curtainOpen.setOnClickListener { setCurtain(Curtain.OPEN) }
        binding.curtainClose.setOnClickListener { setCurtain(Curtain.CLOSED) }
        binding.curtainPause.setOnClickListener { setCurtain(Curtain.PAUSED) }

        binding.purifierSwitch.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                state.purifierOn = checked
                render()
            }
        }
        binding.fanLow.setOnClickListener { setFanLevel(1) }
        binding.fanMedium.setOnClickListener { setFanLevel(2) }
        binding.fanHigh.setOnClickListener { setFanLevel(3) }

        binding.globalToggle.setOnClickListener {
            val turnOn = !hasActiveDevices()
            state.lightOn = turnOn
            state.acOn = turnOn
            state.purifierOn = turnOn
            state.curtain = if (turnOn) Curtain.OPEN else Curtain.CLOSED
            render()
        }

        render()
    }

    private fun selectScene(scene: Scene) {
        selectedScene = scene
        render()
    }

    private fun setCurtain(curtain: Curtain) {
        state.curtain = curtain
        render()
    }

    private fun setFanLevel(level: Int) {
        if (state.purifierOn) {
            state.fanLevel = level
            render()
        }
    }

    private fun hasActiveDevices(): Boolean =
        state.lightOn || state.acOn || state.purifierOn || state.curtain != Curtain.CLOSED

    private fun render() {
        rendering = true
        val current = state

        setSelected(binding.sceneHome, selectedScene == Scene.HOME)
        setSelected(binding.sceneMovie, selectedScene == Scene.MOVIE)
        setSelected(binding.sceneGuest, selectedScene == Scene.GUEST)
        setSelected(binding.sceneSleep, selectedScene == Scene.SLEEP)

        binding.lightSwitch.isChecked = current.lightOn
        binding.lightSwitch.text = if (current.lightOn) "已开启" else "已关闭"
        binding.brightnessValue.text = "亮度 ${current.brightness}%"
        binding.brightnessSeekBar.progress = current.brightness
        binding.brightnessSeekBar.isEnabled = current.lightOn

        binding.acSwitch.isChecked = current.acOn
        binding.acSwitch.text = if (current.acOn) "已开启" else "已关闭"
        binding.acTemperature.text = "${current.targetTemperature}°C"
        binding.acMinus.isEnabled = current.acOn && current.targetTemperature > 16
        binding.acPlus.isEnabled = current.acOn && current.targetTemperature < 30
        binding.acMinus.alpha = if (binding.acMinus.isEnabled) 1f else 0.4f
        binding.acPlus.alpha = if (binding.acPlus.isEnabled) 1f else 0.4f

        binding.curtainStatus.text = when (current.curtain) {
            Curtain.OPEN -> "已打开"
            Curtain.CLOSED -> "已合上"
            Curtain.PAUSED -> "已暂停"
        }
        setSelected(binding.curtainOpen, current.curtain == Curtain.OPEN)
        setSelected(binding.curtainClose, current.curtain == Curtain.CLOSED)
        setSelected(binding.curtainPause, current.curtain == Curtain.PAUSED)

        binding.purifierSwitch.isChecked = current.purifierOn
        binding.purifierSwitch.text = if (current.purifierOn) "已开启" else "已关闭"
        setSelected(binding.fanLow, current.fanLevel == 1)
        setSelected(binding.fanMedium, current.fanLevel == 2)
        setSelected(binding.fanHigh, current.fanLevel == 3)
        listOf(binding.fanLow, binding.fanMedium, binding.fanHigh).forEach {
            it.isEnabled = current.purifierOn
            it.alpha = if (current.purifierOn) 1f else 0.4f
        }

        val active = hasActiveDevices()
        binding.globalStatus.text = if (active) "设备运行中" else "设备均已关闭"
        binding.globalToggle.text = if (active) "一键关闭" else "一键开启"

        rendering = false
    }

    private fun setSelected(view: TextView, selected: Boolean) {
        view.setBackgroundResource(
            if (selected) R.drawable.bg_control_selected else R.drawable.bg_control_idle
        )
        view.setTextColor(
            getColor(if (selected) R.color.white else R.color.ink)
        )
    }
}
