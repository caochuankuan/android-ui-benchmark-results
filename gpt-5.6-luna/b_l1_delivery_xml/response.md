设计思路：页面采用“暖白背景 + 橙红主色 + 深蓝文字”的外卖视觉体系，地图使用浅色渐变、街道线与路径弧线营造实时配送感。内容按照“配送地图—状态—骑手—餐品费用”的信息优先级纵向排列，各卡片统一使用 18dp 圆角与柔和阴影感。核心交互包括倒计时自动更新、费用明细展开收起、联系骑手 Toast 反馈、打赏按钮状态切换，以及地图实时位置模拟。

> 以下代码默认包名为 `com.example.delivery`，项目已启用 AndroidX 与 ViewBinding。

---

## `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="brand_orange">#FF6438</color>
    <color name="brand_orange_dark">#E94D27</color>
    <color name="brand_orange_light">#FFF0EB</color>

    <color name="page_background">#F7F8FA</color>
    <color name="card_white">#FFFFFF</color>
    <color name="text_primary">#20242B</color>
    <color name="text_secondary">#737A86</color>
    <color name="text_tertiary">#A8AFB8</color>
    <color name="divider">#EEF0F3</color>

    <color name="success_green">#28B67A</color>
    <color name="success_light">#E9F8F1</color>
    <color name="map_road">#FFFFFF</color>
    <color name="map_road_secondary">#E4E8EA</color>
    <color name="map_area">#EAF5EF</color>
    <color name="map_water">#DDF2F6</color>
    <color name="map_text">#9BB4A4</color>
    <color name="shadow_color">#18000000</color>
</resources>
```

---

## `res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/card_white" />
    <corners android:radius="18dp" />
    <padding
        android:left="16dp"
        android:top="16dp"
        android:right="16dp"
        android:bottom="16dp" />
</shape>
```

---

## `res/drawable/bg_primary_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape>
            <solid android:color="@color/brand_orange_dark" />
            <corners android:radius="12dp" />
        </shape>
    </item>
    <item>
        <shape>
            <solid android:color="@color/brand_orange" />
            <corners android:radius="12dp" />
        </shape>
    </item>
</selector>
```

---

## `res/drawable/bg_secondary_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape>
            <solid android:color="@color/brand_orange_light" />
            <stroke
                android:width="1dp"
                android:color="@color/brand_orange" />
            <corners android:radius="12dp" />
        </shape>
    </item>
    <item>
        <shape>
            <solid android:color="@color/card_white" />
            <stroke
                android:width="1dp"
                android:color="@color/divider" />
            <corners android:radius="12dp" />
        </shape>
    </item>
</selector>
```

---

## `res/drawable/bg_tag.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/success_light" />
    <corners android:radius="8dp" />
    <padding
        android:left="8dp"
        android:top="4dp"
        android:right="8dp"
        android:bottom="4dp" />
</shape>
```

---

## `res/drawable/bg_avatar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#FFE2C9" />
    <corners android:radius="32dp" />
</shape>
```

---

## `res/drawable/bg_food_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#FFF1DF" />
    <corners android:radius="12dp" />
</shape>
```

---

## `res/drawable/bg_progress_done.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/brand_orange" />
    <corners android:radius="4dp" />
</shape>
```

---

## `res/drawable/bg_progress_pending.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#E8EBEE" />
    <corners android:radius="4dp" />
