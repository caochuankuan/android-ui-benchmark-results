## 设计思路

采用深色科技风（深蓝灰底 + 青蓝主色 `#4FC3F7` + 琥珀点缀），营造夜间客厅氛围感；卡片统一 20dp 圆角、16dp 内边距、8~24dp 间距梯度，形成清晰的三层视觉层级（环境概览 → 场景 → 设备）。场景栏用 Chip 风格的 selector drawable 实现选中高亮，选中后联动刷新四个设备的 Mock 状态；设备卡片用 MaterialCardView 承载，滑块自定义 track/thumb 提升质感；底部固定「全屋总开关」大圆角按钮作为全局操作。全部交互在 MainActivity 通过 ViewBinding 完成，无任何省略。

---

### res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_page">#0E1420</color>
    <color name="card_bg">#1A2233</color>
    <color name="card_bg_active">#22304A</color>
    <color name="primary">#4FC3F7</color>
    <color name="primary_dark">#1E6E92</color>
    <color name="accent_amber">#FFB74D</color>
    <color name="text_primary">#F2F6FA</color>
    <color name="text_secondary">#8FA3BF</color>
    <color name="divider">#26314A</color>
    <color name="danger">#EF5350</color>
    <color name="good">#66BB6A</color>
    <color name="scene_normal_bg">#1E2840</color>
    <color name="white">#FFFFFF</color>
    <color name="black40">#66000000</color>
</resources>
```

### res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/card_bg" />
    <corners android:radius="20dp" />
    <stroke android:width="1dp" android:color="@color/divider" />
</shape>
```

### res/drawable/bg_scene_selector.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape>
            <solid android:color="@color/primary" />
            <corners android:radius="22dp" />
        </shape>
    </item>
    <item>
        <shape>
            <solid android:color="@color/scene_normal_bg" />
            <corners android:radius="22dp" />
            <stroke android:width="1dp" android:color="@color/divider" />
        </shape>
    </item>
</selector>
```

### res/drawable/bg_overview.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/card_bg" />
    <corners android:radius="24dp" />
    <stroke android:width="1dp" android:color="@color/divider" />
</shape>
```

### res/drawable/bg_button_pill.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/scene_normal_bg" />
    <corners android:radius="14dp" />
    <stroke android:width="1dp" android:color="@color/divider" />
</shape>
```

### res/drawable/bg_button_accent.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/primary_dark" />
    <corners android:radius="14dp" />
</shape>
```

### res/drawable/bg_switch_thumb.xml / bg_switch_track.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- res/drawable/bg_switch_thumb.xml -->
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape android:shape="oval">
            <solid android:color="@color/white" />
            <size android:width="20dp" android:height="20dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/text_secondary" />
            <size android:width="20dp" android:height="20dp" />
        </shape>
    </item>
</selector>
```

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- res/drawable/bg_switch_track.xml -->
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/primary" />
            <corners android:radius="12dp" />
            <size android:height="24dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/divider" />
            <corners android:radius="12dp" />
            <size android:height="24dp" />
        </shape>
    </item>
</selector>
```

### res/drawable/slider_track.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <solid android:color="@color/divider" />
            <corners android:radius="4dp" />
            <size android:height="8dp" />
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <solid android:color="@color/accent_amber" />
                <corners android:radius="4dp" />
                <size android:height="8dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

### res/drawable/slider_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/accent_amber" />
    <stroke android:width="3dp" android:color="@color/card_bg" />
    <size android:width="22dp" android:height="22dp" />
