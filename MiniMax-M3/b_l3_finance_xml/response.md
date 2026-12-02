**设计思路简述**

整体采用「清爽金融风」：浅灰底（#F5F7FA）+ 深墨绿主色（#0E7C66）+ 白色大圆角卡片，用色彩语义区分涨跌（红涨绿跌，符合国内习惯）。总资产卡使用深色渐变突出核心数字，眼睛图标切换脱敏；图表区用自定义 View 实现折线渐变填充 + 环形资产分布；持仓列表通过 Chip 式排序切换并联动列表刷新。间距统一 16dp/8dp 栅格，圆角统一 16dp/24dp 两级，保证视觉节奏一致。

---

**app/src/main/res/values/colors.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_bg">#F5F7FA</color>
    <color name="white">#FFFFFF</color>
    <color name="text_primary">#1A2B3C</color>
    <color name="text_secondary">#8A94A6</color>
    <color name="text_tertiary">#B9C0CC</color>
    <color name="brand_primary">#0E7C66</color>
    <color name="brand_dark">#0A5C4D</color>
    <color name="brand_light">#E6F4F1</color>
    <color name="profit_red">#E5484D</color>
    <color name="loss_green">#1BA954</color>
    <color name="card_cash">#0E7C66</color>
    <color name="card_fixed">#3E8FC4</color>
    <color name="card_equity">#E8A13C</color>
    <color name="divider">#EEF1F5</color>
    <color name="chip_selected_bg">#0E7C66</color>
    <color name="chip_normal_bg">#F0F2F5</color>
    <color name="icon_bg_1">#E6F4F1</color>
    <color name="icon_bg_2">#E9F1FA</color>
    <color name="icon_bg_3">#FBF1E4</color>
    <color name="icon_bg_4">#F3E9F7</color>
</resources>
```

**app/src/main/res/drawable/bg_card_white.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="16dp" />
</shape>
```

**app/src/main/res/drawable/bg_asset_card.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="135"
        android:startColor="#0E7C66"
        android:centerColor="#0A6B58"
        android:endColor="#08453B"
        android:type="linear" />
    <corners android:radius="20dp" />
</shape>
```

**app/src/main/res/drawable/bg_chip_selected.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/chip_selected_bg" />
    <corners android:radius="14dp" />
</shape>
```

**app/src/main/res/drawable/bg_chip_normal.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/chip_normal_bg" />
    <corners android:radius="14dp" />
</shape>
```

**app/src/main/res/drawable/bg_icon_circle.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/icon_bg_1" />
</shape>
```

**app/src/main/res/drawable/bg_risk_tag.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#FFF4E5" />
    <corners android:radius="4dp" />
</shape>
```

**app/src/main/res/drawable/ic_eye_open.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5C21.27,7.61 17,4.5 12,4.5zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zM12,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z" />
</vector>
```

**app/src/main/res/drawable/ic_eye_closed.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,6.5c-3.79,0 -7.17,2.13 -8.82,5.5C4.83,15.37 8.21,17.5 12,17.5s7.17,-2.13 8.82,-5.5C19.17,8.63 15.79,6.5 12,6.5zM12,15.5c-1.93,0 -3.5,-1.57 -3.5,-3.5S10.07,8.5 12,8.5s3.5,1.57 3.5,3.5 -1.57,3.5 -3.5,3.5zM3,4.27l1.28,-1.27L19.73,18.46l-1.27,1.27L3,4.27z" />
</vector>
```

**app/src/main/res/drawable/ic_transfer_in.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp" android:height="22dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#0E7C66"
        android:pathData="M12,4l-7,7h4v7h6v-7h4L12,4zM4,20v2h16v-2L4,20z" />
</vector>
```

**app/src/main/res/drawable/ic_transfer_out.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp" android:height="22dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#3E8FC4"
        android:pathData="M13,13l7,-7L16,6L16,4h8v8h-2L22,8.41l-7,7L13,13zM4,20h16v2L4,22v-2z" />
</vector>
```

**app/src/main/res/drawable/ic_plan.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp" android:height="22dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#E8A13C"
        android:pathData="M19,4h-1L18,2h-2v2L8,4L8,2L6,2v2L5,4c-1.11,0 -1.99,0.9 -1.99,2L3,20c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2L21,6c0,-1.1 -0.9,-2 -2,-2zM19,20L5,20L5,10h14v10zM19,8L5,8L5,6h14v2zM7,12h5v5L7,17z" />
</vector>
```

