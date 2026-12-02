package com.example.smarthome

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smarthome.databinding.ActivityMainBinding
import com.example.smarthome.databinding.ItemSceneModeBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sceneAdapter: SceneModeAdapter
    private var isUpdatingUi = false

    // 场景枚举
    enum class SceneType {
        HOME, MOVIE, GUEST, SLEEP
    }

    // 电动窗帘三态
    enum class CurtainState(val label: String) {
        OPEN("已拉开"),
        PAUSE("已暂停"),
        CLOSE("已闭合")
    }

    // 空气净化器档位
    enum class PurifierGear(val label: String) {
        AUTO("自动档"),
        SILENT("静音档"),
        TURBO("强力档")
    }

    // 场景数据模型
    data class SceneMode(
        val type: SceneType,
        val name: String,
        val iconRes: Int,
        var isSelected: Boolean = false
    )

    // 客厅设备与环境完整状态（Mock 数据源）
    data class LivingRoomState(
        val envTemp: Int = 24,
        val envHumidity: Int = 52,
        val pm25Text: String = "PM2.5 优",
        val totalOnlineDevices: Int = 4,
        var lightOn: Boolean = true,
        var lightBrightness: Int = 80,
        var acOn: Boolean = true,
        var acTargetTemp: Int = 24,
        var curtainState: CurtainState = CurtainState.OPEN,
        var purifierOn: Boolean = true,
        var purifierGear: PurifierGear = PurifierGear.AUTO
    )

    private val roomState = LivingRoomState()
    private val sceneList = mutableListOf(
        SceneMode(SceneType.HOME, "回家", R.drawable.ic_scene_home, isSelected = true),
        SceneMode(SceneType.MOVIE, "观影", R.drawable.ic_scene_movie, isSelected = false),
        SceneMode(SceneType.GUEST, "会客", R.drawable.ic_scene_guest, isSelected = false),
        SceneMode(SceneType.SLEEP, "睡眠", R.drawable.ic_scene_sleep, isSelected = false)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSceneRecyclerView()
        setupDeviceListeners()
        renderAll()
    }

    private fun setupSceneRecyclerView() {
        sceneAdapter = SceneModeAdapter(sceneList) { selectedScene ->
            applyScenePreset(selectedScene.type)
        }
        binding.rvScenes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = sceneAdapter
        }
    }

    private fun setupDeviceListeners() {
        // 1. 主灯开关
        binding.switchLight.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingUi) return@setOnCheckedChangeListener
            roomState.lightOn = isChecked
            if (isChecked && roomState.lightBrightness == 0) {
                roomState.lightBrightness = 60
            }
            clearSceneSelection()
            renderAll()
        }

        // 1. 主灯亮度滑块实时调节
        binding.seekLightBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                roomState.lightBrightness = progress
                roomState.lightOn = progress > 0
                renderLightCard()
                renderOverviewAndBottomBar()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                clearSceneSelection()
            }
        })

        // 2. 空调开关
        binding.switchAc.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingUi) return@setOnCheckedChangeListener
            roomState.acOn = isChecked
            clearSceneSelection()
            renderAll()
        }

        // 2. 空调温度减
        binding.btnAcMinus.setOnClickListener {
            if (!roomState.acOn) {
                roomState.acOn = true
            }
            if (roomState.acTargetTemp > 16) {
                roomState.acTargetTemp -= 1
            } else {
                Toast.makeText(this, "已达最低设定温度 16°C", Toast.LENGTH_SHORT).show()
            }
            clearSceneSelection()
            renderAll()
        }

        // 2. 空调温度加
        binding.btnAcPlus.setOnClickListener {
            if (!roomState.acOn) {
                roomState.acOn = true
            }
            if (roomState.acTargetTemp < 30) {
                roomState.acTargetTemp += 1
            } else {
                Toast.makeText(this, "已达最高设定温度 30°C", Toast.LENGTH_SHORT).show()
            }
            clearSceneSelection()
            renderAll()
        }

        // 3. 电动窗帘三态切换
        binding.btnCurtainOpen.setOnClickListener {
            roomState.curtainState = CurtainState.OPEN
            clearSceneSelection()
            renderAll()
        }
        binding.btnCurtainPause.setOnClickListener {
            roomState.curtainState = CurtainState.PAUSE
            clearSceneSelection()
            renderAll()
        }
        binding.btnCurtainClose.setOnClickListener {
            roomState.curtainState = CurtainState.CLOSE
            clearSceneSelection()
            renderAll()
        }

        // 4. 空气净化器开关
        binding.switchPurifier.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingUi) return@setOnCheckedChangeListener
            roomState.purifierOn = isChecked
            clearSceneSelection()
            renderAll()
        }

        // 4. 空气净化器档位切换
        binding.btnPurifierAuto.setOnClickListener {
            roomState.purifierOn = true
            roomState.purifierGear = PurifierGear.AUTO
            clearSceneSelection()
            renderAll()
        }
        binding.btnPurifierSilent.setOnClickListener {
            roomState.purifierOn = true
            roomState.purifierGear = PurifierGear.SILENT
            clearSceneSelection()
            renderAll()
        }
        binding.btnPurifierTurbo.setOnClickListener {
            roomState.purifierOn = true
            roomState.purifierGear = PurifierGear.TURBO
            clearSceneSelection()
            renderAll()
        }

        // 5. 底部全局一键总控
        binding.btnMasterSwitch.setOnClickListener {
            val hasRunning = hasAnyRunningDevice()
            if (hasRunning) {
                // 一键全关
                roomState.lightOn = false
                roomState.acOn = false
                roomState.purifierOn = false
                roomState.curtainState = CurtainState.CLOSE
                clearSceneSelection()
                Toast.makeText(this, "已关闭客厅全部设备并合上窗帘", Toast.LENGTH_SHORT).show()
            } else {
                // 一键全开（恢复默认舒适状态）
                roomState.lightOn = true
                if (roomState.lightBrightness == 0) roomState.lightBrightness = 80
                roomState.acOn = true
                roomState.purifierOn = true
                roomState.curtainState = CurtainState.OPEN
                selectScene(SceneType.HOME)
                Toast.makeText(this, "已一键唤醒客厅设备", Toast.LENGTH_SHORT).show()
            }
            renderAll()
        }
    }

    /**
     * 切换快捷场景并联动下方设备默认状态
     */
    private fun applyScenePreset(type: SceneType) {
        selectScene(type)
        when (type) {
            SceneType.HOME -> {
                roomState.lightOn = true
                roomState.lightBrightness = 85
                roomState.acOn = true
                roomState.acTargetTemp = 24
                roomState.curtainState = CurtainState.OPEN
                roomState.purifierOn = true
                roomState.purifierGear = PurifierGear.AUTO
            }
            SceneType.MOVIE -> {
                roomState.lightOn = true
                roomState.lightBrightness = 15
                roomState.acOn = true
                roomState.acTargetTemp = 23
                roomState.curtainState = CurtainState.CLOSE
                roomState.purifierOn = true
                roomState.purifierGear = PurifierGear.SILENT
            }
            SceneType.GUEST -> {
                roomState.lightOn = true
                roomState.lightBrightness = 100
                roomState.acOn = true
                roomState.acTargetTemp = 24
                roomState.curtainState = CurtainState.OPEN
                roomState.purifierOn = true
                roomState.purifierGear = PurifierGear.TURBO
            }
            SceneType.SLEEP -> {
                roomState.lightOn = false
                roomState.acOn = true
                roomState.acTargetTemp = 26
                roomState.curtainState = CurtainState.CLOSE
                roomState.purifierOn = true
                roomState.purifierGear = PurifierGear.SILENT
            }
        }
        renderAll()
    }

    private fun selectScene(type: SceneType) {
        sceneList.forEach { it.isSelected = (it.type == type) }
        sceneAdapter.notifyDataSetChanged()
    }

    private fun clearSceneSelection() {
        if (sceneList.any { it.isSelected }) {
            sceneList.forEach { it.isSelected = false }
            sceneAdapter.notifyDataSetChanged()
        }
    }

    private fun hasAnyRunningDevice(): Boolean {
        return roomState.lightOn || roomState.acOn || roomState.purifierOn
    }

    private fun countRunningDevices(): Int {
        var count = 0
        if (roomState.lightOn) count++
        if (roomState.acOn) count++
        if (roomState.curtainState == CurtainState.OPEN) count++
        if (roomState.purifierOn) count++
        return count
    }

    private fun renderAll() {
        isUpdatingUi = true
        renderOverviewAndBottomBar()
        renderLightCard()
        renderAcCard()
        renderCurtainCard()
        renderPurifierCard()
        isUpdatingUi = false
    }

    private fun renderOverviewAndBottomBar() {
        binding.tvEnvTemp.text = "${roomState.envTemp}°C"
        binding.tvEnvHumidity.text = "${roomState.envHumidity}%"
        binding.tvEnvPm25.text = roomState.pm25Text
        binding.tvOnlineBadge.text = "${roomState.totalOnlineDevices} 台设备在线"

        val activeCount = countRunningDevices()
        binding.tvEnvActiveCount.text = "$activeCount/${roomState.totalOnlineDevices} 开启"

        if (hasAnyRunningDevice()) {
            binding.tvBottomSummary.text = "当前 $activeCount 台设备运行中"
            binding.btnMasterSwitch.setBackgroundResource(R.drawable.bg_master_btn_off)
            binding.tvMasterBtnText.text = "一键全关"
        } else {
            binding.tvBottomSummary.text = "客厅设备已全部待机"
            binding.btnMasterSwitch.setBackgroundResource(R.drawable.bg_master_btn_on)
            binding.tvMasterBtnText.text = "一键全开"
        }
    }

    private fun renderLightCard() {
        val isOn = roomState.lightOn
        binding.switchLight.isChecked = isOn
        binding.seekLightBrightness.progress = if (isOn) roomState.lightBrightness else 0
        binding.tvLightBrightnessVal.text = if (isOn) "${roomState.lightBrightness}%" else "0%"
        binding.tvLightStatus.text = if (isOn) "已开启 · 暖白光" else "已关闭"

        binding.cardLight.setBackgroundResource(
            if (isOn) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.ivLightIcon.setBackgroundResource(
            if (isOn) R.drawable.bg_icon_circle_amber else R.drawable.bg_icon_circle_muted
        )
        binding.ivLightIcon.setColorFilter(
            ContextCompat.getColor(this, if (isOn) R.color.accent_amber else R.color.text_muted)
        )
    }

    private fun renderAcCard() {
        val isOn = roomState.acOn
        binding.switchAc.isChecked = isOn
        binding.tvAcTemp.text = "${roomState.acTargetTemp}°C"
        binding.tvAcTemp.setTextColor(
            ContextCompat.getColor(this, if (isOn) R.color.text_primary else R.color.text_muted)
        )
        binding.tvAcStatus.text = if (isOn) "制冷模式 · 运行中" else "已关闭"

        binding.cardAc.setBackgroundResource(
            if (isOn) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.ivAcIcon.setBackgroundResource(
            if (isOn) R.drawable.bg_icon_circle_blue else R.drawable.bg_icon_circle_muted
        )
        binding.ivAcIcon.setColorFilter(
            ContextCompat.getColor(this, if (isOn) R.color.accent_blue else R.color.text_muted)
        )
    }

    private fun renderCurtainCard() {
        val state = roomState.curtainState
        binding.tvCurtainBadge.text = state.label
        binding.tvCurtainStatus.text = "当前状态：${state.label}"

        updateSegmentButton(binding.btnCurtainOpen, state == CurtainState.OPEN)
        updateSegmentButton(binding.btnCurtainPause, state == CurtainState.PAUSE)
        updateSegmentButton(binding.btnCurtainClose, state == CurtainState.CLOSE)
    }

    private fun renderPurifierCard() {
        val isOn = roomState.purifierOn
        binding.switchPurifier.isChecked = isOn
        binding.tvPurifierStatus.text = if (isOn) {
            "运行中 · ${roomState.purifierGear.label}"
        } else {
            "已关闭"
        }

        binding.cardPurifier.setBackgroundResource(
            if (isOn) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.ivPurifierIcon.setBackgroundResource(
            if (isOn) R.drawable.bg_icon_circle_emerald else R.drawable.bg_icon_circle_muted
        )
        binding.ivPurifierIcon.setColorFilter(
            ContextCompat.getColor(this, if (isOn) R.color.accent_emerald else R.color.text_muted)
        )

        updateSegmentButton(binding.btnPurifierAuto, isOn && roomState.purifierGear == PurifierGear.AUTO)
        updateSegmentButton(binding.btnPurifierSilent, isOn && roomState.purifierGear == PurifierGear.SILENT)
        updateSegmentButton(binding.btnPurifierTurbo, isOn && roomState.purifierGear == PurifierGear.TURBO)
    }

    private fun updateSegmentButton(view: TextView, isActive: Boolean) {
        view.setBackgroundResource(
            if (isActive) R.drawable.bg_pill_button_active else R.drawable.bg_pill_button_inactive
        )
        view.setTextColor(
            ContextCompat.getColor(this, if (isActive) R.color.text_on_dark else R.color.text_primary)
        )
    }

    /**
     * 快捷场景横向适配器
     */
    inner class SceneModeAdapter(
        private val items: List<SceneMode>,
        private val onClick: (SceneMode) -> Unit
    ) : RecyclerView.Adapter<SceneModeAdapter.SceneViewHolder>() {

        inner class SceneViewHolder(val itemBinding: ItemSceneModeBinding) :
            RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SceneViewHolder {
            val itemBinding = ItemSceneModeBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return SceneViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: SceneViewHolder, position: Int) {
            val item = items[position]
            val context = holder.itemView.context

            holder.itemBinding.tvSceneName.text = item.name
            holder.itemBinding.ivSceneIcon.setImageResource(item.iconRes)

            if (item.isSelected) {
                holder.itemBinding.layoutSceneRoot.setBackgroundResource(R.drawable.bg_scene_selected)
                holder.itemBinding.tvSceneName.setTextColor(
                    ContextCompat.getColor(context, R.color.text_on_dark)
                )
                holder.itemBinding.ivSceneIcon.setColorFilter(
                    ContextCompat.getColor(context, R.color.text_on_dark)
                )
            } else {
                holder.itemBinding.layoutSceneRoot.setBackgroundResource(R.drawable.bg_scene_unselected)
                holder.itemBinding.tvSceneName.setTextColor(
                    ContextCompat.getColor(context, R.color.text_primary)
                )
                holder.itemBinding.ivSceneIcon.setColorFilter(
                    ContextCompat.getColor(context, R.color.text_primary)
                )
            }

            holder.itemView.setOnClickListener {
                onClick(item)
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
