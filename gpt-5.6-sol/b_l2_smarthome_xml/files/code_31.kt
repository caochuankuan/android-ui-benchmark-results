package com.example.smarthome

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.smarthome.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var isRendering = false
    private var selectedScene = Scene.HOME

    private var state = LivingRoomState(
        lightOn = true,
        lightBrightness = 72,
        acOn = true,
        acTemperature = 25,
        curtainState = CurtainState.OPEN,
        purifierOn = true,
        purifierLevel = 2
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = ContextCompat.getColor(this, R.color.page_background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.surface)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        bindSceneActions()
        bindDeviceActions()
        render()
    }

    private fun bindSceneActions() {
        binding.sceneHome.setOnClickListener {
            applyScene(Scene.HOME)
        }

        binding.sceneMovie.setOnClickListener {
            applyScene(Scene.MOVIE)
        }

        binding.sceneGuest.setOnClickListener {
            applyScene(Scene.GUEST)
        }

        binding.sceneSleep.setOnClickListener {
            applyScene(Scene.SLEEP)
        }
    }

    private fun bindDeviceActions() {
        binding.lightSwitch.setOnCheckedChangeListener { _, checked ->
            if (isRendering) return@setOnCheckedChangeListener

            state = state.copy(lightOn = checked)
            render()
        }

        binding.brightnessSeekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (!fromUser || isRendering) return

                    val brightness = progress.coerceAtLeast(1)
                    state = state.copy(
                        lightOn = true,
                        lightBrightness = brightness
                    )
                    render()
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            }
        )

        binding.acSwitch.setOnCheckedChangeListener { _, checked ->
            if (isRendering) return@setOnCheckedChangeListener

            state = state.copy(acOn = checked)
            render()
        }

        binding.acMinusButton.setOnClickListener {
            state = state.copy(
                acOn = true,
                acTemperature = (state.acTemperature - 1).coerceAtLeast(MIN_AC_TEMPERATURE)
            )
            render()
        }

        binding.acPlusButton.setOnClickListener {
            state = state.copy(
                acOn = true,
                acTemperature = (state.acTemperature + 1).coerceAtMost(MAX_AC_TEMPERATURE)
            )
            render()
        }

        binding.curtainOpenButton.setOnClickListener {
            state = state.copy(curtainState = CurtainState.OPEN)
            render()
        }

        binding.curtainPauseButton.setOnClickListener {
            state = state.copy(curtainState = CurtainState.PAUSED)
            render()
        }

        binding.curtainCloseButton.setOnClickListener {
            state = state.copy(curtainState = CurtainState.CLOSED)
            render()
        }

        binding.purifierSwitch.setOnCheckedChangeListener { _, checked ->
            if (isRendering) return@setOnCheckedChangeListener

            state = state.copy(purifierOn = checked)
            render()
        }

        binding.purifierLevelOne.setOnClickListener {
            setPurifierLevel(1)
        }

        binding.purifierLevelTwo.setOnClickListener {
            setPurifierLevel(2)
        }

        binding.purifierLevelThree.setOnClickListener {
            setPurifierLevel(3)
        }

        binding.masterSwitch.setOnCheckedChangeListener { _, checked ->
            if (isRendering) return@setOnCheckedChangeListener

            state = if (checked) {
                state.copy(
                    lightOn = true,
                    acOn = true,
                    purifierOn = true,
                    curtainState = CurtainState.OPEN
                )
            } else {
                state.copy(
                    lightOn = false,
                    acOn = false,
                    purifierOn = false,
                    curtainState = CurtainState.CLOSED
                )
            }

            render()
        }
    }

    private fun setPurifierLevel(level: Int) {
        state = state.copy(
            purifierOn = true,
            purifierLevel = level.coerceIn(1, 3)
        )
        render()
    }

    private fun applyScene(scene: Scene) {
        selectedScene = scene

        state = when (scene) {
            Scene.HOME -> LivingRoomState(
                lightOn = true,
                lightBrightness = 72,
                acOn = true,
                acTemperature = 25,
                curtainState = CurtainState.OPEN,
                purifierOn = true,
                purifierLevel = 2
            )

            Scene.MOVIE -> LivingRoomState(
                lightOn = true,
                lightBrightness = 28,
                acOn = true,
                acTemperature = 24,
                curtainState = CurtainState.CLOSED,
                purifierOn = true,
                purifierLevel = 1
            )

            Scene.GUEST -> LivingRoomState(
                lightOn = true,
                lightBrightness = 88,
                acOn = true,
                acTemperature = 24,
                curtainState = CurtainState.OPEN,
                purifierOn = true,
                purifierLevel = 3
            )

            Scene.SLEEP -> LivingRoomState(
                lightOn = false,
                lightBrightness = 15,
                acOn = true,
                acTemperature = 26,
                curtainState = CurtainState.CLOSED,
                purifierOn = true,
                purifierLevel = 1
            )
        }

        render()
    }

    private fun render() {
        isRendering = true

        renderScenes()
        renderLight()
        renderAirConditioner()
        renderCurtain()
        renderPurifier()
        renderSummary()

        isRendering = false
    }

    private fun renderScenes() {
        renderSceneButton(binding.sceneHome, selectedScene == Scene.HOME)
        renderSceneButton(binding.sceneMovie, selectedScene == Scene.MOVIE)
        renderSceneButton(binding.sceneGuest, selectedScene == Scene.GUEST)
        renderSceneButton(binding.sceneSleep, selectedScene == Scene.SLEEP)
    }

    private fun renderSceneButton(view: TextView, selected: Boolean) {
        view.setBackgroundResource(
            if (selected) {
                R.drawable.bg_scene_selected
            } else {
                R.drawable.bg_scene_normal
            }
        )

        view.setTextColor(
            color(
                if (selected) {
                    R.color.text_on_primary
                } else {
                    R.color.text_secondary
                }
            )
        )
    }

    private fun renderLight() {
        binding.lightSwitch.isChecked = state.lightOn
        applySwitchColors(binding.lightSwitch, state.lightOn)

        binding.brightnessSeekBar.progress = state.lightBrightness
        binding.brightnessSeekBar.isEnabled = state.lightOn
        binding.brightnessSeekBar.alpha = if (state.lightOn) 1f else 0.45f

        binding.brightnessValueText.text = "亮度 ${state.lightBrightness}%"
        binding.lightStatusText.text = if (state.lightOn) {
            "已开启 · ${state.lightBrightness}%"
        } else {
            "已关闭"
        }

        renderDeviceCard(
            card = binding.lightCard,
            iconContainer = binding.lightIconContainer,
            statusView = binding.lightStatusText,
            active = state.lightOn
        )
    }

    private fun renderAirConditioner() {
        binding.acSwitch.isChecked = state.acOn
        applySwitchColors(binding.acSwitch, state.acOn)

        binding.acTemperatureText.text = "${state.acTemperature}°"
        binding.acStatusText.text = if (state.acOn) {
            "制冷 · 自动风"
        } else {
            "已关闭"
        }

        binding.acMinusButton.alpha =
            if (state.acTemperature > MIN_AC_TEMPERATURE) 1f else 0.4f
        binding.acPlusButton.alpha =
            if (state.acTemperature < MAX_AC_TEMPERATURE) 1f else 0.4f

        renderDeviceCard(
            card = binding.acCard,
            iconContainer = binding.acIconContainer,
            statusView = binding.acStatusText,
            active = state.acOn
        )
    }

    private fun renderCurtain() {
        val curtainActive = state.curtainState != CurtainState.CLOSED

        binding.curtainStatusText.text = when (state.curtainState) {
            CurtainState.OPEN -> "已打开"
            CurtainState.PAUSED -> "已暂停"
            CurtainState.CLOSED -> "已合拢"
        }

        renderSegment(
            binding.curtainOpenButton,
            state.curtainState == CurtainState.OPEN
        )
        renderSegment(
            binding.curtainPauseButton,
            state.curtainState == CurtainState.PAUSED
        )
        renderSegment(
            binding.curtainCloseButton,
            state.curtainState == CurtainState.CLOSED
        )

        renderDeviceCard(
            card = binding.curtainCard,
            iconContainer = binding.curtainIconContainer,
            statusView = binding.curtainStatusText,
            active = curtainActive
        )
    }

    private fun renderPurifier() {
        binding.purifierSwitch.isChecked = state.purifierOn
        applySwitchColors(binding.purifierSwitch, state.purifierOn)

        binding.purifierStatusText.text = if (state.purifierOn) {
            "运行中 · ${state.purifierLevel} 档"
        } else {
            "已关闭"
        }

        renderSegment(
            binding.purifierLevelOne,
            state.purifierOn && state.purifierLevel == 1
        )
        renderSegment(
            binding.purifierLevelTwo,
            state.purifierOn && state.purifierLevel == 2
        )
        renderSegment(
            binding.purifierLevelThree,
            state.purifierOn && state.purifierLevel == 3
        )

        binding.purifierLevelOne.alpha = if (state.purifierOn) 1f else 0.55f
        binding.purifierLevelTwo.alpha = if (state.purifierOn) 1f else 0.55f
        binding.purifierLevelThree.alpha = if (state.purifierOn) 1f else 0.55f

        renderDeviceCard(
            card = binding.purifierCard,
            iconContainer = binding.purifierIconContainer,
            statusView = binding.purifierStatusText,
            active = state.purifierOn
        )
    }

    private fun renderSummary() {
        val activeCount = listOf(
            state.lightOn,
            state.acOn,
            state.curtainState != CurtainState.CLOSED,
            state.purifierOn
        ).count { it }

        val allActive = activeCount == CONTROLLED_DEVICE_COUNT

        binding.activeDeviceCountText.text = if (activeCount == 0) {
            "全部已关闭"
        } else {
            "$activeCount 个运行中"
        }

        binding.masterStatusText.text = if (activeCount == 0) {
            "所有设备均已关闭"
        } else {
            "当前 $activeCount 个设备运行中"
        }

        binding.masterSwitch.isChecked = allActive
        applySwitchColors(binding.masterSwitch, allActive)
    }

    private fun renderDeviceCard(
        card: View,
        iconContainer: View,
        statusView: TextView,
        active: Boolean
    ) {
        card.setBackgroundResource(
            if (active) {
                R.drawable.bg_device_on
            } else {
                R.drawable.bg_device_off
            }
        )

        iconContainer.setBackgroundResource(
            if (active) {
                R.drawable.bg_icon_active
            } else {
                R.drawable.bg_icon_normal
            }
        )

        statusView.setTextColor(
            color(
                if (active) {
                    R.color.primary
                } else {
                    R.color.text_tertiary
                }
            )
        )
    }

    private fun renderSegment(view: TextView, selected: Boolean) {
        view.setBackgroundResource(
            if (selected) {
                R.drawable.bg_segment_selected
            } else {
                R.drawable.bg_segment_normal
            }
        )

        view.setTextColor(
            color(
                if (selected) {
                    R.color.primary_dark
                } else {
                    R.color.text_secondary
                }
            )
        )

        view.typeface = resources.getFont(
            if (selected) {
                android.R.font.serif
            } else {
                android.R.font.serif
            }
        )
    }

    private fun applySwitchColors(
        switchView: androidx.appcompat.widget.SwitchCompat,
        checked: Boolean
    ) {
        val thumbColor = if (checked) {
            color(R.color.primary)
        } else {
            color(R.color.disabled)
        }

        val trackColor = if (checked) {
            color(R.color.primary_track)
        } else {
            color(R.color.control_background)
        }

        switchView.thumbTintList = ColorStateList.valueOf(thumbColor)
        switchView.trackTintList = ColorStateList.valueOf(trackColor)
    }

    private fun color(colorRes: Int): Int {
        return ContextCompat.getColor(this, colorRes)
    }

    private data class LivingRoomState(
        val lightOn: Boolean,
        val lightBrightness: Int,
        val acOn: Boolean,
        val acTemperature: Int,
        val curtainState: CurtainState,
        val purifierOn: Boolean,
        val purifierLevel: Int
    )

    private enum class Scene {
        HOME,
        MOVIE,
        GUEST,
        SLEEP
    }

    private enum class CurtainState {
        OPEN,
        PAUSED,
        CLOSED
    }

    private companion object {
        const val MIN_AC_TEMPERATURE = 16
        const val MAX_AC_TEMPERATURE = 30
        const val CONTROLLED_DEVICE_COUNT = 4
    }
}
