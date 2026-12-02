## 设计思路

整体采用「深色沉浸 + 多彩功能色」的控制台风格：深海军蓝底色降低夜间刺眼感，四个设备分别绑定琥珀（灯）、青绿（空调）、紫罗兰（窗帘）、草绿（净化器）四种功能色，让状态一眼可辨。排版遵循 4/8dp 栅格，卡片统一 20dp 圆角 + 1dp 微描边营造悬浮层次，环境概览用渐变卡片作为视觉锚点。交互上，场景切换会联动全部设备预设并驱动窗帘开度动画，任何手动操作会自动降级为"自定义模式"，底部总控实时汇总运行状态；环境数据通过 Mock 定时器模拟真实波动（净化器开启时 PM2.5 逐步下降），让页面"活"起来。

---

### res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_page">#0E131B</color>
    <color name="bg_card">#171F2B</color>
    <color name="bg_card_stroke">#232E40</color>
    <color name="bg_elevated">#151D2A</color>
    <color name="bg_control">#222D3F</color>
    <color name="bg_control_stroke">#2E3B52</color>
    <color name="bg_track">#2A3547</color>

    <color name="text_primary">#F2F5F9</color>
    <color name="text_secondary">#8A94A6</color>
    <color name="text_tertiary">#5C6678</color>

    <color name="accent_amber">#FFC66B</color>
    <color name="accent_teal">#4DD0C4</color>
    <color name="accent_violet">#9B8CFF</color>
    <color name="accent_green">#6FD08C</color>
    <color name="accent_blue">#6FB7FF</color>
    <color name="accent_red">#FF8A80</color>

    <color name="amber_fill">#26FFC66B</color>
    <color name="amber_stroke">#66FFC66B</color>
    <color name="violet_fill">#339B8CFF</color>
    <color name="green_fill">#1E2A22</color>
    <color name="green_stroke">#2F4536</color>
</resources>
```

### res/color/scene_content.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true" android:color="@color/accent_amber" />
    <item android:color="@color/text_secondary" />
</selector>
```

### res/color/curtain_option_text.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true" android:color="@color/accent_violet" />
    <item android:color="@color/text_secondary" />
</selector>
```

### res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="20dp" />
    <solid android:color="@color/bg_card" />
    <stroke android:width="1dp" android:color="@color/bg_card_stroke" />
</shape>
```

### res/drawable/bg_env_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="24dp" />
    <gradient
        android:angle="315"
        android:startColor="#223452"
        android:endColor="#17202E"
        android:type="linear" />
    <stroke android:width="1dp" android:color="#2A3A55" />
</shape>
```

### res/drawable/bg_scene_chip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <corners android:radius="18dp" />
            <solid android:color="@color/amber_fill" />
            <stroke android:width="1dp" android:color="@color/amber_stroke" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <corners android:radius="18dp" />
            <solid android:color="@color/bg_card" />
            <stroke android:width="1dp" android:color="@color/bg_card_stroke" />
        </shape>
    </item>
</selector>
```

### res/drawable/bg_icon_circle.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#FFFFFF" />
    <size android:width="40dp" android:height="40dp" />
</shape>
```

### res/drawable/toggle_on.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <corners android:radius="15dp" />
            <solid android:color="@color/accent_amber" />
            <size android:width="52dp" android:height="30dp" />
        </shape>
    </item>
    <item
        android:width="24dp"
        android:height="24dp"
        android:gravity="end|center_vertical"
        android:right="3dp">
        <shape android:shape="oval">
            <solid android:color="#FFFFFF" />
        </shape>
    </item>
</layer-list>
```

### res/drawable/toggle_off.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <corners android:radius="15dp" />
            <solid android:color="@color/bg_track" />
            <size android:width="52dp" android:height="30dp" />
        </shape>
    </item>
    <item
        android:width="24dp"
        android:height="24dp"
        android:gravity="start|center_vertical"
        android:left="3dp">
        <shape android:shape="oval">
            <solid android:color="@color/text_secondary" />
        </shape>
    </item>
</layer-list>
```

### res/drawable/bg_toggle.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true" android:drawable="@drawable/toggle_on" />
    <item android:drawable="@drawable/toggle_off" />
</selector>
```

### res/drawable/seekbar_progress.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <corners android:radius="3dp" />
            <solid android:color="@color/bg_track" />
            <size android:height="6dp" />
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <corners android:radius="3dp" />
                <solid android:color="@color/accent_amber" />
                <size android:height="6dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

### res/drawable/seekbar_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/accent_amber" />
            <size android:width="18dp" android:height="18dp" />
        </shape>
    </item>
    <item android:width="10dp" android:height="10dp" android:gravity="center">
        <shape android:shape="oval">
            <solid android:color="#FFFFFF" />
        </shape>
    </item>