**app/src/main/res/drawable/ic_bill.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp" android:height="22dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#9B59B6"
        android:pathData="M19,3L5,3c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2L21,5c0,-1.1 -0.9,-2 -2,-2zM7,7h10v2L7,9L7,7zM7,11h10v2L7,13v-2zM7,15h7v2L7,17v-2z" />
</vector>
```

**app/src/main/res/layout/activity_main.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView
    xmlns:android="http://schemas.android.com/apk/res/android"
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
        android:paddingHorizontal="16dp"
        android:paddingTop="16dp"
        android:paddingBottom="32dp">

        <!-- 顶部标题栏 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/tvGreeting"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:text="早安，理财小能手"
                android:textColor="@color/text_primary"
                android:textSize="20sp"
                android:textStyle="bold"
                tools:text="早安，理财小能手" />

            <ImageView
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:background="@drawable/bg_icon_circle"
                android:contentDescription="消息"
                android:padding="8dp"
                android:src="@drawable/ic_bill" />
        </LinearLayout>

        <!-- 1. 总资产核心卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardAsset"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:background="@drawable/bg_asset_card"
            android:padding="20dp">

            <TextView
                android:id="@+id/tvAssetLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="总资产（元）"
                android:textColor="#B8DCD4"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageView
                android:id="@+id/ivEye"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:contentDescription="切换显示"
                android:src="@drawable/ic_eye_open"
                app:layout_constraintBottom_toBottomOf="@id/tvAssetLabel"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvAssetLabel" />

            <TextView
                android:id="@+id/tvTotalAsset"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:textColor="@color/white"
                android:textSize="34sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvAssetLabel"
                tools:text="¥ 126,842.56" />

            <!-- 昨日收益 -->
            <LinearLayout
                android:id="@+id/groupYesterday"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:orientation="vertical"
                app:layout_constraintEnd_toStartOf="@id/groupCumulative"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAsset"
                app:layout_constraintHorizontal_weight="1">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="昨日收益"
                    android:textColor="#B8DCD4"
                    android:textSize="12sp" />

                <TextView
                    android:id="@+id/tvYesterdayProfit"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:textColor="@color/profit_red"
                    android:textSize="18sp"
                    android:textStyle="bold"
                    tools:text="+128.45" />
            </LinearLayout>

            <!-- 累计收益率 -->
            <LinearLayout
                android:id="@+id/groupCumulative"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/groupYesterday"
                app:layout_constraintTop_toTopOf="@id/groupYesterday"
                app:layout_constraintHorizontal_weight="1">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="累计收益率"
                    android:textColor="#B8DCD4"
                    android:textSize="12sp" />

                <TextView
                    android:id="@+id/tvCumulativeRate"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:textColor="@color/profit_red"
                    android:textSize="18sp"
                    android:textStyle="bold"
                    tools:text="+12.36%" />
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 2a. 收益走势卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:background="@drawable/bg_card_white"
            android:orientation="vertical"
            android:padding="16dp">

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
                    android:id="@+id/chipWeek"
                    android:layout_width="wrap_content"
                    android:layout_height="30dp"
                    android:background="@drawable/bg_chip_selected"
                    android:gravity="center"
                    android:paddingHorizontal="14dp"
                    android:text="近7日"
                    android:textColor="@color/white"
                    android:textSize="12sp" />

                <TextView
                    android:id="@+id/chipMonth"
                    android:layout_width="wrap_content"
                    android:layout_height="30dp"
                    android:layout_marginStart="8dp"
                    android:background="@drawable/bg_chip_normal"
                    android:gravity="center"
                    android:paddingHorizontal="14dp"
                    android:text="近1月"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />
            </LinearLayout>

            <TextView
                android:id="@+id/tvPeriodProfit"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:textColor="@color/profit_red"
                android:textSize="14sp"
                android:textStyle="bold"
                tools:text="区间收益 +486.20" />

            <com.example.dashboard.widget.TrendChartView
                android:id="@+id/trendChart"
                android:layout_width="match_parent"
                android:layout_height="180dp"
                android:layout_marginTop="8dp" />
        </LinearLayout>

        <!-- 2b. 资产分布卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:background="@drawable/bg_card_white"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:padding="16dp">

            <com.example.dashboard.widget.DonutView
                android:id="@+id/donutView"
                android:layout_width="120dp"
                android:layout_height="120dp" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <View
                        android:layout_width="10dp"
                        android:layout_height="10dp"
                        android:background="@color/card_cash" />

                    <TextView
                        android:id="@+id/legendCash"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:text="现金 · 35.2%"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <View
                        android:layout_width="10dp"
                        android:layout_height="10dp"
                        android:background="@color/card_fixed" />

                    <TextView
                        android:id="@+id/legendFixed"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:text="固收 · 42.8%"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <View
                        android:layout_width="10dp"
                        android:layout_height="10dp"
                        android:background="@color/card_equity" />

                    <TextView
                        android:id="@+id/legendEquity"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:text="权益 · 22.0%"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>

        <!-- 3. 快捷功能入口栏 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:background="@drawable/bg_card_white"
            android:orientation="horizontal"
            android:paddingVertical="18dp">

            <LinearLayout
                android:id="@+id/btnTransferIn"
                style="@style/QuickActionStyle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1">

                <ImageView
                    android:layout_width="42dp"
                    android:layout_height="42dp"
                    android:background="@drawable/bg_icon_circle"
                    android:contentDescription="转入"
                    android:padding="10dp"
                    android:src="@drawable/ic_transfer_in" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="转入"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/btnTransferOut"
                style="@style/QuickActionStyle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1">

                <ImageView
                    android:layout_width="42dp"
                    android:layout_height="42dp"
                    android:background="@drawable/bg_icon_circle"
                    android:contentDescription="转出"
                    android:padding="10dp"
                    android:src="@drawable/ic_transfer_out" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="转出"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/btnPlan"
                style="@style/QuickActionStyle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1">

                <ImageView
                    android:layout_width="42dp"
                    android:layout_height="42dp"
                    android:background="@drawable/bg_icon_circle"
                    android:contentDescription="定投计划"
                    android:padding="10dp"
                    android:src="@drawable/ic_plan" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="定投计划"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/btnBill"
                style="@style/QuickActionStyle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1">

                <ImageView
                    android:layout_width="42dp"
                    android:layout_height="42dp"
                    android:background="@drawable/bg_icon_circle"
                    android:contentDescription="收益账单"
                    android:padding="10dp"
                    android:src="@drawable/ic_bill" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="收益账单"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp" />
            </LinearLayout>
        </LinearLayout>

        <!-- 4. 持仓产品列表 -->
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
                android:text="我的持仓"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/chipSortByProfit"
                android:layout_width="wrap_content"
                android:layout_height="28dp"
                android:background="@drawable/bg_chip_selected"
                android:gravity="center"
                android:paddingHorizontal="12dp"
                android:text="按收益"
                android:textColor="@color/white"
                android:textSize="12sp" />

            <TextView
                android:id="@+id/chipSortByAmount"
                android:layout_width="wrap_content"
                android:layout_height="28dp"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_chip_normal"
                android:gravity="center"
                android:paddingHorizontal="12dp"
                android:text="按金额"
                android:textColor="@color/text_secondary"
                android:textSize="12sp" />
        </LinearLayout>

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvHoldings"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:nestedScrollingEnabled="false"
            tools:itemCount="4"
            tools:listitem="@layout/item_holding" />
    </LinearLayout>
</androidx.core.widget.NestedScrollView>
```

