设计采用深色墨绿与暖白的组合，让客厅环境数据清晰可读，同时用青绿色强调当前选中场景和设备状态。页面自上而下分为环境概览、场景切换、设备控制和全局操作，设备区使用双列卡片布局。四种场景会切换对应的设备默认状态；灯光亮度、空调目标温度、窗帘三态和净化器档位均可交互。实现基于 Android XML、Material Components 与 ViewBinding，数据由页面内的 Mock 状态驱动。

以下代码按 Android 项目中的 `app/src/main/` 目录组织。项目需启用 ViewBinding，并添加 Material Components 依赖。

### `app/build.gradle.kts`

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("com.google.android.material:material:1.12.0")
}
```

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="room_background">#101815</color>
    <color name="surface_primary">#1A2420</color>
    <color name="surface_secondary">#222F29</color>
    <color name="surface_selected">#294A3D</color>
    <color name="accent">#82E0B2</color>
    <color name="accent_dark">#284A3B</color>
    <color name="text_primary">#F2F5F1</color>
    <color name="text_secondary">#A7B4AC</color>
    <color name="text_muted">#77857D</color>
    <color name="good">#91E3AC</color>
    <color name="warning">#F1C67A</color>
    <color name="track">#36433C</color>
    <color name="white">#FFFFFF</color>
</resources>
```

### `res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.LivingRoom" parent="Theme.Material3.DayNight.NoActionBar">
        <item name="colorPrimary">@color/accent</item>
        <item name="colorOnPrimary">@color/room_background</item>
        <item name="colorSecondary">@color/accent</item>
        <item name="colorSurface">@color/surface_primary</item>
        <item name="colorOnSurface">@color/text_primary</item>
        <item name="android:colorAccent">@color/accent</item>
        <item name="android:statusBarColor">@color/room_background</item>
        <item name="android:navigationBarColor">@color/room_background</item>
        <item name="android:windowLightStatusBar">false</item>
        <item name="android:windowBackground">@color/room_background</item>
    </style>
</resources>
```

### `res/drawable/bg_screen.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/room_background" />
</shape>
```

### `res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface_primary" />
    <corners android:radius="8dp" />
</shape>
```

### `res/drawable/bg_scene_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface_selected" />
    <corners android:radius="8dp" />
</shape>
```

### `res/drawable/bg_scene_idle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface_primary" />
    <corners android:radius="8dp" />
</shape>
```

### `res/drawable/bg_icon_tile.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface_secondary" />
    <corners android:radius="8dp" />
</shape>
```

### `res/drawable/bg_toggle_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/track" />
    <corners android:radius="16dp" />
</shape>
```

### `res/drawable/bg_toggle_on.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/accent_dark" />
    <corners android:radius="16dp" />
