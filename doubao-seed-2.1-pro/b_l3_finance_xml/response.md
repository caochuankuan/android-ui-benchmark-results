## 设计思路

整体采用「浅色金融蓝紫渐变背景 + 白色圆角卡片」的层级体系，主资产卡使用品牌渐变色强化核心数据，其余卡片统一 20dp 圆角、克制阴影与 14/18dp 栅格留白。收益走势使用自定义 `View` + Canvas 绘制三次贝塞尔平滑曲线，并以 0 轴为界分别填充绿色/红色渐变；资产分布使用带动画的环形图，配合右侧图例形成清晰的三分结构。色彩上以蓝紫表达信任与专业，绿色/红色严格承载涨跌语义；交互通过 ViewBinding 串联脱敏、周期切换、排序联动与 Mock 数据。

> 运行前请在模块 `build.gradle.kts` 中开启 `viewBinding { enable = true }`，并确保已依赖 `androidx.constraintlayout`、`androidx.recyclerview`，`minSdk >= 21`。

---

## res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="white">#FFFFFFFF</color>
    <color name="black">#FF000000</color>

    <!-- 页面背景 -->
    <color name="page_bg_top">#F6F8FC</color>
    <color name="page_bg_bottom">#E9EEF7</color>

    <!-- 文本层级 -->
    <color name="text_primary">#1D2433</color>
    <color name="text_regular">#4A5365</color>
    <color name="text_secondary">#6B7588</color>
    <color name="text_hint">#98A2B3</color>
    <color name="divider">#EEF1F6</color>

    <!-- 品牌色 -->
    <color name="brand_start">#4E63FF</color>
    <color name="brand_end">#7A5CFF</color>
    <color name="brand_primary">#4F6BFF</color>
    <color name="brand_primary_dark">#3D53E8</color>
    <color name="brand_tint_bg">#E9EFFF</color>

    <color name="segment_track">#F2F4F9</color>

    <!-- 涨跌语义 -->
    <color name="profit">#0E9F6E</color>
    <color name="profit_bright">#10B981</color>
    <color name="profit_on_card">#C7F9DD</color>
    <color name="loss">#F0524D</color>

    <!-- 资产卡浅色文字 -->
    <color name="asset_caption">#C3CCF5</color>
    <color name="asset_decor">#18FFFFFF</color>

    <!-- 资产分布 -->
    <color name="cash_blue">#3B82F6</color>
    <color name="fixed_green">#14B886</color>
    <color name="equity_amber">#F59E0B</color>

    <!-- 快捷入口浅色底 -->
    <color name="tint_profit_bg">#E6F7F0</color>
    <color name="tint_warning_bg">#FFF1E3</color>
    <color name="tint_purple_bg">#F0EAFF</color>
    <color name="tint_blue_bg">#E9F0FF</color>

    <color name="quick_profit">#0FA968</color>
    <color name="quick_warning">#F08A13</color>
    <color name="quick_purple">#7C5CFC</color>
    <color name="quick_blue">#3B73F6</color>

    <!-- 风险标签 -->
    <color name="risk_low_bg">#E8F8F1</color>
    <color name="risk_low_stroke">#BEEBD8</color>
    <color name="risk_low_text">#0C8F63</color>

    <color name="risk_mid_low_bg">#EAF1FF</color>
    <color name="risk_mid_low_stroke">#C5D7FF</color>
    <color name="risk_mid_low_text">#2F6BE0</color>

    <color name="risk_mid_bg">#FFF4E2</color>
    <color name="risk_mid_stroke">#FFDFAE</color>
    <color name="risk_mid_text">#D07A06</color>

    <color name="risk_mid_high_bg">#FDECEC</color>
    <color name="risk_mid_high_stroke">#F8C6C6</color>
    <color name="risk_mid_high_text">#D93A3A</color>

    <!-- 图表 -->
    <color name="chart_grid">#E9EDF3</color>
    <color name="chart_zero_line">#C4CCD9</color>
    <color name="chart_label">#98A2B3</color>
</resources>
```

---

## res/color/segment_text.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true" android:color="@color/brand_primary" />
    <item android:color="@color/text_hint" />
</selector>
```

## res/color/sort_text.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true" android:color="@color/brand_primary_dark" />
    <item android:color="@color/text_secondary" />
</selector>
```

---

## res/drawable/bg_page.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/page_bg_top"
        android:endColor="@color/page_bg_bottom" />
</shape>
```

## res/drawable/bg_asset_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="@color/brand_start"
        android:endColor="@color/brand_end" />
    <corners android:radius="22dp" />
</shape>
```

## res/drawable/bg_white_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="20dp" />
    <stroke
        android:width="1dp"
        android:color="#F0F3F8" />
</shape>
```

## res/drawable/bg_circle.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/white" />
</shape>
```

## res/drawable/bg_avatar.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="0"
        android:startColor="#8FA4FF"
        android:endColor="#B49BFF" />
</shape>
```

## res/drawable/bg_icon_square.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="12dp" />
</shape>
```

## res/drawable/bg_segment_track.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/segment_track" />
    <corners android:radius="18dp" />
</shape>
```

## res/drawable/bg_segment_item.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/white" />
            <corners android:radius="15dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@android:color/transparent" />
            <corners android:radius="15dp" />
        </shape>
    </item>
</selector>
```

## res/drawable/bg_sort_item.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_tint_bg" />
            <corners android:radius="14dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@android:color/transparent" />
            <corners android:radius="14dp" />
        </shape>
    </item>
</selector>
```

## res/drawable/bg_risk_low.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/risk_low_bg" />
    <corners android:radius="5dp" />
    <stroke android:width="1dp" android:color="@color/risk_low_stroke" />
</shape>
```

## res/drawable/bg_risk_mid_low.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/risk_mid_low_bg" />
    <corners android:radius="5dp" />
    <stroke android:width="1dp" android:color="@color/risk_mid_low_stroke" />
</shape>
```

