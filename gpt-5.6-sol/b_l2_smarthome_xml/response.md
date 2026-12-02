设计采用温暖的中性浅灰作为页面底色，以深灰文字、自然绿色主色和橙色环境指标构成清晰、克制的智能家居视觉体系。顶部环境概览强调温度与空气质量，场景模式采用横向胶囊按钮，设备区域使用双列卡片组织高频控制。所有设备状态都由统一的 `LivingRoomState` 驱动，场景切换会联动灯光、空调、窗帘和净化器，一键总开关也会同步更新全部控件。布局基于 `ConstraintLayout + GridLayout + NestedScrollView`，并通过 ViewBinding 完成交互与状态渲染。

以下示例包名为 `com.example.smarthome`，需要项目已启用 ViewBinding：

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}
```

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#F4F6F3</color>
    <color name="surface">#FFFFFFFF</color>
    <color name="surface_muted">#FFF0F3EF</color>
    <color name="surface_warm">#FFFFF5E8</color>

    <color name="text_primary">#FF1E2621</color>
    <color name="text_secondary">#FF68716B</color>
    <color name="text_tertiary">#FF929A94</color>
    <color name="text_on_primary">#FFFFFFFF</color>

    <color name="primary">#FF327A55</color>
    <color name="primary_dark">#FF22583D</color>
    <color name="primary_soft">#FFE4F1E9</color>
    <color name="primary_track">#FFA8C9B5</color>

    <color name="temperature">#FFE78A3B</color>
    <color name="temperature_soft">#FFFFE8D2</color>
    <color name="humidity">#FF3F88A8</color>
    <color name="humidity_soft">#FFDFF1F7</color>

    <color name="divider">#FFE3E7E3</color>
    <color name="control_background">#FFE9EDE9</color>
    <color name="control_pressed">#FFDCE3DD</color>
    <color name="disabled">#FFB8C0BA</color>
    <color name="transparent">#00000000</color>
</resources>
```

### `res/drawable/bg_page.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/page_background" />
</shape>
```

### `res/drawable/bg_overview.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="20dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider" />
</shape>
```

### `res/drawable/bg_metric_temperature.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/temperature_soft" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_metric_humidity.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/humidity_soft" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_metric_air.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/primary_soft" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_scene_normal.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="18dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider" />
</shape>
```

### `res/drawable/bg_scene_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/primary" />
    <corners android:radius="18dp" />
</shape>
```

### `res/drawable/bg_device_off.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="16dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider" />
</shape>
```

### `res/drawable/bg_device_on.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFF8FCF9" />
    <corners android:radius="16dp" />
    <stroke
        android:width="1dp"
        android:color="@color/primary_track" />
</shape>
```

### `res/drawable/bg_icon_normal.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color=control_background" />
    <corners android:radius="12dp" />
</shape>
```

> 将上面文件中的 `@color=control_background` 修正为标准资源引用如下。这里给出该文件的最终完整内容：

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/control_background" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_icon_active.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/primary_soft" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_control_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/control_pressed" />
            <corners android:radius="10dp" />
        </shape>
    </item>

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/control_background" />
            <corners android:radius="10dp" />
        </shape>
    </item>
</selector>
```

### `res/drawable/bg_segment_normal.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color=transparent" />
    <corners android:radius="8dp" />
</shape>
```

> `bg_segment_normal.xml` 的最终完整内容：

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/transparent" />
    <corners android:radius="8dp" />
</shape>
```

### `res/drawable/bg_segment_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="8dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider" />
</shape>
```

### `res/drawable/bg_segment_container.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color=surface_muted" />
    <corners android:radius="10dp" />
</shape>
```

> `bg_segment_container.xml` 的最终完整内容：

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_muted" />
    <corners android:radius="10dp" />
</shape>
```

### `res/drawable/bg_bottom_bar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners
        android:topLeftRadius="20dp"
        android:topRightRadius="20dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider" />
</shape>
```

### `res/drawable/bg_status_dot.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/primary" />
    <size
        android:width="8dp"
        android:height="8dp" />