</shape>
```

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools">

    <data />

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@drawable/bg_screen"
        tools:context=".MainActivity">

        <androidx.core.widget.NestedScrollView
            android:id="@+id/contentScroll"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:clipToPadding="false"
            android:fillViewport="true"
            android:paddingBottom="20dp"
            app:layout_constraintBottom_toTopOf="@id/globalBar"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:paddingStart="20dp"
                android:paddingTop="22dp"
                android:paddingEnd="20dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="智能家居"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="3dp"
                            android:text="客厅"
                            android:textColor="@color/text_primary"
                            android:textSize="27sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/onlineBadge"
                        android:layout_width="wrap_content"
                        android:layout_height="36dp"
                        android:background="@drawable/bg_card"
                        android:gravity="center"
                        android:paddingStart="12dp"
                        android:paddingEnd="12dp"
                        android:text="● 4 台在线"
                        android:textColor="@color/accent"
                        android:textSize="12sp"
                        tools:text="● 4 台在线" />
                </LinearLayout>

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="178dp"
                    android:layout_marginTop="20dp"
                    android:background="@drawable/bg_card"
                    android:padding="18dp">

                    <TextView
                        android:id="@+id/environmentLabel"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="室内环境"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:id="@+id/temperatureValue"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="24°"
                        android:textColor="@color/text_primary"
                        android:textSize="42sp"
                        android:textStyle="bold"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/environmentLabel"
                        tools:text="24°" />

                    <TextView
                        android:id="@+id/temperatureUnit"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="4dp"
                        android:text="C"
                        android:textColor="@color/text_secondary"
                        android:textSize="15sp"
                        app:layout_constraintBottom_toBottomOf="@id/temperatureValue"
                        app:layout_constraintStart_toEndOf="@id/temperatureValue"
                        app:layout_constraintTop_toTopOf="@id/temperatureValue" />

                    <View
                        android:layout_width="1dp"
                        android:layout_height="42dp"
                        android:background="@color/track"
                        app:layout_constraintBottom_toBottomOf="@id/temperatureValue"
                        app:layout_constraintEnd_toStartOf="@id/environmentMetrics"
                        app:layout_constraintTop_toTopOf="@id/temperatureValue" />

                    <LinearLayout
                        android:id="@+id/environmentMetrics"
                        android:layout_width="122dp"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        app:layout_constraintBottom_toBottomOf="@id/temperatureValue"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="@id/temperatureValue">

                        <TextView
                            android:id="@+id/humidityValue"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="52% 湿度"
                            android:textColor="@color/text_primary"
                            android:textSize="14sp"
                            tools:text="52% 湿度" />

                        <TextView
                            android:id="@+id/airQualityValue"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="10dp"
                            android:text="优 · PM2.5"
                            android:textColor="@color/good"
                            android:textSize="14sp"
                            tools:text="优 · PM2.5" />
                    </LinearLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:text="空气清新，适宜放松"
                        android:textColor="@color/text_muted"
                        android:textSize="12sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/temperatureValue" />

                </androidx.constraintlayout.widget.ConstraintLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="25dp"
                    android:text="快捷场景"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold" />

                <HorizontalScrollView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:clipToPadding="false"
                    android:fillViewport="false"
                    android:scrollbars="none">

                    <LinearLayout
                        android:id="@+id/sceneContainer"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/sceneHome"
                            style="@style/SceneButton"
                            android:text="⌂  回家" />

                        <TextView
                            android:id="@+id/sceneMovie"
                            style="@style/SceneButton"
                            android:layout_marginStart="8dp"
                            android:text="▶  观影" />

                        <TextView
                            android:id="@+id/sceneGuest"
                            style="@style/SceneButton"
                            android:layout_marginStart="8dp"
                            android:text="♧  会客" />

                        <TextView
                            android:id="@+id/sceneSleep"
                            style="@style/SceneButton"
                            android:layout_marginStart="8dp"
                            android:text="☾  睡眠" />
                    </LinearLayout>
                </HorizontalScrollView>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="25dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="设备控制"
                        android:textColor="@color/text_primary"
                        android:textSize="17sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/deviceCount"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="4 台设备"
                        android:textColor="@color/text_muted"
                        android:textSize="12sp" />
                </LinearLayout>

                <GridLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:columnCount="2"
                    android:useDefaultMargins="false">

                    <include
                        android:id="@+id/lightCard"
                        layout="@layout/item_device_light"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_columnWeight="1"
                        android:layout_marginEnd="6dp" />

                    <include
                        android:id="@+id/acCard"
                        layout="@layout/item_device_ac"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_columnWeight="1"
                        android:layout_marginStart="6dp" />

                    <include
                        android:id="@+id/curtainCard"
                        layout="@layout/item_device_curtain"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_columnWeight="1"
                        android:layout_marginTop="12dp"
                        android:layout_marginEnd="6dp" />

                    <include
                        android:id="@+id/purifierCard"
                        layout="@layout/item_device_purifier"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_columnWeight="1"
                        android:layout_marginStart="6dp"
                        android:layout_marginTop="12dp" />
                </GridLayout>

            </LinearLayout>
        </androidx.core.widget.NestedScrollView>

        <LinearLayout
            android:id="@+id/globalBar"
            android:layout_width="match_parent"
            android:layout_height="68dp"
            android:background="@color/surface_primary"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingStart="20dp"
            android:paddingEnd="20dp"
            app:layout_constraintBottom_toBottomOf="parent">

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="全屋设备"
                    android:textColor="@color/text_primary"
                    android:textSize="14sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/globalStatus"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:text="4 台设备在线"
                    android:textColor="@color/text_muted"
                    android:textSize="12sp" />
            </LinearLayout>

            <com.google.android.material.button.MaterialButton
                android:id="@+id/allOffButton"
                android:layout_width="wrap_content"
                android:layout_height="42dp"
                android:text="全部关闭"
                android:textAllCaps="false"
                android:textColor="@color/room_background"
                app:backgroundTint="@color/accent"
                app:cornerRadius="8dp"
                app:icon="@android:drawable/ic_lock_power_off"
                app:iconTint="@color/room_background" />
        </LinearLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</layout>
```

