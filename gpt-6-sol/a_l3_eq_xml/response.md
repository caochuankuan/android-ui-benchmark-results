下面按截图的 341dp 宽度比例实现。代码使用 `com.example.equalizer` 作为包名；项目需要启用 ViewBinding，并包含 AndroidX AppCompat、ConstraintLayout 和 RecyclerView 依赖。截图本身无法提供原始设计标注，因此色值和尺寸按可见像素估算。

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#FFFBFF</color>
    <color name="header_background">#F0E6F0</color>
    <color name="panel_background">#F7F0F8</color>
    <color name="track_background">#E9DFEA</color>
    <color name="purple">#7B4287</color>
    <color name="purple_light">#F4D7F5</color>
    <color name="badge_background">#EADDEC</color>
    <color name="text_primary">#1F1A21</color>
    <color name="text_secondary">#36303A</color>
    <color name="inactive_dot">#48434B</color>
    <color name="ring_background">#E5DDE7</color>
    <color name="toggle_off">#E8E1E9</color>
    <color name="toggle_off_stroke">#837C86</color>
    <color name="white">#FFFFFF</color>
</resources>
```

### `app/src/main/res/drawable/bg_panel.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/panel_background" />
    <corners android:radius="20dp" />
</shape>
```

### `app/src/main/res/drawable/bg_selected_preset.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="0"
        android:startColor="#754082"
        android:endColor="#844990" />
    <corners android:radius="22dp" />
</shape>
```

### `app/src/main/res/drawable/bg_preset.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/white" />
    <corners android:radius="22dp" />
</shape>
```

### `app/src/main/res/drawable/bg_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/badge_background" />
    <corners android:radius="16dp" />
</shape>
```

### `app/src/main/res/drawable/bg_band_value.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/purple_light" />
    <shape android:shape="oval" />
</shape>
```

### `app/src/main/res/drawable/bg_band_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/track_background" />
    <corners android:radius="18dp" />
</shape>
```

### `app/src/main/res/drawable/bg_band_fill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/purple" />
    <corners android:radius="18dp" />
</shape>
```

### `app/src/main/res/drawable/bg_toggle_on.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/purple" />
    <corners android:radius="12dp" />
</shape>
```

### `app/src/main/res/drawable/bg_toggle_off.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/toggle_off" />
    <stroke
        android:width="1dp"
        android:color="@color/toggle_off_stroke" />
    <corners android:radius="12dp" />
</shape>
```

### `app/src/main/res/drawable/bg_toggle_thumb_on.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/white" />
    <shape android:shape="oval" />
</shape>
```

### `app/src/main/res/drawable/bg_toggle_thumb_off.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#79717D" />
    <shape android:shape="oval" />
</shape>
```

### `app/src/main/res/drawable/ic_back.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2"
        android:pathData="M19,12H5M12,19l-7,-7 7,-7" />
</vector>
```

### `app/src/main/res/drawable/ic_power.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/white"
        android:strokeLineCap="round"
        android:strokeWidth="1.8"
        android:pathData="M12,2.5V12M6.4,5.9a8.5,8.5 0,1 0,11.2 0" />
</vector>
```

### `app/src/main/res/drawable/ic_equalizer.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeWidth="1.7"
        android:pathData="M4,10v4M7,7v10M10,4v16M13,8v8M16,5v14M19,9v6" />