</layer-list>
```

### res/drawable/bg_circle_button.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/bg_control" />
    <stroke android:width="1dp" android:color="@color/bg_control_stroke" />
    <size android:width="36dp" android:height="36dp" />
</shape>
```

### res/drawable/bg_segment.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="12dp" />
    <solid android:color="#10161F" />
</shape>
```

### res/drawable/bg_curtain_option.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <corners android:radius="10dp" />
            <solid android:color="@color/violet_fill" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <corners android:radius="10dp" />
            <solid android:color="@android:color/transparent" />
        </shape>
    </item>
</selector>
```

### res/drawable/bg_mode_chip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="12dp" />
    <solid android:color="@color/green_fill" />
    <stroke android:width="1dp" android:color="@color/green_stroke" />
</shape>
```

### res/drawable/bg_bottom_bar.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:topLeftRadius="24dp" android:topRightRadius="24dp" />
    <solid android:color="@color/bg_elevated" />
    <stroke android:width="1dp" android:color="@color/bg_card_stroke" />
</shape>
```

### res/drawable/bg_button_secondary.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="14dp" />
    <solid android:color="@color/bg_control" />
    <stroke android:width="1dp" android:color="@color/bg_control_stroke" />
</shape>
```

### res/drawable/bg_pill.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="20dp" />
    <solid android:color="@color/green_fill" />
    <stroke android:width="1dp" android:color="@color/green_stroke" />
</shape>
```

### res/drawable/ic_home.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M12,3L4,10v10h5v-6h6v6h5V10L12,3z" />
</vector>
```

### res/drawable/ic_movie.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M3,5h18v11H3V5zM10,7.5v6l5,-3L10,7.5zM8,19h8v2H8V19z" />
</vector>
```

### res/drawable/ic_guest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M16,11c1.66,0 2.99,-1.34 2.99,-3S17.66,5 16,5c-1.66,0 -3,1.34 -3,3s1.34,3 3,3zM8,11c1.66,0 2.99,-1.34 2.99,-3S9.66,5 8,5C6.34,5 5,6.34 5,8s1.34,3 3,3zM8,13c-2.33,0 -7,1.17 -7,3.5V19h14v-2.5c0,-2.33 -4.67,-3.5 -7,-3.5zM16,13c-0.29,0 -0.62,0.02 -0.97,0.05 1.16,0.84 1.97,1.97 1.97,3.45V19h6v-2.5c0,-2.33 -4.67,-3.5 -7,-3.5z" />
</vector>
```

### res/drawable/ic_sleep.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M14,2c1.82,0 3.53,0.5 5,1.35C16.01,5.08 14,8.3 14,12s2.01,6.92 5,8.65C17.53,21.5 15.82,22 14,22C8.48,22 4,17.52 4,12S8.48,2 14,2z" />
</vector>
```

### res/drawable/ic_bulb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9v1zM12,2C8.14,2 5,5.14 5,9c0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74 0,-3.86 -3.14,-7 -7,-7z" />
</vector>
```

### res/drawable/ic_ac.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M22,11h-4.17l3.24,-3.24 -1.41,-1.42L15,11h-2V9l4.66,-4.66 -1.42,-1.41L13,6.17V2h-2v4.17L7.76,2.93 6.34,4.34 11,9v2H9L4.34,6.34 2.93,7.76 6.17,11H2v2h4.17l-3.24,3.24 1.41,1.42L9,13h2v2l-4.66,4.66 1.42,1.41L11,17.83V22h2v-4.17l3.24,3.24 1.42,-1.41L13,15v-2h2l4.66,4.66 1.41,-1.42L17.83,13H22v-2z" />
</vector>
```

### res/drawable/ic_curtain.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M3,3h18v2H3V3zM5,6h5c0,6 -1,12 -3,15H5V6zM14,6h5v15h-2c-2,-3 -3,-9 -3,-15z" />
</vector>
```

### res/drawable/ic_purifier.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M14.5,17c0,1.65 -1.35,3 -3,3s-3,-1.35 -3,-3h2c0,0.55 0.45,1 1,1s1,-0.45 1,-1 -0.45,-1 -1,-1H2v-2h9.5c1.65,0 3,1.35 3,3zM19,6.5C19,4.57 17.43,3 15.5,3S12,4.57 12,6.5h2c0,-0.83 0.67,-1.5 1.5,-1.5s1.5,0.67 1.5,1.5S16.33,8 15.5,8H2v2h13.5c1.93,0 3.5,-1.57 3.5,-3.5zM18.5,11H2v2h16.5c0.83,0 1.5,0.67 1.5,1.5S19.33,16 18.5,16v2c1.93,0 3.5,-1.57 3.5,-3.5S20.43,11 18.5,11z" />
</vector>
```