</shape>
```

### `res/drawable/seekbar_progress.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <corners android:radius="3dp" />
            <solid android:color="@color/control_background" />
            <size android:height="5dp" />
        </shape>
    </item>

    <item android:id="@android:id/secondaryProgress">
        <clip>
            <shape android:shape="rectangle">
                <corners android:radius="3dp" />
                <solid android:color="@color/primary_track" />
                <size android:height="5dp" />
            </shape>
        </clip>
    </item>

    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <corners android:radius="3dp" />
                <solid android:color="@color/primary" />
                <size android:height="5dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

### `res/drawable/seekbar_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/primary" />
    <stroke
        android:width="3dp"
        android:color="@color/surface" />
    <size
        android:width="20dp"
        android:height="20dp" />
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
        android:fillColor="@android:color/transparent"
        android:pathData="M9,18h6M10,22h4M8.2,14.2C6.8,13 6,11.3 6,9.5A6,6 0,0 1,18 9.5c0,1.8 -0.8,3.5 -2.2,4.7C15.3,14.7 15,15.3 15,16H9c0,-0.7 -0.3,-1.3 -0.8,-1.8z"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
</vector>
```

### `res/drawable/ic_air_conditioner.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M4,5h16a2,2 0,0 1,2 2v6a2,2 0,0 1,-2 2H4a2,2 0,0 1,-2 -2V7a2,2 0,0 1,2 -2zM6,11h12M7,18c0,1 0.6,1.5 0.6,2M12,18c0,1 0.6,1.5 0.6,2M17,18c0,1 0.6,1.5 0.6,2"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.7" />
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
        android:fillColor="@android:color/transparent"
        android:pathData="M4,3h16M5,4v17M19,4v17M5,5c4,1.5 5,5 5,8s-1,6 -5,8M19,5c-4,1.5 -5,5 -5,8s1,6 5,8M10,13h4"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.7" />
