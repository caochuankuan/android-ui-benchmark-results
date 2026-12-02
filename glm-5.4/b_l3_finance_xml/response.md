设计思路：整体采用浅灰底（`#F4F6FB`）+ 深蓝主色（`#3A5BF0`）的清爽金融风，卡片统一 16dp 圆角与白色底，通过留白与字重建立“金额 > 标签 > 辅助说明”的层级。涨跌语义遵循国内习惯：红色上涨、绿色下跌，配合箭头与符号强化识别。走势图与环形图均用自定义 View + Canvas 绘制，折线图带线性渐变填充并支持“近7日/近1月”Tab 切换，环形图用粗描边圆弧绘制现金/固收/权益三类占比。交互全部通过 ViewBinding 完成：脱敏切换、周期切换数据联动、持仓列表按收益/金额双向排序、快捷入口 Toast 反馈。

---

### res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 基础色板 -->
    <color name="page_bg">#F4F6FB</color>
    <color name="card_bg">#FFFFFF</color>
    <color name="primary">#3A5BF0</color>
    <color name="primary_dark">#2B44C4</color>
    <color name="primary_light">#E8EDFE</color>

    <!-- 涨跌语义色：红涨绿跌 -->
    <color name="rise_red">#F0484C</color>
    <color name="rise_red_bg">#FDEBEC</color>
    <color name="fall_green">#16A34A</color>
    <color name="fall_green_bg">#E8F7EE</color>

    <!-- 文本层级 -->
    <color name="text_primary">#1B2340</color>
    <color name="text_secondary">#6B7394</color>
    <color name="text_tertiary">#A0A6BF</color>

    <!-- 分隔线与标签 -->
    <color name="divider">#EEF0F6</color>
    <color name="tag_orange_bg">#FFF3E6</color>
    <color name="tag_orange_text">#F08C2E</color>
    <color name="tag_blue_bg">#E8EDFE</color>
    <color name="tag_blue_text">#3A5BF0</color>
    <color name="tag_red_bg">#FDEBEC</color>
    <color name="tag_red_text">#F0484C</color>

    <!-- 图表配色 -->
    <color name="chart_cash">#3A5BF0</color>
    <color name="chart_fixed">#4FC3F7</color>
    <color name="chart_equity">#9C8CFF</color>
    <color name="chart_gradient_end">#003A5BF0</color>

    <color name="white">#FFFFFF</color>
    <color name="black">#000000</color>
</resources>
```

---

### res/values/strings.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">AssetDashboard</string>
    <string name="total_asset">总资产 (元)</string>
    <string name="yesterday_profit">昨日收益</string>
    <string name="total_profit_rate">累计收益率</string>
    <string name="trend_title">收益走势</string>
    <string name="period_week">近7日</string>
    <string name="period_month">近1月</string>
    <string name="distribution_title">资产分布</string>
    <string name="quick_transfer_in">转入</string>
    <string name="quick_transfer_out">转出</string>
    <string name="quick_plan">定投计划</string>
    <string name="quick_bill">收益账单</string>
    <string name="holdings_title">我的持仓</string>
    <string name="sort_by_profit">按收益</string>
    <string name="sort_by_amount">按金额</string>
    <string name="cash">现金</string>
    <string name="fixed_income">固收</string>
    <string name="equity">权益</string>
</resources>
```

---

### res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/card_bg" />
    <corners android:radius="16dp" />
</shape>
```

---

### res/drawable/bg_asset_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="135"
        android:endColor="@color/primary_dark"
        android:startColor="@color/primary"
        android:type="linear" />
    <corners android:radius="20dp" />
</shape>
```

---

### res/drawable/bg_quick_action.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#1F3A5BF0">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/primary_light" />
            <corners android:radius="14dp" />
        </shape>
    </item>
</ripple>
```

---

### res/drawable/bg_period_tab.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/primary" />
            <corners android:radius="12dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/primary_light" />
            <corners android:radius="12dp" />
        </shape>
    </item>
</selector>
```

---

### res/drawable/bg_sort_tab.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/primary_light" />
            <stroke android:width="1dp" android:color="@color/primary" />
            <corners android:radius="10dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/card_bg" />
            <stroke android:width="1dp" android:color="@color/divider" />
            <corners android:radius="10dp" />
        </shape>
    </item>
