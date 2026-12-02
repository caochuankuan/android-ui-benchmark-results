设计思路：页面采用“深海蓝 + 青绿色收益色”的金融仪表盘风格，以大圆角卡片、层级化数字和充足留白建立专业且轻盈的视觉秩序。顶部突出总资产与收益信息，中部通过折线图和环形图呈现趋势与资产结构，底部使用高密度但清晰的持仓列表承载核心数据。所有金额、收益和排序均使用 Mock 数据驱动，并通过 ViewBinding 管理交互状态。

> 以下代码默认包名为 `com.example.assetdashboard`，需要在模块 `build.gradle` 中启用 `viewBinding`，并依赖 `ConstraintLayout`、`RecyclerView`。

---

## `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="colorPrimary">#153B5B</color>
    <color name="colorPrimaryDark">#0C2941</color>
    <color name="colorAccent">#20B798</color>

    <color name="pageBackground">#F5F8FA</color>
    <color name="surfaceWhite">#FFFFFF</color>
    <color name="textPrimary">#162B3A</color>
    <color name="textSecondary">#71808C</color>
    <color name="textTertiary">#A7B2B9</color>
    <color name="dividerColor">#E8EEF1</color>

    <color name="positiveColor">#18A77F</color>
    <color name="negativeColor">#EA6B68</color>
    <color name="warningColor">#E7A348</color>

    <color name="cashColor">#25B89A</color>
    <color name="fixedColor">#4D89D8</color>
    <color name="equityColor">#EF9A55</color>

    <color name="riskLowBg">#E8F7F1</color>
    <color name="riskLowText">#198966</color>
    <color name="riskMediumBg">#FFF3DF</color>
    <color name="riskMediumText">#BD781C</color>
    <color name="riskHighBg">#FDE9E8</color>
    <color name="riskHighText">#D65754</color>
</resources>
```

---

## `res/drawable/bg_asset_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="24dp" />
    <gradient
        android:angle="135"
        android:endColor="#235C7D"
        android:startColor="#102F4D" />
</shape>
```

---

## `res/drawable/bg_surface_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surfaceWhite" />
    <corners android:radius="18dp" />
</shape>
```

---

## `res/drawable/bg_circle_icon.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#EFF6F7" />
    <corners android:radius="20dp" />
</shape>
```

---

## `res/drawable/bg_tab_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#E5F6F1" />
    <corners android:radius="16dp" />
</shape>
```

---

## `res/drawable/bg_risk_low.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/riskLowBg" />
    <corners android:radius="6dp" />
</shape>
```

---

## `res/drawable/bg_risk_medium.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/riskMediumBg" />
    <corners android:radius="6dp" />
</shape>
```

---

## `res/drawable/bg_risk_high.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/riskHighBg" />
    <corners android:radius="6dp" />
