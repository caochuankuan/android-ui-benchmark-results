设计思路：页面采用深色蓝灰背景搭配蓝绿色高亮色，营造“智能设备控制台”的科技感，同时通过大字号环境数据建立清晰的信息层级。顶部展示客厅环境概览，中部使用横向场景胶囊按钮快速切换模式，下方以双列卡片呈现核心设备控制。所有设备状态均使用 Mock 数据驱动，并通过 ViewBinding 实现开关、滑块、温度、窗帘状态及全局总开关的实时联动。

---

## `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="color_background">#F4F7FB</color>
    <color name="color_surface">#FFFFFF</color>
    <color name="color_primary">#2563EB</color>
    <color name="color_primary_dark">#1746B0</color>
    <color name="color_primary_soft">#E8F0FF</color>
    <color name="color_teal">#18B6A4</color>
    <color name="color_teal_soft">#E3F8F5</color>
    <color name="color_orange">#F59E0B</color>
    <color name="color_orange_soft">#FFF4DA</color>
    <color name="color_purple">#8B5CF6</color>
    <color name="color_purple_soft">#F0EBFF</color>
    <color name="color_text_primary">#172033</color>
    <color name="color_text_secondary">#6C7890</color>
    <color name="color_text_tertiary">#9AA5B8</color>
    <color name="color_border">#E7ECF3</color>
    <color name="color_success">#17A673</color>
    <color name="color_disabled">#CAD2DF</color>
</resources>
```

---

## `res/drawable/bg_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_background" />
</shape>
```

---

## `res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_surface" />
    <corners android:radius="20dp" />
    <stroke
        android:width="1dp"
        android:color="@color/color_border" />
</shape>
```

---

## `res/drawable/bg_card_active.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_primary_soft" />
    <corners android:radius="20dp" />
    <stroke
        android:width="1dp"
        android:color="@color/color_primary" />
</shape>
```

---

## `res/drawable/bg_scene_normal.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_surface" />
    <corners android:radius="18dp" />
    <stroke
        android:width="1dp"
        android:color="@color/color_border" />
</shape>
```

---

## `res/drawable/bg_scene_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_primary" />
    <corners android:radius="18dp" />
</shape>
```

---

## `res/drawable/bg_icon_blue.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_primary_soft" />
    <corners android:radius="15dp" />
</shape>
```

---

## `res/drawable/bg_icon_teal.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_teal_soft" />
    <corners android:radius="15dp" />
</shape>
```

---

## `res/drawable/bg_icon_orange.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_orange_soft" />
    <corners android:radius="15dp" />
</shape>
```

---

## `res/drawable/bg_icon_purple.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_purple_soft" />
    <corners android:radius="15dp" />
</shape>
```

---

## `res/drawable/seekbar_progress.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape>
            <corners android:radius="8dp" />
            <solid android:color="#DDE5F1" />
        </shape>
    </item>

    <item android:id="@android:id/progress">
        <clip>
            <shape>
                <corners android:radius="8dp" />
                <solid android:color="@color/color_primary" />
            </shape>
        </clip>
    </item>
</layer-list>
```

---

## `res/drawable/seekbar_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <size
        android:width="20dp"
        android:height="20dp" />
    <solid android:color="@color/color_primary" />
    <stroke
        android:width="3dp"
        android:color="@color/color_surface" />
    <corners android:radius="10dp" />
</shape>
```

---

## `res/drawable/bg_small_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape>
            <solid android:color="@color/color_primary_soft" />
            <corners android:radius="10dp" />
            <stroke
                android:width="1dp"
                android:color="@color/color_primary" />
        </shape>
    </item>

    <item>
        <shape>
            <solid android:color="#F4F7FB" />
            <corners android:radius="10dp" />
            <stroke
                android:width="1dp"
                android:color="@color/color_border" />
        </shape>
    </item>
