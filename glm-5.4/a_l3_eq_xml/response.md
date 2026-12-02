## res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_root">#F6EFEF</color>
    <color name="bg_card">#FBF7F7</color>
    <color name="bg_top_bar">#F1ECEC</color>
    <color name="chip_bg">#F0E9E9</color>
    <color name="chip_bg_active">#8B4B9E</color>
    <color name="text_dark">#3B3234</color>
    <color name="text_secondary">#6E6467</color>
    <color name="purple_primary">#8B4B9E</color>
    <color name="purple_knob">#7C3F8F</color>
    <color name="purple_pill_bg">#EBDDEE</color>
    <color name="purple_pill_text">#8B4B9E</color>
    <color name="track_top">#E3DBDB</color>
    <color name="track_bottom">#F0E9E9</color>
    <color name="power_bg">#332E30</color>
    <color name="dot_dark">#4A4446</color>
    <color="dot_inactive">#D8CFCF</color>
    <color="arc_bg">#E5DCDC</color>
    <color="white">#FFFFFF</color>
    <color="switch_off_track">#E0D8D8</color>
</resources>
```

## res/values/dimens.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <dimen name="radius_card">24dp</dimen>
    <dimen name="radius_pill">20dp</dimen>
</resources>
```

## res/drawable/bg_top_bar.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_top_bar" />
    <corners android:radius="24dp" />
</shape>
```

## res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="24dp" />
</shape>
```

## res/drawable/bg_chip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/chip_bg" />
    <corners android:radius="20dp" />
</shape>
```

## res/drawable/bg_chip_active.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/chip_bg_active" />
    <corners android:radius="20dp" />
</shape>
```

## res/drawable/bg_pop_pill.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_pill_bg" />
    <corners android:radius="20dp" />
</shape>
```

## res/drawable/bg_boost_pill.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/purple_pill_bg" />
    <corners android:radius="12dp" />
</shape>
```

## res/drawable/bg_power_button.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/power_bg" />
    <corners android:radius="24dp" />
</shape>
```

## res/drawable/ic_back.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_dark"
        android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z" />
</vector>
```

## res/drawable/ic_equalizer_knob.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_dark"
        android:pathData="M6,6 L12,3 L18,6 L21,12 L18,18 L12,21 L6,18 L3,12 Z"
        android:strokeWidth="0" />
</vector>
```

## res/drawable/ic_power.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M13,3h-2v10h2L13,3zM17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z" />
</vector>
```

## res/drawable/ic_squiggle.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="72dp"
    android:viewportWidth="28"
    android:viewportHeight="72">
    <path
        android:pathData="M14,6 C6,12 22,18 14,24 C6,30 22,36 14,42 C6,48 22,54 14,60"
        android:strokeColor="@color/purple_knob"
        android:strokeWidth="5"
        android:strokeLineCap="round"
        android:fillColor="#00000000" />
</vector>
```

## res/drawable/switch_track.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/purple_primary" />
            <corners android:radius="14dp" />
            <size android:height="28dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/switch_off_track" />
            <corners android:radius="14dp" />
            <size android:height="28dp" />
        </shape>
    </item>
</selector>
```

## res/drawable/switch_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape android:shape="oval">
            <solid android:color="@color/white" />
            <size android:width="20dp" android:height="20dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/white" />
            <size android:width="20dp" android:height="20dp" />
        </shape>
    </item>
</selector>
```

## 自定义 View：VerticalSlider.kt 与 CircleArcView.kt

滑杆的花朵旋钮和弧形进度难以用纯 XML 还原，用两个轻量自定义 View 实现（Kotlin 文件放 `com.example.equalizer.widget`，布局中直接引用）。

### com/example/equalizer/widget/VerticalSlider.kt

```kotlin
package com.example.equalizer.widget

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.example.equalizer.R