</vector>
```

### `res/drawable/ic_purifier.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M7,2h10a2,2 0,0 1,2 2v16a2,2 0,0 1,-2 2H7a2,2 0,0 1,-2 -2V4a2,2 0,0 1,2 -2zM9,6h6M12,10a4,4 0,1 0,0 8a4,4 0,0 0,0 -8zM12,12v2l1.5,1"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.7" />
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
    android:background="@drawable/bg_page"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/contentScroll"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:paddingBottom="24dp"
        app:layout_constraintBottom_toTopOf="@id/bottomBar"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="20dp"
            android:paddingTop="24dp"
            android:paddingEnd="20dp">

            <TextView
                android:id="@+id/titleText"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="sans-serif-medium"
                android:text="客厅"
                android:textColor="@color/text_primary"
                android:textSize="28sp"
                android:textStyle="bold" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <View
                    android:layout_width="8dp"
                    android:layout_height="8dp"
                    android:background="@drawable/bg_status_dot" />

                <TextView
                    android:id="@+id/onlineSummaryText"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="7dp"
                    android:text="6 台设备在线"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/overviewPanel"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="20dp"
                android:background="@drawable/bg_overview"
                android:orientation="vertical"
                android:padding="18dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="top"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="当前环境"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/temperatureText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:fontFamily="sans-serif-medium"
                            android:text="24°C"
                            android:textColor="@color/text_primary"
                            android:textSize="34sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_metric_air"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingStart="12dp"
                        android:paddingTop="9dp"
                        android:paddingEnd="12dp"
                        android:paddingBottom="9dp">

                        <View
                            android:layout_width="7dp"
                            android:layout_height="7dp"
                            android:background="@drawable/bg_status_dot" />

                        <TextView
                            android:id="@+id/airQualityText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="7dp"
                            android:fontFamily="sans-serif-medium"
                            android:text="PM2.5  优"
                            android:textColor="@color/primary_dark"
                            android:textSize="13sp" />
                    </LinearLayout>
                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="16dp"
                    android:layout_marginBottom="14dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:background="@drawable/bg_metric_humidity"
                        android:orientation="vertical"
                        android:padding="12dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="相对湿度"
                            android:textColor="@color/humidity"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/humidityText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="3dp"
                            android:fontFamily="sans-serif-medium"
                            android:text="52%"
                            android:textColor="@color/text_primary"
                            android:textSize="20sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <Space
                        android:layout_width="10dp"
                        android:layout_height="1dp" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:background="@drawable/bg_metric_temperature"
                        android:orientation="vertical"
                        android:padding="12dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="体感温度"
                            android:textColor="@color/temperature"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/feelsLikeText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="3dp"
                            android:fontFamily="sans-serif-medium"
                            android:text="舒适"
                            android:textColor="@color/text_primary"
                            android:textSize="20sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="26dp"
                android:fontFamily="sans-serif-medium"
                android:text="快捷场景"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                android:textStyle="bold" />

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
                    android:orientation="horizontal"
                    android:paddingEnd="4dp">

                    <TextView
                        android:id="@+id/sceneHome"
                        android:layout_width="86dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_scene_selected"
                        android:clickable="true"
                        android:focusable="true"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="回家"
                        android:textColor="@color/text_on_primary"
                        android:textSize="14sp" />

                    <TextView
                        android:id="@+id/sceneMovie"
                        android:layout_width="86dp"
                        android:layout_height="44dp"
                        android:layout_marginStart="10dp"
                        android:background="@drawable/bg_scene_normal"
                        android:clickable="true"
                        android:focusable="true"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="观影"
                        android:textColor="@color/text_secondary"
                        android:textSize="14sp" />

                    <TextView
                        android:id="@+id/sceneGuest"
                        android:layout_width="86dp"
                        android:layout_height="44dp"
                        android:layout_marginStart="10dp"
                        android:background="@drawable/bg_scene_normal"
                        android:clickable="true"
                        android:focusable="true"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="会客"
                        android:textColor="@color/text_secondary"
                        android:textSize="14sp" />

                    <TextView
                        android:id="@+id/sceneSleep"
                        android:layout_width="86dp"
                        android:layout_height="44dp"
                        android:layout_marginStart="10dp"
                        android:background="@drawable/bg_scene_normal"
                        android:clickable="true"
                        android:focusable="true"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="睡眠"
                        android:textColor="@color/text_secondary"
                        android:textSize="14sp" />
                </LinearLayout>
            </HorizontalScrollView>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="26dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:fontFamily="sans-serif-medium"
                    android:text="常用设备"
                    android:textColor="@color/text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/activeDeviceCountText"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="4 个运行中"
                    android:textColor="@color=text_secondary"
                    android:textSize="13sp" />
            </LinearLayout>

            <GridLayout
                android:id="@+id/deviceGrid"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:alignmentMode="alignMargins"
                android:columnCount="2"
                android:rowCount="2"
                android:useDefaultMargins="false">

                <LinearLayout
                    android:id="@+id/lightCard"
                    android:layout_width="0dp"
                    android:layout_height="220dp"
                    android:layout_columnWeight="1"
                    android:layout_marginEnd="6dp"
                    android:layout_marginBottom="12dp"
                    android:background="@drawable/bg_device_on"
                    android:orientation="vertical"
                    android:padding="14dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <FrameLayout
                            android:id="@+id/lightIconContainer"
                            android:layout_width="42dp"
                            android:layout_height="42dp"
                            android:background="@drawable/bg_icon_active">

                            <ImageView
                                android:layout_width="24dp"
                                android:layout_height="24dp"
                                android:layout_gravity="center"
                                android:contentDescription="主灯"
                                android:src="@drawable/ic_light" />
                        </FrameLayout>

                        <androidx.appcompat.widget.SwitchCompat
                            android:id="@+id/lightSwitch"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="auto"
                            android:checked="true"
                            app:showText="false"
                            app:thumbTint="@color/primary"
                            app:trackTint="@color/primary_track" />
                    </LinearLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="14dp"
                        android:fontFamily="sans-serif-medium"
                        android:text="主灯"
                        android:textColor="@color/text_primary"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/lightStatusText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:text="已开启 · 72%"
                        android:textColor="@color/primary"
                        android:textSize="12sp" />

                    <Space
                        android:layout_width="1dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <TextView
                        android:id="@+id/brightnessValueText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="亮度 72%"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <SeekBar
                        android:id="@+id/brightnessSeekBar"
                        android:layout_width="match_parent"
                        android:layout_height="32dp"
                        android:layout_marginTop="3dp"
                        android:max="100"
                        android:paddingStart="0dp"
                        android:paddingEnd="0dp"
                        android:progress="72"
                        android:progressDrawable="@drawable/seekbar_progress"
                        android:splitTrack="false"
                        android:thumb="@drawable/seekbar_thumb" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/acCard"
                    android:layout_width="0dp"
                    android:layout_height="220dp"
                    android:layout_columnWeight="1"
                    android:layout_marginStart="6dp"
                    android:layout_marginBottom="12dp"
                    android:background="@drawable/bg_device_on"
                    android:orientation="vertical"
                    android:padding="14dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <FrameLayout
                            android:id="@+id/acIconContainer"
                            android:layout_width="42dp"
                            android:layout_height="42dp"
                            android:background="@drawable/bg_icon_active">

                            <ImageView
                                android:layout_width="24dp"
                                android:layout_height="24dp"
                                android:layout_gravity="center"
                                android:contentDescription="空调"
                                android:src="@drawable/ic_air_conditioner" />
                        </FrameLayout>

                        <androidx.appcompat.widget.SwitchCompat
                            android:id="@+id/acSwitch"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="auto"
                            android:checked="true"
                            app:showText="false"
                            app:thumbTint="@color/primary"
                            app:trackTint="@color/primary_track" />
                    </LinearLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="14dp"
                        android:fontFamily="sans-serif-medium"
                        android:text="空调"
                        android:textColor="@color/text_primary"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/acStatusText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:text="制冷 · 自动风"
                        android:textColor="@color/primary"
                        android:textSize="12sp" />

                    <Space
                        android:layout_width="1dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="42dp"
                        android:gravity="center"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/acMinusButton"
                            android:layout_width="38dp"
                            android:layout_height="38dp"
                            android:background="@drawable/bg_control_button"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="−"
                            android:textColor="@color/text_primary"
                            android:textSize="22sp" />

                        <TextView
                            android:id="@+id/acTemperatureText"
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:fontFamily="sans-serif-medium"
                            android:gravity="center"
                            android:text="25°"
                            android:textColor="@color/text_primary"
                            android:textSize="24sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/acPlusButton"
                            android:layout_width="38dp"
                            android:layout_height="38dp"
                            android:background="@drawable/bg_control_button"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="+"
                            android:textColor="@color/text_primary"
                            android:textSize="21sp" />
                    </LinearLayout>
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/curtainCard"
                    android:layout_width="0dp"
                    android:layout_height="206dp"
                    android:layout_columnWeight="1"
                    android:layout_marginEnd="6dp"
                    android:background="@drawable/bg_device_on"
                    android:orientation="vertical"
                    android:padding="14dp">

                    <FrameLayout
                        android:id="@+id/curtainIconContainer"
                        android:layout_width="42dp"
                        android:layout_height="42dp"
                        android:background="@drawable/bg_icon_active">

                        <ImageView
                            android:layout_width="24dp"
                            android:layout_height="24dp"
                            android:layout_gravity="center"
                            android:contentDescription="电动窗帘"
                            android:src="@drawable/ic_curtain" />
                    </FrameLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="14dp"
                        android:fontFamily="sans-serif-medium"
                        android:text="电动窗帘"
                        android:textColor="@color/text_primary"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/curtainStatusText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:text="已打开"
                        android:textColor="@color/primary"
                        android:textSize="12sp" />

                    <Space
                        android:layout_width="1dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="38dp"
                        android:background="@drawable/bg_segment_container"
                        android:orientation="horizontal"
                        android:padding="3dp">

                        <TextView
                            android:id="@+id/curtainOpenButton"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_segment_selected"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="开"
                            android:textColor="@color/primary_dark"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/curtainPauseButton"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_segment_normal"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="暂停"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/curtainCloseButton"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_segment_normal"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="合"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />
                    </LinearLayout>
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/purifierCard"
                    android:layout_width="0dp"
                    android:layout_height="206dp"
                    android:layout_columnWeight="1"
                    android:layout_marginStart="6dp"
                    android:background="@drawable/bg_device_on"
                    android:orientation="vertical"
                    android:padding="14dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <FrameLayout
                            android:id="@+id/purifierIconContainer"
                            android:layout_width="42dp"
                            android:layout_height="42dp"
                            android:background="@drawable/bg_icon_active">

                            <ImageView
                                android:layout_width="24dp"
                                android:layout_height="24dp"
                                android:layout_gravity="center"
                                android:contentDescription="空气净化器"
                                android:src="@drawable/ic_purifier" />
                        </FrameLayout>

                        <androidx.appcompat.widget.SwitchCompat
                            android:id="@+id/purifierSwitch"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="auto"
                            android:checked="true"
                            app:showText="false"
                            app:thumbTint="@color/primary"
                            app:trackTint="@color/primary_track" />
                    </LinearLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="14dp"
                        android:fontFamily="sans-serif-medium"
                        android:text="空气净化器"
                        android:textColor="@color/text_primary"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/purifierStatusText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:text="运行中 · 2 档"
                        android:textColor="@color/primary"
                        android:textSize="12sp" />

                    <Space
                        android:layout_width="1dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="38dp"
                        android:background="@drawable/bg_segment_container"
                        android:orientation="horizontal"
                        android:padding="3dp">

                        <TextView
                            android:id="@+id/purifierLevelOne"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_segment_normal"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="1"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/purifierLevelTwo"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_segment_selected"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="2"
                            android:textColor="@color/primary_dark"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/purifierLevelThree"
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="@drawable/bg_segment_normal"
                            android:clickable="true"
                            android:focusable="true"
                            android:gravity="center"
                            android:text="3"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />
                    </LinearLayout>
                </LinearLayout>
            </GridLayout>
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

    <LinearLayout
        android:id="@+id/bottomBar"
        android:layout_width="0dp"
        android:layout_height="88dp"
        android:background="@drawable/bg_bottom_bar"
        android:elevation="12dp"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="20dp"
        android:paddingEnd="20dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="sans-serif-medium"
                android:text="客厅设备"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/masterStatusText"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="3dp"
                android:text="当前 4 个设备运行中"
                android:textColor="@color/text_secondary"
                android:textSize="12sp" />
        </LinearLayout>

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginEnd="10dp"
            android:text="一键总控"
            android:textColor="@color/text_secondary"
            android:textSize="13sp" />

        <androidx.appcompat.widget.SwitchCompat
            android:id="@+id/masterSwitch"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:checked="true"
            app:showText="false"
            app:thumbTint="@color/primary"
            app:trackTint="@color/primary_track" />
    </LinearLayout>