### `res/values/styles.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="SceneButton">
        <item name="android:layout_width">86dp</item>
        <item name="android:layout_height">42dp</item>
        <item name="android:background">@drawable/bg_scene_idle</item>
        <item name="android:gravity">center</item>
        <item name="android:textColor">@color/text_secondary</item>
        <item name="android:textSize">13sp</item>
        <item name="android:clickable">true</item>
        <item name="android:focusable">true</item>
    </style>
</resources>
```

### `res/layout/item_device_light.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="176dp"
    android:background="@drawable/bg_card"
    android:orientation="vertical"
    android:padding="12dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <TextView
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_icon_tile"
            android:gravity="center"
            android:text="☼"
            android:textColor="@color/accent"
            android:textSize="19sp" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="主灯"
            android:textColor="@color/text_primary"
            android:textSize="14sp"
            android:textStyle="bold" />

        <com.google.android.material.switchmaterial.SwitchMaterial
            android:id="@+id/lightSwitch"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:minWidth="0dp"
            android:scaleX="0.8"
            android:scaleY="0.8" />
    </LinearLayout>

    <TextView
        android:id="@+id/lightValue"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="15dp"
        android:text="亮度 80%"
        android:textColor="@color/text_secondary"
        android:textSize="12sp" />

    <com.google.android.material.slider.Slider
        android:id="@+id/lightSlider"
        android:layout_width="match_parent"
        android:layout_height="34dp"
        android:layout_marginTop="2dp"
        android:value="80"
        android:valueFrom="0"
        android:valueTo="100"
        android:stepSize="1" />
</LinearLayout>
```

### `res/layout/item_device_ac.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="176dp"
    android:background="@drawable/bg_card"
    android:orientation="vertical"
    android:padding="12dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <TextView
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_icon_tile"
            android:gravity="center"
            android:text="❄"
            android:textColor="@color/accent"
            android:textSize="16sp" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="空调"
            android:textColor="@color/text_primary"
            android:textSize="14sp"
            android:textStyle="bold" />

        <com.google.android.material.switchmaterial.SwitchMaterial
            android:id="@+id/acSwitch"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:minWidth="0dp"
            android:scaleX="0.8"
            android:scaleY="0.8" />
    </LinearLayout>

    <TextView
        android:id="@+id/acModeLabel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="11dp"
        android:text="制冷模式"
        android:textColor="@color/text_muted"
        android:textSize="11sp" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <com.google.android.material.button.MaterialButton
            android:id="@+id/acMinus"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="38dp"
            android:layout_height="34dp"
            android:minWidth="0dp"
            android:padding="0dp"
            android:text="−"
            android:textColor="@color/text_primary"
            android:textSize="19sp"
            app:cornerRadius="8dp" />

        <TextView
            android:id="@+id/acTemperature"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:text="22°"
            android:textColor="@color/text_primary"
            android:textSize="21sp"
            android:textStyle="bold" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/acPlus"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="38dp"
            android:layout_height="34dp"
            android:minWidth="0dp"
            android:padding="0dp"
            android:text="+"
            android:textColor="@color/text_primary"
            android:textSize="18sp"
            app:cornerRadius="8dp" />
    </LinearLayout>