</selector>
```

---

### res/drawable/bg_tag_low.xml / bg_tag_mid.xml / bg_tag_high.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- bg_tag_low.xml -->
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tag_blue_bg" />
    <corners android:radius="4dp" />
</shape>
```

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- bg_tag_mid.xml -->
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tag_orange_bg" />
    <corners android:radius="4dp" />
</shape>
```

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- bg_tag_high.xml -->
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tag_red_bg" />
    <corners android:radius="4dp" />
</shape>
```

---

### res/drawable/ic_eye_open.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5c-1.73,-4.39 -6,-7.5 -11,-7.5zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zM12,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z" />
</vector>
```

---

### res/drawable/ic_eye_closed.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M12,7c2.76,0 5,2.24 5,5 0,0.65 -0.13,1.26 -0.36,1.83l2.92,2.92c1.51,-1.26 2.7,-2.89 3.43,-4.75 -1.73,-4.39 -6,-7.5 -11,-7.5 -1.4,0 -2.74,0.25 -3.98,0.7l2.16,2.16C10.74,7.13 11.35,7 12,7zM2,4.27l2.28,2.28 0.46,0.46C3.08,8.3 1.78,10.02 1,12c1.73,4.39 6,7.5 11,7.5 1.55,0 3.03,-0.3 4.38,-0.84l0.42,0.42L19.73,22 21,20.73 3.27,3 2,4.27zM7.53,9.8l1.55,1.55c-0.05,0.21 -0.08,0.43 -0.08,0.65 0,1.66 1.34,3 3,3 0.22,0 0.44,-0.03 0.65,-0.08l1.55,1.55c-0.67,0.33 -1.41,0.53 -2.2,0.53 -2.76,0 -5,-2.24 -5,-5 0,-0.79 0.2,-1.53 0.53,-2.2zM11.84,9.02l3.15,3.15 0.02,-0.16c0,-1.66 -1.34,-3 -3,-3l-0.17,0.01z" />
</vector>
```

---

### res/drawable/ic_transfer_in.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary"
        android:pathData="M19,3H5C3.9,3 3,3.9 3,5v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V5C21,3.9 20.1,3 19,3zM19,19H5V5h14V19zM12,7l-4,4h3v4h2v-4h3L12,7z" />
</vector>
```

---

### res/drawable/ic_transfer_out.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary"
        android:pathData="M19,3H5C3.9,3 3,3.9 3,5v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V5C21,3.9 20.1,3 19,3zM19,19H5V5h14V19zM13,7h-2v4H8l4,4 4,-4h-3V7z" />
</vector>
```

---

### res/drawable/ic_plan.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary"
        android:pathData="M20,3h-1V1h-2v2H7V1H5v2H4C2.9,3 2,3.9 2,5v16c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V5C22,3.9 21.1,3 20,3zM20,21H4V8h16V21zM11.56,17.46l4.5,-4.5 -1.41,-1.41 -3.09,3.09 -1.71,-1.71 -1.41,1.41L11.56,17.46z" />
</vector>
```

---

### res/drawable/ic_bill.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary"
        android:pathData="M14,2H6C4.9,2 4,2.9 4,4v16c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V8L14,2zM13,9V3.5L18.5,9H13zM8,12h8v2H8V12zM8,16h8v2H8V16zM8,8h3v2H8V8z" />
</vector>
```

---