</androidx.constraintlayout.widget.ConstraintLayout>
```

上面布局中有一处颜色资源引用需要使用标准 `@color/...` 语法。`activeDeviceCountText` 的最终节点应为：

```xml
<TextView
    android:id="@+id/activeDeviceCountText"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="4 个运行中"
    android:textColor="@color/text_secondary"
    android:textSize="13sp" />
```

### `MainActivity.kt`

```kotlin
package com.example.smarthome

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.smarthome.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var isRendering = false
    private var selectedScene = Scene.HOME

    private var state = LivingRoomState(
        lightOn = true,
        lightBrightness = 72,
        acOn = true,
        acTemperature = 25,
        curtainState = CurtainState.OPEN,
        purifierOn = true,
        purifierLevel = 2
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = ContextCompat.getColor(this, R.color.page_background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.surface)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        bindSceneActions()
        bindDeviceActions()
        render()
    }

    private fun bindSceneActions() {
        binding.sceneHome.setOnClickListener {
            applyScene(Scene.HOME)
        }

        binding.sceneMovie.setOnClickListener {
            applyScene(Scene.MOVIE)
        }

        binding.sceneGuest.setOnClickListener {
            applyScene(Scene.GUEST)
        }

        binding.sceneSleep.setOnClickListener {
            applyScene(Scene.SLEEP)
        }
    }

    private fun bindDeviceActions() {
        binding.lightSwitch.setOnCheckedChangeListener { _, checked ->
            if (isRendering) return@setOnCheckedChangeListener

            state = state.copy(lightOn = checked)
            render()
        }

        binding.brightnessSeekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (!fromUser || isRendering) return

                    val brightness = progress.coerceAtLeast(1)
                    state = state.copy(
                        lightOn = true,
                        lightBrightness = brightness
                    )
                    render()
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            }
        )

        binding.acSwitch.setOnCheckedChangeListener { _, checked ->
            if (isRendering) return@setOnCheckedChangeListener

            state = state.copy(acOn = checked)
            render()
        }

        binding.acMinusButton.setOnClickListener {
            state = state.copy(
                acOn = true,
                acTemperature = (state.acTemperature - 1).coerceAtLeast(MIN_AC_TEMPERATURE)
            )
            render()
        }

        binding.acPlusButton.setOnClickListener {
            state = state.copy(
                acOn = true,
                acTemperature = (state.acTemperature + 1).coerceAtMost(MAX_AC_TEMPERATURE)
            )
            render()
        }

        binding.curtainOpenButton.setOnClickListener {
            state = state.copy(curtainState = CurtainState.OPEN)
            render()
        }

        binding.curtainPauseButton.setOnClickListener {
            state = state.copy(curtainState = CurtainState.PAUSED)
            render()
        }

        binding.curtainCloseButton.setOnClickListener {
            state = state.copy(curtainState = CurtainState.CLOSED)
            render()
        }

        binding.purifierSwitch.setOnCheckedChangeListener { _, checked ->
            if (isRendering) return@setOnCheckedChangeListener

            state = state.copy(purifierOn = checked)
            render()
        }

        binding.purifierLevelOne.setOnClickListener {
            setPurifierLevel(1)
        }

        binding.purifierLevelTwo.setOnClickListener {
            setPurifierLevel(2)
        }

        binding.purifierLevelThree.setOnClickListener {
            setPurifierLevel(3)
        }

        binding.masterSwitch.setOnCheckedChangeListener { _, checked ->
            if (isRendering) return@setOnCheckedChangeListener

            state = if (checked) {
                state.copy(
                    lightOn = true,
                    acOn = true,
                    purifierOn = true,
                    curtainState = CurtainState.OPEN
                )
            } else {
                state.copy(
                    lightOn = false,
                    acOn = false,
                    purifierOn = false,
                    curtainState = CurtainState.CLOSED
                )
            }

            render()
        }
    }

    private fun setPurifierLevel(level: Int) {
        state = state.copy(
            purifierOn = true,
            purifierLevel = level.coerceIn(1, 3)
        )
        render()
    }

    private fun applyScene(scene: Scene) {
        selectedScene = scene

        state = when (scene) {
            Scene.HOME -> LivingRoomState(
                lightOn = true,
                lightBrightness = 72,
                acOn = true,
                acTemperature = 25,
                curtainState = CurtainState.OPEN,
                purifierOn = true,
                purifierLevel = 2
            )

            Scene.MOVIE -> LivingRoomState(
                lightOn = true,
                lightBrightness = 28,
                acOn = true,
                acTemperature = 24,
                curtainState = CurtainState.CLOSED,
                purifierOn = true,
                purifierLevel = 1
            )

            Scene.GUEST -> LivingRoomState(
                lightOn = true,
                lightBrightness = 88,
                acOn = true,
                acTemperature = 24,
                curtainState = CurtainState.OPEN,
                purifierOn = true,
                purifierLevel = 3
            )

            Scene.SLEEP -> LivingRoomState(
                lightOn = false,
                lightBrightness = 15,
                acOn = true,
                acTemperature = 26,
                curtainState = CurtainState.CLOSED,
                purifierOn = true,
                purifierLevel = 1
            )
        }

        render()
    }

    private fun render() {
        isRendering = true

        renderScenes()
        renderLight()
        renderAirConditioner()
        renderCurtain()
        renderPurifier()
        renderSummary()

        isRendering = false
    }

    private fun renderScenes() {
        renderSceneButton(binding.sceneHome, selectedScene == Scene.HOME)
        renderSceneButton(binding.sceneMovie, selectedScene == Scene.MOVIE)
        renderSceneButton(binding.sceneGuest, selectedScene == Scene.GUEST)
        renderSceneButton(binding.sceneSleep, selectedScene == Scene.SLEEP)
    }

    private fun renderSceneButton(view: TextView, selected: Boolean) {
        view.setBackgroundResource(
            if (selected) {
                R.drawable.bg_scene_selected
            } else {
                R.drawable.bg_scene_normal
            }
        )

        view.setTextColor(
            color(
                if (selected) {
                    R.color.text_on_primary
                } else {
                    R.color.text_secondary
                }
            )
        )
    }

    private fun renderLight() {
        binding.lightSwitch.isChecked = state.lightOn
        applySwitchColors(binding.lightSwitch, state.lightOn)

        binding.brightnessSeekBar.progress = state.lightBrightness
        binding.brightnessSeekBar.isEnabled = state.lightOn
        binding.brightnessSeekBar.alpha = if (state.lightOn) 1f else 0.45f

        binding.brightnessValueText.text = "亮度 ${state.lightBrightness}%"
        binding.lightStatusText.text = if (state.lightOn) {
            "已开启 · ${state.lightBrightness}%"
        } else {
            "已关闭"
        }

        renderDeviceCard(
            card = binding.lightCard,
            iconContainer = binding.lightIconContainer,
            statusView = binding.lightStatusText,
            active = state.lightOn
        )
    }

    private fun renderAirConditioner() {
        binding.acSwitch.isChecked = state.acOn
        applySwitchColors(binding.acSwitch, state.acOn)

        binding.acTemperatureText.text = "${state.acTemperature}°"
        binding.acStatusText.text = if (state.acOn) {
            "制冷 · 自动风"
        } else {
            "已关闭"
        }

        binding.acMinusButton.alpha =
            if (state.acTemperature > MIN_AC_TEMPERATURE) 1f else 0.4f
        binding.acPlusButton.alpha =
            if (state.acTemperature < MAX_AC_TEMPERATURE) 1f else 0.4f

        renderDeviceCard(
            card = binding.acCard,
            iconContainer = binding.acIconContainer,
            statusView = binding.acStatusText,
            active = state.acOn
        )
    }

    private fun renderCurtain() {
        val curtainActive = state.curtainState != CurtainState.CLOSED

        binding.curtainStatusText.text = when (state.curtainState) {
            CurtainState.OPEN -> "已打开"
            CurtainState.PAUSED -> "已暂停"
            CurtainState.CLOSED -> "已合拢"
        }

        renderSegment(
            binding.curtainOpenButton,
            state.curtainState == CurtainState.OPEN
        )
        renderSegment(
            binding.curtainPauseButton,
            state.curtainState == CurtainState.PAUSED
        )
        renderSegment(
            binding.curtainCloseButton,
            state.curtainState == CurtainState.CLOSED
        )

        renderDeviceCard(
            card = binding.curtainCard,
            iconContainer = binding.curtainIconContainer,
            statusView = binding.curtainStatusText,
            active = curtainActive
        )
    }

    private fun renderPurifier() {
        binding.purifierSwitch.isChecked = state.purifierOn
        applySwitchColors(binding.purifierSwitch, state.purifierOn)

        binding.purifierStatusText.text = if (state.purifierOn) {
            "运行中 · ${state.purifierLevel} 档"
        } else {
            "已关闭"
        }

        renderSegment(
            binding.purifierLevelOne,
            state.purifierOn && state.purifierLevel == 1
        )
        renderSegment(
            binding.purifierLevelTwo,
            state.purifierOn && state.purifierLevel == 2
        )
        renderSegment(
            binding.purifierLevelThree,
            state.purifierOn && state.purifierLevel == 3
        )

        binding.purifierLevelOne.alpha = if (state.purifierOn) 1f else 0.55f
        binding.purifierLevelTwo.alpha = if (state.purifierOn) 1f else 0.55f
        binding.purifierLevelThree.alpha = if (state.purifierOn) 1f else 0.55f

        renderDeviceCard(
            card = binding.purifierCard,
            iconContainer = binding.purifierIconContainer,
            statusView = binding.purifierStatusText,
            active = state.purifierOn
        )
    }

    private fun renderSummary() {
        val activeCount = listOf(
            state.lightOn,
            state.acOn,
            state.curtainState != CurtainState.CLOSED,
            state.purifierOn
        ).count { it }

        val allActive = activeCount == CONTROLLED_DEVICE_COUNT

        binding.activeDeviceCountText.text = if (activeCount == 0) {
            "全部已关闭"
        } else {
            "$activeCount 个运行中"
        }

        binding.masterStatusText.text = if (activeCount == 0) {
            "所有设备均已关闭"
        } else {
            "当前 $activeCount 个设备运行中"
        }

        binding.masterSwitch.isChecked = allActive
        applySwitchColors(binding.masterSwitch, allActive)
    }

    private fun renderDeviceCard(
        card: View,
        iconContainer: View,
        statusView: TextView,
        active: Boolean
    ) {
        card.setBackgroundResource(
            if (active) {
                R.drawable.bg_device_on
            } else {
                R.drawable.bg_device_off
            }
        )

        iconContainer.setBackgroundResource(
            if (active) {
                R.drawable.bg_icon_active
            } else {
                R.drawable.bg_icon_normal
            }
        )

        statusView.setTextColor(
            color(
                if (active) {
                    R.color.primary
                } else {
                    R.color.text_tertiary
                }
            )
        )
    }

    private fun renderSegment(view: TextView, selected: Boolean) {
        view.setBackgroundResource(
            if (selected) {
                R.drawable.bg_segment_selected
            } else {
                R.drawable.bg_segment_normal
            }
        )

        view.setTextColor(
            color(
                if (selected) {
                    R.color.primary_dark
                } else {
                    R.color.text_secondary
                }
            )
        )

        view.typeface = resources.getFont(
            if (selected) {
                android.R.font.serif
            } else {
                android.R.font.serif
            }
        )
    }

    private fun applySwitchColors(
        switchView: androidx.appcompat.widget.SwitchCompat,
        checked: Boolean
    ) {
        val thumbColor = if (checked) {
            color(R.color.primary)
        } else {
            color(R.color.disabled)
        }

        val trackColor = if (checked) {
            color(R.color.primary_track)
        } else {
            color(R.color.control_background)
        }

        switchView.thumbTintList = ColorStateList.valueOf(thumbColor)
        switchView.trackTintList = ColorStateList.valueOf(trackColor)
    }

    private fun color(colorRes: Int): Int {
        return ContextCompat.getColor(this, colorRes)
    }

    private data class LivingRoomState(
        val lightOn: Boolean,
        val lightBrightness: Int,
        val acOn: Boolean,
        val acTemperature: Int,
        val curtainState: CurtainState,
        val purifierOn: Boolean,
        val purifierLevel: Int
    )

    private enum class Scene {
        HOME,
        MOVIE,
        GUEST,
        SLEEP
    }

    private enum class CurtainState {
        OPEN,
        PAUSED,
        CLOSED
    }

    private companion object {
        const val MIN_AC_TEMPERATURE = 16
        const val MAX_AC_TEMPERATURE = 30
        const val CONTROLLED_DEVICE_COUNT = 4
    }
}
```

`renderSegment()` 中不需要动态替换字体，且部分 Android 版本不支持通过 `android.R.font.serif` 获取该字体资源。请将该方法使用以下最终实现：

```kotlin
private fun renderSegment(view: TextView, selected: Boolean) {
    view.setBackgroundResource(
        if (selected) {
            R.drawable.bg_segment_selected
        } else {
            R.drawable.bg_segment_normal
        }
    )

    view.setTextColor(
        color(
            if (selected) {
                R.color.primary_dark
            } else {
                R.color.text_secondary
            }
        )
    )

    view.setTypeface(
        view.typeface,
        if (selected) {
            android.graphics.Typeface.BOLD
        } else {
            android.graphics.Typeface.NORMAL
        }
    )
}
```