</shape>
```

### res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:fillViewport="true"
        app:layout_constraintBottom_toTopOf="@id/btn_master_switch"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="20dp">

            <TextView
                android:id="@+id/tv_title"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="客厅控制中心"
                android:textColor="@color/text_primary"
                android:textSize="22sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/tv_subtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="晚上好，欢迎回家"
                android:textColor="@color/text_secondary"
                android:textSize="13sp" />

            <!-- 环境概览 -->
            <LinearLayout
                android:id="@+id/ll_overview"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="20dp"
                android:background="@drawable/bg_overview"
                android:baselineAligned="false"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:padding="20dp">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center_horizontal"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/tv_temperature"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="24°C"
                        android:textColor="@color/text_primary"
                        android:textSize="24sp"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="温度"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <View
                    android:layout_width="1dp"
                    android:layout_height="36dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center_horizontal"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/tv_humidity"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="52%"
                        android:textColor="@color/text_primary"
                        android:textSize="24sp"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="湿度"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <View
                    android:layout_width="1dp"
                    android:layout_height="36dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center_horizontal"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/tv_air_quality"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="优"
                        android:textColor="@color/good"
                        android:textSize="24sp"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="PM2.5 空气"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <View
                    android:layout_width="1dp"
                    android:layout_height="36dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center_horizontal"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/tv_online_count"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="6 台"
                        android:textColor="@color/primary"
                        android:textSize="24sp"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="在线设备"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>
            </LinearLayout>

            <!-- 场景标题 -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:layout_marginBottom="12dp"
                android:text="快捷场景"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold" />

            <HorizontalScrollView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:scrollbars="none">

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/btn_scene_home"
                        style="@style/SceneChip"
                        android:text="🏠 回家" />

                    <TextView
                        android:id="@+id/btn_scene_movie"
                        style="@style/SceneChip"
                        android:text="🎬 观影" />

                    <TextView
                        android:id="@+id/btn_scene_guest"
                        style="@style/SceneChip"
                        android:text="🤝 会客" />

                    <TextView
                        android:id="@+id/btn_scene_sleep"
                        style="@style/SceneChip"
                        android:text="🌙 睡眠" />
                </LinearLayout>
            </HorizontalScrollView>

            <!-- 设备标题 -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:layout_marginBottom="12dp"
                android:text="设备控制"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold" />

            <!-- 设备网格第一行 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <!-- 主灯 -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="6dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="💡 主灯"
                            android:textColor="@color/text_primary"
                            android:textSize="15sp"
                            android:textStyle="bold" />

                        <Switch
                            android:id="@+id/sw_light"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:thumb="@drawable/bg_switch_thumb"
                            android:track="@drawable/bg_switch_track" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/tv_light_status"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="亮度 80%"
                        android:textColor="@color/accent_amber"
                        android:textSize="13sp"
                        android:textStyle="bold" />

                    <SeekBar
                        android:id="@+id/seek_light"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:max="100"
                        android:progressDrawable="@drawable/slider_track"
                        android:thumb="@drawable/slider_thumb" />
                </LinearLayout>

                <!-- 空调 -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="❄️ 空调"
                            android:textColor="@color/text_primary"
                            android:textSize="15sp"
                            android:textStyle="bold" />

                        <Switch
                            android:id="@+id/sw_ac"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:thumb="@drawable/bg_switch_thumb"
                            android:track="@drawable/bg_switch_track" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/tv_ac_temp"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:gravity="center"
                        android:text="26°C"
                        android:textColor="@color/primary"
                        android:textSize="24sp"
                        android:textStyle="bold" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:gravity="center"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/btn_ac_minus"
                            android:layout_width="40dp"
                            android:layout_height="32dp"
                            android:background="@drawable/bg_button_pill"
                            android:gravity="center"
                            android:text="−"
                            android:textColor="@color/text_primary"
                            android:textSize="18sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/btn_ac_plus"
                            android:layout_width="40dp"
                            android:layout_height="32dp"
                            android:layout_marginStart="12dp"
                            android:background="@drawable/bg_button_pill"
                            android:gravity="center"
                            android:text="+"
                            android:textColor="@color/text_primary"
                            android:textSize="18sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <!-- 设备网格第二行 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <!-- 电动窗帘 -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="6dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="🪟 电动窗帘"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tv_curtain_status"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="已打开"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/btn_curtain_open"
                            android:layout_width="0dp"
                            android:layout_height="32dp"
                            android:layout_marginEnd="4dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_button_pill"
                            android:gravity="center"
                            android:text="开"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/btn_curtain_pause"
                            android:layout_width="0dp"
                            android:layout_height="32dp"
                            android:layout_marginStart="4dp"
                            android:layout_marginEnd="4dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_button_pill"
                            android:gravity="center"
                            android:text="停"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/btn_curtain_close"
                            android:layout_width="0dp"
                            android:layout_height="32dp"
                            android:layout_marginStart="4dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_button_pill"
                            android:gravity="center"
                            android:text="合"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp" />
                    </LinearLayout>
                </LinearLayout>

                <!-- 空气净化器 -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="🌬️ 净化器"
                            android:textColor="@color/text_primary"
                            android:textSize="15sp"
                            android:textStyle="bold" />

                        <Switch
                            android:id="@+id/sw_purifier"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:thumb="@drawable/bg_switch_thumb"
                            android:track="@drawable/bg_switch_track" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/tv_purifier_status"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="档位：自动"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/btn_purifier_low"
                            android:layout_width="0dp"
                            android:layout_height="32dp"
                            android:layout_marginEnd="4dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_button_pill"
                            android:gravity="center"
                            android:text="低"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/btn_purifier_mid"
                            android:layout_width="0dp"
                            android:layout_height="32dp"
                            android:layout_marginStart="4dp"
                            android:layout_marginEnd="4dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_button_pill"
                            android:gravity="center"
                            android:text="中"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/btn_purifier_high"
                            android:layout_width="0dp"
                            android:layout_height="32dp"
                            android:layout_marginStart="4dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_button_pill"
                            android:gravity="center"
                            android:text="高"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

    <TextView
        android:id="@+id/btn_master_switch"
        android:layout_width="0dp"
        android:layout_height="52dp"
        android:layout_marginStart="20dp"
        android:layout_marginEnd="20dp"
        android:layout_marginBottom="20dp"
        android:background="@drawable/bg_button_accent"
        android:gravity="center"
        android:text="⏻ 全部关闭"
        android:textColor="@color/white"
        android:textSize="16sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### res/values/styles.xml（追加 SceneChip 样式）

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="SceneChip">
        <item name="android:layout_width">wrap_content</item>
        <item name="android:layout_height">44dp</item>
        <item name="android:background">@drawable/bg_scene_selector</item>
        <item name="android:gravity">center</item>
        <item name="android:paddingStart">24dp</item>
        <item name="android:paddingEnd">24dp</item>
        <item name="android:layout_marginEnd">12dp</item>
        <item name="android:textSize">15sp</item>
        <item name="android:textStyle">bold</item>
        <item name="android:textColor">@color/text_secondary</item>
        <item name="android:clickable">true</item>
        <item name="android:focusable">true</item>
    </style>
</resources>
```

### MainActivity.kt

```kotlin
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
```

---

**集成说明**
- 包名 `com.example.livingroom`，请按实际项目调整 `package` 与 `buildFeatures { viewBinding = true }`。
- 无需额外依赖：仅用 `appcompat` + `constraintlayout`，`Switch` 使用系统控件配合自定义 thumb/track drawable。
- 交互闭环：场景点击 → 联动刷新四设备状态；滑块实时更新亮度文本；空调温度限制 16~32°C；总开关切换后再次点击恢复「回家」场景。