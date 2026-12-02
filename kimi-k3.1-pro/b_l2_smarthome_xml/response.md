整体采用“雾白背景 + 深海军蓝环境卡 + 薄荷绿交互色”的轻智能家居风格，配合 24dp 卡片圆角、柔和分区和清晰排版层级。页面以环境概览为视觉中心，场景切换会统一刷新四组设备状态，设备也支持独立精细控制。双列网格针对小屏做了紧凑布局，底部固定总控栏可随时一键关闭或恢复回家场景。实现仅依赖常见的 AppCompat、ConstraintLayout 与 ViewBinding，无需额外第三方库。

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="screen_top">#F6F8FC</color>
    <color name="screen_bottom">#EEF3F8</color>

    <color name="surface">#FFFFFF</color>
    <color name="surface_soft">#F3F6FA</color>
    <color name="border">#E6ECF2</color>

    <color name="navy_start">#17253D</color>
    <color name="navy_end">#29445F</color>
    <color name="text_primary">#18253A</color>
    <color name="text_secondary">#788597</color>
    <color name="text_tertiary">#A2ADBA</color>
    <color name="text_on_dark">#F7FBFF</color>
    <color name="text_on_dark_secondary">#B8C7D7</color>

    <color name="accent">#32B6A2</color>
    <color name="accent_dark">#168979</color>
    <color name="accent_soft">#E3F7F2</color>

    <color name="blue">#5A86E8</color>
    <color name="blue_soft">#EBF1FE</color>
    <color name="amber">#E3A33A</color>
    <color name="amber_soft">#FFF4E1</color>
    <color name="violet">#8978D5</color>
    <color name="violet_soft">#F0EDFC</color>

    <color name="white">#FFFFFF</color>
    <color name="switch_track_unchecked">#D9E0E8</color>
    <color name="switch_track_checked">#8032B6A2</color>
</resources>
```

### `res/color/switch_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:color="@color/switch_track_checked"
        android:state_checked="true" />
    <item android:color="@color/switch_track_unchecked" />
</selector>
```

### `res/color/switch_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:color="@color/accent"
        android:state_checked="true" />
    <item android:color="@color/white" />
</selector>
```

### `res/drawable/bg_screen.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/screen_top"
        android:endColor="@color/screen_bottom" />
</shape>
```

### `res/drawable/bg_environment.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="@color/navy_start"
        android:endColor="@color/navy_end" />
    <corners android:radius="28dp" />
</shape>
```

### `res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <stroke
        android:width="1dp"
        android:color="@color/border" />
    <corners android:radius="24dp" />
</shape>
```

### `res/drawable/bg_scene.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <stroke
        android:width="1dp"
        android:color="@color/border" />
    <corners android:radius="16dp" />
</shape>
```

### `res/drawable/bg_scene_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/accent_soft" />
    <stroke
        android:width="1dp"
        android:color="@color/accent" />
    <corners android:radius="16dp" />
</shape>
```

### `res/drawable/bg_online_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#24FFFFFF" />
    <corners android:radius="100dp" />
</shape>
```

### `res/drawable/bg_icon.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="14dp" />
</shape>
```

### `res/drawable/bg_soft_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_soft" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_soft_button_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/accent" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_master_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/accent" />
    <corners android:radius="18dp" />
</shape>
```

### `res/drawable/bg_master_button_off.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/navy_start" />
    <corners android:radius="18dp" />
</shape>
```

### `res/drawable/bg_bottom_bar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners
        android:topLeftRadius="28dp"
        android:topRightRadius="28dp" />
</shape>
```

### `res/drawable/bg_slider_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="20dp"
        android:height="20dp" />
    <solid android:color="@color/accent" />
    <stroke
        android:width="3dp"
        android:color="@color/white" />
