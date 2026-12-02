下面为你提供完整的 Android XML 布局、Drawable 资源、自定义控件与 Kotlin（ViewBinding）实现代码，严格还原设计图的配色、圆角、间距、层级与交互效果。

---

### `app/src/main/res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_screen">#FBF7FC</color>
    <color name="bg_card">#F4EEF7</color>
    <color name="bg_top_icon">#F2ECF6</color>
    <color name="bg_pill_lavender">#E6DCEA</color>
    <color name="bg_badge_pink">#F5D6FA</color>

    <color name="purple_primary">#773F88</color>
    <color name="track_inactive">#E2DCE6</color>
    <color name="dot_inactive">#DFD8E3</color>

    <color name="text_primary">#1A151E</color>
    <color name="text_secondary">#3A3340</color>
    <color name="white">#FFFFFF</color>

    <color name="switch_off_stroke">#79747E</color>
    <color name="knob_off_thumb">#49444D</color>
</resources>
```

---

### `app/src/main/res/drawable/bg_circle_button.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_top_icon" />
</shape>
```

---

### `app/src/main/res/drawable/bg_circle_purple.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple_primary" />
</shape>
```

---

### `app/src/main/res/drawable/bg_chip_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_primary" />
    <corners android:radius="24dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_chip_unselected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="24dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_eq_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="24dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_pill_lavender.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_pill_lavender" />
    <corners android:radius="20dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_badge_db.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_badge_pink" />
</shape>
```

---

### `app/src/main/res/drawable/bg_dot_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple_primary" />
</shape>
```

---

### `app/src/main/res/drawable/bg_dot_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/dot_inactive" />
</shape>
```

---

### `app/src/main/res/drawable/bg_switch_on.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_primary" />
    <corners android:radius="14dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_switch_off.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/track_inactive" />
    <stroke
        android:width="1.2dp"
        android:color="@color/switch_off_stroke" />
    <corners android:radius="14dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_switch_thumb_on.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/white" />
</shape>
```

---

### `app/src/main/res/drawable/bg_switch_thumb_off.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/switch_off_stroke" />
</shape>
```

---

### `app/src/main/res/drawable/ic_arrow_back.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_waveform.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M4,10h2v4H4V10zM8,7h2v10H8V7zM12,4h2v16h-2V4zM16,8h2v8h-2V8zM20,10h2v4h-2V10z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_power.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M13,3h-2v10h2V3zM17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z" />
</vector>
```

---

### `app/src/main/res/layout/item_preset_chip.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<TextView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/tvPreset"
    android:layout_width="wrap_content"
    android:layout_height="38dp"
    android:layout_marginEnd="10dp"
    android:background="@drawable/bg_chip_unselected"
    android:gravity="center"
    android:paddingHorizontal="20dp"
    android:textColor="@color/text_primary"
    android:textSize="14sp"
    android:fontFamily="sans-serif-medium"
    tools:text="POP" />
