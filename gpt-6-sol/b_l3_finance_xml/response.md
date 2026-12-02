页面采用浅色工作台与深色总资产卡片，重点突出资产金额，同时用青绿和珊瑚红区分正负收益。走势图和资产分布均由自定义 View 绘制，不依赖图表库；周期切换、金额脱敏和持仓排序会即时更新页面。下方代码使用 `com.example.wealthdashboard` 作为包名，项目需启用 ViewBinding，并包含 AndroidX ConstraintLayout 依赖。

```kotlin
// app/build.gradle.kts 中需要的配置
android {
    namespace = "com.example.wealthdashboard"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
}
```

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#F5F7F6</color>
    <color name="surface">#FFFFFF</color>
    <color name="ink">#172B30</color>
    <color name="secondary_text">#718085</color>
    <color name="asset_background">#173E43</color>
    <color name="positive">#16876F</color>
    <color name="positive_light">#B8F2DF</color>
    <color name="negative">#D75D55</color>
    <color name="cash">#4281B8</color>
    <color name="fixed_income">#2E9D84</color>
    <color name="equity">#E5A657</color>
    <color name="line">#E9EEEC</color>
    <color name="soft_background">#F1F5F3</color>
</resources>
```

### `res/drawable/bg_asset_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/asset_background" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_surface.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface" />
    <corners android:radius="16dp" />
</shape>
```

### `res/drawable/bg_soft.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/soft_background" />
    <corners android:radius="10dp" />
</shape>
```

### `res/drawable/bg_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/asset_background" />
    <corners android:radius="10dp" />
