以下为完整可运行的 Android XML 布局与 Kotlin 实现代码（包名默认 `com.example.equalizer`，使用 ViewBinding、ConstraintLayout、RecyclerView 及自定义 View 精确还原设计图中的波浪环形刻度盘与花瓣滑块均衡器）。

---

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_page">#FAF5FA</color>
    <color name="bg_card_eq">#F4EEF6</color>
    <color name="bg_card_effect">#F6F0F8</color>
    <color name="bg_icon_light">#F0EAF2</color>
    <color name="bg_preset_badge">#E4D8E8</color>
    <color name="bg_value_badge">#F3D9F7</color>

    <color name="purple_primary">#784388</color>
    <color name="purple_track_inactive">#E4DDE7</color>
    <color name="dial_track_inactive">#E0D9E3</color>
    <color name="dot_inactive">#DFD7E2</color>

    <color name="text_primary">#1D1B20</color>
    <color name="text_secondary">#49454F</color>
    <color name="switch_off_bg">#E8E2EA</color>
    <color name="switch_off_stroke">#79747E</color>
    <color name="switch_off_thumb">#79747E</color>
    <color name="dial_thumb_inactive">#49454F</color>

    <color name="white">#FFFFFF</color>
</resources>
```

---

### `res/drawable/bg_circle_button_light.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_icon_light" />
</shape>
```

---

### `res/drawable/bg_circle_button_purple.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple_primary" />
</shape>
```

---

### `res/drawable/bg_eq_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card_eq" />
    <corners android:radius="26dp" />
</shape>
```

---

### `res/drawable/bg_effect_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card_effect" />
    <corners android:radius="22dp" />
</shape>
```

---

### `res/drawable/bg_preset_badge.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_preset_badge" />
    <corners android:radius="18dp" />
</shape>
```

---

### `res/drawable/bg_value_badge.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_value_badge" />
    <corners android:radius="16dp" />
</shape>
```

---

### `res/drawable/bg_chip_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_primary" />
    <corners android:radius="22dp" />
</shape>
```

---

### `res/drawable/bg_chip_unselected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="22dp" />
</shape>
```

---

### `res/drawable/bg_switch_on.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_primary" />
    <corners android:radius="14dp" />
</shape>
```

---

### `res/drawable/bg_switch_off.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/switch_off_bg" />
    <stroke
        android:width="1.2dp"
        android:color="@color/switch_off_stroke" />
    <corners android:radius="14dp" />
