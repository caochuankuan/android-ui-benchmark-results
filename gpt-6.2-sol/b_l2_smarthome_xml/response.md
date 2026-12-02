页面以暖白为底、深青为主色，顶部用一块紧凑的环境概览集中展示温湿度、空气质量和在线设备数。四个场景横向排列，选中后会一次性应用设备预设；手动调整设备后则取消场景高亮，避免把自定义状态误标为预设。设备采用双列布局，底部固定全局按钮；一键关闭会关闭三台电器并合上窗帘，同时保留亮度、目标温度和净化档位。所有数据均为本地 Mock，四台设备始终在线，页面状态可在旋转屏幕后恢复。

以下是一个独立的 `app` 模块，使用 JDK 17、Gradle 8.9 和 Android SDK 35，最低支持 Android 11。当前未运行 Gradle 或模拟器验证。

**`settings.gradle.kts`**
```kotlin
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = "LivingRoom"
include(":app")
```

**`app/build.gradle.kts`**
```kotlin
plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
}
android {
    namespace = "com.example.livingroom"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.livingroom"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures { viewBinding = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { implementation("androidx.constraintlayout:constraintlayout:2.2.0") }
```

**`gradle.properties`**
```properties
android.useAndroidX=true
```

**`app/src/main/AndroidManifest.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:label="客厅控制中心" android:theme="@style/Theme.LivingRoom">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**`app/src/main/res/values/colors.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="canvas">#F5F6F2</color>
    <color name="surface">#FFFFFF</color>
    <color name="ink">#182822</color>
    <color name="muted">#4D6157</color>
    <color name="outline">#D9E1DA</color>
    <color name="pine">#173F35</color>
    <color name="accent">#17664F</color>
    <color name="mint">#D5EDE1</color>
    <color name="lime">#E3EDAE</color>
    <color name="press">#2417664F</color>
    <color name="press_light">#30FFFFFF</color>
</resources>
```

**`app/src/main/res/values/styles.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.LivingRoom" parent="@android:style/Theme.Material.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:colorAccent">@color/accent</item>
        <item name="android:windowBackground">@color/canvas</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:windowLightNavigationBar">true</item>
    </style>
    <style name="SectionTitle">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_marginTop">20dp</item>
        <item name="android:layout_marginBottom">8dp</item>
        <item name="android:accessibilityHeading">true</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">18sp</item>
        <item name="android:textStyle">bold</item>
    </style>
    <style name="Metric">
        <item name="android:layout_width">0dp</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_weight">1</item>
        <item name="android:layout_marginEnd">6dp</item>
        <item name="android:textColor">@color/mint</item>
        <item name="android:textSize">12sp</item>
        <item name="android:lineSpacingExtra">4dp</item>
    </style>
    <style name="DeviceCard">
        <item name="android:layout_width">0dp</item>
        <item name="android:layout_height">match_parent</item>
        <item name="android:layout_weight">1</item>
        <item name="android:orientation">vertical</item>
        <item name="android:background">@drawable/bg_card</item>
        <item name="android:padding">10dp</item>
    </style>
    <style name="DeviceTitle">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:accessibilityHeading">true</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">16sp</item>
        <item name="android:textStyle">bold</item>
    </style>
    <style name="DeviceValue">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:minHeight">32dp</item>
        <item name="android:gravity">center_vertical</item>
        <item name="android:textColor">@color/muted</item>
        <item name="android:textSize">14sp</item>
    </style>
    <style name="PowerSwitch">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:minHeight">48dp</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">14sp</item>
    </style>
    <style name="ControlButton" parent="@android:style/Widget.Material.Button">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:minWidth">48dp</item>
        <item name="android:minHeight">48dp</item>
        <item name="android:paddingStart">4dp</item>
        <item name="android:paddingEnd">4dp</item>
        <item name="android:paddingTop">4dp</item>
        <item name="android:paddingBottom">4dp</item>
        <item name="android:background">@drawable/bg_control</item>
        <item name="android:backgroundTint">@null</item>
        <item name="android:stateListAnimator">@null</item>
        <item name="android:textAllCaps">false</item>
        <item name="android:letterSpacing">0</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">14sp</item>
    </style>
    <style name="SceneButton" parent="ControlButton">
        <item name="android:layout_width">wrap_content</item>
        <item name="android:minWidth">72dp</item>
        <item name="android:layout_marginEnd">8dp</item>
        <item name="android:paddingStart">12dp</item>
        <item name="android:paddingEnd">12dp</item>
    </style>
