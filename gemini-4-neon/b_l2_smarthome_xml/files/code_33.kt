package com.example.smarthome

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smarthome.databinding.ActivityMainBinding
import com.example.smarthome.databinding.ItemSceneBinding

enum class SceneType(val displayName: String) {
    HOME("回家模式"),
    MOVIE("观影模式"),
    GUEST("会客模式"),
    SLEEP("睡眠模式")
}

enum class CurtainState(val label: String) {
    OPEN("已开启"),
    PAUSED("已暂停"),
    CLOSED("已闭合")
}

enum class PurifierGear(val label: String) {
    SLEEP("睡眠档"),
    AUTO("自动档"),
    TURBO("强力档")
}

data class SceneItem(
    val type: SceneType,
    val title: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int
)

data class LivingRoomState(
    val envTemp: Int = 24,
    val envHumidity: Int = 52,
    val pm25Level: String = "PM2.5 优",
    val totalOnlineDevices: Int = 4,
    val selectedScene: SceneType? = SceneType.HOME,
    val lightOn: Boolean = true,
    val lightBrightness: Int = 80,
    val acOn: Boolean = true,
    val acTargetTemp: Int = 24,
    val curtainState: CurtainState = CurtainState.OPEN,
    val purifierOn: Boolean = true,
    val purifierGear: PurifierGear = PurifierGear.AUTO
) {
    val activeDeviceCount: Int
        get() {
            var count = 0
            if (lightOn) count++
            if (acOn) count++
            if (curtainState == CurtainState.OPEN) count++
            if (purifierOn) count++
            return count
        }

    val isAnyDeviceActive: Boolean
        get() = lightOn || acOn || purifierOn || curtainState != CurtainState.CLOSED
}

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sceneAdapter: SceneAdapter
    private var uiState = LivingRoomState()
    private var isRendering = false

    private val mockScenes = listOf(
        SceneItem(SceneType.HOME, "回家", "明亮舒适", R.drawable.ic_home),
        SceneItem(SceneType.MOVIE, "观影", "柔光沉浸", R.drawable.ic_movie),
        SceneItem(SceneType.GUEST, "会客", "通透清爽", R.drawable.ic_guest),
        SceneItem(SceneType.SLEEP, "睡眠", "静谧助眠", R.drawable.ic_sleep)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSceneRecyclerView()
        setupDeviceListeners()
        setupMasterControlListeners()
        renderState()
    }

    private fun setupSceneRecyclerView() {
        sceneAdapter = SceneAdapter(mockScenes) { scene ->
            applyScenePreset(scene.type)
        }
        binding.rvScenes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = sceneAdapter
            itemAnimator = null
        }
    }

    private fun setupDeviceListeners() {
        // 1. 客厅主灯：开关与亮度滑块联动
        binding.switchLight.setOnCheckedChangeListener { _, isChecked ->
            if (isRendering) return@setOnCheckedChangeListener
            val adjustedBrightness = if (isChecked && uiState.lightBrightness == 0) 60 else uiState.lightBrightness
            uiState = uiState.copy(
                selectedScene = null,
                lightOn = isChecked,
                lightBrightness = adjustedBrightness
            )
            renderState()
        }

        binding.seekBarLight.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser || isRendering) return
                uiState = uiState.copy(
                    selectedScene = null,
                    lightOn = progress > 0,
                    lightBrightness = progress
                )
                renderState()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        // 2. 客厅空调：开关与目标温度加减（16°C ~ 30°C）
        binding.switchAc.setOnCheckedChangeListener { _, isChecked ->
            if (isRendering) return@setOnCheckedChangeListener
            uiState = uiState.copy(
                selectedScene = null,
                acOn = isChecked
            )
            renderState()
        }

        binding.btnAcMinus.setOnClickListener {
            val nextTemp = (uiState.acTargetTemp - 1).coerceAtLeast(MIN_AC_TEMP)
            uiState = uiState.copy(
                selectedScene = null,
                acOn = true,
                acTargetTemp = nextTemp
            )
            renderState()
        }

        binding.btnAcPlus.setOnClickListener {
            val nextTemp = (uiState.acTargetTemp + 1).coerceAtMost(MAX_AC_TEMP)
            uiState = uiState.copy(
                selectedScene = null,
                acOn = true,
                acTargetTemp = nextTemp
            )
            renderState()
        }

        // 3. 电动窗帘：开 / 暂停 / 合 三态切换
        binding.btnCurtainOpen.setOnClickListener { updateCurtainState(CurtainState.OPEN) }
        binding.btnCurtainPause.setOnClickListener { updateCurtainState(CurtainState.PAUSED) }
        binding.btnCurtainClose.setOnClickListener { updateCurtainState(CurtainState.CLOSED) }

        // 4. 空气净化器：开关与档位切换
        binding.switchPurifier.setOnCheckedChangeListener { _, isChecked ->
            if (isRendering) return@setOnCheckedChangeListener
            uiState = uiState.copy(
                selectedScene = null,
                purifierOn = isChecked
            )
            renderState()
        }

        binding.btnPurifierSleep.setOnClickListener { updatePurifierGear(PurifierGear.SLEEP) }
        binding.btnPurifierAuto.setOnClickListener { updatePurifierGear(PurifierGear.AUTO) }
        binding.btnPurifierTurbo.setOnClickListener { updatePurifierGear(PurifierGear.TURBO) }
    }

    private fun setupMasterControlListeners() {
        binding.btnResetHome.setOnClickListener {
            applyScenePreset(SceneType.HOME)
            Toast.makeText(this, "已恢复回家舒适模式", Toast.LENGTH_SHORT).show()
        }

        binding.btnMasterPower.setOnClickListener {
            if (uiState.isAnyDeviceActive) {
                uiState = uiState.copy(
                    selectedScene = null,
                    lightOn = false,
                    acOn = false,
                    curtainState = CurtainState.CLOSED,
                    purifierOn = false
                )
                Toast.makeText(this, "已关闭客厅全部设备", Toast.LENGTH_SHORT).show()
            } else {
                uiState = uiState.copy(
                    selectedScene = SceneType.HOME,
                    lightOn = true,
                    lightBrightness = 80,
                    acOn = true,
                    acTargetTemp = 24,
                    curtainState = CurtainState.OPEN,
                    purifierOn = true,
                    purifierGear = PurifierGear.AUTO
                )
                Toast.makeText(this, "已一键开启客厅常用设备", Toast.LENGTH_SHORT).show()
            }
            renderState()
        }
    }

    private fun applyScenePreset(sceneType: SceneType) {
        uiState = when (sceneType) {
            SceneType.HOME -> uiState.copy(
                selectedScene = SceneType.HOME,
                lightOn = true,
                lightBrightness = 80,
                acOn = true,
                acTargetTemp = 24,
                curtainState = CurtainState.OPEN,
                purifierOn = true,
                purifierGear = PurifierGear.AUTO
            )
            SceneType.MOVIE -> uiState.copy(
                selectedScene = SceneType.MOVIE,
                lightOn = true,
                lightBrightness = 20,
                acOn = true,
                acTargetTemp = 23,
                curtainState = CurtainState.CLOSED,
                purifierOn = true,
                purifierGear = PurifierGear.SLEEP
            )
            SceneType.GUEST -> uiState.copy(
                selectedScene = SceneType.GUEST,
                lightOn = true,
                lightBrightness = 100,
                acOn = true,
                acTargetTemp = 22,
                curtainState = CurtainState.OPEN,
                purifierOn = true,
                purifierGear = PurifierGear.TURBO
            )
            SceneType.SLEEP -> uiState.copy(
                selectedScene = SceneType.SLEEP,
                lightOn = false,
                lightBrightness = 10,
                acOn = true,
                acTargetTemp = 26,
                curtainState = CurtainState.CLOSED,
                purifierOn = true,
                purifierGear = PurifierGear.SLEEP
            )
        }
        renderState()
    }

    private fun updateCurtainState(newState: CurtainState) {
        uiState = uiState.copy(
            selectedScene = null,
            curtainState = newState
        )
        renderState()
    }

    private fun updatePurifierGear(newGear: PurifierGear) {
        uiState = uiState.copy(
            selectedScene = null,
            purifierOn = true,
            purifierGear = newGear
        )
        renderState()
    }

    private fun renderState() {
        isRendering = true

        // 1. 顶部与环境概览
        binding.tvHeaderSubtitle.text = uiState.selectedScene?.let { "当前场景：${it.displayName}" } ?: "当前场景：自定义调节"
        binding.tvOnlineBadge.text = "${uiState.totalOnlineDevices} 台在线"
        binding.tvEnvTemp.text = "${uiState.envTemp}°C"
        binding.tvEnvComfort.text = when {
            uiState.envTemp in 22..26 -> "体感舒适"
            uiState.envTemp < 22 -> "室内偏凉"
            else -> "室内偏暖"
        }
        binding.tvEnvHumidity.text = "${uiState.envHumidity}%"
        binding.tvEnvPm25.text = uiState.pm25Level
        binding.tvEnvDeviceCount.text = "${uiState.activeDeviceCount}/${uiState.totalOnlineDevices} 运行"

        // 2. 场景选中态
        sceneAdapter.updateSelectedScene(uiState.selectedScene)

        // 3. 主灯卡片
        binding.cardLight.setBackgroundResource(
            if (uiState.lightOn) R.drawable.bg_device_card_on else R.drawable.bg_device_card_off
        )
        applyIconBadgeStyle(
            imageView = binding.ivLightIcon,
            active = uiState.lightOn,
            activeIconColor = R.color.light_accent,
            activeBadgeColor = R.color.light_accent_soft
        )
        binding.switchLight.isChecked = uiState.lightOn
        binding.tvLightStatus.text = if (uiState.lightOn) "已开启" else "已关闭"
        binding.tvLightBrightness.text = if (uiState.lightOn) "${uiState.lightBrightness}%" else "0%"
        binding.tvLightBrightness.setTextColor(
            ContextCompat.getColor(
                this,
                if (uiState.lightOn) R.color.light_accent else R.color.text_tertiary
            )
        )
        binding.seekBarLight.progress = if (uiState.lightOn) uiState.lightBrightness else 0
        binding.seekBarLight.alpha = if (uiState.lightOn) 1.0f else 0.45f

        // 4. 空调卡片
        binding.cardAc.setBackgroundResource(
            if (uiState.acOn) R.drawable.bg_device_card_on else R.drawable.bg_device_card_off
        )
        applyIconBadgeStyle(
            imageView = binding.ivAcIcon,
            active = uiState.acOn,
            activeIconColor = R.color.ac_accent,
            activeBadgeColor = R.color.ac_accent_soft
        )
        binding.switchAc.isChecked = uiState.acOn
        binding.tvAcStatus.text = if (uiState.acOn) "制冷 · 自动风" else "已关闭"
        binding.tvAcTargetTemp.text = "${uiState.acTargetTemp}°C"
        binding.tvAcTargetTemp.setTextColor(
            ContextCompat.getColor(
                this,
                if (uiState.acOn) R.color.text_primary else R.color.text_tertiary
            )
        )
        binding.btnAcMinus.alpha = if (uiState.acOn) 1.0f else 0.5f
        binding.btnAcPlus.alpha = if (uiState.acOn) 1.0f else 0.5f

        // 5. 电动窗帘卡片
        val curtainActive = uiState.curtainState != CurtainState.CLOSED
        binding.cardCurtain.setBackgroundResource(
            if (curtainActive) R.drawable.bg_device_card_on else R.drawable.bg_device_card_off
        )
        applyIconBadgeStyle(
            imageView = binding.ivCurtainIcon,
            active = curtainActive,
            activeIconColor = R.color.curtain_accent,
            activeBadgeColor = R.color.curtain_accent_soft
        )
        binding.tvCurtainStatus.text = "当前：${uiState.curtainState.label}"
        styleSegmentButton(binding.btnCurtainOpen, uiState.curtainState == CurtainState.OPEN)
        styleSegmentButton(binding.btnCurtainPause, uiState.curtainState == CurtainState.PAUSED)
        styleSegmentButton(binding.btnCurtainClose, uiState.curtainState == CurtainState.CLOSED)

        // 6. 空气净化器卡片
        binding.cardPurifier.setBackgroundResource(
            if (uiState.purifierOn) R.drawable.bg_device_card_on else R.drawable.bg_device_card_off
        )
        applyIconBadgeStyle(
            imageView = binding.ivPurifierIcon,
            active = uiState.purifierOn,
            activeIconColor = R.color.purifier_accent,
            activeBadgeColor = R.color.purifier_accent_soft
        )
        binding.switchPurifier.isChecked = uiState.purifierOn
        binding.tvPurifierStatus.text = if (uiState.purifierOn) "${uiState.purifierGear.label} · 运行中" else "已关闭"
        styleSegmentButton(binding.btnPurifierSleep, uiState.purifierOn && uiState.purifierGear == PurifierGear.SLEEP)
        styleSegmentButton(binding.btnPurifierAuto, uiState.purifierOn && uiState.purifierGear == PurifierGear.AUTO)
        styleSegmentButton(binding.btnPurifierTurbo, uiState.purifierOn && uiState.purifierGear == PurifierGear.TURBO)

        // 7. 底部全局总控栏
        binding.tvMasterSummary.text = if (uiState.activeDeviceCount > 0) {
            "${uiState.activeDeviceCount} 台设备运行中"
        } else {
            "全部设备已待机"
        }
        if (uiState.isAnyDeviceActive) {
            binding.btnMasterPower.text = "一键全关"
            binding.btnMasterPower.setBackgroundResource(R.drawable.bg_btn_master_off)
        } else {
            binding.btnMasterPower.text = "一键全开"
            binding.btnMasterPower.setBackgroundResource(R.drawable.bg_btn_master_on)
        }

        isRendering = false
    }

    private fun applyIconBadgeStyle(
        imageView: ImageView,
        active: Boolean,
        @ColorRes activeIconColor: Int,
        @ColorRes activeBadgeColor: Int
    ) {
        val iconColor = ContextCompat.getColor(this, if (active) activeIconColor else R.color.icon_inactive)
        val badgeColor = ContextCompat.getColor(this, if (active) activeBadgeColor else R.color.icon_badge_inactive)
        ImageViewCompat.setImageTintList(imageView, ColorStateList.valueOf(iconColor))
        ViewCompat.setBackgroundTintList(imageView, ColorStateList.valueOf(badgeColor))
    }

    private fun styleSegmentButton(button: TextView, selected: Boolean) {
        if (selected) {
            button.setBackgroundResource(R.drawable.bg_segment_active)
            button.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
            button.setTypeface(null, Typeface.BOLD)
        } else {
            button.background = null
            button.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            button.setTypeface(null, Typeface.NORMAL)
        }
    }

    private class SceneAdapter(
        private val items: List<SceneItem>,
        private val onSceneClick: (SceneItem) -> Unit
    ) : RecyclerView.Adapter<SceneAdapter.SceneViewHolder>() {

        private var selectedScene: SceneType? = SceneType.HOME

        fun updateSelectedScene(scene: SceneType?) {
            if (selectedScene == scene) return
            selectedScene = scene
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SceneViewHolder {
            val binding = ItemSceneBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return SceneViewHolder(binding)
        }

        override fun onBindViewHolder(holder: SceneViewHolder, position: Int) {
            holder.bind(items[position], items[position].type == selectedScene)
        }

        override fun getItemCount(): Int = items.size

        inner class SceneViewHolder(
            private val itemBinding: ItemSceneBinding
        ) : RecyclerView.ViewHolder(itemBinding.root) {

            fun bind(item: SceneItem, isSelected: Boolean) {
                val context = itemBinding.root.context
                itemBinding.ivSceneIcon.setImageResource(item.iconRes)
                itemBinding.tvSceneTitle.text = item.title
                itemBinding.tvSceneSubtitle.text = item.subtitle

                if (isSelected) {
                    itemBinding.rootSceneCard.setBackgroundResource(R.drawable.bg_scene_selected)
                    itemBinding.tvSceneTitle.setTextColor(ContextCompat.getColor(context, R.color.text_on_dark))
                    itemBinding.tvSceneSubtitle.setTextColor(ContextCompat.getColor(context, R.color.text_on_dark_muted))
                    ImageViewCompat.setImageTintList(
                        itemBinding.ivSceneIcon,
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_on_dark))
                    )
                } else {
                    itemBinding.rootSceneCard.setBackgroundResource(R.drawable.bg_scene_unselected)
                    itemBinding.tvSceneTitle.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    itemBinding.tvSceneSubtitle.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    ImageViewCompat.setImageTintList(
                        itemBinding.ivSceneIcon,
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_primary))
                    )
                }

                itemBinding.rootSceneCard.setOnClickListener {
                    onSceneClick(item)
                }
            }
        }
    }

    companion object {
        private const val MIN_AC_TEMP = 16
        private const val MAX_AC_TEMP = 30
    }
}