</shape>
```

---

### `res/drawable/bg_dot_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple_primary" />
</shape>
```

---

### `res/drawable/bg_dot_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/dot_inactive" />
</shape>
```

---

### `res/drawable/ic_arrow_back.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z" />
</vector>
```

---

### `res/drawable/ic_waveform.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M5,10h2v4H5zM9,6h2v12H9zM13,4h2v16h-2zM17,8h2v8h-2z" />
</vector>
```

---

### `res/drawable/ic_power.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M13,3h-2v10h2V3zm4.83,2.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z" />
</vector>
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
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingBottom="24dp">

        <!-- Top App Bar -->
        <ImageButton
            android:id="@+id/btnBack"
            android:layout_width="38dp"
            android:layout_height="38dp"
            android:layout_marginStart="16dp"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_circle_button_light"
            android:contentDescription="@string/app_name"
            android:padding="9dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_arrow_back"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:text="Equalizer"
            android:textColor="@color/text_primary"
            android:textSize="21sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="@id/btnBack"
            app:layout_constraintStart_toEndOf="@id/btnBack"
            app:layout_constraintTop_toTopOf="@id/btnBack" />

        <ImageButton
            android:id="@+id/btnWaveform"
            android:layout_width="38dp"
            android:layout_height="38dp"
            android:layout_marginEnd="14dp"
            android:background="@drawable/bg_circle_button_light"
            android:contentDescription="Visualizer"
            android:padding="8dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_waveform"
            app:layout_constraintBottom_toBottomOf="@id/btnBack"
            app:layout_constraintEnd_toStartOf="@id/btnPower"
            app:layout_constraintTop_toTopOf="@id/btnBack" />

        <ImageButton
            android:id="@+id/btnPower"
            android:layout_width="38dp"
            android:layout_height="38dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_circle_button_purple"
            android:contentDescription="Power"
            android:padding="8dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_power"
            app:layout_constraintBottom_toBottomOf="@id/btnBack"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/btnBack" />

        <!-- Preset Chips RecyclerView -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvPresets"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="20dp"
            android:clipToPadding="false"
            android:orientation="horizontal"
            android:paddingStart="16dp"
            android:paddingEnd="16dp"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btnBack"
            tools:itemCount="5"
            tools:listitem="@layout/item_preset_chip" />

        <!-- Main Equalizer Card -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardEqualizer"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="16dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_eq_card"
            android:paddingTop="18dp"
            android:paddingBottom="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/rvPresets">

            <TextView
                android:id="@+id/tvCurrentPreset"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_preset_badge"
                android:paddingStart="18dp"
                android:paddingTop="7dp"
                android:paddingEnd="18dp"
                android:paddingBottom="7dp"
                android:text="POP"
                android:textColor="@color/text_primary"
                android:textSize="14sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvEqBands"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_marginTop="18dp"
                android:layout_marginEnd="12dp"
                android:overScrollMode="never"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvCurrentPreset"
                tools:itemCount="5"
                tools:layoutManager="androidx.recyclerview.widget.GridLayoutManager"
                tools:listitem="@layout/item_eq_band"
                tools:spanCount="5" />

            <!-- Pagination Dots -->
            <LinearLayout
                android:id="@+id/llDots"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:gravity="center"
                android:orientation="horizontal"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rvEqBands">

                <View
                    android:id="@+id/dotOne"
                    android:layout_width="7dp"
                    android:layout_height="7dp"
                    android:layout_marginEnd="6dp"
                    android:background="@drawable/bg_dot_active" />

                <View
                    android:id="@+id/dotTwo"
                    android:layout_width="7dp"
                    android:layout_height="7dp"
                    android:background="@drawable/bg_dot_inactive" />
            </LinearLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- Bottom Effect Cards RecyclerView -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvEffects"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:clipToPadding="false"
            android:orientation="horizontal"
            android:paddingStart="16dp"
            android:paddingEnd="16dp"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardEqualizer"
            tools:itemCount="3"
            tools:listitem="@layout/item_effect_card" />

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

### `res/layout/item_preset_chip.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_marginEnd="10dp">

    <TextView
        android:id="@+id/tvPresetName"
        android:layout_width="wrap_content"
        android:layout_height="40dp"
        android:background="@drawable/bg_chip_unselected"
        android:gravity="center"
        android:paddingStart="18dp"
        android:paddingEnd="18dp"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="normal"
        tools:text="ROCK" />
