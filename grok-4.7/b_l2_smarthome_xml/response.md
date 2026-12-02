**设计思路：**
本设计采用冷调科技蓝绿配色方案，营造智能家居高端科技氛围。顶部环境概览卡片展示实时数据并合理留白，场景栏横向滑动实现快捷切换并高亮联动设备状态。核心设备控制采用RecyclerView双列网格，通过条件可见控件实现开关、滑块、按钮等交互，提升操作流畅性。底部添加全局一键开关以统一控制所有设备状态，确保页面完整精致。

**res/values/colors.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_color">#F0F4F8</color>
    <color name="card_color">#FFFFFF</color>
    <color name="text_primary">#333333</color>
    <color name="text_secondary">#666666</color>
    <color name="accent_blue">#2196F3</color>
    <color name="accent_green">#4CAF50</color>
</resources>
```

**res/drawable/card_background.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFFFFF" />
    <cornerradius android:radius="16dp" />
    <stroke android:width="1dp" android:color="#E0E0E0" />
</shape>
```

**res/drawable/scene_selector.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape>
            <solid android:color="#2196F3" />
            <cornerradius android:radius="8dp" />
        </shape>
    </item>
    <item android:state_selected="false">
        <shape>
            <solid android:color="#FFFFFF" />
            <cornerradius android:radius="8dp" />
            <stroke android:width="1dp" android:color="#E0E0E0" />
        </shape>
    </item>
