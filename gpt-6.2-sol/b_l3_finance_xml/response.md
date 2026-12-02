设计采用深海军蓝与薄荷绿作为主色，搭配暖白背景和柔和卡片阴影，营造稳健、清晰的理财仪表盘观感。页面按“总览—走势—快捷操作—持仓”组织信息，金额与收益使用明确的字号层级和涨跌色彩。走势折线图与资产环形图均由自定义 View 绘制；周期切换、资产显隐和持仓排序通过 ViewBinding 在 `MainActivity` 中实现。以下示例假设项目包名为 `com.example.wealthdashboard`，并已启用 ViewBinding、添加 ConstraintLayout 依赖。

### `app/build.gradle`（必要配置）

```gradle
android {
    buildFeatures {
        viewBinding true
    }
}

dependencies {
    implementation "androidx.constraintlayout:constraintlayout:2.1.4"
}
```

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="navy">#172B4D</color>
    <color name="navy_light">#263F65</color>
    <color name="mint">#42C9A5</color>
    <color name="mint_dark">#19A884</color>
    <color name="red_gain">#EF6A67</color>
    <color name="blue_fixed">#6E9CF6</color>
    <color name="purple_equity">#A584E8</color>
    <color name="background">#F4F6FA</color>
    <color name="surface">#FFFFFF</color>
    <color name="text_primary">#1C2940</color>
    <color name="text_secondary">#7E8A9E</color>
    <color name="text_tertiary">#A8B1C0</color>
    <color name="divider">#EDF0F5</color>
    <color name="mint_tint">#E7F8F3</color>
    <color name="blue_tint">#EEF3FE</color>
    <color name="red_tint">#FFF0EF</color>
    <color name="purple_tint">#F3EEFC</color>
    <color name="white">#FFFFFF</color>
</resources>
```

### `res/drawable/bg_dashboard.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/background" />
</shape>
```

### `res/drawable/bg_asset_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="24dp" />
    <gradient
        android:angle="0"
        android:startColor="@color/navy"
        android:endColor="@color/navy_light" />
</shape>
```

### `res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/surface" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_pill_mint.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/mint_tint" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_pill_blue.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/blue_tint" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_pill_red.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/red_tint" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_pill_purple.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/purple_tint" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_tab_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/navy" />
    <corners android:radius="14dp" />
</shape>
```

### `res/drawable/bg_tab_unselected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@android:color/transparent" />
    <corners android:radius="14dp" />
