package com.example.livingroom

import android.os.Bundle
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.example.livingroom.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    /** 场景枚举 */
    enum class Scene { HOME, MOVIE, GUEST, SLEEP }

    /** 窗帘三态 */
    enum class CurtainState(val label: String) {
        OPEN("已打开"), CLOSED("已关闭"), PAUSED("已暂停")
    }

    /** 净化器档位 */
    enum class PurifierSpeed(val label: String) { LOW("低"), MID("中"), HIGH("高") }

    // —— 设备状态（Mock）——
    private var lightOn = true
    private var lightBrightness = 80

    private var acOn = true
    private var acTargetTemp = 26

    private var curtainState = CurtainState.OPEN

    private var purifierOn = false
    private var purifierSpeed = PurifierSpeed.MID

    private var allOff = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupOverview()
        setupScenes()
        setupLight()
        setupAc()
        setupCurtain()
        setupPurifier()
        setupMasterSwitch()

        applyScene(Scene.HOME)
    }

    private fun setupOverview() {
        binding.tvTemperature.text = "24°C"
        binding.tvHumidity.text = "52%"
        binding.tvAirQuality.text = "优"
        binding.tvOnlineCount.text = "6 台"
    }

    private fun setupScenes() {
        binding.btnSceneHome.setOnClickListener { applyScene(Scene.HOME) }
        binding.btnSceneMovie.setOnClickListener { applyScene(Scene.MOVIE) }
        binding.btnSceneGuest.setOnClickListener { applyScene(Scene.GUEST) }
        binding.btnSceneSleep.setOnClickListener { applyScene(Scene.SLEEP) }
    }

    /** 场景联动：更新 Mock 状态并刷新 UI */
    private fun applyScene(scene: Scene) {
        allOff = false
        binding.btnMasterSwitch.text = "⏻ 全部关闭"

        when (scene) {
            Scene.HOME -> {
                lightOn = true; lightBrightness = 80
                acOn = true; acTargetTemp = 26
                curtainState = CurtainState.OPEN
                purifierOn = true; purifierSpeed = PurifierSpeed.MID
            }
            Scene.MOVIE -> {
                lightOn = true; lightBrightness = 20
                acOn = true; acTargetTemp = 25
                curtainState = CurtainState.CLOSED
                purifierOn = false
            }
            Scene.GUEST -> {
                lightOn = true; lightBrightness = 100
                acOn = true; acTargetTemp = 24
                curtainState = CurtainState.OPEN
                purifierOn = true; purifierSpeed = PurifierSpeed.HIGH
            }
            Scene.SLEEP -> {
                lightOn = false; lightBrightness = 0
                acOn = true; acTargetTemp = 27
                curtainState = CurtainState.CLOSED
                purifierOn = true; purifierSpeed = PurifierSpeed.LOW
            }
        }

        // 高亮选中 chip
        listOf(
            binding.btnSceneHome to (scene == Scene.HOME),
            binding.btnSceneMovie to (scene == Scene.MOVIE),
            binding.btnSceneGuest to (scene == Scene.GUEST),
            binding.btnSceneSleep to (scene == Scene.SLEEP),
        ).forEach { (view, selected) ->
            view.isSelected = selected
            view.setTextColor(
                getColor(if (selected) R.color.bg_page else R.color.text_secondary)
            )
        }

        refreshAll()
    }

    private fun setupLight() {
        binding.swLight.setOnCheckedChangeListener { _, checked ->
            lightOn = checked
            if (!checked) lightBrightness = 0
            refreshLight()
        }
        binding.seekLight.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    lightBrightness = progress
                    lightOn = progress > 0
                    refreshLight()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupAc() {
        binding.swAc.setOnCheckedChangeListener { _, checked ->
            acOn = checked
            refreshAc()
        }
        binding.btnAcMinus.setOnClickListener {
            if (acTargetTemp > 16) { acTargetTemp--; refreshAc() }
        }
        binding.btnAcPlus.setOnClickListener {
            if (acTargetTemp < 32) { acTargetTemp++; refreshAc() }
        }
    }

    private fun setupCurtain() {
        binding.btnCurtainOpen.setOnClickListener { setCurtain(CurtainState.OPEN) }
        binding.btnCurtainClose.setOnClickListener { setCurtain(CurtainState.CLOSED) }
        binding.btnCurtainPause.setOnClickListener { setCurtain(CurtainState.PAUSED) }
    }

    private fun setupPurifier() {
        binding.swPurifier.setOnCheckedChangeListener { _, checked ->
            purifierOn = checked
            refreshPurifier()
        }
        binding.btnPurifierLow.setOnClickListener { setPurifierSpeed(PurifierSpeed.LOW) }
        binding.btnPurifierMid.setOnClickListener { setPurifierSpeed(PurifierSpeed.MID) }
        binding.btnPurifierHigh.setOnClickListener { setPurifierSpeed(PurifierSpeed.HIGH) }
    }

    private fun setupMasterSwitch() {
        binding.btnMasterSwitch.setOnClickListener {
            allOff = !allOff
            if (allOff) {
                lightOn = false; lightBrightness = 0
                acOn = false
                curtainState = CurtainState.PAUSED
                purifierOn = false
                binding.btnMasterSwitch.text = "⏻ 全部开启"
            } else {
                applyScene(Scene.HOME)
            }
            refreshAll()
        }
    }

    // ————— 状态刷新 —————

    private fun refreshAll() {
        refreshLight()
        refreshAc()
        refreshCurtain()
        refreshPurifier()
    }

    private fun refreshLight() {
        binding.swLight.isChecked = lightOn
        binding.seekLight.progress = lightBrightness
        binding.seekLight.isEnabled = lightOn
        binding.tvLightStatus.text =
            if (lightOn) "亮度 $lightBrightness%" else "已关闭"
        binding.tvLightStatus.setTextColor(
            getColor(if (lightOn) R.color.accent_amber else R.color.text_secondary)
        )
    }

    private fun refreshAc() {
        binding.swAc.isChecked = acOn
        binding.tvAcTemp.text =
            if (acOn) "${acTargetTemp}°C" else "已关闭"
        binding.tvAcTemp.setTextColor(
            getColor(if (acOn) R.color.primary else R.color.text_secondary)
        )
        binding.btnAcMinus.alpha = if (acOn) 1f else 0.4f
        binding.btnAcPlus.alpha = if (acOn) 1f else 0.4f
    }

    private fun setCurtain(state: CurtainState) {
        curtainState = state
        refreshCurtain()
    }

    private fun refreshCurtain() {
        binding.tvCurtainStatus.text = curtainState.label
        binding.tvCurtainStatus.setTextColor(
            getColor(if (curtainState == CurtainState.OPEN) R.color.primary else R.color.text_secondary)
        )
        highlightPill(binding.btnCurtainOpen, curtainState == CurtainState.OPEN)
        highlightPill(binding.btnCurtainPause, curtainState == CurtainState.PAUSED)
        highlightPill(binding.btnCurtainClose, curtainState == CurtainState.CLOSED)
    }

    private fun setPurifierSpeed(speed: PurifierSpeed) {
        purifierSpeed = speed
        purifierOn = true
        refreshPurifier()
    }

    private fun refreshPurifier() {
        binding.swPurifier.isChecked = purifierOn
        binding.tvPurifierStatus.text =
            if (purifierOn) "档位：${purifierSpeed.label}" else "已关闭"
        binding.tvPurifierStatus.setTextColor(
            getColor(if (purifierOn) R.color.good else R.color.text_secondary)
        )
        highlightPill(binding.btnPurifierLow, purifierOn && purifierSpeed == PurifierSpeed.LOW)
        highlightPill(binding.btnPurifierMid, purifierOn && purifierSpeed == PurifierSpeed.MID)
        highlightPill(binding.btnPurifierHigh, purifierOn && purifierSpeed == PurifierSpeed.HIGH)
    }

    private fun highlightPill(view: android.widget.TextView, active: Boolean) {
        view.setBackgroundResource(
            if (active) R.drawable.bg_button_accent else R.drawable.bg_button_pill
        )
        view.setTextColor(getColor(if (active) R.color.white else R.color.text_primary))
    }
}