**app/src/main/res/values/styles.xml**（补充 QuickActionStyle）

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="QuickActionStyle">
        <item name="android:gravity">center</item>
        <item name="android:orientation">vertical</item>
        <item name="android:clickable">true</item>
        <item name="android:focusable">true</item>
        <item name="android:foreground">?attr/selectableItemBackgroundBorderless</item>
    </style>
</resources>
```

**app/src/main/res/layout/item_holding.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="8dp"
    android:background="@drawable/bg_card_white"
    android:gravity="center_vertical"
    android:orientation="horizontal"
    android:padding="16dp">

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
                android:id="@+id/tvName"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textColor="@color/text_primary"
                android:textSize="15sp"
                android:textStyle="bold"
                tools:text="稳健添利债券A" />

            <TextView
                android:id="@+id/tvRiskTag"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_risk_tag"
                android:paddingHorizontal="6dp"
                android:paddingVertical="2dp"
                android:textColor="#E8A13C"
                android:textSize="10sp"
                tools:text="中低风险" />
        </LinearLayout>

        <TextView
            android:id="@+id/tvHoldAmount"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="6dp"
            android:textColor="@color/text_secondary"
            android:textSize="12sp"
            tools:text="持有 ¥48,200.00" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:gravity="end"
        android:orientation="vertical">

        <TextView
            android:id="@+id/tvDailyProfit"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textColor="@color/profit_red"
            android:textSize="15sp"
            android:textStyle="bold"
            tools:text="+12.36" />

        <TextView
            android:id="@+id/tvDailyRate"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="4dp"
            android:textColor="@color/text_secondary"
            android:textSize="11sp"
            tools:text="+0.03%" />
    </LinearLayout>
</LinearLayout>
```