</selector>
```

---

## `res/layout/item_light.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="220dp"
    android:padding="16dp"
    android:background="@drawable/bg_card">

    <TextView
        android:id="@+id/tvLightIcon"
        android:layout_width="42dp"
        android:layout_height="42dp"
        android:gravity="center"
        android:text="☼"
        android:textColor="@color/color_primary"
        android:textSize="25sp"
        android:background="@drawable/bg_icon_blue"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvLightTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:text="主灯"
        android:textColor="@color/color_text_primary"
        android:textSize="16sp"
        android:textStyle="bold"
        app:layout_constraintStart_toEndOf="@id/tvLightIcon"
        app:layout_constraintTop_toTopOf="@id/tvLightIcon" />

    <TextView
        android:id="@+id/tvLightSubtitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:layout_marginTop="2dp"
        android:text="客厅吸顶灯"
        android:textColor="@color/color_text_secondary"
        android:textSize="11sp"
        app:layout_constraintStart_toEndOf="@id/tvLightIcon"
        app:layout_constraintTop_toBottomOf="@id/tvLightTitle" />

    <androidx.appcompat.widget.SwitchCompat
        android:id="@+id/swLight"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvLightIcon" />

    <TextView
        android:id="@+id/tvLightPercent"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="28dp"
        android:text="亮度 80%"
        android:textColor="@color/color_text_primary"
        android:textSize="13sp"
        android:textStyle="bold"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvLightIcon" />

    <SeekBar
        android:id="@+id/seekLight"
        android:layout_width="match_parent"
        android:layout_height="32dp"
        android:layout_marginTop="8dp"
        android:max="100"
        android:progress="80"
        android:progressDrawable="@drawable/seekbar_progress"
        android:thumb="@drawable/seekbar_thumb"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvLightPercent" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## `res/layout/item_air_conditioner.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="220dp"
    android:padding="16dp"
    android:background="@drawable/bg_card">

    <TextView
        android:id="@+id/tvAcIcon"
        android:layout_width="42dp"
        android:layout_height="42dp"
        android:gravity="center"
        android:text="❄"
        android:textColor="@color/color_teal"
        android:textSize="23sp"
        android:background="@drawable/bg_icon_teal"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvAcTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:text="空调"
        android:textColor="@color/color_text_primary"
        android:textSize="16sp"
        android:textStyle="bold"
        app:layout_constraintStart_toEndOf="@id/tvAcIcon"
        app:layout_constraintTop_toTopOf="@id/tvAcIcon" />

    <TextView
        android:id="@+id/tvAcSubtitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:layout_marginTop="2dp"
        android:text="客厅中央空调"
        android:textColor="@color/color_text_secondary"
        android:textSize="11sp"
        app:layout_constraintStart_toEndOf="@id/tvAcIcon"
        app:layout_constraintTop_toBottomOf="@id/tvAcTitle" />

    <androidx.appcompat.widget.SwitchCompat
        android:id="@+id/swAc"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvAcIcon" />

    <TextView
        android:id="@+id/tvAcTemp"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="27dp"
        android:text="24°C"
        android:textColor="@color/color_text_primary"
        android:textSize="26sp"
        android:textStyle="bold"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvAcIcon" />

    <TextView
        android:id="@+id/btnAcMinus"
        android:layout_width="36dp"
        android:layout_height="36dp"
        android:layout_marginEnd="8dp"
        android:background="@drawable/bg_small_button"
        android:gravity="center"
        android:text="−"
        android:textColor="@color/color_text_primary"
        android:textSize="21sp"
        app:layout_constraintBottom_toBottomOf="@id/tvAcTemp"
        app:layout_constraintEnd_toStartOf="@id/btnAcPlus"
        app:layout_constraintTop_toTopOf="@id/tvAcTemp" />

    <TextView
        android:id="@+id/btnAcPlus"
        android:layout_width="36dp"
        android:layout_height="36dp"
        android:background="@drawable/bg_small_button"
        android:gravity="center"
        android:text="+"
        android:textColor="@color/color_text_primary"
        android:textSize="21sp"
        app:layout_constraintBottom_toBottomOf="@id/tvAcTemp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvAcTemp" />

    <TextView
        android:id="@+id/tvAcMode"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="制冷 · 自动风"
        android:textColor="@color/color_text_secondary"
        android:textSize="12sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvAcTemp" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## `res/layout/item_curtain.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="220dp"
    android:padding="16dp"
    android:background="@drawable/bg_card">

    <TextView
        android:id="@+id/tvCurtainIcon"
        android:layout_width="42dp"
        android:layout_height="42dp"
        android:gravity="center"
        android:text="▥"
        android:textColor="@color/color_orange"
        android:textSize="22sp"
        android:background="@drawable/bg_icon_orange"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvCurtainTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:text="电动窗帘"
        android:textColor="@color/color_text_primary"
        android:textSize="16sp"
        android:textStyle="bold"
        app:layout_constraintStart_toEndOf="@id/tvCurtainIcon"
        app:layout_constraintTop_toTopOf="@id/tvCurtainIcon" />

    <TextView
        android:id="@+id/tvCurtainSubtitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:layout_marginTop="2dp"
        android:text="南侧落地窗"
        android:textColor="@color/color_text_secondary"
        android:textSize="11sp"
        app:layout_constraintStart_toEndOf="@id/tvCurtainIcon"
        app:layout_constraintTop_toBottomOf="@id/tvCurtainTitle" />

    <TextView
        android:id="@+id/tvCurtainState"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="28dp"
        android:text="当前状态：已打开"
        android:textColor="@color/color_text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvCurtainIcon" />

    <LinearLayout
        android:id="@+id/curtainActions"
        android:layout_width="match_parent"
        android:layout_height="42dp"
        android:layout_marginTop="18dp"
        android:orientation="horizontal"
        app:layout_constraintTop_toBottomOf="@id/tvCurtainState">

        <TextView
            android:id="@+id/btnCurtainOpen"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_marginEnd="5dp"
            android:layout_weight="1"
            android:background="@drawable/bg_small_button"
            android:gravity="center"
            android:text="打开"
            android:textColor="@color/color_text_primary"
            android:textSize="12sp" />

        <TextView
            android:id="@+id/btnCurtainPause"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_marginHorizontal="5dp"
            android:layout_weight="1"
            android:background="@drawable/bg_small_button"
            android:gravity="center"
            android:text="暂停"
            android:textColor="@color/color_text_primary"
            android:textSize="12sp" />

        <TextView
            android:id="@+id/btnCurtainClose"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_marginStart="5dp"
            android:layout_weight="1"
            android:background="@drawable/bg_small_button"
            android:gravity="center"
            android:text="关闭"
            android:textColor="@color/color_text_primary"
            android:textSize="12sp" />
    </LinearLayout>
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## `res/layout/item_air_purifier.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="220dp"
    android:padding="16dp"
    android:background="@drawable/bg_card">

    <TextView
        android:id="@+id/tvPurifierIcon"
        android:layout_width="42dp"
        android:layout_height="42dp"
        android:gravity="center"
        android:text="✦"
        android:textColor="@color/color_purple"
        android:textSize="23sp"
        android:background="@drawable/bg_icon_purple"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvPurifierTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:text="空气净化器"
        android:textColor="@color/color_text_primary"
        android:textSize="16sp"
        android:textStyle="bold"
        app:layout_constraintStart_toEndOf="@id/tvPurifierIcon"
        app:layout_constraintTop_toTopOf="@id/tvPurifierIcon" />

    <TextView
        android:id="@+id/tvPurifierSubtitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="10dp"
        android:layout_marginTop="2dp"
        android:text="卧室外循环设备"
        android:textColor="@color/color_text_secondary"
        android:textSize="11sp"
        app:layout_constraintStart_toEndOf="@id/tvPurifierIcon"
        app:layout_constraintTop_toBottomOf="@id/tvPurifierTitle" />

    <androidx.appcompat.widget.SwitchCompat
        android:id="@+id/swPurifier"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvPurifierIcon" />

    <TextView
        android:id="@+id/tvPurifierStatus"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="28dp"
        android:text="运行良好 · PM2.5 优"
        android:textColor="@color/color_success"
        android:textSize="13sp"
        android:textStyle="bold"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvPurifierIcon" />

    <TextView
        android:id="@+id/tvPurifierLevel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="15dp"
        android:text="当前档位：二档"
        android:textColor="@color/color_text_secondary"
        android:textSize="12sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvPurifierStatus" />

    <LinearLayout
        android:id="@+id/purifierLevels"
        android:layout_width="match_parent"
        android:layout_height="34dp"
        android:layout_marginTop="7dp"
        android:orientation="horizontal"
        app:layout_constraintTop_toBottomOf="@id/tvPurifierLevel">

        <TextView
            android:id="@+id/btnLevelOne"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_marginEnd="5dp"
            android:layout_weight="1"
            android:background="@drawable/bg_small_button"
            android:gravity="center"
            android:text="一档"
            android:textSize="11sp" />

        <TextView
            android:id="@+id/btnLevelTwo"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_marginHorizontal="5dp"
            android:layout_weight="1"
            android:background="@drawable/bg_small_button"
            android:gravity="center"
            android:text="二档"
            android:textSize="11sp" />

        <TextView
            android:id="@+id/btnLevelThree"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_marginStart="5dp"
            android:layout_weight="1"
            android:background="@drawable/bg_small_button"
            android:gravity="center"
            android:text="三档"
            android:textSize="11sp" />
    </LinearLayout>
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_main"
    tools:context=".MainActivity">

    <ScrollView
        android:id="@+id/contentScroll"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:fillViewport="true"
        android:overScrollMode="never"
        app:layout_constraintBottom_toTopOf="@id/bottomBar"
        app:layout_constraintTop_toTopOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="20dp"
            android:paddingTop="24dp"
            android:paddingEnd="20dp"
            android:paddingBottom="24dp">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="智能客厅"
                android:textColor="@color/color_text_primary"
                android:textSize="27sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/tvGreeting"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="5dp"
                android:text="周三，下午好。家里一切舒适"
                android:textColor="@color/color_text_secondary"
                android:textSize="13sp" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="142dp"
                android:layout_marginTop="20dp"
                android:padding="18dp"
                android:background="@drawable/bg_card">

                <TextView
                    android:id="@+id/tvTemperature"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="24°"
                    android:textColor="@color/color_text_primary"
                    android:textSize="41sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvTemperatureLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="5dp"
                    android:text="室内温度"
                    android:textColor="@color/color_text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintBottom_toBottomOf="@id/tvTemperature"
                    app:layout_constraintStart_toEndOf="@id/tvTemperature" />

                <TextView
                    android:id="@+id/tvHumidity"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="52%"
                    android:textColor="@color/color_text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvTemperature" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="4dp"
                    android:text="湿度"
                    android:textColor="@color/color_text_secondary"
                    android:textSize="11sp"
                    app:layout_constraintBottom_toBottomOf="@id/tvHumidity"
                    app:layout_constraintStart_toEndOf="@id/tvHumidity" />

                <View
                    android:layout_width="1dp"
                    android:layout_height="72dp"
                    android:background="@color/color_border"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/tvAirQuality"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvAirQuality"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="优"
                    android:textColor="@color/color_success"
                    android:textSize="22sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toStartOf="@id/tvOnline"
                    app:layout_constraintHorizontal_bias="0.5"
                    app:layout_constraintStart_toEndOf="@id/tvHumidity"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:text="空气质量 PM2.5"
                    android:textColor="@color/color_text_secondary"
                    android:textSize="10sp"
                    app:layout_constraintEnd_toEndOf="@id/tvAirQuality"
                    app:layout_constraintStart_toStartOf="@id/tvAirQuality"
                    app:layout_constraintTop_toBottomOf="@id/tvAirQuality" />

                <TextView
                    android:id="@+id/tvOnline"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="8"
                    android:textColor="@color/color_primary"
                    android:textSize="22sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:text="在线设备"
                    android:textColor="@color/color_text_secondary"
                    android:textSize="10sp"
                    app:layout_constraintEnd_toEndOf="@id/tvOnline"
                    app:layout_constraintTop_toBottomOf="@id/tvOnline" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="25dp"
                android:text="快捷场景"
                android:textColor="@color/color_text_primary"
                android:textSize="18sp"
                android:textStyle="bold" />

            <HorizontalScrollView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:scrollbars="none">

                <LinearLayout
                    android:id="@+id/sceneRow"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/sceneHome"
                        android:layout_width="82dp"
                        android:layout_height="48dp"
                        android:layout_marginEnd="9dp"
                        android:background="@drawable/bg_scene_selected"
                        android:gravity="center"
                        android:text="⌂  回家"
                        android:textColor="@color/color_surface"
                        android:textSize="13sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/sceneMovie"
                        android:layout_width="82dp"
                        android:layout_height="48dp"
                        android:layout_marginEnd="9dp"
                        android:background="@drawable/bg_scene_normal"
                        android:gravity="center"
                        android:text="▶  观影"
                        android:textColor="@color/color_text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/sceneGuest"
                        android:layout_width="82dp"
                        android:layout_height="48dp"
                        android:layout_marginEnd="9dp"
                        android:background="@drawable/bg_scene_normal"
                        android:gravity="center"
                        android:text="♧  会客"
                        android:textColor="@color/color_text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/sceneSleep"
                        android:layout_width="82dp"
                        android:layout_height="48dp"
                        android:background="@drawable/bg_scene_normal"
                        android:gravity="center"
                        android:text="☾  睡眠"
                        android:textColor="@color/color_text_secondary"
                        android:textSize="13sp" />
                </LinearLayout>
            </HorizontalScrollView>

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="25dp"
                android:text="设备控制"
                android:textColor="@color/color_text_primary"
                android:textSize="18sp"
                android:textStyle="bold" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp">

                <include
                    android:id="@+id/cardLight"
                    layout="@layout/item_light"
                    android:layout_width="0dp"
                    android:layout_height="220dp"
                    android:layout_marginEnd="6dp"
                    app:layout_constraintEnd_toStartOf="@id/cardAc"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <include
                    android:id="@+id/cardAc"
                    layout="@layout/item_air_conditioner"
                    android:layout_width="0dp"
                    android:layout_height="220dp"
                    android:layout_marginStart="6dp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/cardLight"
                    app:layout_constraintTop_toTopOf="parent" />

                <include
                    android:id="@+id/cardCurtain"
                    layout="@layout/item_curtain"
                    android:layout_width="0dp"
                    android:layout_height="220dp"
                    android:layout_marginTop="12dp"
                    android:layout_marginEnd="6dp"
                    app:layout_constraint