</shape>
```

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_background"
    android:fillViewport="true"
    android:clipToPadding="false"
    tools:context=".MainActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingStart="20dp"
        android:paddingEnd="20dp"
        android:paddingBottom="32dp">

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="28dp"
            android:layout_marginBottom="20dp"
            android:text="我的资产"
            android:textColor="@color/ink"
            android:textSize="26sp"
            android:textStyle="bold" />

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_asset_card"
            android:padding="22dp">

            <TextView
                android:id="@+id/totalLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="总资产（元）"
                android:textColor="#B9D2D1"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageButton
                android:id="@+id/visibilityButton"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:layout_marginStart="6dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="隐藏金额"
                android:padding="8dp"
                android:src="@android:drawable/ic_menu_view"
                android:tint="#D4E7E4"
                app:layout_constraintBottom_toBottomOf="@id/totalLabel"
                app:layout_constraintStart_toEndOf="@id/totalLabel"
                app:layout_constraintTop_toTopOf="@id/totalLabel" />

            <TextView
                android:id="@+id/totalAmount"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="19dp"
                android:fontFamily="sans-serif-medium"
                android:textColor="@android:color/white"
                android:textSize="36sp"
                android:textStyle="bold"
                tools:text="¥ 100,000.00"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/totalLabel" />

            <View
                android:id="@+id/cardDivider"
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_marginTop="25dp"
                android:background="#396065"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/totalAmount" />

            <TextView
                android:id="@+id/yesterdayLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="19dp"
                android:text="昨日收益"
                android:textColor="#B9D2D1"
                android:textSize="12sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/cardDivider" />

            <TextView
                android:id="@+id/yesterdayValue"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:textSize="18sp"
                android:textStyle="bold"
                tools:text="+¥ 4.73"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/yesterdayLabel" />

            <TextView
                android:id="@+id/returnLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="累计收益率"
                android:textColor="#B9D2D1"
                android:textSize="12sp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/yesterdayLabel" />

            <TextView
                android:id="@+id/returnValue"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:textSize="18sp"
                android:textStyle="bold"
                tools:text="+6.28%"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/returnLabel" />

        </androidx.constraintlayout.widget.ConstraintLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="18dp"
            android:background="@drawable/bg_surface"
            android:orientation="horizontal"
            android:paddingTop="16dp"
            android:paddingBottom="16dp">

            <LinearLayout
                android:id="@+id/depositAction"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">
                <TextView
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_soft"
                    android:gravity="center"
                    android:text="＋"
                    android:textColor="@color/positive"
                    android:textSize="28sp" />
                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="转入"
                    android:textColor="@color/ink"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/withdrawAction"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">
                <TextView
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_soft"
                    android:gravity="center"
                    android:text="−"
                    android:textColor="@color/cash"
                    android:textSize="28sp" />
                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="转出"
                    android:textColor="@color/ink"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/planAction"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">
                <TextView
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_soft"
                    android:gravity="center"
                    android:text="↻"
                    android:textColor="@color/equity"
                    android:textSize="25sp" />
                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="定投计划"
                    android:textColor="@color/ink"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/billAction"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">
                <TextView
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_soft"
                    android:gravity="center"
                    android:text="≡"
                    android:textColor="@color/negative"
                    android:textSize="26sp" />
                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="收益账单"
                    android:textColor="@color/ink"
                    android:textSize="12sp" />
            </LinearLayout>
        </LinearLayout>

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
                android:text="收益走势"
                android:textColor="@color/ink"
                android:textSize="19sp"
                android:textStyle="bold" />
            <TextView
                android:id="@+id/weekTab"
                android:layout_width="56dp"
                android:layout_height="34dp"
                android:gravity="center"
                android:text="近 7 日"
                android:textSize="12sp" />
            <TextView
                android:id="@+id/monthTab"
                android:layout_width="56dp"
                android:layout_height="34dp"
                android:gravity="center"
                android:text="近 1 月"
                android:textSize="12sp" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:background="@drawable/bg_surface"
            android:orientation="vertical"
            android:padding="18dp">

            <com.example.wealthdashboard.TrendChartView
                android:id="@+id/trendChart"
                android:layout_width="match_parent"
                android:layout_height="170dp" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal">
                <TextView
                    android:id="@+id/chartStart"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:textColor="@color/secondary_text"
                    android:textSize="11sp"
                    tools:text="周一" />
                <TextView
                    android:id="@+id/chartEnd"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:textColor="@color/secondary_text"
                    android:textSize="11sp"
                    tools:text="周日" />
            </LinearLayout>
        </LinearLayout>

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="26dp"
            android:layout_marginBottom="12dp"
            android:text="资产分布"
            android:textColor="@color/ink"
            android:textSize="19sp"
            android:textStyle="bold" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_surface"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:padding="18dp">

            <com.example.wealthdashboard.DistributionView
                android:id="@+id/distributionChart"
                android:layout_width="138dp"
                android:layout_height="138dp" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/cashLegend"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:drawableStart="@drawable/dot_cash"
                    android:drawablePadding="9dp"
                    android:textColor="@color/ink"
                    android:textSize="13sp"
                    tools:text="现金    38%" />
                <TextView
                    android:id="@+id/fixedLegend"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="17dp"
                    android:drawableStart="@drawable/dot_fixed"
                    android:drawablePadding="9dp"
                    android:textColor="@color/ink"
                    android:textSize="13sp"
                    tools:text="固收    44%" />
                <TextView
                    android:id="@+id/equityLegend"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="17dp"
                    android:drawableStart="@drawable/dot_equity"
                    android:drawablePadding="9dp"
                    android:textColor="@color/ink"
                    android:textSize="13sp"
                    tools:text="权益    18%" />
            </LinearLayout>
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="26dp"
            android:layout_marginBottom="12dp"
            android:gravity="center_vertical"
            android:orientation="horizontal">
            <TextView
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:text="我的持仓"
                android:textColor="@color/ink"
                android:textSize="19sp"
                android:textStyle="bold" />
            <TextView
                android:id="@+id/sortButton"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:background="@drawable/bg_soft"
                android:gravity="center"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                android:textColor="@color/ink"
                android:textSize="12sp"
                tools:text="按金额排序 ↓" />
        </LinearLayout>

        <LinearLayout
            android:id="@+id/holdingsContainer"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            tools:ignore="UselessLeaf" />

    </LinearLayout>
</ScrollView>
```

### `res/drawable/dot_cash.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size android:width="9dp" android:height="9dp" />
    <solid android:color="@color/cash" />
</shape>
```

### `res/drawable/dot_fixed.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size android:width="9dp" android:height="9dp" />
    <solid android:color="@color/fixed_income" />