**app/src/main/java/com/example/dashboard/widget/TrendChartView.kt**

```kotlin
package com.example.dashboard.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.dashboard.R
import kotlin.math.max
import kotlin.math.min

class TrendChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 24f
        color = ContextCompat.getColor(context, R.color.text_tertiary)
    }
    private val linePath = Path()
    private val fillPath = Path()

    private var values: List<Float> = emptyList()
    private var labels: List<String> = emptyList()
    private var lastX = 0f
    private var lastY = 0f
    private var shader: Shader? = null

    fun setData(values: List<Float>, labels: List<String>) {
        this.values = values
        this.labels = labels
        shader = null
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.size < 2) return
        val w = width.toFloat()
        val h = height.toFloat()
        val bottomPad = 48f
        val topPad = 24f
        val chartH = h - bottomPad - topPad
        val maxV = max(values.max(), 0.0001f)
        val minV = min(values.min(), 0f)
        val range = max(maxV - minV, 0.0001f)
        val step = w / (values.size - 1)

        linePath.reset()
        fillPath.reset()
        values.forEachIndexed { i, v ->
            val x = i * step
            val y = topPad + chartH * (1 - (v - minV) / range)
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h - bottomPad)
                fillPath.lineTo(x, y)
            } else {
                val prevX = (i - 1) * step
                val prevY = topPad + chartH * (1 - (values[i - 1] - minV) / range)
                val cx = (prevX + x) / 2
                linePath.cubicTo(cx, prevY, cx, y, x, y)
                fillPath.cubicTo(cx, prevY, cx, y, x, y)
            }
            lastX = x
            lastY = y
        }
        fillPath.lineTo(lastX, h - bottomPad)
        fillPath.close()

        if (shader == null) {
            shader = LinearGradient(
                0f, topPad, 0f, h - bottomPad,
                ContextCompat.getColor(context, R.color.brand_primary),
                ContextCompat.getColor(context, android.R.color.transparent),
                Shader.TileMode.CLAMP
            )
            fillPaint.shader = shader
            linePaint.color = ContextCompat.getColor(context, R.color.brand_primary)
        }

        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)

        haloPaint.color = ContextCompat.getColor(context, R.color.brand_light)
        canvas.drawCircle(lastX, lastY, 18f, haloPaint)
        dotPaint.color = ContextCompat.getColor(context, R.color.brand_primary)
        canvas.drawCircle(lastX, lastY, 8f, dotPaint)

        // 简单的 x 轴标签：首、中、尾
        if (labels.isNotEmpty()) {
            val n = labels.size
            listOf(0, (n - 1) / 2, n - 1).forEach { idx ->
                val x = idx * step
                val lw = labelPaint.measureText(labels[idx])
                var lx = x - lw / 2
                lx = lx.coerceIn(0f, w - lw)
                canvas.drawText(labels[idx], lx, h - 12f, labelPaint)
            }
        }
    }
}
```

**app/src/main/java/com/example/dashboard/widget/DonutView.kt**

