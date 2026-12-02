设计采用暖白底色搭配珊瑚橙强调色，让配送状态和预计送达时间成为页面视觉焦点。地图使用自定义 `View` 在 Canvas 上绘制街道、配送路线、商家、目的地和骑手位置，不依赖地图 SDK。页面以紧凑的圆角信息区块组织骑手信息与餐品明细，费用明细可展开，联系和打赏按钮均提供点击反馈。以下代码使用 ViewBinding 和 ConstraintLayout；请将 Kotlin 文件的包名与项目保持一致，并在模块中启用 ViewBinding、添加 ConstraintLayout 依赖。

**`res/values/colors.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_bg">#F5F6F4</color>
    <color name="surface">#FFFFFF</color>
    <color name="ink">#202824</color>
    <color name="muted">#858D87</color>
    <color name="line">#E9ECE8</color>
    <color name="accent">#F26B4F</color>
    <color name="accent_light">#FFF0EB</color>
    <color name="green">#43876C</color>
    <color name="green_light">#EAF3ED</color>
    <color name="map_base">#E8EFE7</color>
    <color name="map_road">#FAFBF8</color>
    <color name="map_road_edge">#D8E2D7</color>
    <color name="map_park">#D5E7D4</color>
    <color name="map_water">#D5E9E7</color>
</resources>
```

**`res/drawable/bg_card.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface" />
    <corners android:radius="16dp" />
</shape>
```

**`res/drawable/bg_accent_pill.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/accent_light" />
    <corners android:radius="20dp" />
</shape>
```

**`res/drawable/bg_green_pill.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/green_light" />
    <corners android:radius="20dp" />
</shape>
```

**`res/drawable/bg_food_thumb.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#F4E9DA" />
    <corners android:radius="10dp" />
</shape>
```

**`res/layout/activity_main.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_bg"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:paddingBottom="24dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical">

            <FrameLayout
                android:layout_width="match_parent"
                android:layout_height="250dp">

                <com.example.deliverytracking.TrackingMapView
                    android:id="@+id/trackingMap"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="36dp"
                    android:layout_gravity="top|start"
                    android:layout_marginStart="20dp"
                    android:layout_marginTop="18dp"
                    android:background="@drawable/bg_card"
                    android:elevation="3dp"
                    android:gravity="center"
                    android:paddingHorizontal="14dp"
                    android:text="‹    订单追踪"
                    android:textColor="@color/ink"
                    android:textSize="15sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/mapEta"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_gravity="bottom|start"
                    android:layout_marginStart="20dp"
                    android:layout_marginBottom="18dp"
                    android:background="@drawable/bg_card"
                    android:elevation="3dp"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="8dp"
                    android:text="骑手正在赶来"
                    android:textColor="@color/ink"
                    android:textSize="12sp" />

            </FrameLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="16dp"
                android:layout_marginTop="-2dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:orientation="vertical"
                android:padding="18dp">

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
                            android:id="@+id/statusTitle"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="骑手配送中"
                            android:textColor="@color/ink"
                            android:textSize="20sp"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="5dp"
                            android:text="餐品已取出，正在前往你的地址"
                            android:textColor="@color/muted"
                            android:textSize="13sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:gravity="end"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/etaText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="18 分钟"
                            android:textColor="@color/accent"
                            android:textSize="22sp"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="预计送达"
                            android:textColor="@color/muted"
                            android:textSize="11sp" />
                    </LinearLayout>
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/progressSteps"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="20dp"
                    android:orientation="horizontal" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="16dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="16dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="48dp"
                        android:layout_height="48dp"
                        android:background="@drawable/bg_accent_pill"
                        android:gravity="center"
                        android:text="林"
                        android:textColor="@color/accent"
                        android:textSize="20sp"
                        android:textStyle="bold" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="12dp"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/courierName"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="林师傅"
                            android:textColor="@color/ink"
                            android:textSize="16sp"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="骑手 · 已送达 1200+ 单"
                            android:textColor="@color/muted"
                            android:textSize="12sp" />
                    </LinearLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_green_pill"
                        android:paddingHorizontal="9dp"
                        android:paddingVertical="5dp"
                        android:text="★ 4.9"
                        android:textColor="@color/green"
                        android:textSize="12sp"
                        android:textStyle="bold" />
                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginVertical="14dp"
                    android:background="@color/line" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="40dp"
                    android:orientation="horizontal">

                    <Button
                        android:id="@+id/contactButton"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_marginEnd="6dp"
                        android:layout_weight="1"
                        android:backgroundTint="@color/green_light"
                        android:text="☎  联系骑手"
                        android:textAllCaps="false"
                        android:textColor="@color/green"
                        android:textSize="13sp" />

                    <Button
                        android:id="@+id/tipButton"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_marginStart="6dp"
                        android:layout_weight="1"
                        android:backgroundTint="@color/accent_light"
                        android:text="♡  打赏骑手"
                        android:textAllCaps="false"
                        android:textColor="@color/accent"
                        android:textSize="13sp" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="16dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="16dp">

                <TextView
                    android:id="@+id/storeName"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="禾风小馆"
                    android:textColor="@color/ink"
                    android:textSize="16sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:id="@+id/foodList"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:orientation="vertical" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="12dp"
                    android:background="@color/line" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="配送费"
                        android:textColor="@color/muted"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/deliveryFee"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="¥3.00"
                        android:textColor="@color/ink"
                        android:textSize="13sp" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="实付"
                        android:textColor="@color/ink"
                        android:textSize="14sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/totalPrice"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="¥56.00"
                        android:textColor="@color/ink"
                        android:textSize="18sp"
                        android:textStyle="bold" />
                </LinearLayout>

                <TextView
                    android:id="@+id/feeToggle"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:clickable="true"
                    android:focusable="true"
                    android:paddingVertical="4dp"
                    android:text="费用明细   ⌄"
                    android:textColor="@color/muted"
                    android:textSize="12sp" />

                <LinearLayout
                    android:id="@+id/feeDetails"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:visibility="gone">

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:paddingTop="8dp"
                        android:text="餐品小计                                      ¥53.00"
                        android:textColor="@color/muted"
                        android:textSize="12sp" />

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:paddingTop="6dp"
                        android:text="配送费                                          ¥3.00"
                        android:textColor="@color/muted"
                        android:textSize="12sp" />
                </LinearLayout>
            </LinearLayout>

        </LinearLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

**`MainActivity.kt`**
```kotlin
package com.example.deliverytracking

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.deliverytracking.databinding.ActivityMainBinding

