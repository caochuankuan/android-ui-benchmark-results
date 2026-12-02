页面采用深青色环境概览、浅色设备卡片和珊瑚色操作强调：重要状态先扫一眼就能读到，设备控制则保持清晰的双列布局。场景切换会加载各自的设备默认状态；手动调整会保留在当前场景中，切回时不会丢失。底部一键操作控制所有设备的供电状态，窗帘在关闭时归位。

以下代码使用 `com.example.smarthome` 作为项目包名。项目需开启 ViewBinding；布局仅使用 Android 原生 View，无需额外 UI 依赖。

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#F4F7F6</color>
    <color name="surface">#FFFFFF</color>
    <color name="forest">#183D3A</color>
    <color name="forest_soft">#2B514D</color>
    <color name="ink">#19312F</color>
    <color name="muted">#71817E</color>
    <color name="line">#E4EBE8</color>
    <color name="control_idle">#EDF2F0</color>
    <color name="coral">#F28B70</color>
    <color name="coral_dark">#A84931</color>
    <color name="white">#FFFFFF</color>
</resources>
```

### `res/drawable/bg_overview.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/forest" />
    <corners android:radius="22dp" />
</shape>
```

### `res/drawable/bg_overview_metric.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/forest_soft" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_device_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface" />
    <stroke android:width="1dp" android:color="@color/line" />
    <corners android:radius="18dp" />
</shape>
```

### `res/drawable/bg_control_idle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/control_idle" />
    <corners android:radius="10dp" />
</shape>
```

### `res/drawable/bg_control_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/forest" />
    <corners android:radius="10dp" />
</shape>
```

### `res/drawable/bg_primary_action.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/coral" />
    <corners android:radius="12dp" />