</vector>
```

### `app/src/main/res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_background"
    tools:context="com.example.equalizer.MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/header"
        android:layout_width="0dp"
        android:layout_height="46dp"
        android:background="@color/header_background"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <FrameLayout
            android:id="@+id/backButton"
            android:layout_width="34dp"
            android:layout_height="34dp"
            android:layout_marginStart="14dp"
            android:background="@drawable/bg_preset"
            android:contentDescription="返回"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <ImageView
                android:layout_width="19dp"
                android:layout_height="19dp"
                android:layout_gravity="center"
                android:src="@drawable/ic_back" />
        </FrameLayout>

        <TextView
            android:id="@+id/title"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="11dp"
            android:text="Equalizer"
            android:textColor="@color/text_primary"
            android:textSize="18sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toEndOf="@id/backButton"
            app:layout_constraintTop_toTopOf="parent" />

        <FrameLayout
            android:id="@+id/powerButton"
            android:layout_width="33dp"
            android:layout_height="33dp"
            android:layout_marginEnd="15dp"
            android:background="@drawable/bg_selected_preset"
            android:contentDescription="开启或关闭均衡器"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <ImageView
                android:layout_width="21dp"
                android:layout_height="21dp"
                android:layout_gravity="center"
                android:src="@drawable/ic_power" />
        </FrameLayout>

        <FrameLayout
            android:id="@+id/equalizerButton"
            android:layout_width="33dp"
            android:layout_height="33dp"
            android:layout_marginEnd="12dp"
            android:background="@drawable/bg_preset"
            android:contentDescription="均衡器设置"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toStartOf="@id/powerButton"
            app:layout_constraintTop_toTopOf="parent">

            <ImageView
                android:layout_width="20dp"
                android:layout_height="20dp"
                android:layout_gravity="center"
                android:src="@drawable/ic_equalizer" />
        </FrameLayout>
    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.core.widget.NestedScrollView
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:fillViewport="true"
        android:overScrollMode="never"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/header">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingBottom="20dp">

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/presetList"
                android:layout_width="0dp"
                android:layout_height="53dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:paddingStart="4dp"
                android:paddingTop="8dp"
                android:paddingEnd="4dp"
                android:paddingBottom="9dp"
                tools:listitem="@layout/item_preset"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/equalizerPanel"
                android:layout_width="0dp"
                android:layout_height="306dp"
                android:layout_marginStart="15dp"
                android:layout_marginEnd="15dp"
                android:background="@drawable/bg_panel"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/presetList">

                <TextView
                    android:id="@+id/currentPreset"
                    android:layout_width="54dp"
                    android:layout_height="30dp"
                    android:layout_marginTop="18dp"
                    android:background="@drawable/bg_badge"
                    android:gravity="center"
                    android:text="POP"
                    android:textColor="@color/text_primary"
                    android:textSize="14sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <LinearLayout
                    android:id="@+id/bandsContainer"
                    android:layout_width="0dp"
                    android:layout_height="213dp"
                    android:layout_marginStart="8dp"
                    android:layout_marginTop="10dp"
                    android:layout_marginEnd="8dp"
                    android:orientation="horizontal"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/currentPreset"
                    tools:ignore="UselessLeaf" />

                <View
                    android:id="@+id/pageDotActive"
                    android:layout_width="8dp"
                    android:layout_height="8dp"
                    android:layout_marginTop="12dp"
                    android:background="@drawable/bg_band_fill"
                    app:layout_constraintEnd_toStartOf="@id/pageDotInactive"
                    app:layout_constraintHorizontal_chainStyle="packed"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/bandsContainer" />

                <View
                    android:id="@+id/pageDotInactive"
                    android:layout_width="7dp"
                    android:layout_height="7dp"
                    android:layout_marginStart="5dp"
                    android:background="@drawable/bg_band_track"
                    app:layout_constraintBottom_toBottomOf="@id/pageDotActive"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/pageDotActive"
                    app:layout_constraintTop_toTopOf="@id/pageDotActive" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/effectsList"
                android:layout_width="0dp"
                android:layout_height="181dp"
                android:layout_marginTop="11dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:paddingStart="14dp"
                android:paddingEnd="14dp"
                tools:listitem="@layout/item_effect"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/equalizerPanel" />
        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/res/layout/item_preset.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<TextView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/presetName"
    android:layout_width="wrap_content"
    android:layout_height="36dp"
    android:layout_marginEnd="7dp"
    android:background="@drawable/bg_preset"
    android:gravity="center"
    android:minWidth="56dp"
    android:paddingStart="15dp"
    android:paddingEnd="15dp"
    android:textColor="@color/text_primary"
    android:textSize="14sp"
    tools:text="POP" />
