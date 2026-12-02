下面给出一个可直接放入 Android 项目的实现，使用 Kotlin、XML、ViewBinding、ConstraintLayout 和 RecyclerView。

假设包名为：`com.example.equalizer`

---

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="color_background">#FAF7FA</color>
    <color name="color_toolbar">#F0E7F0</color>
    <color name="color_panel">#F7F0F8</color>
    <color name="color_card">#F8F1F8</color>
    <color name="color_purple">#824689</color>
    <color name="color_purple_dark">#763B7E</color>
    <color name="color_purple_light">#EABCEB</color>
    <color name="color_purple_very_light">#F2D4F2</color>
    <color name="color_track">#E6E0E6</color>
    <color name="color_text">#252127</color>
    <color name="color_text_secondary">#484248</color>
    <color name="color_white">#FFFFFF</color>
    <color name="color_border">#DED8DE</color>
    <color name="color_gray">#777177</color>
</resources>
```

---

### `res/values/dimens.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <dimen name="page_horizontal_padding">15dp</dimen>
    <dimen name="toolbar_height">40dp</dimen>
    <dimen name="preset_height">57dp</dimen>
    <dimen name="equalizer_panel_height">304dp</dimen>
    <dimen name="effect_card_width">115dp</dimen>
    <dimen name="effect_card_height">170dp</dimen>
</resources>
```

---

### `res/drawable/bg_toolbar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_toolbar" />
</shape>
```

---

### `res/drawable/bg_round_white.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_white" />
    <corners android:radius="22dp" />
</shape>
```

---

### `res/drawable/bg_preset_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_purple" />
    <corners android:radius="24dp" />
</shape>
```

---

### `res/drawable/bg_equalizer_panel.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_panel" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_slider_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_track" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_slider_fill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_purple" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_effect_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_card" />
    <corners android:radius="19dp" />
</shape>
```

---

### `res/drawable/bg_switch_off.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#E8E3E8" />
    <stroke
        android:width="1dp"
        android:color="#827C82" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_switch_on.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_purple" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_switch_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/color_white" />
    <corners android:radius="50dp" />
</shape>
```

---

### `res/drawable/ic_star.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">

    <path
        android:fillColor="#FFFFFF"
        android:pathData="M10,1.8
        L12.05,4.25
        L15.2,3.75
        L15.7,6.9
        L18.2,8.95
        L16.15,11.45
        L16.65,14.6
        L13.5,15.1
        L11.45,17.6
        L8.95,15.55
        L5.8,16.05
        L5.3,12.9
        L2.8,10.85
        L4.85,8.35
        L4.35,5.2
        L7.5,4.7
        Z" />
</vector>
```

---

### `res/drawable/ic_back.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="22"
    android:viewportHeight="22">

    <path
        android:fillColor="#252127"
        android:pathData="M13.8,4.4L12.4,3L5.4,10L12.4,17L13.8,15.6L9.2,11L18,11L18,9L9.2,9Z" />
</vector>
```

---

### `res/drawable/ic_equalizer.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="22"
    android:viewportHeight="22">

    <path
        android:fillColor="#252127"
        android:pathData="M3,9L5,9L5,13L3,13ZM7,5L9,5L9,17L7,17ZM11,2L13,2L13,20L11,20ZM15,6L17,6L17,16L15,16ZM19,9L21,9L21,13L19,13Z" />
</vector>
```

---

### `res/drawable/ic_power.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="22"
    android:viewportHeight="22">

    <path
        android:fillColor="#FFFFFF"
        android:pathData="M10,2L12,2L12,11L10,11ZM6.1,4.2L7.5,5.6C6.1,6.8 5.2,8.5 5.2,10.5C5.2,14.2 8.2,17.2 12,17.2C15.8,17.2 18.8,14.2 18.8,10.5C18.8,8.5 17.9,6.8 16.5,5.6L17.9,4.2C19.7,5.8 20.8,8 20.8,10.5C20.8,15.3 16.9,19.2 12,19.2C7.1,19.2 3.2,15.3 3.2,10.5C3.2,8 4.3,5.8 6.1,4.2Z" />