</shape>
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
    android:background="@color/pageBackground"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:fillViewport="true"
        android:clipToPadding="false"
        android:paddingBottom="28dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="20dp"
            android:paddingTop="22dp"
            android:paddingEnd="20dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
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
                        android:text="我的资产"
                        android:textColor="@color/textPrimary"
                        android:textSize="26sp"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="5dp"
                        android:text="让每一份财富持续增长"
                        android:textColor="@color/textSecondary"
                        android:textSize="13sp" />
                </LinearLayout>

                <TextView
                    android:id="@+id/notificationButton"
                    android:layout_width="42dp"
                    android:layout_height="42dp"
                    android:background="@drawable/bg_circle_icon"
                    android:gravity="center"
                    android:text="♧"
                    android:textColor="@color/colorPrimary"
                    android:textSize="24sp" />
            </LinearLayout>

            <androidx.cardview.widget.CardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="20dp"
                app:cardBackgroundColor="@android:color/transparent"
                app:cardCornerRadius="24dp"
                app:cardElevation="0dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_asset_card"
                    android:orientation="vertical"
                    android:padding="22dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="总资产"
                            android:textColor="#BFD4DF"
                            android:textSize="14sp" />

                        <TextView
                            android:id="@+id/eyeButton"
                            android:layout_width="40dp"
                            android:layout_height="34dp"
                            android:gravity="center"
                            android:text="◉"
                            android:textColor="#D9EDF1"
                            android:textSize="18sp" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/totalAssetText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="¥ 286,420.68"
                        android:textColor="@android:color/white"
                        android:textSize="31sp"
                        android:textStyle="bold" />

                    <View
                        android:layout_width="match_parent"
                        android:layout_height="1dp"
                        android:layout_marginTop="20dp"
                        android:alpha="0.22"
                        android:background="@android:color/white" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="16dp"
                        android:orientation="horizontal">

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="昨日收益"
                                android:textColor="#BFD4DF"
                                android:textSize="12sp" />

                            <TextView
                                android:id="@+id/yesterdayProfitText"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="6dp"
                                android:text="+¥ 328.45"
                                android:textColor="#72E0B8"
                                android:textSize="18sp"
                                android:textStyle="bold" />
                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="累计收益率"
                                android:textColor="#BFD4DF"
                                android:textSize="12sp" />

                            <TextView
                                android:id="@+id/totalRateText"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="6dp"
                                android:text="+8.62%"
                                android:textColor="#72E0B8"
                                android:textSize="18sp"
                                android:textStyle="bold" />
                        </LinearLayout>
                    </LinearLayout>
                </LinearLayout>
            </androidx.cardview.widget.CardView>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="22dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="收益走势"
                    android:textColor="@color/textPrimary"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tabSevenDays"
                    android:layout_width="52dp"
                    android:layout_height="32dp"
                    android:background="@drawable/bg_tab_selected"
                    android:gravity="center"
                    android:text="近7日"
                    android:textColor="@color/positiveColor"
                    android:textSize="12sp" />

                <TextView
                    android:id="@+id/tabOneMonth"
                    android:layout_width="52dp"
                    android:layout_height="32dp"
                    android:layout_marginStart="6dp"
                    android:gravity="center"
                    android:text="近1月"
                    android:textColor="@color/textSecondary"
                    android:textSize="12sp" />
            </LinearLayout>

            <com.example.assetdashboard.ProfitChartView
                android:id="@+id/profitChart"
                android:layout_width="match_parent"
                android:layout_height="190dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_surface_card" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="20dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="资产分布"
                    android:textColor="@color/textPrimary"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="实时估值"
                    android:textColor="@color/textTertiary"
                    android:textSize="12sp" />
            </LinearLayout>

            <androidx.cardview.widget.CardView
                android:layout_width="match_parent"
                android:layout_height="180dp"
                android:layout_marginTop="12dp"
                app:cardBackgroundColor="@color/surfaceWhite"
                app:cardCornerRadius="18dp"
                app:cardElevation="0dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:padding="18dp">

                    <com.example.assetdashboard.AssetDonutView
                        android:id="@+id/assetDonut"
                        android:layout_width="145dp"
                        android:layout_height="145dp" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="18dp"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="资产配置"
                            android:textColor="@color/textSecondary"
                            android:textSize="12sp" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="3dp"
                            android:text="稳健均衡型"
                            android:textColor="@color/textPrimary"
                            android:textSize="16sp"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="15dp"
                            android:text="● 现金          25%"
                            android:textColor="@color/cashColor"
                            android:textSize="13sp" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:text="● 固收          45%"
                            android:textColor="@color/fixedColor"
                            android:textSize="13sp" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:text="● 权益          30%"
                            android:textColor="@color/equityColor"
                            android:textSize="13sp" />
                    </LinearLayout>
                </LinearLayout>
            </androidx.cardview.widget.CardView>

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="22dp"
                android:text="快捷服务"
                android:textColor="@color/textPrimary"
                android:textSize="18sp"
                android:textStyle="bold" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/transferInButton"
                    android:layout_width="0dp"
                    android:layout_height="70dp"
                    android:layout_marginEnd="5dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_surface_card"
                    android:gravity="center"
                    android:text="＋\n转入"
                    android:textColor="@color/textPrimary"
                    android:textSize="13sp" />

                <TextView
                    android:id="@+id/transferOutButton"
                    android:layout_width="0dp"
                    android:layout_height="70dp"
                    android:layout_marginStart="5dp"
                    android:layout_marginEnd="5dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_surface_card"
                    android:gravity="center"
                    android:text="↗\n转出"
                    android:textColor="@color/textPrimary"
                    android:textSize="13sp" />

                <TextView
                    android:id="@+id/planButton"
                    android:layout_width="0dp"
                    android:layout_height="70dp"
                    android:layout_marginStart="5dp"
                    android:layout_marginEnd="5dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_surface_card"
                    android:gravity="center"
                    android:text="◷\n定投计划"
                    android:textColor="@color/textPrimary"
                    android:textSize="13sp" />

                <TextView
                    android:id="@+id/billButton"
                    android:layout_width="0dp"
                    android:layout_height="70dp"
                    android:layout_marginStart="5dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_surface_card"
                    android:gravity="center"
                    android:text="▤\n收益账单"
                    android:textColor="@color/textPrimary"
                    android:textSize="13sp" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="我的持仓"
                    android:textColor="@color/textPrimary"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/sortYieldButton"
                    android:layout_width="64dp"
                    android:layout_height="32dp"
                    android:background="@drawable/bg_tab_selected"
                    android:gravity="center"
                    android:text="按收益"
                    android:textColor="@color/positiveColor"
                    android:textSize="12sp" />

                <TextView
                    android:id="@+id/sortAmountButton"
                    android:layout_width="64dp"
                    android:layout_height="32dp"
                    android:layout_marginStart="6dp"
                    android:gravity="center"
                    android:text="按金额"
                    android:textColor="@color/textSecondary"
                    android:textSize="12sp" />
            </LinearLayout>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/productRecyclerView"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:nestedScrollingEnabled="false"
                tools:itemCount="4"
                tools:listitem="@layout/item_product" />
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## `res/layout/item_product.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.cardview.widget.CardView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="10dp"
    app:cardBackgroundColor="@color/surfaceWhite"
    app:cardCornerRadius="16dp"
    app:cardElevation="0dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/productName"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:textColor="@color/textPrimary"
                android:textSize="15sp"
                android:textStyle="bold"
                tools:text="稳盈短债A" />

            <TextView
                android:id="@+id/riskTag"
                android:layout_width="wrap_content"
                android:layout_height="24dp"
                android:gravity="center"
                android:paddingStart="8dp"
                android:paddingEnd="8dp"
                android:textSize="11sp"
                tools:background="@drawable/bg_risk_low"
                tools:text="低风险"
                tools:textColor="@color/riskLowText" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:orientation="horizontal">

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="持有金额"
                    android:textColor="@color/textTertiary"
                    android:textSize="11sp" />

                <TextView
                    android:id="@+id/holdingAmount"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:textColor="@color/textPrimary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    tools:text="¥ 86,420.00" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="最新日收益"
                    android:textColor="@color/textTertiary"
                    android:textSize="11sp" />

                <TextView
                    android:id="@+id/dailyProfit"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:textColor="@color/positiveColor"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    tools:text="+¥ 86.42" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:gravity="end"
                android:orientation="vertical">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="收益率"
                    android:textColor="@color/textTertiary"
                    android:textSize="11sp" />

                <TextView
                    android:id="@+id/profitRate"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:textColor="@color/positiveColor"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    tools:text="+3.82%" />
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>
</androidx.cardview.widget.CardView>
```

---

## `ProfitChartView.kt`

```kotlin
package com.example.assetdashboard

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.max
import kotlin.math.min

class ProfitChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var values = listOf(120f, 165f, 142f, 215f, 198f, 260f, 328f)
    private var labels = listOf("06/01", "06/02", "06/03", "06/04", "06/05", "06/06", "06/07")

    fun setPeriod(month: Boolean) {
        if (month) {
            values = listOf(80f, 120f, 112f, 155f, 130f, 188f, 172f, 225f, 240f, 268f, 251f, 328f)
            labels = listOf("05/08", "05/10", "05/12", "05/14", "05/16", "05/18", "05/20", "05/22", "05/24", "05/26", "05/28", "05/30")
        } else {
            values = listOf(120f, 165f, 142f, 215f, 198f, 260f, 328f)
            labels = listOf("06/01", "06/02", "06/03", "06/04", "06/05", "06/06", "06/07")
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val left = 28f
        val right = width - 20f
        val top = 24f
        val bottom = height - 32f
        val maxValue = max(values.maxOrNull() ?: 1f, 1f)
        val stepX = (right - left) / (values.size - 1)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.rgb(232, 238, 241)

        for (index in 0..3) {
            val y = top + (bottom - top) * index / 3f
            canvas.drawLine(left, y, right, y, paint)
        }

        val path = Path()
        values.forEachIndexed { index, value ->
            val x = left + stepX * index
            val y = bottom - (value / maxValue) * (bottom - top)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        val fillPath = Path(path)
        fillPath.lineTo(right, bottom)
        fillPath.lineTo(left, bottom)
        fillPath.close()

        val gradient = LinearGradient(
            0f,
            top,
            0f,
            bottom,
            Color.argb(90, 32, 183, 152),
            Color.argb(5, 32, 183, 152),
            Shader.TileMode.CLAMP
        )
        paint.style = Paint.Style.FILL
        paint.shader = gradient
        canvas.drawPath(fillPath, paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = Color.rgb(24, 167, 127)
        canvas.drawPath(path, paint)

        paint.style = Paint.Style.FILL
        paint.textSize = 10f
        paint.color = Color.rgb(167, 178, 185)

        labels.forEachIndexed { index, label ->
            val x = left + stepX * index
            canvas.drawText(label, x - 15f, height - 10f, paint)
        }

        val lastX = left + stepX * (values.size - 1)
        val lastY = bottom - (values.last() / maxValue) * (bottom - top)
        paint.color = Color.WHITE
        canvas.drawCircle(lastX, lastY, 5f, paint)
        paint.color = Color.rgb(24, 167, 127)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawCircle(lastX, lastY, 5f, paint)
    }
}
```

---

## `AssetDonutView.kt`

```kotlin
package com.example.assetdashboard

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class AssetDonutView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = minOf(width, height).toFloat()
        val stroke = size * 0.15f
        val rect = RectF(
            stroke,
            stroke,
            size - stroke,
            size - stroke
        )

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.BUTT

        paint.color = Color.rgb(37, 184, 154)
        canvas.drawArc(rect, -90f, 90f, false, paint)

        paint.color = Color.rgb(77, 137, 216)
        canvas.drawArc(rect, 0f, 162f, false, paint)

        paint.color = Color.rgb(239, 154, 85)
        canvas.drawArc(rect, 162f, 108f, false, paint)

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.rgb(22, 43, 58)
        paint.textSize = size * 0.16f
        canvas.drawText("¥28.6万", size / 2f, size / 2f + 5f, paint)

        paint.color = Color.rgb(113, 128, 140)
        paint.textSize = size * 0.085f
        canvas.drawText("总资产", size / 2f, size / 2f + 25f, paint)
    }
}
```

---

## `MainActivity.kt`

```kotlin
package com.example.assetdashboard

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.assetdashboard.databinding.ActivityMainBinding
import com.example.assetdashboard.databinding.ItemProductBinding
import java.util.Locale

