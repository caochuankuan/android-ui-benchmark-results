package com.example.smartlivingroom  // 请替换为实际包名

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smartlivingroom.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val devices = mutableListOf<Device>()
    private var currentScene = 0
    private var deviceAdapter: DeviceAdapter? = null

    data class Device(
        val name: String,
        val icon: String,
        var isOn: Boolean,
        var value: Int,  // 亮度或温度或窗帘状态(0关闭/100打开/50暂停)
        val type: Int    // 0:灯 1:空调 2:窗帘 3:净化器
    )

    inner class DeviceAdapter : RecyclerView.Adapter<DeviceAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val icon: TextView = view.findViewById(R.id.device_icon)
            val name: TextView = view.findViewById(R.id.device_name)
            val switchMain: Switch = view.findViewById(R.id.switch_main)
            val brightnessSlider: SeekBar = view.findViewById(R.id.brightness_slider)
            val brightnessText: TextView = view.findViewById(R.id.brightness_text)
            val acMinus: Button = view.findViewById(R.id.ac_minus)
            val acTemp: TextView = view.findViewById(R.id.ac_temp)
            val acPlus: Button = view.findViewById(R.id.ac_plus)
            val switchAc: Switch = view.findViewById(R.id.switch_ac)
            val curtainOpen: Button = view.findViewById(R.id.curtain_open)
            val curtainClose: Button = view.findViewById(R.id.curtain_close)
            val curtainPause: Button = view.findViewById(R.id.curtain_pause)
            val switchPurifier: Switch = view.findViewById(R.id.switch_purifier)
            val purifierAuto: Button = view.findViewById(R.id.purifier_mode_auto)
            val purifierEco: Button = view.findViewById(R.id.purifier_mode_eco)
            val purifierMax: Button = view.findViewById(R.id.purifier_mode_max)
            val lampControls: LinearLayout = view.findViewById(R.id.lamp_controls)
            val acControls: LinearLayout = view.findViewById(R.id.ac_controls)
            val curtainControls: LinearLayout = view.findViewById(R.id.curtain_controls)
            val purifierControls: LinearLayout = view.findViewById(R.id.purifier_controls)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_device, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val device = devices[position]
            holder.icon.text = device.icon
            holder.name.text = device.name

            // 隐藏所有控制
            holder.lampControls.visibility = View.GONE
            holder.acControls.visibility = View.GONE
            holder.curtainControls.visibility = View.GONE
            holder.purifierControls.visibility = View.GONE

            when (device.type) {
                0 -> { // 主灯
                    holder.lampControls.visibility = View.VISIBLE
                    holder.switchMain.isChecked = device.isOn
                    holder.brightnessSlider.progress = device.value
                    holder.brightnessText.text = "${device.value}%"
                    holder.switchMain.setOnCheckedChangeListener { _, isChecked ->
                        device.isOn = isChecked
                        holder.brightnessSlider.isEnabled = isChecked
                    }
                    holder.brightnessSlider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                            device.value = progress
                            holder.brightnessText.text = "$progress%"
                        }
                        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                    })
                }
                1 -> { // 空调
                    holder.acControls.visibility = View.VISIBLE
                    holder.switchAc.isChecked = device.isOn
                    holder.acTemp.text = "${device.value}°C"
                    holder.acMinus.setOnClickListener {
                        if (device.value > 16) {
                            device.value -= 1
                            holder.acTemp.text = "${device.value}°C"
                        }
                    }
                    holder.acPlus.setOnClickListener {
                        if (device.value < 30) {
                            device.value += 1
                            holder.acTemp.text = "${device.value}°C"
                        }
                    }
                    holder.switchAc.setOnCheckedChangeListener { _, isChecked ->
                        device.isOn = isChecked
                    }
                }
                2 -> { // 电动窗帘
                    holder.curtainControls.visibility = View.VISIBLE
                    val isOpen = device.value == 100
                    val isClose = device.value == 0
                    val isPause = device.value == 50
                    holder.curtainOpen.setBackgroundColor(if (isOpen) 0xFF2196F3.toInt() else Color.WHITE.toInt())
                    holder.curtainClose.setBackgroundColor(if (isClose) 0xFF2196F3.toInt() else Color.WHITE.toInt())
                    holder.curtainPause.setBackgroundColor(if (isPause) 0xFF2196F3.toInt() else Color.WHITE.toInt())
                    holder.curtainOpen.setTextColor(if (isOpen) Color.WHITE else Color.BLACK)
                    holder.curtainClose.setTextColor(if (isClose) Color.WHITE else Color.BLACK)
                    holder.curtainPause.setTextColor(if (isPause) Color.WHITE else Color.BLACK)
                    holder.curtainOpen.setOnClickListener {
                        device.value = 100
                        device.isOn = true
                        notifyDataSetChanged()
                    }
                    holder.curtainClose.setOnClickListener {
                        device.value = 0
                        device.isOn = false
                        notifyDataSetChanged()
                    }
                    holder.curtainPause.setOnClickListener {
                        device.value = 50
                        device.isOn = true
                        notifyDataSetChanged()
                    }
                }
                3 -> { // 空气净化器
                    holder.purifierControls.visibility = View.VISIBLE
                    holder.switchPurifier.isChecked = device.isOn
                    holder.switchPurifier.setOnCheckedChangeListener { _, isChecked ->
                        device.isOn = isChecked
                    }
                    holder.purifierAuto.setBackgroundColor(if (device.value == 0) 0xFF2196F3.toInt() else Color.WHITE.toInt())
                    holder.purifierEco.setBackgroundColor(if (device.value == 1) 0xFF2196F3.toInt() else Color.WHITE.toInt())
                    holder.purifierMax.setBackgroundColor(if (device.value == 2) 0xFF2196F3.toInt() else Color.WHITE.toInt())
                    holder.purifierAuto.setTextColor(if (device.value == 0) Color.WHITE else Color.BLACK)
                    holder.purifierEco.setTextColor(if (device.value == 1) Color.WHITE else Color.BLACK)
                    holder.purifierMax.setTextColor(if (device.value == 2) Color.WHITE else Color.BLACK)
                    holder.purifierAuto.setOnClickListener { device.value = 0; notifyDataSetChanged() }
                    holder.purifierEco.setOnClickListener { device.value = 1; notifyDataSetChanged() }
                    holder.purifierMax.setOnClickListener { device.value = 2; notifyDataSetChanged() }
                }
            }
        }

        override fun getItemCount() = devices.size
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Mock数据
        devices.apply {
            add(Device("主灯", "💡", true, 70, 0))
            add(Device("空调", "❄️", true, 24, 1))
            add(Device("窗帘", "🪟", false, 0, 2))
            add(Device("净化器", "🧹", true, 0, 3))
        }

        binding.devicesRecycler.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            deviceAdapter = DeviceAdapter()
            adapter = deviceAdapter
        }

        // 场景点击处理
        val scenes = listOf(
            binding.sceneHome,
            binding.sceneMovie,
            binding.sceneGuest,
            binding.sceneSleep
        )
        for (i in scenes.indices) {
            scenes[i].setOnClickListener {
                currentScene = i
                when (i) {
                    0 -> { // 回家
                        devices[0].isOn = true; devices[0].value = 70
                        devices[1].isOn = true; devices[1].value = 22
                        devices[2].value = 0
                        devices[3].isOn = true; devices[3].value = 0
                    }
                    1 -> { // 观影
                        devices[0].isOn = false; devices[0].value = 0
                        devices[1].isOn = true; devices[1].value = 24
                        devices[2].value = 0
                        devices[3].isOn = false; devices[3].value = 0
                    }
                    2 -> { // 会客
                        devices[0].isOn = true; devices[0].value = 50
                        devices[1].isOn = true; devices[1].value = 25
                        devices[2].value = 100
                        devices[3].isOn = true; devices[3].value = 0
                    }
                    3 -> { // 睡眠
                        devices[0].isOn = false; devices[0].value = 0
                        devices[1].isOn = true; devices[1].value = 26
                        devices[2].value = 0
                        devices[3].isOn = false; devices[3].value = 0
                    }
                }
                deviceAdapter?.notifyDataSetChanged()
                // 高亮选中
                for (j in scenes.indices) {
                    scenes[j].isSelected = (j == i)
                    scenes[j].setTextColor(if (j == i) Color.WHITE else Color.BLACK)
                }
            }
        }

        // 全局一键总开关
        binding.globalSwitch.setOnClickListener {
            val allOn = devices.all { it.isOn }
            devices.forEach { it.isOn = !allOn }
            deviceAdapter?.notifyDataSetChanged()
        }
    }
}