</shape>
```

### `res/drawable/ic_light.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9v1zM12,2C8.14,2 5,5.14 5,9c0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74C19,5.14 15.86,2 12,2z" />
</vector>
```

### `res/drawable/ic_ac.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M4,4h16v11H4zM7,11h10M7,18c1,1.2 2,1.2 3,0M14,18c1,1.2 2,1.2 3,0"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
</vector>
```

### `res/drawable/ic_curtain.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M4,2h16v2H4zM5,5h6v15H5c1,-4 1,-11 0,-15zM13,5h6c-1,4 -1,11 0,15h-6V5z" />
</vector>
```

### `res/drawable/ic_air.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M6,3h12v18H6zM9,7h6M9,11h6M9,15h6M10,18h4"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.7" />
</vector>
```

### `res/drawable/ic_power.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M13,3h-2v10h2V3zM17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z" />
</vector>
```

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_screen"
    tools:context=".MainActivity">

    <ScrollView
        android:id="@+id/contentScrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        app:layout_constraintBottom_toTopOf="@id/globalControlBar"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="20dp"
            android:paddingTop="24dp"
            android:paddingEnd="20dp"
            android:paddingBottom="28dp">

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
                        android:text="SMART LIVING ROOM"
                        android:textColor="@color/accent_dark"
                        android:textSize="11sp"
                        android:textStyle="bold"
                        tools:text="SMART LIVING ROOM" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="5dp"
                        android:text="晚上好，家已就绪"
                        android:textColor="@color/text_primary"
                        android:textSize="26sp"
                        android:textStyle="bold"
                        tools:text="晚上好，家已就绪" />
                </LinearLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_card"
                    android:paddingStart="12dp"
                    android:paddingTop="9dp"
                    android:paddingEnd="12dp"
                    android:paddingBottom="9dp"
                    android:text="客厅"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp"
                    android:textStyle="bold"
                    tools:text="客厅" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="22dp"
                android:background="@drawable/bg_environment"
                android:elevation="8dp"
                android:orientation="vertical"
                android:padding="22dp">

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
                            android:text="客厅环境"
                            android:textColor="@color/text_on_dark"
                            android:textSize="18sp"
                            android:textStyle="bold"
                            tools:text="客厅环境" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="空气清新，体感舒适"
                            android:textColor="@color/text_on_dark_secondary"
                            android:textSize="12sp"
                            tools:text="空气清新，体感舒适" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/onlineDeviceBadge"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_online_badge"
                        android:paddingStart="11dp"
                        android:paddingTop="7dp"
                        android:paddingEnd="11dp"
                        android:paddingBottom="7dp"
                        android:text="8 台设备在线"
                        android:textColor="@color/text_on_dark"
                        android:textSize="11sp"
                        tools:text="8 台设备在线" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="26dp"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/environmentTemperature"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="24°C"
                            android:textColor="@color/text_on_dark"
                            android:textSize="28sp"
                            android:textStyle="bold"
                            tools:text="24°C" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="7dp"
                            android:text="当前温度"
                            android:textColor="@color/text_on_dark_secondary"
                            android:textSize="12sp"
                            tools:text="当前温度" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/environmentHumidity"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="52%"
                            android:textColor="@color/text_on_dark"
                            android:textSize="28sp"
                            android:textStyle="bold"
                            tools:text="52%" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="7dp"
                            android:text="相对湿度"
                            android:textColor="@color/text_on_dark_secondary"
                            android:textSize="12sp"
                            tools:text="相对湿度" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/environmentAirQuality"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="优"
                            android:textColor="#7DE1CF"
                            android:textSize="28sp"
                            android:textStyle="bold"
                            tools:text="优" />

                        <TextView
                            android:id="@+id/environmentPm25"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="7dp"
                            android:text="PM2.5 · 12"
                            android:textColor="@color/text_on_dark_secondary"
                            android:textSize="12sp"
                            tools:text="PM2.5 · 12" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="28dp"
                android:text="快捷场景"
                android:textColor="@color/text_primary"
                android:textSize="19sp"
                android:textStyle="bold"
                tools:text="快捷场景" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/sceneHome"
                    android:layout_width="0dp"
                    android:layout_height="48dp"
                    android:layout_marginEnd="5dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_scene_selected"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:text="回家"
                    android:textColor="@color/accent_dark"
                    android:textSize="14sp"
                    android:textStyle="bold"
                    tools:text="回家" />

                <TextView
                    android:id="@+id/sceneMovie"
                    android:layout_width="0dp"
                    android:layout_height="48dp"
                    android:layout_marginStart="5dp"
                    android:layout_marginEnd="5dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_scene"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:text="观影"
                    android:textColor="@color/text_secondary"
                    android:textSize="14sp"
                    tools:text="观影" />

                <TextView
                    android:id="@+id/sceneGuests"
                    android:layout_width="0dp"
                    android:layout_height="48dp"
                    android:layout_marginStart="5dp"
                    android:layout_marginEnd="5dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_scene"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:text="会客"
                    android:textColor="@color/text_secondary"
                    android:textSize="14sp"
                    tools:text="会客" />

                <TextView
                    android:id="@+id/sceneSleep"
                    android:layout_width="0dp"
                    android:layout_height="48dp"
                    android:layout_marginStart="5dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_scene"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:text="睡眠"
                    android:textColor="@color/text_secondary"
                    android:textSize="14sp"
                    tools:text="睡眠" />
            </LinearLayout>

            <TextView
                android:id="@+id/sceneDescription"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="11dp"
                android:lineSpacingExtra="2dp"
                android:maxLines="2"
                android:text="暖光 72% · 空调 24°C · 窗帘打开"
                android:textColor="@color/text_secondary"
                android:textSize="12sp"
                tools:text="暖光 72% · 空调 24°C · 窗帘打开" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="27dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="设备控制"
                    android:textColor="@color/text_primary"
                    android:textSize="19sp"
                    android:textStyle="bold"
                    tools:text="设备控制" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="4 个核心设备"
                    android:textColor="@color/text_tertiary"
                    android:textSize="12sp"
                    tools:text="4 个核心设备" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:orientation="horizontal">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="272dp"
                    android:layout_marginEnd="6dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="15dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="44dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="42dp"
                            android:layout_height="42dp"
                            android:background="@drawable/bg_icon"
                            android:backgroundTint="@color/amber_soft"
                            android:importantForAccessibility="no"
                            android:padding="10dp"
                            android:src="@drawable/ic_light"
                            android:tint="@color/amber" />

                        <Space
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <androidx.appcompat.widget.SwitchCompat
                            android:id="@+id/lampSwitch"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:checked="true"
                            app:showText="false"
                            app:thumbTint="@color/switch_thumb"
                            app:trackTint="@color/switch_track"
                            tools:checked="true" />
                    </LinearLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="13dp"
                        android:text="主灯"
                        android:textColor="@color/text_primary"
                        android:textSize="17sp"
                        android:textStyle="bold"
                        tools:text="主灯" />

                    <TextView
                        android:id="@+id/lampStatus"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:maxLines="1"
                        android:text="已开启 · 柔和暖光"
                        android:textColor="@color/text_secondary"
                        android:textSize="11sp"
                        tools:text="已开启 · 柔和暖光" />

                    <TextView
                        android:id="@+id/lampBrightnessValue"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:text="72%"
                        android:textColor="@color/text_primary"
                        android:textSize="32sp"
                        android:textStyle="bold"
                        tools:text="72%" />

                    <SeekBar
                        android:id="@+id/seekBrightness"
                        android:layout_width="match_parent"
                        android:layout_height="30dp"
                        android:layout_marginTop="3dp"
                        android:max="100"
                        android:paddingStart="0dp"
                        android:paddingEnd="0dp"
                        android:progress="72"
                        android:progressBackgroundTint="@color/border"
                        android:progressTint="@color/accent"
                        android:splitTrack="false"
                        android:thumb="@drawable/bg_slider_thumb"
                        tools:progress="72" />

                    <TextView
                        android:id="@+id/lampHint"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:maxLines="2"
                        android:text="拖动滑块，实时调节明暗"
                        android:textColor="@color/text_tertiary"
                        android:textSize="10sp"
                        tools:text="拖动滑块，实时调节明暗" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="272dp"
                    android:layout_marginStart="6dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="15dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="44dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="42dp"
                            android:layout_height="42dp"
                            android:background="@drawable/bg_icon"
                            android:backgroundTint="@color/blue_soft"
                            android:importantForAccessibility="no"
                            android:padding="10dp"
                            android:src="@drawable/ic_ac"
                            android:tint="@color/blue" />

                        <Space
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <androidx.appcompat.widget.SwitchCompat
                            android:id="@+id/acSwitch"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:checked="true"
                            app:showText="false"
                            app:thumbTint="@color/switch_thumb"
                            app:trackTint="@color/switch_track"
                            tools:checked="true" />
                    </LinearLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="13dp"
                        android:text="空调"
                        android:textColor="@color/text_primary"
                        android:textSize="17sp"
                        android:textStyle="bold"
                        tools:text="空调" />

                    <TextView
                        android:id="@+id/acStatus"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:maxLines="1"
                        android:text="制冷运行中"
                        android:textColor="@color/text_secondary"
                        android:textSize="11sp"
                        tools:text="制冷运行中" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:text="目标温度"
                        android:textColor="@color/text_tertiary"
                        android:textSize="11sp"
                        tools:text="目标温度" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="52dp"
                        android:layout_marginTop="5dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/acMinus"
                            android:layout_width="38dp"
                            android:layout_height="42dp"
                            android:background="@drawable/bg_soft_button"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="−"
                            android:textColor="@color/text_primary"
                            android:textSize="22sp"
                            tools:text="−" />

                        <TextView
                            android:id="@+id/acTargetTemperature"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:gravity="center"
                            android:text="24°"
                            android:textColor="@color/text_primary"
                            android:textSize="27sp"
                            android:textStyle="bold"
                            tools:text="24°" />

                        <TextView
                            android:id="@+id/acPlus"
                            android:layout_width="38dp"
                            android:layout_height="42dp"
                            android:background="@drawable/bg_soft_button"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="+"
                            android:textColor="@color/text_primary"
                            android:textSize="21sp"
                            tools:text="+" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/acHint"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:gravity="center"
                        android:text="可调范围 16–30°C"
                        android:textColor="@color/text_tertiary"
                        android:textSize="10sp"
                        tools:text="可调范围 16–30°C" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="250dp"
                    android:layout_marginEnd="6dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="15dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="44dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="42dp"
                            android:layout_height="42dp"
                            android:background="@drawable/bg_icon"
                            android:backgroundTint="@color/violet_soft"
                            android:importantForAccessibility="no"
                            android:padding="10dp"
                            android:src="@drawable/ic_curtain"
                            android:tint="@color/violet" />

                        <Space
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="● 在线"
                            android:textColor="@color/accent_dark"
                            android:textSize="10sp"
                            tools:text="● 在线" />
                    </LinearLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="13dp"
                        android:text="电动窗帘"
                        android:textColor="@color/text_primary"
                        android:textSize="17sp"
                        android:textStyle="bold"
                        tools:text="电动窗帘" />

                    <TextView
                        android:id="@+id/curtainStatus"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="窗帘已打开"
                        android:textColor="@color/text_primary"
                        android:textSize="20sp"
                        android:textStyle="bold"
                        tools:text="窗帘已打开" />

                    <TextView
                        android:id="@+id/curtainDetail"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="5dp"
                        android:maxLines="2"
                        android:text="自然采光中 · 开度 100%"
                        android:textColor="@color/text_secondary"
                        android:textSize="11sp"
                        tools:text="自然采光中 · 开度 100%" />

                    <Space
                        android:layout_width="1dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="42dp"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/curtainOpen"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginEnd="3dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_soft_button_selected"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="开"
                            android:textColor="@color/white"
                            android:textSize="12sp"
                            android:textStyle="bold"
                            tools:text="开" />

                        <TextView
                            android:id="@+id/curtainClose"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginStart="3dp"
                            android:layout_marginEnd="3dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_soft_button"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="合"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp"
                            tools:text="合" />

                        <TextView
                            android:id="@+id/curtainPause"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginStart="3dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_soft_button"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="暂停"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp"
                            tools:text="暂停" />
                    </LinearLayout>
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="250dp"
                    android:layout_marginStart="6dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="15dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="44dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="42dp"
                            android:layout_height="42dp"
                            android:background="@drawable/bg_icon"
                            android:backgroundTint="@color/accent_soft"
                            android:importantForAccessibility="no"
                            android:padding="10dp"
                            android:src="@drawable/ic_air"
                            android:tint="@color/accent_dark" />

                        <Space
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <androidx.appcompat.widget.SwitchCompat
                            android:id="@+id/purifierSwitch"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:checked="true"
                            app:showText="false"
                            app:thumbTint="@color/switch_thumb"
                            app:trackTint="@color/switch_track"
                            tools:checked="true" />
                    </LinearLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="13dp"
                        android:text="空气净化器"
                        android:textColor="@color/text_primary"
                        android:textSize="16sp"
                        android:textStyle="bold"
                        tools:text="空气净化器" />

                    <TextView
                        android:id="@+id/purifierStatus"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="2 档运行中"
                        android:textColor="@color/text_primary"
                        android:textSize="20sp"
                        android:textStyle="bold"
                        tools:text="2 档运行中" />

                    <TextView
                        android:id="@+id/purifierDetail"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="5dp"
                        android:maxLines="2"
                        android:text="PM2.5 12 · 空气质量优"
                        android:textColor="@color/text_secondary"
                        android:textSize="11sp"
                        tools:text="PM2.5 12 · 空气质量优" />

                    <Space
                        android:layout_width="1dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="42dp"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/purifierLevelOne"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginEnd="3dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_soft_button"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="1 档"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp"
                            tools:text="1 档" />

                        <TextView
                            android:id="@+id/purifierLevelTwo"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginStart="3dp"
                            android:layout_marginEnd="3dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_soft_button_selected"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="2 档"
                            android:textColor="@color/white"
                            android:textSize="11sp"
                            android:textStyle="bold"
                            tools:text="2 档" />

                        <TextView
                            android:id="@+id/purifierLevelThree"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_marginStart="3dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_soft_button"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="3 档"
                            android:textColor="@color/text_secondary"
                            android:textSize="11sp"
                            tools:text="3 档" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>
    </ScrollView>

    <LinearLayout
        android:id="@+id/globalControlBar"
        android:layout_width="0dp"
        android:layout_height="92dp"
        android:background="@drawable/bg_bottom_bar"
        android:elevation="18dp"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="20dp"
        android:paddingEnd="20dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent">

        <ImageView
            android:layout_width="42dp"
            android:layout_height="42dp"
            android:background="@drawable/bg_icon"
            android:backgroundTint="@color/accent_soft"
            android:contentDescription="客厅总电源"
            android:padding="10dp"
            android:src="@drawable/ic_power"
            android:tint="@color/accent_dark" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="12dp"
            android:layout_marginEnd="10dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="客厅总控"
                android:textColor="@color/text_primary"
                android:textSize="15sp"
                android:textStyle="bold"
                tools:text="客厅总控" />

            <TextView
                android:id="@+id/globalSummary"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="3dp"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="4 台核心设备运行中"
                android:textColor="@color/text_secondary"
                android:textSize="11sp"
                tools:text="4 台核心设备运行中" />
        </LinearLayout>

        <TextView
            android:id="@+id/globalPowerButton"
            android:layout_width="108dp"
            android:layout_height="50dp"
            android:background="@drawable/bg_master_button"
            android:clickable="true"
            android:focusable="true"
            android:gravity="center"
            android:text="一键全关"
            android:textColor="@color/white"
            android:textSize="14sp"
            android:textStyle="bold"
            tools:text="一键全关" />
    </LinearLayout>
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `MainActivity.kt`

```kotlin
package com.example.livingroom

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.livingroom.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var activeScene = Scene.HOME
    private var roomState = MockRepository.stateFor(Scene.HOME)
    private var rendering = false

    private val sceneViews by lazy {
        linkedMapOf(
            Scene.HOME to binding.sceneHome,
            Scene.MOVIE to binding.sceneMovie,
            Scene.GUESTS to binding.sceneGuests,
            Scene.SLEEP to binding.sceneSleep
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureSystemBars()
        bindEnvironment()
        setupSceneListeners()
        setupDeviceListeners()
        setupGlobalControl()
        renderAll()
    }

    private fun configureSystemBars() {
        window.statusBarColor = color(R.color.screen_top)
        window.navigationBarColor = color(R.color.surface)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                window.decorView.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                window.decorView.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
    }

    private fun bindEnvironment() {
        val environment = MockRepository.environment

        binding.environmentTemperature.text = "${environment.temperature}°C"
        binding.environmentHumidity.text = "${environment.humidity}%"
        binding.environmentAirQuality.text = environment.airQuality
        binding.environmentPm25.text = "PM2.5 · ${environment.pm25}"
        binding.onlineDeviceBadge.text = "${environment.onlineDevices} 台设备在线"
    }

    private fun setupSceneListeners() {
        sceneViews.forEach { (scene, view) ->
            view.setOnClickListener {
                applyScene(scene)
            }
        }
    }

    private fun setupDeviceListeners() {
        binding.lampSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!rendering) {
                roomState = roomState.copy(
                    lampOn = isChecked,
                    lampBrightness = if (isChecked && roomState.lampBrightness == 0) {
                        DEFAULT_LAMP_BRIGHTNESS
                    } else {
                        roomState.lampBrightness
                    }
                )
                renderAll()
            }
        }

        binding.seekBrightness.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser && !rendering) {
                        roomState = roomState.copy(
                            lampOn = progress > 0,
                            lampBrightness = progress
                        )
                        renderAll()
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            }
        )

        binding.acSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!rendering) {
                roomState = roomState.copy(acOn = isChecked)
                renderAll()
            }
        }

        binding.acMinus.setOnClickListener {
            changeAcTemperature(-1)
        }

        binding.acPlus.setOnClickListener {
            changeAcTemperature(1)
        }

        binding.curtainOpen.setOnClickListener {
            updateCurtain(CurtainMode.OPEN)
        }

        binding.curtainClose.setOnClickListener {
            updateCurtain(CurtainMode.CLOSED)
        }

        binding.curtainPause.setOnClickListener {
            updateCurtain(CurtainMode.PAUSED)
        }

        binding.purifierSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!rendering) {
                roomState = roomState.copy(purifierOn = isChecked)
                renderAll()
            }
        }

        binding.purifierLevelOne.setOnClickListener {
            updatePurifierLevel(1)
        }

        binding.purifierLevelTwo.setOnClickListener {
            updatePurifierLevel(2)
        }

        binding.purifierLevelThree.setOnClickListener {
            updatePurifierLevel(3)
        }
    }

    private fun setupGlobalControl() {
        binding.globalPowerButton.setOnClickListener {
            if (hasRunningDevices()) {
                roomState = roomState.copy(
                    lampOn = false,
                    acOn = false,
                    purifierOn = false,
                    curtainMode = CurtainMode.PAUSED
                )
            } else {
                activeScene = Scene.HOME
                roomState = MockRepository.stateFor(Scene.HOME)
            }
            renderAll()
        }
    }

    private fun applyScene(scene: Scene) {
        activeScene = scene
        roomState = MockRepository.stateFor(scene)
        renderAll()
    }

    private fun changeAcTemperature(delta: Int) {
        if (!roomState.acOn) return

        val newTemperature = (roomState.acTargetTemperature + delta)
            .coerceIn(MIN_AC_TEMPERATURE, MAX_AC_TEMPERATURE)

        if (newTemperature != roomState.acTargetTemperature) {
            roomState = roomState.copy(acTargetTemperature = newTemperature)
            renderAll()
        }
    }

    private fun updateCurtain(mode: CurtainMode) {
        roomState = roomState.copy(curtainMode = mode)
        renderAll()
    }

    private fun updatePurifierLevel(level: Int) {
        if (!roomState.purifierOn) return

        roomState = roomState.copy(purifierLevel = level)
        renderAll()
    }

    private fun renderAll() {
        rendering = true
        try {
            renderScenes()
            renderLamp()
            renderAirConditioner()
            renderCurtain()
            renderPurifier()
            renderGlobalControl()
        } finally {
            rendering = false
        }
    }

    private fun renderScenes() {
        sceneViews.forEach { (scene, view) ->
            val selected = scene == activeScene
            view.isSelected = selected
            view.isActivated = selected
            view.setTextColor(
                color(
                    if (selected) R.color.accent_dark else R.color.text_secondary
                )
            )
            view.setTypeface(
                view.typeface,
                if (selected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
            )
            setBackground(
                view,
                if (selected) R.drawable.bg_scene_selected else R.drawable.bg_scene
            )
        }

        binding.sceneDescription.text = activeScene.description
    }

    private fun renderLamp() {
        binding.lampSwitch.isChecked = roomState.lampOn
        binding.seekBrightness.progress = roomState.lampBrightness
        binding.lampBrightnessValue.text = "${roomState.lampBrightness}%"

        binding.lampStatus.text = if (roomState.lampOn) {
            when {
                roomState.lampBrightness <= 25 -> "已开启 · 静谧微光"
                roomState.lampBrightness >= 90 -> "已开启 · 明亮照明"
                else -> "已开启 · 柔和暖光"
            }
        } else {
            "已关闭 · 亮度已记忆"
        }

        binding.lampHint.text = if (roomState.lampOn) {
            "拖动滑块，实时调节明暗"
        } else {
            "开启后恢复 ${roomState.lampBrightness}% 亮度"
        }

        binding.seekBrightness.isEnabled = roomState.lampOn
        binding.seekBrightness.alpha = if (roomState.lampOn) 1f else 0.35f
        binding.lampBrightnessValue.alpha = if (roomState.lampOn) 1f else 0.45f
    }

    private fun renderAirConditioner() {
        binding.acSwitch.isChecked = roomState.acOn
        binding.acTargetTemperature.text = "${roomState.acTargetTemperature}°"
        binding.acStatus.text = if (roomState.acOn) {
            if (roomState.acTargetTemperature >= 26) "静音送风运行中" else "制冷运行中"
        } else {
            "已关闭 · 当前为待机状态"
        }

        binding.acHint.text = if (roomState.acOn) {
            "可调范围 16–30°C"
        } else {
            "开启空调后可调节温度"
        }

        val controlsEnabled = roomState.acOn
        setEnabledWithAlpha(binding.acMinus, controlsEnabled)
        setEnabledWithAlpha(binding.acPlus, controlsEnabled)
        binding.acMinus.isEnabled =
            controlsEnabled && roomState.acTargetTemperature > MIN_AC_TEMPERATURE
        binding.acPlus.isEnabled =
            controlsEnabled && roomState.acTargetTemperature < MAX_AC_TEMPERATURE

        binding.acMinus.alpha = if (binding.acMinus.isEnabled) 1f else 0.35f
        binding.acPlus.alpha = if (binding.acPlus.isEnabled) 1f else 0.35f
        binding.acTargetTemperature.alpha = if (controlsEnabled) 1f else 0.45f
    }

    private fun renderCurtain() {
        when (roomState.curtainMode) {
            CurtainMode.OPEN -> {
                binding.curtainStatus.text = "窗帘已打开"
                binding.curtainDetail.text = "自然采光中 · 开度 100%"
            }

            CurtainMode.CLOSED -> {
                binding.curtainStatus.text = "窗帘已关闭"
                binding.curtainDetail.text = "遮光隐私模式 · 开度 0%"
            }

            CurtainMode.PAUSED -> {
                binding.curtainStatus.text = "窗帘已暂停"
                binding.curtainDetail.text = "停留在当前位置 · 开度 46%"
            }
        }

        renderActionButton(
            binding.curtainOpen,
            roomState.curtainMode == CurtainMode.OPEN
        )
        renderActionButton(
            binding.curtainClose,
            roomState.curtainMode == CurtainMode.CLOSED
        )
        renderActionButton(
            binding.curtainPause,
            roomState.curtainMode == CurtainMode.PAUSED
        )
    }

    private fun renderPurifier() {
        binding.purifierSwitch.isChecked = roomState.purifierOn
        binding.purifierStatus.text = if (roomState.purifierOn) {
            "${roomState.purifierLevel} 档运行中"
        } else {
            "净化器已关闭"
        }

        binding.purifierDetail.text = if (roomState.purifierOn) {
            when (roomState.purifierLevel) {
                1 -> "静音净化 · 适合夜间使用"
                3 -> "强劲净化 · 快速循环空气"
                else -> "PM2.5 ${MockRepository.environment.pm25} · 空气质量优"
            }
        } else {
            "空气质量数据仍会持续监测"
        }

        val levelButtons = listOf(
            binding.purifierLevelOne,
            binding.purifierLevelTwo,
            binding.purifierLevelThree
        )

        levelButtons.forEachIndexed { index, button ->
            val level = index + 1
            val selected = roomState.purifierOn && roomState.purifierLevel == level
            renderActionButton(button, selected)
            button.isEnabled = roomState.purifierOn
            button.alpha = if (roomState.purifierOn) 1f else 0.4f
        }
    }

    private fun renderGlobalControl() {
        val running = hasRunningDevices()
        val runningCount = countRunningDevices()

        binding.globalSummary.text = when {
            !running -> "客厅核心设备已待机"
            runningCount > 0 -> "$runningCount 台核心设备运行中"
            else -> "窗帘与传感器保持联动"
        }

        binding.globalPowerButton.text = if (running) "一键全关" else "一键开启"
        setBackground(
            binding.globalPowerButton,
            if (running) R.drawable.bg_master_button else R.drawable.bg_master_button_off
        )
    }

    private fun renderActionButton(view: TextView, selected: Boolean) {
        view.isSelected = selected
        view.setTextColor(
            color(if (selected) R.color.white else R.color.text_secondary)
        )
        view.setTypeface(
            view.typeface,
            if (selected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
        )
        setBackground(
            view,
            if (selected) {
                R.drawable.bg_soft_button_selected
            } else {
                R.drawable.bg_soft_button
            }
        )
    }

    private fun hasRunningDevices(): Boolean {
        return roomState.lampOn ||
            roomState.acOn ||
            roomState.purifierOn ||
            roomState.curtainMode != CurtainMode.PAUSED
    }

    private fun countRunningDevices(): Int {
        var count = 0
        if (roomState.lampOn) count++
        if (roomState.acOn) count++
        if (roomState.purifierOn) count++
        if (roomState.curtainMode == CurtainMode.OPEN) count++
        return count
    }

    private fun setEnabledWithAlpha(view: View, enabled: Boolean) {
        view.isEnabled = enabled
        view.alpha = if (enabled) 1f else 0.35f
    }

    private fun color(@ColorRes colorRes: Int): Int {
        return ContextCompat.getColor(this, colorRes)
    }

    private fun setBackground(view: View, @DrawableRes drawableRes: Int) {
        view.background = ContextCompat.getDrawable(this, drawableRes)
    }

    companion object {
        private const val MIN_AC_TEMPERATURE = 16
        private const val MAX_AC_TEMPERATURE = 30
        private const val DEFAULT_LAMP_BRIGHTNESS = 72
    }
}

private enum class Scene(val description: String) {
    HOME("暖光 72% · 空调 24°C · 窗帘打开"),
    MOVIE("微光 18% · 空调 25°C · 窗帘关闭"),
    GUESTS("灯光全亮 · 空调 23°C · 净化强劲"),
    SLEEP("主灯关闭 · 空调 26°C · 净化静音")
}

private enum class CurtainMode {
    OPEN,
    CLOSED,
    PAUSED
}

private data class EnvironmentSnapshot(
    val temperature: Int,
    val humidity: Int,
    val pm25: Int,
    val airQuality: String,
    val onlineDevices: Int
)

private data class RoomState(
    val lampOn: Boolean,
    val lampBrightness: Int,
    val acOn: Boolean,
    val acTargetTemperature: Int,
    val curtainMode: CurtainMode,
    val purifierOn: Boolean,
    val purifierLevel: Int
)

private object MockRepository {

    val environment = EnvironmentSnapshot(
        temperature = 24,
        humidity = 52,
        pm25 = 12,
        airQuality = "优",
        onlineDevices = 8
    )

    fun stateFor(scene: Scene): RoomState {
        return when (scene) {
            Scene.HOME -> RoomState(
                lampOn = true,
                lampBrightness = 72,
                acOn = true,
                acTargetTemperature = 24,
                curtainMode = CurtainMode.OPEN,
                purifierOn = true,
                purifierLevel = 2
            )

            Scene.MOVIE -> RoomState(
                lampOn = true,
                lampBrightness = 18,
                acOn = true,
                acTargetTemperature = 25,
                curtainMode = CurtainMode.CLOSED,
                purifierOn = true,
                purifierLevel = 1
            )

            Scene.GUESTS -> RoomState(
                lampOn = true,
                lampBrightness = 100,
                acOn = true,
                acTargetTemperature = 23,
                curtainMode = CurtainMode.OPEN,
                purifierOn = true,
                purifierLevel = 3
            )

            Scene.SLEEP -> RoomState(
                lampOn = false,
                lampBrightness = 10,
                acOn = true,
                acTargetTemperature = 26,
                curtainMode = CurtainMode.CLOSED,
                purifierOn = true,
                purifierLevel = 1
            )
        }
    }
}
```

页面采用固定双列设备网格，因此不需要额外的 `item_xxx.xml`。其中 `MainActivity.kt` 的包名需与项目应用包名保持一致，并确保模块已启用 ViewBinding：

```gradle
android {
    buildFeatures {
        viewBinding true
    }
}
```