</LinearLayout>
```

### `res/layout/item_device_curtain.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="176dp"
    android:background="@drawable/bg_card"
    android:orientation="vertical"
    android:padding="12dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <TextView
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_icon_tile"
            android:gravity="center"
            android:text="▤"
            android:textColor="@color/accent"
            android:textSize="17sp" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="电动窗帘"
            android:textColor="@color/text_primary"
            android:textSize="14sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/curtainStatus"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="已暂停"
            android:textColor="@color/text_muted"
            android:textSize="10sp" />
    </LinearLayout>

    <TextView
        android:id="@+id/curtainPosition"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="13dp"
        android:text="当前位置 50%"
        android:textColor="@color/text_secondary"
        android:textSize="12sp" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="34dp"
        android:layout_marginTop="10dp"
        android:orientation="horizontal">

        <com.google.android.material.button.MaterialButton
            android:id="@+id/curtainOpen"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:insetTop="0dp"
            android:insetBottom="0dp"
            android:minWidth="0dp"
            android:padding="0dp"
            android:text="开"
            android:textAllCaps="false"
            android:textColor="@color/text_secondary"
            android:textSize="11sp"
            app:cornerRadius="6dp" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/curtainPause"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_marginStart="4dp"
            android:layout_weight="1"
            android:insetTop="0dp"
            android:insetBottom="0dp"
            android:minWidth="0dp"
            android:padding="0dp"
            android:text="暂停"
            android:textAllCaps="false"
            android:textColor="@color/text_secondary"
            android:textSize="11sp"
            app:cornerRadius="6dp" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/curtainClose"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_marginStart="4dp"
            android:layout_weight="1"
            android:insetTop="0dp"
            android:insetBottom="0dp"
            android:minWidth="0dp"
            android:padding="0dp"
            android:text="合"
            android:textAllCaps="false"
            android:textColor="@color/text_secondary"
            android:textSize="11sp"
            app:cornerRadius="6dp" />
    </LinearLayout>
</LinearLayout>
```

### `res/layout/item_device_purifier.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="176dp"
    android:background="@drawable/bg_card"
    android:orientation="vertical"
    android:padding="12dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <TextView
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:background="@drawable/bg_icon_tile"
            android:gravity="center"
            android:text="≋"
            android:textColor="@color/accent"
            android:textSize="19sp" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="空气净化器"
            android:textColor="@color/text_primary"
            android:textSize="12sp"
            android:textStyle="bold" />

        <com.google.android.material.switchmaterial.SwitchMaterial
            android:id="@+id/purifierSwitch"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:minWidth="0dp"
            android:scaleX="0.8"
            android:scaleY="0.8" />
    </LinearLayout>

    <TextView
        android:id="@+id/purifierModeLabel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="13dp"
        android:text="运行档位"
        android:textColor="@color/text_muted"
        android:textSize="11sp" />

    <com.google.android.material.button.MaterialButtonToggleGroup
        android:id="@+id/purifierModes"
        android:layout_width="match_parent"
        android:layout_height="36dp"
        android:layout_marginTop="8dp"
        app:singleSelection="true"
        app:selectionRequired="true">

        <com.google.android.material.button.MaterialButton
            android:id="@+id/purifierLow"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:insetTop="0dp"
            android:insetBottom="0dp"
            android:minWidth="0dp"
            android:padding="0dp"
            android:text="低"
            android:textColor="@color/text_secondary"
            android:textSize="11sp"
            app:cornerRadius="6dp" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/purifierMedium"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:insetTop="0dp"
            android:insetBottom="0dp"
            android:minWidth="0dp"
            android:padding="0dp"
            android:text="中"
            android:textColor="@color/text_secondary"
            android:textSize="11sp"
            app:cornerRadius="6dp" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/purifierHigh"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:insetTop="0dp"
            android:insetBottom="0dp"
            android:minWidth="0dp"
            android:padding="0dp"
            android:text="高"
            android:textColor="@color/text_secondary"
            android:textSize="11sp"
            app:cornerRadius="6dp" />
    </com.google.android.material.button.MaterialButtonToggleGroup>
