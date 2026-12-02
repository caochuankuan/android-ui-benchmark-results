以下为严格还原设计图的完整 Android 页面实现。已使用 `ConstraintLayout` + `NestedScrollView` 控制整体层级与滚动，所有列表（预设标签、均衡器滑块、底部效果卡片）均使用 `RecyclerView` 实现，垂直滑块通过 `FrameLayout` 动态计算高度与 `Thumb` 位移精确还原，所有圆角、描边、矢量图形均提供了独立的 Drawable XML。

---

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_page">#F7F2F7</color>
    <color name="bg_eq_card">#EFE9EF</color>
    <color name="bg_card">#FDFBFD</color>
    <color name="purple_primary">#7E2A84</color>
    <color name="purple_light">#EADCF0</color>
    <color name="pink_light">#F8DCEF</color>
    <color name="track_gray">#E3DCE3</color>
    <color name="switch_off">#E0E0E0</color>
    <color name="text_dark">#1C1B1F</color>
    <color name="text_gray">#625B71</color>
    <color name="white">#FFFFFF</color>
    <color name="stroke_light">#E8E0E8</color>
    <color name="arc_gray">#DCD6DC</color>
    <color name="dot_knob">#49454F</color>
</resources>
```

---

### `res/drawable/bg_tab_default.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <stroke android:width="1dp" android:color="@color/stroke_light" />
    <corners android:radius="18dp" />
</shape>
```

---

### `res/drawable/bg_tab_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_primary" />
    <corners android:radius="18dp" />
</shape>
```

---

### `res/drawable/bg_chip_pop.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_light" />
    <corners android:radius="16dp" />
</shape>
```

---

### `res/drawable/bg_gain.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/pink_light" />
</shape>
```

---

### `res/drawable/bg_slider_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/track_gray" />
    <corners android:radius="18dp" />
</shape>
```

---

### `res/drawable/bg_slider_progress.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_primary" />
    <corners android:radius="18dp" />
</shape>
```

---

### `res/drawable/bg_equalizer_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_eq_card" />
    <stroke android:width="1dp" android:color="@color/stroke_light" />
    <corners android:radius="24dp" />
</shape>
```

---

### `res/drawable/bg_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <stroke android:width="1dp" android:color="@color/stroke_light" />
    <corners android:radius="16dp" />
</shape>
```

---

### `res/drawable/bg_dot_indicator.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple_primary" />
    <size android:width="6dp" android:height="6dp" />
</shape>
```

---

### `res/drawable/bg_dot_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/track_gray" />
    <size android:width="6dp" android:height="6dp" />
</shape>
```

---

### `res/drawable/bg_dot_knob.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/dot_knob" />
    <size android:width="8dp" android:height="8dp" />
</shape>
```

---

### `res/drawable/bg_power.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple_primary" />
    <size android:width="32dp" android:height="32dp" />
</shape>
```

---

### `res/drawable/ic_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- 中心圆 -->
    <path
        android:fillColor="@color/white"
        android:pathData="M12,12 m-6,0 a6,6 0 1,0 12,0 a6,6 0 1,0 -12,0" />
    <!-- 8 个花瓣/齿 -->
    <path android:fillColor="@color/white" android:pathData="M12,3 a2.5,2.5 0 1,0 0.1,0" />
    <path android:fillColor="@color/white" android:pathData="M18.36,5.64 a2.5,2.5 0 1,0 0.1,0" />
    <path android:fillColor="@color/white" android:pathData="M21,12 a2.5,2.5 0 1,0 0.1,0" />
    <path android:fillColor="@color/white" android:pathData="M18.36,18.36 a2.5,2.5 0 1,0 0.1,0" />
    <path android:fillColor="@color/white" android:pathData="M12,21 a2.5,2.5 0 1,0 0.1,0" />
    <path android:fillColor="@color/white" android:pathData="M5.64,18.36 a2.5,2.5 0 1,0 0.1,0" />
    <path android:fillColor="@color/white" android:pathData="M3,12 a2.5,2.5 0 1,0 0.1,0" />
    <path android:fillColor="@color/white" android:pathData="M5.64,5.64 a2.5,2.5 0 1,0 0.1,0" />