```

---

### `app/src/main/res/layout/item_audio_effect.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="132dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="12dp"
    android:background="@drawable/bg_eq_card"
    android:paddingHorizontal="10dp"
    android:paddingTop="14dp"
    android:paddingBottom="14dp">

    <com.example.equalizer.WavyKnobView
        android:id="@+id/knobView"
        android:layout_width="96dp"
        android:layout_height="96dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <FrameLayout
        android:id="@+id/switchContainer"
        android:layout_width="42dp"
        android:layout_height="24dp"
        android:layout_marginTop="4dp"
        android:background="@drawable/bg_switch_off"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/knobView">

        <View
            android:id="@+id/switchThumb"
            android:layout_width="18dp"
            android:layout_height="18dp"
            android:layout_gravity="center_vertical|start"
            android:layout_marginStart="3dp"
            android:background="@drawable/bg_switch_thumb_off" />
    </FrameLayout>

    <TextView
        android:id="@+id/tvEffectName"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:fontFamily="sans-serif-medium"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/switchContainer"
        tools:text="Bass Boost" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `app/src/main/res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_screen"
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
            android:layout_marginTop="12dp"
            android:background="@drawable/bg_circle_button"
            android:contentDescription="Back"
            android:padding="9dp"
            android:src="@drawable/ic_arrow_back"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="14dp"
            android:fontFamily="sans-serif-bold"
            android:text="Equalizer"
            android:textColor="@color/text_primary"
            android:textSize="20sp"
            app:layout_constraintBottom_toBottomOf="@id/btnBack"
            app:layout_constraintStart_toEndOf="@id/btnBack"
            app:layout_constraintTop_toTopOf="@id/btnBack" />

        <ImageButton
            android:id="@+id/btnWaveform"
            android:layout_width="38dp"
            android:layout_height="38dp"
            android:layout_marginEnd="12dp"
            android:background="@drawable/bg_circle_button"
            android:contentDescription="Visualizer"
            android:padding="9dp"
            android:src="@drawable/ic_waveform"
            app:layout_constraintBottom_toBottomOf="@id/btnBack"
            app:layout_constraintEnd_toStartOf="@id/btnPower"
            app:layout_constraintTop_toTopOf="@id/btnBack" />

        <ImageButton
            android:id="@+id/btnPower"
            android:layout_width="38dp"
            android:layout_height="38dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_circle_purple"
            android:contentDescription="Power"
            android:padding="9dp"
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
            android:paddingEnd="6dp"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btnBack"
            tools:listitem="@layout/item_preset_chip" />

        <!-- Equalizer Card -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardEqualizer"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="18dp"
            android:background="@drawable/bg_eq_card"
            android:paddingHorizontal="12dp"
            android:paddingTop="16dp"
            android:paddingBottom="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/rvPresets">

            <TextView
                android:id="@+id/tvSelectedPreset"
                android:layout_width="wrap_content"
                android:layout_height="32dp"
                android:background="@drawable/bg_pill_lavender"
                android:fontFamily="sans-serif-bold"
                android:gravity="center"
                android:paddingHorizontal="20dp"
                android:text="POP"
                android:textColor="@color/text_primary"
                android:textSize="13sp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <!-- 5-Band Equalizer Sliders -->
            <LinearLayout
                android:id="@+id/llBands"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:baselineAligned="false"
                android:orientation="horizontal"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvSelectedPreset">

                <!-- Band 1: 31Hz -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center_horizontal"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/tvDb1"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:background="@drawable/bg_badge_db"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="-1"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />

                    <com.example.equalizer.VerticalEqSliderView
                        android:id="@+id/slider1"
                        android:layout_width="36dp"
                        android:layout_height="176dp"
                        android:layout_marginTop="10dp" />

                    <TextView
                        android:id="@+id/tvFreq1"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="31Hz"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <!-- Band 2: 62Hz -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center_horizontal"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/tvDb2"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:background="@drawable/bg_badge_db"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="+2"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />

                    <com.example.equalizer.VerticalEqSliderView
                        android:id="@+id/slider2"
                        android:layout_width="36dp"
                        android:layout_height="176dp"
                        android:layout_marginTop="10dp" />

                    <TextView
                        android:id="@+id/tvFreq2"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="62Hz"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <!-- Band 3: 125Hz -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center_horizontal"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/tvDb3"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:background="@drawable/bg_badge_db"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="+4"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />

                    <com.example.equalizer.VerticalEqSliderView
                        android:id="@+id/slider3"
                        android:layout_width="36dp"
                        android:layout_height="176dp"
                        android:layout_marginTop="10dp" />

                    <TextView
                        android:id="@+id/tvFreq3"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="125Hz"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <!-- Band 4: 250Hz -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center_horizontal"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/tvDb4"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:background="@drawable/bg_badge_db"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="+5"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />

                    <com.example.equalizer.VerticalEqSliderView
                        android:id="@+id/slider4"
                        android:layout_width="36dp"
                        android:layout_height="176dp"
                        android:layout_marginTop="10dp" />

                    <TextView
                        android:id="@+id/tvFreq4"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="250Hz"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <!-- Band 5: 500Hz -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center_horizontal"
                    android:orientation="vertical">

                    <TextView
                        android:id="@+id/tvDb5"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:background="@drawable/bg_badge_db"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="+5"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />

                    <com.example.equalizer.VerticalEqSliderView
                        android:id="@+id/slider5"
                        android:layout_width="36dp"
                        android:layout_height="176dp"
                        android:layout_marginTop="10dp" />

                    <TextView
                        android:id="@+id/tvFreq5"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="500Hz"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

            </LinearLayout>

            <!-- Page Indicator Dots -->
            <LinearLayout
                android:id="@+id/llDots"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:orientation="horizontal"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/llBands">

                <View
                    android:id="@+id/dotPage1"
                    android:layout_width="7dp"
                    android:layout_height="7dp"
                    android:layout_marginEnd="6dp"
                    android:background="@drawable/bg_dot_active" />

                <View
                    android:id="@+id/dotPage2"
                    android:layout_width="7dp"
                    android:layout_height="7dp"
                    android:background="@drawable/bg_dot_inactive" />
            </LinearLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- Audio Effects Horizontal RecyclerView -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvEffects"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="18dp"
            android:clipToPadding="false"
            android:orientation="horizontal"
            android:paddingStart="16dp"
            android:paddingEnd="4dp"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardEqualizer"
            tools:listitem="@layout/item_audio_effect" />

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

### `app/src/main/java/com/example/equalizer/VerticalEqSliderView.kt`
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
import kotlin.math.roundToInt
import kotlin.math.sin

class VerticalEqSliderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var minDb: Int = -10
    var maxDb: Int = 10
    var currentDb: Int = 0
        set(value) {
            field = value.coerceIn(minDb, maxDb)
            invalidate()
        }

    var onValueChanged: ((Int) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val trackWidthPx = 28f * density
    private val cornerRadiusPx = trackWidthPx / 2f
    private val thumbRadiusPx = 7.5f * density

    private val trackBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.track_inactive)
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
    private val scallopedPath = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val left = cx - trackWidthPx / 2f
        val right = cx + trackWidthPx / 2f
        val top = 0f
        val bottom = height.toFloat()

        // Inactive full pill track
        trackRect.set(left, top, right, bottom)
        canvas.drawRoundRect(trackRect, cornerRadiusPx, cornerRadiusPx, trackBgPaint)

        // Calculate active top based on currentDb
        val ratio = (currentDb - minDb).toFloat() / (maxDb - minDb).toFloat()
        val minActiveHeight = trackWidthPx
        val usableHeight = height - minActiveHeight
        val activeTop = (height - minActiveHeight) - (ratio * usableHeight)

        activeRect.set(left, activeTop, right, bottom)
        canvas.drawRoundRect(activeRect, cornerRadiusPx, cornerRadiusPx, activePaint)

        // Draw white 8-lobed scalloped badge inside top of active purple bar
        val thumbCenterY = activeTop + cornerRadiusPx
        drawScallopedBadge(canvas, cx, thumbCenterY, thumbRadiusPx)
    }

    private fun drawScallopedBadge(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        scallopedPath.reset()
        val lobes = 8
        val steps = lobes * 8
        for (i in 0..steps) {
            val angle = (2.0 * Math.PI * i) / steps
            val r = radius * (0.86f + 0.14f * cos(lobes * angle).toFloat())
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) {
                scallopedPath.moveTo(x, y)
            } else {
                scallopedPath.lineTo(x, y)
            }
        }
        scallopedPath.close()
        canvas.drawPath(scallopedPath, thumbPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                updateFromTouch(event.y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun updateFromTouch(y: Float) {
        val clampedY = y.coerceIn(cornerRadiusPx, height - cornerRadiusPx)
        val usable = (height - trackWidthPx).coerceAtLeast(1f)
        val ratio = 1f - ((clampedY - cornerRadiusPx) / usable)
        val newDb = (minDb + ratio * (maxDb - minDb)).roundToInt().coerceIn(minDb, maxDb)
        if (newDb != currentDb) {
            currentDb = newDb
            onValueChanged?.invoke(newDb)
        }
    }
}
```