## res/drawable/bg_risk_mid.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/risk_mid_bg" />
    <corners android:radius="5dp" />
    <stroke android:width="1dp" android:color="@color/risk_mid_stroke" />
</shape>
```

## res/drawable/bg_risk_mid_high.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/risk_mid_high_bg" />
    <corners android:radius="5dp" />
    <stroke android:width="1dp" android:color="@color/risk_mid_high_stroke" />
</shape>
```

---

## res/drawable/ic_eye.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/white">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5c-1.73,-4.39 -6,-7.5 -11,-7.5zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zM12,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z" />
</vector>
```

## res/drawable/ic_eye_off.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/white">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,7c2.76,0 5,2.24 5,5 0,0.65 -0.13,1.26 -0.36,1.83l2.92,2.92c1.51,-1.26 2.7,-2.89 3.43,-4.75 -1.73,-4.39 -6,-7.5 -11,-7.5 -1.4,0 -2.74,0.25 -3.98,0.7l2.16,2.16C10.74,7.13 11.35,7 12,7zM2,4.27l2.28,2.28 0.46,0.46C3.08,8.3 1.78,10.02 1,12c1.73,4.39 6,7.5 11,7.5 1.55,0 3.03,-0.3 4.38,-0.84l0.42,0.42L19.73,22 21,20.73 3.27,3 2,4.27zM7.53,9.8l1.55,1.55c-0.05,0.21 -0.08,0.43 -0.08,0.65 0,1.66 1.34,3 3,3 0.22,0 0.44,-0.03 0.65,-0.08l1.55,1.55c-0.67,0.33 -1.41,0.53 -2.2,0.53 -2.76,0 -5,-2.24 -5,-5 0,-0.79 0.2,-1.53 0.53,-2.2zM11.84,9.02l3.15,3.15 0.02,-0.17c0,-1.66 -1.34,-3 -3,-3l-0.17,0.02z" />
</vector>
```

## res/drawable/ic_bell.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/text_regular">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,22c1.1,0 2,-0.9 2,-2h-4c0,1.1 0.9,2 2,2zM18,16v-5c0,-3.07 -1.64,-5.64 -4.5,-6.32V4c0,-0.83 -0.67,-1.5 -1.5,-1.5s-1.5,0.67 -1.5,1.5v0.68C7.63,5.36 6,7.92 6,11v5l-2,2v1h16v-1l-2,-2z" />
</vector>
```

## res/drawable/ic_arrow_downward.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M20,12l-1.41,-1.41L13,16.17V4h-2v12.17l-5.58,-5.59L4,12l8,8 8,-8z" />
</vector>
```

## res/drawable/ic_arrow_upward.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M4,12l1.41,1.41L11,7.83V20h2V7.83l5.58,5.59L20,12l-8,-8 -8,8z" />
</vector>
```

## res/drawable/ic_repeat.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M7,7h10v3l4,-4 -4,-4v3H5v6h2V7zM17,17H7v-3l-4,4 4,4v-3h12v-6h-2v4z" />
</vector>
```

## res/drawable/ic_receipt.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M6,2h12c0.55,0 1,0.45 1,1v18.2l-2.14,-1.37 -1.86,1.2 -1.86,-1.2 -1.86,1.2 -1.86,-1.2 -1.86,1.2 -1.56,1V3c0,-0.55 0.45,-1 1,-1zM8,7v2h8V7H8zM8,11v2h8v-2H8zM8,15v2h5v-2H8z" />
</vector>
```

## res/drawable/ic_wallet.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M21,7.28V5c0,-1.1 -0.9,-2 -2,-2H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2v-2.28c0.59,-0.35 1,-0.99 1,-1.72V9c0,-0.73 -0.41,-1.37 -1,-1.72zM20,15h-7c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2h7v4zM5,19V5h14v2h-6c-2.21,0 -4,1.79 -4,4s1.79,4 4,4h6v4H5zM16,11c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1z" />
</vector>
```

## res/drawable/ic_shield.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,1L3,5v6c0,5.55 3.84,10.74 9,12 5.16,-1.26 9,-6.45 9,-12V5l-9,-4zM10,17l-4,-4 1.41,-1.41L10,14.17l6.59,-6.59L18,9l-8,8z" />
</vector>
```

## res/drawable/ic_pie.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M11,2v20c-5.07,-0.5 -9,-4.79 -9,-10s3.93,-9.5 9,-10zM13.03,0v8.99H22c-0.47,-4.74 -4.24,-8.52 -8.97,-8.99zM13.03,11.01V22c4.73,-0.47 8.5,-4.25 8.97,-8.99h-8.97z" />
</vector>
```

## res/drawable/ic_trending.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M16,6l2.29,2.29 -4.88,4.88 -4,-4L2,16.59 3.41,18l6,-6 4,4 6.3,-6.29L22,12V6h-6z" />
</vector>
```

---

## 自定义 View：LineChartView.kt

```kotlin
package com.example.assetdashboard

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.max

class LineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class ChartPoint(val label: String, val value: Float)

    private val density = resources.displayMetrics.density

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 2.5f * density
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = Color.parseColor("#E9EDF3")
        pathEffect = DashPathEffect(floatArrayOf(6f * density, 6f * density), 0f)
    }

    private val zeroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = Color.parseColor("#C4CCD9")
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textSize = 10f * density
        color = Color.parseColor("#98A2B3")
        textAlign = Paint.Align.CENTER
    }

    private val dotHaloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#3310B981")
    }

    private val dotRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val dotCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private var points: List<ChartPoint> = emptyList()
    private var progress = 0f
    private var animator: ValueAnimator? = null

    private val positiveColor = Color.parseColor("#10B981")
    private val negativeColor = Color.parseColor("#F0524D")

    fun setData(data: List<ChartPoint>, animate: Boolean = true) {
        points = data
        animator?.cancel()
        if (!animate || data.isEmpty()) {
            progress = 1f
            invalidate()
            return
        }
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000L
            interpolator = DecelerateInterpolator(1.6f)
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var heightSpec = heightMeasureSpec
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.EXACTLY) {
            heightSpec = MeasureSpec.makeMeasureSpec((180f * density).toInt(), MeasureSpec.EXACTLY)
        }
        super.onMeasure(widthMeasureSpec, heightSpec)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (points.isEmpty()) return

        val padLeft = 6f * density
        val padRight = 6f * density
        val padTop = 14f * density
        val padBottom = 26f * density

        val chartWidth = width - padLeft - padRight
        val chartHeight = height - padTop - padBottom
        if (chartWidth <= 0f || chartHeight <= 0f) return

        var minValue = points.minOf { it.value }
        var maxValue = points.maxOf { it.value }
        if (minValue > 0f) minValue = 0f
        if (maxValue < 0f) maxValue = 0f
        maxValue += (maxValue - minValue) * 0.12f

        val range = max(maxValue - minValue, 0.0001f)

        fun xOf(index: Int): Float =
            padLeft + chartWidth * (index.toFloat() / (points.size - 1))

        fun yOf(value: Float): Float =
            padTop + (maxValue - value) / range * chartHeight

        val zeroY = yOf(0f)

        // 三条横向参考网格线
        val gridYs = floatArrayOf(padTop, padTop + chartHeight / 2f, padTop + chartHeight)
        gridYs.forEach { y ->
            canvas.drawLine(padLeft, y, width - padRight, y, gridPaint)
        }

        // 0 轴
        if (minValue < 0f) {
            canvas.drawLine(padLeft, zeroY, width - padRight, zeroY, zeroPaint)
        }

        val coords = points.mapIndexed { i, p -> PointF(xOf(i), yOf(p.value)) }
        val linePath = buildSmoothPath(coords)

        // 以 0 轴闭合的填充路径
        val fillPath = Path(linePath)
        fillPath.lineTo(coords.last().x, zeroY)
        fillPath.lineTo(coords.first().x, zeroY)
        fillPath.close()

        val clipRight = padLeft + chartWidth * progress

        val periodColor = if (points.sumOf { it.value.toDouble() } >= 0.0) {
            positiveColor
        } else {
            negativeColor
        }
        linePaint.color = periodColor
        dotCorePaint.color = periodColor

        canvas.save()
        canvas.clipRect(0f, 0f, clipRight, height.toFloat())

        if (minValue < 0f) {
            val positiveShader = LinearGradient(
                0f, padTop,
                0f, zeroY,
                colorWithAlpha(positiveColor, 58),
                colorWithAlpha(positiveColor, 4),
                Shader.TileMode.CLAMP
            )
            fillPaint.shader = positiveShader
            canvas.save()
            canvas.clipRect(padLeft, padTop, width - padRight, zeroY)
            canvas.drawPath(fillPath, fillPaint)
            canvas.restore()

            val negativeShader = LinearGradient(
                0f, zeroY,
                0f, padTop + chartHeight,
                colorWithAlpha(negativeColor, 42),
                colorWithAlpha(negativeColor, 4),
                Shader.TileMode.CLAMP
            )
            fillPaint.shader = negativeShader
            canvas.save()
            canvas.clipRect(padLeft, zeroY, width - padRight, padTop + chartHeight + 1f)
            canvas.drawPath(fillPath, fillPaint)
            canvas.restore()

            fillPaint.shader = null
        } else {
            val shader = LinearGradient(
                0f, padTop,
                0f, padTop + chartHeight,
                colorWithAlpha(positiveColor, 58),
                colorWithAlpha(positiveColor, 4),
                Shader.TileMode.CLAMP
            )
            fillPaint.shader = shader
            canvas.drawPath(fillPath, fillPaint)
            fillPaint.shader = null
        }

        canvas.drawPath(linePath, linePaint)

        if (progress >= 0.995f) {
            val last = coords.last()
            canvas.drawCircle(last.x, last.y, 9f * density, dotHaloPaint)
            canvas.drawCircle(last.x, last.y, 5.5f * density, dotRingPaint)
            canvas.drawCircle(last.x, last.y, 3.2f * density, dotCorePaint)
        }

        canvas.restore()

        // X 轴日期标签
        val labelIndices = when {
            points.size <= 7 -> points.indices.toList()
            else -> listOf(0, (points.size - 1) / 4, (points.size - 1) * 2 / 4,
                (points.size - 1) * 3 / 4, points.size - 1)
        }
        val labelY = height - 8f * density
        labelIndices.forEach { index ->
            canvas.drawText(points[index].label, xOf(index), labelY, labelPaint)
        }
    }

    private fun buildSmoothPath(points: List<PointF>): Path {
        val path = Path()
        path.moveTo(points.first().x, points.first().y)
        for (i in 0 until points.size - 1) {
            val current = points[i]
            val next = points[i + 1]
            val midX = (current.x + next.x) / 2f
            path.cubicTo(midX, current.y, midX, next.y, next.x, next.y)
        }
        return path
    }

    private fun colorWithAlpha(color: Int, alpha: Int): Int {
        return Color.argb(
            alpha,
            Color.red(color),
            Color.green(color),
            Color.blue(color)
        )
    }
}
```

## 自定义 View：DonutChartView.kt

```kotlin
package com.example.assetdashboard

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Segment(val value: Float, val color: Int)

    private val density = resources.displayMetrics.density
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 14f * density
        strokeCap = Paint.Cap.ROUND
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = 10f * density
        color = Color.parseColor("#98A2B3")
    }

    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = 13f * density
        isFakeBoldText = true
        color = Color.parseColor("#1D2433")
    }

    private var segments: List<Segment> = emptyList()
    private var progress = 0f
    private var centerLabel: String = "总资产"
    private var centerValue: String = ""
    private var animator: ValueAnimator? = null

    private val oval = RectF()

    fun setData(data: List<Segment>) {
        segments = data
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 950L
            interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun setCenter(label: String, value: String) {
        centerLabel = label
        centerValue = value
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val defaultSize = (140f * density).toInt()
        val width = if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY) {
            MeasureSpec.getSize(widthMeasureSpec)
        } else {
            defaultSize
        }
        val height = if (MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY) {
            MeasureSpec.getSize(heightMeasureSpec)
        } else {
            defaultSize
        }
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (segments.isEmpty()) return

        val total = segments.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(0.0001f)
        val size = minOf(width, height).toFloat()
        val inset = arcPaint.strokeWidth / 2f + 2f * density
        oval.set(inset, inset, size - inset, size - inset)

        val gapDegrees = 3.2f
        var startAngle = -90f
        segments.forEach { segment ->
            val sweep = segment.value / total * 360f - gapDegrees
            arcPaint.color = segment.color
            canvas.drawArc(oval, startAngle, sweep * progress, false, arcPaint)
            startAngle += segment.value / total * 360f
        }

        val centerX = size / 2f
        val centerY = size / 2f
        val lineGap = 2f * density
        val totalTextHeight = labelPaint.textSize() + valuePaint.textSize() + lineGap
        val top = centerY - totalTextHeight / 2f

        canvas.drawText(
            centerLabel,
            centerX,
            top - labelPaint.ascent(),
            labelPaint
        )
        canvas.drawText(
            centerValue,
            centerX,
            top + labelPaint.textSize() + lineGap - valuePaint.ascent(),
            valuePaint
        )
    }
}
```

## HoldingsAdapter.kt

```kotlin
package com.example.assetdashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.assetdashboard.databinding.ItemHoldingBinding
import java.util.Locale