</vector>
```

---

### `res/drawable/ic_back.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M15,4 L7,12 L15,20"
        android:strokeColor="@color/text_dark"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="@android:color/transparent" />
</vector>
```

---

### `res/drawable/ic_wave_top.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M5,10 L5,14 M9.5,6 L9.5,18 M14,8 L14,16 M18.5,10 L18.5,14"
        android:strokeColor="@color/text_dark"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:fillColor="@android:color/transparent" />
</vector>
```

---

### `res/drawable/ic_power.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M12,3 L12,11"
        android:strokeColor="@color/white"
        android:strokeWidth="2.5"
        android:strokeLineCap="round"
        android:fillColor="@android:color/transparent" />
    <path
        android:pathData="M 7.76,7.76 A 6,6 0 1 0 16.24,7.76"
        android:strokeColor="@color/white"
        android:strokeWidth="2.5"
        android:strokeLineCap="round"
        android:fillColor="@android:color/transparent" />
</vector>
```

---

### `res/drawable/ic_knob_arc.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="96dp"
    android:height="96dp"
    android:viewportWidth="100"
    android:viewportHeight="100">
    <!-- 270° 圆弧：从左下(21.7, 78.3) 顺时针绕上方至右下(78.3, 78.3) -->
    <path
        android:pathData="M 21.7,78.3 A 40,40 0 1 1 78.3,78.3"
        android:strokeColor="@color/arc_gray"
        android:strokeWidth="3"
        android:strokeLineCap="round"
        android:fillColor="@android:color/transparent" />
</vector>
```

---

### `res/drawable/ic_bass_wave.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="50dp"
    android:viewportWidth="30"
    android:viewportHeight="60">
    <path
        android:pathData="M 15,4 C 4,10 26,16 15,22 C 4,28 26,34 15,40 C 4,46 26,52 15,58"
        android:strokeColor="@color/purple_primary"
        android:strokeWidth="3"
        android:strokeLineCap="round"
        android:fillColor="@android:color/transparent" />
</vector>
```

---

### `res/drawable/switch_track_selector.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/purple_light" />
            <stroke android:width="1dp" android:color="@color/purple_primary" />
            <corners android:radius="12dp" />
            <size android:width="48dp" android:height="24dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/switch_off" />
            <corners android:radius="12dp" />
            <size android:width="48dp" android:height="24dp" />
        </shape>
    </item>
</selector>
```

---

### `res/drawable/switch_thumb_selector.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <inset android:insetLeft="2dp" android:insetTop="2dp" android:insetRight="2dp" android:insetBottom="2dp">
            <shape android:shape="oval">
                <solid android:color="@color/purple_primary" />
                <size android:width="20dp" android:height="20dp" />
            </shape>
        </inset>
    </item>
    <item>
        <inset android:insetLeft="2dp" android:insetTop="2dp" android:insetRight="2dp" android:insetBottom="2dp">
            <shape android:shape="oval">
                <solid android:color="@color/white" />
                <stroke android:width="1dp" android:color="@color/switch_off" />
                <size android:width="20dp" android:height="20dp" />
            </shape>
        </inset>
    </item>
</selector>
```

---

### `res/layout/item_tab.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<TextView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/tvTab"
    android:layout_width="wrap_content"
    android:layout_height="36dp"
    android:minWidth="72dp"
    android:gravity="center"
    android:paddingStart="16dp"
    android:paddingEnd="16dp"
    android:background="@drawable/bg_tab_default"
    android:textColor="@color/text_dark"
    android:textSize="13sp"
    android:textStyle="bold"
    android:layout_marginEnd="8dp"
    tools:text="ROCK" />
