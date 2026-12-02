package com.example.smarthome

import android.animation.ValueAnimator
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.example.smarthome.databinding.ActivityMainBinding
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private enum class CurtainState { OPEN, PAUSED, CLOSED }

    private data class ScenePreset(
        val name: String,
        val lightOn: Boolean,
        val brightness: Int,
        val acOn: Boolean,
        val acTemp: Int,
        val curtainTarget: Int,
        val purifierOn: Boolean,
        val purifierMode: Int
    )

    private val scenes = listOf(
        ScenePreset("回家", true, 80, true, 26, 100, true, 0),
        ScenePreset("观影", true, 20, true, 24, 0, true, 3),
        ScenePreset("会客", true, 100, true, 25, 100, true, 2),
        ScenePreset("睡眠", false, 0, true, 27, 0, true, 3)
    )

    private val purifierModes = listOf("自动", "低速", "高速", "睡眠")

    private var lightOn = true
    private var brightness = 80
    private var acOn = true
    private var acTemp = 26
    private var purifierOn = true
    private var purifierMode = 0

    private var curtainState = CurtainState.OPEN
    private var curtainOpenness = 100
    private var curtainAnimator: ValueAnimator? = null

    private var selectedScene = 0

    private var humidity = 52
    private var pm25 = 12

    private val handler = Handler(Looper.getMainLooper())
    private val envTick = object : Runnable {
        override fun run() {
            humidity = (humidity + (-1..1).random()).coerceIn(45, 60)
            pm25 = if (purifierOn) {
                (pm25 - (1..2).random()).coerceIn(5, 60)
            } else {
                (pm25 + (0..1).random()).coerceIn(5, 60)
            }
            binding.tvHumidity.text = "$humidity%"
            when {
                pm25 <= 35 -> {
                    binding.tvAir.text = "优"
                    binding.tvAir.setTextColor(getColor(R.color.accent_green))
                }
                pm25 <= 75 -> {
                    binding.tvAir.text = "良"
                    binding.tvAir.setTextColor(getColor(R.color.accent_amber))
                }
                else -> {
                    binding.tvAir.text = "污染"
                    binding.tvAir.setTextColor(getColor(R.color.accent_red))
                }
            }
            binding.tvPurifierPm.text = "PM2.5 $pm25"
            handler.postDelayed(this, 5000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = getColor(R.color.bg_page)
        window.navigationBarColor = getColor(R.color.bg_elevated)

        setupListeners()
        applyScene(0)
        handler.postDelayed(envTick, 5000L)
    }

    private fun setupListeners() {
        val chips = listOf(binding.chipHome, binding.chipMovie, binding.chipGuest, binding.chipSleep)
        chips.forEachIndexed { index, chip ->
            chip.setOnClickListener { applyScene(index) }
        }

        binding.toggleLight.setOnClickListener {
            lightOn = !lightOn
            markCustom()
            renderLight()
            updateSummary()
        }

        binding.seekBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    brightness = progress
                    markCustom()
                    renderLight()
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        binding.toggleAc.setOnClickListener {
            acOn = !acOn
            markCustom()
            renderAc()
            updateSummary()
        }

        binding.btnAcMinus.setOnClickListener {
            if (acOn && acTemp > 16) {
                acTemp--
                markCustom()
                renderAc()
            }
        }

        binding.btnAcPlus.setOnClickListener {
            if (acOn && acTemp < 30) {
                acTemp++
                markCustom()
                renderAc()
            }
        }

        binding.btnCurtainOpen.setOnClickListener {
            curtainState = CurtainState.OPEN
            animateCurtainTo(100)
            markCustom()
            renderCurtain()
            updateSummary()
        }

        binding.btnCurtainPause.setOnClickListener {
            curtainAnimator?.cancel()
            curtainState = CurtainState.PAUSED
            markCustom()
            renderCurtain()
            updateSummary()
        }

        binding.btnCurtainClose.setOnClickListener {
            curtainState = CurtainState.CLOSED
            animateCurtainTo(0)
            markCustom()
            renderCurtain()
            updateSummary()
        }

        binding.togglePurifier.setOnClickListener {
            purifierOn = !purifierOn
            markCustom()
            renderPurifier()
            updateSummary()
        }

        binding.btnPurifierMode.setOnClickListener {
            if (purifierOn) {
                purifierMode = (purifierMode + 1) % purifierModes.size
                markCustom()
                renderPurifier()
            }
        }

        binding.toggleMaster.setOnClickListener {
            if (runningCount() > 0) {
                allOff()
            } else {
                applyScene(0)
            }
        }

        binding.btnAllOff.setOnClickListener { allOff() }
    }

    private fun applyScene(index: Int) {
        val preset = scenes[index]
        selectedScene = index

        lightOn = preset.lightOn
        brightness = preset.brightness
        acOn = preset.acOn
        acTemp = preset.acTemp
        purifierOn = preset.purifierOn
        purifierMode = preset.purifierMode
        curtainState = if (preset.curtainTarget > 0) CurtainState.OPEN else CurtainState.CLOSED
        animateCurtainTo(preset.curtainTarget)

        val chips = listOf(binding.chipHome, binding.chipMovie, binding.chipGuest, binding.chipSleep)
        chips.forEachIndexed { i, chip -> chip.isSelected = i == index }
        binding.tvSceneHint.text = "当前：${preset.name}"

        renderLight()
        renderAc()
        renderCurtain()
        renderPurifier()
        updateSummary()
    }

    private fun markCustom() {
        selectedScene = -1
        listOf(binding.chipHome, binding.chipMovie, binding.chipGuest, binding.chipSleep)
            .forEach { it.isSelected = false }
        binding.tvSceneHint.text = "自定义模式"
    }

    private fun allOff() {
        lightOn = false
        acOn = false
        purifierOn = false
        curtainState = CurtainState.CLOSED
        animateCurtainTo(0)
        markCustom()
        binding.tvSceneHint.text = "全部已关闭"
        renderLight()
        renderAc()
        renderCurtain()
        renderPurifier()
        updateSummary()
    }

    private fun animateCurtainTo(target: Int) {
        curtainAnimator?.cancel()
        if (curtainOpenness == target) {
            renderCurtain()
            return
        }
        curtainAnimator = ValueAnimator.ofInt(curtainOpenness, target).apply {
            duration = (abs(target - curtainOpenness) * 30L).coerceAtLeast(300L)
            addUpdateListener { animator ->
                curtainOpenness = animator.animatedValue as Int
                renderCurtain()
                updateSummary()
            }
            start()
        }
    }

    private fun renderLight() {
        binding.toggleLight.isSelected = lightOn
        binding.seekBrightness.isEnabled = lightOn
        binding.seekBrightness.progress = brightness
        binding.lightControls.alpha = if (lightOn) 1f else 0.35f
        binding.tvBrightness.text = "$brightness%"
        binding.tvLightStatus.text = if (lightOn) "已开启 · 亮度 $brightness%" else "已关闭"
    }

    private fun renderAc() {
        binding.toggleAc.isSelected = acOn
        binding.acControls.alpha = if (acOn) 1f else 0.35f
        binding.tvAcTemp.text = "$acTemp°"
        binding.tvAcStatus.text = if (acOn) "制冷 · 目标 $acTemp°C" else "已关闭"
    }

    private fun renderCurtain() {
        val moving = curtainAnimator?.isRunning == true
        binding.tvCurtainOpen.text = "$curtainOpenness%"
        binding.tvCurtainStatus.text = when (curtainState) {
            CurtainState.OPEN -> if (moving) "正在打开…" else "已打开"
            CurtainState.CLOSED -> if (moving) "正在闭合…" else "已闭合"
            CurtainState.PAUSED -> "已暂停 · 开度 $curtainOpenness%"
        }
        binding.btnCurtainOpen.isSelected = curtainState == CurtainState.OPEN
        binding.btnCurtainPause.isSelected = curtainState == CurtainState.PAUSED
        binding.btnCurtainClose.isSelected = curtainState == CurtainState.CLOSED
    }

    private fun renderPurifier() {
        binding.togglePurifier.isSelected = purifierOn
        binding.purifierControls.alpha = if (purifierOn) 1f else 0.35f
        binding.btnPurifierMode.text = "${purifierModes[purifierMode]}档"
        binding.tvPurifierStatus.text =
            if (purifierOn) "运行中 · ${purifierModes[purifierMode]}档" else "已关闭"
        binding.tvPurifierPm.text = "PM2.5 $pm25"
    }

    private fun runningCount(): Int {
        var count = 0
        if (lightOn) count++
        if (acOn) count++
        if (purifierOn) count++
        if (curtainOpenness > 0) count++
        return count
    }

    private fun updateSummary() {
        val poweredCount = listOf(lightOn, acOn, purifierOn).count { it }
        val online = 4 + poweredCount
        val running = runningCount()
        binding.tvOnline.text = "$online 台"
        binding.tvRunning.text = "$running 台运行中"
        binding.toggleMaster.isSelected = running > 0
        binding.tvMasterStatus.text =
            if (running > 0) "$running 台设备运行中" else "所有设备已关闭"
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        curtainAnimator?.cancel()
        curtainAnimator = null
    }
}