### res/layout/item_holding.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginHorizontal="16dp"
    android:layout_marginTop="8dp"
    android:background="@drawable/bg_card"
    android:padding="16dp">

    <TextView
        android:id="@+id/tvName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvRiskTag"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="稳盈债券增强 90 天" />

    <TextView
        android:id="@+id/tvRiskTag"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="8dp"
        android:background="@drawable/bg_tag_low"
        android:paddingHorizontal="6dp"
        android:paddingVertical="2dp"
        android:textColor="@color/tag_blue_text"
        android:textSize="10sp"
        app:layout_constraintBottom_toBottomOf="@id/tvName"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvName"
        tools:text="低风险" />

    <TextView
        android:id="@+id/tvAmountLabel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:text="持有金额"
        android:textColor="@color/text_tertiary"
        android:textSize="12sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvName" />

    <TextView
        android:id="@+id/tvAmount"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="6dp"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintBaseline_toBaselineOf="@id/tvAmountLabel"
        app:layout_constraintStart_toEndOf="@id/tvAmountLabel"
        tools:text="¥52,300.00" />

    <TextView
        android:id="@+id/tvDailyProfit"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintBaseline_toBaselineOf="@id/tvAmountLabel"
        app:layout_constraintEnd_toEndOf="parent"
        tools:text="+38.20"
        tools:textColor="@color/rise_red" />

    <TextView
        android:id="@+id/tvDailyProfitRate"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvDailyProfit"
        tools:text="+0.07%"
        tools:textColor="@color/rise_red" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_bg"
    android:fillViewport="true"
    tools:context=".MainActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingBottom="24dp">

        <!-- 顶部标题 -->
        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingHorizontal="20dp"
            android:paddingTop="48dp"
            android:paddingBottom="12dp"
            android:text="我的资产"
            android:textColor="@color/text_primary"
            android:textSize="20sp"
            android:textStyle="bold" />

        <!-- 总资产核心卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:background="@drawable/bg_asset_card"
            android:padding="20dp">

            <TextView
                android:id="@+id/tvTotalAssetLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/total_asset"
                android:textColor="#B8C4FF"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageView
                android:id="@+id/ivEye"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:contentDescription="切换资产可见性"
                android:padding="2dp"
                android:src="@drawable/ic_eye_open"
                app:layout_constraintBottom_toBottomOf="@id/tvTotalAssetLabel"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvTotalAssetLabel"
                app:tint="#B8C4FF" />

            <TextView
                android:id="@+id/tvTotalAsset"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:includeFontPadding="false"
                android:textColor="@color/white"
                android:textSize="34sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAssetLabel"
                tools:text="¥ 286,540.28" />

            <TextView
                android:id="@+id/tvYesterdayLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:text="@string/yesterday_profit"
                android:textColor="#B8C4FF"
                android:textSize="12sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAsset" />

            <TextView
                android:id="@+id/tvYesterdayProfit"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textColor="@color/white"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvYesterdayLabel"
                tools:text="+128.66" />

            <TextView
                android:id="@+id/tvTotalRateLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/total_profit_rate"
                android:textColor="#B8C4FF"
                android:textSize="12sp"
                app:layout_constraintBottom_toBottomOf="@id/tvYesterdayLabel"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvYesterdayLabel" />

            <TextView
                android:id="@+id/tvTotalProfitRate"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textColor="@color/white"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalRateLabel"
                tools:text="+5.32%" />

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 快捷功能入口栏 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="16dp"
            android:baselineAligned="false"
            android:orientation="horizontal">

            <LinearLayout
                android:id="@+id/quickTransferIn"
                style="@style/QuickActionStyle">

                <ImageView
                    style="@style/QuickActionIcon"
                    android:contentDescription="@string/quick_transfer_in"
                    android:src="@drawable/ic_transfer_in" />

                <TextView
                    style="@style/QuickActionText"
                    android:text="@string/quick_transfer_in" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/quickTransferOut"
                style="@style/QuickActionStyle">

                <ImageView
                    style="@style/QuickActionIcon"
                    android:contentDescription="@string/quick_transfer_out"
                    android:src="@drawable/ic_transfer_out" />

                <TextView
                    style="@style/QuickActionText"
                    android:text="@string/quick_transfer_out" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/quickPlan"
                style="@style/QuickActionStyle">

                <ImageView
                    style="@style/QuickActionIcon"
                    android:contentDescription="@string/quick_plan"
                    android:src="@drawable/ic_plan" />

                <TextView
                    style="@style/QuickActionText"
                    android:text="@string/quick_plan" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/quickBill"
                style="@style/QuickActionStyle">

                <ImageView
                    style="@style/QuickActionIcon"
                    android:contentDescription="@string/quick_bill"
                    android:src="@drawable/ic_bill" />

                <TextView
                    style="@style/QuickActionText"
                    android:text="@string/quick_bill" />
            </LinearLayout>

        </LinearLayout>

        <!-- 收益走势图卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="16dp"
            android:background="@drawable/bg_card"
            android:padding="16dp">

            <TextView
                android:id="@+id/tvTrendTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/trend_title"
                android:textColor="@color/text_primary"
                android:textSize="15sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvPeriodWeek"
                android:layout_width="0dp"
                android:layout_height="28dp"
                android:background="@drawable/bg_period_tab"
                android:gravity="center"
                android:paddingHorizontal="12dp"
                android:text="@string/period_week"
                android:textSize="12sp"
                app:layout_constraintEnd_toStartOf="@id/tvPeriodMonth"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvPeriodMonth"
                android:layout_width="0dp"
                android:layout_height="28dp"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_period_tab"
                android:gravity="center"
                android:paddingHorizontal="12dp"
                android:text="@string/period_month"
                android:textSize="12sp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <com.example.assetdashboard.view.LineChartView
                android:id="@+id/lineChartView"
                android:layout_width="match_parent"
                android:layout_height="180dp"
                android:layout_marginTop="12dp"
                app:layout_constraintTop_toBottomOf="@id/tvTrendTitle" />

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 资产分布环形图卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="16dp"
            android:background="@drawable/bg_card"
            android:padding="16dp">

            <TextView
                android:id="@+id/tvDistributionTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/distribution_title"
                android:textColor="@color/text_primary"
                android:textSize="15sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <com.example.assetdashboard.view.DonutChartView
                android:id="@+id/donutChartView"
                android:layout_width="150dp"
                android:layout_height="150dp"
                android:layout_marginTop="12dp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvDistributionTitle" />

            <LinearLayout
                android:id="@+id/legendContainer"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:orientation="vertical"
                app:layout_constraintBottom_toBottomOf="@id/donutChartView"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/donutChartView"
                app:layout_constraintTop_toTopOf="@id/donutChartView">

                <LinearLayout style="@style/LegendRowStyle">

                    <View
                        android:id="@+id/dotCash"
                        style="@style/LegendDotStyle"
                        android:background="@color/chart_cash" />

                    <TextView
                        style="@style/LegendLabelStyle"
                        android:text="@string/cash" />

                    <TextView
                        android:id="@+id/tvCashRatio"
                        style="@style/LegendValueStyle"
                        tools:text="20.0%" />
                </LinearLayout>

                <LinearLayout style="@style/LegendRowStyle">

                    <View
                        android:id="@+id/dotFixed"
                        style="@style/LegendDotStyle"
                        android:background="@color/chart_fixed" />

                    <TextView
                        style="@style/LegendLabelStyle"
                        android:text="@string/fixed_income" />

                    <TextView
                        android:id="@+id/tvFixedRatio"
                        style="@style/LegendValueStyle"
                        tools:text="45.0%" />
                </LinearLayout>

                <LinearLayout style="@style/LegendRowStyle">

                    <View
                        android:id="@+id/dotEquity"
                        style="@style/LegendDotStyle"
                        android:background="@color/chart_equity" />

                    <TextView
                        style="@style/LegendLabelStyle"
                        android:text="@string/equity" />

                    <TextView
                        android:id="@+id/tvEquityRatio"
                        style="@style/LegendValueStyle"
                        tools:text="35.0%" />
                </LinearLayout>

            </LinearLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 持仓列表标题 + 排序 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="20dp">

            <TextView
                android:id="@+id/tvHoldingsTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/holdings_title"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvSortProfit"
                android:layout_width="wrap_content"
                android:layout_height="28dp"
                android:background="@drawable/bg_sort_tab"
                android:gravity="center"
                android:paddingHorizontal="12dp"
                android:text="@string/sort_by_profit"
                android:textSize="12sp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toStartOf="@id/tvSortAmount"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvSortAmount"
                android:layout_width="wrap_content"
                android:layout_height="28dp"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_sort_tab"
                android:gravity="center"
                android:paddingHorizontal="12dp"
                android:text="@string/sort_by_amount"
                android:textSize="12sp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 持仓列表（NestedScrollView 内禁止嵌套滚动） -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvHoldings"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="4dp"
            android:nestedScrollingEnabled="false"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            tools:listitem="@layout/item_holding" />

    </LinearLayout>