```

---

### `res/layout/item_slider.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="0dp"
    android:layout_height="wrap_content"
    android:layout_weight="1"
    android:orientation="vertical"
    android:gravity="center_horizontal">

    <TextView
        android:id="@+id/tvGain"
        android:layout_width="24dp"
        android:layout_height="24dp"
        android:background="@drawable/bg_gain"
        android:gravity="center"
        android:textColor="@color/purple_primary"
        android:textSize="11sp"
        android:textStyle="bold"
        tools:text="+4" />

    <FrameLayout
        android:id="@+id/trackContainer"
        android:layout_width="36dp"
        android:layout_height="180dp"
        android:layout_marginTop="8dp">

        <View
            android:id="@+id/viewTrack"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:background="@drawable/bg_slider_track" />

        <View
            android:id="@+id/viewProgress"
            android:layout_width="match_parent"
            android:layout_height="90dp"
            android:layout_gravity="bottom"
            android:background="@drawable/bg_slider_progress" />

        <ImageView
            android:id="@+id/ivThumb"
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:layout_gravity="bottom|center_horizontal"
            android:layout_marginBottom="78dp"
            android:src="@drawable/ic_thumb" />

    </FrameLayout>

    <TextView
        android:id="@+id/tvFreq"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:textColor="@color/text_gray"
        android:textSize="10sp"
        tools:text="125Hz" />

</LinearLayout>
```

---

### `res/layout/item_effect.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="140dp"
    android:layout_height="170dp"
    android:layout_marginEnd="12dp"
    android:background="@drawable/bg_card"
    android:elevation="2dp"
    android:gravity="center_horizontal"
    android:orientation="vertical"
    android:paddingTop="16dp"
    android:paddingBottom="16dp">

    <FrameLayout
        android:layout_width="96dp"
        android:layout_height="96dp">

        <ImageView
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:src="@drawable/ic_knob_arc" />

        <ImageView
            android:id="@+id/ivWave"
            android:layout_width="20dp"
            android:layout_height="50dp"
            android:layout_gravity="start|center_vertical"
            android:layout_marginStart="6dp"
            android:src="@drawable/ic_bass_wave"
            android:visibility="gone"
            tools:visibility="visible" />

        <ImageView
            android:id="@+id/ivDot"
            android:layout_width="8dp"
            android:layout_height="8dp"
            android:layout_gravity="start|bottom"
            android:layout_marginStart="17dp"
            android:layout_marginBottom="17dp"
            android:src="@drawable/bg_dot_knob" />

        <TextView
            android:id="@+id/tvPercent"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="center"
            android:textColor="@color/text_dark"
            android:textSize="16sp"
            android:textStyle="bold"
            tools:text="29%" />

    </FrameLayout>

    <androidx.appcompat.widget.SwitchCompat
        android:id="@+id/switchEffect"
        android:layout_width="48dp"
        android:layout_height="24dp"
        android:layout_marginTop="12dp"
        android:minWidth="0dp"
        android:minHeight="0dp"
        android:padding="0dp"
        android:thumb="@drawable/switch_thumb_selector"
        app:track="@drawable/switch_track_selector"
        tools:checked="true" />

    <TextView
        android:id="@+id/tvName"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:textColor="@color/text_dark"
        android:textSize="13sp"
        android:textStyle="bold"
        tools:text="Bass Boost" />

