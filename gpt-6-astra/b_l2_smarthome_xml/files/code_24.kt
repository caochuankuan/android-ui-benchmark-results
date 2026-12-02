package com.example.livingroom

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.SeekBar
import android.widget.Switch
import com.example.livingroom.databinding.ActivityMainBinding

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private val handler = Handler(Looper.getMainLooper())
    private var rendering = false

    private enum class Scene(val title: String, val description: String) {
        HOME("回家", "暖光亮起，清新空气迎接你"),
        MOVIE("观影", "调暗灯光，把客厅留给电影"),
        GUEST("会客", "明亮通透，让相聚更自在"),
        SLEEP("睡眠", "收起光线，进入安静时刻")
    }

    private enum class CurtainMotion {
        OPENING,
        CLOSING,
        PAUSED
    }

    private enum class Gear(val title: String, val description: String) {
        AUTO("自动", "随空气质量调节"),
        LOW("低速", "轻柔送风，持续清新"),
        HIGH("高速", "强劲净化，快速换新"),
        SLEEP("睡眠", "低噪运行，安心休息")
    }

    private data class Environment(
        val temperature: Int = 24,
        val humidity: Int = 52,
        val airQuality: String = "优",
        val onlineDevices: Int = 4
    )

    private data class DeviceState(
        var lightOn: Boolean = true,
        var brightness: Int = 75,
        var acOn: Boolean = true,
        var targetTemperature: Int = 24,
        var curtainPosition: Int = 65,
        var curtainTarget: Int = 65,
        var curtainMotion: CurtainMotion = CurtainMotion.PAUSED,
        var purifierOn: Boolean = true,
        var gear: Gear = Gear.AUTO,
        var scene: Scene? = Scene.HOME
    )

    private data class Preset(
        val lightOn: Boolean,
        val brightness: Int,
        val acOn: Boolean,
        val temperature: Int,
        val curtainPosition: Int,
        val purifierOn: Boolean,
        val gear: Gear
    )

    private val environment = Environment()
    private val state = DeviceState()

    private val presets = mapOf(
        Scene.HOME to Preset(
            lightOn = true,
            brightness = 75,
            acOn = true,
            temperature = 24,
            curtainPosition = 65,
            purifierOn = true,
            gear = Gear.AUTO
        ),
        Scene.MOVIE to Preset(
            lightOn = true,
            brightness = 15,
            acOn = true,
            temperature = 24,
            curtainPosition = 0,
            purifierOn = true,
            gear = Gear.LOW
        ),
        Scene.GUEST to Preset(
            lightOn = true,
            brightness = 100,
            acOn = true,
            temperature = 23,
            curtainPosition = 100,
            purifierOn = true,
            gear = Gear.HIGH
        ),
        Scene.SLEEP to Preset(
            lightOn = false,
            brightness = 10,
            acOn = true,
            temperature = 26,
            curtainPosition = 0,
            purifierOn = true,
            gear = Gear.SLEEP
        )
    )

    private lateinit var sceneButtons: Map<Scene, Button>

    private val curtainTick = object : Runnable {
        override fun run() {
            if (state.curtainMotion != CurtainMotion.PAUSED) {
                val difference = state.curtainTarget - state.curtainPosition

                state.curtainPosition += difference.coerceIn(-5, 5)

                if (state.curtainPosition == state.curtainTarget) {
                    state.curtainMotion = CurtainMotion.PAUSED
                }

                render()
            }

            handler.postDelayed(this, 300L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sceneButtons = mapOf(
            Scene.HOME to binding.sceneHome,
            Scene.MOVIE to binding.sceneMovie,
            Scene.GUEST to binding.sceneGuest,
            Scene.SLEEP to binding.sceneSleep
        )

        savedInstanceState?.let(::restoreState)

        bindListeners()
        render()
    }

    override fun onStart() {
        super.onStart()
        handler.removeCallbacks(curtainTick)
        handler.postDelayed(curtainTick, 300L)
    }

    override fun onStop() {
        handler.removeCallbacks(curtainTick)
        super.onStop()
    }

    override fun onDestroy() {
        handler.removeCallbacks(curtainTick)
        super.onDestroy()
    }

    private fun bindListeners() {
        sceneButtons.forEach { (scene, button) ->
            button.setOnClickListener {
                applyScene(scene)
            }
        }

        binding.cardLight.switchPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                manualChange {
                    state.lightOn = checked
                    if (checked && state.brightness == 0) {
                        state.brightness = 75
                    }
                }
            }
        }

        binding.cardLight.seekBrightness.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser && !rendering) {
                        manualChange {
                            state.brightness = progress
                            state.lightOn = progress > 0
                        }
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            }
        )

        binding.cardAc.switchPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                manualChange {
                    state.acOn = checked
                }
            }
        }

        binding.cardAc.btnMinus.setOnClickListener {
            if (state.acOn) {
                manualChange {
                    state.targetTemperature =
                        (state.targetTemperature - 1).coerceIn(16, 30)
                }
            }
        }

        binding.cardAc.btnPlus.setOnClickListener {
            if (state.acOn) {
                manualChange {
                    state.targetTemperature =
                        (state.targetTemperature + 1).coerceIn(16, 30)
                }
            }
        }

        binding.cardCurtain.btnOpen.setOnClickListener {
            manualChange {
                moveCurtainTo(100)
            }
        }

        binding.cardCurtain.btnClose.setOnClickListener {
            manualChange {
                moveCurtainTo(0)
            }
        }

        binding.cardCurtain.btnPause.setOnClickListener {
            manualChange {
                state.curtainTarget = state.curtainPosition
                state.curtainMotion = CurtainMotion.PAUSED
            }
        }

        binding.cardPurifier.switchPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                manualChange {
                    state.purifierOn = checked
                }
            }
        }

        binding.cardPurifier.btnGear.setOnClickListener {
            if (state.purifierOn) {
                manualChange {
                    val gears = Gear.values()
                    state.gear = gears[(state.gear.ordinal + 1) % gears.size]
                }
            }
        }

        binding.btnMaster.setOnClickListener {
            val shouldTurnOff = hasActiveDevice()

            manualChange {
                if (shouldTurnOff) {
                    state.lightOn = false
                    state.acOn = false
                    state.purifierOn = false
                    state.curtainTarget = state.curtainPosition
                    state.curtainMotion = CurtainMotion.PAUSED
                } else {
                    state.lightOn = true
                    if (state.brightness == 0) {
                        state.brightness = 75
                    }
                    state.acOn = true
                    state.purifierOn = true
                    moveCurtainTo(100)
                }
            }

            binding.root.announceForAccessibility(
                if (shouldTurnOff) {
                    "灯光、空调和净化器已关闭，窗帘已停止"
                } else {
                    "灯光、空调和净化器已开启，窗帘正在打开"
                }
            )
        }
    }

    private fun manualChange(change: () -> Unit) {
        change()
        state.scene = null
        render()
    }

    private fun applyScene(scene: Scene) {
        val preset = presets.getValue(scene)

        state.scene = scene
        state.lightOn = preset.lightOn
        state.brightness = preset.brightness
        state.acOn = preset.acOn
        state.targetTemperature = preset.temperature
        state.purifierOn = preset.purifierOn
        state.gear = preset.gear

        moveCurtainTo(preset.curtainPosition)
        render()
    }

    private fun moveCurtainTo(position: Int) {
        state.curtainTarget = position.coerceIn(0, 100)
        state.curtainMotion = when {
            state.curtainTarget > state.curtainPosition -> CurtainMotion.OPENING
            state.curtainTarget < state.curtainPosition -> CurtainMotion.CLOSING
            else -> CurtainMotion.PAUSED
        }
    }

    private fun hasActiveDevice(): Boolean {
        return state.lightOn ||
            state.acOn ||
            state.purifierOn ||
            state.curtainMotion != CurtainMotion.PAUSED
    }

    private fun renderPower(view: Switch, isOn: Boolean) {
        view.isChecked = isOn
        view.text = if (isOn) "已开启" else "已关闭"
    }

    private fun render() {
        rendering = true

        try {
            binding.tvOnline.text =
                "舒适环境 · ${environment.onlineDevices} 台设备在线"
            binding.tvTemperature.text = "${environment.temperature}°C"
            binding.tvHumidity.text = "${environment.humidity}%"
            binding.tvAirQuality.text = "PM2.5 ${environment.airQuality}"

            sceneButtons.forEach { (scene, button) ->
                button.isSelected = state.scene == scene
                button.contentDescription =
                    "${scene.title}场景，${if (button.isSelected) "已选中" else "未选中"}"
            }

            binding.tvSceneDescription.text = state.scene?.let {
                "${it.title} · ${it.description}"
            } ?: "自定义 · 舒适，由你决定"

            with(binding.cardLight) {
                renderPower(switchPower, state.lightOn)

                tvBrightness.text =
                    if (state.lightOn) "${state.brightness}%" else "0%"

                seekBrightness.progress = state.brightness
                seekBrightness.contentDescription =
                    "主灯亮度，预设${state.brightness}%，滑动可开启灯光"

                tvBrightness.alpha = if (state.lightOn) 1f else 0.45f
            }

            with(binding.cardAc) {
                renderPower(switchPower, state.acOn)
                tvTarget.text = "${state.targetTemperature}°C"
                tvTarget.alpha = if (state.acOn) 1f else 0.45f

                btnMinus.isEnabled =
                    state.acOn && state.targetTemperature > 16
                btnPlus.isEnabled =
                    state.acOn && state.targetTemperature < 30
            }

            with(binding.cardCurtain) {
                tvPosition.text = "开启 ${state.curtainPosition}%"
                tvPosition.textSize = 22f
                progressPosition.progress = state.curtainPosition

                tvStatus.text = when (state.curtainMotion) {
                    CurtainMotion.OPENING -> "正在打开 · 目标 ${state.curtainTarget}%"
                    CurtainMotion.CLOSING -> "正在关闭 · 目标 ${state.curtainTarget}%"
                    CurtainMotion.PAUSED -> when (state.curtainPosition) {
                        0 -> "已完全关闭"
                        100 -> "已完全打开"
                        else -> "已暂停"
                    }
                }

                btnOpen.isSelected =
                    state.curtainMotion == CurtainMotion.OPENING ||
                    (
                        state.curtainMotion == CurtainMotion.PAUSED &&
                            state.curtainPosition == 100
                        )

                btnClose.isSelected =
                    state.curtainMotion == CurtainMotion.CLOSING ||
                    (
                        state.curtainMotion == CurtainMotion.PAUSED &&
                            state.curtainPosition == 0
                        )

                btnPause.isSelected =
                    state.curtainMotion == CurtainMotion.PAUSED &&
                    state.curtainPosition in 1..99
            }

            with(binding.cardPurifier) {
                renderPower(switchPower, state.purifierOn)
                tvGear.text = state.gear.title
                tvGear.alpha = if (state.purifierOn) 1f else 0.45f
                tvGearDescription.text =
                    if (state.purifierOn) state.gear.description else "已待机 · 保留当前档位"
                btnGear.isEnabled = state.purifierOn
                btnGear.contentDescription =
                    "当前${state.gear.title}档，点击切换下一档"
            }

            val poweredCount = listOf(
                state.lightOn,
                state.acOn,
                state.purifierOn
            ).count { it }

            val curtainSummary =
                if (state.curtainMotion == CurtainMotion.PAUSED) {
                    "窗帘已停止"
                } else {
                    "窗帘运行中"
                }

            binding.tvGlobalStatus.text =
                "$poweredCount 台开启 · $curtainSummary"

            binding.btnMaster.isSelected = true
            binding.btnMaster.text =
                if (hasActiveDevice()) "一键关闭" else "一键开启"

            binding.btnMaster.contentDescription =
                if (hasActiveDevice()) {
                    "关闭灯光、空调和净化器，并停止窗帘"
                } else {
                    "开启灯光、空调和净化器，并打开窗帘"
                }
        } finally {
            rendering = false
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("lightOn", state.lightOn)
        outState.putInt("brightness", state.brightness)
        outState.putBoolean("acOn", state.acOn)
        outState.putInt("targetTemperature", state.targetTemperature)
        outState.putInt("curtainPosition", state.curtainPosition)
        outState.putInt("curtainTarget", state.curtainTarget)
        outState.putString("curtainMotion", state.curtainMotion.name)
        outState.putBoolean("purifierOn", state.purifierOn)
        outState.putString("gear", state.gear.name)
        outState.putString("scene", state.scene?.name)
        super.onSaveInstanceState(outState)
    }

    private fun restoreState(savedState: Bundle) {
        state.lightOn = savedState.getBoolean("lightOn", true)
        state.brightness = savedState.getInt("brightness", 75).coerceIn(0, 100)
        state.acOn = savedState.getBoolean("acOn", true)
        state.targetTemperature =
            savedState.getInt("targetTemperature", 24).coerceIn(16, 30)

        state.curtainPosition =
            savedState.getInt("curtainPosition", 65).coerceIn(0, 100)
        state.curtainTarget =
            savedState.getInt("curtainTarget", 65).coerceIn(0, 100)

        state.curtainMotion = CurtainMotion.values().firstOrNull {
            it.name == savedState.getString("curtainMotion")
        } ?: CurtainMotion.PAUSED

        state.purifierOn = savedState.getBoolean("purifierOn", true)

        state.gear = Gear.values().firstOrNull {
            it.name == savedState.getString("gear")
        } ?: Gear.AUTO

        state.scene = Scene.values().firstOrNull {
            it.name == savedState.getString("scene")
        }
    }
}