</androidx.core.widget.NestedScrollView>
```

---

### res/values/styles.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="QuickActionStyle">
        <item name="android:layout_width">0dp</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_weight">1</item>
        <item name="android:orientation">vertical</item>
        <item name="android:gravity">center</item>
        <item name="android:background">@drawable/bg_quick_action</item>
        <item name="android:layout_marginEnd">8dp</item>
        <item name="android:paddingTop">12dp</item>
        <item name="android:paddingBottom">12dp</item>
        <item name="android:clickable">true</item>
        <item name="android:focusable">true</item>
    </style>

    <style name="QuickActionIcon">
        <item name="android:layout_width">22dp</item>
        <item name="android:layout_height">22dp</item>
    </style>

    <style name="QuickActionText">
        <item name="android:layout_width">wrap_content</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_marginTop">6dp</item>
        <item name="android:textColor">@color/primary_dark</item>
        <item name="android:textSize">12sp</item>
        <item name="android:textStyle">bold</item>
    </style>

    <style name="LegendRowStyle">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:orientation">horizontal</item>
        <item name="android:gravity">center_vertical</item>
        <item name="android:paddingTop">6dp</item>
        <item name="android:paddingBottom">6dp</item>
    </style>

    <style name="LegendDotStyle">
        <item name="android:layout_width">8dp</item>
        <item name="android:layout_height">8dp</item>
    </style>

    <style name="LegendLabelStyle">
        <item name="android:layout_width">0dp</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_weight">1</item>
        <item name="android:layout_marginStart">8dp</item>
        <item name="android:textColor">@color/text_secondary</item>
        <item name="android:textSize">13sp</item>
    </style>

    <style name="LegendValueStyle">
        <item name="android:layout_width">wrap_content</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:textColor">@color/text_primary</item>
        <item name="android:textSize="13sp</item>
        <item name="android:textStyle">bold</item>
    </style>

</resources>
```