</LinearLayout>
```

---

### `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    android:fillViewport="true"
    android:overScrollMode="never">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingBottom="24dp">

        <!-- 顶部返回 -->
        <ImageView
            android:id="@+id/ivBack"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:layout_marginStart="12dp"
            android:layout_marginTop="12dp"
            android:padding="8dp"
            android:src="@drawable/ic_back"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <!-- 标题 -->
        <TextView
            android:id="@+id/tvTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Equalizer"
            android:textColor="@color/text_dark"
            android:textSize="20sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="@id/ivBack"
            app:layout_constraintStart_toEndOf="@id/ivBack"
            app:layout_constraintTop_toTopOf="@id/ivBack"
            tools:text="Equalizer" />

        <!-- 波形图标 -->
        <ImageView
            android:id="@+id/ivWaveTop"
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:layout_marginEnd="12dp"
            android:src="@drawable/ic_wave_top"
            app:layout_constraintBottom_toBottomOf="@id/ivBack"
            app:layout_constraintEnd_toStartOf="@id/ivPower"
            app:layout_constraintTop_toTopOf="@id/ivBack" />

        <!-- 电源按钮 -->
        <ImageView
            android:id="@+id/ivPower"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_power"
            android:padding="7dp"
            android:src="@drawable/ic_power"
            app:layout_constraintBottom_toBottomOf="@id/ivBack"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/ivBack" />

        <!-- 预设标签列表 -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvTabs"
            android:layout_width="match_parent"
            android:layout_height="36dp"
            android:layout_marginStart="16dp"
            android:layout_marginTop="20dp"
            android:layout_marginEnd="16dp"
            android:clipToPadding="false"
            android:nestedScrollingEnabled="false"
            android:orientation="horizontal"
            android:overScrollMode="never"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintTop_toBottomOf="@id/ivBack"
            tools:itemCount="5"
            tools:listitem="@layout/item_tab" />

        <!-- 均衡器主卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardEqualizer"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="16dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_equalizer_card"
            android:paddingStart="12dp"
            android:paddingTop="16dp"
            android:paddingEnd="12dp"
            android:paddingBottom="16dp"
            app:layout_constraintTop_toBottomOf="@id/rvTabs">

            <TextView
                android:id="@+id/tvCurrentPreset"
                android:layout_width="wrap_content"
                android:layout_height="24dp"
                android:background="@drawable/bg_chip_pop"
                android:gravity="center"
                android:paddingStart="14dp"
                android:paddingEnd="14dp"
                android:text="POP"
                android:textColor="@color/purple_primary"
                android:textSize="12sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvSliders"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:nestedScrollingEnabled="false"
                android:orientation="horizontal"
                android:overScrollMode="never"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                app:layout_constraintTop_toBottomOf="@id/tvCurrentPreset"
                tools:itemCount="5"
                tools:listitem="@layout/item_slider" />

            <ImageView
                android:id="@+id/dot1"
                android:layout_width="6dp"
                android:layout_height="6dp"
                android:layout_marginTop="12dp"
                android:src="@drawable/bg_dot_indicator"
                app:layout_constraintEnd_toStartOf="@id/dot2"
                app:layout_constraintHorizontal_chainStyle="packed"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rvSliders" />

            <ImageView
                android:id="@+id/dot2"
                android:layout_width="6dp"
                android:layout_height="6dp"
                android:layout_marginStart="6dp"
                android:src="@drawable/bg_dot_inactive"
                app:layout_constraintBottom_toBottomOf="@id/dot1"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/dot1"
                app:layout_constraintTop_toTopOf="@id/dot1" />

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 底部效果卡片列表 -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvEffects"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="16dp"
            android:clipToPadding="false"
            android:nestedScrollingEnabled="false"
            android:orientation="horizontal"
            android:overScrollMode="never"
            android:paddingEnd="16dp"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintTop_toBottomOf="@id/cardEqualizer"
            tools:itemCount="3"
            tools:listitem="@layout/item_effect" />

    </androidx.constraintlayout.widget.ConstraintLayout>