</FrameLayout>
```

---

### `res/layout/item_eq_band.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:paddingStart="4dp"
    android:paddingEnd="4dp">

    <TextView
        android:id="@+id/tvBandValue"
        android:layout_width="34dp"
        android:layout_height="34dp"
        android:background="@drawable/bg_value_badge"
        android:gravity="center"
        android:textColor="@color/text_primary"
        android:textSize="11sp"
        android:textStyle="normal"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="+4" />

    <com.example.equalizer.VerticalEqSliderView
        android:id="@+id/eqSlider"
        android:layout_width="32dp"
        android:layout_height="196dp"
        android:layout_marginTop="12dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvBandValue" />

    <TextView
        android:id="@+id/tvFrequency"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:textColor="@color/text_primary"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/eqSlider"
        tools:text="125Hz" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `res/layout/item_effect_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="136dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="12dp"
    android:background="@drawable/bg_effect_card"
    android:paddingTop="14dp"
    android:paddingBottom="14dp">

    <com.example.equalizer.WavyCircularDialView
        android:id="@+id/dialView"
        android:layout_width="96dp"
        android:layout_height="96dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvPercent"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_primary"
        android:textSize="16sp"
        android:textStyle="normal"
        app:layout_constraintBottom_toBottomOf="@id/dialView"
        app:layout_constraintEnd_toEndOf="@id/dialView"
        app:layout_constraintStart_toStartOf="@id/dialView"
        app:layout_constraintTop_toTopOf="@id/dialView"
        tools:text="29%" />

    <!-- Custom Switch -->
    <FrameLayout
        android:id="@+id/switchContainer"
        android:layout_width="46dp"
        android:layout_height="26dp"
        android:layout_marginTop="4dp"
        android:background="@drawable/bg_switch_off"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/dialView">

        <View
            android:id="@+id/switchThumb"
            android:layout_width="16dp"
            android:layout_height="16dp"
            android:layout_gravity="center_vertical|start"
            android:layout_marginStart="4dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_circle_button_purple" />
    </FrameLayout>

    <TextView
        android:id="@+id/tvEffectTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="normal"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/switchContainer"
        tools:text="Bass Boost" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `VerticalEqSliderView.kt`
```kotlin
package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

class VerticalEqSliderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var minLevel = -10
    private var maxLevel = 10
    private var currentLevel = 0
    private var isPowerEnabled = true

    var onLevelChangedListener: ((Int) -> Unit)? = null

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_track_inactive)
        style = Paint.Style.FILL
    }

    private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_primary)
        style = Paint.Style.FILL
    }

    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.white)
        style = Paint.Style.FILL
    }

    private val trackRect = RectF()
    private val activeRect = RectF()
    private val flowerPath = Path()

    fun setLevel(level: Int) {
        currentLevel = level.coerceIn(minLevel, maxLevel)
        invalidate()
    }

    fun setPowerEnabled(enabled: Boolean) {
        isPowerEnabled = enabled
        activePaint.alpha = if (enabled) 255 else 110
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val cornerRadius = w / 2f

        // Background track pill
        trackRect.set(0f, 0f, w, h)
        canvas.drawRoundRect(trackRect, cornerRadius, cornerRadius, trackPaint)

        // Calculate active bar height (fraction from 0.25 to 0.92 so the pill always looks balanced)
        val normalized = (currentLevel - minLevel).toFloat() / (maxLevel - minLevel).toFloat()
        val minFillRatio = 0.28f
        val maxFillRatio = 0.92f
        val fillRatio = minFillRatio + normalized * (maxFillRatio - minFillRatio)

        val activeTop = h * (1f - fillRatio)
        activeRect.set(0f, activeTop, w, h)
        canvas.drawRoundRect(activeRect, cornerRadius, cornerRadius, activePaint)

        // Draw 8-lobed scalloped white thumb centered in the top cap of the active bar
        val cx = w / 2f
        val cy = activeTop + cornerRadius
        val baseRadius = w * 0.24f
        val lobeAmplitude = w * 0.035f

        flowerPath.reset()
        val steps = 120
        for (i in 0..steps) {
            val angle = (2.0 * Math.PI * i) / steps
            val r = baseRadius + lobeAmplitude * cos(8.0 * angle).toFloat()
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) {
                flowerPath.moveTo(x, y)
            } else {
                flowerPath.lineTo(x, y)
            }
        }
        flowerPath.close()
        canvas.drawPath(flowerPath, thumbPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isPowerEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                val h = height.toFloat().coerceAtLeast(1f)
                val minFillRatio = 0.28f
                val maxFillRatio = 0.92f
                val touchRatio = 1f - (event.y / h)
                val normalized = ((touchRatio - minFillRatio) / (maxFillRatio - minFillRatio))
                    .coerceIn(0f, 1f)
                val newLevel = (minLevel + normalized * (maxLevel - minLevel)).roundToInt()
                val clamped = max(minLevel, min(maxLevel, newLevel))
                if (clamped != currentLevel) {
                    currentLevel = clamped
                    invalidate()
                    onLevelChangedListener?.invoke(currentLevel)
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
```

---

### `WavyCircularDialView.kt`
```kotlin
package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class WavyCircularDialView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var progress = 0 // 0..100
    private var isEnabledEffect = false

    var onProgressChangedListener: ((Int) -> Unit)? = null

    private val density = resources.displayMetrics.density

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.dial_track_inactive)
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * density
        strokeCap = Paint.Cap.ROUND
    }

    private val wavyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_primary)
        style = Paint.Style.STROKE
        strokeWidth = 2.6f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.dial_thumb_inactive)
        style = Paint.Style.FILL
    }

    private val arcRect = RectF()
    private val wavyPath = Path()

    private val startAngle = 135f
    private val totalSweep = 270f

    fun setDialState(percent: Int, enabled: Boolean) {
        progress = percent.coerceIn(0, 100)
        isEnabledEffect = enabled
        thumbPaint.color = ContextCompat.getColor(
            context,
            if (enabled && progress > 0) R.color.purple_primary else R.color.dial_thumb_inactive
        )
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val padding = 11f * density
        val size = minOf(w, h) - padding * 2f
        val left = (w - size) / 2f
        val top = (h - size) / 2f
        arcRect.set(left, top, left + size, top + size)

        val cx = w / 2f
        val cy = h / 2f
        val radius = size / 2f

        // Background 270-deg arc
        canvas.drawArc(arcRect, startAngle, totalSweep, false, trackPaint)

        val activeSweep = totalSweep * (progress / 100f)

        // Draw wavy purple arc if enabled and progress > 0
        if (isEnabledEffect && progress > 0) {
            wavyPath.reset()
            val waveAmplitude = 3.2f * density
            val waveFreq = 16.0 // cycles per degree factor
            val step = 1.0f
            var deg = 0f
            var first = true
            while (deg <= activeSweep) {
                val angleRad = Math.toRadians((startAngle + deg).toDouble())
                val waveOffset = (sin(Math.toRadians((deg * waveFreq))) * waveAmplitude).toFloat()
                val r = radius + waveOffset
                val x = cx + r * cos(angleRad).toFloat()
                val y = cy + r * sin(angleRad).toFloat()
                if (first) {
                    wavyPath.moveTo(x, y)
                    first = false
                } else {
                    wavyPath.lineTo(x, y)
                }
                deg += step
            }
            canvas.drawPath(wavyPath, wavyPaint)
        }

        // Draw thumb circle at current angle
        val thumbAngleRad = Math.toRadians((startAngle + activeSweep).toDouble())
        val thumbX = cx + radius * cos(thumbAngleRad).toFloat()
        val thumbY = cy + radius * sin(thumbAngleRad).toFloat()
        val thumbRadius = 5.2f * density
        canvas.drawCircle(thumbX, thumbY, thumbRadius, thumbPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabledEffect) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                val cx = width / 2f
                val cy = height / 2f
                var angle = Math.toDegrees(atan2((event.y - cy).toDouble(), (event.x - cx).toDouble())).toFloat()
                if (angle < 0f) angle += 360f

                var relative = angle - startAngle
                if (relative < 0f) relative += 360f

                if (relative <= totalSweep) {
                    val newProgress = ((relative / totalSweep) * 100f).roundToInt().coerceIn(0, 100)
                    if (newProgress != progress) {
                        progress = newProgress
                        thumbPaint.color = ContextCompat.getColor(
                            context,
                            if (progress > 0) R.color.purple_primary else R.color.dial_thumb_inactive
                        )
                        invalidate()
                        onProgressChangedListener?.invoke(progress)
                    }
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
```

---

### `MainActivity.kt`
```kotlin
package com.example.equalizer

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemEffectCardBinding
import com.example.equalizer.databinding.ItemEqBandBinding
import com.example.equalizer.databinding.ItemPresetChipBinding

data class PresetModel(
    val name: String,
    val bandLevels: List<Int>
)

data class EqBandModel(
    val frequency: String,
    var level: Int
)

data class EffectModel(
    val title: String,
    var percent: Int,
    var isEnabled: Boolean
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isPowerOn = true

    private val presets = listOf(
        PresetModel("FLAT", listOf(0, 0, 0, 0, 0)),
        PresetModel("ROCK", listOf(4, 2, -1, 3, 5)),
        PresetModel("POP", listOf(-1, 2, 4, 5, 5)),
        PresetModel("HIP HOP", listOf(5, 3, 0, 2, 4)),
        PresetModel("JAZZ", listOf(2, 1, 3, 2, 4))
    )
    private var selectedPresetIndex = 2 // POP selected by default

    private val eqBands = mutableListOf(
        EqBandModel("31Hz", -1),
        EqBandModel("62Hz", 2),
        EqBandModel("125Hz", 4),
        EqBandModel("250Hz", 5),
        EqBandModel("500Hz", 5)
    )

    private val effects = mutableListOf(
        EffectModel("Bass Boost", 29, true),
        EffectModel("Virtualizer", 0, false),
        EffectModel("Loudness", 0, false)
    )

    private lateinit var presetAdapter: PresetAdapter
    private lateinit var eqBandAdapter: EqBandAdapter
    private lateinit var effectAdapter: EffectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTopBar()
        setupPresetsRecycler()
        setupEqBandsRecycler()
        setupEffectsRecycler()
    }

    private fun setupTopBar() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnWaveform.setOnClickListener {
            Toast.makeText(this, "Visualizer toggled", Toast.LENGTH_SHORT).show()
        }

        binding.btnPower.setOnClickListener {
            isPowerOn = !isPowerOn
            binding.btnPower.background = ContextCompat.getDrawable(
                this,
                if (isPowerOn) R.drawable.bg_circle_button_purple else R.drawable.bg_circle_button_light
            )
            binding.btnPower.setColorFilter(
                ContextCompat.getColor(
                    this,
                    if (isPowerOn) R.color.white else R.color.text_primary
                )
            )
            eqBandAdapter.notifyDataSetChanged()
        }
    }

    private fun setupPresetsRecycler() {
        presetAdapter = PresetAdapter(presets) { position ->
            selectedPresetIndex = position
            val preset = presets[position]
            binding.tvCurrentPreset.text = preset.name
            preset.bandLevels.forEachIndexed { idx, value ->
                if (idx < eqBands.size) {
                    eqBands[idx].level = value
                }
            }
            presetAdapter.notifyDataSetChanged()
            eqBandAdapter.notifyDataSetChanged()
        }
        binding.rvPresets.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvPresets.adapter = presetAdapter
    }

    private fun setupEqBandsRecycler() {
        eqBandAdapter = EqBandAdapter(eqBands)
        binding.rvEqBands.layoutManager = GridLayoutManager(this, 5)
        binding.rvEqBands.adapter = eqBandAdapter
    }

    private fun setupEffectsRecycler() {
        effectAdapter = EffectAdapter(effects)
        binding.rvEffects.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvEffects.adapter = effectAdapter
    }

    inner class PresetAdapter(
        private val items: List<PresetModel>,
        private val onClick: (Int) -> Unit
    ) : RecyclerView.Adapter<PresetAdapter.PresetViewHolder>() {

        inner class PresetViewHolder(val binding: ItemPresetChipBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresetViewHolder {
            val b = ItemPresetChipBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return PresetViewHolder(b)
        }

        override fun onBindViewHolder(holder: PresetViewHolder, position: Int) {
            val item = items[position]
            val isSelected = position == selectedPresetIndex
            holder.binding.tvPresetName.text = item.name
            holder.binding.tvPresetName.background = ContextCompat.getDrawable(
                holder.itemView.context,
                if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
            )
            holder.binding.tvPresetName.setTextColor(
                ContextCompat.getColor(
                    holder.itemView.context,
                    if (isSelected) R.color.white else R.color.text_primary
                )
            )
            holder.binding.tvPresetName.setTypeface(
                null,
                if (isSelected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
            )
            holder.itemView.setOnClickListener { onClick(position) }
        }

        override fun getItemCount(): Int = items.size
    }

    inner class EqBandAdapter(
        private val items: List<EqBandModel>
    ) : RecyclerView.Adapter<EqBandAdapter.EqBandViewHolder>() {

        inner class EqBandViewHolder(val binding: ItemEqBandBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EqBandViewHolder {
            val b = ItemEqBandBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return EqBandViewHolder(b)
        }

        override fun onBindViewHolder(holder: EqBandViewHolder, position: Int) {
            val band = items[position]
            holder.binding.tvFrequency.text = band.frequency
            holder.binding.tvBandValue.text = formatDb(band.level)
            holder.binding.eqSlider.setLevel(band.level)
            holder.binding.eqSlider.setPowerEnabled(isPowerOn)
            holder.binding.eqSlider.onLevelChangedListener = { newLevel ->
                band.level = newLevel
                holder.binding.tvBandValue.text = formatDb(newLevel)
            }
        }

        private fun formatDb(level: Int): String {
            return if (level > 0) "+$level" else level.toString()
        }

        override fun getItemCount(): Int = items.size
    }

    inner class EffectAdapter(
        private val items: List<EffectModel>
    ) : RecyclerView.Adapter<EffectAdapter.EffectViewHolder>() {

        inner class EffectViewHolder(val binding: ItemEffectCardBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EffectViewHolder {
            val b = ItemEffectCardBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return EffectViewHolder(b)
        }

        override fun onBindViewHolder(holder: EffectViewHolder, position: Int) {
            val effect = items[position]
            val ctx = holder.itemView.context

            holder.binding.tvEffectTitle.text = effect.title
            holder.binding.tvPercent.text = "${effect.percent}%"
            holder.binding.dialView.setDialState(effect.percent, effect.isEnabled)

            updateSwitchUi(holder.binding, effect.isEnabled)

            holder.binding.dialView.onProgressChangedListener = { newPercent ->
                effect.percent = newPercent
                holder.binding.tvPercent.text = "$newPercent%"
            }

            holder.binding.switchContainer.setOnClickListener {
                effect.isEnabled = !effect.isEnabled
                if (effect.isEnabled && effect.percent == 0) {
                    effect.percent = 25
                }
                holder.binding.tvPercent.text = "${effect.percent}%"
                holder.binding.dialView.setDialState(effect.percent, effect.isEnabled)
                updateSwitchUi(holder.binding, effect.isEnabled)
            }
        }

        private fun updateSwitchUi(binding: ItemEffectCardBinding, isOn: Boolean) {
            val ctx = binding.root.context
            binding.switchContainer.background = ContextCompat.getDrawable(
                ctx,
                if (isOn) R.drawable.bg_switch_on else R.drawable.bg_switch_off
            )
            val lp = binding.switchThumb.layoutParams as FrameLayout.LayoutParams
            lp.gravity = Gravity.CENTER_VERTICAL or if (isOn) Gravity.END else Gravity.START
            binding.switchThumb.layoutParams = lp

            binding.switchThumb.background = ContextCompat.getDrawable(
                ctx,
                if (isOn) R.drawable.bg_chip_unselected else R.drawable.bg_circle_button_purple
            )
            if (!isOn) {
                binding.switchThumb.background?.setTint(
                    ContextCompat.getColor(ctx, R.color.switch_off_thumb)
                )
            } else {
                binding.switchThumb.background?.setTintList(null)
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
```