---

### view/LineChartView.kt

```kotlin
package com.example.assetdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import com.example.assetdashboard.R
import kotlin.math.abs
import kotlin.math.max

/**
 * 收益走势折线图：带渐变填充、数据点与辅助网格线。
 */
class LineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var data: List<Float> = emptyList()

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.primary)
        style = Paint.Style.STROKE
        strokeWidth = 4f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.primary)
        style = Paint.Style.FILL
    }

    private val pointInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.divider)
        strokeWidth = 1f
    }

    private val zeroLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.text_tertiary)
        strokeWidth = 1f
        pathEffect = android.graphics.DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }

    private val linePath = Path()
    private val fillPath = Path()

    private val paddingLeft = 8f
    private val paddingRight = 8f
    private val paddingTop = 16f
    private val paddingBottom = 16f
    private val pointRadius = 8f

    fun setData(points: List<Float>) {
        data = points
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.size < 2) return

        val w = width.toFloat()
        val h = height.toFloat()
        val chartW = w - paddingLeft - paddingRight
        val chartH = h - paddingTop - paddingBottom

        val maxAbs = max(1f, data.maxOf { abs(it) })

        val stepX = chartW / (data.size - 1)

        fun xOf(i: Int) = paddingLeft + i * stepX
        fun yOf(v: Float) = paddingTop + chartH / 2f - (v / maxAbs) * (chartH / 2f)

        // 网格线（上/下边界）
        canvas.drawLine(paddingLeft, paddingTop, w - paddingRight, paddingTop, gridPaint)
        canvas.drawLine(paddingLeft, h - paddingBottom, w - paddingRight, h - paddingBottom, gridPaint)
        // 零轴虚线
        val zeroY = yOf(0f)
        canvas.drawLine(paddingLeft, zeroY, w - paddingRight, zeroY, zeroLinePaint)

        // 折线路径
        linePath.reset()
        fillPath.reset()
        data.forEachIndexed { i, v ->
            val x = xOf(i)
            val y = yOf(v)
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, zeroY)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(xOf(data.size - 1), zeroY)
        fillPath.close()

        // 渐变填充
        fillPaint.shader = LinearGradient(
            0f, paddingTop, 0f, h - paddingBottom,
            context.getColor(R.color.primary),
            context.getColor(R.color.chart_gradient_end),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(fillPath, fillPaint)
        fillPaint.shader = null

        // 折线
        canvas.drawPath(linePath, linePaint)

        // 数据点
        data.forEachIndexed { i, v ->
            val x = xOf(i)
            val y = yOf(v)
            canvas.drawCircle(x, y, pointRadius, pointPaint)
            canvas.drawCircle(x, y, pointRadius / 2f, pointInnerPaint)
        }
    }
}
```