</vector>
```

---

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/color_background"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="@dimen/toolbar_height"
        android:background="@drawable/bg_toolbar"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <ImageButton
            android:id="@+id/backButton"
            android:layout_width="34dp"
            android:layout_height="34dp"
            android:layout_marginStart="4dp"
            android:background="@drawable/bg_round_white"
            android:contentDescription="返回"
            android:padding="8dp"
            android:src="@drawable/ic_back"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent" />

        <TextView
            android:id="@+id/titleText"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="9dp"
            android:text="Equalizer"
            android:textColor="@color/color_text"
            android:textSize="18sp"
            android:textStyle="bold"
            app:layout_constraintStart_toEndOf="@id/backButton"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent" />

        <ImageView
            android:id="@+id/equalizerIcon"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:layout_marginEnd="7dp"
            android:background="@drawable/bg_round_white"
            android:padding="7dp"
            android:src="@drawable/ic_equalizer"
            app:layout_constraintEnd_toStartOf="@id/powerButton"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent" />

        <ImageButton
            android:id="@+id/powerButton"
            android:layout_width="34dp"
            android:layout_height="34dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_preset_selected"
            android:contentDescription="电源"
            android:padding="7dp"
            android:src="@drawable/ic_power"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent" />

    </androidx.constraintlayout.widget.ConstraintLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/presetRecyclerView"
        android:layout_width="match_parent"
        android:layout_height="@dimen/preset_height"
        android:clipToPadding="false"
        android:overScrollMode="never"
        android:paddingStart="7dp"
        android:paddingEnd="7dp"
        app:layout_constraintTop_toBottomOf="@id/toolbar"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        tools:listitem="@layout/item_preset" />

    <androidx.core.widget.NestedScrollView
        android:id="@+id/contentScrollView"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:fillViewport="true"
        android:overScrollMode="never"
        app:layout_constraintTop_toBottomOf="@id/presetRecyclerView"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="@dimen/page_horizontal_padding"
            android:paddingEnd="@dimen/page_horizontal_padding"
            android:paddingBottom="20dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="@dimen/equalizer_panel_height"
                android:background="@drawable/bg_equalizer_panel">

                <TextView
                    android:id="@+id/modeText"
                    android:layout_width="56dp"
                    android:layout_height="32dp"
                    android:background="@drawable/bg_preset_selected"
                    android:gravity="center"
                    android:text="POP"
                    android:textColor="@color/color_white"
                    android:textSize="14sp"
                    android:textStyle="bold"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    android:layout_marginTop="15dp" />

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/bandRecyclerView"
                    android:layout_width="match_parent"
                    android:layout_height="210dp"
                    android:clipToPadding="false"
                    android:overScrollMode="never"
                    android:paddingStart="15dp"
                    android:paddingEnd="15dp"
                    app:layout_constraintTop_toBottomOf="@id/modeText"
                    app:layout_constraintBottom_toTopOf="@id/pageIndicator"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    tools:listitem="@layout/item_band" />

                <LinearLayout
                    android:id="@+id/pageIndicator"
                    android:layout_width="wrap_content"
                    android:layout_height="12dp"
                    android:gravity="center"
                    android:orientation="horizontal"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    android:layout_marginBottom="13dp">

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:layout_marginEnd="4dp"
                        android:background="@drawable/bg_preset_selected" />

                    <View
                        android:layout_width="6dp"
                        android:layout_height="6dp"
                        android:background="@drawable/bg_slider_track" />

                </LinearLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/effectRecyclerView"
                android:layout_width="match_parent"
                android:layout_height="@dimen/effect_card_height"
                android:layout_marginTop="10dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                android:paddingEnd="8dp"
                tools:listitem="@layout/item_effect" />

        </LinearLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `res/layout/item_preset.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="wrap_content"
    android:layout_height="match_parent"
    android:paddingStart="7dp"
    android:paddingEnd="7dp"
    android:paddingTop="15dp"
    android:paddingBottom="12dp">

    <TextView
        android:id="@+id/presetName"
        android:layout_width="wrap_content"
        android:layout_height="38dp"
        android:minWidth="60dp"
        android:gravity="center"
        android:paddingStart="10dp"
        android:paddingEnd="10dp"
        android:textColor="@color/color_text"
        android:textSize="14sp" />

</FrameLayout>
```

---

### `res/layout/item_band.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="59dp"
    android:layout_height="205dp"
    android:gravity="center_horizontal"
    android:orientation="vertical">

    <TextView
        android:id="@+id/valueText"
        android:layout_width="32dp"
        android:layout_height="30dp"
        android:background="@drawable/bg_preset_selected"
        android:gravity="center"
        android:textColor="@color/color_white"
        android:textSize="11sp" />

    <FrameLayout
        android:id="@+id/sliderContainer"
        android:layout_width="31dp"
        android:layout_height="154dp"
        android:layout_marginTop="7dp"
        android:background="@drawable/bg_slider_track">

        <FrameLayout
            android:id="@+id/sliderFill"
            android:layout_width="match_parent"
            android:layout_height="80dp"
            android:layout_gravity="bottom"
            android:background="@drawable/bg_slider_fill">

            <ImageView
                android:id="@+id/starImage"
                android:layout_width="22dp"
                android:layout_height="22dp"
                android:layout_gravity="top|center_horizontal"
                android:layout_marginTop="-10dp"
                android:src="@drawable/ic_star" />

        </FrameLayout>

    </FrameLayout>

    <TextView
        android:id="@+id/frequencyText"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="7dp"
        android:textColor="@color/color_text_secondary"
        android:textSize="10sp" />