class VerticalSlider @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var onProgressChanged: ((Float) -> Unit)? = null

    /** 0f..1f */
    var progress: Float = 0.5f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, 0f, 400f,
            ContextCompatColor(context, R.color.track_top),
            ContextCompatColor(context, R.color.track_bottom),
            Shader.TileMode.CLAMP
        )
    }
    private val knobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompatColor(context, R.color.purple_knob)
    }
    private val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
    }
    private val trackRect = RectF()

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val trackW = w * 0.62f
        val half = w / 2f
        val r = trackW / 2f
        trackRect.set(half - r, 0f, half + r, h)
        canvas.drawRoundRect(trackRect, r, r, trackPaint)

        val knobR = w * 0.36f
        val cy = h - progress * (h - knobR) - knobR
        canvas.drawCircle(half, cy, knobR, knobPaint)

        // 白色小花：中心圆 + 8 个花瓣圆
        val petalR = knobR * 0.22f
        val orbit = knobR * 0.45f
        for (i in 0 until 8) {
            val a = Math.toRadians((i * 45).toDouble())
            canvas.drawCircle(
                half + (Math.cos(a) * orbit).toFloat(),
                cy + (Math.sin(a) * orbit).toFloat(),
                petalR, whitePaint
            )
        }
        canvas.drawCircle(half, cy, knobR * 0.3f, whitePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val knobR = width * 0.36f
                progress = ((height - knobR - event.y) / (height - 2 * knobR))
                    .coerceIn(0f, 1f)
                onProgressChanged?.invoke(progress)
                parent.requestDisallowInterceptTouchEvent(true)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun ContextCompatColor(c: Context, id: Int) = c.getColor(id)
}
```

### com/example/equalizer/widget/CircleArcView.kt

```kotlin
package com.example.equalizer.widget

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.example.equalizer.R

/**
 * 底部效果卡片：270° 弧形 + 端点深色圆点 + 居中百分比文本
 */