---

### view/DonutChartView.kt

```kotlin
package com.example.assetdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.example.assetdashboard.R

/**
 * 资产分布环形图：三段圆弧（现金 / 固收 / 权益），间隙分隔，中心显示占比主题。
 */
class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var ratios = listOf(0.20f, 0.45f, 0.35f)
    private var colors = listOf(
        context.getColor(R.color.chart_cash),
        context.getColor(R.color.chart_fixed),
        context.getColor(R.color.chart_equity)
    )

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }

    private val rect = RectF()
    private val gapAngle = 4f
    private var strokeWidthDp = 22f

    fun setRatios(list: List<Float>) {
        ratios = list
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = minOf(width, height).toFloat()
        val strokeW = strokeWidthDp * resources.displayMetrics.density
        arcPaint.strokeWidth = strokeW

        val half = strokeW / 2f + 4f * resources.displayMetrics.density
        rect.set(half, half, size - half, size - half)

        val totalGap = gapAngle * ratios.size
        val available = 360f - totalGap
        var startAngle = -90f + gapAngle / 2f

        ratios.forEachIndexed { i, ratio ->
            val sweep = ratio * available
            arcPaint.color = colors[i % colors.size]
            canvas.drawArc(rect, startAngle, sweep, false, arcPaint)
            startAngle += sweep + gapAngle
        }
    }
}
```

---

### model/Holding.kt

```kotlin
package com.example.assetdashboard.model

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

data class Holding(
    val name: String,
    val riskLabel: String,
    @DrawableRes val riskTagBg: Int,
    @ColorRes val riskTagColor: Int,
    val amount: Double,
    val dailyProfit: Double,
    val dailyProfitRate: Double
)
```

---

### HoldingAdapter.kt（与 MainActivity 同包）

```kotlin
package com.example.assetdashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.assetdashboard.databinding.ItemHoldingBinding
import com.example.assetdashboard.model.Holding
import java.text.DecimalFormat

class HoldingAdapter : ListAdapter<Holding, HoldingAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Holding>() {
            override fun areItemsTheSame(oldItem: Holding, newItem: Holding) =
                oldItem.name == newItem.name

            override fun areContentsTheSame(oldItem: Holding, newItem: Holding) = oldItem == newItem
        }
    }

    private val amountFmt = DecimalFormat("#,##0.00")
    private val profitFmt = DecimalFormat("+0.00;-0.00")
    private val rateFmt = DecimalFormat("+0.00%;-0.00%")

    class VH(val binding: ItemHoldingBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHoldingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        val ctx = holder.itemView.context
        with(holder.binding) {
            tvName.text = item.name
            tvRiskTag.text = item.riskLabel
            tvRiskTag.setBackgroundResource(item.riskTagBg)
            tvRiskTag.setTextColor(ContextCompat.getColor(ctx, item.riskTagColor))
            tvAmount.text = "¥${amountFmt.format(item.amount)}"
            tvDailyProfit.text = profitFmt.format(item.dailyProfit)
            tvDailyProfitRate.text = rateFmt.format(item.dailyProfitRate / 100.0)

            val profitColor = ContextCompat.getColor(
                ctx,
                if (item.dailyProfit >= 0) R.color.rise_red else R.color.fall_green
            )
            tvDailyProfit.setTextColor(profitColor)
            tvDailyProfitRate.setTextColor(profitColor)
        }
    }
}
```

---

### MainActivity.kt

