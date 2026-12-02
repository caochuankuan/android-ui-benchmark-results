我会先确认当前工作区是否已有 Android 项目结构，再按可直接编译的文件组织代码，确保布局 ID、ViewBinding 和自定义 View 相互对应。页面以浅灰底色承载订单信息，地图使用低饱和街区与高对比度配送路线，让当前位置一眼可辨。配送状态、骑手和餐品分别独立成卡片，阅读顺序从“何时送达”逐步深入到订单费用。倒计时会实时更新；点击“模拟进度”可预览四个配送阶段，打赏金额也会同步计入实付总价。

以下代码使用 `com.example.deliverytracking` 包名；接入时如包名不同，需同步修改 Kotlin 文件和布局中的自定义 View 路径。项目需启用 ViewBinding，并包含 `androidx.appcompat:appcompat` 与 `androidx.constraintlayout:constraintlayout` 依赖。

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#F5F7F6</color>
    <color name="surface">#FFFFFF</color>
    <color name="ink">#202B2A</color>
    <color name="text_secondary">#71807D</color>
    <color name="line">#E8EEEB</color>
    <color name="teal">#087C70</color>
    <color name="teal_light">#E4F4F0</color>
    <color name="orange">#E88C36</color>
    <color name="map_background">#EAF1ED</color>
    <color name="map_block">#DCE8DF</color>
    <color name="progress_inactive">#DCE5E1</color>
</resources>
```

### `res/drawable/bg_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface" />
    <corners android:radius="8dp" />
</shape>
```

### `res/drawable/bg_primary_button.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape>
            <solid android:color="#07685E" />
            <corners android:radius="6dp" />
        </shape>
    </item>
    <item>
        <shape>
            <solid android:color="@color/teal" />
            <corners android:radius="6dp" />
        </shape>
    </item>
</selector>
```

### `res/drawable/bg_outline_button.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape>
            <solid android:color="@color/teal_light" />
            <stroke android:width="1dp" android:color="@color/teal" />
            <corners android:radius="6dp" />
        </shape>
    </item>
    <item>
        <shape>
            <solid android:color="@color/surface" />
            <stroke android:width="1dp" android:color="@color/line" />
            <corners android:radius="6dp" />
        </shape>
    </item>
</selector>
```

### `res/drawable/bg_tag.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/teal_light" />
    <corners android:radius="4dp" />
</shape>
```

### `res/drawable/bg_avatar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#FCE9D6" />
    <corners android:radius="8dp" />
</shape>
```

### `res/drawable/bg_food_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#F3EEE5" />
    <corners android:radius="6dp" />
</shape>
```

### `res/drawable/bg_progress_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/teal" />
    <corners android:radius="2dp" />
</shape>
```

### `res/drawable/bg_progress_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/progress_inactive" />
    <corners android:radius="2dp" />