### res/drawable/ic_temp.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M15,13V5c0,-1.66 -1.34,-3 -3,-3S9,3.34 9,5v8c-1.21,0.91 -2,2.37 -2,4 0,2.76 2.24,5 5,5s5,-2.24 5,-5c0,-1.63 -0.79,-3.09 -2,-4zM11,5c0,-0.55 0.45,-1 1,-1s1,0.45 1,1v9.27c0.6,0.35 1,0.99 1,1.73 0,1.1 -0.9,2 -2,2s-2,-0.9 -2,-2c0,-0.74 0.4,-1.38 1,-1.73V5z" />
</vector>
```

### res/drawable/ic_humidity.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M12,2c-5.33,4.55 -8,8.48 -8,11.8 0,4.98 3.8,8.2 8,8.2s8,-3.22 8,-8.2C20,10.48 17.33,6.55 12,2zM12,20c-3.35,0 -6,-2.57 -6,-6.2 0,-2.34 1.95,-5.44 6,-9.14 4.05,3.7 6,6.79 6,9.14 0,3.63 -2.65,6.2 -6,6.2z" />
</vector>
```

### res/drawable/ic_air.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M6.05,8.05c-2.73,2.73 -2.73,7.15 -0.02,9.88 1.47,-3.4 4.09,-6.24 7.36,-7.93 -2.77,2.34 -4.71,5.61 -5.39,9.32 2.6,1.23 5.8,0.78 7.95,-1.37C19.43,14.47 20,4 20,4S9.53,4.57 6.05,8.05z" />
</vector>
```

### res/drawable/ic_devices.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M4,6h18V4H4c-1.1,0 -2,0.9 -2,2v11H0v3h14v-3H4V6zM23,8h-6c-0.55,0 -1,0.45 -1,1v10c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1V9c0,-0.55 -0.45,-1 -1,-1zM22,17h-4v-7h4v7z" />
</vector>
```

