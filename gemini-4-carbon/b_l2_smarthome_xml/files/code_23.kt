package com.example.smarthome

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.example.smarthome.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    /** 防止代码更新控件属性时触发无意义的回调死循环 */
    private var isRenderingUi = false

    /** 记忆主灯关闭前的非零亮度，便于重新开灯时恢复 */
    private var lastNonZeroBrightness = 80

    /** 环境基础 Mock 数据与设备状态 */
    private var uiState = LivingRoomUiState(
        indoorTemp = 24,
        humidity = 52,
        airQualityBadge = "空气质量 · PM2.5 优",
        airQualityShort = "PM2.5 优",
        onlineDeviceTotal = 4,
        selectedScene = SceneMode.HOME,
        isLightOn = true,
        lightBrightness = 80,
        isAcOn = true,
        acTargetTemp = 24,
        curtainState = CurtainState.OPEN,
        isPurifierOn = true,
        purifierMode = PurifierMode.AUTO
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSwitchColors()
        setupSceneListeners()
        setupLightListeners()
        setupAcListeners()
        setupCurtainListeners()
        setupPurifierListeners()
        setupMasterControlListener()

        renderUi()
    }

    /**
     * 为不同设备开关赋予语义化配色
     */
    private fun setupSwitchColors() {
        applySwitchTint(binding.switchLight, R.color.accent_light)
        applySwitchTint(binding.switchAc, R.color.accent_ac)
        applySwitchTint(binding.switchPurifier, R.color.accent_purifier)
    }

    private fun applySwitchTint(switchView: SwitchCompat, @ColorRes activeTrackColorRes: Int) {
        val activeColor = ContextCompat.getColor(this, activeTrackColorRes)
        val inactiveTrackColor = ContextCompat.getColor(this, R.color.switch_track_off)
        val thumbWhite = ContextCompat.getColor(this, R.color.switch_thumb_white)

        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        )
        switchView.trackTintList = ColorStateList(states, intArrayOf(activeColor, inactiveTrackColor))
        switchView.thumbTintList = ColorStateList(states, intArrayOf(thumbWhite, thumbWhite))
    }

    /**
     * 快捷场景切换：回家 / 观影 / 会客 / 睡眠
     */
    private fun setupSceneListeners() {
        binding.btnSceneHome.setOnClickListener { applyScene(SceneMode.HOME) }
        binding.btnSceneMovie.setOnClickListener { applyScene(SceneMode.MOVIE) }
        binding.btnSceneGuest.setOnClickListener { applyScene(SceneMode.GUEST) }
        binding.btnSceneSleep.setOnClickListener { applyScene(SceneMode.SLEEP) }
    }

    private fun applyScene(scene: SceneMode) {
        uiState = when (scene) {
            SceneMode.HOME -> uiState.copy(
                selectedScene = SceneMode.HOME,
                isLightOn = true,
                lightBrightness = 80,
                isAcOn = true,
                acTargetTemp = 24,
                curtainState = CurtainState.OPEN,
                isPurifierOn = true,
                purifierMode = PurifierMode.AUTO
            )

            SceneMode.MOVIE -> uiState.copy(
                selectedScene = SceneMode.MOVIE,
                isLightOn = true,
                lightBrightness = 18,
                isAcOn = true,
                acTargetTemp = 23,
                curtainState = CurtainState.CLOSED,
                isPurifierOn = true,
                purifierMode = PurifierMode.SILENT
            )

            SceneMode.GUEST -> uiState.copy(
                selectedScene = SceneMode.GUEST,
                isLightOn = true,
                lightBrightness = 100,
                isAcOn = true,
                acTargetTemp = 22,
                curtainState = CurtainState.OPEN,
                isPurifierOn = true,
                purifierMode = PurifierMode.TURBO
            )

            SceneMode.SLEEP -> uiState.copy(
                selectedScene = SceneMode.SLEEP,
                isLightOn = false,
                lightBrightness = 0,
                isAcOn = true,
                acTargetTemp = 26,
                curtainState = CurtainState.CLOSED,
                isPurifierOn = true,
                purifierMode = PurifierMode.SILENT
            )
        }
        if (uiState.lightBrightness > 0) {
            lastNonZeroBrightness = uiState.lightBrightness
        }
        renderUi()
    }

    /**
     * 客厅主灯交互：开关切换 + 亮度百分比实时滑块
     */
    private fun setupLightListeners() {
        binding.switchLight.setOnCheckedChangeListener { _, isChecked ->
            if (isRenderingUi) return@setOnCheckedChangeListener
            val targetBrightness = if (isChecked) {
                if (uiState.lightBrightness > 0) uiState.lightBrightness else lastNonZeroBrightness
            } else {
                0
            }
            uiState = uiState.copy(
                selectedScene = null,
                isLightOn = isChecked,
                lightBrightness = targetBrightness
            )
            renderUi()
        }

        binding.seekBarLight.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser || isRenderingUi) return
                if (progress > 0) {
                    lastNonZeroBrightness = progress
                }
                uiState = uiState.copy(
                    selectedScene = null,
                    isLightOn = progress > 0,
                    lightBrightness = progress
                )
                renderUi()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
    }

    /**
     * 客厅空调交互：开关切换 + 16°C~30°C 加减调节
     */
    private fun setupAcListeners() {
        binding.switchAc.setOnCheckedChangeListener { _, isChecked ->
            if (isRenderingUi) return@setOnCheckedChangeListener
            uiState = uiState.copy(
                selectedScene = null,
                isAcOn = isChecked
            )
            renderUi()
        }

        binding.btnAcMinus.setOnClickListener {
            if (!uiState.isAcOn) {
                uiState = uiState.copy(selectedScene = null, isAcOn = true)
            }
            val nextTemp = (uiState.acTargetTemp - 1).coerceAtLeast(MIN_AC_TEMP)
            uiState = uiState.copy(selectedScene = null, acTargetTemp = nextTemp)
            renderUi()
        }

        binding.btnAcPlus.setOnClickListener {
            if (!uiState.isAcOn) {
                uiState = uiState.copy(selectedScene = null, isAcOn = true)
            }
            val nextTemp = (uiState.acTargetTemp + 1).coerceAtMost(MAX_AC_TEMP)
            uiState = uiState.copy(selectedScene = null, acTargetTemp = nextTemp)
            renderUi()
        }
    }

    /**
     * 电动窗帘交互：开 / 暂停 / 合 三态切换
     */
    private fun setupCurtainListeners() {
        binding.btnCurtainOpen.setOnClickListener {
            updateCurtainState(CurtainState.OPEN)
        }
        binding.btnCurtainPause.setOnClickListener {
            updateCurtainState(CurtainState.PAUSED)
        }
        binding.btnCurtainClose.setOnClickListener {
            updateCurtainState(CurtainState.CLOSED)
        }
    }

    private fun updateCurtainState(target: CurtainState) {
        if (uiState.curtainState == target) return
        uiState = uiState.copy(
            selectedScene = null,
            curtainState = target
        )
        renderUi()
    }

    /**
     * 空气净化器交互：开关切换 + 自动/静音/强劲档位切换
     */
    private fun setupPurifierListeners() {
        binding.switchPurifier.setOnCheckedChangeListener { _, isChecked ->
            if (isRenderingUi) return@setOnCheckedChangeListener
            uiState = uiState.copy(
                selectedScene = null,
                isPurifierOn = isChecked
            )
            renderUi()
        }

        binding.btnPurifierAuto.setOnClickListener {
            updatePurifierMode(PurifierMode.AUTO)
        }
        binding.btnPurifierSilent.setOnClickListener {
            updatePurifierMode(PurifierMode.SILENT)
        }
        binding.btnPurifierTurbo.setOnClickListener {
            updatePurifierMode(PurifierMode.TURBO)
        }
    }

    private fun updatePurifierMode(mode: PurifierMode) {
        uiState = uiState.copy(
            selectedScene = null,
            isPurifierOn = true,
            purifierMode = mode
        )
        renderUi()
    }

    /**
     * 底部全局总控：有设备开启时执行“一键全关”，全关状态时执行“一键唤醒”恢复回家场景
     */
    private fun setupMasterControlListener() {
        binding.btnMasterToggle.setOnClickListener {
            if (hasAnyActiveDevice()) {
                uiState = uiState.copy(
                    selectedScene = null,
                    isLightOn = false,
                    lightBrightness = 0,
                    isAcOn = false,
                    curtainState = CurtainState.CLOSED,
                    isPurifierOn = false
                )
                renderUi()
            } else {
                applyScene(SceneMode.HOME)
            }
        }
    }

    private fun hasAnyActiveDevice(): Boolean {
        return uiState.isLightOn ||
            uiState.isAcOn ||
            uiState.isPurifierOn ||
            uiState.curtainState != CurtainState.CLOSED
    }

    private fun countRunningDevices(): Int {
        var count = 0
        if (uiState.isLightOn) count++
        if (uiState.isAcOn) count++
        if (uiState.curtainState != CurtainState.CLOSED) count++
        if (uiState.isPurifierOn) count++
        return count
    }

    /**
     * 统一渲染整页视图状态
     */
    private fun renderUi() {
        isRenderingUi = true

        renderHeaderAndHero()
        renderSceneBar()
        renderLightCard()
        renderAcCard()
        renderCurtainCard()
        renderPurifierCard()
        renderBottomMasterBar()

        isRenderingUi = false
    }

    private fun renderHeaderAndHero() {
        val runningCount = countRunningDevices()

        binding.tvSceneIndicator.text = uiState.selectedScene?.label ?: "自定义状态"
        binding.tvEnvTemp.text = "${uiState.indoorTemp}°C"
        binding.tvEnvHumidity.text = "${uiState.humidity}%"
        binding.tvEnvAirBadge.text = uiState.airQualityBadge
        binding.tvEnvPmDetail.text = uiState.airQualityShort
        binding.tvEnvOnlineCount.text = "${uiState.onlineDeviceTotal} 台在线"

        binding.tvEnvComfortHint.text = when {
            !hasAnyActiveDevice() -> "全屋离家节能待机中"
            uiState.isAcOn && uiState.acTargetTemp <= 23 -> "清凉舒爽 · 空调制冷调温中"
            else -> "体感温和 · 适宜居家休闲"
        }

        binding.tvRunningDevicesHint.text = if (runningCount > 0) {
            "$runningCount 台运行中"
        } else {
            "全部待机"
        }
        binding.tvRunningDevicesHint.setTextColor(
            ContextCompat.getColor(
                this,
                if (runningCount > 0) R.color.brand_primary else R.color.text_tertiary
            )
        )
    }

    private fun renderSceneBar() {
        styleSceneCard(
            container = binding.btnSceneHome,
            titleView = binding.tvSceneHomeTitle,
            descView = binding.tvSceneHomeDesc,
            isSelected = uiState.selectedScene == SceneMode.HOME
        )
        styleSceneCard(
            container = binding.btnSceneMovie,
            titleView = binding.tvSceneMovieTitle,
            descView = binding.tvSceneMovieDesc,
            isSelected = uiState.selectedScene == SceneMode.MOVIE
        )
        styleSceneCard(
            container = binding.btnSceneGuest,
            titleView = binding.tvSceneGuestTitle,
            descView = binding.tvSceneGuestDesc,
            isSelected = uiState.selectedScene == SceneMode.GUEST
        )
        styleSceneCard(
            container = binding.btnSceneSleep,
            titleView = binding.tvSceneSleepTitle,
            descView = binding.tvSceneSleepDesc,
            isSelected = uiState.selectedScene == SceneMode.SLEEP
        )
    }

    private fun styleSceneCard(
        container: LinearLayout,
        titleView: TextView,
        descView: TextView,
        isSelected: Boolean
    ) {
        container.setBackgroundResource(
            if (isSelected) R.drawable.bg_scene_active else R.drawable.bg_scene_inactive
        )
        titleView.setTextColor(
            ContextCompat.getColor(
                this,
                if (isSelected) R.color.text_on_dark else R.color.text_primary
            )
        )
        descView.setTextColor(
            ContextCompat.getColor(
                this,
                if (isSelected) R.color.text_on_dark_muted else R.color.text_secondary
            )
        )
    }

    private fun renderLightCard() {
        val active = uiState.isLightOn && uiState.lightBrightness > 0
        binding.cardLight.setBackgroundResource(
            if (active) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.flLightIcon.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(
                this,
                if (active) R.color.accent_light_soft else R.color.icon_inactive_bg
            )
        )
        ImageViewCompat.setImageTintList(
            binding.ivLightIcon,
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    this,
                    if (active) R.color.accent_light else R.color.icon_inactive_tint
                )
            )
        )

        binding.switchLight.isChecked = active
        binding.seekBarLight.progress = if (active) uiState.lightBrightness else 0
        binding.seekBarLight.alpha = if (active) 1.0f else 0.55f

        binding.tvLightPercent.text = if (active) "${uiState.lightBrightness}%" else "0%"
        binding.tvLightPercent.setTextColor(
            ContextCompat.getColor(
                this,
                if (active) R.color.accent_light else R.color.text_tertiary
            )
        )
        binding.tvLightStatus.text = when {
            !active -> "已关闭 · 轻滑亮度条可唤醒"
            uiState.lightBrightness <= 25 -> "已开启 · 柔和夜灯氛围"
            uiState.lightBrightness <= 75 -> "已开启 · 舒适日常照明"
            else -> "已开启 · 明亮通透全光"
        }
    }

    private fun renderAcCard() {
        val active = uiState.isAcOn
        binding.cardAc.setBackgroundResource(
            if (active) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.flAcIcon.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(
                this,
                if (active) R.color.accent_ac_soft else R.color.icon_inactive_bg
            )
        )
        ImageViewCompat.setImageTintList(
            binding.ivAcIcon,
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    this,
                    if (active) R.color.accent_ac else R.color.icon_inactive_tint
                )
            )
        )

        binding.switchAc.isChecked = active
        binding.tvAcTargetTemp.text = "${uiState.acTargetTemp}°C"
        binding.tvAcTargetTemp.setTextColor(
            ContextCompat.getColor(
                this,
                if (active) R.color.accent_ac else R.color.text_tertiary
            )
        )

        val canDecrease = uiState.acTargetTemp > MIN_AC_TEMP
        val canIncrease = uiState.acTargetTemp < MAX_AC_TEMP
        binding.btnAcMinus.alpha = if (active && canDecrease) 1.0f else 0.45f
        binding.btnAcPlus.alpha = if (active && canIncrease) 1.0f else 0.45f

        binding.tvAcStatus.text = when {
            !active -> "已待机 · 点击加减键快速开启"
            uiState.acTargetTemp < uiState.indoorTemp -> "制冷运行中 · 柔风防直吹"
            uiState.acTargetTemp > uiState.indoorTemp -> "节能微风 · 轻柔恒温"
            else -> "智能恒温运行中"
        }
    }

    private fun renderCurtainCard() {
        val isClosed = uiState.curtainState == CurtainState.CLOSED
        binding.cardCurtain.setBackgroundResource(
            if (!isClosed) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.flCurtainIcon.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(
                this,
                if (!isClosed) R.color.accent_curtain_soft else R.color.icon_inactive_bg
            )
        )
        ImageViewCompat.setImageTintList(
            binding.ivCurtainIcon,
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    this,
                    if (!isClosed) R.color.accent_curtain else R.color.icon_inactive_tint
                )
            )
        )

        when (uiState.curtainState) {
            CurtainState.OPEN -> {
                binding.tvCurtainBadge.text = "全开"
                binding.tvCurtainBadge.setTextColor(ContextCompat.getColor(this, R.color.accent_curtain))
                binding.tvCurtainStatus.text = "已完全展开 · 自然采光"
            }

            CurtainState.PAUSED -> {
                binding.tvCurtainBadge.text = "已暂停"
                binding.tvCurtainBadge.setTextColor(ContextCompat.getColor(this, R.color.accent_curtain))
                binding.tvCurtainStatus.text = "暂停于半开位置 · 柔化光线"
            }

            CurtainState.CLOSED -> {
                binding.tvCurtainBadge.text = "全合"
                binding.tvCurtainBadge.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
                binding.tvCurtainStatus.text = "已完全闭合 · 隐私遮光"
            }
        }

        styleSegmentTab(
            tab = binding.btnCurtainOpen,
            isSelected = uiState.curtainState == CurtainState.OPEN,
            activeColorRes = R.color.accent_curtain
        )
        styleSegmentTab(
            tab = binding.btnCurtainPause,
            isSelected = uiState.curtainState == CurtainState.PAUSED,
            activeColorRes = R.color.accent_curtain
        )
        styleSegmentTab(
            tab = binding.btnCurtainClose,
            isSelected = uiState.curtainState == CurtainState.CLOSED,
            activeColorRes = R.color.accent_curtain
        )
    }

    private fun renderPurifierCard() {
        val active = uiState.isPurifierOn
        binding.cardPurifier.setBackgroundResource(
            if (active) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.flPurifierIcon.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(
                this,
                if (active) R.color.accent_purifier_soft else R.color.icon_inactive_bg
            )
        )
        ImageViewCompat.setImageTintList(
            binding.ivPurifierIcon,
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    this,
                    if (active) R.color.accent_purifier else R.color.icon_inactive_tint
                )
            )
        )

        binding.switchPurifier.isChecked = active
        binding.llPurifierModes.alpha = if (active) 1.0f else 0.6f

        binding.tvPurifierStatus.text = if (!active) {
            "已待机 · 点击档位可直接唤醒"
        } else {
            when (uiState.purifierMode) {
                PurifierMode.AUTO -> "自动巡航 · 滤芯寿命 92%"
                PurifierMode.SILENT -> "静音运行 22dB · 滤芯 92%"
                PurifierMode.TURBO -> "强劲速净循环中 · 滤芯 92%"
            }
        }

        styleSegmentTab(
            tab = binding.btnPurifierAuto,
            isSelected = active && uiState.purifierMode == PurifierMode.AUTO,
            activeColorRes = R.color.accent_purifier
        )
        styleSegmentTab(
            tab = binding.btnPurifierSilent,
            isSelected = active && uiState.purifierMode == PurifierMode.SILENT,
            activeColorRes = R.color.accent_purifier
        )
        styleSegmentTab(
            tab = binding.btnPurifierTurbo,
            isSelected = active && uiState.purifierMode == PurifierMode.TURBO,
            activeColorRes = R.color.accent_purifier
        )
    }

    private fun styleSegmentTab(
        tab: TextView,
        isSelected: Boolean,
        @ColorRes activeColorRes: Int
    ) {
        if (isSelected) {
            tab.setBackgroundResource(R.drawable.bg_segment_selected)
            tab.setTextColor(ContextCompat.getColor(this, activeColorRes))
            tab.setTypeface(null, Typeface.BOLD)
        } else {
            tab.background = null
            tab.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            tab.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun renderBottomMasterBar() {
        val anyActive = hasAnyActiveDevice()
        val runningCount = countRunningDevices()
        val estimatedPowerKw = calculateEstimatedPowerKw()

        binding.viewStatusDot.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(
                this,
                if (anyActive) R.color.accent_purifier else R.color.icon_inactive_tint
            )
        )

        if (anyActive) {
            binding.tvBottomSummaryTitle.text = "客厅设备运行中"
            binding.tvBottomSummarySubtitle.text = String.format(
                Locale.CHINA,
                "%d 台核心设备活动 · 预计功率 %.2f kW",
                runningCount,
                estimatedPowerKw
            )
            binding.tvMasterBtnText.text = "一键全关"
            binding.btnMasterToggle.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.master_off_danger)
            )
        } else {
            binding.tvBottomSummaryTitle.text = "全屋设备已休眠"
            binding.tvBottomSummarySubtitle.text = "灯光、空调、净化器已关 · 窗帘已闭合"
            binding.tvMasterBtnText.text = "一键唤醒"
            binding.btnMasterToggle.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.master_wake_primary)
            )
        }
    }

    private fun calculateEstimatedPowerKw(): Double {
        var power = 0.0
        if (uiState.isLightOn) {
            power += 0.05 * (uiState.lightBrightness / 100.0)
        }
        if (uiState.isAcOn) {
            power += 0.95
        }
        if (uiState.curtainState != CurtainState.CLOSED) {
            power += 0.01
        }
        if (uiState.isPurifierOn) {
            power += when (uiState.purifierMode) {
                PurifierMode.AUTO -> 0.04
                PurifierMode.SILENT -> 0.02
                PurifierMode.TURBO -> 0.08
            }
        }
        return power
    }

    companion object {
        private const val MIN_AC_TEMP = 16
        private const val MAX_AC_TEMP = 30
    }
}

enum class SceneMode(val label: String) {
    HOME("回家模式"),
    MOVIE("观影模式"),
    GUEST("会客模式"),
    SLEEP("睡眠模式")
}

enum class CurtainState {
    OPEN,
    PAUSED,
    CLOSED
}

enum class PurifierMode {
    AUTO,
    SILENT,
    TURBO
}

data class LivingRoomUiState(
    val indoorTemp: Int,
    val humidity: Int,
    val airQualityBadge: String,
    val airQualityShort: String,
    val onlineDeviceTotal: Int,
    val selectedScene: SceneMode?,
    val isLightOn: Boolean,
    val lightBrightness: Int,
    val isAcOn: Boolean,
    val acTargetTemp: Int,
    val curtainState: CurtainState,
    val isPurifierOn: Boolean,
    val purifierMode: PurifierMode
)
