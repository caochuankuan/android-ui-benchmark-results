## 设计思路

采用**深色科技风**主题，以深灰蓝背景（#1A1F2E）搭配青色主题色（#00D4AA）和温暖橙色辅助色（#FF9052）构建层次。顶部环境数据用 4 个数据卡片平铺，场景模式采用横向滚动的圆角胶囊按钮组，设备控制区用 2 列网格呈现卡片化控件。每个设备卡片内嵌专属交互组件（SeekBar 调光、加减按钮调温、三态切换等），通过 ConstraintLayout 精确对齐。整体留白 16dp，卡片圆角 16dp，点击涉及状态变色与数值联动，底部悬浮全局开关按钮。所有交互均在 MainActivity.kt 中通过 ViewBinding 实现，无需 RecyclerView，直接硬编码 4 个设备卡片以保证代码完整性。

---

## res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 主题色 -->
    <color name="primary">#00D4AA</color>
    <color name="primary_dark">#00B890</color>
    <color name="accent">#FF9052</color>
    
    <!-- 背景 -->
    <color name="background">#1A1F2E</color>
    <color name="card_background">#252B3A</color>
    <color name="card_elevated">#2D3447</color>
    
    <!-- 文本 -->
    <color name="text_primary">#FFFFFF</color>
    <color name="text_secondary">#9BA5B7</color>
    <color name="text_hint">#5A6478</color>
    
    <!-- 状态 -->
    <color name="status_on">#00D4AA</color>
    <color name="status_off">#5A6478</color>
    <color name="status_active">#FF9052</color>
    
    <!-- 覆盖层 -->
    <color name="overlay_light">#20FFFFFF</color>
    <color name="overlay_dark">#40000000</color>
</resources>
```

---

## res/values/strings.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">智能家居</string>
    <string name="living_room">客厅控制中心</string>
    <string name="temperature">温度</string>
    <string name="humidity">湿度</string>
    <string name="air_quality">空气质量</string>
    <string name="devices_online">在线设备</string>
    <string name="scene_home">回家</string>
    <string name="scene_movie">观影</string>
    <string name="scene_guest">会客</string>
    <string name="scene_sleep">睡眠</string>
    <string name="device_light">主灯</string>
    <string name="device_ac">空调</string>
    <string name="device_curtain">电动窗帘</string>
    <string name="device_purifier">空气净化器</string>
    <string name="brightness">亮度</string>
    <string name="target_temp">目标温度</string>
    <string name="curtain_open">开</string>
    <string name="curtain_close">合</string>
    <string name="curtain_pause">暂停</string>
    <string name="mode_auto">自动</string>
    <string name="mode_low">低速</string>
    <string name="mode_medium">中速</string>
    <string name="mode_high">高速</string>
    <string name="all_off">全部关闭</string>
</resources>
```

---

## res/drawable/bg_gradient.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="135"
        android:startColor="#1A1F2E"
        android:centerColor="#1F2535"
        android:endColor="#252B3A"
        android:type="linear"/>
</shape>
```

---

## res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/card_background"/>
    <corners android:radius="16dp"/>
</shape>
```

---

## res/drawable/bg_card_elevated.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape>
            <solid android:color="#10000000"/>
            <corners android:radius="16dp"/>
        </shape>
    </item>
    <item
        android:top="1dp"
        android:left="1dp"
        android:right="1dp"
        android:bottom="2dp">
        <shape>
            <solid android:color="@color/card_elevated"/>
            <corners android:radius="16dp"/>
        </shape>
    </item>
</layer-list>
```

---

## res/drawable/bg_scene_button.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/primary"/>
            <corners android:radius="20dp"/>
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/card_background"/>
            <corners android:radius="20dp"/>
            <stroke android:width="1dp" android:color="@color/text_hint"/>
        </shape>
    </item>
</selector>
```

---

## res/drawable/bg_button_round.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/card_background"/>
    <corners android:radius="8dp"/>
</shape>
```

---

## res/drawable/bg_primary_button.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/overlay_light">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/primary"/>
            <corners android:radius="24dp"/>
        </shape>
    </item>
</ripple>
```

---

## res/drawable/ic_temperature.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/accent"
        android:pathData="M15,13V5c0,-1.66 -1.34,-3 -3,-3S9,3.34 9,5v8c-1.21,0.91 -2,2.37 -2,4 0,2.76 2.24,5 5,5s5,-2.24 5,-5C17,15.37 16.21,13.91 15,13zM11,5c0,-0.55 0.45,-1 1,-1s1,0.45 1,1h-1v1h1v2h-1v1h1v2h-2V5z"/>
</vector>
```

---

## res/drawable/ic_humidity.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary"
        android:pathData="M12,2.69l5.66,5.66C18.54,9.23 19,10.56 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-1.44 0.46,-2.77 1.34,-3.65L12,2.69M12,20c3.31,0 6,-2.69 6,-6 0,-1.01 -0.3,-1.96 -0.82,-2.75L12,6.08l-5.18,5.17C6.3,12.04 6,12.99 6,14c0,3.31 2.69,6 6,6z"/>
</vector>
```

---

## res/drawable/ic_air.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#4CAF50"
        android:pathData="M14.5,17c0,1.65 -1.35,3 -3,3s-3,-1.35 -3,-3h2c0,0.55 0.45,1 1,1s1,-0.45 1,-1 -0.45,-1 -1,-1H2v-2h9.5C13.15,14 14.5,15.35 14.5,17zM19,6.5C19,4.57 17.43,3 15.5,3S12,4.57 12,6.5h2C14,5.67 14.67,5 15.5,5S17,5.67 17,6.5 16.33,8 15.5,8H2v2h13.5C17.43,10 19,8.43 19,6.5zM18.5,11H2v2h16.5c0.83,0 1.5,0.67 1.5,1.5S19.33,16 18.5,16v2c1.93,0 3.5,-1.57 3.5,-3.5S20.43,11 18.5,11z"/>