### res/drawable/ic_plus.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z" />
</vector>
```

### res/drawable/ic_minus.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M19,13H5v-2h14v2z" />
</vector>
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

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="20dp"
        android:layout_marginTop="20dp"
        android:layout_marginEnd="12dp"
        android:text="客厅控制中心"
        android:textColor="@color/text_primary"
        android:textSize="24sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvGateway"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="客厅控制中心" />

    <TextView
        android:id="@+id/tvSubtitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="20dp"
        android:layout_marginTop="4dp"
        android:layout_marginEnd="12dp"
        android:text="晚上好，欢迎回家 · 8 台设备已接入"
        android:textColor="@color/text_secondary"
        android:textSize="13sp"
        app:layout_constraintEnd_toStartOf="@id/tvGateway"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        tools:text="晚上好，欢迎回家 · 8 台设备已接入" />

    <TextView
        android:id="@+id/tvGateway"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginEnd="20dp"
        android:background="@drawable/bg_pill"
        android:paddingStart="12dp"
        android:paddingTop="6dp"
        android:paddingEnd="12dp"
        android:paddingBottom="6dp"
        android:text="● 网关在线"
        android:textColor="@color/accent_green"
        android:textSize="11sp"
        app:layout_constraintBottom_toBottomOf="@id/tvSubtitle"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvTitle"
        tools:text="● 网关在线" />

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollContent"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="16dp"
        android:clipToPadding="false"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintBottom_toTopOf="@id/bottomBar"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvSubtitle">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="20dp"
            android:paddingEnd="20dp"
            android:paddingBottom="24dp">

            <LinearLayout
                android:id="@+id/envCard"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_env_card"
                android:orientation="horizontal"
                android:paddingTop="18dp"
                android:paddingBottom="18dp">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:contentDescription="温度"
                        android:src="@drawable/ic_temp"
                        android:tint="@color/accent_amber" />

                    <TextView
                        android:id="@+id/tvTemp"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="24°"
                        android:textColor="@color/text_primary"
                        android:textSize="18sp"
                        android:textStyle="bold"
                        tools:text="24°" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:text="温度"
                        android:textColor="@color/text_tertiary"
                        android:textSize="11sp" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:contentDescription="湿度"
                        android:src="@drawable/ic_humidity"
                        android:tint="@color/accent_blue" />

                    <TextView
                        android:id="@+id/tvHumidity"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="52%"
                        android:textColor="@color/text_primary"
                        android:textSize="18sp"
                        android:textStyle="bold"
                        tools:text="52%" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:text="湿度"
                        android:textColor="@color/text_tertiary"
                        android:textSize="11sp" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:contentDescription="空气质量"
                        android:src="@drawable/ic_air"
                        android:tint="@color/accent_green" />

                    <TextView
                        android:id="@+id/tvAir"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="优"
                        android:textColor="@color/accent_green"
                        android:textSize="18sp"
                        android:textStyle="bold"
                        tools:text="优" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:text="PM2.5"
                        android:textColor="@color/text_tertiary"
                        android:textSize="11sp" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:contentDescription="在线设备"
                        android:src="@drawable/ic_devices"
                        android:tint="@color/accent_violet" />

                    <TextView
                        android:id="@+id/tvOnline"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="7 台"
                        android:textColor="@color/text_primary"
                        android:textSize="18sp"
                        android:textStyle="bold"
                        tools:text="7 台" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:text="在线设备"
                        android:textColor="@color/text_tertiary"
                        android:textSize="11sp" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="快捷场景"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tvSceneHint"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="当前：回家"
                    android:textColor="@color/text_tertiary"
                    android:textSize="12sp"
                    tools:text="当前：回家" />
            </LinearLayout>

            <HorizontalScrollView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:scrollbars="none">

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:id="@+id/chipHome"
                        android:layout_width="84dp"
                        android:layout_height="84dp"
                        android:layout_marginEnd="10dp"
                        android:background="@drawable/bg_scene_chip"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:orientation="vertical">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:contentDescription="回家"
                            android:duplicateParentState="true"
                            android:src="@drawable/ic_home"
                            android:tint="@color/scene_content" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:duplicateParentState="true"
                            android:text="回家"
                            android:textColor="@color/scene_content"
                            android:textSize="13sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/chipMovie"
                        android:layout_width="84dp"
                        android:layout_height="84dp"
                        android:layout_marginEnd="10dp"
                        android:background="@drawable/bg_scene_chip"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:orientation="vertical">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:contentDescription="观影"
                            android:duplicateParentState="true"
                            android:src="@drawable/ic_movie"
                            android:tint="@color/scene_content" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:duplicateParentState="true"
                            android:text="观影"
                            android:textColor="@color/scene_content"
                            android:textSize="13sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/chipGuest"
                        android:layout_width="84dp"
                        android:layout_height="84dp"
                        android:layout_marginEnd="10dp"
                        android:background="@drawable/bg_scene_chip"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:orientation="vertical">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:contentDescription="会客"
                            android:duplicateParentState="true"
                            android:src="@drawable/ic_guest"
                            android:tint="@color/scene_content" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:duplicateParentState="true"
                            android:text="会客"
                            android:textColor="@color/scene_content"
                            android:textSize="13sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/chipSleep"
                        android:layout_width="84dp"
                        android:layout_height="84dp"
                        android:background="@drawable/bg_scene_chip"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:orientation="vertical">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:contentDescription="睡眠"
                            android:duplicateParentState="true"
                            android:src="@drawable/ic_sleep"
                            android:tint="@color/scene_content" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:duplicateParentState="true"
                            android:text="睡眠"
                            android:textColor="@color/scene_content"
                            android:textSize="13sp" />
                    </LinearLayout>
                </LinearLayout>
            </HorizontalScrollView>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="设备控制"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tvRunning"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="4 台运行中"
                    android:textColor="@color/text_tertiary"
                    android:textSize="12sp"
                    tools:text="4 台运行中" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="0dp"
                    android:layout_height="200dp"
                    android:layout_marginEnd="12dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:padding="16dp">

                    <FrameLayout
                        android:id="@+id/lightIcon"
                        android:layout_width="40dp"
                        android:layout_height="40dp"
                        android:background="@drawable/bg_icon_circle"
                        android:backgroundTint="@color/amber_fill"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:layout_gravity="center"
                            android:contentDescription="主灯"
                            android:src="@drawable/ic_bulb"
                            android:tint="@color/accent_amber" />
                    </FrameLayout>

                    <View
                        android:id="@+id/toggleLight"
                        android:layout_width="52dp"
                        android:layout_height="30dp"
                        android:background="@drawable/bg_toggle"
                        android:clickable="true"
                        android:focusable="true"
                        app:layout_constraintBottom_toBottomOf="@id/lightIcon"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="@id/lightIcon" />

                    <TextView
                        android:id="@+id/tvLightName"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:text="主灯"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        android:textStyle="bold"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/lightIcon" />

                    <TextView
                        android:id="@+id/tvLightStatus"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:text="已开启 · 亮度 80%"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/tvLightName"
                        tools:text="已开启 · 亮度 80%" />

                    <LinearLayout
                        android:id="@+id/lightControls"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:orientation="horizontal">

                            <TextView
                                android:id="@+id/tvBrightness"
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_weight="1"
                                android:text="80%"
                                android:textColor="@color/accent_amber"
                                android:textSize="13sp"
                                android:textStyle="bold"
                                tools:text="80%" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="亮度"
                                android:textColor="@color/text_tertiary"
                                android:textSize="11sp" />
                        </LinearLayout>

                        <SeekBar
                            android:id="@+id/seekBrightness"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="6dp"
                            android:max="100"
                            android:maxHeight="6dp"
                            android:minHeight="6dp"
                            android:paddingStart="9dp"
                            android:paddingEnd="9dp"
                            android:progress="80"
                            android:progressDrawable="@drawable/seekbar_progress"
                            android:splitTrack="false"
                            android:thumb="@drawable/seekbar_thumb"
                            android:thumbOffset="0dp"
                            tools:progress="80" />
                    </LinearLayout>
                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="0dp"
                    android:layout_height="200dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:padding="16dp">

                    <FrameLayout
                        android:id="@+id/acIcon"
                        android:layout_width="40dp"
                        android:layout_height="40dp"
                        android:background="@drawable/bg_icon_circle"
                        android:backgroundTint="#264DD0C4"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:layout_gravity="center"
                            android:contentDescription="空调"
                            android:src="@drawable/ic_ac"
                            android:tint="@color/accent_teal" />
                    </FrameLayout>

                    <View
                        android:id="@+id/toggleAc"
                        android:layout_width="52dp"
                        android:layout_height="30dp"
                        android:background="@drawable/bg_toggle"
                        android:clickable="true"
                        android:focusable="true"
                        app:layout_constraintBottom_toBottomOf="@id/acIcon"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="@id/acIcon" />

                    <TextView
                        android:id="@+id/tvAcName"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:text="空调"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        android:textStyle="bold"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/acIcon" />

                    <TextView
                        android:id="@+id/tvAcStatus"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:text="制冷 · 目标 26°C"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/tvAcName"
                        tools:text="制冷 · 目标 26°C" />

                    <LinearLayout
                        android:id="@+id/acControls"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent">

                        <ImageView
                            android:id="@+id/btnAcMinus"
                            android:layout_width="36dp"
                            android:layout_height="36dp"
                            android:background="@drawable/bg_circle_button"
                            android:clickable="true"
                            android:contentDescription="降低温度"
                            android:focusable="true"
                            android:padding="8dp"
                            android:src="@drawable/ic_minus"
                            android:tint="@color/text_primary" />

                        <TextView
                            android:id="@+id/tvAcTemp"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:gravity="center"
                            android:text="26°"
                            android:textColor="@color/accent_teal"
                            android:textSize="22sp"
                            android:textStyle="bold"
                            tools:text="26°" />

                        <ImageView
                            android:id="@+id/btnAcPlus"
                            android:layout_width="36dp"
                            android:layout_height="36dp"
                            android:background="@drawable/bg_circle_button"
                            android:clickable="true"
                            android:contentDescription="升高温度"
                            android:focusable="true"
                            android:padding="8dp"
                            android:src="@drawable/ic_plus"
                            android:tint="@color/text_primary" />
                    </LinearLayout>
                </androidx.constraintlayout.widget.ConstraintLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="0dp"
                    android:layout_height="200dp"
                    android:layout_marginEnd="12dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:padding="16dp">

                    <FrameLayout
                        android:id="@+id/curtainIcon"
                        android:layout_width="40dp"
                        android:layout_height="40dp"
                        android:background="@drawable/bg_icon_circle"
                        android:backgroundTint="@color/violet_fill"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:layout_gravity="center"
                            android:contentDescription="电动窗帘"
                            android:src="@drawable/ic_curtain"
                            android:tint="@color/accent_violet" />
                    </FrameLayout>

                    <TextView
                        android:id="@+id/tvCurtainOpen"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="100%"
                        android:textColor="@color/accent_violet"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        app:layout_constraintBottom_toBottomOf="@id/curtainIcon"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="@id/curtainIcon"
                        tools:text="100%" />

                    <TextView
                        android:id="@+id/tvCurtainName"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:text="电动窗帘"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        android:textStyle="bold"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/curtainIcon" />

                    <TextView
                        android:id="@+id/tvCurtainStatus"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:text="已打开"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/tvCurtainName"
                        tools:text="已打开" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_segment"
                        android:orientation="horizontal"
                        android:padding="4dp"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent">

                        <TextView
                            android:id="@+id/btnCurtainOpen"
                            android:layout_width="0dp"
                            android:layout_height="34dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_curtain_option"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="打开"
                            android:textColor="@color/curtain_option_text"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/btnCurtainPause"
                            android:layout_width="0dp"
                            android:layout_height="34dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_curtain_option"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="暂停"
                            android:textColor="@color/curtain_option_text"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/btnCurtainClose"
                            android:layout_width="0dp"
                            android:layout_height="34dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_curtain_option"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="闭合"
                            android:textColor="@color/curtain_option_text"
                            android:textSize="12sp" />
                    </LinearLayout>
                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="0dp"
                    android:layout_height="200dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:padding="16dp">

                    <FrameLayout
                        android:id="@+id/purifierIcon"
                        android:layout_width="40dp"
                        android:layout_height="40dp"
                        android:background="@drawable/bg_icon_circle"
                        android:backgroundTint="#266FD08C"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:layout_gravity="center"
                            android:contentDescription="空气净化器"
                            android:src="@drawable/ic_purifier"
                            android:tint="@color/accent_green" />
                    </FrameLayout>

                    <View
                        android:id="@+id/togglePurifier"
                        android:layout_width="52dp"
                        android:layout_height="30dp"
                        android:background="@drawable/bg_toggle"
                        android:clickable="true"
                        android:focusable="true"
                        app:layout_constraintBottom_toBottomOf="@id/purifierIcon"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="@id/purifierIcon" />

                    <TextView
                        android:id="@+id/tvPurifierName"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:text="空气净化器"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        android:textStyle="bold"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/purifierIcon" />

                    <TextView
                        android:id="@+id/tvPurifierStatus"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:text="运行中 · 自动档"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/tvPurifierName"
                        tools:text="运行中 · 自动档" />

                    <LinearLayout
                        android:id="@+id/purifierControls"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toStartOf="parent">

                        <TextView
                            android:id="@+id/btnPurifierMode"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:background="@drawable/bg_mode_chip"
                            android:clickable="true"
                            android:focusable="true"
                            android:paddingStart="12dp"
                            android:paddingTop="8dp"
                            android:paddingEnd="12dp"
                            android:paddingBottom="8dp"
                            android:text="自动档"
                            android:textColor="@color/accent_green"
                            android:textSize="12sp"
                            android:textStyle="bold"
                            tools:text="自动档" />

                        <TextView
                            android:id="@+id/tvPurifierPm"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:gravity="end"
                            android:text="PM2.5 12"
                            android:textColor="@color/text_tertiary"
                            android:textSize="11sp"
                            tools:text="PM2.5 12" />
                    </LinearLayout>
                </androidx.constraintlayout.widget.ConstraintLayout>
            </LinearLayout>
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/bottomBar"
        android:layout_width="0dp"
        android:layout_height="84dp"
        android:background="@drawable/bg_bottom_bar"
        android:paddingStart="20dp"
        android:paddingEnd="20dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent">

        <View
            android:id="@+id/toggleMaster"
            android:layout_width="52dp"
            android:layout_height="30dp"
            android:background="@drawable/bg_toggle"
            android:clickable="true"
            android:focusable="true"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvMasterTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="12dp"
            android:layout_marginEnd="12dp"
            android:text="一键总控"
            android:textColor="@color/text_primary"
            android:textSize="15sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toTopOf="@id/tvMasterStatus"
            app:layout_constraintEnd_toStartOf="@id/btnAllOff"
            app:layout_constraintStart_toEndOf="@id/toggleMaster"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintVertical_chainStyle="packed" />

        <TextView
            android:id="@+id/tvMasterStatus"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="12dp"
            android:layout_marginTop="2dp"
            android:layout_marginEnd="12dp"
            android:text="4 台设备运行中"
            android:textColor="@color/text_secondary"
            android:textSize="12sp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toStartOf="@id/btnAllOff"
            app:layout_constraintStart_toEndOf="@id/toggleMaster"
            app:layout_constraintTop_toBottomOf="@id/tvMasterTitle"
            tools:text="4 台设备运行中" />

        <TextView
            android:id="@+id/btnAllOff"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_button_secondary"
            android:clickable="true"
            android:focusable="true"
            android:paddingStart="16dp"
            android:paddingTop="12dp"
            android:paddingEnd="16dp"
            android:paddingBottom="12dp"
            android:text="全部关闭"
            android:textColor="@color/text_primary"
            android:textSize="13sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.constraintlayout.widget.ConstraintLayout>
```