---

### `app/src/main/java/com/example/equalizer/WavyKnobView.kt`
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
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

class WavyKnobView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var progress: Int = 0
        set(value) {
            field = value.coerceIn(0, 100)
            invalidate()
        }

    var isEffectEnabled: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    var onProgressChanged: ((Int) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val startAngleDeg = 135f
    private val sweepAngleDeg = 270f

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.track_inactive)
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * density
        strokeCap = Paint.Cap.ROUND
    }

    private val activeWavyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_primary)
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = 15.5f * resources.displayMetrics.scaledDensity
        textAlign = Paint.Align.CENTER
    }

    private val arcRect = RectF()
    private val wavyPath = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) / 2f - 10f * density

        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius)
        canvas.drawArc(arcRect, startAngleDeg, sweepAngleDeg, false, trackPaint)

        val currentSweep = sweepAngleDeg * (progress / 100f)
        val endAngleDeg = startAngleDeg + currentSweep

        // Draw wavy purple arc if progress > 0 and enabled
        if (progress > 0 && isEffectEnabled) {
            wavyPath.reset()
            val steps = (currentSweep * 2).toInt().coerceAtLeast(16)
            val amplitude = 3.2f * density
            val waveFrequency = 10.0

            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val angleDeg = startAngleDeg + t * currentSweep
                val angleRad = angleDeg * (PI / 180.0)
                val envelope = sin(t * PI).toFloat()
                val waveOffset = amplitude * envelope * sin(t * currentSweep * (PI / 180.0) * waveFrequency).toFloat()
                val r = radius + waveOffset
                val x = cx + r * cos(angleRad).toFloat()
                val y = cy + r * sin(angleRad).toFloat()
                if (i == 0) {
                    wavyPath.moveTo(x, y)
                } else {
                    wavyPath.lineTo(x, y)
                }
            }
            canvas.drawPath(wavyPath, activeWavyPaint)
        }

        // Draw thumb circle
        val endRad = endAngleDeg * (PI / 180.0)
        val thumbX = cx + radius * cos(endRad).toFloat()
        val thumbY = cy + radius * sin(endRad).toFloat()
        thumbPaint.color = ContextCompat.getColor(
            context,
            if (isEffectEnabled && progress > 0) R.color.purple_primary else R.color.knob_off_thumb
        )
        canvas.drawCircle(thumbX, thumbY, 5.2f * density, thumbPaint)

        // Draw percentage text in center
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText("$progress%", cx, textY, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                updateProgressFromTouch(event.x, event.y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun updateProgressFromTouch(x: Float, y: Float) {
        val cx = width / 2f
        val cy = height / 2f
        var angleDeg = Math.toDegrees(atan2((y - cy).toDouble(), (x - cx).toDouble())).toFloat()
        if (angleDeg < 0f) angleDeg += 360f

        var relativeAngle = angleDeg - startAngleDeg
        if (relativeAngle < 0f) relativeAngle += 360f

        if (relativeAngle <= sweepAngleDeg) {
            val newProgress = ((relativeAngle / sweepAngleDeg) * 100f).roundToInt().coerceIn(0, 100)
            if (newProgress != progress) {
                progress = newProgress
                onProgressChanged?.invoke(newProgress)
            }
        }
    }
}
```

---

### `app/src/main/java/com/example/equalizer/MainActivity.kt`
```kotlin
package com.example.equalizer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemAudioEffectBinding
import com.example.equalizer.databinding.ItemPresetChipBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    data class EqPreset(
        val name: String,
        val page1Bands: MutableList<Int>,
        val page2Bands: MutableList<Int>
    )

    data class AudioEffectItem(
        val name: String,
        var progress: Int,
        var enabled: Boolean
    )

    private val presets = listOf(
        EqPreset("FLAT", mutableListOf(0, 0, 0, 0, 0), mutableListOf(0, 0, 0, 0, 0)),
        EqPreset("ROCK", mutableListOf(4, 3, -1, 2, 4), mutableListOf(5, 4, 3, 2, 3)),
        EqPreset("POP", mutableListOf(-1, 2, 4, 5, 5), mutableListOf(4, 2, 1, 2, 3)),
        EqPreset("HIP HOP", mutableListOf(5, 4, 1, 3, -1), mutableListOf(2, 3, 4, 2, 3)),
        EqPreset("JAZZ", mutableListOf(3, 2, -2, 2, 4), mutableListOf(4, 3, 2, 1, 2))
    )

    private val effects = mutableListOf(
        AudioEffectItem("Bass Boost", 29, true),
        AudioEffectItem("Virtualizer", 0, false),
        AudioEffectItem("Loudness", 0, false)
    )

    private var selectedPresetIndex = 2 // POP
    private var currentBandPage = 0 // 0: 31Hz..500Hz, 1: 1kHz..16kHz
    private var isPowerOn = true

    private lateinit var presetAdapter: PresetAdapter
    private lateinit var effectAdapter: AudioEffectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTopBar()
        setupPresetsRecycler()
        setupEqualizerSliders()
        setupPageDots()
        setupEffectsRecycler()

        applyPresetToUi(presets[selectedPresetIndex])
    }

    private fun setupTopBar() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnPower.setOnClickListener {
            isPowerOn = !isPowerOn
            binding.btnPower.alpha = if (isPowerOn) 1.0f else 0.45f
            binding.cardEqualizer.alpha = if (isPowerOn) 1.0f else 0.5f
        }
    }

    private fun setupPresetsRecycler() {
        presetAdapter = PresetAdapter(presets, selectedPresetIndex) { position ->
            selectedPresetIndex = position
            applyPresetToUi(presets[position])
        }
        binding.rvPresets.adapter = presetAdapter
    }

    private fun setupEqualizerSliders() {
        val sliders = listOf(
            binding.slider1,
            binding.slider2,
            binding.slider3,
            binding.slider4,
            binding.slider5
        )
        val dbLabels = listOf(
            binding.tvDb1,
            binding.tvDb2,
            binding.tvDb3,
            binding.tvDb4,
            binding.tvDb5
        )

        sliders.forEachIndexed { index, slider ->
            slider.minDb = -10
            slider.maxDb = 10
            slider.onValueChanged = { newDb ->
                dbLabels[index].text = formatDb(newDb)
                val activePreset = presets[selectedPresetIndex]
                if (currentBandPage == 0) {
                    activePreset.page1Bands[index] = newDb
                } else {
                    activePreset.page2Bands[index] = newDb
                }
            }
        }
    }

    private fun setupPageDots() {
        binding.dotPage1.setOnClickListener {
            if (currentBandPage != 0) {
                currentBandPage = 0
                updatePageUi()
            }
        }
        binding.dotPage2.setOnClickListener {
            if (currentBandPage != 1) {
                currentBandPage = 1
                updatePageUi()
            }
        }
    }

    private fun updatePageUi() {
        binding.dotPage1.setBackgroundResource(
            if (currentBandPage == 0) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
        )
        binding.dotPage2.setBackgroundResource(
            if (currentBandPage == 1) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
        )

        val freqLabels = if (currentBandPage == 0) {
            listOf("31Hz", "62Hz", "125Hz", "250Hz", "500Hz")
        } else {
            listOf("1kHz", "2kHz", "4kHz", "8kHz", "16kHz")
        }

        binding.tvFreq1.text = freqLabels[0]
        binding.tvFreq2.text = freqLabels[1]
        binding.tvFreq3.text = freqLabels[2]
        binding.tvFreq4.text = freqLabels[3]
        binding.tvFreq5.text = freqLabels[4]

        applyPresetToUi(presets[selectedPresetIndex])
    }

    private fun applyPresetToUi(preset: EqPreset) {
        binding.tvSelectedPreset.text = preset.name
        val bands = if (currentBandPage == 0) preset.page1Bands else preset.page2Bands

        val sliders = listOf(
            binding.slider1,
            binding.slider2,
            binding.slider3,
            binding.slider4,
            binding.slider5
        )
        val dbLabels = listOf(
            binding.tvDb1,
            binding.tvDb2,
            binding.tvDb3,
            binding.tvDb4,
            binding.tvDb5
        )

        bands.forEachIndexed { index, dbValue ->
            sliders[index].currentDb = dbValue
            dbLabels[index].text = formatDb(dbValue)
        }
    }

    private fun formatDb(db: Int): String {
        return if (db > 0) "+$db" else "$db"
    }

    private fun setupEffectsRecycler() {
        effectAdapter = AudioEffectAdapter(effects)
        binding.rvEffects.adapter = effectAdapter
    }

    inner class PresetAdapter(
        private val items: List<EqPreset>,
        private var selectedPos: Int,
        private val onSelect: (Int) -> Unit
    ) : RecyclerView.Adapter<PresetAdapter.PresetViewHolder>() {

        inner class PresetViewHolder(val binding: ItemPresetChipBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresetViewHolder {
            val itemBinding = ItemPresetChipBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return PresetViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: PresetViewHolder, position: Int) {
            val preset = items[position]
            val isSelected = position == selectedPos
            holder.binding.tvPreset.text = preset.name
            holder.binding.tvPreset.setBackgroundResource(
                if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
            )
            holder.binding.tvPreset.setTextColor(
                ContextCompat.getColor(
                    holder.itemView.context,
                    if (isSelected) R.color.white else R.color.text_primary
                )
            )
            holder.binding.tvPreset.setOnClickListener {
                val oldPos = selectedPos
                selectedPos = holder.bindingAdapterPosition
                if (selectedPos != RecyclerView.NO_POSITION) {
                    notifyItemChanged(oldPos)
                    notifyItemChanged(selectedPos)
                    onSelect(selectedPos)
                }
            }
        }

        override fun getItemCount(): Int = items.size
    }

    inner class AudioEffectAdapter(
        private val items: List<AudioEffectItem>
    ) : RecyclerView.Adapter<AudioEffectAdapter.EffectViewHolder>() {

        inner class EffectViewHolder(val binding: ItemAudioEffectBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EffectViewHolder {
            val itemBinding = ItemAudioEffectBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return EffectViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: EffectViewHolder, position: Int) {
            val item = items[position]
            val b = holder.binding

            b.tvEffectName.text = item.name
            b.knobView.progress = item.progress
            b.knobView.isEffectEnabled = item.enabled
            updateSwitchUi(b, item.enabled, animate = false)

            b.knobView.onProgressChanged = { newProgress ->
                item.progress = newProgress
                if (newProgress > 0 && !item.enabled) {
                    item.enabled = true
                    b.knobView.isEffectEnabled = true
                    updateSwitchUi(b, true, animate = true)
                }
            }

            b.switchContainer.setOnClickListener {
                item.enabled = !item.enabled
                b.knobView.isEffectEnabled = item.enabled
                updateSwitchUi(b, item.enabled, animate = true)
            }
        }

        private fun updateSwitchUi(
            b: ItemAudioEffectBinding,
            enabled: Boolean,
            animate: Boolean
        ) {
            b.switchContainer.setBackgroundResource(
                if (enabled) R.drawable.bg_switch_on else R.drawable.bg_switch_off
            )
            b.switchThumb.setBackgroundResource(
                if (enabled) R.drawable.bg_switch_thumb_on else R.drawable.bg_switch_thumb_off
            )
            val density = b.root.resources.displayMetrics.density
            val targetX = if (enabled) 18f * density else 0f
            if (animate) {
                b.switchThumb.animate().translationX(targetX).setDuration(150).start()
            } else {
                b.switchThumb.translationX = targetX
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
```