</shape>
```

### `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_background"
    android:orientation="vertical"
    tools:context=".MainActivity">

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:fillViewport="true"
        android:clipToPadding="false">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="20dp"
            android:paddingTop="24dp"
            android:paddingEnd="20dp"
            android:paddingBottom="24dp">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="客厅"
                android:textColor="@color/ink"
                android:textSize="28sp"
                android:textStyle="bold" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="空间控制中心"
                android:textColor="@color/muted"
                android:textSize="14sp" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="22dp"
                android:background="@drawable/bg_overview"
                android:orientation="vertical"
                android:padding="20dp">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="当前环境"
                    android:textColor="#B9D2CC"
                    android:textSize="13sp" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:gravity="bottom"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="24°C"
                        android:textColor="@color/white"
                        android:textSize="42sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/onlineCount"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="7dp"
                        android:text="4 台设备在线"
                        android:textColor="#D0E3DE"
                        android:textSize="13sp"
                        tools:text="4 台设备在线" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="15dp"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:background="@drawable/bg_overview_metric"
                        android:orientation="vertical"
                        android:padding="12dp">

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="相对湿度"
                            android:textColor="#B9D2CC"
                            android:textSize="12sp" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="5dp"
                            android:text="52%"
                            android:textColor="@color/white"
                            android:textSize="18sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="10dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_overview_metric"
                        android:orientation="vertical"
                        android:padding="12dp">

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="空气质量 · PM2.5"
                            android:textColor="#B9D2CC"
                            android:textSize="12sp" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="5dp"
                            android:text="优 · 12"
                            android:textColor="@color/white"
                            android:textSize="18sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="28dp"
                android:text="快捷场景"
                android:textColor="@color/ink"
                android:textSize="18sp"
                android:textStyle="bold" />

            <HorizontalScrollView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:clipToPadding="false"
                android:fillViewport="true"
                android:scrollbars="none">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/sceneHome"
                        android:layout_width="80dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_control_selected"
                        android:gravity="center"
                        android:text="回家"
                        android:textColor="@color/white"
                        android:textSize="14sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/sceneMovie"
                        android:layout_width="80dp"
                        android:layout_height="44dp"
                        android:layout_marginStart="8dp"
                        android:background="@drawable/bg_control_idle"
                        android:gravity="center"
                        android:text="观影"
                        android:textColor="@color/ink"
                        android:textSize="14sp" />

                    <TextView
                        android:id="@+id/sceneGuest"
                        android:layout_width="80dp"
                        android:layout_height="44dp"
                        android:layout_marginStart="8dp"
                        android:background="@drawable/bg_control_idle"
                        android:gravity="center"
                        android:text="会客"
                        android:textColor="@color/ink"
                        android:textSize="14sp" />

                    <TextView
                        android:id="@+id/sceneSleep"
                        android:layout_width="80dp"
                        android:layout_height="44dp"
                        android:layout_marginStart="8dp"
                        android:background="@drawable/bg_control_idle"
                        android:gravity="center"
                        android:text="睡眠"
                        android:textColor="@color/ink"
                        android:textSize="14sp" />
                </LinearLayout>
            </HorizontalScrollView>

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="28dp"
                android:text="设备控制"
                android:textColor="@color/ink"
                android:textSize="18sp"
                android:textStyle="bold" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:orientation="horizontal">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="205dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_device_card"
                    android:orientation="vertical"
                    android:padding="14dp">

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="主灯"
                        android:textColor="@color/ink"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <Switch
                        android:id="@+id/lightSwitch"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:checked="true"
                        android:text="已开启"
                        android:textColor="@color/muted"
                        android:textSize="12sp" />

                    <Space
                        android:layout_width="1dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <TextView
                        android:id="@+id/brightnessValue"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="亮度 75%"
                        android:textColor="@color/ink"
                        android:textSize="13sp"
                        tools:text="亮度 75%" />

                    <SeekBar
                        android:id="@+id/brightnessSeekBar"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:max="100"
                        android:progress="75"
                        android:progressTint="@color/coral"
                        android:thumbTint="@color/coral" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="205dp"
                    android:layout_marginStart="10dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_device_card"
                    android:orientation="vertical"
                    android:padding="14dp">

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="空调"
                        android:textColor="@color/ink"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <Switch
                        android:id="@+id/acSwitch"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:checked="true"
                        android:text="已开启"
                        android:textColor="@color/muted"
                        android:textSize="12sp" />

                    <Space
                        android:layout_width="1dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <TextView
                        android:id="@+id/acTemperature"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center"
                        android:text="25°C"
                        android:textColor="@color/ink"
                        android:textSize="24sp"
                        android:textStyle="bold"
                        tools:text="25°C" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="38dp"
                        android:layout_marginTop="8dp"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/acMinus"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_control_idle"
                            android:contentDescription="降低空调目标温度"
                            android:gravity="center"
                            android:text="−"
                            android:textColor="@color/ink"
                            android:textSize="22sp" />

                        <TextView
                            android:id="@+id/acPlus"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginStart="8dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_control_idle"
                            android:contentDescription="提高空调目标温度"
                            android:gravity="center"
                            android:text="+"
                            android:textColor="@color/ink"
                            android:textSize="22sp" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:orientation="horizontal">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="188dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_device_card"
                    android:orientation="vertical"
                    android:padding="14dp">

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="电动窗帘"
                        android:textColor="@color/ink"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/curtainStatus"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="14dp"
                        android:text="已打开"
                        android:textColor="@color/muted"
                        android:textSize="13sp"
                        tools:text="已打开" />

                    <Space
                        android:layout_width="1dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="38dp"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/curtainOpen"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_control_selected"
                            android:gravity="center"
                            android:text="开"
                            android:textColor="@color/white"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/curtainClose"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginStart="4dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_control_idle"
                            android:gravity="center"
                            android:text="合"
                            android:textColor="@color/ink"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/curtainPause"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginStart="4dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_control_idle"
                            android:gravity="center"
                            android:text="暂停"
                            android:textColor="@color/ink"
                            android:textSize="12sp" />
                    </LinearLayout>
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="188dp"
                    android:layout_marginStart="10dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_device_card"
                    android:orientation="vertical"
                    android:padding="14dp">

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="空气净化器"
                        android:textColor="@color/ink"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <Switch
                        android:id="@+id/purifierSwitch"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:checked="true"
                        android:text="已开启"
                        android:textColor="@color/muted"
                        android:textSize="12sp" />

                    <Space
                        android:layout_width="1dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="38dp"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/fanLow"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_control_selected"
                            android:gravity="center"
                            android:text="低"
                            android:textColor="@color/white"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/fanMedium"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginStart="4dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_control_idle"
                            android:gravity="center"
                            android:text="中"
                            android:textColor="@color/ink"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/fanHigh"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginStart="4dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_control_idle"
                            android:gravity="center"
                            android:text="高"
                            android:textColor="@color/ink"
                            android:textSize="13sp" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>
    </ScrollView>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@color/surface"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="20dp"
        android:paddingTop="12dp"
        android:paddingEnd="20dp"
        android:paddingBottom="12dp">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="全屋快捷操作"
                android:textColor="@color/ink"
                android:textSize="14sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/globalStatus"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="3dp"
                android:text="设备运行中"
                android:textColor="@color/muted"
                android:textSize="12sp"
                tools:text="设备运行中" />
        </LinearLayout>

        <TextView
            android:id="@+id/globalToggle"
            android:layout_width="108dp"
            android:layout_height="44dp"
            android:layout_marginStart="12dp"
            android:background="@drawable/bg_primary_action"
            android:gravity="center"
            android:text="一键关闭"
            android:textColor="@color/ink"
            android:textSize="14sp"
            android:textStyle="bold"
            tools:text="一键关闭" />
    </LinearLayout>