```kotlin
package com.example.dashboard.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.dashboard.R

class DonutView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val stroke = 26f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke
        strokeCap = Paint.Cap.BUTT
    }
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.white)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textAlign = Paint.Align.CENTER
    }
    private val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_secondary)
        textAlign = Paint.Align.CENTER
    }
    private val rect = RectF()
    private var segments: List<Pair<Int, Float>> = listOf()

    fun setData(colors: List<Int>, ratios: List<Float>) {
        segments = colors.zip(ratios)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val half = stroke / 2 + 4f
        rect.set(half, half, width - half, height - half)
        if (segments.isEmpty()) {
            paint.color = ContextCompat.getColor(context, R.color.divider)
            canvas.drawArc(rect, 0f, 360f, false, paint)
        } else {
            var start = -90f
            segments.forEach { (color, ratio) ->
                paint.color = color
                val sweep = ratio * 360f - 3f
                canvas.drawArc(rect, start, sweep, false, paint)
                start += ratio * 360f
            }
        }
        textPaint.textSize = width * 0.22f
        subTextPaint.textSize = width * 0.11f
        val cx = width / 2f
        val cy = height / 2f
        canvas.drawText("资产", cx, cy - width * 0.04f, subTextPaint)
        canvas.drawText("100%", cx, cy + width * 0.14f, textPaint)
    }
}
```

**app/src/main/java/com/example/dashboard/MainActivity.kt**