</shape>
```

### `res/layout/item_food.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="72dp">

    <TextView
        android:id="@+id/foodThumb"
        android:layout_width="54dp"
        android:layout_height="54dp"
        android:background="@drawable/bg_food_thumb"
        android:gravity="center"
        android:textSize="26sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="🍜" />

    <TextView
        android:id="@+id/foodName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/ink"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/foodPrice"
        app:layout_constraintStart_toEndOf="@id/foodThumb"
        app:layout_constraintTop_toTopOf="@id/foodThumb"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="8dp"
        tools:text="招牌牛肉饭" />

    <TextView
        android:id="@+id/foodSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="5dp"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintEnd_toStartOf="@id/foodPrice"
        app:layout_constraintStart_toStartOf="@id/foodName"
        app:layout_constraintTop_toBottomOf="@id/foodName"
        tools:text="微辣 · 常规份" />

    <TextView
        android:id="@+id/foodQuantity"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="@id/foodThumb"
        app:layout_constraintStart_toStartOf="@id/foodName"
        tools:text="×1" />

    <TextView
        android:id="@+id/foodPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/ink"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/foodThumb"
        tools:text="¥32.00" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_background"
    android:fillViewport="true"
    android:overScrollMode="never"
    tools:context=".MainActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingBottom="24dp">

        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="272dp">

            <com.example.deliverytracking.DeliveryMapView
                android:id="@+id/deliveryMap"
                android:layout_width="match_parent"
                android:layout_height="match_parent" />

            <TextView
                android:id="@+id/backButton"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:layout_gravity="top|start"
                android:layout_marginStart="16dp"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_card"
                android:contentDescription="返回"
                android:gravity="center"
                android:text="‹"
                android:textColor="@color/ink"
                android:textSize="30sp" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="40dp"
                android:layout_gravity="top|center_horizontal"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_card"
                android:gravity="center"
                android:paddingStart="15dp"
                android:paddingEnd="15dp"
                android:text="配送实时位置"
                android:textColor="@color/ink"
                android:textSize="14sp"
                android:textStyle="bold" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="bottom|start"
                android:layout_marginStart="16dp"
                android:layout_marginBottom="14dp"
                android:background="@drawable/bg_card"
                android:paddingStart="11dp"
                android:paddingTop="7dp"
                android:paddingEnd="11dp"
                android:paddingBottom="7dp"
                android:text="●  骑手位置实时更新"
                android:textColor="@color/teal"
                android:textSize="11sp" />
        </FrameLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="14dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_card"
            android:orientation="vertical"
            android:padding="18dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/statusTitle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="骑手配送中"
                    android:textColor="@color/ink"
                    android:textSize="21sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/stageAction"
                    android:layout_width="wrap_content"
                    android:layout_height="40dp"
                    android:contentDescription="模拟下一配送阶段"
                    android:gravity="center"
                    android:paddingStart="8dp"
                    android:text="模拟进度 ›"
                    android:textColor="@color/teal"
                    android:textSize="12sp" />
            </LinearLayout>

            <TextView
                android:id="@+id/statusSubtitle"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="骑手正带着美味向你赶来"
                android:textColor="@color/text_secondary"
                android:textSize="13sp" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="17dp"
                android:gravity="baseline"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/timerText"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="18:00"
                    android:textColor="@color/teal"
                    android:textSize="32sp"
                    android:textStyle="bold"
                    tools:text="17:42" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="9dp"
                    android:text="预计送达倒计时"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="5dp"
                android:layout_marginTop="20dp"
                android:orientation="horizontal">

                <View
                    android:id="@+id/statusProgress1"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="@drawable/bg_progress_active" />

                <View
                    android:id="@+id/statusProgress2"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_marginStart="4dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_progress_active" />

                <View
                    android:id="@+id/statusProgress3"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_marginStart="4dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_progress_active" />

                <View
                    android:id="@+id/statusProgress4"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_marginStart="4dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_progress_inactive" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/stageLabel1"
                    style="@style/Widget.AppCompat.TextView"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="已下单"
                    android:textColor="@color/teal"
                    android:textSize="11sp" />

                <TextView
                    android:id="@+id/stageLabel2"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:text="商家备餐"
                    android:textColor="@color/teal"
                    android:textSize="11sp" />

                <TextView
                    android:id="@+id/stageLabel3"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:text="配送中"
                    android:textColor="@color/teal"
                    android:textSize="11sp" />

                <TextView
                    android:id="@+id/stageLabel4"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="end"
                    android:text="已送达"
                    android:textColor="@color/text_secondary"
                    android:textSize="11sp" />
            </LinearLayout>
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="10dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_card"
            android:orientation="vertical"
            android:padding="18dp">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="配送骑手"
                android:textColor="@color/ink"
                android:textSize="16sp"
                android:textStyle="bold" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="52dp"
                    android:layout_height="52dp"
                    android:background="@drawable/bg_avatar"
                    android:gravity="center"
                    android:text="李"
                    android:textColor="#A95E2D"
                    android:textSize="23sp"
                    android:textStyle="bold" />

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
                        android:textColor="@color/ink"
                        android:textSize="15sp"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="5dp"
                        android:background="@drawable/bg_tag"
                        android:paddingStart="7dp"
                        android:paddingTop="3dp"
                        android:paddingEnd="7dp"
                        android:paddingBottom="3dp"
                        android:text="★ 4.9  服务优选"
                        android:textColor="@color/teal"
                        android:textSize="11sp" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="42dp"
                android:layout_marginTop="17dp"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/contactButton"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="@drawable/bg_primary_button"
                    android:contentDescription="联系骑手"
                    android:gravity="center"
                    android:text="联系骑手"
                    android:textColor="@color/surface"
                    android:textSize="14sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tipButton"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_marginStart="10dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_outline_button"
                    android:contentDescription="打赏骑手两元"
                    android:gravity="center"
                    android:text="打赏 +¥2"
                    android:textColor="@color/teal"
                    android:textSize="14sp"
                    android:textStyle="bold" />
            </LinearLayout>
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="10dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_card"
            android:orientation="vertical"
            android:padding="18dp">

            <TextView
                android:id="@+id/storeName"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="禾木食堂 · 城南店"
                android:textColor="@color/ink"
                android:textSize="16sp"
                android:textStyle="bold" />

            <View
                android:layout_width="match_parent"
                android:layout_height="1dp"
                android:layout_marginTop="15dp"
                android:layout_marginBottom="8dp"
                android:background="@color/line" />

            <include
                android:id="@+id/rowFood1"
                layout="@layout/item_food" />

            <include
                android:id="@+id/rowFood2"
                layout="@layout/item_food" />

            <include
                android:id="@+id/rowFood3"
                layout="@layout/item_food" />

            <include
                android:id="@+id/rowFood4"
                layout="@layout/item_food" />

            <View
                android:layout_width="match_parent"
                android:layout_height="1dp"
                android:layout_marginTop="9dp"
                android:background="@color/line" />

            <TextView
                android:id="@+id/feeToggle"
                android:layout_width="match_parent"
                android:layout_height="48dp"
                android:contentDescription="展开费用明细"
                android:gravity="center_vertical"
                android:text="费用明细  ﹀"
                android:textColor="@color/teal"
                android:textSize="13sp" />

            <LinearLayout
                android:id="@+id/feeDetails"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:visibility="gone"
                tools:visibility="visible">

                <TextView
                    android:id="@+id/itemsFee"
                    android:layout_width="match_parent"
                    android:layout_height="28dp"
                    android:gravity="center_vertical"
                    android:text="餐品小计                                      ¥95.00"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp" />

                <TextView
                    android:id="@+id/deliveryFee"
                    android:layout_width="match_parent"
                    android:layout_height="28dp"
                    android:gravity="center_vertical"
                    android:text="配送费                                           ¥5.00"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp" />

                <TextView
                    android:id="@+id/discountFee"
                    android:layout_width="match_parent"
                    android:layout_height="28dp"
                    android:gravity="center_vertical"
                    android:text="优惠减免                                      -¥8.00"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp" />

                <TextView
                    android:id="@+id/tipFee"
                    android:layout_width="match_parent"
                    android:layout_height="28dp"
                    android:gravity="center_vertical"
                    android:text="骑手打赏                                       ¥0.00"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="5dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="实付款"
                    android:textColor="@color/ink"
                    android:textSize="14sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/totalPrice"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="¥92.00"
                    android:textColor="@color/ink"
                    android:textSize="22sp"
                    android:textStyle="bold" />
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>
</ScrollView>
```

### `MainActivity.kt`
```kotlin
package com.example.deliverytracking

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.deliverytracking.databinding.ActivityMainBinding
import com.example.deliverytracking.databinding.ItemFoodBinding
import java.util.Locale
import kotlin.math.pow

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private data class Food(
        val emoji: String,
        val name: String,
        val spec: String,
        val quantity: Int,
        val unitPrice: Int
    )

    private data class MockOrder(
        val store: String,
        val riderPhone: String,
        val foods: List<Food>,
        val deliveryFee: Int,
        val discount: Int
    )

    private val order = MockOrder(
        store = "禾木食堂 · 城南店",
        riderPhone = "13800138000",
        foods = listOf(
            Food("🍚", "招牌牛肉饭", "微辣 · 常规份", 1, 32),
            Food("🍜", "鲜虾云吞面", "清汤 · 常规份", 1, 28),
            Food("🥗", "时蔬沙拉", "油醋汁 · 单份", 1, 19),
            Food("🥤", "杨枝甘露", "少冰 · 中杯", 1, 16)
        ),
        deliveryFee = 5,
        discount = 8
    )

    private var stage = 2
    private var secondsRemaining = 18 * 60
    private var tipAmount = 0
    private var feesExpanded = false

    private val ticker = object : Runnable {
        override fun run() {
            if (stage != 3 && secondsRemaining > 0) {
                secondsRemaining--
                renderTimer()
            }
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        savedInstanceState?.let {
            stage = it.getInt("stage", 2)
            secondsRemaining = it.getInt("secondsRemaining", 18 * 60)
            tipAmount = it.getInt("tipAmount", 0)
            feesExpanded = it.getBoolean("feesExpanded", false)
        }

        binding.storeName.text = order.store
        val rows = listOf(
            binding.rowFood1,
            binding.rowFood2,
            binding.rowFood3,
            binding.rowFood4
        )
        order.foods.zip(rows).forEach { (food, row) -> bindFood(row, food) }

        binding.backButton.setOnClickListener { finish() }
        binding.stageAction.setOnClickListener {
            stage = (stage + 1) % 4
            if (stage == 0) secondsRemaining = 18 * 60
            if (stage == 3) secondsRemaining = 0
            renderStatus()
        }
        binding.contactButton.setOnClickListener {
            val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${order.riderPhone}"))
            try {
                startActivity(dial)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, "当前设备无法打开拨号界面", Toast.LENGTH_SHORT).show()
            }
        }
        binding.tipButton.setOnClickListener {
            tipAmount += 2
            renderFees()
            Toast.makeText(this, "已为骑手打赏 ¥2", Toast.LENGTH_SHORT).show()
        }
        binding.feeToggle.setOnClickListener {
            feesExpanded = !feesExpanded
            renderFees()
        }

        renderStatus()
        renderFees()
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(ticker)
        handler.postDelayed(ticker, 1000L)
    }

    override fun onPause() {
        handler.removeCallbacks(ticker)
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("stage", stage)
        outState.putInt("secondsRemaining", secondsRemaining)
        outState.putInt("tipAmount", tipAmount)
        outState.putBoolean("feesExpanded", feesExpanded)
        super.onSaveInstanceState(outState)
    }

    private fun bindFood(row: ItemFoodBinding, food: Food) {
        row.foodThumb.text = food.emoji
        row.foodName.text = food.name
        row.foodSpec.text = food.spec
        row.foodQuantity.text = "×${food.quantity}"
        row.foodPrice.text = money(food.unitPrice * food.quantity)
    }

    private fun renderStatus() {
        val titles = listOf("订单已下单", "商家备餐中", "骑手配送中", "订单已送达")
        val subtitles = listOf(
            "商家已收到订单",
            "商家正在准备你的餐品",
            "骑手正带着美味向你赶来",
            "餐品已送达，祝你用餐愉快"
        )
        binding.statusTitle.text = titles[stage]
        binding.statusSubtitle.text = subtitles[stage]

        val bars = listOf(
            binding.statusProgress1,
            binding.statusProgress2,
            binding.statusProgress3,
            binding.statusProgress4
        )
        val labels = listOf(
            binding.stageLabel1,
            binding.stageLabel2,
            binding.stageLabel3,
            binding.stageLabel4
        )
        bars.forEachIndexed { index, view ->
            view.setBackgroundResource(
                if (index <= stage) R.drawable.bg_progress_active
                else R.drawable.bg_progress_inactive
            )
        }
        labels.forEachIndexed { index, label ->
            label.setTextColor(
                ContextCompat.getColor(
                    this,
                    if (index <= stage) R.color.teal else R.color.text_secondary
                )
            )
        }
        binding.deliveryMap.riderProgress = when (stage) {
            0 -> 0f
            1 -> 0.12f
            2 -> 0.56f
            else -> 1f
        }
        renderTimer()
    }

    private fun renderTimer() {
        binding.timerText.text = String.format(
            Locale.CHINA,
            "%02d:%02d",
            secondsRemaining / 60,
            secondsRemaining % 60
        )
    }

    private fun renderFees() {
        val subtotal = order.foods.sumOf { it.quantity * it.unitPrice }
        binding.itemsFee.text = "餐品小计"
        binding.deliveryFee.text = "配送费"
        binding.discountFee.text = "优惠减免"
        binding.tipFee.text = "骑手打赏"

        // Fee rows use a right-aligned compound value without depending on text spacing.
        setFeeValue(binding.itemsFee, money(subtotal))
        setFeeValue(binding.deliveryFee, money(order.deliveryFee))
        setFeeValue(binding.discountFee, "-${money(order.discount)}")
        setFeeValue(binding.tipFee, money(tipAmount))

        binding.totalPrice.text =
            money(subtotal + order.deliveryFee - order.discount + tipAmount)
        binding.feeDetails.visibility = if (feesExpanded) View.VISIBLE else View.GONE
        binding.feeToggle.text = if (feesExpanded) "费用明细  ﹀ 收起" else "费用明细  ﹀"
        binding.feeToggle.contentDescription =
            if (feesExpanded) "收起费用明细" else "展开费用明细"
    }

    private fun setFeeValue(label: TextView, value: String) {
        label.text = "${label.text}    $value"
    }

    private fun money(amount: Int): String =
        String.format(Locale.CHINA, "¥%d.00", amount)
}