</androidx.core.widget.NestedScrollView>
```

---

### `MainActivity.kt`
```kotlin
package com.example.equalizer

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemSliderBinding
import com.example.equalizer.databinding.ItemTabBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTabs()
        setupSliders()
        setupEffects()
    }

    private fun setupTabs() {
        val tabs = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSIC")
        binding.rvTabs.adapter = TabAdapter(tabs, selectedIndex = 2)
    }

    private fun setupSliders() {
        // 增益范围映射 -10 ~ +10，与设计图 -1 / +2 / +4 / +5 / +5 进度完全吻合
        val sliders = listOf(
            SliderData(-1, "31Hz"),
            SliderData(2, "62Hz"),
            SliderData(4, "125Hz"),
            SliderData(5, "250Hz"),
            SliderData(5, "500Hz")
        )
        binding.rvSliders.adapter = SliderAdapter(sliders)
    }

    private fun setupEffects() {
        val effects = listOf(
            EffectData("Bass Boost", 29, enabled = true, isBass = true),
            EffectData("Virtualizer", 0, enabled = false, isBass = false),
            EffectData("Loudness", 0, enabled = false, isBass = false)
        )
        binding.rvEffects.adapter = EffectAdapter(effects)
    }

    // ---------------- Data Classes ----------------
    data class SliderData(val gain: Int, val freq: String)
    data class EffectData(val name: String, val percent: Int, val enabled: Boolean, val isBass: Boolean)

    // ---------------- Adapters ----------------
    inner class TabAdapter(
        private val items: List<String>,
        private val selectedIndex: Int
    ) : RecyclerView.Adapter<TabAdapter.TabVH>() {

        inner class TabVH(val vb: ItemTabBinding) : RecyclerView.ViewHolder(vb.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TabVH {
            return TabVH(ItemTabBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun onBindViewHolder(holder: TabVH, position: Int) {
            val isSelected = position == selectedIndex
            with(holder.vb.tvTab) {
                text = items[position]
                background = ContextCompat.getDrawable(
                    context,
                    if (isSelected) R.drawable.bg_tab_selected else R.drawable.bg_tab_default
                )
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (isSelected) R.color.white else R.color.text_dark
                    )
                )
            }
        }

        override fun getItemCount() = items.size
    }

    inner class SliderAdapter(
        private val items: List<SliderData>
    ) : RecyclerView.Adapter<SliderAdapter.SliderVH>() {

        inner class SliderVH(val vb: ItemSliderBinding) : RecyclerView.ViewHolder(vb.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderVH {
            return SliderVH(ItemSliderBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun onBindViewHolder(holder: SliderVH, position: Int) {
            val data = items[position]
            with(holder.vb) {
                tvGain.text = if (data.gain > 0) "+${data.gain}" else data.gain.toString()
                tvFreq.text = data.freq

                // 轨道总高 180dp，Thumb 24dp
                val trackH = 180.dp
                val thumbH = 24.dp
                val minP = thumbH / 2f
                val maxP = trackH - thumbH / 2f

                // 将 -10 ~ +10 线性映射至进度高度
                val ratio = (data.gain + 10) / 20f
                val progressH = minP + ratio * (maxP - minP)

                viewProgress.updateLayoutParams<FrameLayout.LayoutParams> {
                    height = progressH.toInt()
                }
                ivThumb.updateLayoutParams<FrameLayout.LayoutParams> {
                    bottomMargin = (progressH - thumbH / 2f).toInt()
                }
            }
        }

        override fun getItemCount() = items.size
    }

    inner class EffectAdapter(
        private val items: List<EffectData>
    ) : RecyclerView.Adapter<EffectAdapter.EffectVH>() {

        inner class EffectVH(val vb: ItemEffectBinding) : RecyclerView.ViewHolder(vb.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EffectVH {
            return EffectVH(ItemEffectBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun onBindViewHolder(holder: EffectVH, position: Int) {
            val data = items[position]
            with(holder.vb) {
                tvPercent.text = "${data.percent}%"
                tvName.text = data.name
                switchEffect.isChecked = data.enabled

                // 29% 且有低音增强时展示紫色波浪，0% 时展示左下角黑色指示点
                val showWave = data.isBass && data.percent > 0
                ivWave.isVisible = showWave
                ivDot.isVisible = !showWave
            }
        }

        override fun getItemCount() = items.size
    }
}
```