</shape>
```

### `res/drawable/dot_equity.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size android:width="9dp" android:height="9dp" />
    <solid android:color="@color/equity" />
</shape>
```

### `res/layout/item_holding.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="@drawable/bg_surface"
    android:padding="18dp">

    <TextView
        android:id="@+id/productName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginEnd="10dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/ink"
        android:textSize="15sp"
        android:textStyle="bold"
        tools:text="稳盈优选债券 A"
        app:layout_constraintEnd_toStartOf="@id/riskLabel"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/riskLabel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_soft"
        android:paddingStart="8dp"
        android:paddingTop="4dp"
        android:paddingEnd="8dp"
        android:paddingBottom="4dp"
        android:textColor="@color/secondary_text"
        android:textSize="10sp"
        tools:text="中低风险"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/amountLabel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="21dp"
        android:text="持有金额"
        android:textColor="@color/secondary_text"
        android:textSize="11sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/productName" />

    <TextView
        android:id="@+id/dailyLabel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="最新日收益"
        android:textColor="@color/secondary_text"
        android:textSize="11sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/amountLabel" />

    <TextView
        android:id="@+id/amountValue"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:textColor="@color/ink"
        android:textSize="17sp"
        android:textStyle="bold"
        tools:text="¥ 26,500.00"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/amountLabel" />

    <TextView
        android:id="@+id/dailyValue"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textSize="16sp"
        android:textStyle="bold"
        tools:text="+¥ 2.26"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/amountValue" />

    <TextView
        android:id="@+id/yieldValue"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="11dp"
        android:textSize="11sp"
        tools:text="持有收益率 +4.82%"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/dailyValue" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `java/com/example/wealthdashboard/WealthCharts.kt`

```kotlin
package com.example.wealthdashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.min

class TrendChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var values: List<Float> = emptyList()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val lineColor = ContextCompat.getColor(context, R.color.positive)
    private val gridColor = ContextCompat.getColor(context, R.color.line)

    fun setValues(newValues: List<Float>) {
        values = newValues.toList()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.size < 2) return

        val left = dp(4f)
        val right = width - dp(4f)
        val top = dp(12f)
        val bottom = height - dp(15f)
        val chartHeight = bottom - top

        paint.shader = null
        paint.color = gridColor
        paint.strokeWidth = dp(1f)
        for (fraction in listOf(0f, 0.5f, 1f)) {
            val y = top + chartHeight * fraction
            canvas.drawLine(left, y, right, y, paint)
        }

        val minimum = minOf(0f, values.minOrNull() ?: 0f)
        val maximum = maxOf(0f, values.maxOrNull() ?: 0f)
        val range = (maximum - minimum).takeIf { it > 0f } ?: 1f
        val points = values.mapIndexed { index, value ->
            val x = left + (right - left) * index / (values.size - 1)
            val y = bottom - (value - minimum) / range * chartHeight
            x to y
        }

        val line = Path().apply {
            moveTo(points.first().first, points.first().second)
            for (index in 1 until points.size) {
                val previous = points[index - 1]
                val current = points[index]
                val middleX = (previous.first + current.first) / 2f
                cubicTo(
                    middleX, previous.second,
                    middleX, current.second,
                    current.first, current.second
                )
            }
        }

        val fill = Path(line).apply {
            lineTo(points.last().first, bottom)
            lineTo(points.first().first, bottom)
            close()
        }

        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            0f, top, 0f, bottom,
            intArrayOf(Color.argb(105, 46, 157, 132), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(fill, paint)

        paint.shader = null
        paint.color = lineColor
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(2.5f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(line, paint)

        paint.style = Paint.Style.FILL
        val last = points.last()
        paint.color = Color.WHITE
        canvas.drawCircle(last.first, last.second, dp(5.5f), paint)
        paint.color = lineColor
        canvas.drawCircle(last.first, last.second, dp(3.5f), paint)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}

class DistributionView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var portions = listOf(0.38f, 0.436f, 0.184f)
    private var centerText = "100%"
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val colors = listOf(
        R.color.cash, R.color.fixed_income, R.color.equity
    ).map { ContextCompat.getColor(context, it) }

    fun setDistribution(values: List<Float>, label: String) {
        require(values.size == 3)
        portions = values.toList()
        centerText = label
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        val stroke = dp(18f)
        val radius = (size - stroke) / 2f
        val cx = width / 2f
        val cy = height / 2f
        val bounds = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.BUTT
        var startAngle = -90f
        portions.forEachIndexed { index, portion ->
            val sweep = portion * 360f
            paint.color = colors[index]
            canvas.drawArc(bounds, startAngle + 1.5f, sweep - 3f, false, paint)
            startAngle += sweep
        }

        paint.style = Paint.Style.FILL
        paint.color = ContextCompat.getColor(context, R.color.secondary_text)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = dp(10f)
        canvas.drawText("资产配置", cx, cy - dp(3f), paint)

        paint.color = ContextCompat.getColor(context, R.color.ink)
        paint.textSize = dp(16f)
        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
        canvas.drawText(centerText, cx, cy + dp(18f), paint)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
```