</LinearLayout>
```

### `MainActivity.kt`

```kotlin
package com.example.smarthome

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.smarthome.databinding.ActivityMainBinding
import com.example.smarthome.databinding.ItemDeviceAcBinding
import com.example.smarthome.databinding.ItemDeviceCurtainBinding
import com.example.smarthome.databinding.ItemDeviceLightBinding
import com.example.smarthome.databinding.ItemDevicePurifierBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var light: ItemDeviceLightBinding
    private lateinit var ac: ItemDeviceAcBinding
    private lateinit var curtain: ItemDeviceCurtainBinding
    private lateinit var purifier: ItemDevicePurifierBinding

    private data class DeviceState(
        var lightOn: Boolean = true,
        var brightness: Int = 80,
        var acOn: Boolean = true,
        var targetTemperature: Int = 22,
        var curtainPosition: Int = 50,
        var purifierOn: Boolean = true,
        var purifierLevel: Int = 1
    )

    private data class ScenePreset(
        val name: String,
        val lightOn: Boolean,
        val brightness: Int,
        val acOn: Boolean,
        val targetTemperature: Int,
        val curtainPosition: Int,
        val purifierOn: Boolean,
        val purifierLevel: Int
    )

    private val state = DeviceState()
    private var selectedScene = "回家"
    private var updatingControls = false

    private val scenes = mapOf(
        "回家" to ScenePreset("回家", true, 80, true, 22, 50, true, 1),
        "观影" to ScenePreset("观影", true, 20, true, 23, 100, false, 0),
        "会客" to ScenePreset("会客", true, 100, true, 22, 25, true, 1),
        "睡眠" to ScenePreset("睡眠", false, 0, true, 24, 100, true, 0)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        light = ItemDeviceLightBinding.bind(binding.lightCard.root)
        ac = ItemDeviceAcBinding.bind(binding.acCard.root)
        curtain = ItemDeviceCurtainBinding.bind(binding.curtainCard.root)
        purifier = ItemDevicePurifierBinding.bind(binding.purifierCard.root)

        bindDeviceControls()
        bindScenes()
        renderState()
    }

    private fun bindDeviceControls() {
        light.lightSwitch.setOnCheckedChangeListener { _, checked ->
            if (!updatingControls) {
                state.lightOn = checked
                refreshSummary()
            }
        }
        light.lightSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser && !updatingControls) {
                state.brightness = value.toInt()
                state.lightOn = state.brightness > 0
                renderState()
            }
        }

        ac.acSwitch.setOnCheckedChangeListener { _, checked ->
            if (!updatingControls) {
                state.acOn = checked
                refreshSummary()
            }
        }
        ac.acMinus.setOnClickListener {
            state.targetTemperature = (state.targetTemperature - 1).coerceAtLeast(16)
            renderState()
        }
        ac.acPlus.setOnClickListener {
            state.targetTemperature = (state.targetTemperature + 1).coerceAtMost(30)
            renderState()
        }

        curtain.curtainOpen.setOnClickListener {
            state.curtainPosition = 100
            renderState()
        }
        curtain.curtainPause.setOnClickListener {
            renderState()
        }
        curtain.curtainClose.setOnClickListener {
            state.curtainPosition = 0
            renderState()
        }

        purifier.purifierSwitch.setOnCheckedChangeListener { _, checked ->
            if (!updatingControls) {
                state.purifierOn = checked
                refreshSummary()
            }
        }
        purifier.purifierModes.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked && !updatingControls) {
                state.purifierLevel = when (checkedId) {
                    R.id.purifierLow -> 0
                    R.id.purifierMedium -> 1
                    R.id.purifierHigh -> 2
                    else -> state.purifierLevel
                }
            }
        }

        binding.allOffButton.setOnClickListener {
            state.lightOn = false
            state.brightness = 0
            state.acOn = false
            state.curtainPosition = 0
            state.purifierOn = false
            selectedScene = ""
            renderState()
        }
    }

    private fun bindScenes() {
        val sceneButtons = mapOf(
            "回家" to binding.sceneHome,
            "观影" to binding.sceneMovie,
            "会客" to binding.sceneGuest,
            "睡眠" to binding.sceneSleep
        )

        sceneButtons.forEach { (name, view) ->
            view.setOnClickListener {
                val preset = scenes.getValue(name)
                selectedScene = name
                state.lightOn = preset.lightOn
                state.brightness = preset.brightness
                state.acOn = preset.acOn
                state.targetTemperature = preset.targetTemperature
                state.curtainPosition = preset.curtainPosition
                state.purifierOn = preset.purifierOn
                state.purifierLevel = preset.purifierLevel
                renderState()
            }
        }
    }

    private fun renderState() {
        updatingControls = true

        light.lightSwitch.isChecked = state.lightOn
        light.lightSlider.value = state.brightness.toFloat()
        light.lightSlider.isEnabled = state.lightOn
        light.lightValue.text = if (state.lightOn) {
            "亮度 ${state.brightness}%"
        } else {
            "灯光已关闭"
        }

        ac.acSwitch.isChecked = state.acOn
        ac.acTemperature.text = "${state.targetTemperature}°"
        ac.acTemperature.alpha = if (state.acOn) 1f else 0.45f
        ac.acMinus.isEnabled = state.acOn
        ac.acPlus.isEnabled = state.acOn

        curtain.curtainPosition.text = "当前位置 ${state.curtainPosition}%"
        curtain.curtainStatus.text = when (state.curtainPosition) {
            0 -> "已合上"
            100 -> "已打开"
            else -> "已暂停"
        }

        purifier.purifierSwitch.isChecked = state.purifierOn
        purifier.purifierModes.check(
            when (state.purifierLevel) {
                0 -> R.id.purifierLow
                1 -> R.id.purifierMedium
                else -> R.id.purifierHigh
            }
        )
        purifier.purifierModes.isEnabled = state.purifierOn

        renderScenes()
        refreshSummary()
        updatingControls = false
    }

    private fun renderScenes() {
        val buttons = listOf(
            "回家" to binding.sceneHome,
            "观影" to binding.sceneMovie,
            "会客" to binding.sceneGuest,
            "睡眠" to binding.sceneSleep
        )
        buttons.forEach { (name, button) ->
            val isSelected = selectedScene == name
            button.setBackgroundResource(
                if (isSelected) R.drawable.bg_scene_selected else R.drawable.bg_scene_idle
            )
            button.setTextColor(
                ContextCompat.getColor(
                    this,
                    if (isSelected) R.color.accent else R.color.text_secondary
                )
            )
        }
    }

    private fun refreshSummary() {
        val onlineCount = listOf(state.lightOn, state.acOn, state.purifierOn).count { it }
        binding.onlineBadge.text = "● $onlineCount 台在线"
        binding.globalStatus.text = "$onlineCount 台设备运行中"
        binding.allOffButton.text = if (onlineCount == 0 && state.curtainPosition == 0) {
            "全部关闭"
        } else {
            "全部关闭"
        }
    }
}
```

### `AndroidManifest.xml` 中的主题设置

```xml
<application
    android:theme="@style/Theme.LivingRoom"
    ...>
    <activity
        android:name=".MainActivity"
        android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>
</application>
```

注：`MainActivity.kt` 的包名需与项目包名一致；`ConstraintLayout`、`NestedScrollView` 与 AppCompat 使用 AndroidX 对应依赖。