```kotlin
package com.example.assetdashboard

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.assetdashboard.databinding.ActivityMainBinding
import com.example.assetdashboard.model.Holding
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val holdingAdapter = HoldingAdapter()

    private var isAmountVisible = true
    private var isWeekPeriod = true
    private var sortMode = SortMode.BY_PROFIT
    private var sortAscending = false

    private enum class SortMode { BY_PROFIT, BY_AMOUNT }

    // ---- Mock 数据 ----
    private val totalAsset = 286540.28
    private val yesterdayProfit = 128.66
    private val totalProfitRate = 0.0532

    private val weekTrend = listOf(-36.2f, 52.8f, 18.4f, -12.6f, 88.3f, -20.1f, 128.66f)
    private val monthTrend = listOf(
        -42f, 15f, 63f, 30f, -18f, 72f, 55f, -35f, 92f, 40f,
        -10f, 66f, 120f, 84f, -25f, 48f, 95f, 30f, 60f, 128.66f
    )

    private val distribution = listOf(0.20f, 0.45f, 0.35f)

    private val holdings = mutableListOf(
        Holding(
            name = "稳盈债券增强 90 天", riskLabel = "低风险",
            riskTagBg = R.drawable.bg_tag_low, riskTagColor = R.color.tag_blue_text,
            amount = 52300.00, dailyProfit = 11.80, dailyProfitRate = 0.02
        ),
        Holding(
            name = "沪深 300 指数增强 A", riskLabel = "高风险",
            riskTagBg = R.drawable.bg_tag_high, riskTagColor = R.color.tag_red_text,
            amount = 98500.00, dailyProfit = 186.42, dailyProfitRate = 0.19
        ),
        Holding(
            name = "安心活期宝", riskLabel = "低风险",
            riskTagBg = R.drawable.bg_tag_low, riskTagColor = R.color.tag_blue_text,
            amount = 35200.00, dailyProfit = 2.75, dailyProfitRate = 0.01
        ),
        Holding(
            name = "优选混合 FOF 三期", riskLabel = "中风险",
            riskTagBg = R.drawable.bg_tag_mid, riskTagColor = R.color.tag_orange_text,
            amount = 100540.28, dailyProfit = -72.31, dailyProfitRate = -0.07
        )
    )

    private val moneyFmt = DecimalFormat("#,##0.00")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTotalCard()
        setupQuickActions()
        setupTrendChart()
        setupDistribution()
        setupHoldings()
    }

    // ---- 1. 总资产卡片 ----
    private fun setupTotalCard() {
        renderAssetCard()
        binding.ivEye.setOnClickListener {
            isAmountVisible = !isAmountVisible
            binding.ivEye.setImageResource(
                if (isAmountVisible) R.drawable.ic_eye_open else R.drawable.ic_eye_closed
            )
            renderAssetCard()
        }
    }

    private fun renderAssetCard() {
        val profitColor = ContextCompat.getColor(
            this, if (yesterdayProfit >= 0) R.color.rise_red else R.color.fall_green
        )
        // 卡片深色底上，涨跌色采用更亮的版本
        val brightProfitColor = if (yesterdayProfit >= 0) 0xFFFF8A8D.toInt() else 0xFF6FE39C.toInt()

        if (isAmountVisible) {
            binding.tvTotalAsset.text = "¥ ${moneyFmt.format(totalAsset)}"
            binding.tvYesterdayProfit.text =
                (if (yesterdayProfit >= 0) "+" else "") + moneyFmt.format(yesterdayProfit)
            binding.tvTotalProfitRate.text =
                (if (totalProfitRate >= 0) "+" else "") + String.format("%.2f", totalProfitRate * 100) + "%"
        } else {
            binding.tvTotalAsset.text = "¥ ****.**"
            binding.tvYesterdayProfit.text = "+****"
            binding.tvTotalProfitRate.text = "+**.**%"
        }
        binding.tvYesterdayProfit.setTextColor(brightProfitColor)
        binding.tvTotalProfitRate.setTextColor(brightProfitColor)
        @Suppress("UNUSED_EXPRESSION") profitColor // 语义色在列表项中使用，此处保留深色卡片专用亮色
    }

    // ---- 3. 快捷功能入口 ----
    private fun setupQuickActions() {
        binding.quickTransferIn.setOnClickListener { showToast("转入") }
        binding.quickTransferOut.setOnClickListener { showToast("转出") }
        binding.quickPlan.setOnClickListener { showToast("定投计划") }
        binding.quickBill.setOnClickListener { showToast("收益账单") }
    }

    private fun showToast(action: String) {
        Toast.makeText(this, "即将打开「$action」", Toast.LENGTH_SHORT).show()
    }

    // ---- 2a. 收益走势：周期 Tab 切换 ----
    private fun setupTrendChart() {
        applyPeriod()
        binding.tvPeriodWeek.setOnClickListener {
            if (!isWeekPeriod) {
                isWeekPeriod = true
                applyPeriod()
            }
        }
        binding.tvPeriodMonth.setOnClickListener {
            if (isWeekPeriod) {
                isWeekPeriod = false
                applyPeriod()
            }
        }
    }

    private fun applyPeriod() {
        binding.tvPeriodWeek.isSelected = isWeekPeriod
        binding.tvPeriodMonth.isSelected = !isWeekPeriod
        binding.tvPeriodWeek.setTextColor(
            ContextCompat.getColor(this, if (isWeekPeriod) R.color.white else R.color.primary_dark)
        )
        binding.tvPeriodMonth.setTextColor(
            ContextCompat.getColor(this, if (!isWeekPeriod) R.color.white else R.color.primary_dark)
        )
        binding.lineChartView.setData(if (isWeekPeriod) weekTrend else monthTrend)
    }

    // ---- 2b. 资产分布环形图 ----
    private fun setupDistribution() {
        binding.donutChartView.setRatios(distribution)
        binding.tvCashRatio.text = String.format("%.1f%%", distribution[0] * 100)
        binding.tvFixedRatio.text = String.format("%.1f%%", distribution[1] * 100)
        binding.tvEquityRatio.text = String.format("%.1f%%", distribution[2] * 100)
    }

    // ---- 4. 持仓列表与排序 ----
    private fun setupHoldings() {
        binding.rvHoldings.adapter = holdingAdapter
        binding.rvHoldings.itemAnimator = null
        applySort()

        binding.tvSortProfit.setOnClickListener {
            if (sortMode == SortMode.BY_PROFIT) {
                sortAscending = !sortAscending
            } else {
                sortMode = SortMode.BY_PROFIT
                sortAscending = false
            }
            applySort()
        }
        binding.tvSortAmount.setOnClickListener {
            if (sortMode == SortMode.BY_AMOUNT) {
                sortAscending = !sortAscending
            } else {
                sortMode = SortMode.BY_AMOUNT
                sortAscending = false
            }
            applySort()
        }
    }

    private fun applySort() {
        val sorted = when (sortMode) {
            SortMode.BY_PROFIT -> holdings.sortedBy { it.dailyProfit }
            SortMode.BY_AMOUNT -> holdings.sortedBy { it.amount }
        }.let { if (sortAscending) it else it.reversed() }

        holdingAdapter.submitList(sorted)

        binding.tvSortProfit.isSelected = sortMode == SortMode.BY_PROFIT
        binding.tvSortAmount.isSelected = sortMode == SortMode.BY_AMOUNT
        binding.tvSortProfit.setTextColor(
            ContextCompat.getColor(
                this,
                if (sortMode == SortMode.BY_PROFIT) R.color.primary else R.color.text_secondary
            )
        )
        binding.tvSortAmount.setTextColor(
            ContextCompat.getColor(
                this,
                if (sortMode == SortMode.BY_AMOUNT) R.color.primary else R.color.text_secondary
            )
        )
        // 箭头指示排序方向
        val arrow = if (sortAscending) " ↑" else " ↓"
        binding.tvSortProfit.text = getString(R.string.sort_by_profit) +
            if (sortMode == SortMode.BY_PROFIT) arrow else ""
        binding.tvSortAmount.text = getString(R.string.sort_by_amount) +
            if (sortMode == SortMode.BY_AMOUNT) arrow else ""
    }
}
```

---

### 补充说明（集成要点）

- **包名**：代码使用 `com.example.assetdashboard`，放入项目时请整体替换为你实际的 applicationId。
- **ViewBinding**：需在模块 `build.gradle` 中开启 `buildFeatures { viewBinding = true }`。
- **theme**：`MainActivity` 继承 `AppCompatActivity`，主题建议使用 `Theme.Material3.Light.NoActionBar` 或任意浅色 NoActionBar 主题，以保证状态栏区域与顶部 48dp padding 协调。
- **自定义 View 包路径**：`view/LineChartView.kt`、`view/DonutChartView.kt` 需与 XML 中 `com.example.assetdashboard.view.*` 引用一致。
- **排序交互**：点击同一 Tab 切换升/降序（标题后带 ↑/↓ 指示），点击另一 Tab 则切换排序维度，默认按收益降序。