</resources>
```

**`app/src/main/res/drawable/bg_card.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface" />
    <stroke android:width="1dp" android:color="@color/outline" />
    <corners android:radius="8dp" />
</shape>
```

**`app/src/main/res/drawable/bg_environment.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/pine" />
    <corners android:radius="8dp" />
</shape>
```

**`app/src/main/res/drawable/bg_control.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="@color/press">
    <item>
        <selector>
            <item android:state_enabled="false">
                <shape>
                    <solid android:color="@color/canvas" />
                    <corners android:radius="8dp" />
                </shape>
            </item>
            <item android:state_selected="true">
                <shape>
                    <solid android:color="@color/mint" />
                    <stroke android:width="1dp" android:color="@color/accent" />
                    <corners android:radius="8dp" />
                </shape>
            </item>
            <item android:drawable="@drawable/bg_card" />
        </selector>
    </item>
</ripple>
```

**`app/src/main/res/drawable/bg_primary.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="@color/press_light">
    <item>
        <shape>
            <solid android:color="@color/pine" />
            <corners android:radius="8dp" />
        </shape>
    </item>
</ripple>
```

**`app/src/main/res/layout/activity_main.xml`**

设备数量固定，网格直接定义在页面布局中，不需要列表适配器或 `item_xxx.xml`。

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/canvas"
    tools:context=".MainActivity">

    <ScrollView
        android:id="@+id/content_scroll"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:fillViewport="true"
        android:clipToPadding="false"
        app:layout_constraintWidth_max="640dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toTopOf="@id/footer"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="16dp"
            android:paddingTop="16dp"
            android:paddingEnd="16dp"
            android:paddingBottom="16dp">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="智能家居"
                android:textColor="@color/accent"
                android:textSize="13sp"
                android:textStyle="bold" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="12dp"
                android:accessibilityHeading="true"
                android:text="客厅控制中心"
                android:textColor="@color/ink"
                android:textSize="28sp"
                android:textStyle="bold" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_environment"
                android:orientation="vertical"
                android:padding="14dp">

                <TextView
                    android:id="@+id/temperature"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:textColor="@color/surface"
                    android:textSize="34sp"
                    android:textStyle="bold"
                    tools:text="24°C" />

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="室内温度"
                    android:importantForAccessibility="no"
                    android:textColor="@color/mint"
                    android:textSize="12sp" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:baselineAligned="false"
                    android:orientation="horizontal">

                    <TextView android:id="@+id/humidity" style="@style/Metric"
                        tools:text="相对湿度\n52%" />
                    <TextView android:id="@+id/air_quality" style="@style/Metric"
                        tools:text="空气质量\nPM2.5 优" />
                    <TextView android:id="@+id/online_count" style="@style/Metric"
                        android:textColor="@color/lime" tools:text="在线设备\n4 台" />
                </LinearLayout>
            </LinearLayout>

            <TextView style="@style/SectionTitle" android:text="快捷场景" />

            <HorizontalScrollView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:scrollbars="none">

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <Button android:id="@+id/scene_home" style="@style/SceneButton"
                        android:text="回家" tools:backgroundTint="@color/mint" />
                    <Button android:id="@+id/scene_movie" style="@style/SceneButton"
                        android:text="观影" />
                    <Button android:id="@+id/scene_guest" style="@style/SceneButton"
                        android:text="会客" />
                    <Button android:id="@+id/scene_sleep" style="@style/SceneButton"
                        android:layout_marginEnd="0dp" android:text="睡眠" />
                </LinearLayout>
            </HorizontalScrollView>

            <TextView style="@style/SectionTitle" android:text="设备控制" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <LinearLayout style="@style/DeviceCard" android:layout_marginEnd="8dp">
                    <TextView style="@style/DeviceTitle" android:text="主灯" />
                    <Switch android:id="@+id/light_power" style="@style/PowerSwitch"
                        android:text="电源" android:contentDescription="主灯电源" tools:checked="true" />
                    <TextView android:id="@+id/brightness_value" style="@style/DeviceValue"
                        tools:text="亮度 72%" />
                    <SeekBar
                        android:id="@+id/brightness"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:minHeight="48dp"
                        android:min="1"
                        android:max="100"
                        android:paddingStart="8dp"
                        android:paddingEnd="8dp"
                        android:contentDescription="主灯亮度"
                        tools:progress="72" />
                </LinearLayout>

                <LinearLayout style="@style/DeviceCard">
                    <TextView style="@style/DeviceTitle" android:text="空调" />
                    <Switch android:id="@+id/ac_power" style="@style/PowerSwitch"
                        android:text="电源" android:contentDescription="空调电源" tools:checked="true" />
                    <TextView android:id="@+id/ac_target" style="@style/DeviceValue"
                        android:accessibilityLiveRegion="polite" tools:text="目标 24°C" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal">
                        <Button android:id="@+id/ac_minus" style="@style/ControlButton"
                            android:layout_width="0dp" android:layout_weight="1"
                            android:layout_marginEnd="4dp" android:text="−"
                            android:contentDescription="降低空调目标温度" />
                        <Button android:id="@+id/ac_plus" style="@style/ControlButton"
                            android:layout_width="0dp" android:layout_weight="1"
                            android:text="+" android:contentDescription="升高空调目标温度" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <LinearLayout style="@style/DeviceCard" android:layout_marginEnd="8dp">
                    <TextView style="@style/DeviceTitle" android:text="电动窗帘" />
                    <TextView android:id="@+id/curtain_state" style="@style/DeviceValue"
                        android:accessibilityLiveRegion="polite" tools:text="已打开" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal">
                        <Button android:id="@+id/curtain_open" style="@style/ControlButton"
                            android:layout_width="0dp" android:layout_weight="1"
                            android:layout_marginEnd="4dp" android:text="开"
                            android:contentDescription="打开窗帘" />
                        <Button android:id="@+id/curtain_close" style="@style/ControlButton"
                            android:layout_width="0dp" android:layout_weight="1" android:text="合"
                            android:contentDescription="合上窗帘" />
                    </LinearLayout>

                    <Button android:id="@+id/curtain_pause" style="@style/ControlButton"
                        android:layout_marginTop="4dp" android:text="暂停"
                        android:contentDescription="暂停窗帘" />
                </LinearLayout>

                <LinearLayout style="@style/DeviceCard">
                    <TextView style="@style/DeviceTitle" android:text="空气净化器" />
                    <Switch android:id="@+id/purifier_power" style="@style/PowerSwitch"
                        android:text="电源" android:contentDescription="空气净化器电源" tools:checked="true" />
                    <TextView android:id="@+id/purifier_level" style="@style/DeviceValue"
                        android:accessibilityLiveRegion="polite" tools:text="当前档位：自动" />
                    <Button android:id="@+id/purifier_mode" style="@style/ControlButton"
                        android:text="切换档位" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>
    </ScrollView>

    <LinearLayout
        android:id="@+id/footer"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingStart="16dp"
        android:paddingEnd="16dp"
        android:paddingBottom="8dp"
        app:layout_constraintWidth_max="640dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <View android:layout_width="match_parent" android:layout_height="1dp"
            android:layout_marginBottom="8dp" android:background="@color/outline"
            android:importantForAccessibility="no" />

        <Button
            android:id="@+id/global_power"
            style="@style/ControlButton"
            android:background="@drawable/bg_primary"
            android:textColor="@color/surface"
            tools:text="一键关闭" />
    </LinearLayout>
</androidx.constraintlayout.widget.ConstraintLayout>
```

