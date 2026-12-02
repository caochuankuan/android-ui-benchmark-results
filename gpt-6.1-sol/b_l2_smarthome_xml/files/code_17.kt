package com.example.smarthome

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.smarthome.databinding.ActivityMainBinding
import com.example.smarthome.databinding.ItemDeviceAcBinding
import com.example.smarthome.databinding.ItemDeviceCurtainBinding
import com.example.smarthome.databinding.ItemDeviceLightBinding
import com.example.smarthome.databinding.ItemDevicePurifierBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var light: ItemDeviceLightBinding
    private lateinit var ac: ItemDeviceAcBinding
    private lateinit var curtain: ItemDeviceCurtainBinding
    private lateinit var purifier: ItemDevicePurifierBinding

    private data class DeviceState(
        var lightOn: Boolean = true,
        var brightness: Int = 80,
        var acOn: Boolean = true,
        var targetTemperature: Int = 22,
        var curtainPosition: Int = 50,
        var purifierOn: Boolean = true,
        var purifierLevel: Int = 1
    )

    private data class ScenePreset(
        val name: String,
        val lightOn: Boolean,
        val brightness: Int,
        val acOn: Boolean,
        val targetTemperature: Int,
        val curtainPosition: Int,
        val purifierOn: Boolean,
        val purifierLevel: Int
    )

    private val state = DeviceState()
    private var selectedScene = "回家"
    private var updatingControls = false

    private val scenes = mapOf(
        "回家" to ScenePreset("回家", true, 80, true, 22, 50, true, 1),
        "观影" to ScenePreset("观影", true, 20, true, 23, 100, false, 0),
        "会客" to ScenePreset("会客", true, 100, true, 22, 25, true, 1),
        "睡眠" to ScenePreset("睡眠", false, 0, true, 24, 100, true, 0)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        light = ItemDeviceLightBinding.bind(binding.lightCard.root)
        ac = ItemDeviceAcBinding.bind(binding.acCard.root)
        curtain = ItemDeviceCurtainBinding.bind(binding.curtainCard.root)
        purifier = ItemDevicePurifierBinding.bind(binding.purifierCard.root)

        bindDeviceControls()
        bindScenes()
        renderState()
    }

    private fun bindDeviceControls() {
        light.lightSwitch.setOnCheckedChangeListener { _, checked ->
            if (!updatingControls) {
                state.lightOn = checked
                refreshSummary()
            }
        }
        light.lightSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser && !updatingControls) {
                state.brightness = value.toInt()
                state.lightOn = state.brightness > 0
                renderState()
            }
        }

        ac.acSwitch.setOnCheckedChangeListener { _, checked ->
            if (!updatingControls) {
                state.acOn = checked
                refreshSummary()
            }
        }
        ac.acMinus.setOnClickListener {
            state.targetTemperature = (state.targetTemperature - 1).coerceAtLeast(16)
            renderState()
        }
        ac.acPlus.setOnClickListener {
            state.targetTemperature = (state.targetTemperature + 1).coerceAtMost(30)
            renderState()
        }

        curtain.curtainOpen.setOnClickListener {
            state.curtainPosition = 100
            renderState()
        }
        curtain.curtainPause.setOnClickListener {
            renderState()
        }
        curtain.curtainClose.setOnClickListener {
            state.curtainPosition = 0
            renderState()
        }

        purifier.purifierSwitch.setOnCheckedChangeListener { _, checked ->
            if (!updatingControls) {
                state.purifierOn = checked
                refreshSummary()
            }
        }
        purifier.purifierModes.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked && !updatingControls) {
                state.purifierLevel = when (checkedId) {
                    R.id.purifierLow -> 0
                    R.id.purifierMedium -> 1
                    R.id.purifierHigh -> 2
                    else -> state.purifierLevel
                }
            }
        }

        binding.allOffButton.setOnClickListener {
            state.lightOn = false
            state.brightness = 0
            state.acOn = false
            state.curtainPosition = 0
            state.purifierOn = false
            selectedScene = ""
            renderState()
        }
    }

    private fun bindScenes() {
        val sceneButtons = mapOf(
            "回家" to binding.sceneHome,
            "观影" to binding.sceneMovie,
            "会客" to binding.sceneGuest,
            "睡眠" to binding.sceneSleep
        )

        sceneButtons.forEach { (name, view) ->
            view.setOnClickListener {
                val preset = scenes.getValue(name)
                selectedScene = name
                state.lightOn = preset.lightOn
                state.brightness = preset.brightness
                state.acOn = preset.acOn
                state.targetTemperature = preset.targetTemperature
                state.curtainPosition = preset.curtainPosition
                state.purifierOn = preset.purifierOn
                state.purifierLevel = preset.purifierLevel
                renderState()
            }
        }
    }

    private fun renderState() {
        updatingControls = true

        light.lightSwitch.isChecked = state.lightOn
        light.lightSlider.value = state.brightness.toFloat()
        light.lightSlider.isEnabled = state.lightOn
        light.lightValue.text = if (state.lightOn) {
            "亮度 ${state.brightness}%"
        } else {
            "灯光已关闭"
        }

        ac.acSwitch.isChecked = state.acOn
        ac.acTemperature.text = "${state.targetTemperature}°"
        ac.acTemperature.alpha = if (state.acOn) 1f else 0.45f
        ac.acMinus.isEnabled = state.acOn
        ac.acPlus.isEnabled = state.acOn

        curtain.curtainPosition.text = "当前位置 ${state.curtainPosition}%"
        curtain.curtainStatus.text = when (state.curtainPosition) {
            0 -> "已合上"
            100 -> "已打开"
            else -> "已暂停"
        }

        purifier.purifierSwitch.isChecked = state.purifierOn
        purifier.purifierModes.check(
            when (state.purifierLevel) {
                0 -> R.id.purifierLow
                1 -> R.id.purifierMedium
                else -> R.id.purifierHigh
            }
        )
        purifier.purifierModes.isEnabled = state.purifierOn

        renderScenes()
        refreshSummary()
        updatingControls = false
    }

    private fun renderScenes() {
        val buttons = listOf(
            "回家" to binding.sceneHome,
            "观影" to binding.sceneMovie,
            "会客" to binding.sceneGuest,
            "睡眠" to binding.sceneSleep
        )
        buttons.forEach { (name, button) ->
            val isSelected = selectedScene == name
            button.setBackgroundResource(
                if (isSelected) R.drawable.bg_scene_selected else R.drawable.bg_scene_idle
            )
            button.setTextColor(
                ContextCompat.getColor(
                    this,
                    if (isSelected) R.color.accent else R.color.text_secondary
                )
            )
        }
    }

    private fun refreshSummary() {
        val onlineCount = listOf(state.lightOn, state.acOn, state.purifierOn).count { it }
        binding.onlineBadge.text = "● $onlineCount 台在线"
        binding.globalStatus.text = "$onlineCount 台设备运行中"
        binding.allOffButton.text = if (onlineCount == 0 && state.curtainPosition == 0) {
            "全部关闭"
        } else {
            "全部关闭"
        }
    }
}