</LinearLayout>
```

---

### `res/layout/item_effect.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="@dimen/effect_card_width"
    android:layout_height="@dimen/effect_card_height"
    android:layout_marginEnd="8dp"
    android:background="@drawable/bg_effect_card"
    android:gravity="center_horizontal"
    android:orientation="vertical"
    android:paddingTop="8dp">

    <com.example.equalizer.GaugeView
        android:id="@+id/gaugeView"
        android:layout_width="105dp"
        android:layout_height="108dp" />

    <TextView
        android:id="@+id/effectName"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="-27dp"
        android:gravity="center"
        android:textColor="@color/color_text"
        android:textSize="14sp" />

    <FrameLayout
        android:id="@+id/switchContainer"
        android:layout_width="35dp"
        android:layout_height="22dp"
        android:layout_marginTop="8dp">

        <View
            android:id="@+id/switchBackground"
            android:layout_width="35dp"
            android:layout_height="22dp"
            android:background="@drawable/bg_switch_off" />

        <View
            android:id="@+id/switchThumb"
            android:layout_width="14dp"
            android:layout_height="14dp"
            android:layout_gravity="center_vertical"
            android:layout_marginStart="4dp"
            android:background="@drawable/bg_switch_thumb" />

    </FrameLayout>

</LinearLayout>
```

---

### `MainActivity.kt`

```kotlin
package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemBandBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemPresetBinding
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.presetRecyclerView.layoutManager =
            LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)

        binding.presetRecyclerView.adapter = PresetAdapter(
            listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ"),
            selectedIndex = 2
        )

        binding.bandRecyclerView.layoutManager =
            LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)

        binding.bandRecyclerView.adapter = BandAdapter(
            listOf(
                BandModel("-1", "31Hz", 52),
                BandModel("+2", "62Hz", 61),
                BandModel("+4", "125Hz", 69),
                BandModel("+5", "250Hz", 77),
                BandModel("+5", "500Hz", 78)
            )
        )

        binding.effectRecyclerView.layoutManager =
            LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)

        binding.effectRecyclerView.adapter = EffectAdapter(
            listOf(
                EffectModel("Bass Boost", "29%", 29, true, true),
                EffectModel("Virtualizer", "0%", 0, false, false),
                EffectModel("Loudness", "0%", 0, false, false)
            )
        )
    }
}

data class BandModel(
    val value: String,
    val frequency: String,
    val progress: Int
)

data class EffectModel(
    val name: String,
    val value: String,
    val progress: Int,
    val enabled: Boolean,
    val bassStyle: Boolean
)