</LinearLayout>
```

### `MainActivity.kt`
```kotlin
package com.example.smarthome

import android.app.Activity
import android.os.Bundle
import android.widget.SeekBar
import android.widget.TextView
import com.example.smarthome.databinding.ActivityMainBinding

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private enum class Scene { HOME, MOVIE, GUEST, SLEEP }
    private enum class Curtain { OPEN, CLOSED, PAUSED }

    private data class DeviceState(
        var lightOn: Boolean,
        var brightness: Int,
        var acOn: Boolean,
        var targetTemperature: Int,
        var curtain: Curtain,
        var purifierOn: Boolean,
        var fanLevel: Int
    )

    private val sceneStates = mutableMapOf(
        Scene.HOME to DeviceState(true, 75, true, 25, Curtain.OPEN, true, 1),
        Scene.MOVIE to DeviceState(true, 25, true, 24, Curtain.CLOSED, true, 1),
        Scene.GUEST to DeviceState(true, 100, true, 24, Curtain.OPEN, true, 2),
        Scene.SLEEP to DeviceState(false, 10, true, 26, Curtain.CLOSED, true, 1)
    )

    private var selectedScene = Scene.HOME
    private var rendering = false

    private val state: DeviceState
        get() = requireNotNull(sceneStates[selectedScene])

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.statusBarColor = getColor(R.color.page_background)
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        binding.onlineCount.text = "4 台设备在线"

        binding.sceneHome.setOnClickListener { selectScene(Scene.HOME) }
        binding.sceneMovie.setOnClickListener { selectScene(Scene.MOVIE) }
        binding.sceneGuest.setOnClickListener { selectScene(Scene.GUEST) }
        binding.sceneSleep.setOnClickListener { selectScene(Scene.SLEEP) }

        binding.lightSwitch.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                state.lightOn = checked
                render()
            }
        }

        binding.brightnessSeekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser && !rendering) {
                        state.brightness = progress
                        render()
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
            }
        )

        binding.acSwitch.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                state.acOn = checked
                render()
            }
        }
        binding.acMinus.setOnClickListener {
            if (state.acOn) {
                state.targetTemperature = (state.targetTemperature - 1).coerceAtLeast(16)
                render()
            }
        }
        binding.acPlus.setOnClickListener {
            if (state.acOn) {
                state.targetTemperature = (state.targetTemperature + 1).coerceAtMost(30)
                render()
            }
        }

        binding.curtainOpen.setOnClickListener { setCurtain(Curtain.OPEN) }
        binding.curtainClose.setOnClickListener { setCurtain(Curtain.CLOSED) }
        binding.curtainPause.setOnClickListener { setCurtain(Curtain.PAUSED) }

        binding.purifierSwitch.setOnCheckedChangeListener { _, checked ->
            if (!rendering) {
                state.purifierOn = checked
                render()
            }
        }
        binding.fanLow.setOnClickListener { setFanLevel(1) }
        binding.fanMedium.setOnClickListener { setFanLevel(2) }
        binding.fanHigh.setOnClickListener { setFanLevel(3) }

        binding.globalToggle.setOnClickListener {
            val turnOn = !hasActiveDevices()
            state.lightOn = turnOn
            state.acOn = turnOn
            state.purifierOn = turnOn
            state.curtain = if (turnOn) Curtain.OPEN else Curtain.CLOSED
            render()
        }

        render()
    }

    private fun selectScene(scene: Scene) {
        selectedScene = scene
        render()
    }

    private fun setCurtain(curtain: Curtain) {
        state.curtain = curtain
        render()
    }

    private fun setFanLevel(level: Int) {
        if (state.purifierOn) {
            state.fanLevel = level
            render()
        }
    }

    private fun hasActiveDevices(): Boolean =
        state.lightOn || state.acOn || state.purifierOn || state.curtain != Curtain.CLOSED

    private fun render() {
        rendering = true
        val current = state

        setSelected(binding.sceneHome, selectedScene == Scene.HOME)
        setSelected(binding.sceneMovie, selectedScene == Scene.MOVIE)
        setSelected(binding.sceneGuest, selectedScene == Scene.GUEST)
        setSelected(binding.sceneSleep, selectedScene == Scene.SLEEP)

        binding.lightSwitch.isChecked = current.lightOn
        binding.lightSwitch.text = if (current.lightOn) "已开启" else "已关闭"
        binding.brightnessValue.text = "亮度 ${current.brightness}%"
        binding.brightnessSeekBar.progress = current.brightness
        binding.brightnessSeekBar.isEnabled = current.lightOn

        binding.acSwitch.isChecked = current.acOn
        binding.acSwitch.text = if (current.acOn) "已开启" else "已关闭"
        binding.acTemperature.text = "${current.targetTemperature}°C"
        binding.acMinus.isEnabled = current.acOn && current.targetTemperature > 16
        binding.acPlus.isEnabled = current.acOn && current.targetTemperature < 30
        binding.acMinus.alpha = if (binding.acMinus.isEnabled) 1f else 0.4f
        binding.acPlus.alpha = if (binding.acPlus.isEnabled) 1f else 0.4f

        binding.curtainStatus.text = when (current.curtain) {
            Curtain.OPEN -> "已打开"
            Curtain.CLOSED -> "已合上"
            Curtain.PAUSED -> "已暂停"
        }
        setSelected(binding.curtainOpen, current.curtain == Curtain.OPEN)
        setSelected(binding.curtainClose, current.curtain == Curtain.CLOSED)
        setSelected(binding.curtainPause, current.curtain == Curtain.PAUSED)

        binding.purifierSwitch.isChecked = current.purifierOn
        binding.purifierSwitch.text = if (current.purifierOn) "已开启" else "已关闭"
        setSelected(binding.fanLow, current.fanLevel == 1)
        setSelected(binding.fanMedium, current.fanLevel == 2)
        setSelected(binding.fanHigh, current.fanLevel == 3)
        listOf(binding.fanLow, binding.fanMedium, binding.fanHigh).forEach {
            it.isEnabled = current.purifierOn
            it.alpha = if (current.purifierOn) 1f else 0.4f
        }

        val active = hasActiveDevices()
        binding.globalStatus.text = if (active) "设备运行中" else "设备均已关闭"
        binding.globalToggle.text = if (active) "一键关闭" else "一键开启"

        rendering = false
    }

    private fun setSelected(view: TextView, selected: Boolean) {
        view.setBackgroundResource(
            if (selected) R.drawable.bg_control_selected else R.drawable.bg_control_idle
        )
        view.setTextColor(
            getColor(if (selected) R.color.white else R.color.ink)
        )
    }
}
```

项目的 `app/build.gradle.kts` 还需启用 `buildFeatures { viewBinding = true }`，并将 `namespace` 设为 `com.example.smarthome`；使用其他包名时同步修改 Kotlin 文件的包声明。