data class FoodItem(
    val name: String,
    val specification: String,
    val quantity: Int,
    val price: Double,
    val color: Int
)

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var tipped = false
    private var feesExpanded = false

    private val items = listOf(
        FoodItem("招牌红烧牛肉饭", "微辣 · 米饭", 1, 26.0, Color.rgb(225, 153, 91)),
        FoodItem("香煎鸡腿排", "黑椒风味", 1, 16.0, Color.rgb(193, 126, 83)),
        FoodItem("清爽时蔬", "当季蔬菜", 1, 7.0, Color.rgb(118, 166, 112)),
        FoodItem("桂花酸梅汤", "常温 · 300ml", 1, 4.0, Color.rgb(164, 102, 103))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        renderProgress()
        renderFoodItems()
        bindInteractions()
    }

    private fun renderProgress() {
        val labels = listOf("已下单", "商家备餐", "配送中", "已送达")
        labels.forEachIndexed { index, label ->
            val column = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, dp(38), 1f)
            }
            val dot = TextView(this).apply {
                text = if (index < 3) "✓" else "4"
                gravity = Gravity.CENTER
                textSize = 10f
                setTextColor(Color.WHITE)
                background = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    setColor(color(if (index < 3) R.color.green else R.color.line))
                }
                layoutParams = LinearLayout.LayoutParams(dp(20), dp(20))
            }
            val text = TextView(this).apply {
                this.text = label
                textSize = 10f
                setTextColor(color(if (index < 3) R.color.green else R.color.muted))
                gravity = Gravity.CENTER
                setPadding(0, dp(4), 0, 0)
            }
            column.addView(dot)
            column.addView(text)
            binding.progressSteps.addView(column)
        }
    }

    private fun renderFoodItems() {
        items.forEach { item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(8), 0, dp(8))
            }
            val thumb = TextView(this).apply {
                text = "食"
                gravity = Gravity.CENTER
                textSize = 13f
                setTextColor(Color.WHITE)
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(item.color)
                    cornerRadius = dp(10).toFloat()
                }
                layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            }
            val description = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), 0, dp(8), 0)
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            }
            description.addView(TextView(this).apply {
                text = item.name
                textSize = 13f
                setTextColor(color(R.color.ink))
            })
            description.addView(TextView(this).apply {
                text = item.specification
                textSize = 11f
                setTextColor(color(R.color.muted))
                setPadding(0, dp(4), 0, 0)
            })
            val amount = TextView(this).apply {
                text = "×${item.quantity}    ¥${"%.2f".format(item.price)}"
                textSize = 12f
                setTextColor(color(R.color.ink))
            }
            row.addView(thumb)
            row.addView(description)
            row.addView(amount)
            binding.foodList.addView(row)
        }
    }

    private fun bindInteractions() {
        binding.contactButton.setOnClickListener {
            Toast.makeText(this, "正在为你联系林师傅", Toast.LENGTH_SHORT).show()
        }
        binding.tipButton.setOnClickListener {
            tipped = !tipped
            binding.tipButton.text = if (tipped) "♥  已打赏" else "♡  打赏骑手"
            Toast.makeText(
                this,
                if (tipped) "感谢你的心意" else "已取消打赏",
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.feeToggle.setOnClickListener {
            feesExpanded = !feesExpanded
            binding.feeDetails.visibility = if (feesExpanded) View.VISIBLE else View.GONE
            binding.feeToggle.text = if (feesExpanded) "费用明细   ⌃" else "费用明细   ⌄"
        }
    }

    private fun color(id: Int) = ContextCompat.getColor(this, id)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

class TrackingMapView(context: Context, attrs: android.util.AttributeSet? = null) :
    View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        paint.color = Color.rgb(232, 239, 231)
        canvas.drawRect(0f, 0f, w, h, paint)

        paint.color = Color.rgb(213, 231, 212)
        canvas.drawRoundRect(RectF(w * 0.02f, h * 0.12f, w * 0.29f, h * 0.39f), 24f, 24f, paint)
        canvas.drawRoundRect(RectF(w * 0.69f, h * 0.64f, w * 0.97f, h * 0.94f), 28f, 28f, paint)

        paint.color = Color.rgb(213, 233, 231)
        canvas.drawRoundRect(RectF(w * 0.76f, h * 0.08f, w * 1.08f, h * 0.27f), 28f, 28f, paint)

        paint.color = Color.rgb(216, 226, 215)
        val roads = listOf(
            RectF(-w * .1f, h * .47f, w * 1.1f, h * .55f),
            RectF(w * .38f, -h * .1f, w * .45f, h * 1.1f),
            RectF(w * .73f, -h * .1f, w * .80f, h * 1.1f)
        )
        roads.forEach { canvas.drawRect(it, paint) }

        paint.color = Color.rgb(250, 251, 248)
        roads.forEach {
            canvas.drawRect(
                it.left + dp(2), it.top + dp(2),
                it.right - dp(2), it.bottom - dp(2), paint
            )
        }

        paint.color = Color.rgb(250, 251, 248)
        val diagonal = Path().apply {
            moveTo(w * .05f, h * .79f)
            lineTo(w * .26f, h * .71f)
            lineTo(w * .57f, h * .82f)
            lineTo(w * .94f, h * .36f)
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(24).toFloat()
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawPath(diagonal, paint)

        paint.color = Color.rgb(216, 226, 215)
        paint.strokeWidth = dp(1).toFloat()
        canvas.drawPath(diagonal, paint)

        val route = Path().apply {
            moveTo(w * .17f, h * .73f)
            cubicTo(w * .36f, h * .48f, w * .57f, h * .91f, w * .82f, h * .40f)
        }
        paint.color = Color.rgb(242, 107, 79)
        paint.strokeWidth = dp(4).toFloat()
        paint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(dp(8).toFloat(), dp(6).toFloat()), 0f)
        canvas.drawPath(route, paint)
        paint.pathEffect = null
        paint.style = Paint.Style.FILL

        marker(canvas, w * .17f, h * .73f, Color.rgb(67, 135, 108), "店")
        marker(canvas, w * .82f, h * .40f, Color.rgb(242, 107, 79), "你")

        paint.color = Color.WHITE
        canvas.drawCircle(w * .52f, h * .67f, dp(13).toFloat(), paint)
        paint.color = Color.rgb(242, 107, 79)
        canvas.drawCircle(w * .52f, h * .67f, dp(8).toFloat(), paint)
        paint.color = Color.WHITE
        canvas.drawCircle(w * .52f, h * .67f, dp(3).toFloat(), paint)
    }

    private fun marker(canvas: Canvas, x: Float, y: Float, color: Int, label: String) {
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(17).toFloat(), paint)
        paint.color = color
        canvas.drawCircle(x, y, dp(13).toFloat(), paint)
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = dp(10).toFloat()
        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
        canvas.drawText(label, x, y + dp(3).toFloat(), paint)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
```

在 `app/build.gradle` 中启用 ViewBinding，并确保已有以下依赖：

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.core:core-ktx:1.15.0")
}
```