</shape>
```

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_dashboard"
    tools:context=".MainActivity">

    <ScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:paddingBottom="24dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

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
                        android:text="财富总览"
                        android:textColor="@color/text_primary"
                        android:textSize="24sp"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="让每一份努力，都稳稳增值"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />
                </LinearLayout>

                <TextView
                    android:layout_width="42dp"
                    android:layout_height="42dp"
                    android:background="@drawable/bg_card"
                    android:gravity="center"
                    android:text="⋯"
                    android:textColor="@color/text_primary"
                    android:textSize="25sp" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="20dp"
                android:background="@drawable/bg_asset_card"
                android:orientation="vertical"
                android:padding="22dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="总资产（元）"
                        android:textColor="#B9C7DA"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/eyeButton"
                        android:layout_width="40dp"
                        android:layout_height="36dp"
                        android:layout_marginStart="4dp"
                        android:gravity="center"
                        android:text="◉"
                        android:textColor="#D7E4F5"
                        android:textSize="19sp"
                        android:contentDescription="切换资产金额显示" />
                </LinearLayout>

                <TextView
                    android:id="@+id/totalAssetText"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:textColor="@color/white"
                    android:textSize="34sp"
                    android:textStyle="bold"
                    tools:text="¥ 286,540.80" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="19dp"
                    android:layout_marginBottom="16dp"
                    android:background="#35FFFFFF" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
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
                            android:textColor="#B9C7DA"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/yesterdayGainText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="6dp"
                            android:textColor="@color/mint"
                            android:textSize="19sp"
                            android:textStyle="bold"
                            tools:text="+¥ 128.64" />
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
                            android:textColor="#B9C7DA"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/totalRateText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="6dp"
                            android:textColor="@color/mint"
                            android:textSize="19sp"
                            android:textStyle="bold"
                            tools:text="+8.26%" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="18dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="收益走势"
                        android:textColor="@color/text_primary"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tabWeek"
                        android:layout_width="58dp"
                        android:layout_height="32dp"
                        android:background="@drawable/bg_tab_selected"
                        android:gravity="center"
                        android:text="近7日"
                        android:textColor="@color/white"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tabMonth"
                        android:layout_width="58dp"
                        android:layout_height="32dp"
                        android:layout_marginStart="6dp"
                        android:background="@drawable/bg_tab_unselected"
                        android:gravity="center"
                        android:text="近1月"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <com.example.wealthdashboard.YieldChartView
                    android:id="@+id/yieldChart"
                    android:layout_width="match_parent"
                    android:layout_height="178dp"
                    android:layout_marginTop="12dp" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:background="@drawable/bg_card"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:padding="18dp">

                <com.example.wealthdashboard.AssetDonutView
                    android:id="@+id/assetDonut"
                    android:layout_width="130dp"
                    android:layout_height="130dp" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="18dp"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="资产分布"
                        android:textColor="@color/text_primary"
                        android:textSize="16sp"
                        android:textStyle="bold" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="16dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">
                        <View
                            android:layout_width="8dp"
                            android:layout_height="8dp"
                            android:background="@drawable/bg_pill_mint" />
                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:layout_weight="1"
                            android:text="现金"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />
                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="25%"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">
                        <View
                            android:layout_width="8dp"
                            android:layout_height="8dp"
                            android:background="@drawable/bg_pill_blue" />
                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:layout_weight="1"
                            android:text="固收"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />
                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="45%"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">
                        <View
                            android:layout_width="8dp"
                            android:layout_height="8dp"
                            android:background="@drawable/bg_pill_purple" />
                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:layout_weight="1"
                            android:text="权益"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />
                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="30%"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:background="@drawable/bg_card"
                android:gravity="center"
                android:orientation="horizontal"
                android:paddingTop="17dp"
                android:paddingBottom="17dp">

                <LinearLayout
                    android:id="@+id/actionTransferIn"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:orientation="vertical">
                    <TextView
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_pill_mint"
                        android:gravity="center"
                        android:text="↓"
                        android:textColor="@color/mint_dark"
                        android:textSize="22sp"
                        android:textStyle="bold" />
                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="转入"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionTransferOut"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:orientation="vertical">
                    <TextView
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_pill_blue"
                        android:gravity="center"
                        android:text="↑"
                        android:textColor="@color/blue_fixed"
                        android:textSize="22sp"
                        android:textStyle="bold" />
                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="转出"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionPlan"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:orientation="vertical">
                    <TextView
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_pill_purple"
                        android:gravity="center"
                        android:text="↻"
                        android:textColor="@color/purple_equity"
                        android:textSize="22sp"
                        android:textStyle="bold" />
                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="定投计划"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionBill"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:orientation="vertical">
                    <TextView
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_pill_red"
                        android:gravity="center"
                        android:text="≡"
                        android:textColor="@color/red_gain"
                        android:textSize="22sp"
                        android:textStyle="bold" />
                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="收益账单"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp" />
                </LinearLayout>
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
                    android:textColor="@color/text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/sortButton"
                    android:layout_width="wrap_content"
                    android:layout_height="36dp"
                    android:background="@drawable/bg_card"
                    android:gravity="center"
                    android:paddingStart="12dp"
                    android:paddingEnd="12dp"
                    android:text="按收益 ↓"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/productContainer"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:paddingStart="16dp"
                android:paddingEnd="16dp"
                tools:ignore="UseCompoundDrawables" />

        </LinearLayout>
    </ScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `res/layout/item_product.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:gravity="center_vertical"
    android:minHeight="100dp"
    android:orientation="horizontal"
    android:paddingTop="14dp"
    android:paddingBottom="14dp">

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:orientation="vertical">

        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/productName"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textColor="@color/text_primary"
                android:textSize="14sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/riskTag"
                android:layout_width="wrap_content"
                android:layout_height="24dp"
                android:layout_marginStart="8dp"
                android:gravity="center"
                android:paddingStart="8dp"
                android:paddingEnd="8dp"
                android:textSize="10sp" />
        </LinearLayout>

        <TextView
            android:id="@+id/dailyGain"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="9dp"
            android:textColor="@color/mint_dark"
            android:textSize="12sp" />

        <TextView
            android:id="@+id/dailyRate"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="3dp"
            android:textColor="@color/text_secondary"
            android:textSize="11sp" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:gravity="end"
        android:orientation="vertical">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="持有金额"
            android:textColor="@color/text_tertiary"
            android:textSize="10sp" />

        <TextView
            android:id="@+id/holdingAmount"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="5dp"
            android:textColor="@color/text_primary"
            android:textSize="15sp"
            android:textStyle="bold" />
    </LinearLayout>