class PresetAdapter(
    private val items: List<String>,
    private val selectedIndex: Int
) : RecyclerView.Adapter<PresetAdapter.PresetViewHolder>() {

    class PresetViewHolder(
        val binding: ItemPresetBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresetViewHolder {
        val binding = ItemPresetBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PresetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PresetViewHolder, position: Int) {
        val binding = holder.binding
        binding.presetName.text = items[position]

        if (position == selectedIndex) {
            binding.presetName.setBackgroundResource(R.drawable.bg_preset_selected)
            binding.presetName.setTextColor(
                binding.root.context.getColor(R.color.color_white)
            )
            binding.presetName.setTypeface(null, android.graphics.Typeface.BOLD)
        } else {
            binding.presetName.setBackgroundResource(R.drawable.bg_round_white)
            binding.presetName.setTextColor(
                binding.root.context.getColor(R.color.color_text)
            )
            binding.presetName.setTypeface(null, android.graphics.Typeface.NORMAL)
        }
    }

    override fun getItemCount(): Int = items.size
}

class BandAdapter(
    private val items: List<BandModel>
) : RecyclerView.Adapter<BandAdapter.BandViewHolder>() {

    class BandViewHolder(
        val binding: ItemBandBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BandViewHolder {
        val binding = ItemBandBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BandViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BandViewHolder, position: Int) {
        val item = items[position]
        val binding = holder.binding

        binding.valueText.text = item.value
        binding.frequencyText.text = item.frequency

        val trackHeight = dp(binding.root.context, 154f)
        val fillHeight = (trackHeight * item.progress / 100f).toInt()

        val params = binding.sliderFill.layoutParams as FrameLayout.LayoutParams
        params.height = fillHeight
        params.gravity = Gravity.BOTTOM
        binding.sliderFill.layoutParams = params
    }

    override fun getItemCount(): Int = items.size
}

class EffectAdapter(
    private val items: List<EffectModel>
) : RecyclerView.Adapter<EffectAdapter.EffectViewHolder>() {

    class EffectViewHolder(
        val binding: ItemEffectBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EffectViewHolder {
        val binding = ItemEffectBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EffectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EffectViewHolder, position: Int) {
        val item = items[position]
        val binding = holder.binding

        binding.effectName.text = item.name
        binding.gaugeView.progress = item.progress
        binding.gaugeView.showBassWave = item.bassStyle
        binding.gaugeView.invalidate()

        if (item.enabled) {
            binding.switchBackground.setBackgroundResource(R.drawable.bg_switch_on)
            val params = binding.switchThumb.layoutParams as FrameLayout.LayoutParams
            params.gravity = Gravity.CENTER_VERTICAL or Gravity.END
            params.marginEnd = dp(binding.root.context, 4f)
            params.marginStart = 0
            binding.switchThumb.layoutParams = params
        } else {
            binding.switchBackground.setBackgroundResource(R.drawable.bg_switch_off)
            val params = binding.switchThumb.layoutParams as FrameLayout.LayoutParams
            params.gravity = Gravity.CENTER_VERTICAL or Gravity.START
            params.marginStart = dp(binding.root.context, 4f)
            params.marginEnd = 0
            binding.switchThumb.layoutParams = params
        }
    }

    override fun getItemCount(): Int = items.size
}

class GaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var progress: Int = 0
    var showBassWave: Boolean = false

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(context, 2f).toFloat()
        color = Color.rgb(229, 223, 229)
        strokeCap = Paint.Cap.ROUND
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.rgb(70, 64, 70)
    }

    private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(context, 3f).toFloat()
        color = Color.rgb(130, 70, 137)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height * 0.72f
        val radius = width * 0.41f

        val rectLeft = centerX - radius
        val rectTop = centerY - radius
        val rectRight = centerX + radius
        val rectBottom = centerY + radius

        canvas.drawArc(
            rectLeft,
            rectTop,
            rectRight,
            rectBottom,
            218f,
            284f,
            false,
            arcPaint
        )

        val angle = Math.toRadians((218f + 284f * progress / 100f).toDouble())
        val dotX = centerX + radius * cos(angle).toFloat()
        val dotY = centerY + radius * sin(angle).toFloat()

        canvas.drawCircle(
            dotX,
            dotY,
            dp(context, 6f).toFloat(),
            dotPaint
        )

        if (showBassWave) {
            val wavePath = Path()
            val startX = width * 0.17f
            val baseY = height * 0.30f

            wavePath.moveTo(startX + 8f, baseY)
            wavePath.cubicTo(
                startX - 8f,
                baseY + 7f,
                startX - 8f,
                baseY + 13f,
                startX + 3f,
                baseY + 18f
            )
            wavePath.cubicTo(
                startX + 13f,
                baseY + 23f,
                startX + 13f,
                baseY + 30f,
                startX + 2f,
                baseY + 35f
            )
            wavePath.cubicTo(
                startX - 8f,
                baseY + 40f,
                startX - 8f,
                baseY + 47f,
                startX + 4f,
                baseY + 52f
            )
            wavePath.cubicTo(
                startX + 14f,
                baseY + 57f,
                startX + 13f,
                baseY + 65f,
                startX + 3f,
                baseY + 70f
            )

            canvas.drawPath(wavePath, wavePaint)
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(37, 33, 39)
            textSize = dp(context, 15f).toFloat()
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.DEFAULT,
                android.graphics.Typeface.NORMAL
            )
        }

        canvas.drawText(
            "$progress%",
            centerX,
            height * 0.68f,
            textPaint
        )
    }

    private fun dp(context: Context, value: Float): Int {
        return (value * context.resources.displayMetrics.density + 0.5f).toInt()
    }
}

private fun dp(context: Context, value: Float): Int {
    return (value * context.resources.displayMetrics.density + 0.5f).toInt()
}
```

---

### `AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:label="Equalizer"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.Light.NoActionBar">

        <activity
            android:name=".MainActivity"
            android:exported="true">

            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>

        </activity>

    </application>

</manifest>
```

另外需要在模块级 `build.gradle` 中启用 ViewBinding，并添加以下依赖：

```gradle
android {
    buildFeatures {
        viewBinding true
    }
}

dependencies {
    implementation "androidx.core:core-ktx:1.13.1"
    implementation "androidx.appcompat:appcompat:1.7.0"
    implementation "androidx.constraintlayout:constraintlayout:2.1.4"
    implementation "androidx.recyclerview:recyclerview:1.3.2"
}
```