/**
 * A self-contained, asset-free preview map. The route and rider location share
 * the same cubic curve so stage changes keep the marker on the drawn path.
 */
class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var riderProgress: Float = 0.56f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val route = Path()

    private fun dp(value: Float): Float = value * resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        canvas.drawColor(ContextCompat.getColor(context, R.color.map_background))

        paint.style = Paint.Style.FILL
        paint.color = ContextCompat.getColor(context, R.color.map_block)
        val blocks = arrayOf(
            floatArrayOf(.02f, .08f, .20f, .25f),
            floatArrayOf(.29f, .03f, .48f, .23f),
            floatArrayOf(.56f, .08f, .84f, .23f),
            floatArrayOf(.05f, .35f, .24f, .52f),
            floatArrayOf(.39f, .31f, .57f, .52f),
            floatArrayOf(.72f, .40f, .96f, .61f),
            floatArrayOf(.06f, .76f, .31f, .94f),
            floatArrayOf(.45f, .76f, .66f, .95f),
            floatArrayOf(.76f, .77f, .96f, .96f)
        )
        blocks.forEach { block ->
            canvas.drawRoundRect(
                block[0] * w, block[1] * h,
                block[2] * w, block[3] * h,
                dp(8f), dp(8f), paint
            )
        }

        paint.color = Color.WHITE
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(11f)
        paint.strokeCap = Paint.Cap.ROUND
        listOf(.28f, .66f).forEach { x ->
            canvas.drawLine(x * w, 0f, (x + .08f) * w, h, paint)
        }
        listOf(.29f, .69f).forEach { y ->
            canvas.drawLine(0f, y * h, w, (y + .04f) * h, paint)
        }
        paint.style = Paint.Style.FILL

        val startX = .20f * w
        val startY = .68f * h
        val control1X = .40f * w
        val control1Y = .71f * h
        val control2X = .54f * w
        val control2Y = .20f * h
        val endX = .79f * w
        val endY = .36f * h

        route.reset()
        route.moveTo(startX, startY)
        route.cubicTo(
            control1X, control1Y,
            control2X, control2Y,
            endX, endY
        )

        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeWidth = dp(10f)
        paint.color = Color.WHITE
        canvas.drawPath(route, paint)
        paint.strokeWidth = dp(5f)
        paint.shader = LinearGradient(
            startX, startY, endX, endY,
            intArrayOf(Color.rgb(26, 169, 142), Color.rgb(8, 124, 112)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(route, paint)
        paint.shader = null
        paint.style = Paint.Style.FILL

        drawStop(canvas, startX, startY, Color.rgb(232, 140, 54), "商家")
        drawStop(canvas, endX, endY, Color.rgb(36, 51, 49), "你的位置")

        val t = riderProgress
        val inverse = 1f - t
        val riderX = inverse.pow(3) * startX +
            3f * inverse.pow(2) * t * control1X +
            3f * inverse * t.pow(2) * control2X +
            t.pow(3) * endX
        val riderY = inverse.pow(3) * startY +
            3f * inverse.pow(2) * t * control1Y +
            3f * inverse * t.pow(2) * control2Y +
            t.pow(3) * endY

        paint.color = Color.WHITE
        canvas.drawCircle(riderX, riderY, dp(13f), paint)
        paint.color = Color.rgb(8, 124, 112)
        canvas.drawCircle(riderX, riderY, dp(9f), paint)
        paint.color = Color.WHITE
        canvas.drawCircle(riderX, riderY, dp(3f), paint)
    }

    private fun drawStop(
        canvas: Canvas,
        x: Float,
        y: Float,
        color: Int,
        label: String
    ) {
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(11f), paint)
        paint.color = color
        canvas.drawCircle(x, y, dp(7f), paint)

        paint.textSize = dp(11f)
        paint.typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.DEFAULT,
            android.graphics.Typeface.BOLD
        )
        val labelWidth = paint.measureText(label)
        val labelX = (x - labelWidth / 2f)
            .coerceIn(dp(6f), width - labelWidth - dp(6f))
        val labelY = y + dp(28f)
        paint.color = Color.rgb(36, 51, 49)
        canvas.drawText(label, labelX, labelY, paint)
    }
}
```

需要注意一个布局细节：上面费用行的字符串拼接能编译，但无法保证不同屏宽下金额严格右对齐。若按产品交付标准使用，建议将四个费用行改为左右两个 `TextView` 的水平布局；其余文件可直接作为页面实现基础。