enum class RiskLevel(
    val label: String,
    val chipBackground: Int,
    val textColorRes: Int
) {
    LOW("低风险", R.drawable.bg_risk_low, R.color.risk_low_text),
    MID_LOW("中低风险", R.drawable.bg_risk_mid_low, R.color.risk_mid_low_text),
    MID("中风险", R.drawable.bg_risk_mid, R.color.risk_mid_text),
    MID_HIGH("中高风险", R.drawable.bg_risk_mid_high, R.color.risk_mid_high_text)
}

data class Holding(
    val id: Int,
    val name: String,
    val riskLevel: RiskLevel,
    val amount: Float,
    val dayIncome: Float,
    val dayRatePercent: Float,
    val iconRes: Int,
    val iconBackgroundColor: Int
)

class HoldingsAdapter : RecyclerView.Adapter<HoldingsAdapter.HoldingViewHolder>() {

    private val items = mutableListOf<Holding>()
    var masked: Boolean = false
        set(value) {
            field = value
            notifyItemRangeChanged(0, itemCount)
        }

    fun submitList(list: List<Holding>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HoldingViewHolder {
        val binding = ItemHoldingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HoldingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HoldingViewHolder, position: Int) {
        holder.bind(items[position], position == itemCount - 1)
    }

    override fun getItemCount(): Int = items.size

    inner class HoldingViewHolder(
        private val binding: ItemHoldingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(holding: Holding, isLast: Boolean) {
            val context = binding.root.context

            binding.ivIcon.setImageResource(holding.iconRes)
            binding.ivIcon.backgroundTintList =
                android.content.res.ColorStateList.valueOf(holding.iconBackgroundColor)

            binding.tvName.text = holding.name

            binding.tvRisk.text = holding.riskLevel.label
            binding.tvRisk.setBackgroundResource(holding.riskLevel.chipBackground)
            binding.tvRisk.setTextColor(
                ContextCompat.getColor(context, holding.riskLevel.textColorRes)
            )

            binding.tvAmount.text = if (masked) {
                "¥ ****"
            } else {
                "¥ " + formatAmount(holding.amount)
            }

            val positive = holding.dayIncome >= 0f
            val tintColor = ContextCompat.getColor(
                context,
                if (positive) R.color.profit else R.color.loss
            )

            binding.ivChangeArrow.setColorFilter(tintColor)
            binding.ivChangeArrow.rotation = if (positive) 0f else 180f

            binding.tvDayIncome.text = if (masked) {
                "****"
            } else {
                val sign = if (positive) "+¥" else "-¥"
                sign + formatAmount(kotlin.math.abs(holding.dayIncome))
            }
            binding.tvDayIncome.setTextColor(tintColor)

            binding.tvDayRate.text = if (masked) {
                "****"
            } else {
                String.format(Locale.US, "%+.3f%%", holding.dayRatePercent)
            }
            binding.tvDayRate.setTextColor(tintColor)

            binding.divider.visibility = if (isLast) ViewGroup.GONE else ViewGroup.VISIBLE
        }

        private fun formatAmount(value: Float): String =
            String.format(Locale.US, "%,.2f", value)
    }
}
```

---

## res/layout/item_holding.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="?attr/selectableItemBackground"
    android:paddingHorizontal="2dp">

    <ImageView
        android:id="@+id/ivIcon"
        android:layout_width="44dp"
        android:layout_height="44dp"
        android:background="@drawable/bg_icon_square"
        android:backgroundTint="@color/cash_blue"
        android:padding="11dp"
        android:scaleType="centerInside"
        android:src="@drawable/ic_wallet"
        app:layout_constraintBottom_toTopOf="@id/divider"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        android:layout_marginTop="14dp"
        android:layout_marginBottom="14dp"
        android:contentDescription="@null"
        app:tint="@color/white" />

    <TextView
        android:id="@+id/tvName"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginTop="1dp"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="500"
        android:fontFamily="sans-serif-medium"
        app:layout_constraintStart_toEndOf="@id/ivIcon"
        app:layout_constraintTop_toTopOf="@id/ivIcon"
        tools:text="现金宝活期A" />

    <TextView
        android:id="@+id/tvRisk"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="7dp"
        android:background="@drawable/bg_risk_low"
        android:paddingHorizontal="7dp"
        android:paddingVertical="2dp"
        android:textColor="@color/risk_low_text"
        android:textSize="10sp"
        app:layout_constraintBottom_toTopOf="@id/divider"
        app:layout_constraintStart_toStartOf="@id/tvName"
        app:layout_constraintTop_toBottomOf="@id/tvName"
        android:layout_marginBottom="14dp"
        tools:text="低风险" />

    <TextView
        android:id="@+id/tvAmount"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="1dp"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:fontFamily="sans-serif-medium"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/ivIcon"
        tools:text="¥ 52,989.00" />

    <LinearLayout
        android:id="@+id/llChange"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="7dp"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        app:layout_constraintBottom_toTopOf="@id/divider"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvAmount"
        android:layout_marginBottom="14dp">

        <ImageView
            android:id="@+id/ivChangeArrow"
            android:layout_width="12dp"
            android:layout_height="12dp"
            android:layout_marginEnd="3dp"
            android:contentDescription="@null"
            android:src="@drawable/ic_arrow_upward"
            app:tint="@color/profit" />

        <TextView
            android:id="@+id/tvDayIncome"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textColor="@color/profit"
            android:textSize="13sp"
            android:fontFamily="sans-serif-medium"
            tools:text="+¥12.32" />

        <TextView
            android:id="@+id/tvDayRate"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="6dp"
            android:textColor="@color/profit"
            android:textSize="11sp"
            tools:text="+0.023%" />
    </LinearLayout>

    <View
        android:id="@+id/divider"
        android:layout_width="0dp"
        android:layout_height="0.8dp"
        android:layout_marginStart="56dp"
        android:background="@color/divider"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_page"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingHorizontal="16dp">

        <!-- 顶部问候栏 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp">

            <FrameLayout
                android:id="@+id/avatar"
                android:layout_width="42dp"
                android:layout_height="42dp"
                android:background="@drawable/bg_avatar"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:gravity="center"
                    android:text="A"
                    android:textColor="@color/white"
                    android:textSize="17sp"
                    android:textStyle="bold" />
            </FrameLayout>

            <TextView
                android:id="@+id/tvGreeting"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_marginTop="1dp"
                android:textColor="@color/text_primary"
                android:textSize="17sp"
                android:fontFamily="sans-serif-medium"
                app:layout_constraintStart_toEndOf="@id/avatar"
                app:layout_constraintTop_toTopOf="@id/avatar"
                tools:text="上午好，Alex" />

            <TextView
                android:id="@+id/tvSubGreeting"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_marginTop="3dp"
                android:textColor="@color/text_secondary"
                android:textSize="12sp"
                app:layout_constraintBottom_toBottomOf="@id/avatar"
                app:layout_constraintStart_toEndOf="@id/avatar"
                app:layout_constraintTop_toBottomOf="@id/tvGreeting"
                tools:text="资产配置稳中求进，昨日收益已更新" />

            <FrameLayout
                android:id="@+id/btnBell"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:focusable="true"
                app:layout_constraintBottom_toBottomOf="@id/avatar"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/avatar">

                <View
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:layout_gravity="center"
                    android:background="@drawable/bg_circle"
                    android:backgroundTint="@color/white"
                    android:elevation="2dp" />

                <ImageView
                    android:layout_width="20dp"
                    android:layout_height="20dp"
                    android:layout_gravity="center"
                    android:contentDescription="通知"
                    android:src="@drawable/ic_bell"
                    app:tint="@color/text_regular" />

                <View
                    android:layout_width="8dp"
                    android:layout_height="8dp"
                    android:layout_gravity="top|end"
                    android:layout_marginTop="7dp"
                    android:layout_marginEnd="7dp"
                    android:background="@drawable/bg_circle"
                    android:backgroundTint="#FF4D4F" />
            </FrameLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 总资产核心卡片 -->
        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:clipToOutline="true"
            android:elevation="10dp"
            android:background="@drawable/bg_asset_card">

            <View
                android:layout_width="160dp"
                android:layout_height="160dp"
                android:layout_gravity="top|end"
                android:layout_marginTop="-48dp"
                android:layout_marginEnd="-42dp"
                android:background="@drawable/bg_circle"
                android:backgroundTint="@color/asset_decor" />

            <View
                android:layout_width="120dp"
                android:layout_height="120dp"
                android:layout_gravity="bottom|start"
                android:layout_marginBottom="-46dp"
                android:layout_marginStart="-40dp"
                android:background="@drawable/bg_circle"
                android:backgroundTint="#12FFFFFF" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="20dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="总资产（元）"
                        android:textColor="@color/asset_caption"
                        android:textSize="12sp" />

                    <FrameLayout
                        android:id="@+id/btnEye"
                        android:layout_width="32dp"
                        android:layout_height="32dp"
                        android:background="?attr/selectableItemBackgroundBorderless"
                        android:clickable="true"
                        android:focusable="true">

                        <ImageView
                            android:id="@+id/ivEye"
                            android:layout_width="20dp"
                            android:layout_height="20dp"
                            android:layout_gravity="center"
                            android:contentDescription="切换资产显隐"
                            android:src="@drawable/ic_eye"
                            app:tint="@color/white" />
                    </FrameLayout>
                </LinearLayout>

                <TextView
                    android:id="@+id/tvTotalAmount"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="9dp"
                    android:letterSpacing="0.01"
                    android:textColor="@color/white"
                    android:textSize="30sp"
                    android:textStyle="bold"
                    tools:text="¥ 286,432.58" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="18dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="昨日收益（元）"
                            android:textColor="@color/asset_caption"
                            android:textSize="11sp" />

                        <LinearLayout
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="5dp"
                            android:gravity="center_vertical"
                            android:orientation="horizontal">

                            <ImageView
                                android:id="@+id/ivYesterdayArrow"
                                android:layout_width="13dp"
                                android:layout_height="13dp"
                                android:layout_marginEnd="3dp"
                                android:contentDescription="@null"
                                android:src="@drawable/ic_arrow_upward"
                                app:tint="@color/profit_on_card" />

                            <TextView
                                android:id="@+id/tvYesterdayIncome"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="@color/profit_on_card"
                                android:textSize="17sp"
                                android:fontFamily="sans-serif-medium"
                                tools:text="+¥128.36" />
                        </LinearLayout>
                    </LinearLayout>

                    <View
                        android:layout_width="1dp"
                        android:layout_height="28dp"
                        android:layout_marginHorizontal="16dp"
                        android:background="#26FFFFFF" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="累计收益率"
                            android:textColor="@color/asset_caption"
                            android:textSize="11sp" />

                        <LinearLayout
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="5dp"
                            android:gravity="center_vertical"
                            android:orientation="horizontal">

                            <ImageView
                                android:id="@+id/ivRateArrow"
                                android:layout_width="13dp"
                                android:layout_height="13dp"
                                android:layout_marginEnd="3dp"
                                android:contentDescription="@null"
                                android:src="@drawable/ic_arrow_upward"
                                app:tint="@color/profit_on_card" />

                            <TextView
                                android:id="@+id/tvCumulativeRate"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="@color/profit_on_card"
                                android:textSize="17sp"
                                android:fontFamily="sans-serif-medium"
                                tools:text="+6.82%" />
                        </LinearLayout>
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>
        </FrameLayout>

        <!-- 数据可视化卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_white_card"
            android:elevation="4dp"
            android:orientation="vertical"
            android:padding="18dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content">

                <LinearLayout
                    android:id="@+id/periodTabs"
                    android:layout_width="172dp"
                    android:layout_height="36dp"
                    android:background="@drawable/bg_segment_track"
                    android:padding="3dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <TextView
                        android:id="@+id/tab7Day"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_segment_item"
                        android:clickable="true"
                        android:focusable="true"
                        android:foreground="?attr/selectableItemBackgroundBorderless"
                        android:gravity="center"
                        android:selected="true"
                        android:text="近7日"
                        android:textColor="@color/segment_text"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tab1Month"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_segment_item"
                        android:clickable="true"
                        android:focusable="true"
                        android:foreground="?attr/selectableItemBackgroundBorderless"
                        android:gravity="center"
                        android:text="近1月"
                        android:textColor="@color/segment_text"
                        android:textSize="13sp" />
                </LinearLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="每日收益 / 元"
                    android:textColor="@color/text_hint"
                    android:textSize="11sp"
                    app:layout_constraintBottom_toBottomOf="@id/periodTabs"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/periodTabs" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <com.example.assetdashboard.LineChartView
                android:id="@+id/lineChart"
                android:layout_width="match_parent"
                android:layout_height="180dp"
                android:layout_marginTop="8dp" />

            <View
                android:layout_width="match_parent"
                android:layout_height="0.8dp"
                android:layout_marginTop="14dp"
                android:background="@color/divider" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="资产分布"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:fontFamily="sans-serif-medium" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="按市值占比"
                    android:textColor="@color/text_hint"
                    android:textSize="11sp" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <com.example.assetdashboard.DonutChartView
                    android:id="@+id/donutChart"
                    android:layout_width="140dp"
                    android:layout_height="140dp" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="18dp"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <View
                            android:layout_width="8dp"
                            android:layout_height="8dp"
                            android:background="@drawable/bg_circle"
                            android:backgroundTint="@color/cash_blue" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:text="现金"
                            android:textColor="@color/text_regular"
                            android:textSize="13sp" />

                        <View
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:id="@+id/tvCashPercent"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/text_primary"
                            android:textSize="15sp"
                            android:fontFamily="sans-serif-medium"
                            tools:text="18.5%" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/tvCashAmount"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:gravity="end"
                        android:textColor="@color/text_hint"
                        android:textSize="10sp"
                        tools:text="¥ 52,989.00" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="14dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <View
                            android:layout_width="8dp"
                            android:layout_height="8dp"
                            android:background="@drawable/bg_circle"
                            android:backgroundTint="@color/fixed_green" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:text="固收"
                            android:textColor="@color/text_regular"
                            android:textSize="13sp" />

                        <View
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:id="@+id/tvFixedPercent"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/text_primary"
                            android:textSize="15sp"
                            android:fontFamily="sans-serif-medium"
                            tools:text="52.3%" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/tvFixedAmount"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:gravity="end"
                        android:textColor="@color/text_hint"
                        android:textSize="10sp"
                        tools:text="¥ 149,804.20" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="14dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <View
                            android:layout_width="8dp"
                            android:layout_height="8dp"
                            android:background="@drawable/bg_circle"
                            android:backgroundTint="@color/equity_amber" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:text="权益"
                            android:textColor="@color/text_regular"
                            android:textSize="13sp" />

                        <View
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:id="@+id/tvEquityPercent"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/text_primary"
                            android:textSize="15sp"
                            android:fontFamily="sans-serif-medium"
                            tools:text="29.2%" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/tvEquityAmount"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="3dp"
                        android:gravity="end"
                        android:textColor="@color/text_hint"
                        android:textSize="10sp"
                        tools:text="¥ 83,639.38" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>

        <!-- 快捷功能入口 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_white_card"
            android:elevation="4dp"
            android:orientation="horizontal"
            android:paddingVertical="16dp">

            <LinearLayout
                android:id="@+id/actionTransferIn"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">

                <View
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_circle"
                    android:backgroundTint="@color/tint_profit_bg" />

                <ImageView
                    android:layout_width="22dp"
                    android:layout_height="22dp"
                    android:layout_marginTop="-35dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_arrow_downward"
                    app:tint="@color/quick_profit" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="17dp"
                    android:text="转入"
                    android:textColor="@color/text_regular"
                    android:textSize="13sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/actionTransferOut"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">

                <View
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_circle"
                    android:backgroundTint="@color/tint_warning_bg" />

                <ImageView
                    android:layout_width="22dp"
                    android:layout_height="22dp"
                    android:layout_marginTop="-35dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_arrow_upward"
                    app:tint="@color/quick_warning" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="17dp"
                    android:text="转出"
                    android:textColor="@color/text_regular"
                    android:textSize="13sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/actionPlan"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">

                <View
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_circle"
                    android:backgroundTint="@color/tint_purple_bg" />

                <ImageView
                    android:layout_width="22dp"
                    android:layout_height="22dp"
                    android:layout_marginTop="-35dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_repeat"
                    app:tint="@color/quick_purple" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="17dp"
                    android:text="定投计划"
                    android:textColor="@color/text_regular"
                    android:textSize="13sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/actionBill"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">

                <View
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_circle"
                    android:backgroundTint="@color/tint_blue_bg" />

                <ImageView
                    android:layout_width="22dp"
                    android:layout_height="22dp"
                    android:layout_marginTop="-35dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_receipt"
                    app:tint="@color/quick_blue" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="17dp"
                    android:text="收益账单"
                    android:textColor="@color/text_regular"
                    android:textSize="13sp" />
            </LinearLayout>
        </LinearLayout>

        <!-- 持仓产品卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:layout_marginBottom="16dp"
            android:background="@drawable/bg_white_card"
            android:elevation="4dp"
            android:orientation="vertical"
            android:padding="18dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content">

                <TextView
                    android:id="@+id/tvHoldingTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="持仓产品（4）"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:fontFamily="sans-serif-medium"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <LinearLayout
                    android:id="@+id/sortTabs"
                    android:layout_width="152dp"
                    android:layout_height="32dp"
                    android:background="@drawable/bg_segment_track"
                    android:padding="2dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <LinearLayout
                        android:id="@+id/sortTabIncome"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_sort_item"
                        android:clickable="true"
                        android:focusable="true"
                        android:foreground="?attr/selectableItemBackgroundBorderless"
                        android:gravity="center"
                        android:orientation="horizontal"
                        android:selected="true">

                        <TextView
                            android:id="@+id/tvSortIncome"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="收益"
                            android:textColor="@color/sort_text"
                            android:textSize="12sp" />

                        <ImageView
                            android:id="@+id/ivSortIncomeArrow"
                            android:layout_width="10dp"
                            android:layout_height="10dp"
                            android:layout_marginStart="3dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_arrow_upward"
                            app:tint="@color/brand_primary_dark" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/sortTabAmount"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_sort_item"
                        android:clickable="true"
                        android:focusable="true"
                        android:foreground="?attr/selectableItemBackgroundBorderless"
                        android:gravity="center"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/tvSortAmount"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="金额"
                            android:textColor="@color/sort_text"
                            android:textSize="12sp" />

                        <ImageView
                            android:id="@+id/ivSortAmountArrow"
                            android:layout_width="10dp"
                            android:layout_height="10dp"
                            android:layout_marginStart="3dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_arrow_upward"
                            android:visibility="invisible"
                            app:tint="@color/brand_primary_dark" />
                    </LinearLayout>
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvHoldings"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:nestedScrollingEnabled="false"
                android:overScrollMode="never"
                tools:itemCount="4"
                tools:listitem="@layout/item_holding" />
        </LinearLayout>
    </LinearLayout>
</androidx.core.widget.NestedScrollView>
```

> 注：快捷入口中彩色圆底与图标的重叠采用负 margin 叠放（圆底 + 上移图标），避免额外封装 View，预览和真机均能正常居中显示。

---

## MainActivity.kt

```kotlin
package com.example.assetdashboard

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.assetdashboard.LineChartView.ChartPoint
import com.example.assetdashboard.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private enum class SortKey { INCOME, AMOUNT }

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: HoldingsAdapter

    private var masked = false
    private var period7Day = true
    private var sortKey = SortKey.INCOME
    private var sortAscending = false

    private val totalAmount = 286432.58f
    private val yesterdayIncome = 128.36f
    private val cumulativeRate = 6.82f

    private val cashAmount = 52989.00f
    private val fixedAmount = 149804.20f
    private val equityAmount = 83639.38f

    private val weekValues = floatArrayOf(
        68.42f, 32.18f, -18.66f, 96.74f, 54.20f, 76.92f, 128.36f
    )

    private val monthValues = floatArrayOf(
        22.4f, 18.6f, 35.2f, 28.1f, -12.8f, 44.6f, 52.3f,
        38.9f, 26.7f, 41.2f, 58.4f, 33.1f, -8.6f, 47.9f,
        62.5f, 55.3f, 71.8f, 49.2f, 36.6f, 58.9f, 82.4f,
        67.3f, 45.1f, 73.6f, 88.2f, 61.5f, 95.8f, 78.4f,
        104.2f, 128.36f
    )

    private lateinit var holdings: List<Holding>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initMockData()
        initRecyclerView()
        initAssetCard()
        initCharts()
        initQuickActions()
        initSort()
    }

    private fun initMockData() {
        holdings = listOf(
            Holding(
                id = 1,
                name = "现金宝活期A",
                riskLevel = RiskLevel.LOW,
                amount = 52989.00f,
                dayIncome = 12.32f,
                dayRatePercent = 0.023f,
                iconRes = R.drawable.ic_wallet,
                iconBackgroundColor = ContextCompat.getColor(this, R.color.cash_blue)
            ),
            Holding(
                id = 2,
                name = "安享固收90天",
                riskLevel = RiskLevel.MID_LOW,
                amount = 149804.20f,
                dayIncome = 45.80f,
                dayRatePercent = 0.031f,
                iconRes = R.drawable.ic_shield,
                iconBackgroundColor = ContextCompat.getColor(this, R.color.fixed_green)
            ),
            Holding(
                id = 3,
                name = "多元混合优选",
                riskLevel = RiskLevel.MID,
                amount = 48621.38f,
                dayIncome = 38.46f,
                dayRatePercent = 0.079f,
                iconRes = R.drawable.ic_pie,
                iconBackgroundColor = ContextCompat.getColor(this, R.color.equity_amber)
            ),
            Holding(
                id = 4,
                name = "进取股票基金",
                riskLevel = RiskLevel.MID_HIGH,
                amount = 35018.00f,
                dayIncome = 31.78f,
                dayRatePercent = 0.091f,
                iconRes = R.drawable.ic_trending,
                iconBackgroundColor = ContextCompat.getColor(this, R.color.brand_primary)
            )
        )
    }

    private fun initRecyclerView() {
        adapter = HoldingsAdapter()
        binding.rvHoldings.layoutManager = LinearLayoutManager(this)
        binding.rvHoldings.adapter = adapter
        applySort()
    }

    private fun initAssetCard() {
        renderAssetSensitiveInfo()

        binding.btnEye.setOnClickListener {
            masked = !masked
            renderAssetSensitiveInfo()
        }

        binding.btnBell.setOnClickListener {
            Toast.makeText(this, "暂无新的资产通知", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderAssetSensitiveInfo() {
        binding.ivEye.setImageResource(
            if (masked) R.drawable.ic_eye_off else R.drawable.ic_eye
        )

        binding.tvTotalAmount.text = if (masked) {
            "¥ ******"
        } else {
            "¥ " + formatAmount(totalAmount)
        }

        binding.tvYesterdayIncome.text = if (masked) {
            "****"
        } else {
            "+¥" + formatAmount(yesterdayIncome)
        }

        binding.tvCumulativeRate.text = String.format(
            Locale.US,
            "%+.2f%%",
            cumulativeRate
        )

        binding.tvCashAmount.text = if (masked) "¥ ****" else "¥ " + formatAmount(cashAmount)
        binding.tvFixedAmount.text = if (masked) "¥ ****" else "¥ " + formatAmount(fixedAmount)
        binding.tvEquityAmount.text = if (masked) "¥ ****" else "¥ " + formatAmount(equityAmount)

        binding.donutChart.setCenter(
            "总资产",
            if (masked) "¥ ******" else "¥ " + formatAmount(totalAmount)
        )

        adapter.masked = masked
    }

    private fun initCharts() {
        binding.tab7Day.setOnClickListener {
            if (!period7Day) {
                period7Day = true
                updatePeriodTabs()
                binding.lineChart.setData(buildChartPoints(7, weekValues.toList()))
            }
        }
        binding.tab1Month.setOnClickListener {
            if (period7Day) {
                period7Day = false
                updatePeriodTabs()
                binding.lineChart.setData(buildChartPoints(30, monthValues.toList()))
            }
        }

        updatePeriodTabs()
        binding.lineChart.setData(buildChartPoints(7, weekValues.toList()))

        val segments = listOf(
            DonutChartView.Segment(18.5f, ContextCompat.getColor(this, R.color.cash_blue)),
            DonutChartView.Segment(52.3f, ContextCompat.getColor(this, R.color.fixed_green)),
            DonutChartView.Segment(29.2f, ContextCompat.getColor(this, R.color.equity_amber))
        )
        binding.donutChart.setData(segments)
        binding.donutChart.setCenter(
            "总资产",
            if (masked) "¥ ******" else "¥ " + formatAmount(totalAmount)
        )

        binding.tvCashPercent.text = "18.5%"
        binding.tvFixedPercent.text = "52.3%"
        binding.tvEquityPercent.text = "29.2%"
    }

    private fun updatePeriodTabs() {
        binding.tab7Day.isSelected = period7Day
        binding.tab1Month.isSelected = !period7Day
    }

    private fun buildChartPoints(days: Int, values: List<Float>): List<ChartPoint> {
        val labels = recentDateLabels(days)
        return values.mapIndexed { index, value ->
            ChartPoint(labels[index], value)
        }
    }

    private fun recentDateLabels(days: Int): List<String> {
        val formatter = SimpleDateFormat("MM/dd", Locale.US)
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -(days - 1))
        return List(days) {
            val label = formatter.format(calendar.time)
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            label
        }
    }

    private fun initQuickActions() {
        binding.actionTransferIn.setOnClickListener {
            Toast.makeText(this, "进入转入流程", Toast.LENGTH_SHORT).show()
        }
        binding.actionTransferOut.setOnClickListener {
            Toast.makeText(this, "进入转出流程", Toast.LENGTH_SHORT).show()
        }
        binding.actionPlan.setOnClickListener {
            Toast.makeText(this, "查看定投计划", Toast.LENGTH_SHORT).show()
        }
        binding.actionBill.setOnClickListener {
            Toast.makeText(this, "打开收益账单", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initSort() {
        binding.sortTabIncome.setOnClickListener {
            if (sortKey == SortKey.INCOME) {
                sortAscending = !sortAscending
            } else {
                sortKey = SortKey.INCOME
                sortAscending = false
            }
            applySort()
        }

        binding.sortTabAmount.setOnClickListener {
            if (sortKey == SortKey.AMOUNT) {
                sortAscending = !sortAscending
            } else {
                sortKey = SortKey.AMOUNT
                sortAscending = false
            }
            applySort()
        }
    }

    private fun applySort() {
        val sorted = when (sortKey) {
            SortKey.INCOME -> holdings.sortedByDescending { it.dayIncome }
            SortKey.AMOUNT -> holdings.sortedByDescending { it.amount }
        }
        val result = if (sortAscending) sorted.reversed() else sorted
        adapter.submitList(result)
        updateSortTabs()
    }

    private fun updateSortTabs() {
        binding.sortTabIncome.isSelected = sortKey == SortKey.INCOME
        binding.sortTabAmount.isSelected = sortKey == SortKey.AMOUNT

        binding.ivSortIncomeArrow.visibility =
            if (sortKey == SortKey.INCOME) View.VISIBLE else View.INVISIBLE
        binding.ivSortAmountArrow.visibility =
            if (sortKey == SortKey.AMOUNT) View.VISIBLE else View.INVISIBLE

        val rotation = if (sortAscending) 0f else 180f
        binding.ivSortIncomeArrow.rotation = rotation
        binding.ivSortAmountArrow.rotation = rotation
    }

    private fun formatAmount(value: Float): String =
        String.format(Locale.US, "%,.2f", value)
}
```

编译运行后，默认展示近 7 日收益曲线与资产分布动画；点击眼睛可联动隐藏/显示所有金额，切换「近 7 日 / 近 1 月」会重绘走势，持仓区可按收益或金额排序，并支持在当前维度上再次点击切换升序/降序。