</shape>
```

---

## `res/layout/item_food.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="76dp"
    android:layout_marginBottom="10dp">

    <TextView
        android:id="@+id/foodThumb"
        android:layout_width="64dp"
        android:layout_height="64dp"
        android:background="@drawable/bg_food_thumb"
        android:gravity="center"
        android:text="🍜"
        android:textSize="28sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/foodName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/foodPrice"
        app:layout_constraintStart_toEndOf="@id/foodThumb"
        app:layout_constraintTop_toTopOf="@id/foodThumb" />

    <TextView
        android:id="@+id/foodSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginTop="6dp"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintEnd_toStartOf="@id/foodPrice"
        app:layout_constraintStart_toEndOf="@id/foodThumb"
        app:layout_constraintTop_toBottomOf="@id/foodName" />

    <TextView
        android:id="@+id/foodPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/foodName" />

    <TextView
        android:id="@+id/foodCount"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_tertiary"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="@id/foodSpec"
        app:layout_constraintEnd_toEndOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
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
    android:background="@color/page_background"
    tools:context=".MainActivity">

    <ScrollView
        android:id="@+id/mainScroll"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:paddingBottom="24dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical">

            <FrameLayout
                android:layout_width="match_parent"
                android:layout_height="286dp">

                <com.example.delivery.DeliveryMapView
                    android:id="@+id/deliveryMap"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="20dp"
                    android:layout_marginTop="24dp"
                    android:layout_marginEnd="20dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="38dp"
                        android:layout_height="38dp"
                        android:background="@drawable/bg_secondary_button"
                        android:gravity="center"
                        android:text="‹"
                        android:textColor="@color/text_primary"
                        android:textSize="28sp" />

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:text="订单配送中"
                        android:textColor="@color/text_primary"
                        android:textSize="17sp"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="38dp"
                        android:layout_height="38dp"
                        android:background="@drawable/bg_secondary_button"
                        android:gravity="center"
                        android:text="⋯"
                        android:textColor="@color/text_primary"
                        android:textSize="22sp" />
                </LinearLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_gravity="bottom|start"
                    android:layout_marginStart="20dp"
                    android:layout_marginBottom="20dp"
                    android:background="@drawable/bg_card"
                    android:elevation="3dp"
                    android:paddingStart="12dp"
                    android:paddingTop="8dp"
                    android:paddingEnd="12dp"
                    android:paddingBottom="8dp"
                    android:text="实时位置 · 刚刚更新"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />
            </FrameLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_margin="16dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/statusTitle"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="骑手配送中"
                    android:textColor="@color/text_primary"
                    android:textSize="21sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/statusSubtitle"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:text="骑手正在赶往你的地址，请耐心等待"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="18dp"
                    android:background="@color/brand_orange_light"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:padding="12dp">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="预计送达"
                        android:textColor="@color/brand_orange_dark"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/countdownText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="约 28 分钟"
                        android:textColor="@color/brand_orange_dark"
                        android:textSize="18sp"
                        android:textStyle="bold" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="22dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <View
                        android:layout_width="0dp"
                        android:layout_height="5dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress_done" />

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:layout_marginStart="3dp"
                        android:layout_marginEnd="3dp"
                        android:background="@drawable/bg_progress_done" />

                    <View
                        android:layout_width="0dp"
                        android:layout_height="5dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress_done" />

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:layout_marginStart="3dp"
                        android:layout_marginEnd="3dp"
                        android:background="@drawable/bg_progress_done" />

                    <View
                        android:layout_width="0dp"
                        android:layout_height="5dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress_done" />

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:layout_marginStart="3dp"
                        android:layout_marginEnd="3dp"
                        android:background="@drawable/bg_progress_pending" />

                    <View
                        android:layout_width="0dp"
                        android:layout_height="5dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress_pending" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="start"
                        android:text="已下单"
                        android:textColor="@color/text_secondary"
                        android:textSize="11sp" />

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:text="商家备餐"
                        android:textColor="@color/text_secondary"
                        android:textSize="11sp" />

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:text="配送中"
                        android:textColor="@color/brand_orange"
                        android:textSize="11sp"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="end"
                        android:text="已送达"
                        android:textColor="@color/text_tertiary"
                        android:textSize="11sp" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:orientation="vertical">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="配送骑手"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="56dp"
                        android:layout_height="56dp"
                        android:background="@drawable/bg_avatar"
                        android:gravity="center"
                        android:text="🧑‍🍳"
                        android:textSize="28sp" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="12dp"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="李师傅"
                            android:textColor="@color/text_primary"
                            android:textSize="16sp"
                            android:textStyle="bold" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="5dp"
                            android:background="@drawable/bg_tag"
                            android:text="★  5.0 服务评分"
                            android:textColor="@color/success_green"
                            android:textSize="11sp" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/phoneButton"
                        android:layout_width="42dp"
                        android:layout_height="42dp"
                        android:background="@drawable/bg_secondary_button"
                        android:gravity="center"
                        android:text="☎"
                        android:textColor="@color/brand_orange"
                        android:textSize="20sp" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/contactButton"
                        android:layout_width="0dp"
                        android:layout_height="44dp"
                        android:layout_marginEnd="6dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_secondary_button"
                        android:gravity="center"
                        android:text="联系骑手"
                        android:textColor="@color/text_primary"
                        android:textSize="14sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tipButton"
                        android:layout_width="0dp"
                        android:layout_height="44dp"
                        android:layout_marginStart="6dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_primary_button"
                        android:gravity="center"
                        android:text="给个小费"
                        android:textColor="@color/card_white"
                        android:textSize="14sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_margin="16dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:orientation="vertical">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="餐品明细"
                        android:textColor="@color/text_primary"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/restaurantName"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="满满小馆  ›"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/foodList"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:orientation="vertical" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="4dp"
                    android:background="@color/divider" />

                <TextView
                    android:id="@+id/feeToggle"
                    android:layout_width="match_parent"
                    android:layout_height="48dp"
                    android:gravity="center_vertical"
                    android:text="费用明细                         展开⌄"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp" />

                <LinearLayout
                    android:id="@+id/feeDetail"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:visibility="gone">

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="32dp"
                        android:text="餐品小计                                      ¥68.00"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="32dp"
                        android:text="配送费                                          ¥4.00"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="32dp"
                        android:text="平台优惠                                      -¥2.00"
                        android:textColor="@color/success_green"
                        android:textSize="13sp" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="实付总价"
                        android:textColor="@color/text_primary"
                        android:textSize="14sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/totalPrice"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="¥70.00"
                        android:textColor="@color/brand_orange"
                        android:textSize="20sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>
    </ScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## `MainActivity.kt`