class CircleArcView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var percentText: String = "0%"
        set(value) { field = value; invalidate() }

    /** 0f..1f 圆点位置 */
    var dotPosition: Float = 0.3f
        set(value) { field = value.coerceIn(0f, 1f); invalidate() }

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f * context.resources.displayMetrics.density / 2f
        color = context.getColor(R.color.arc_bg)
        strokeCap = Paint.Cap.ROUND
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.dot_dark)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.text_dark)
        textSize = 20f * context.resources.displayMetrics.scaledDensity / 2f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val rect = RectF()
    private val startAngle = 135f
    private val sweepAngle = 270f

    override fun onDraw(canvas: Canvas) {
        val size = minOf(width, height).toFloat()
        val pad = arcPaint.strokeWidth / 2f + 4f
        rect.set(pad, pad, size - pad, size - pad)

        canvas.drawArc(rect, startAngle, sweepAngle, false, arcPaint)

        val angle = Math.toRadians((startAngle + sweepAngle * dotPosition).toDouble())
        val radius = size / 2f - pad
        val cx = size / 2f + (Math.cos(angle) * radius).toFloat()
        val cy = size / 2f + (Math.sin(angle) * radius).toFloat()
        canvas.drawCircle(cx, cy, 10f * context.resources.displayMetrics.density / 2f, dotPaint)

        val baseline = size / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(percentText, size / 2f, baseline, textPaint)
    }
}
```

## res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_root"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:fillViewport="true">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="16dp"
            android:paddingEnd="16dp">

            <!-- 顶部栏 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="56dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_top_bar"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="8dp"
                android:paddingEnd="8dp">

                <ImageView
                    android:id="@+id/ivBack"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="?attr/selectableItemBackgroundBorderless"
                    android:contentDescription="@null"
                    android:padding="8dp"
                    android:src="@drawable/ic_back" />

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="4dp"
                    android:layout_weight="1"
                    android:text="Equalizer"
                    android:textColor="@color/text_dark"
                    android:textSize="22sp"
                    android:textStyle="bold" />

                <ImageView
                    android:id="@+id/ivKnob"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="?attr/selectableItemBackgroundBorderless"
                    android:contentDescription="@null"
                    android:padding="8dp"
                    android:src="@drawable/ic_equalizer_knob" />

                <FrameLayout
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:layout_marginStart="4dp"
                    android:background="@drawable/bg_power_button">

                    <ImageView
                        android:id="@+id/ivPower"
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:background="?attr/selectableItemBackground"
                        android:contentDescription="@null"
                        android:padding="14dp"
                        android:src="@drawable/ic_power" />
                </FrameLayout>
            </LinearLayout>

            <!-- 预设 Chips（横向滚动） -->
            <HorizontalScrollView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:scrollbars="none">

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <TextView style="@style/PresetChip" android:text="FLAT" />
                    <TextView style="@style/PresetChip" android:text="ROCK" />
                    <TextView
                        style="@style/PresetChip"
                        android:background="@drawable/bg_chip_active"
                        android:text="POP"
                        android:textColor="@color/white"
                        android:textStyle="bold" />
                    <TextView style="@style/PresetChip" android:text="HIP HOP" />
                    <TextView style="@style/PresetChip" android:text="JAZZ" />
                    <TextView style="@style/PresetChip" android:text="CLASSICAL" />
                </LinearLayout>
            </HorizontalScrollView>

            <!-- EQ 卡片 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="16dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="32dp"
                    android:layout_gravity="center_horizontal"
                    android:background="@drawable/bg_pop_pill"
                    android:gravity="center"
                    android:paddingStart="24dp"
                    android:paddingEnd="24dp"
                    android:text="POP"
                    android:textColor="@color/purple_pill_text"
                    android:textSize="13sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="20dp"
                    android:baselineAligned="false"
                    android:orientation="horizontal"
                    android:weightSum="5">

                    <include
                        android:id="@+id/band1"
                        layout="@layout/layout_eq_band" />

                    <include
                        android:id="@+id/band2"
                        layout="@layout/layout_eq_band"
                        android:layout_weight="1" />

                    <include
                        android:id="@+id/band3"
                        layout="@layout/layout_eq_band"
                        android:layout_weight="1" />

                    <include
                        android:id="@+id/band4"
                        layout="@layout/layout_eq_band"
                        android:layout_weight="1" />

                    <include
                        android:id="@+id/band5"
                        layout="@layout/layout_eq_band"
                        android:layout_weight="1" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_gravity="center_horizontal"
                    android:layout_marginTop="12dp"
                    android:orientation="horizontal">

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:background="@drawable/dot_active" />

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:layout_marginStart="8dp"
                        android:background="@drawable/dot_inactive" />
                </LinearLayout>
            </LinearLayout>

            <!-- 底部效果卡片行 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:layout_marginBottom="24dp"
                android:baselineAligned="false"
                android:orientation="horizontal"
                android:weightSum="3">

                <!-- Bass Boost -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="8dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:gravity="center_horizontal"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="96dp"
                        android:gravity="center"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="wrap_content"
                            android:layout_height="72dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_squiggle" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="4dp"
                            android:text="29%"
                            android:textColor="@color/text_dark"
                            android:textSize="18sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <androidx.appcompat.widget.SwitchCompat
                        android:id="@+id/swBass"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:checked="true"
                        android:thumb="@drawable/switch_thumb"
                        app:track="@drawable/switch_track"
                        tools:ignore="UseSwitchCompatOrMaterialXml" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:text="Bass Boost"
                        android:textColor="@color/text_dark"
                        android:textSize="14sp"
                        android:textStyle="bold" />
                </LinearLayout>

                <!-- Virtualizer -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="4dp"
                    android:layout_marginEnd="4dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:gravity="center_horizontal"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <com.example.equalizer.widget.CircleArcView
                        android:id="@+id/arcVirtualizer"
                        android:layout_width="96dp"
                        android:layout_height="96dp"
                        app:percentText="0%" />

                    <androidx.appcompat.widget.SwitchCompat
                        android:id="@+id/swVirtualizer"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:checked="false"
                        android:thumb="@drawable/switch_thumb"
                        app:track="@drawable/switch_track"
                        tools:ignore="UseSwitchCompatOrMaterialXml" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:text="Virtualizer"
                        android:textColor="@color/text_dark"
                        android:textSize="14sp"
                        android:textStyle="bold" />
                </LinearLayout>

                <!-- Loudness -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_card"
                    android:gravity="center_horizontal"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <com.example.equalizer.widget.CircleArcView
                        android:id="@+id/arcLoudness"
                        android:layout_width="96dp"
                        android:layout_height="96dp"
                        app:percentText="0%" />

                    <androidx.appcompat.widget.SwitchCompat
                        android:id="@+id/swLoudness"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:checked="false"
                        android:thumb="@drawable/switch_thumb"
                        app:track="@drawable/switch_track"
                        tools:ignore="UseSwitchCompatOrMaterialXml" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:text="Loudness"
                        android:textColor="@color/text_dark"
                        android:textSize="14sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

## res/layout/layout_eq_band.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="0dp"
    android:layout_height="wrap_content"
    android:gravity="center_horizontal"
    android:orientation="vertical">

    <TextView
        android:id="@+id/tvBoost"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_pop_pill"
        android:paddingStart="10dp"
        android:paddingTop="3dp"
        android:paddingEnd="10dp"
        android:paddingBottom="3dp"
        android:text="+2"
        android:textColor="@color/purple_pill_text"
        android:textSize="12sp"
        android:textStyle="bold" />

    <com.example.equalizer.widget.VerticalSlider
        android:id="@+id/slider"
        android:layout_width="52dp"
        android:layout_height="220dp"
        android:layout_marginTop="8dp"
        app:progress="0.5" />

    <TextView
        android:id="@+id/tvFreq"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="31Hz"
        android:textColor="@color/text_secondary"
        android:textSize="12sp" />
</LinearLayout>
```