</vector>
```

---

## res/drawable/ic_devices.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_secondary"
        android:pathData="M4,6h18V4H4C2.9,4 2,4.9 2,6v11H0v3h14v-3H4V6zM23,8h-6c-0.55,0 -1,0.45 -1,1v10c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1V9C24,8.45 23.55,8 23,8zM22,17h-4v-7h4V17z"/>
</vector>
```

---

## res/drawable/ic_light.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/status_on"
        android:pathData="M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9V21zM12,2C8.14,2 5,5.14 5,9c0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74C19,5.14 15.86,2 12,2z"/>
</vector>
```

---

## res/drawable/ic_ac.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary"
        android:pathData="M22,3H2C0.9,3 0,3.9 0,5v10c0,1.1 0.9,2 2,2h20c1.1,0 2,-0.9 2,-2V5C24,3.9 23.1,3 22,3zM22,15H2V5h20V15zM4,19h4v-1H4V19zM10,19h4v-1h-4V19zM16,19h4v-1h-4V19z"/>
    <path
        android:fillColor="@color/primary"
        android:pathData="M6,8h2v6H6zM10,8h2v6h-2zM14,8h2v6h-2zM18,8h2v6h-2z"/>
</vector>
```

---

## res/drawable/ic_curtain.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/accent"
        android:pathData="M20,3H4v18h16V3zM11,19H6V5h5V19zM18,19h-5V5h5V19z"/>
</vector>
```

---

## res/drawable/ic_purifier.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#4CAF50"
        android:pathData="M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM12,20c-4.41,0 -8,-3.59 -8,-8s3.59,-8 8,-8 8,3.59 8,8 -3.59,8 -8,8zM12,6c-3.31,0 -6,2.69 -6,6s2.69,6 6,6 6,-2.69 6,-6 -2.69,-6 -6,-6zM12,16c-2.21,0 -4,-1.79 -4,-4s1.79,-4 4,-4 4,1.79 4,4 -1.79,4 -4,4z"/>
</vector>
```

---

## res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_gradient"
    android:fillViewport="true"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingStart="16dp"
        android:paddingEnd="16dp"
        android:paddingTop="24dp"
        android:paddingBottom="80dp">

        <!-- 顶部标题 -->
        <TextView
            android:id="@+id/tvTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/living_room"
            android:textColor="@color/text_primary"
            android:textSize="24sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <!-- 环境概览区域 -->
        <LinearLayout
            android:id="@+id/llEnvironment"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="20dp"
            android:orientation="horizontal"
            android:weightSum="4"
            app:layout_constraintTop_toBottomOf="@id/tvTitle">

            <!-- 温度 -->
            <LinearLayout
                android:id="@+id/cardTemperature"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:layout_marginEnd="8dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="12dp"
                android:gravity="center">

                <ImageView
                    android:layout_width="28dp"
                    android:layout_height="28dp"
                    android:src="@drawable/ic_temperature"
                    android:contentDescription="@string/temperature" />

                <TextView
                    android:id="@+id/tvTemperature"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="24°C"
                    android:textColor="@color/text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:text="@string/temperature"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp" />
            </LinearLayout>

            <!-- 湿度 -->
            <LinearLayout
                android:id="@+id/cardHumidity"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:layout_marginEnd="8dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="12dp"
                android:gravity="center">

                <ImageView
                    android:layout_width="28dp"
                    android:layout_height="28dp"
                    android:src="@drawable/ic_humidity"
                    android:contentDescription="@string/humidity" />

                <TextView
                    android:id="@+id/tvHumidity"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="52%"
                    android:textColor="@color/text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:text="@string/humidity"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp" />
            </LinearLayout>

            <!-- 空气质量 -->
            <LinearLayout
                android:id="@+id/cardAirQuality"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:layout_marginEnd="8dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="12dp"
                android:gravity="center">

                <ImageView
                    android:layout_width="28dp"
                    android:layout_height="28dp"
                    android:src="@drawable/ic_air"
                    android:contentDescription="@string/air_quality" />

                <TextView
                    android:id="@+id/tvAirQuality"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="优"
                    android:textColor="@color/text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:text="PM2.5"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp" />
            </LinearLayout>

            <!-- 在线设备 -->
            <LinearLayout
                android:id="@+id/cardDevices"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="12dp"
                android:gravity="center">

                <ImageView
                    android:layout_width="28dp"
                    android:layout_height="28dp"
                    android:src="@drawable/ic_devices"
                    android:contentDescription="@string/devices_online" />

                <TextView
                    android:id="@+id/tvDevicesOnline"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="4"
                    android:textColor="@color/text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:text="在线"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp" />
            </LinearLayout>

        </LinearLayout>

        <!-- 场景模式标题 -->
        <TextView
            android:id="@+id/tvSceneTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:text="场景模式"
            android:textColor="@color/text_primary"
            android:textSize="16sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/llEnvironment" />

        <!-- 场景模式横向切换栏 -->
        <HorizontalScrollView
            android:id="@+id/hsvScenes"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:scrollbars="none"
            app:layout_constraintTop_toBottomOf="@id/tvSceneTitle">

            <LinearLayout
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/btnSceneHome"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="12dp"
                    android:background="@drawable/bg_scene_button"
                    android:paddingStart="24dp"
                    android:paddingEnd="24dp"
                    android:paddingTop="12dp"
                    android:paddingBottom="12dp"
                    android:text="@string/scene_home"
                    android:textColor="@color/text_primary"
                  