```kotlin
package com.example.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.dashboard.databinding.ActivityMainBinding
import com.example.dashboard.databinding.ItemHoldingBinding

data class Holding(
    val name: String,
    val riskTag: String,
    val amount: Double,
    val dailyProfit: Double,
    val dailyRate: Double
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var assetVisible = true
    private var sortByProfit = true

    private val weekProfit = listOf(38.2f, 56.1f, 24.8f, 72.5f, 48.0f, 96.3f, 128.5f)
    private val weekLabels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
    private val monthProfit = listOf(
        120f, 98f, 156f, 134f, 188f, 142f, 210f, 176f, 198f, 164f,
        226f, 190f, 245f, 218f, 262f, 234f, 288f, 254f, 310f, 296f,
        322f, 284f, 348f, 320f, 365f, 338f, 392f, 360f, 418f, 486f
    )
    private val monthLabels = listOf(
        "1日", "2日", "3日", "4日", "5日", "6日", "7日", "8日", "9日", "10日",
        "11日", "12日", "13日", "14日", "15日", "16日", "17日", "18日", "19日", "20日",
        "21日", "22日", "23日", "24日", "25日", "26日", "27日", "28日", "29日", "30日"
    )

    private val holdings = listOf(
        Holding("稳健添利债券A", "中低风险", 48200.00, 12.36, 0.03),
        Holding("活期现金宝", "低风险", 44642.56, 3.21, 0.008),
        Holding("沪深300指数增强C", "中高风险", 27800.00, -156.80, -0.56),
        Holding("安心90天滚动持有", "中低风险", 6200.00, 1.02, 0.016)
    )
    private val holdingAdapter = HoldingAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupAssetCard()
        setupChart()
        setupDonut()
        setupQuickActions()
        setupHoldings()
    }

    private fun setupAssetCard() {
        renderTotalAsset()
        binding.tvYesterdayProfit.text = "+128.45"
        binding.tvCumulativeRate.text = "+12.36%"
        binding.ivEye.setOnClickListener {
            assetVisible = !assetVisible
            binding.ivEye.setImageResource(
                if (assetVisible) R.drawable.ic_eye_open else R.drawable.ic_eye_closed
            )
            renderTotalAsset()
        }
    }

    private fun renderTotalAsset() {
        binding.tvTotalAsset.text =
            if (assetVisible) "¥ 126,842.56" else "¥ ****,***.**"
        binding.tvYesterdayProfit.text = if (assetVisible) "+128.45" else "****"
        binding.tvCumulativeRate.text = if (assetVisible) "+12.36%" else "****"
    }

    private fun setupChart() {
        binding.trendChart.setData(weekProfit, weekLabels)
        binding.tvPeriodProfit.text = "区间收益 +464.40"
        selectChartChip(week = true)

        binding.chipWeek.setOnClickListener {
            binding.trendChart.setData(weekProfit, weekLabels)
            binding.tvPeriodProfit.text = "区间收益 +464.40"
            selectChartChip(week = true)
        }
        binding.chipMonth.setOnClickListener {
            binding.trendChart.setData(monthProfit, monthLabels)
            binding.tvPeriodProfit.text = "区间收益 +3,682.15"
            selectChartChip(week = false)
        }
    }

    private fun selectChartChip(week: Boolean) {
        if (week) {
            binding.chipWeek.setBackgroundResource(R.drawable.bg_chip_selected)
            binding.chipWeek.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.chipMonth.setBackgroundResource(R.drawable.bg_chip_normal)
            binding.chipMonth.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        } else {
            binding.chipMonth.setBackgroundResource(R.drawable.bg_chip_selected)
            binding.chipMonth.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.chipWeek.setBackgroundResource(R.drawable.bg_chip_normal)
            binding.chipWeek.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    private fun setupDonut() {
        val colors = listOf(
            ContextCompat.getColor(this, R.color.card_cash),
            ContextCompat.getColor(this, R.color.card_fixed),
            ContextCompat.getColor(this, R.color.card_equity)
        )
        binding.donutView.setData(colors, listOf(0.352f, 0.428f, 0.220f))
    }

    private fun setupQuickActions() {
        val actions = mapOf(
            binding.btnTransferIn to "转入",
            binding.btnTransferOut to "转出",
            binding.btnPlan to "定投计划",
            binding.btnBill to "收益账单"
        )
        actions.forEach { (view, name) ->
            view.setOnClickListener {
                Toast.makeText(this, "「$name」功能演示", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupHoldings() {
        binding.rvHoldings.layoutManager = LinearLayoutManager(this)
        binding.rvHoldings.adapter = holdingAdapter
        holdingAdapter.submit(sortedHoldings())
        selectSortChip(byProfit = true)

        binding.chipSortByProfit.setOnClickListener {
            sortByProfit = true
            holdingAdapter.submit(sortedHoldings())
            selectSortChip(byProfit = true)
        }
        binding.chipSortByAmount.setOnClickListener {
            sortByProfit = false
            holdingAdapter.submit(sortedHoldings())
            selectSortChip(byProfit = false)
        }
    }

    private fun sortedHoldings(): List<Holding> =
        if (sortByProfit) holdings.sortedByDescending { it.dailyProfit }
        else holdings.sortedByDescending { it.amount }

    private fun selectSortChip(byProfit: Boolean) {
        if (byProfit) {
            binding.chipSortByProfit.setBackgroundResource(R.drawable.bg_chip_selected)
            binding.chipSortByProfit.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.chipSortByAmount.setBackgroundResource(R.drawable.bg_chip_normal)
            binding.chipSortByAmount.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        } else {
            binding.chipSortByAmount.setBackgroundResource(R.drawable.bg_chip_selected)
            binding.chipSortByAmount.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.chipSortByProfit.setBackgroundResource(R.drawable.bg_chip_normal)
            binding.chipSortByProfit.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    inner class HoldingAdapter : RecyclerView.Adapter<HoldingAdapter.VH>() {

        private val items = mutableListOf<Holding>()

        fun submit(list: List<Holding>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        inner class VH(val vb: ItemHoldingBinding) : RecyclerView.ViewHolder(vb.root)

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): VH {
            val vb = ItemHoldingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(vb)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.vb.tvName.text = item.name
            holder.vb.tvRiskTag.text = item.riskTag
            holder.vb.tvHoldAmount.text = String.format("持有 ¥%,.2f", item.amount)
            val profitText = String.format("%+,.2f", item.dailyProfit)
            holder.vb.tvDailyProfit.text = profitText
            holder.vb.tvDailyRate.text = String.format("%+.2f%%", item.dailyRate)
            val colorRes = if (item.dailyProfit >= 0) R.color.profit_red else R.color.loss_green
            val color = ContextCompat.getColor(holder.vb.root.context, colorRes)
            holder.vb.tvDailyProfit.setTextColor(color)
            holder.vb.tvDailyRate.setTextColor(color)
            holder.vb.root.setOnClickListener {
                Toast.makeText(holder.vb.root.context, "查看「${item.name}」详情", Toast.LENGTH_SHORT).show()
            }
        }

        override fun getItemCount() = items.size
    }
}
```

**build.gradle.kts（Module）需启用 ViewBinding**（追加提示）

```kotlin
android {
    buildFeatures { viewBinding = true }
    namespace = "com.example.dashboard"
}
```

以上代码放入对应路径即可编译预览：自定义 `TrendChartView` 负责贝塞尔平滑折线 + 渐变填充与末端高亮点，`DonutView` 负责三色环形分布；MainActivity 中通过 ViewBinding 完成脱敏切换、周期/排序 Tab 状态与列表数值联动。