```kotlin
package com.example.delivery

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.delivery.databinding.ActivityMainBinding
import com.example.delivery.databinding.ItemFoodBinding
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())
    private var remainingSeconds = 28 * 60
    private var feeExpanded = false
    private var tipped = false

    private val foods = listOf(
        Food("招牌牛肉面", "大份 / 加牛肉", 32.0, 1, "🍜"),
        Food("香煎鸡扒饭", "标准份 / 微辣", 22.0, 1, "🍛"),
        Food("酸梅汤", "冰镇 / 500ml", 8.0, 1, "🥤"),
        Food("凉拌海带丝", "小份", 6.0, 1, "🥗")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFoodList()
        setupInteractions()
        startCountdown()
    }

    private fun setupFoodList() {
        binding.foodList.removeAllViews()

        foods.forEach { food ->
            val itemBinding = ItemFoodBinding.inflate(
                layoutInflater,
                binding.foodList,
                false
            )

            itemBinding.foodThumb.text = food.emoji
            itemBinding.foodName.text = food.name
            itemBinding.foodSpec.text = food.spec
            itemBinding.foodPrice.text = "¥%.2f".format(food.price)
            itemBinding.foodCount.text = "×${food.count}"

            binding.foodList.addView(itemBinding.root)
        }
    }

    private fun setupInteractions() {
        binding.contactButton.setOnClickListener {
            Toast.makeText(
                this,
                "正在为你呼叫李师傅…",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.phoneButton.setOnClickListener {
            Toast.makeText(
                this,
                "骑手电话：138****2580",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.tipButton.setOnClickListener {
            tipped = !tipped

            if (tipped) {
                binding.tipButton.text = "已打赏 ¥2"
                Toast.makeText(this, "感谢你的支持 ❤️", Toast.LENGTH_SHORT).show()
            } else {
                binding.tipButton.text = "给个小费"
            }
        }

        binding.feeToggle.setOnClickListener {
            feeExpanded = !feeExpanded
            binding.feeDetail.isVisible = feeExpanded
            binding.feeToggle.text =
                if (feeExpanded) {
                    "费用明细                         收起⌃"
                } else {
                    "费用明细                         展开⌄"
                }
        }
    }

    private fun startCountdown() {
        handler.post(object : Runnable {
            override fun run() {
                val minutes = remainingSeconds / 60
                val seconds = remainingSeconds % 60

                binding.countdownText.text =
                    "约 %02d分%02d秒".format(minutes, seconds)

                if (remainingSeconds > 0) {
                    remainingSeconds--
                    handler.postDelayed(this, 1000L)
                } else {
                    binding.statusTitle.text = "即将送达"
                    binding.statusSubtitle.text = "骑手已到达附近，请准备收餐"
                }
            }
        })
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    data class Food(
        val name: String,
        val spec: String,
        val price: Double,
        val count: Int,
        val emoji: String
    )
}

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: android.util.AttributeSet? = null
) : View(context, attrs) {

    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val thinRoadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(218, 231, 222)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val routePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 100, 56)
        style = Paint.Style.STROKE
        strokeWidth = 7f
        strokeCap = Paint.Cap.ROUND
    }

    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(125, 165, 140)
        textSize = 12f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = width.toFloat()
        val height = height.toFloat()

        canvas.drawColor(Color.rgb(234, 245, 239))

        drawWater(canvas, width, height)
        drawBlocks(canvas, width, height)
        drawRoads(canvas, width, height)
        drawRoute(canvas, width, height)
        drawMarkers(canvas, width, height)
    }

    private fun drawWater(canvas: Canvas, width: Float, height: Float) {
        val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(221, 242, 246)
            style = Paint.Style.FILL
        }

        val waterPath = Path().apply {
            moveTo(width * 0.78f, 0f)
            cubicTo(
                width * 0.68f,
                height * 0.2f,
                width * 0.92f,
                height * 0.38f,
                width * 0.76f,
                height * 0.55f
            )
            cubicTo(
                width * 0.65f,
                height * 0.72f,
                width * 0.86f,
                height * 0.86f,
                width * 0.72f,
                height
            )
            lineTo(width, height)
            lineTo(width, 0f)
            close()
        }

        canvas.drawPath(waterPath, waterPaint)
    }

    private fun drawBlocks(canvas: Canvas, width: Float, height: Float) {
        val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(224, 240, 228)
            style = Paint.Style.FILL
        }

        val blocks = listOf(
            RectF(width * 0.02f, height * 0.20f, width * 0.25f, height * 0.40f),
            RectF(width * 0.08f, height * 0.57f, width * 0.31f, height * 0.82f),
            RectF(width * 0.36f, height * 0.10f, width * 0.57f, height * 0.27f),
            RectF(width * 0.40f, height * 0.62f, width * 0.61f, height * 0.90f)
        )

        blocks.forEach {
            canvas.drawRoundRect(it, 18f, 18f, blockPaint)
        }
    }

    private fun drawRoads(canvas: Canvas, width: Float, height: Float) {
        roadPaint.strokeWidth = 16f
        val mainRoads = listOf(
            Path().apply {
                moveTo(-20f, height * 0.78f)
                cubicTo(width * 0.25f, height * 0.61f, width * 0.52f, height * 0.70f, width + 20f, height * 0.30f)
            },
            Path().apply {
                moveTo(width * 0.15f, -20f)
                cubicTo(width * 0.28f, height * 0.25f, width * 0.35f, height * 0.62f, width * 0.18f, height + 20f)
            }
        )

        mainRoads.forEach { canvas.drawPath(it, roadPaint) }

        thinRoadPaint.strokeWidth = 5f
        val sideRoads = listOf(
            Path().apply {
                moveTo(width * 0.02f, height * 0.35f)
                lineTo(width * 0.64f, height * 0.12f)
            },
            Path().apply {
                moveTo(width * 0.30f, height * 0.02f)
                lineTo(width * 0.72f, height * 0.88f)
            },
            Path().apply {
                moveTo(width * 0.02f, height * 0.56f)
                lineTo(width * 0.65f, height * 0.48f)
            }
        )

        sideRoads.forEach { canvas.drawPath(it) }

        canvas.drawText("滨江路", width * 0.48f, height * 0.28f, labelPaint)
        canvas.drawText("幸福街", width * 0.12f, height * 0.48f, labelPaint)
    }

    private fun drawRoute(canvas: Canvas, width: Float, height: Float) {
        val route = Path().apply {
            moveTo(width * 0.16f, height * 0.27f)
            cubicTo(
                width * 0.30f,
                height * 0.44f,
                width * 0.48f,
                height * 0.50f,
                width * 0.74f,
                height * 0.73f
            )
        }

        canvas.drawPath(route, routePaint)

        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 2f
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(7f, 8f), 0f)
        }

        canvas.drawPath(route, dashPaint)
    }

    private fun drawMarkers(canvas: Canvas, width: Float, height: Float) {
        drawPin(canvas, width * 0.16f, height * 0.27f, Color.rgb(255, 117, 63), "店")
        drawPin(canvas, width * 0.74f, height * 0.73f, Color.rgb(49, 123, 226), "我")

        val riderX = width * 0.47f
        val riderY = height * 0.49f

        markerPaint.color = Color.WHITE
        canvas.drawCircle(riderX, riderY, 19f, markerPaint)

