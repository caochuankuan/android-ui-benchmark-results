package com.example.smarthome

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.content.ContextCompat
import com.example.smarthome.databinding.ActivityMainBinding
import com.google.android.material.slider.Slider

class MainActivity : AppCompatActivity() {

    companion object {
        private const val CURTAIN_OPEN = 0
        private const val CURTAIN_PAUSE = 1
        private const val CURTAIN_CLOSE = 2
    }

    private data class DeviceState(
        var lightOn: Boolean = true,
        var lightBrightness: Int = 80,
        var acOn: Boolean = true,
        var acTargetTemp: Int = 26,
        var curtainState: Int = CURTAIN_OPEN,
        var purifierOn: Boolean = true,
        var purifierLevel: Int = 2
    )

    private lateinit var binding: ActivityMainBinding
    private var isUpdating = false
    private val state = DeviceState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 系统栏适配
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = ContextCompat.getColor(this, R.color.white)
        val windowController = WindowCompat.getInsetsController(window, window.decorView)
        windowController.isAppearanceLightStatusBars = false
        windowController.isAppearanceLightNavigationBars = true

        initScenes()
        initViewTint()
        initListeners()

        // 边距适配全面屏
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBarInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.llHeader.updatePadding(top = systemBarInsets.top + dp2px(24f))
            binding.llBottomBar.updatePadding(bottom = systemBarInsets.bottom + dp2px(8f))
            insets
        }

        // 默认加载回家场景
        selectHomeScene(false)
    }

    private fun initScenes() {
        binding.sceneHome.ivSceneIcon.setImageResource(R.drawable.ic_home)
        binding.sceneHome.tvSceneName.text = "回家"

        binding.sceneMovie.ivSceneIcon.setImageResource(R.drawable.ic_movie)
        binding.sceneMovie.tvSceneName.text = "观影"

        binding.sceneGuest.ivSceneIcon.setImageResource(R.drawable.ic_guest)
        binding.sceneGuest.tvSceneName.text = "会客"

        binding.sceneSleep.ivSceneIcon.setImageResource(R.drawable.ic_sleep)
        binding.sceneSleep.tvSceneName.text = "睡眠"
    }

    private fun initViewTint() {
        val trackUnchecked = ContextCompat.getColor(this, R.color.input_bg)
        val secondaryText = ContextCompat.getColor(this, R.color.text_secondary)

        // 主灯控件着色
        val lightColor = ContextCompat.getColor(this, R.color.light_yellow)
        binding.swLight.trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(adjustAlpha(lightColor, 0.4f), trackUnchecked)
        )
        binding.swLight.thumbTintList = ColorStateList.valueOf(lightColor)
        binding.sliderLight.trackColorActive = lightColor
        binding.sliderLight.trackColorInactive = trackUnchecked
        binding.sliderLight.thumbColor = lightColor

        // 空调控件着色
        val acColor = ContextCompat.getColor(this, R.color.ac_blue)
        binding.swAc.trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(adjustAlpha(acColor, 0.4f), trackUnchecked)
        )
        binding.swAc.thumbTintList = ColorStateList.valueOf(acColor)
        binding.ivMinus.imageTintList = ColorStateList.valueOf(secondaryText)
        binding.ivPlus.imageTintList = ColorStateList.valueOf(secondaryText)

        // 窗帘按钮着色
        val curtainColor = ContextCompat.getColor(this, R.color.curtain_purple)
        val curtainBgTint = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_activated), intArrayOf()),
            intArrayOf(curtainColor, trackUnchecked)
        )
        val curtainTextTint = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_activated), intArrayOf()),
            intArrayOf(Color.WHITE, secondaryText)
        )
        listOf(binding.btnCurtainOpen, binding.btnCurtainPause, binding.btnCurtainClose).forEach { btn ->
            btn.backgroundTintList = curtainBgTint
            (btn.getChildAt(0) as? TextView)?.setTextColor(curtainTextTint)
        }

        // 净化器控件着色
        val purifierColor = ContextCompat.getColor(this, R.color.purifier_green)
        binding.swPurifier.trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(adjustAlpha(purifierColor, 0.4f), trackUnchecked)
        )
        binding.swPurifier.thumbTintList = ColorStateList.valueOf(purifierColor)
        val levelBgTint = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_activated), intArrayOf()),
            intArrayOf(purifierColor, trackUnchecked)
        )
        val levelTextTint = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_activated), intArrayOf()),
            intArrayOf(Color.WHITE, secondaryText)
        )
        listOf(binding.btnPurifier1, binding.btnPurifier2, binding.btnPurifier3).forEach { btn ->
            btn.backgroundTintList = levelBgTint
            (btn.getChildAt(0) as? TextView)?.setTextColor(levelTextTint)
        }
    }

    private fun initListeners() {
        // 场景切换
        binding.sceneHome.root.setOnClickListener { selectHomeScene(true) }
        binding.sceneMovie.root.setOnClickListener {
            state.lightOn = true
            state.lightBrightness = 20
            state.acOn = true
            state.acTargetTemp = 25
            state.curtainState = CURTAIN_CLOSE
            state.purifierOn = true
            state.purifierLevel = 1
            selectSingleScene(binding.sceneMovie.root)
            updateAllUI()
        }
        binding.sceneGuest.root.setOnClickListener {
            state.lightOn = true
            state.lightBrightness = 100
            state.acOn = true
            state.acTargetTemp = 24
            state.curtainState = CURTAIN_OPEN
            state.purifierOn = true
            state.purifierLevel = 3
            selectSingleScene(binding.sceneGuest.root)
            updateAllUI()
        }
        binding.sceneSleep.root.setOnClickListener {
            state.lightOn = false
            state.lightBrightness = 0
            state.acOn = true
            state.acTargetTemp = 27
            state.curtainState = CURTAIN_CLOSE
            state.purifierOn = true
            state.purifierLevel = 1
            selectSingleScene(binding.sceneSleep.root)
            updateAllUI()
        }

        // 主灯控制
        binding.swLight.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdating) return@setOnCheckedChangeListener
            state.lightOn = isChecked
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.sliderLight.addOnChangeListener(Slider.OnChangeListener { _, value, fromUser ->
            if (isUpdating || !fromUser) return@OnChangeListener
            state.lightBrightness = value.toInt()
            binding.tvLightBrightness.text = "${value.toInt()}%"
            clearAllSceneSelection()
        })

        // 空调控制
        binding.swAc.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdating) return@setOnCheckedChangeListener
            state.acOn = isChecked
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnAcMinus.setOnClickListener {
            if (!state.acOn) return@setOnClickListener
            state.acTargetTemp = (state.acTargetTemp - 1).coerceAtLeast(16)
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnAcPlus.setOnClickListener {
            if (!state.acOn) return@setOnClickListener
            state.acTargetTemp = (state.acTargetTemp + 1).coerceAtMost(30)
            clearAllSceneSelection()
            updateAllUI()
        }

        // 窗帘控制
        binding.btnCurtainOpen.setOnClickListener {
            state.curtainState = CURTAIN_OPEN
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnCurtainPause.setOnClickListener {
            state.curtainState = CURTAIN_PAUSE
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnCurtainClose.setOnClickListener {
            state.curtainState = CURTAIN_CLOSE
            clearAllSceneSelection()
            updateAllUI()
        }

        // 净化器控制
        binding.swPurifier.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdating) return@setOnCheckedChangeListener
            state.purifierOn = isChecked
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnPurifier1.setOnClickListener {
            if (!state.purifierOn) return@setOnClickListener
            state.purifierLevel = 1
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnPurifier2.setOnClickListener {
            if (!state.purifierOn) return@setOnClickListener
            state.purifierLevel = 2
            clearAllSceneSelection()
            updateAllUI()
        }
        binding.btnPurifier3.setOnClickListener {
            if (!state.purifierOn) return@setOnClickListener
            state.purifierLevel = 3
            clearAllSceneSelection()
            updateAllUI()
        }

        // 总开关
        binding.btnMaster.setOnClickListener {
            if (getRunningCount() > 0) {
                state.lightOn = false
                state.lightBrightness = 0
                state.acOn = false
                state.curtainState = CURTAIN_CLOSE
                state.purifierOn = false
                clearAllSceneSelection()
            } else {
                selectHomeScene(true)
                return@setOnClickListener
            }
            updateAllUI()
        }
    }

    private fun selectHomeScene(manual: Boolean) {
        state.lightOn = true
        state.lightBrightness = 80
        state.acOn = true
        state.acTargetTemp = 26
        state.curtainState = CURTAIN_OPEN
        state.purifierOn = true
        state.purifierLevel = 2
        if (manual) selectSingleScene(binding.sceneHome.root)
        else binding.sceneHome.root.isActivated = true
        updateAllUI()
    }

    private fun selectSingleScene(selected: View) {
        binding.sceneHome.root.isActivated = selected == binding.sceneHome.root
        binding.sceneMovie.root.isActivated = selected == binding.sceneMovie.root
        binding.sceneGuest.root.isActivated = selected == binding.sceneGuest.root
        binding.sceneSleep.root.isActivated = selected == binding.sceneSleep.root
    }

    private fun clearAllSceneSelection() {
        binding.sceneHome.root.isActivated = false
        binding.sceneMovie.root.isActivated = false
        binding.sceneGuest.root.isActivated = false
        binding.sceneSleep.root.isActivated = false
    }

    private fun getRunningCount(): Int {
        var count = 0
        if (state.lightOn) count++
        if (state.acOn) count++
        if (state.curtainState != CURTAIN_CLOSE) count++
        if (state.purifierOn) count++
        return count
    }

    private fun updateAllUI() {
        isUpdating = true
        val disableColor = ContextCompat.getColor(this, R.color.text_disable)
        val secondaryColor = ContextCompat.getColor(this, R.color.text_secondary)
        val primaryTextColor = ContextCompat.getColor(this, R.color.text_primary)

        // 更新主灯
        val lightColor = ContextCompat.getColor(this, R.color.light_yellow)
        binding.swLight.isChecked = state.lightOn
        binding.ivLightIcon.imageTintList = ColorStateList.valueOf(
            if (state.lightOn) lightColor else disableColor
        )
        binding.tvLightStatus.text = if (state.lightOn) "已开启" else "已关闭"
        binding.tvLightStatus.setTextColor(if (state.lightOn) secondaryColor else disableColor)
        binding.sliderLight.value = state.lightBrightness.toFloat()
        binding.sliderLight.isEnabled = state.lightOn
        binding.tvLightBrightness.text = "${state.lightBrightness}%"
        binding.tvLightBrightness.setTextColor(if (state.lightOn) secondaryColor else disableColor)

        // 更新空调
        val acColor = ContextCompat.getColor(this, R.color.ac_blue)
        binding.swAc.isChecked = state.acOn
        binding.ivAcIcon.imageTintList = ColorStateList.valueOf(
            if (state.acOn) acColor else disableColor
        )
        binding.tvAcStatus.text = if (state.acOn) "已开启 · 制冷" else "已关闭"
        binding.tvAcStatus.setTextColor(if (state.acOn) secondaryColor else disableColor)
        binding.tvAcTemp.text = "${state.acTargetTemp}°"
        binding.tvAcTemp.setTextColor(if (state.acOn) primaryTextColor else disableColor)
        binding.btnAcMinus.isEnabled = state.acOn
        binding.btnAcPlus.isEnabled = state.acOn
        binding.btnAcMinus.alpha = if (state.acOn) 1f else 0.4f
        binding.btnAcPlus.alpha = if (state.acOn) 1f else 0.4f

        // 更新窗帘
        val curtainColor = ContextCompat.getColor(this, R.color.curtain_purple)
        binding.ivCurtainIcon.imageTintList = ColorStateList.valueOf(
            if (state.curtainState != CURTAIN_CLOSE) curtainColor else disableColor
        )
        binding.tvCurtainStatus.text = when (state.curtainState) {
            CURTAIN_OPEN -> "已打开"
            CURTAIN_PAUSE -> "已暂停"
            else -> "已关闭"
        }
        binding.tvCurtainStatus.setTextColor(
            if (state.curtainState != CURTAIN_CLOSE) secondaryColor else disableColor
        )
        binding.btnCurtainOpen.isActivated = state.curtainState == CURTAIN_OPEN
        binding.btnCurtainPause.isActivated = state.curtainState == CURTAIN_PAUSE
        binding.btnCurtainClose.isActivated = state.curtainState == CURTAIN_CLOSE

        // 更新净化器
        val purifierColor = ContextCompat.getColor(this, R.color.purifier_green)
        binding.swPurifier.isChecked = state.purifierOn
        binding.ivPurifierIcon.imageTintList = ColorStateList.valueOf(
            if (state.purifierOn) purifierColor else disableColor
        )
        binding.tvPurifierStatus.text =
            if (state.purifierOn) "${state.purifierLevel}档 · 净化中" else "已关闭"
        binding.tvPurifierStatus.setTextColor(if (state.purifierOn) secondaryColor else disableColor)
        binding.btnPurifier1.isActivated = state.purifierLevel == 1
        binding.btnPurifier2.isActivated = state.purifierLevel == 2
        binding.btnPurifier3.isActivated = state.purifierLevel == 3
        listOf(binding.btnPurifier1, binding.btnPurifier2, binding.btnPurifier3).forEach {
            it.isEnabled = state.purifierOn
            it.alpha = if (state.purifierOn) 1f else 0.4f
        }

        // 更新底部状态
        val runningCount = getRunningCount()
        binding.tvRunningCount.text =
            if (runningCount == 0) "所有设备已关闭" else "$runningCount 台设备运行中"
        binding.tvMasterText.text = if (runningCount > 0) "一键总关" else "一键全开"
        binding.tvOnlineCount.text = "4"

        isUpdating = false
    }

    private fun adjustAlpha(color: Int, factor: Float): Int {
        val alpha = (Color.alpha(color) * factor).toInt()
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun dp2px(dp: Float): Int =
        (dp * resources.displayMetrics.density + 0.5f).toInt()
}