## res/drawable/dot_active.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/purple_primary" />
</shape>
```

## res/drawable/dot_inactive.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/dot_inactive" />
</shape>
```

## res/values/styles.xml（追加 chip style）

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="PresetChip">
        <item name="android:layout_width">wrap_content</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:background">@drawable/bg_chip</item>
        <item name="android:paddingStart">20dp</item>
        <item name="android:paddingEnd">20dp</item>
        <item name="android:paddingTop">10dp</item>
        <item name="android:paddingBottom">10dp</item>
        <item name="android:layout_marginEnd">10dp</item>
        <item name="android:textColor">@color/text_dark</item>
        <item name="android:textSize">14sp</item>
        <item name="android:letterSpacing">0.05</item>
    </style>
</resources>
```

## res/values/attrs.xml（CircleArcView 预览属性）

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <declare-styleable name="CircleArcView">
        <attr name="percentText" format="string" />
    </declare-styleable>
</resources>
```

注意：`app:percentText` 需在自定义 View 中读取，将 `CircleArcView` 的 init 部分补充为：

```kotlin
init {
    context.theme.obtainStyledAttributes(attrs, R.styleable.CircleArcView, 0, 0).apply {
        percentText = getString(R.styleable.CircleArcView_percentText) ?: "0%"
        recycle()
    }
}
```

## MainActivity.kt

```kotlin
package com.example.equalizer

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.LayoutEqBandBinding

data class EqBand(val boostLabel: String, val freqLabel: String, val progress: Float)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val mockBands = listOf(
        EqBand("-1", "31Hz", 0.52f),
        EqBand("+2", "62Hz", 0.62f),
        EqBand("+4", "125Hz", 0.68f),
        EqBand("+5", "250Hz", 0.72f),
        EqBand("+5", "500Hz", 0.75f)
    )

    private var powerOn = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBands()
        setupBottomCards()
        setupTopBar()
    }

    private fun setupBands() {
        val bandBindings = listOf(
            binding.band1, binding.band2, binding.band3, binding.band4, binding.band5
        )
        bandBindings.zip(mockBands).forEach { (view, band) ->
            view.tvBoost.text = band.boostLabel
            view.tvFreq.text = band.freqLabel
            view.slider.progress = band.progress
            view.slider.onProgressChanged = { progress ->
                // 模拟数据回写：真实场景在这里调用 Equalizer API
                // updateBandGain(band.freqLabel, progress)
            }
        }
    }

    private fun setupBottomCards() {
        binding.arcVirtualizer.percentText = "0%"
        binding.arcVirtualizer.dotPosition = 0.3f
        binding.arcLoudness.percentText = "0%"
        binding.arcLoudness.dotPosition = 0.3f

        binding.swBass.setOnCheckedChangeListener { _, checked ->
            binding.arcLoudness // no-op placeholder to keep reference alive
            Toast.makeText(this, "Bass Boost: ${if (checked) "ON" else "OFF"}", Toast.LENGTH_SHORT).show()
        }
        binding.swVirtualizer.setOnCheckedChangeListener { _, checked ->
            binding.arcVirtualizer.percentText = if (checked) "50%" else "0%"
        }
        binding.swLoudness.setOnCheckedChangeListener { _, checked ->
            binding.arcLoudness.percentText = if (checked) "50%" else "0%"
        }
    }

    private fun setupTopBar() {
        binding.ivBack.setOnClickListener { finish() }
        binding.ivKnob.setOnClickListener {
            Toast.makeText(this, "Reset EQ", Toast.LENGTH_SHORT).show()
        }
        binding.ivPower.setOnClickListener {
            powerOn = !powerOn
            binding.ivPower.alpha = if (powerOn) 1f else 0.4f
        }
    }
}
```

## 说明

- 页面结构为单页无长列表，故未使用 RecyclerView；预设 Chips 用 HorizontalScrollView 横向滚动，页面整体用 NestedScrollView 支持垂直滚动。
- 花朵形旋钮和弧形进度条属特殊图形，纯 XML 无法精确还原，用两个轻量自定义 View（`VerticalSlider`、`CircleArcView`）绘制，其余全部为 XML drawable。
- `LayoutEqBandBinding` 由 `<include layout="@layout/layout_eq_band>` + ViewBinding 自动生成，无需手写。build.gradle 需开启 `viewBinding { enabled = true }`，`buildFeatures` 中构建即可运行预览。
- 若你希望 EQ 五段滑杆用系统 SeekBar 旋转实现或需要真实的 AudioEffect 接入，告诉我再调整。