### `java/com/example/wealthdashboard/MainActivity.kt`

```kotlin
package com.example.wealthdashboard

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.wealthdashboard.databinding.ActivityMainBinding
import com.example.wealthdashboard.databinding.ItemHoldingBinding
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var amountsVisible = true
    private var showingWeek = true
    private var sortByAmount = true

    private enum class Category { CASH, FIXED, EQUITY }

    private data class Holding(
        val name: String,
        val risk: String,
        val category: Category,
        val amount: Double,
        val dailyReturn: Double,
        val yieldPercent: Double
    )

    private val holdings = listOf(
        Holding("灵活现金管理", "低风险", Category.CASH, 38000.0, 5.02, 2.16),
        Holding("稳盈优选债券 A", "中低风险", Category.FIXED, 26500.0, 2.26, 4.82),
        Holding("成长精选混合", "中高风险", Category.EQUITY, 18400.0, -3.70, -1.32),
        Holding("安心中短债", "中低风险", Category.FIXED, 17100.0, 1.15, 3.14)
    )

    private val weekTrend = listOf(1.2f, 3.8f, 2.7f, 5.1f, 4.0f, 6.4f, 4.73f)
    private val monthTrend = listOf(
        1.1f, 2.4f, 1.8f, -0.5f, 2.1f, 3.3f, 2.6f, 4.2f, 3.7f, 2.0f,
        1.4f, 3.0f, 4.8f, 3.5f, 5.2f, 4.4f, 2.9f, 3.6f, 5.7f, 4.6f,
        3.1f, 4.0f, 6.2f, 5.5f, 3.8f, 4.9f, 6.7f, 5.8f, 4.1f, 4.73f
    )

    private val currency = NumberFormat.getNumberInstance(Locale.CHINA).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = ContextCompat.getColor(this, R.color.page_background)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        binding.visibilityButton.setOnClickListener {
            amountsVisible = !amountsVisible
            renderAssetSummary()
            renderDistribution()
            renderHoldings()
        }
        binding.weekTab.setOnClickListener {
            showingWeek = true
            renderTrend()
        }
        binding.monthTab.setOnClickListener {
            showingWeek = false
            renderTrend()
        }
        binding.sortButton.setOnClickListener {
            sortByAmount = !sortByAmount
            renderHoldings()
        }

        listOf(
            binding.depositAction to "转入",
            binding.withdrawAction to "转出",
            binding.planAction to "定投计划",
            binding.billAction to "收益账单"
        ).forEach { (view, title) ->
            view.setOnClickListener {
                Toast.makeText(this, "$title 功能待接入", Toast.LENGTH_SHORT).show()
            }
        }

        renderAssetSummary()
        renderTrend()
        renderDistribution()
        renderHoldings()
    }

    private fun renderAssetSummary() {
        val total = holdings.sumOf { it.amount }
        val daily = holdings.sumOf { it.dailyReturn }
        val initialCost = 94090.0
        val cumulativeYield = (total - initialCost) / initialCost * 100

        binding.totalAmount.text = money(total)
        binding.yesterdayValue.text = signedMoney(daily)
        binding.returnValue.text = signedPercent(cumulativeYield)
        binding.yesterdayValue.setTextColor(assetReturnColor(daily))
        binding.returnValue.setTextColor(assetReturnColor(cumulativeYield))
        binding.visibilityButton.contentDescription =
            if (amountsVisible) "隐藏金额" else "显示金额"
        binding.visibilityButton.alpha = if (amountsVisible) 1f else 0.55f
    }

    private fun renderTrend() {
        binding.trendChart.setValues(if (showingWeek) weekTrend else monthTrend)
        binding.chartStart.text = if (showingWeek) "6 天前" else "30 天前"
        binding.chartEnd.text = "今天"
        styleTab(binding.weekTab, showingWeek)
        styleTab(binding.monthTab, !showingWeek)
    }

    private fun styleTab(tab: TextView, selected: Boolean) {
        tab.setBackgroundResource(if (selected) R.drawable.bg_selected else 0)
        tab.setTextColor(
            if (selected) Color.WHITE
            else ContextCompat.getColor(this, R.color.secondary_text)
        )
    }

    private fun renderDistribution() {
        val total = holdings.sumOf { it.amount }
        val cash = holdings.filter { it.category == Category.CASH }.sumOf { it.amount }
        val fixed = holdings.filter { it.category == Category.FIXED }.sumOf { it.amount }
        val equity = holdings.filter { it.category == Category.EQUITY }.sumOf { it.amount }

        binding.distributionChart.setDistribution(
            listOf(cash, fixed, equity).map { (it / total).toFloat() },
            if (amountsVisible) "100%" else "****"
        )
        binding.cashLegend.text = "现金    ${(cash / total * 100).roundToInt()}%"
        binding.fixedLegend.text = "固收    ${(fixed / total * 100).roundToInt()}%"
        binding.equityLegend.text = "权益    ${(equity / total * 100).roundToInt()}%"
    }

    private fun renderHoldings() {
        binding.sortButton.text =
            if (sortByAmount) "按金额排序 ↓" else "按收益排序 ↓"

        val sorted = if (sortByAmount) {
            holdings.sortedByDescending { it.amount }
        } else {
            holdings.sortedByDescending { it.dailyReturn }
        }

        binding.holdingsContainer.removeAllViews()
        sorted.forEachIndexed { index, holding ->
            val item = ItemHoldingBinding.inflate(
                layoutInflater, binding.holdingsContainer, false
            )
            item.productName.text = holding.name
            item.riskLabel.text = holding.risk
            item.amountValue.text = money(holding.amount)
            item.dailyValue.text = signedMoney(holding.dailyReturn)
            item.yieldValue.text = "持有收益率 ${signedPercent(holding.yieldPercent)}"

            item.dailyValue.setTextColor(returnColor(holding.dailyReturn))
            item.yieldValue.setTextColor(returnColor(holding.yieldPercent))

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            if (index > 0) {
                params.topMargin = (10 * resources.displayMetrics.density).roundToInt()
            }
            binding.holdingsContainer.addView(item.root, params)
        }
    }

    private fun money(value: Double): String =
        if (amountsVisible) "¥ ${currency.format(value)}" else "¥ ****"

    private fun signedMoney(value: Double): String {
        if (!amountsVisible) return "****"
        val sign = if (value >= 0) "+" else "−"
        return "$sign¥ ${currency.format(abs(value))}"
    }

    private fun signedPercent(value: Double): String {
        val sign = if (value >= 0) "+" else "−"
        return "$sign${String.format(Locale.CHINA, "%.2f", abs(value))}%"
    }

    private fun returnColor(value: Double): Int =
        ContextCompat.getColor(
            this, if (value >= 0) R.color.positive else R.color.negative
        )

    private fun assetReturnColor(value: Double): Int =
        ContextCompat.getColor(
            this, if (value >= 0) R.color.positive_light else R.color.negative
        )
}
```

这份实现将快捷入口保留为可点击的 Mock 入口，点击后会提示尚未接入业务流程；实际转入、转出等操作仍需对接对应页面或接口。