data class Product(
    val name: String,
    val risk: String,
    val amount: Double,
    val dailyProfit: Double,
    val rate: Double
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ProductAdapter

    private val products = mutableListOf(
        Product("稳盈短债 A", "低风险", 86420.00, 86.42, 3.82),
        Product("安心固收 90 天", "低风险", 102800.00, 125.60, 4.26),
        Product("成长精选混合", "中风险", 58600.68, -42.18, -1.24),
        Product("科技先锋股票", "高风险", 18600.00, 158.61, 8.56)
    )

    private var isAmountVisible = true
    private var sortByYield = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupChart()
        setupProducts()
        setupActions()
    }

    private fun setupChart() {
        binding.tabSevenDays.setOnClickListener {
            binding.profitChart.setPeriod(false)
            selectPeriod(true)
        }

        binding.tabOneMonth.setOnClickListener {
            binding.profitChart.setPeriod(true)
            selectPeriod(false)
        }
    }

    private fun selectPeriod(sevenDays: Boolean) {
        val selectedColor = Color.rgb(229, 246, 241)
        val activeTextColor = Color.rgb(24, 167, 127)

        binding.tabSevenDays.setBackgroundColor(
            if (sevenDays) selectedColor else Color.TRANSPARENT
        )
        binding.tabOneMonth.setBackgroundColor(
            if (!sevenDays) selectedColor else Color.TRANSPARENT
        )
        binding.tabSevenDays.setTextColor(
            if (sevenDays) activeTextColor else Color.rgb(113, 128, 140)
        )
        binding.tabOneMonth.setTextColor(
            if (!sevenDays) activeTextColor else Color.rgb(113, 128, 140)
        )
    }

    private fun setupProducts() {
        adapter = ProductAdapter(products)
        binding.productRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.productRecyclerView.adapter = adapter
        sortProducts()
    }

    private fun setupActions() {
        binding.eyeButton.setOnClickListener {
            isAmountVisible = !isAmountVisible
            binding.totalAssetText.text =
                if (isAmountVisible) "¥ 286,420.68" else "¥ ******.**"
            binding.eyeButton.text = if (isAmountVisible) "◉" else "◎"
        }

        binding.sortYieldButton.setOnClickListener {
            sortByYield = true
            sortProducts()
            updateSortState()
        }

        binding.sortAmountButton.setOnClickListener {
            sortByYield = false
            sortProducts()
            updateSortState()
        }

        binding.transferInButton.setOnClickListener {
            showMessage("打开转入页面")
        }
        binding.transferOutButton.setOnClickListener {
            showMessage("打开转出页面")
        }
        binding.planButton.setOnClickListener {
            showMessage("打开定投计划")
        }
        binding.billButton.setOnClickListener {
            showMessage("打开收益账单")
        }
        binding.notificationButton.setOnClickListener {
            showMessage("暂无新的资产提醒")
        }
    }

    private fun sortProducts() {
        val sorted = if (sortByYield) {
            products.sortedByDescending { it.rate }
        } else {
            products.sortedByDescending { it.amount }
        }
        adapter.submitList(sorted)
    }

    private fun updateSortState() {
        val selectedColor = Color.rgb(229, 246, 241)
        val activeTextColor = Color.rgb(24, 167, 127)
        val normalTextColor = Color.rgb(113, 128, 140)

        binding.sortYieldButton.setBackgroundColor(
            if (sortByYield) selectedColor else Color.TRANSPARENT
        )
        binding.sortAmountButton.setBackgroundColor(
            if (!sortByYield) selectedColor else Color.TRANSPARENT
        )
        binding.sortYieldButton.setTextColor(
            if (sortByYield) activeTextColor else normalTextColor
        )
        binding.sortAmountButton.setTextColor(
            if (!sortByYield) activeTextColor else normalTextColor
        )
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

class ProductAdapter(
    private var items: List<Product>
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(
        private val binding: ItemProductBinding
    )