```

### `app/src/main/res/layout/item_band.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="0dp"
    android:layout_height="213dp">

    <TextView
        android:id="@+id/gainLabel"
        android:layout_width="30dp"
        android:layout_height="30dp"
        android:background="@drawable/bg_band_value"
        android:gravity="center"
        android:textColor="@color/text_primary"
        android:textSize="10sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="+2" />

    <FrameLayout
        android:id="@+id/track"
        android:layout_width="32dp"
        android:layout_height="154dp"
        android:layout_marginTop="6dp"
        android:background="@drawable/bg_band_track"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/gainLabel">

        <FrameLayout
            android:id="@+id/fill"
            android:layout_width="match_parent"
            android:layout_height="105dp"
            android:layout_gravity="bottom"
            android:background="@drawable/bg_band_fill">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="25dp"
                android:layout_marginTop="4dp"
                android:gravity="center"
                android:text="✿"
                android:textColor="@color/white"
                android:textSize="19sp"
                android:includeFontPadding="false" />
        </FrameLayout>
    </FrameLayout>

    <TextView
        android:id="@+id/frequencyLabel"
        android:layout_width="wrap_content"
        android:layout_height="16dp"
        android:layout_marginTop="5dp"
        android:textColor="@color/text_secondary"
        android:textSize="10sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/track"
        tools:text="125Hz" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/res/layout/item_effect.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="114dp"
    android:layout_height="181dp"
    android:layout_marginEnd="10dp"
    android:background="@drawable/bg_panel">

    <com.example.equalizer.CircleGauge
        android:id="@+id/gauge"
        android:layout_width="98dp"
        android:layout_height="98dp"
        android:layout_marginTop="8dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/percentage"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        app:layout_constraintBottom_toBottomOf="@id/gauge"
        app:layout_constraintEnd_toEndOf="@id/gauge"
        app:layout_constraintStart_toStartOf="@id/gauge"
        app:layout_constraintTop_toTopOf="@id/gauge"
        tools:text="29%" />

    <FrameLayout
        android:id="@+id/toggle"
        android:layout_width="34dp"
        android:layout_height="20dp"
        android:layout_marginTop="8dp"
        android:background="@drawable/bg_toggle_on"
        android:clickable="true"
        android:contentDescription="切换效果"
        android:focusable="true"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/gauge">

        <View
            android:id="@+id/toggleThumb"
            android:layout_width="14dp"
            android:layout_height="14dp"
            android:layout_gravity="center_vertical|end"
            android:layout_marginStart="3dp"
            android:layout_marginEnd="3dp"
            android:background="@drawable/bg_toggle_thumb_on" />
    </FrameLayout>

    <TextView
        android:id="@+id/effectName"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="11dp"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/toggle"
        tools:text="Bass Boost" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/java/com/example/equalizer/MainActivity.kt`

```kotlin
package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemBandBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemPresetBinding
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSIC")
    private var selectedPreset = 2
    private var equalizerEnabled = true

    private val bandsByPreset = mapOf(
        "FLAT" to listOf(
            Band("31Hz", "0", 77),
            Band("62Hz", "0", 77),
            Band("125Hz", "0", 77),
            Band("250Hz", "0", 77),
            Band("500Hz", "0", 77)
        ),
        "ROCK" to listOf(
            Band("31Hz", "+4", 119),
            Band("62Hz", "+3", 110),
            Band("125Hz", "-1", 83),
            Band("250Hz", "+2", 104),
            Band("500Hz", "+4", 119)
        ),
        "POP" to listOf(
            Band("31Hz", "-1", 88),
            Band("62Hz", "+2", 133),
            Band("125Hz", "+4", 110),
            Band("250Hz", "+5", 114),
            Band("500Hz", "+5", 114)
        ),
        "HIP HOP" to listOf(
            Band("31Hz", "+5", 140),
            Band("62Hz", "+4", 128),
            Band("125Hz", "+1", 99),
            Band("250Hz", "+2", 108),
            Band("500Hz", "+3", 119)
        ),
        "JAZZ" to listOf(
            Band("31Hz", "+1", 99),
            Band("62Hz", "+2", 108),
            Band("125Hz", "+3", 119),
            Band("250Hz", "+2", 108),
            Band("500Hz", "+1", 99)
        ),
        "CLASSIC" to listOf(
            Band("31Hz", "+2", 108),
            Band("62Hz", "+1", 99),
            Band("125Hz", "0", 77),
            Band("250Hz", "+1", 99),
            Band("500Hz", "+2", 108)
        )
    )

    private val effects = mutableListOf(
        Effect("Bass Boost", 29, true),
        Effect("Virtualizer", 0, false),
        Effect("Loudness", 0, false),
        Effect("Reverb", 0, false)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = ContextCompat.getColor(this, R.color.header_background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.page_background)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = ViewGroup.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            ViewGroup.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        binding.backButton.setOnClickListener { finish() }
        binding.powerButton.setOnClickListener {
            equalizerEnabled = !equalizerEnabled
            binding.powerButton.alpha = if (equalizerEnabled) 1f else 0.45f
            binding.equalizerPanel.alpha = if (equalizerEnabled) 1f else 0.55f
        }

        val presetAdapter = PresetAdapter(presets, selectedPreset) { position ->
            selectedPreset = position
            binding.currentPreset.text = presets[position]
            showBands(bandsByPreset.getValue(presets[position]))
        }
        binding.presetList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.presetList.adapter = presetAdapter

        binding.effectsList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.effectsList.adapter = EffectAdapter(effects)

        showBands(bandsByPreset.getValue("POP"))
    }

    private fun showBands(bands: List<Band>) {
        binding.bandsContainer.removeAllViews()
        bands.forEach { band ->
            val item = ItemBandBinding.inflate(layoutInflater, binding.bandsContainer, false)
            item.gainLabel.text = band.gain
            item.frequencyLabel.text = band.frequency
            item.fill.layoutParams = item.fill.layoutParams.apply {
                height = band.fillHeight.dp
            }
            binding.bandsContainer.addView(
                item.root,
                android.widget.LinearLayout.LayoutParams(0, 213.dp, 1f)
            )
        }
    }

    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density + 0.5f).toInt()

    private data class Band(
        val frequency: String,
        val gain: String,
        val fillHeight: Int
    )

    private data class Effect(
        val name: String,
        val percentage: Int,
        var enabled: Boolean
    )

    private class PresetAdapter(
        private val items: List<String>,
        private var selected: Int,
        private val onSelected: (Int) -> Unit
    ) : RecyclerView.Adapter<PresetAdapter.Holder>() {

        class Holder(val binding: ItemPresetBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            return Holder(
                ItemPresetBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val context = holder.itemView.context
            val active = position == selected
            holder.binding.presetName.apply {
                text = items[position]
                setBackgroundResource(
                    if (active) R.drawable.bg_selected_preset else R.drawable.bg_preset
                )
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (active) R.color.white else R.color.text_primary
                    )
                )
                setOnClickListener {
                    if (selected != position) {
                        val previous = selected
                        selected = position
                        notifyItemChanged(previous)
                        notifyItemChanged(position)
                        onSelected(position)
                    }
                }
            }
        }
    }

    private class EffectAdapter(
        private val items: MutableList<Effect>
    ) : RecyclerView.Adapter<EffectAdapter.Holder>() {

        class Holder(val binding: ItemEffectBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            return Holder(
                ItemEffectBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val effect = items[position]
            val binding = holder.binding
            binding.effectName.text = effect.name
            binding.percentage.text = "${effect.percentage}%"
            binding.gauge.value = effect.percentage
            binding.toggle.setBackgroundResource(
                if (effect.enabled) R.drawable.bg_toggle_on
                else R.drawable.bg_toggle_off
            )
            binding.toggleThumb.setBackgroundResource(
                if (effect.enabled) R.drawable.bg_toggle_thumb_on
                else R.drawable.bg_toggle_thumb_off
            )
            (binding.toggleThumb.layoutParams as android.widget.FrameLayout.LayoutParams).apply {
                gravity = Gravity.CENTER_VERTICAL or
                    if (effect.enabled) Gravity.END else Gravity.START
                binding.toggleThumb.layoutParams = this
            }
            binding.toggle.contentDescription =
                "${effect.name}，${if (effect.enabled) "已开启" else "已关闭"}"
            binding.toggle.setOnClickListener {
                effect.enabled = !effect.enabled
                notifyItemChanged(holder.bindingAdapterPosition)
            }
        }
    }
}