</LinearLayout>
```

### `MainActivity.kt`

```kotlin
package com.example.wealthdashboard

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.wealthdashboard.databinding.ActivityMainBinding
import com.example.wealthdashboard.databinding.ItemProductBinding
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isAssetVisible = true
    private var sortByYield = true

    private data class Product(
        val name: String,
        val risk: String,
        val riskLevel: Int,
        val amount: Double,
        val gain: Double,
        val rate: Double
    )

    private val products = listOf(
        Product("稳盈一年持有", "中低风险", 1, 98650.00, 36.48, 0.037),
        Product("悦享短债精选", "低风险", 0, 72380.50, 18.62, 0.025),
        Product("成长优选混合", "中风险", 2, 68420.30, -12.80, -0.018),
        Product("日日添利现金", "低风险", 0, 47090.00, 4.15, 0.009)
    )

    private val moneyFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        renderAssetValues()
        renderProducts()
        setupInteractions()
    }

    private fun setupInteractions() {
        binding.eyeButton.setOnClickListener {
            isAssetVisible = !isAssetVisible
            renderAssetValues()
        }

        binding.tabWeek.setOnClickListener {
            binding.yieldChart.setPeriod(YieldChartView.Period.WEEK)
            updateTabs(isWeek = true)
        }

        binding.tabMonth.setOnClickListener {
            binding.yieldChart.setPeriod(YieldChartView.Period.MONTH)
            updateTabs(isWeek = false)
        }

        binding.sortButton.setOnClickListener {
            sortByYield = !sortByYield
            binding.sortButton.text = if (sortByYield) "按收益 ↓" else "按金额 ↓"
            renderProducts()
        }

        binding.actionTransferIn.setOnClickListener { showMessage("转入") }
        binding.actionTransferOut.setOnClickListener { showMessage("转出") }
        binding.actionPlan.setOnClickListener { showMessage("定投计划") }
        binding.actionBill.setOnClickListener { showMessage("收益账单") }
    }

    private fun updateTabs(isWeek: Boolean) {
        val selectedBackground = R.drawable.bg_tab_selected
        val unselectedBackground = R.drawable.bg_tab_unselected
        binding.tabWeek.setBackgroundResource(
            if (isWeek) selectedBackground else unselectedBackground
        )
        binding.tabMonth.setBackgroundResource(
            if (isWeek) unselectedBackground else selectedBackground
        )
        binding.tabWeek.setTextColor(
            ContextCompat.getColor(this, if (isWeek) R.color.white else R.color.text_secondary)
        )
        binding.tabMonth.setTextColor(
            ContextCompat.getColor(this, if (isWeek) R.color.text_secondary else R.color.white)
        )
    }

    private fun renderAssetValues() {
        binding.totalAssetText.text =
            if (isAssetVisible) "¥ 286,540.80" else "¥ •••,•••.••"
        binding.yesterdayGainText.text =
            if (isAssetVisible) "+¥ 128.64" else "+¥ •••.••"
        binding.totalRateText.text = if (isAssetVisible) "+8.26%" else "•••%"
        binding.eyeButton.text = if (isAssetVisible) "◉" else "◎"
    }

    private fun renderProducts() {
        val sorted = if (sortByYield) {
            products.sortedByDescending { it.rate }
        } else {
            products.sortedByDescending { it.amount }
        }

        binding.productContainer.removeAllViews()
        sorted.forEachIndexed { index, product ->
            val itemBinding = ItemProductBinding.inflate(
                LayoutInflater.from(this),
                binding.productContainer,
                false
            )
            bindProduct(itemBinding, product)
            binding.productContainer.addView(itemBinding.root)

            if (index < sorted.lastIndex) {
                val divider = View(this).apply {
                    setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.divider))
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(1)
                    )
                }
                binding.productContainer.addView(divider)
            }
        }
    }

    private fun bindProduct(item: ItemProductBinding, product: Product) {
        item.productName.text = product.name
        item.riskTag.text = product.risk
        item.riskTag.setBackgroundResource(
            when (product.riskLevel) {
                0 -> R.drawable.bg_pill_mint
                1 -> R.drawable.bg_pill_blue
                else -> R.drawable.bg_pill_purple
            }
        )
        item.riskTag.setTextColor(
            ContextCompat.getColor(
                this,
                when (product.riskLevel) {
                    0 -> R.color.mint_dark
                    1 -> R.color.blue_fixed
                    else -> R.color.purple_equity
                }
            )
        )

        val gainColor = if (product.gain >= 0) R.color.mint_dark else R.color.red_gain
        item.dailyGain.setTextColor(ContextCompat.getColor(this, gainColor))
        item.dailyGain.text = String.format(
            Locale.CHINA,
            "今日收益  %s¥ %s",
            if (product.gain >= 0) "+" else "−",
            moneyFormat.format(kotlin.math.abs(product.gain))
        )
        item.dailyRate.text = String.format(
            Locale.CHINA,
            "日收益率  %s%.2f%%",
            if (product.rate >= 0) "+" else "",
            product.rate * 100
        )
        item.holdingAmount.text = "¥ ${moneyFormat.format(product.amount)}"
    }

    private fun showMessage(action: String) {
        Toast.makeText(this, "$action功能已就绪", Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

class YieldChartView @JvmOverloads constructor(
    context: android.content.Context,
    attrs: android.util.AttributeSet? = null
) : View(context, attrs) {

    enum class Period { WEEK, MONTH }

    private var period = Period.WEEK
    private val lineColor = Color.rgb(48, 190, 153)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lineColor
        strokeWidth = dp(2.5f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(237, 240, 245)
        strokeWidth = dp(1f)
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lineColor
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(150, 160, 176)
        textSize = dp(10f)
        textAlign = Paint.Align.CENTER
    }

    fun setPeriod(value: Period) {
        period = value
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val left = dp(22f)
        val right = width - dp(16f)
        val top = dp(17f)
        val bottom = height - dp(28f)
        if (right <= left || bottom <= top) return

        for (i in 0..3) {
            val y = top + (bottom - top) * i / 3f
            canvas.drawLine(left, y, right, y, gridPaint)
        }

        val weekValues = floatArrayOf(0.38f, 0.47f, 0.42f, 0.62f, 0.56f, 0.76f, 0.88f)
        val monthValues = floatArrayOf(
            0.28f, 0.34f, 0.31f, 0.44f, 0.40f, 0.52f, 0.48f, 0.62f,
            0.56f, 0.68f, 0.61f, 0.72f, 0.69f, 0.84f, 0.79f, 0.91f
        )
        val values = if (period == Period.WEEK) weekValues else monthValues
        val points = values.mapIndexed { index, value ->
            val x = left + (right - left) * index / (values.size - 1)
            val y = bottom - value * (bottom - top)
            x to y
        }

        val linePath = Path().apply {
            points.forEachIndexed { index, point ->
                if (index == 0) moveTo(point.first, point.second)
                else lineTo(point.first, point.second)
            }
        }
        val areaPath = Path(linePath).apply {
            lineTo(points.last().first, bottom)
            lineTo(points.first().first, bottom)
            close()
        }

        fillPaint.shader = LinearGradient(
            0f,
            top,
            0f,
            bottom,
            Color.argb(72, 66, 201, 165),
            Color.argb(0, 66, 201, 165),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(areaPath, fillPaint)
        fillPaint.shader = null
        canvas.drawPath(linePath, linePaint)

        points.forEachIndexed { index, point ->
            if (index == points.lastIndex) {
                canvas.drawCircle(point.first, point.second, dp(5f), dotPaint)
                canvas.drawCircle(point.first, point.second, dp(5f), pointPaint)
            }
        }

        val labels = if (period == Period.WEEK) {
            listOf("06/12", "06/14", "06/16", "06/18")
        } else {
            listOf("近30日", "近20日", "近10日", "今天")
        }
        labels.forEachIndexed { index, label ->
            val x = left + (right - left) * index / (labels.size - 1)
            canvas.drawText(label, x, height - dp(7f), labelPaint)
        }
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}

class AssetDonutView @JvmOverloads constructor(
    context: android.content.Context,
    attrs: android.util.AttributeSet? = null
) : View(context, attrs) {

    private val colors = intArrayOf(
        Color.rgb(66, 201, 165),
        Color.rgb(110, 156, 246),
        Color.rgb(165, 132, 232)
    )
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(15f)
        strokeCap = Paint.Cap.ROUND
    }
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(28, 41, 64)
        textAlign = Paint.Align.CENTER
        textSize = dp(15f)
        typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.DEFAULT,
            android.graphics.Typeface.BOLD
        )
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(126, 138, 158)
        textAlign = Paint.Align.CENTER
        textSize = dp(9f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = max(0f, minOf(width, height) / 2f - dp(13f))
        val bounds = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        ringPaint.color = Color.rgb(241, 244, 248)
        canvas.drawArc(bounds, 0f, 360f, false, ringPaint)

        val values = floatArrayOf(25f, 45f, 30f)
        var startAngle = -90f
        values.forEachIndexed { index, value ->
            ringPaint.color = colors[index]
            val sweep = value / 100f * 360f - 4f
            canvas.drawArc(bounds, startAngle, sweep, false, ringPaint)
            startAngle += value / 100f * 360f
        }

        canvas.drawText("100%", cx, cy + dp(1f), centerPaint)
        canvas.drawText("资产配置", cx, cy + dp(17f), subPaint)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
```

要让上述布局和 ViewBinding 正常生成，请确保 `MainActivity.kt` 的包名、XML 中自定义 View 的完整类名以及项目的 `namespace` 均为 `com.example.wealthdashboard`。