### MainActivity.kt

```kotlin
package com.example.smarthome

import android.animation.ValueAnimator
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.example.smarthome.databinding.ActivityMainBinding
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private enum class CurtainState { OPEN, PAUSED, CLOSED }

    private data class ScenePreset(
        val name: String,
        val lightOn: Boolean,
        val brightness: Int,
        val acOn: Boolean,
        val acTemp: Int,
        val curtainTarget: Int,
        val purifierOn: Boolean,
        val purifierMode: Int
    )

    private val scenes = listOf(
        ScenePreset("回家", true, 80, true, 26, 100, true, 0),
        ScenePreset("观影", true, 20, true, 24, 0, true, 3),
        ScenePreset("会客", true, 100, true, 25, 100, true, 2),
        ScenePreset("睡眠", false, 0, true, 27, 0, true, 3)
    )

    private val purifierModes = listOf("自动", "低速", "高速", "睡眠")

    private var lightOn = true
    private var brightness = 80
    private var acOn = true
    private var acTemp = 26
    private var purifierOn = true
    private var purifierMode = 0

    private var curtainState = CurtainState.OPEN
    private var curtainOpenness = 100
    private var curtainAnimator: ValueAnimator? = null

    private var selectedScene = 0

    private var humidity = 52
    private var pm25 = 12

    private val handler = Handler(Looper.getMainLooper())
    private val envTick = object : Runnable {
        override fun run() {
            humidity = (humidity + (-1..1).random()).coerceIn(45, 60)
            pm25 = if (purifierOn) {
                (pm25 - (1..2).random()).coerceIn(5, 60)
            } else {
                (pm25 + (0..1).random()).coerceIn(5, 60)
            }
            binding.tvHumidity.text = "$humidity%"
            when {
                pm25 <= 35 -> {
                    binding.tvAir.text = "优"
                    binding.tvAir.setTextColor(getColor(R.color.accent_green))
                }
                pm25 <= 75 -> {
                    binding.tvAir.text = "良"
                    binding.tvAir.setTextColor(getColor(R.color.accent_amber))
                }
                else -> {
                    binding.tvAir.text = "污染"
                    binding.tvAir.setTextColor(getColor(R.color.accent_red))
                }
            }
            binding.tvPurifierPm.text = "PM2.5 $pm25"
            handler.postDelayed(this, 5000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = getColor(R.color.bg_page)
        window.navigationBarColor = getColor(R.color.bg_elevated)

        setupListeners()
        applyScene(0)
        handler.postDelayed(envTick, 5000L)
    }

    private fun setupListeners() {
        val chips = listOf(binding.chipHome, binding.chipMovie, binding.chipGuest, binding.chipSleep)
        chips.forEachIndexed { index, chip ->
            chip.setOnClickListener { applyScene(index) }
        }

        binding.toggleLight.setOnClickListener {
            lightOn = !lightOn
            markCustom()
            renderLight()
            updateSummary()
        }

        binding.seekBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    brightness = progress
                    markCustom()
                    renderLight()
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        binding.toggleAc.setOnClickListener {
            acOn = !acOn
            markCustom()
            renderAc()
            updateSummary()
        }

        binding.btnAcMinus.setOnClickListener {
            if (acOn && acTemp > 16) {
                acTemp--
                markCustom()
                renderAc()
            }
        }

        binding.btnAcPlus.setOnClickListener {
            if (acOn && acTemp < 30) {
                acTemp++
                markCustom()
                renderAc()
            }
        }

        binding.btnCurtainOpen.setOnClickListener {
            curtainState = CurtainState.OPEN
            animateCurtainTo(100)
            markCustom()
            renderCurtain()
            updateSummary()
        }

        binding.btnCurtainPause.setOnClickListener {
            curtainAnimator?.cancel()
            curtainState = CurtainState.PAUSED
            markCustom()
            renderCurtain()
            updateSummary()
        }

        binding.btnCurtainClose.setOnClickListener {
            curtainState = CurtainState.CLOSED
            animateCurtainTo(0)
            markCustom()
            renderCurtain()
            updateSummary()
        }

        binding.togglePurifier.setOnClickListener {
            purifierOn = !purifierOn
            markCustom()
            renderPurifier()
            updateSummary()
        }

        binding.btnPurifierMode.setOnClickListener {
            if (purifierOn) {
                purifierMode = (purifierMode + 1) % purifierModes.size
                markCustom()
                renderPurifier()
            }
        }

        binding.toggleMaster.setOnClickListener {
            if (runningCount() > 0) {
                allOff()
            } else {
                applyScene(0)
            }
        }

        binding.btnAllOff.setOnClickListener { allOff() }
    }

    private fun applyScene(index: Int) {
        val preset = scenes[index]
        selectedScene = index

        lightOn = preset.lightOn
        brightness = preset.brightness
        acOn = preset.acOn
        acTemp = preset.acTemp
        purifierOn = preset.purifierOn
        purifierMode = preset.purifierMode
        curtainState = if (preset.curtainTarget > 0) CurtainState.OPEN else CurtainState.CLOSED
        animateCurtainTo(preset.curtainTarget)

        val chips = listOf(binding.chipHome, binding.chipMovie, binding.chipGuest, binding.chipSleep)
        chips.forEachIndexed { i, chip -> chip.isSelected = i == index }
        binding.tvSceneHint.text = "当前：${preset.name}"

        renderLight()
        renderAc()
        renderCurtain()
        renderPurifier()
        updateSummary()
    }

    private fun markCustom() {
        selectedScene = -1
        listOf(binding.chipHome, binding.chipMovie, binding.chipGuest, binding.chipSleep)
            .forEach { it.isSelected = false }
        binding.tvSceneHint.text = "自定义模式"
    }

    private fun allOff() {
        lightOn = false
        acOn = false
        purifierOn = false
        curtainState = CurtainState.CLOSED
        animateCurtainTo(0)
        markCustom()
        binding.tvSceneHint.text = "全部已关闭"
        renderLight()
        renderAc()
        renderCurtain()
        renderPurifier()
        updateSummary()
    }

    private fun animateCurtainTo(target: Int) {
        curtainAnimator?.cancel()
        if (curtainOpenness == target) {
            renderCurtain()
            return
        }
        curtainAnimator = ValueAnimator.ofInt(curtainOpenness, target).apply {
            duration = (abs(target - curtainOpenness) * 30L).coerceAtLeast(300L)
            addUpdateListener { animator ->
                curtainOpenness = animator.animatedValue as Int
                renderCurtain()
                updateSummary()
            }
            start()
        }
    }

    private fun renderLight() {
        binding.toggleLight.isSelected = lightOn
        binding.seekBrightness.isEnabled = lightOn
        binding.seekBrightness.progress = brightness
        binding.lightControls.alpha = if (lightOn) 1f else 0.35f
        binding.tvBrightness.text = "$brightness%"
        binding.tvLightStatus.text = if (lightOn) "已开启 · 亮度 $brightness%" else "已关闭"
    }

    private fun renderAc() {
        binding.toggleAc.isSelected = acOn
        binding.acControls.alpha = if (acOn) 1f else 0.35f
        binding.tvAcTemp.text = "$acTemp°"
        binding.tvAcStatus.text = if (acOn) "制冷 · 目标 $acTemp°C" else "已关闭"
    }

    private fun renderCurtain() {
        val moving = curtainAnimator?.isRunning == true
        binding.tvCurtainOpen.text = "$curtainOpenness%"
        binding.tvCurtainStatus.text = when (curtainState) {
            CurtainState.OPEN -> if (moving) "正在打开…" else "已打开"
            CurtainState.CLOSED -> if (moving) "正在闭合…" else "已闭合"
            CurtainState.PAUSED -> "已暂停 · 开度 $curtainOpenness%"
        }
        binding.btnCurtainOpen.isSelected = curtainState == CurtainState.OPEN
        binding.btnCurtainPause.isSelected = curtainState == CurtainState.PAUSED
        binding.btnCurtainClose.isSelected = curtainState == CurtainState.CLOSED
    }

    private fun renderPurifier() {
        binding.togglePurifier.isSelected = purifierOn
        binding.purifierControls.alpha = if (purifierOn) 1f else 0.35f
        binding.btnPurifierMode.text = "${purifierModes[purifierMode]}档"
        binding.tvPurifierStatus.text =
            if (purifierOn) "运行中 · ${purifierModes[purifierMode]}档" else "已关闭"
        binding.tvPurifierPm.text = "PM2.5 $pm25"
    }

    private fun runningCount(): Int {
        var count = 0
        if (lightOn) count++
        if (acOn) count++
        if (purifierOn) count++
        if (curtainOpenness > 0) count++
        return count
    }

    private fun updateSummary() {
        val poweredCount = listOf(lightOn, acOn, purifierOn).count { it }
        val online = 4 + poweredCount
        val running = runningCount()
        binding.tvOnline.text = "$online 台"
        binding.tvRunning.text = "$running 台运行中"
        binding.toggleMaster.isSelected = running > 0
        binding.tvMasterStatus.text =
            if (running > 0) "$running 台设备运行中" else "所有设备已关闭"
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        curtainAnimator?.cancel()
        curtainAnimator = null
    }
}
```

---

**接入说明**：默认工程模板（`minSdk 24`、已启用 `viewBinding true`、依赖 `appcompat` + `constraintlayout`）下，将包名保持为 `com.example.smarthome` 即可直接编译运行。若包名不同，仅需修改 `MainActivity.kt` 首行 package 与 binding import。页面包含场景联动、亮度实时调节、温度步进、窗帘开度动画（可中途暂停）、净化器档位循环、环境数据 Mock 波动与全局总控，全部交互闭环可用。