/**
 * 绘制效果卡片中的 270 度刻度环及当前位置圆点。
 */
class CircleGauge @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : android.view.View(context, attrs, defStyleAttr) {

    var value: Int = 0
        set(newValue) {
            field = newValue.coerceIn(0, 100)
            invalidate()
        }

    private val density = resources.displayMetrics.density
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.ring_background)
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple)
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bounds = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) / 2f - 5f * density
        bounds.set(cx - radius, cy - radius, cx + radius, cy + radius)

        canvas.drawArc(bounds, 135f, 270f, false, backgroundPaint)
        if (value > 0) {
            canvas.drawArc(bounds, 135f, 270f * value / 100f, false, activePaint)
        }

        val angle = Math.toRadians((135f + 270f * value / 100f).toDouble())
        val dotX = cx + radius * cos(angle).toFloat()
        val dotY = cy + radius * sin(angle).toFloat()
        dotPaint.color = ContextCompat.getColor(
            context,
            if (value > 0) R.color.purple else R.color.inactive_dot
        )
        canvas.drawCircle(dotX, dotY, 6.2f * density, dotPaint)
    }
}
```

在模块的 `build.gradle.kts` 中启用 `buildFeatures { viewBinding = true }`；如果项目使用 Groovy，则在 `build.gradle` 中写 `buildFeatures { viewBinding true }`。上述布局依赖 `androidx.appcompat`、`androidx.constraintlayout`、`androidx.recyclerview` 和 `androidx.core`。