</selector>
```

**res/layout/activity_main.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_color"
    android:padding="16dp">

    <!-- 顶部环境概览区域 -->
    <androidx.cardview.widget.CardView
        android:id="@+id/overview_card"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        app:cardElevation="4dp"
        app:cardBackgroundColor="@color/card_color"
        app:cardCornerRadius="16dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:padding="16dp">
            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical">
                <TextView
                    android:text="24°C"
                    android:textSize="32sp"
                    android:textColor="@color/accent_blue"
                    android:textStyle="bold" />
                <TextView
                    android:text="温度"
                    android:textSize="14sp"
                    android:textColor="@color/text_secondary" />
            </LinearLayout>
            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical">
                <TextView
                    android:text="52%"
                    android:textSize="32sp"
                    android:textColor="@color/accent_green"
                    android:textStyle="bold" />
                <TextView
                    android:text="湿度"
                    android:textSize="14sp"
                    android:textColor="@color/text_secondary" />
            </LinearLayout>
            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical">
                <TextView
                    android:text="优"
                    android:textSize="32sp"
                    android:textColor="@color/accent_green"
                    android:textStyle="bold" />
                <TextView
                    android:text="PM2.5"
                    android:textSize="14sp"
                    android:textColor="@color/text_secondary" />
            </LinearLayout>
            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical">
                <TextView
                    android:text="8"
                    android:textSize="32sp"
                    android:textColor="@color/accent_blue"
                    android:textStyle="bold" />
                <TextView
                    android:text="设备"
                    android:textSize="14sp"
                    android:textColor="@color/text_secondary" />
            </LinearLayout>
        </LinearLayout>
    </androidx.cardview.widget.CardView>

    <!-- 快捷场景模式横向切换栏 -->
    <HorizontalScrollView
        android:id="@+id/scenes_scroll"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:scrollbars="none"
        app:layout_constraintTop_toBottomOf="@id/overview_card"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="16dp">
        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:paddingHorizontal="8dp">
            <Button
                android:id="@+id/scene_home"
                android:text="回家"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/scene_selector"
                android:textColor="#333333"
                android:textSize="14sp"
                android:paddingHorizontal="16dp"
                android:paddingVertical="8dp" />
            <Button
                android:id="@+id/scene_movie"
                android:text="观影"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/scene_selector"
                android:textColor="#333333"
                android:textSize="14sp"
                android:paddingHorizontal="16dp"
                android:paddingVertical="8dp"
                android:layout_marginStart="8dp" />
            <Button
                android:id="@+id/scene_guest"
                android:text="会客"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/scene_selector"
                android:textColor="#333333"
                android:textSize="14sp"
                android:paddingHorizontal="16dp"
                android:paddingVertical="8dp"
                android:layout_marginStart="8dp" />
            <Button
                android:id="@+id/scene_sleep"
                android:text="睡眠"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/scene_selector"
                android:textColor="#333333"
                android:textSize="14sp"
                android:paddingHorizontal="16dp"
                android:paddingVertical="8dp"
                android:layout_marginStart="8dp" />
        </LinearLayout>
    </HorizontalScrollView>

    <!-- 核心设备控制双列网格 -->
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/devices_recycler"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        app:layout_constraintTop_toBottomOf="@id/scenes_scroll"
        app:layout_constraintBottom_toTopOf="@id/bottom_card"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="16dp" />

    <!-- 底部快捷操作栏 -->
    <androidx.cardview.widget.CardView
        android:id="@+id/bottom_card"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        app:cardElevation="4dp"
        app:cardBackgroundColor="@color/card_color"
        app:cardCornerRadius="16dp"
        app:layout_constraintTop_toBottomOf="@id/devices_recycler"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="16dp">
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:padding="16dp">
            <Button
                android:id="@+id/global_switch"
                android:text="一键总开关"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="@drawable/scene_selector"
                android:textColor="#FFFFFF"
                android:textSize="16sp"
                android:paddingVertical="12dp" />
        </LinearLayout>
    </androidx.cardview.widget.CardView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

**res/layout/item_device.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.cardview.widget.CardView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="@drawable/card_background"
    app:cardElevation="2dp"
    app:cardCornerRadius="12dp">
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="12dp">
        <!-- 设备图标和名称 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal">
            <TextView
                android:id="@+id/device_icon"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:text="💡"
                android:textSize="40sp"
                android:gravity="center" />
            <TextView
                android:id="@+id/device_name"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:text="主灯"
                android:textSize="18sp"
                android:textColor="#333333"
                android:textStyle="bold"
                android:layout_marginStart="8dp"
                android:gravity="center_vertical" />
        </LinearLayout>

        <!-- 主灯控制 -->
        <LinearLayout
            android:id="@+id/lamp_controls"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:layout_marginTop="12dp">
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal">
                <Switch
                    android:id="@+id/switch_main"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1" />
                <SeekBar
                    android:id="@+id/brightness_slider"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="2" />
            </LinearLayout>
            <TextView
                android:id="@+id/brightness_text"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="70%"
                android:textSize="14sp"
                android:textColor="#666666"
                android:gravity="center" />
        </LinearLayout>

        <!-- 空调控制 -->
        <LinearLayout
            android:id="@+id/ac_controls"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:layout_marginTop="12dp"
            android:visibility="gone">
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:gravity="center">
                <Button
                    android:id="@+id/ac_minus"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="-"
                    android:textSize="20sp" />
                <TextView
                    android:id="@+id/ac_temp"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="24"
                    android:textSize="24sp"
                    android:textColor="#333333"
                    android:textStyle="bold" />
                <Button
                    android:id="@+id/ac_plus"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="+"
                    android:textSize="20sp" />
            </LinearLayout>
            <Switch
                android:id="@+id/switch_ac"
                android:layout_width="match_parent"
                android:layout_height="wrap_content" />
        </LinearLayout>

        <!-- 电动窗帘控制 -->
        <LinearLayout
            android:id="@+id/curtain_controls"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:layout_marginTop="12dp"
            android:visibility="gone">
            <TextView
                android:id="@+id/curtain_label"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="电动窗帘"
                android:textSize="14sp"
                android:textColor="#666666" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal">
                <Button
                    android:id="@+id/curtain_open"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="打开"
                    android:textSize="14sp"
                    android:padding="8dp" />
                <Button
                    android:id="@+id/curtain_close"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="关闭"
                    android:textSize="14sp"
                    android:padding="8dp"
                    android:layout_marginStart="4dp" />
                <Button
                    android:id="@+id/curtain_pause"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="暂停"
                    android:textSize="14sp"
                    android:padding="8dp"
                    android:layout_marginStart="4dp" />
            </LinearLayout>
        </LinearLayout>

        <!-- 空气净化器控制 -->
        <LinearLayout
            android:id="@+id/purifier_controls"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:layout_marginTop="12dp"
            android:visibility="gone">
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:gravity="center">
                <Switch
                    android:id="@+id/switch_purifier"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1" />
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="2"
                    android:orientation="horizontal"
                    android:gravity="end">
                    <Button
                        android:id="@+id/purifier_mode_auto"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="自动"
                        android:textSize="12sp"
                        android:padding="4dp" />
                    <Button
                        android:id="@+id/purifier_mode_eco"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="节能"
                        android:textSize="12sp"
                        android:padding="4dp"
                        android:layout_marginStart="4dp" />
                    <Button
                        android:id="@+id/purifier_mode_max"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="强力"
                        android:textSize="12sp"
                        android:padding="4dp"
                        android:layout_marginStart="4dp" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>
</androidx.cardview.widget.CardView>
```

**MainActivity.kt**
```kotlin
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
```