**`app/src/main/java/com/example/livingroom/MainActivity.kt`**
```kotlin
package com.example.livingroom

import android.app.Activity
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.SeekBar
import com.example.livingroom.databinding.ActivityMainBinding

class MainActivity : Activity() {

    private data class Environment(
        val temperature: Int,
        val humidity: Int,
        val airQuality: String,
        val onlineDevices: Int
    )

    private enum class Curtain(val label: String) {
        OPEN("已打开"), CLOSED("已合上"), PAUSED("已暂停")
    }

    private enum class Fan(val label: String) {
        AUTO("自动"), LOW("低"), MEDIUM("中"), HIGH("高");

        fun next(): Fan = entries[(ordinal + 1) % entries.size]
    }

    private data class Devices(
        val lightOn: Boolean,
        val brightness: Int,
        val acOn: Boolean,
        val targetTemp: Int,
        val curtain: Curtain,
        val purifierOn: Boolean,
        val fan: Fan
    ) {
        // 暂停的窗帘也纳入全关操作，确保全关后窗帘一定合上。
        val needsShutdown: Boolean
            get() = lightOn || acOn || purifierOn || curtain != Curtain.CLOSED
    }

    private enum class Scene(val preset: Devices) {
        HOME(Devices(true, 72, true, 24, Curtain.OPEN, true, Fan.AUTO)),
        MOVIE(Devices(true, 18, true, 24, Curtain.CLOSED, false, Fan.AUTO)),
        GUEST(Devices(true, 95, true, 23, Curtain.OPEN, true, Fan.MEDIUM)),
        SLEEP(Devices(false, 12, true, 26, Curtain.CLOSED, true, Fan.LOW))
    }

    private lateinit var binding: ActivityMainBinding
    private val environment = Environment(24, 52, "优", 4)
    private var selectedScene: Scene? = Scene.HOME
    private var devices = Scene.HOME.preset
    private var rendering = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setDecorFitsSystemWindows(false)
        window.insetsController?.setSystemBarsAppearance(
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        binding.root.setOnApplyWindowInsetsListener { view, insets ->
            val safe = insets.getInsets(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
            )
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        setContentView(binding.root)
        binding.root.requestApplyInsets()

        if (savedInstanceState != null) {
            devices = with(savedInstanceState) {
                Devices(
                    getBoolean("lightOn"),
                    getInt("brightness").coerceIn(1, 100),
                    getBoolean("acOn"),
                    getInt("targetTemp").coerceIn(MIN_TEMP, MAX_TEMP),
                    Curtain.entries.getOrElse(getInt("curtain")) { Curtain.CLOSED },
                    getBoolean("purifierOn"),
                    Fan.entries.getOrElse(getInt("fan")) { Fan.AUTO }
                )
            }
            selectedScene = Scene.entries.getOrNull(savedInstanceState.getInt("scene", -1))
        }

        renderEnvironment()
        bindControls()
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        with(outState) {
            putBoolean("lightOn", devices.lightOn)
            putInt("brightness", devices.brightness)
            putBoolean("acOn", devices.acOn)
            putInt("targetTemp", devices.targetTemp)
            putInt("curtain", devices.curtain.ordinal)
            putBoolean("purifierOn", devices.purifierOn)
            putInt("fan", devices.fan.ordinal)
            putInt("scene", selectedScene?.ordinal ?: -1)
        }
        super.onSaveInstanceState(outState)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        // 系统还会恢复控件自身的值，阻止它们反向覆盖已恢复的设备状态。
        rendering = true
        try {
            super.onRestoreInstanceState(savedInstanceState)
        } finally {
            rendering = false
        }
        render()
    }

    private fun renderEnvironment() = with(binding) {
        temperature.text = "${environment.temperature}°C"
        temperature.contentDescription = "室内温度 ${environment.temperature} 摄氏度"
        humidity.text = "相对湿度\n${environment.humidity}%"
        airQuality.text = "空气质量\nPM2.5 ${environment.airQuality}"
        onlineCount.text = "在线设备\n${environment.onlineDevices} 台"
    }

    private fun sceneButtons() = with(binding) {
        listOf(
            Scene.HOME to sceneHome,
            Scene.MOVIE to sceneMovie,
            Scene.GUEST to sceneGuest,
            Scene.SLEEP to sceneSleep
        )
    }

    private fun bindControls() = with(binding) {
        sceneButtons().forEach { (scene, button) ->
            button.setOnClickListener {
                selectedScene = scene
                devices = scene.preset
                render()
            }
        }

        lightPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) updateDevices(devices.copy(lightOn = checked))
        }
        acPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) updateDevices(devices.copy(acOn = checked))
        }
        purifierPower.setOnCheckedChangeListener { _, checked ->
            if (!rendering) updateDevices(devices.copy(purifierOn = checked))
        }

        brightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(view: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser && !rendering && devices.lightOn) {
                    updateDevices(devices.copy(brightness = progress))
                }
            }

            override fun onStartTrackingTouch(view: SeekBar) = Unit
            override fun onStopTrackingTouch(view: SeekBar) = Unit
        })

        acMinus.setOnClickListener { adjustTemperature(-1) }
        acPlus.setOnClickListener { adjustTemperature(1) }

        curtainOpen.setOnClickListener { updateDevices(devices.copy(curtain = Curtain.OPEN)) }
        curtainClose.setOnClickListener { updateDevices(devices.copy(curtain = Curtain.CLOSED)) }
        curtainPause.setOnClickListener { updateDevices(devices.copy(curtain = Curtain.PAUSED)) }

        purifierMode.setOnClickListener {
            updateDevices(devices.copy(fan = devices.fan.next()))
        }

        globalPower.setOnClickListener {
            val turnOn = !devices.needsShutdown
            updateDevices(
                devices.copy(
                    lightOn = turnOn,
                    acOn = turnOn,
                    curtain = if (turnOn) Curtain.OPEN else Curtain.CLOSED,
                    purifierOn = turnOn
                )
            )
        }
    }

    private fun adjustTemperature(delta: Int) {
        if (!devices.acOn) return
        val target = (devices.targetTemp + delta).coerceIn(MIN_TEMP, MAX_TEMP)
        updateDevices(devices.copy(targetTemp = target))
    }

    private fun updateDevices(next: Devices) {
        if (next == devices) return
        devices = next
        selectedScene = null
        render()
    }

    private fun render() = with(binding) {
        rendering = true
        try {
            sceneButtons().forEach { (scene, button) ->
                button.isSelected = selectedScene == scene
            }

            lightPower.isChecked = devices.lightOn
            brightness.isEnabled = devices.lightOn
            if (brightness.progress != devices.brightness) brightness.progress = devices.brightness
            brightnessValue.text = "亮度 ${devices.brightness}%"

            acPower.isChecked = devices.acOn
            acTarget.text = "目标 ${devices.targetTemp}°C"
            acMinus.isEnabled = devices.acOn && devices.targetTemp > MIN_TEMP
            acPlus.isEnabled = devices.acOn && devices.targetTemp < MAX_TEMP

            curtainState.text = devices.curtain.label
            curtainOpen.isSelected = devices.curtain == Curtain.OPEN
            curtainClose.isSelected = devices.curtain == Curtain.CLOSED
            curtainPause.isSelected = devices.curtain == Curtain.PAUSED

            purifierPower.isChecked = devices.purifierOn
            purifierMode.isEnabled = devices.purifierOn
            purifierLevel.text = if (devices.purifierOn) {
                "当前档位：${devices.fan.label}"
            } else {
                "预设档位：${devices.fan.label}"
            }

            globalPower.text = if (devices.needsShutdown) "一键关闭" else "一键开启"
        } finally {
            rendering = false
        }
    }

    private companion object {
        const val MIN_TEMP = 16
        const val MAX_TEMP = 30
    }
}
```