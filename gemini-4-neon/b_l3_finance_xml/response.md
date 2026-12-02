### 设计思路

本页面采用**轻奢现代金融风（Clean Fintech）**视觉体系：以柔和浅灰蓝（`#F4F6FA`）作为底层画布，通过纯白细描边卡片（`16dp` 圆角）建立清晰的信息层级，顶部总资产核心卡片则使用深邃曜石蓝渐变（`20dp` 圆角）搭配暖香槟金点缀，在第一眼即形成视觉锚点。色彩语义遵循国内理财习惯的「红涨绿跌」，并针对深浅背景分别配置高对比度文本色与柔和胶囊底色，关键数值统一采用等宽数字排版（`tnum`）以防切换脱敏或排序时发生抖动。信息架构自上而下按「核心总览 → 快捷操作 → 趋势与配置可视化 → 持仓明细」递进，折线图与环形图均通过自定义 `View` + `Canvas` 绘制，支持手势点选查看节点收益、时间周期切换及全局隐私脱敏联动。

---

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面与容器基础色 -->
    <color name="white">#FFFFFF</color>
    <color name="bg_page">#F4F6FA</color>
    <color name="bg_card">#FFFFFF</color>
    <color name="border_card">#E8EDF5</color>
    <color name="bg_segment">#EEF2F8</color>
    <color name="divider_subtle">#F0F3F8</color>

    <!-- 总资产深蓝渐变主卡 -->
    <color name="hero_start">#122347</color>
    <color name="hero_center">#1C376B</color>
    <color name="hero_end">#264B8E</color>
    <color name="hero_gold">#F5D594</color>
    <color name="hero_text_secondary">#B8C7E0</color>
    <color name="hero_badge_bg">#24FFFFFF</color>

    <!-- 文本层级 -->
    <color name="text_primary">#161D2C</color>
    <color name="text_secondary">#5C677D</color>
    <color name="text_tertiary">#8E99AD</color>

    <!-- 涨跌语义色（红涨绿跌） -->
    <color name="profit_up">#E03E3E</color>
    <color name="profit_up_bg">#FFF0F0</color>
    <color name="profit_up_on_dark">#FF8585</color>

    <color name="profit_down">#0EA874</color>
    <color name="profit_down_bg">#ECFDF5</color>
    <color name="profit_down_on_dark">#52E5B0</color>

    <!-- 品牌与图表主题色 -->
    <color name="brand_blue">#2B6EF3</color>
    <color name="brand_blue_soft">#EDF4FF</color>
    <color name="asset_cash">#2B6EF3</color>
    <color name="asset_fixed">#F5A623</color>
    <color name="asset_equity">#7C5CFC</color>

    <!-- 折线图专用色 -->
    <color name="chart_grid">#E9EEF6</color>
    <color name="chart_fill_start">#402B6EF3</color>
    <color name="chart_fill_end">#002B6EF3</color>
    <color name="chart_tooltip_bg">#1B2A4A</color>

    <!-- 快捷入口图标底色 -->
    <color name="quick_deposit_bg">#EDF4FF</color>
    <color name="quick_withdraw_bg">#ECFDF5</color>
    <color name="quick_invest_bg">#F3EEFF</color>
    <color name="quick_bill_bg">#FFF6E6</color>

    <!-- 风险等级标签色 -->
    <color name="risk_low_text">#0EA874</color>
    <color name="risk_low_bg">#E9FAF3</color>
    <color name="risk_medium_low_text">#2B6EF3</color>
    <color name="risk_medium_low_bg">#EDF4FF</color>
    <color name="risk_medium_text">#D97706</color>
    <color name="risk_medium_bg">#FFF6E6</color>
    <color name="risk_medium_high_text">#E03E3E</color>
    <color name="risk_medium_high_bg">#FFF0F0</color>
</resources>
```

---

### `res/drawable/bg_asset_hero_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="135"
        android:centerColor="@color/hero_center"
        android:endColor="@color/hero_end"
        android:startColor="@color/hero_start"
        android:type="linear" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_card_surface.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <stroke
        android:width="1dp"
        android:color="@color/border_card" />
    <corners android:radius="16dp" />
</shape>
```

---

### `res/drawable/bg_hero_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/hero_badge_bg" />
    <corners android:radius="100dp" />
</shape>
```

---

### `res/drawable/bg_segment_container.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_segment" />
    <corners android:radius="10dp" />
</shape>
```

---

### `res/drawable/bg_segment_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <stroke
        android:width="0.5dp"
        android:color="@color/border_card" />
    <corners android:radius="8dp" />
</shape>
```

---

### `res/drawable/bg_quick_icon_container.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_blue_soft" />
    <corners android:radius="14dp" />
</shape>
```

---

### `res/drawable/bg_risk_tag.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_blue_soft" />
    <corners android:radius="6dp" />
</shape>
```

---

### `res/drawable/bg_dot_indicator.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/brand_blue" />
    <size
        android:width="8dp"
        android:height="8dp" />
</shape>
```

---

### `res/drawable/ic_eye_open.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M2,12C4.2,7.8 7.8,5.5 12,5.5C16.2,5.5 19.8,7.8 22,12C19.8,16.2 16.2,18.5 12,18.5C7.8,18.5 4.2,16.2 2,12Z"
        android:strokeWidth="1.8"
        android:strokeColor="#D5E2F7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M12,9A3,3 0 1,0 12,15A3,3 0 1,0 12,9Z"
        android:strokeWidth="1.8"
        android:strokeColor="#D5E2F7" />
</vector>
```

---

### `res/drawable/ic_eye_closed.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M3,12C5.2,15.6 8.3,17.5 12,17.5C15.7,17.5 18.8,15.6 21,12"
        android:strokeWidth="1.8"
        android:strokeColor="#D5E2F7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M4,4L20,20"
        android:strokeWidth="1.8"
        android:strokeColor="#D5E2F7"
        android:strokeLineCap="round" />
</vector>
```

---

### `res/drawable/ic_quick_deposit.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M12,4V15M12,15L7.5,10.5M12,15L16.5,10.5M5,19H19"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_blue"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/drawable/ic_quick_withdraw.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M12,15V4M12,4L7.5,8.5M12,4L16.5,8.5M5,19H19"
        android:strokeWidth="2"
        android:strokeColor="@color/profit_down"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/drawable/ic_quick_auto_invest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M12,4A8,8 0 1,1 4.5,14.8M12,8V12L14.8,13.6M4,7V11H8"
        android:strokeWidth="2"
        android:strokeColor="@color/asset_equity"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/drawable/ic_quick_bill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M6,3H18A1.5,1.5 0 0,1 19.5,4.5V20L16.5,18.2L13.5,20L10.5,18.2L7.5,20L4.5,18.2V4.5A1.5,1.5 0 0,1 6,3Z"
        android:strokeWidth="1.9"
        android:strokeColor="@color/risk_medium_text"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M8.5,8.5H15.5M8.5,12.5H13.5"
        android:strokeWidth="1.9"
        android:strokeColor="@color/risk_medium_text"
        android:strokeLineCap="round" />
</vector>
```

---

### `res/drawable/ic_sort.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="14dp"
    android:height="14dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M7,4V20M7,20L4,17M7,20L10,17M17,20V4M17,4L14,7M17,4L20,7"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_blue"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    android:clipToPadding="false"
    android:fillViewport="true"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingHorizontal="16dp"
        android:paddingTop="16dp"
        android:paddingBottom="28dp">

        <!-- 顶部页面标题栏 -->
        <TextView
            android:id="@+id/tvPageTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif-medium"
            android:text="财富总览"
            android:textColor="@color/text_primary"
            android:textSize="22sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvUpdateTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="净值已更新 · 今日 15:00"
            android:textColor="@color/text_tertiary"
            android:textSize="12sp"
            app:layout_constraintBottom_toBottomOf="@id/tvPageTitle"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvPageTitle" />

        <!-- 1. 总资产核心卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardHeroAsset"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_asset_hero_card"
            android:elevation="4dp"
            android:padding="20dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvPageTitle">

            <TextView
                android:id="@+id/tvTotalAssetLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="总资产 (元)"
                android:textColor="@color/hero_text_secondary"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageButton
                android:id="@+id/btnToggleVisibility"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:layout_marginStart="4dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="切换金额隐藏状态"
                android:padding="6dp"
                android:src="@drawable/ic_eye_open"
                app:layout_constraintBottom_toBottomOf="@id/tvTotalAssetLabel"
                app:layout_constraintStart_toEndOf="@id/tvTotalAssetLabel"
                app:layout_constraintTop_toTopOf="@id/tvTotalAssetLabel" />

            <TextView
                android:id="@+id/tvHeroBadge"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_hero_badge"
                android:paddingHorizontal="10dp"
                android:paddingVertical="4dp"
                android:text="稳健增值 · 跑赢86%用户"
                android:textColor="@color/hero_gold"
                android:textSize="11sp"
                app:layout_constraintBottom_toBottomOf="@id/tvTotalAssetLabel"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvTotalAssetLabel" />

            <TextView
                android:id="@+id/tvTotalAssetAmount"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:fontFeatureSettings="tnum"
                android:letterSpacing="0.01"
                android:textColor="@color/white"
                android:textSize="32sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAssetLabel"
                tools:text="¥ 368,420.50" />

            <View
                android:id="@+id/heroDivider"
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_marginTop="16dp"
                android:background="#22FFFFFF"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAssetAmount" />

            <!-- 昨日收益 -->
            <TextView
                android:id="@+id/tvYesterdayLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:text="昨日收益"
                android:textColor="@color/hero_text_secondary"
                android:textSize="12sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/heroDivider" />

            <TextView
                android:id="@+id/tvYesterdayProfit"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:fontFeatureSettings="tnum"
                android:textColor="@color/profit_up_on_dark"
                android:textSize="17sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvYesterdayLabel"
                tools:text="+426.80" />

            <!-- 累计收益率 -->
            <androidx.constraintlayout.widget.Guideline
                android:id="@+id/heroMidGuideline"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                app:layout_constraintGuide_percent="0.52" />

            <TextView
                android:id="@+id/tvCumulativeRateLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:text="累计收益率"
                android:textColor="@color/hero_text_secondary"
                android:textSize="12sp"
                app:layout_constraintStart_toStartOf="@id/heroMidGuideline"
                app:layout_constraintTop_toBottomOf="@id/heroDivider" />

            <TextView
                android:id="@+id/tvCumulativeRate"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:fontFeatureSettings="tnum"
                android:textColor="@color/profit_up_on_dark"
                android:textSize="17sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="@id/heroMidGuideline"
                app:layout_constraintTop_toBottomOf="@id/tvCumulativeRateLabel"
                tools:text="+8.64%" />

            <TextView
                android:id="@+id/tvCumulativeProfit"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_hero_badge"
                android:fontFeatureSettings="tnum"
                android:paddingHorizontal="8dp"
                android:paddingVertical="2dp"
                android:textColor="@color/white"
                android:textSize="11sp"
                app:layout_constraintBottom_toBottomOf="@id/tvCumulativeRate"
                app:layout_constraintStart_toEndOf="@id/tvCumulativeRate"
                app:layout_constraintTop_toTopOf="@id/tvCumulativeRate"
                tools:text="+29,310.20" />

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 2. 快捷功能入口栏 -->
        <LinearLayout
            android:id="@+id/cardQuickActions"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_card_surface"
            android:baselineAligned="false"
            android:orientation="horizontal"
            android:paddingHorizontal="8dp"
            android:paddingVertical="14dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardHeroAsset">

            <!-- 转入 -->
            <LinearLayout
                android:id="@+id/actionDeposit"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_quick_icon_container"
                    android:backgroundTint="@color/quick_deposit_bg">

                    <ImageView
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="转入"
                        android:src="@drawable/ic_quick_deposit" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="转入"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <!-- 转出 -->
            <LinearLayout
                android:id="@+id/actionWithdraw"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_quick_icon_container"
                    android:backgroundTint="@color/quick_withdraw_bg">

                    <ImageView
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="转出"
                        android:src="@drawable/ic_quick_withdraw" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="转出"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <!-- 定投计划 -->
            <LinearLayout
                android:id="@+id/actionAutoInvest"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_quick_icon_container"
                    android:backgroundTint="@color/quick_invest_bg">

                    <ImageView
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="定投计划"
                        android:src="@drawable/ic_quick_auto_invest" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="定投计划"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <!-- 收益账单 -->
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

                <FrameLayout
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_quick_icon_container"
                    android:backgroundTint="@color/quick_bill_bg">

                    <ImageView
                        android:layout_width="22dp"
                        android:layout_height="22dp"
                        android:layout_gravity="center"
                        android:contentDescription="收益账单"
                        android:src="@drawable/ic_quick_bill" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="收益账单"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp"
                    android:textStyle="bold" />
            </LinearLayout>
        </LinearLayout>

        <!-- 3. 收益走势折线图卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardEarningsChart"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_card_surface"
            android:padding="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardQuickActions">

            <TextView
                android:id="@+id/tvChartTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="收益走势"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <!-- 时间周期切换 Tab -->
            <LinearLayout
                android:id="@+id/layoutPeriodTabs"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_segment_container"
                android:orientation="horizontal"
                android:padding="3dp"
                app:layout_constraintBottom_toBottomOf="@id/tvChartTitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvChartTitle">

                <TextView
                    android:id="@+id/tabSevenDays"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_segment_selected"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="5dp"
                    android:text="近7日"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tabOneMonth"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="5dp"
                    android:text="近1月"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />
            </LinearLayout>

            <TextView
                android:id="@+id/tvPeriodSummaryLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:text="区间累计收益"
                android:textColor="@color/text_tertiary"
                android:textSize="12sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvChartTitle" />

            <TextView
                android:id="@+id/tvPeriodSummaryValue"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:fontFeatureSettings="tnum"
                android:textColor="@color/profit_up"
                android:textSize="15sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="@id/tvPeriodSummaryLabel"
                app:layout_constraintStart_toEndOf="@id/tvPeriodSummaryLabel"
                app:layout_constraintTop_toTopOf="@id/tvPeriodSummaryLabel"
                tools:text="+¥ 1,684.30" />

            <TextView
                android:id="@+id/tvChartHint"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="点击曲线查看明细"
                android:textColor="@color/text_tertiary"
                android:textSize="11sp"
                app:layout_constraintBottom_toBottomOf="@id/tvPeriodSummaryLabel"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvPeriodSummaryLabel" />

            <com.example.wealthdashboard.view.EarningsLineChartView
                android:id="@+id/earningsLineChart"
                android:layout_width="0dp"
                android:layout_height="190dp"
                android:layout_marginTop="10dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvPeriodSummaryLabel" />

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 4. 资产分布环形图卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardAssetDistribution"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_card_surface"
            android:padding="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardEarningsChart">

            <TextView
                android:id="@+id/tvDistributionTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="资产分布"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvDistributionSub"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="多元配置 · 风险均衡"
                android:textColor="@color/text_tertiary"
                android:textSize="12sp"
                app:layout_constraintBottom_toBottomOf="@id/tvDistributionTitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvDistributionTitle" />

            <com.example.wealthdashboard.view.AssetDonutChartView
                android:id="@+id/assetDonutChart"
                android:layout_width="132dp"
                android:layout_height="132dp"
                android:layout_marginTop="16dp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvDistributionTitle" />

            <!-- 右侧图例明细 -->
            <LinearLayout
                android:id="@+id/layoutDistributionLegend"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:orientation="vertical"
                app:layout_constraintBottom_toBottomOf="@id/assetDonutChart"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/assetDonutChart"
                app:layout_constraintTop_toTopOf="@id/assetDonutChart">

                <!-- 现金 -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingVertical="6dp">

                    <View
                        android:layout_width="9dp"
                        android:layout_height="9dp"
                        android:background="@drawable/bg_dot_indicator"
                        android:backgroundTint="@color/asset_cash" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:text="现金管理"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvCashPercent"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="6dp"
                        android:fontFeatureSettings="tnum"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="23.1%" />

                    <TextView
                        android:id="@+id/tvCashAmount"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:fontFeatureSettings="tnum"
                        android:gravity="end"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="¥85,000.00" />
                </LinearLayout>

                <!-- 固收 -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingVertical="6dp">

                    <View
                        android:layout_width="9dp"
                        android:layout_height="9dp"
                        android:background="@drawable/bg_dot_indicator"
                        android:backgroundTint="@color/asset_fixed" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:text="稳健固收"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvFixedPercent"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="6dp"
                        android:fontFeatureSettings="tnum"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="39.4%" />

                    <TextView
                        android:id="@+id/tvFixedAmount"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:fontFeatureSettings="tnum"
                        android:gravity="end"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="¥145,200.00" />
                </LinearLayout>

                <!-- 权益 -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingVertical="6dp">

                    <View
                        android:layout_width="9dp"
                        android:layout_height="9dp"
                        android:background="@drawable/bg_dot_indicator"
                        android:backgroundTint="@color/asset_equity" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:text="进取权益"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvEquityPercent"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="6dp"
                        android:fontFeatureSettings="tnum"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="37.5%" />

                    <TextView
                        android:id="@+id/tvEquityAmount"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:fontFeatureSettings="tnum"
                        android:gravity="end"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="¥138,220.50" />
                </LinearLayout>
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 5. 持仓产品列表卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardHoldings"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_card_surface"
            android:padding="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardAssetDistribution">

            <TextView
                android:id="@+id/tvHoldingsTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="我的持仓 (4)"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <!-- 排序切换器 -->
            <LinearLayout
                android:id="@+id/layoutSortTabs"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_segment_container"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:padding="3dp"
                app:layout_constraintBottom_toBottomOf="@id/tvHoldingsTitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvHoldingsTitle">

                <ImageView
                    android:layout_width="14dp"
                    android:layout_height="14dp"
                    android:layout_marginStart="6dp"
                    android:layout_marginEnd="4dp"
                    android:contentDescription="排序"
                    android:src="@drawable/ic_sort" />

                <TextView
                    android:id="@+id/tabSortByAmount"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_segment_selected"
                    android:paddingHorizontal="10dp"
                    android:paddingVertical="4dp"
                    android:text="按金额"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tabSortByProfit"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:paddingHorizontal="10dp"
                    android:paddingVertical="4dp"
                    android:text="按收益"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />
            </LinearLayout>

            <!-- 列表列头 -->
            <TextView
                android:id="@+id/tvColProduct"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:text="产品名称"
                android:textColor="@color/text_tertiary"
                android:textSize="11sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvHoldingsTitle" />

            <TextView
                android:id="@+id/tvColAmount"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginEnd="96dp"
                android:text="持有金额"
                android:textColor="@color/text_tertiary"
                android:textSize="11sp"
                app:layout_constraintBottom_toBottomOf="@id/tvColProduct"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvColProduct" />

            <TextView
                android:id="@+id/tvColProfit"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="最新日收益"
                android:textColor="@color/text_tertiary"
                android:textSize="11sp"
                app:layout_constraintBottom_toBottomOf="@id/tvColProduct"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvColProduct" />

            <View
                android:id="@+id/holdingsHeaderDivider"
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_marginTop="8dp"
                android:background="@color/divider_subtle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvColProduct" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvHoldings"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:nestedScrollingEnabled="false"
                android:overScrollMode="never"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/holdingsHeaderDivider"
                tools:itemCount="4"
                tools:listitem="@layout/item_holding_product" />

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

### `res/layout/item_holding_product.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="?attr/selectableItemBackground"
    android:paddingVertical="14dp">

    <!-- 产品名称 -->
    <TextView
        android:id="@+id/tvProductName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginEnd="10dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvHoldingAmount"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="安盈纯债30天持有A" />

    <!-- 风险标签 -->
    <TextView
        android:id="@+id/tvRiskTag"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:background="@drawable/bg_risk_tag"
        android:paddingHorizontal="6dp"
        android:paddingVertical="2dp"
        android:textSize="10sp"
        android:textStyle="bold"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvProductName"
        tools:backgroundTint="@color/risk_medium_low_bg"
        tools:text="R2 中低风险"
        tools:textColor="@color/risk_medium_low_text" />

    <!-- 资产类别副标 -->
    <TextView
        android:id="@+id/tvCategoryTag"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="6dp"
        android:textColor="@color/text_tertiary"
        android:textSize="11sp"
        app:layout_constraintBottom_toBottomOf="@id/tvRiskTag"
        app:layout_constraintStart_toEndOf="@id/tvRiskTag"
        app:layout_constraintTop_toTopOf="@id/tvRiskTag"
        tools:text="固收" />

    <!-- 持有金额 -->
    <TextView
        android:id="@+id/tvHoldingAmount"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginEnd="14dp"
        android:fontFeatureSettings="tnum"
        android:gravity="end"
        android:minWidth="86dp"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="@id/tvProductName"
        app:layout_constraintEnd_toStartOf="@id/tvDailyProfit"
        app:layout_constraintTop_toTopOf="@id/tvProductName"
        tools:text="145,200.00" />

    <!-- 占比提示 -->
    <TextView
        android:id="@+id/tvHoldingShare"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:fontFeatureSettings="tnum"
        android:textColor="@color/text_tertiary"
        android:textSize="11sp"
        app:layout_constraintBottom_toBottomOf="@id/tvRiskTag"
        app:layout_constraintEnd_toEndOf="@id/tvHoldingAmount"
        app:layout_constraintTop_toTopOf="@id/tvRiskTag"
        tools:text="占比 39.4%" />

    <!-- 最新日收益 -->
    <TextView
        android:id="@+id/tvDailyProfit"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:fontFeatureSettings="tnum"
        android:gravity="end"
        android:minWidth="78dp"
        android:textColor="@color/profit_up"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="@id/tvProductName"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvProductName"
        tools:text="+168.40" />

    <!-- 最新日收益率 -->
    <TextView
        android:id="@+id/tvDailyRate"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_risk_tag"
        android:fontFeatureSettings="tnum"
        android:paddingHorizontal="6dp"
        android:paddingVertical="1dp"
        android:textSize="11sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="@id/tvRiskTag"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvRiskTag"
        tools:backgroundTint="@color/profit_up_bg"
        tools:text="+0.12%"
        tools:textColor="@color/profit_up" />

    <!-- 底部分隔线 -->
    <View
        android:id="@+id/itemDivider"
        android:layout_width="0dp"
        android:layout_height="1dp"
        android:layout_marginTop="14dp"
        android:background="@color/divider_subtle"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvRiskTag" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `app/src/main/java/com/example/wealthdashboard/view/EarningsLineChartView.kt`

```kotlin
package com.example.wealthdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.example.wealthdashboard.R
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class ChartPoint(
    val dateLabel: String,
    val value: Float
)

class EarningsLineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var points: List<ChartPoint> = listOf(
        ChartPoint("11-25", 142f),
        ChartPoint("11-26", 215f),
        ChartPoint("11-27", 188f),
        ChartPoint("11-28", 296f),
        ChartPoint("11-29", 264f),
        ChartPoint("11-30", 352f),
        ChartPoint("12-01", 426.8f)
    )

    private var selectedIndex: Int = points.lastIndex
    private var isAmountHidden: Boolean = false
    private val pointCoords = mutableListOf<PointF>()

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density
    private fun sp(v: Float): Float = v * resources.displayMetrics.scaledDensity

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_grid)
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
        pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(4f)), 0f)
    }

    private val axisTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_tertiary)
        textSize = sp(10.5f)
    }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_blue)
        style = Paint.Style.STROKE
        strokeWidth = dp(2.4f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val guideLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_blue)
        alpha = 90
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
        pathEffect = DashPathEffect(floatArrayOf(dp(3f), dp(3f)), 0f)
    }

    private val dotOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.white)
        style = Paint.Style.FILL
    }

    private val dotInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_blue)
        style = Paint.Style.FILL
    }

    private val tooltipBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_tooltip_bg)
        style = Paint.Style.FILL
    }

    private val tooltipTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.white)
        textSize = sp(11f)
        isFakeBoldText = true
    }

    private val linePath = Path()
    private val fillPath = Path()
    private val tooltipRect = RectF()

    fun setData(newPoints: List<ChartPoint>) {
        points = newPoints
        selectedIndex = if (newPoints.isNotEmpty()) newPoints.lastIndex else -1
        invalidate()
    }

    fun setAmountHidden(hidden: Boolean) {
        isAmountHidden = hidden
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (points.size < 2) return

        val leftPad = dp(42f)
        val rightPad = dp(14f)
        val topPad = dp(34f)
        val bottomPad = dp(24f)

        val chartLeft = leftPad
        val chartRight = width - rightPad
        val chartTop = topPad
        val chartBottom = height - bottomPad
        val chartWidth = chartRight - chartLeft
        val chartHeight = chartBottom - chartTop
        if (chartWidth <= 0f || chartHeight <= 0f) return

        val rawMin = points.minOf { it.value }
        val rawMax = points.maxOf { it.value }
        val paddingRange = max((rawMax - rawMin) * 0.18f, 20f)
        val minVal = rawMin - paddingRange
        val maxVal = rawMax + paddingRange
        val range = max(maxVal - minVal, 1f)

        // 1. 绘制 4 条水平虚线网格与 Y 轴刻度
        val gridRows = 3
        axisTextPaint.textAlign = Paint.Align.RIGHT
        for (i in 0..gridRows) {
            val fraction = i.toFloat() / gridRows
            val y = chartTop + chartHeight * fraction
            canvas.drawLine(chartLeft, y, chartRight, y, gridPaint)

            val tickValue = maxVal - range * fraction
            val tickLabel = if (isAmountHidden) "***" else String.format("%.0f", tickValue)
            canvas.drawText(tickLabel, chartLeft - dp(8f), y + dp(3.5f), axisTextPaint)
        }

        // 2. 计算数据点坐标
        pointCoords.clear()
        val stepX = chartWidth / (points.size - 1)
        points.forEachIndexed { index, pt ->
            val x = chartLeft + index * stepX
            val normalizedY = (pt.value - minVal) / range
            val y = chartBottom - normalizedY * chartHeight
            pointCoords.add(PointF(x, y))
        }

        // 3. 构建平滑三阶贝塞尔路径与渐变填充路径
        linePath.reset()
        fillPath.reset()
        linePath.moveTo(pointCoords[0].x, pointCoords[0].y)
        fillPath.moveTo(pointCoords[0].x, chartBottom)
        fillPath.lineTo(pointCoords[0].x, pointCoords[0].y)

        for (i in 0 until pointCoords.size - 1) {
            val p0 = pointCoords[i]
            val p1 = pointCoords[i + 1]
            val midX = (p0.x + p1.x) / 2f
            linePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            fillPath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
        }

        fillPath.lineTo(pointCoords.last().x, chartBottom)
        fillPath.close()

        fillPaint.shader = LinearGradient(
            0f,
            chartTop,
            0f,
            chartBottom,
            ContextCompat.getColor(context, R.color.chart_fill_start),
            ContextCompat.getColor(context, R.color.chart_fill_end),
            Shader.TileMode.CLAMP
        )

        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)

        // 4. 绘制 X 轴日期标签（避免过密）
        axisTextPaint.textAlign = Paint.Align.CENTER
        val labelStep = if (points.size <= 7) 1 else max(1, points.size / 5)
        for (i in points.indices) {
            val shouldDraw = i == 0 || i == points.lastIndex || i % labelStep == 0
            if (shouldDraw) {
                val x = pointCoords[i].x
                val safeX = min(max(x, chartLeft + dp(14f)), chartRight - dp(14f))
                canvas.drawText(points[i].dateLabel, safeX, height - dp(5f), axisTextPaint)
            }
        }

        // 5. 绘制选中节点竖向指示线、圆环和顶部气泡
        if (selectedIndex in pointCoords.indices) {
            val selectedCoord = pointCoords[selectedIndex]
            val selectedPoint = points[selectedIndex]

            canvas.drawLine(
                selectedCoord.x,
                chartTop,
                selectedCoord.x,
                chartBottom,
                guideLinePaint
            )

            canvas.drawCircle(selectedCoord.x, selectedCoord.y, dp(6f), dotOuterPaint)
            canvas.drawCircle(selectedCoord.x, selectedCoord.y, dp(4f), dotInnerPaint)

            val valueText = if (isAmountHidden) {
                "****"
            } else {
                val sign = if (selectedPoint.value >= 0) "+" else ""
                String.format("%s%.2f", sign, selectedPoint.value)
            }
            val tipText = "${selectedPoint.dateLabel}  $valueText"
            val textWidth = tooltipTextPaint.measureText(tipText)
            val boxW = textWidth + dp(18f)
            val boxH = dp(24f)

            val desiredLeft = selectedCoord.x - boxW / 2f
            val clampedLeft = min(max(desiredLeft, chartLeft), chartRight - boxW)
            val boxTop = dp(2f)

            tooltipRect.set(clampedLeft, boxTop, clampedLeft + boxW, boxTop + boxH)
            canvas.drawRoundRect(tooltipRect, dp(6f), dp(6f), tooltipBgPaint)

            val textBaseline = tooltipRect.centerY() -
                (tooltipTextPaint.descent() + tooltipTextPaint.ascent()) / 2f
            canvas.drawText(tipText, tooltipRect.left + dp(9f), textBaseline, tooltipTextPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (pointCoords.isEmpty()) return super.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                updateSelectedPoint(event.x)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun updateSelectedPoint(touchX: Float) {
        var nearestIndex = 0
        var minDistance = Float.MAX_VALUE
        pointCoords.forEachIndexed { index, pointF ->
            val distance = abs(pointF.x - touchX)
            if (distance < minDistance) {
                minDistance = distance
                nearestIndex = index
            }
        }
        if (nearestIndex != selectedIndex) {
            selectedIndex = nearestIndex
            invalidate()
        }
    }
}
```

---

### `app/src/main/java/com/example/wealthdashboard/view/AssetDonutChartView.kt`

```kotlin
package com.example.wealthdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import com.example.wealthdashboard.R
import kotlin.math.min

data class AssetSlice(
    val label: String,
    val amount: Double,
    val ratio: Float,
    @ColorInt val color: Int
)

class AssetDonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var slices: List<AssetSlice> = listOf(
        AssetSlice("现金管理", 85000.0, 0.231f, ContextCompat.getColor(context, R.color.asset_cash)),
        AssetSlice("稳健固收", 145200.0, 0.394f, ContextCompat.getColor(context, R.color.asset_fixed)),
        AssetSlice("进取权益", 138220.5, 0.375f, ContextCompat.getColor(context, R.color.asset_equity))
    )

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density
    private fun sp(v: Float): Float = v * resources.displayMetrics.scaledDensity

    private val strokeWidthPx = dp(16f)
    private val arcRect = RectF()

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
        strokeCap = Paint.Cap.BUTT
    }

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.bg_segment)
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
    }

    private val centerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = sp(14f)
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }

    private val centerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_tertiary)
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
    }

    fun setSlices(newSlices: List<AssetSlice>) {
        slices = newSlices
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        if (size <= 0f) return

        val inset = strokeWidthPx / 2f + dp(4f)
        val left = (width - size) / 2f + inset
        val top = (height - size) / 2f + inset
        val right = (width + size) / 2f - inset
        val bottom = (height + size) / 2f - inset
        arcRect.set(left, top, right, bottom)

        // 底环
        canvas.drawOval(arcRect, trackPaint)

        // 分段圆弧（带微小间隙提升精致度）
        val totalRatio = slices.sumOf { it.ratio.toDouble() }.toFloat().coerceAtLeast(0.001f)
        val gapAngle = 2.6f
        var startAngle = -90f

        slices.forEach { slice ->
            val rawSweep = (slice.ratio / totalRatio) * 360f
            val sweepAngle = (rawSweep - gapAngle).coerceAtLeast(1f)
            arcPaint.color = slice.color
            canvas.drawArc(arcRect, startAngle, sweepAngle, false, arcPaint)
            startAngle += rawSweep
        }

        // 中心文案
        val cx = width / 2f
        val cy = height / 2f
        canvas.drawText("${slices.size}大类", cx, cy - dp(2f), centerTitlePaint)
        canvas.drawText("资产配置", cx, cy + dp(14f), centerSubPaint)
    }
}
```

---

### `app/src/main/java/com/example/wealthdashboard/HoldingAdapter.kt`

```kotlin
package com.example.wealthdashboard

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wealthdashboard.databinding.ItemHoldingProductBinding
import java.text.DecimalFormat

enum class RiskLevel(val label: String) {
    LOW("R1 低风险"),
    MEDIUM_LOW("R2 中低风险"),
    MEDIUM("R3 中风险"),
    MEDIUM_HIGH("R4 中高风险")
}

data class HoldingProduct(
    val id: String,
    val name: String,
    val category: String,
    val riskLevel: RiskLevel,
    val holdingAmount: Double,
    val dailyProfit: Double,
    val dailyRatePercent: Double
)

class HoldingAdapter(
    private val onItemClick: (HoldingProduct) -> Unit
) : RecyclerView.Adapter<HoldingAdapter.HoldingViewHolder>() {

    private val items = mutableListOf<HoldingProduct>()
    private var totalAssets: Double = 1.0
    private var isAmountHidden: Boolean = false

    private val amountFormat = DecimalFormat("#,##0.00")

    fun submitList(newItems: List<HoldingProduct>, totalAssetValue: Double) {
        items.clear()
        items.addAll(newItems)
        totalAssets = totalAssetValue.coerceAtLeast(1.0)
        notifyDataSetChanged()
    }

    fun setAmountHidden(hidden: Boolean) {
        if (isAmountHidden != hidden) {
            isAmountHidden = hidden
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HoldingViewHolder {
        val binding = ItemHoldingProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HoldingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HoldingViewHolder, position: Int) {
        holder.bind(items[position], position == items.lastIndex)
    }

    override fun getItemCount(): Int = items.size

    inner class HoldingViewHolder(
        private val binding: ItemHoldingProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: HoldingProduct, isLast: Boolean) {
            val ctx = binding.root.context

            binding.tvProductName.text = product.name
            binding.tvCategoryTag.text = product.category
            binding.tvRiskTag.text = product.riskLevel.label

            val (riskTextRes, riskBgRes) = when (product.riskLevel) {
                RiskLevel.LOW -> R.color.risk_low_text to R.color.risk_low_bg
                RiskLevel.MEDIUM_LOW -> R.color.risk_medium_low_text to R.color.risk_medium_low_bg
                RiskLevel.MEDIUM -> R.color.risk_medium_text to R.color.risk_medium_bg
                RiskLevel.MEDIUM_HIGH -> R.color.risk_medium_high_text to R.color.risk_medium_high_bg
            }
            binding.tvRiskTag.setTextColor(ContextCompat.getColor(ctx, riskTextRes))
            binding.tvRiskTag.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(ctx, riskBgRes))

            // 持有金额与占比
            val sharePercent = (product.holdingAmount / totalAssets) * 100.0
            binding.tvHoldingShare.text = String.format("占比 %.1f%%", sharePercent)
            binding.tvHoldingAmount.text = if (isAmountHidden) {
                "****"
            } else {
                amountFormat.format(product.holdingAmount)
            }

            // 涨跌色彩语义与日收益
            val isPositive = product.dailyProfit >= 0.0
            val profitColor = ContextCompat.getColor(
                ctx,
                if (isPositive) R.color.profit_up else R.color.profit_down
            )
            val profitBg = ContextCompat.getColor(
                ctx,
                if (isPositive) R.color.profit_up_bg else R.color.profit_down_bg
            )

            binding.tvDailyProfit.setTextColor(profitColor)
            binding.tvDailyProfit.text = if (isAmountHidden) {
                "****"
            } else {
                val sign = if (isPositive) "+" else ""
                "$sign${amountFormat.format(product.dailyProfit)}"
            }

            val rateSign = if (product.dailyRatePercent >= 0.0) "+" else ""
            binding.tvDailyRate.text = String.format("%s%.2f%%", rateSign, product.dailyRatePercent)
            binding.tvDailyRate.setTextColor(profitColor)
            binding.tvDailyRate.backgroundTintList = ColorStateList.valueOf(profitBg)

            binding.itemDivider.visibility = if (isLast) View.GONE else View.VISIBLE
            binding.root.setOnClickListener { onItemClick(product) }
        }
    }
}
```

---

### `app/src/main/java/com/example/wealthdashboard/MainActivity.kt`

```kotlin
package com.example.wealthdashboard

import android.graphics.Typeface
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wealthdashboard.databinding.ActivityMainBinding
import com.example.wealthdashboard.view.AssetSlice
import com.example.wealthdashboard.view.ChartPoint
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var holdingAdapter: HoldingAdapter

    private enum class ChartPeriod { SEVEN_DAYS, ONE_MONTH }
    private enum class SortMode { BY_AMOUNT, BY_PROFIT }

    private var isAmountHidden = false
    private var currentPeriod = ChartPeriod.SEVEN_DAYS
    private var currentSortMode = SortMode.BY_AMOUNT

    private val currencyFormat = DecimalFormat("#,##0.00")

    // Mock 持仓产品数据（覆盖现金、固收、权益 3 大类与 4 种风险等级）
    private val mockProducts = listOf(
        HoldingProduct(
            id = "p1",
            name = "活钱宝货币基金",
            category = "现金",
            riskLevel = RiskLevel.LOW,
            holdingAmount = 85000.00,
            dailyProfit = 5.42,
            dailyRatePercent = 0.01
        ),
        HoldingProduct(
            id = "p2",
            name = "安盈纯债30天持有A",
            category = "固收",
            riskLevel = RiskLevel.MEDIUM_LOW,
            holdingAmount = 145200.00,
            dailyProfit = 168.40,
            dailyRatePercent = 0.12
        ),
        HoldingProduct(
            id = "p3",
            name = "稳健红利混合精选",
            category = "权益",
            riskLevel = RiskLevel.MEDIUM,
            holdingAmount = 76820.50,
            dailyProfit = 342.18,
            dailyRatePercent = 0.45
        ),
        HoldingProduct(
            id = "p4",
            name = "沪深300指数增强C",
            category = "权益",
            riskLevel = RiskLevel.MEDIUM_HIGH,
            holdingAmount = 61400.00,
            dailyProfit = -89.20,
            dailyRatePercent = -0.15
        )
    )

    // Mock 近 7 日收益数据
    private val sevenDayEarnings = listOf(
        ChartPoint("11-25", 142.50f),
        ChartPoint("11-26", 215.80f),
        ChartPoint("11-27", 188.20f),
        ChartPoint("11-28", 296.40f),
        ChartPoint("11-29", 264.10f),
        ChartPoint("11-30", 352.60f),
        ChartPoint("12-01", 426.80f)
    )

    // Mock 近 1 月收益数据
    private val oneMonthEarnings = listOf(
        ChartPoint("11-03", 120.0f),
        ChartPoint("11-06", 310.5f),
        ChartPoint("11-09", 275.2f),
        ChartPoint("11-12", 460.8f),
        ChartPoint("11-15", 520.4f),
        ChartPoint("11-18", 485.0f),
        ChartPoint("11-21", 640.6f),
        ChartPoint("11-24", 712.3f),
        ChartPoint("11-27", 805.9f),
        ChartPoint("12-01", 968.4f)
    )

    private val totalAssets: Double by lazy { mockProducts.sumOf { it.holdingAmount } }
    private val yesterdayProfit: Double by lazy { mockProducts.sumOf { it.dailyProfit } }
    private val cumulativeProfit: Double = 29310.20
    private val cumulativeRatePercent: Double = 8.64

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClickListeners()

        renderHeroCard()
        renderEarningsChart()
        renderAssetDistribution()
        renderHoldingsList()
    }

    private fun setupRecyclerView() {
        holdingAdapter = HoldingAdapter { product ->
            val profitPrefix = if (product.dailyProfit >= 0) "+" else ""
            val message = "${product.name} · 最新日收益 $profitPrefix${currencyFormat.format(product.dailyProfit)} 元"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
        binding.rvHoldings.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = holdingAdapter
        }
    }

    private fun setupClickListeners() {
        // 总资产隐私脱敏切换
        binding.btnToggleVisibility.setOnClickListener {
            isAmountHidden = !isAmountHidden
            renderHeroCard()
            renderEarningsChart()
            renderAssetDistribution()
            holdingAdapter.setAmountHidden(isAmountHidden)
        }

        // 快捷功能入口
        binding.actionDeposit.setOnClickListener {
            Toast.makeText(this, "进入「转入」页面", Toast.LENGTH_SHORT).show()
        }
        binding.actionWithdraw.setOnClickListener {
            Toast.makeText(this, "进入「转出」页面", Toast.LENGTH_SHORT).show()
        }
        binding.actionAutoInvest.setOnClickListener {
            Toast.makeText(this, "查看「定投计划」：当前 2 笔进行中", Toast.LENGTH_SHORT).show()
        }
        binding.actionBill.setOnClickListener {
            Toast.makeText(this, "查看「收益账单」明细", Toast.LENGTH_SHORT).show()
        }

        // 收益走势周期切换
        binding.tabSevenDays.setOnClickListener {
            if (currentPeriod != ChartPeriod.SEVEN_DAYS) {
                currentPeriod = ChartPeriod.SEVEN_DAYS
                renderEarningsChart()
            }
        }
        binding.tabOneMonth.setOnClickListener {
            if (currentPeriod != ChartPeriod.ONE_MONTH) {
                currentPeriod = ChartPeriod.ONE_MONTH
                renderEarningsChart()
            }
        }

        // 持仓列表排序切换
        binding.tabSortByAmount.setOnClickListener {
            if (currentSortMode != SortMode.BY_AMOUNT) {
                currentSortMode = SortMode.BY_AMOUNT
                renderHoldingsList()
            }
        }
        binding.tabSortByProfit.setOnClickListener {
            if (currentSortMode != SortMode.BY_PROFIT) {
                currentSortMode = SortMode.BY_PROFIT
                renderHoldingsList()
            }
        }
    }

    private fun renderHeroCard() {
        binding.btnToggleVisibility.setImageResource(
            if (isAmountHidden) R.drawable.ic_eye_closed else R.drawable.ic_eye_open
        )

        binding.tvTotalAssetAmount.text = if (isAmountHidden) {
            "¥ ****"
        } else {
            "¥ ${currencyFormat.format(totalAssets)}"
        }

        val isYesterdayUp = yesterdayProfit >= 0.0
        val yesterdayColor = ContextCompat.getColor(
            this,
            if (isYesterdayUp) R.color.profit_up_on_dark else R.color.profit_down_on_dark
        )
        binding.tvYesterdayProfit.setTextColor(yesterdayColor)
        binding.tvYesterdayProfit.text = if (isAmountHidden) {
            "****"
        } else {
            val sign = if (isYesterdayUp) "+" else ""
            "$sign${currencyFormat.format(yesterdayProfit)}"
        }

        val isCumulativeUp = cumulativeRatePercent >= 0.0
        val cumulativeColor = ContextCompat.getColor(
            this,
            if (isCumulativeUp) R.color.profit_up_on_dark else R.color.profit_down_on_dark
        )
        val rateSign = if (isCumulativeUp) "+" else ""
        binding.tvCumulativeRate.setTextColor(cumulativeColor)
        binding.tvCumulativeRate.text = String.format("%s%.2f%%", rateSign, cumulativeRatePercent)

        binding.tvCumulativeProfit.text = if (isAmountHidden) {
            "****"
        } else {
            val profitSign = if (cumulativeProfit >= 0.0) "+" else ""
            "$profitSign${currencyFormat.format(cumulativeProfit)}"
        }
    }

    private fun renderEarningsChart() {
        val isSevenDays = currentPeriod == ChartPeriod.SEVEN_DAYS
        val primaryColor = ContextCompat.getColor(this, R.color.text_primary)
        val secondaryColor = ContextCompat.getColor(this, R.color.text_secondary)

        binding.tabSevenDays.apply {
            setBackgroundResource(if (isSevenDays) R.drawable.bg_segment_selected else 0)
            setTextColor(if (isSevenDays) primaryColor else secondaryColor)
            setTypeface(null, if (isSevenDays) Typeface.BOLD else Typeface.NORMAL)
        }
        binding.tabOneMonth.apply {
            setBackgroundResource(if (!isSevenDays) R.drawable.bg_segment_selected else 0)
            setTextColor(if (!isSevenDays) primaryColor else secondaryColor)
            setTypeface(null, if (!isSevenDays) Typeface.BOLD else Typeface.NORMAL)
        }

        val data = if (isSevenDays) sevenDayEarnings else oneMonthEarnings
        val periodSum = data.sumOf { it.value.toDouble() }
        val isPositive = periodSum >= 0.0

        binding.tvPeriodSummaryLabel.text = if (isSevenDays) "近7日累计收益" else "近1月累计收益"
        binding.tvPeriodSummaryValue.setTextColor(
            ContextCompat.getColor(
                this,
                if (isPositive) R.color.profit_up else R.color.profit_down
            )
        )
        binding.tvPeriodSummaryValue.text = if (isAmountHidden) {
            "****"
        } else {
            val sign = if (isPositive) "+" else ""
            "${sign}¥ ${currencyFormat.format(periodSum)}"
        }

        binding.earningsLineChart.setAmountHidden(isAmountHidden)
        binding.earningsLineChart.setData(data)
    }

    private fun renderAssetDistribution() {
        val cashAmount = mockProducts.filter { it.category == "现金" }.sumOf { it.holdingAmount }
        val fixedAmount = mockProducts.filter { it.category == "固收" }.sumOf { it.holdingAmount }
        val equityAmount = mockProducts.filter { it.category == "权益" }.sumOf { it.holdingAmount }

        val cashRatio = (cashAmount / totalAssets).toFloat()
        val fixedRatio = (fixedAmount / totalAssets).toFloat()
        val equityRatio = (equityAmount / totalAssets).toFloat()

        binding.assetDonutChart.setSlices(
            listOf(
                AssetSlice("现金管理", cashAmount, cashRatio, ContextCompat.getColor(this, R.color.asset_cash)),
                AssetSlice("稳健固收", fixedAmount, fixedRatio, ContextCompat.getColor(this, R.color.asset_fixed)),
                AssetSlice("进取权益", equityAmount, equityRatio, ContextCompat.getColor(this, R.color.asset_equity))
            )
        )

        binding.tvCashPercent.text = String.format("%.1f%%", cashRatio * 100f)
        binding.tvFixedPercent.text = String.format("%.1f%%", fixedRatio * 100f)
        binding.tvEquityPercent.text = String.format("%.1f%%", equityRatio * 100f)

        binding.tvCashAmount.text = if (isAmountHidden) "****" else "¥${currencyFormat.format(cashAmount)}"
        binding.tvFixedAmount.text = if (isAmountHidden) "****" else "¥${currencyFormat.format(fixedAmount)}"
        binding.tvEquityAmount.text = if (isAmountHidden) "****" else "¥${currencyFormat.format(equityAmount)}"
    }

    private fun renderHoldingsList() {
        val isByAmount = currentSortMode == SortMode.BY_AMOUNT
        val primaryColor = ContextCompat.getColor(this, R.color.text_primary)
        val secondaryColor = ContextCompat.getColor(this, R.color.text_secondary)

        binding.tabSortByAmount.apply {
            setBackgroundResource(if (isByAmount) R.drawable.bg_segment_selected else 0)
            setTextColor(if (isByAmount) primaryColor else secondaryColor)
            setTypeface(null, if (isByAmount) Typeface.BOLD else Typeface.NORMAL)
        }
        binding.tabSortByProfit.apply {
            setBackgroundResource(if (!isByAmount) R.drawable.bg_segment_selected else 0)
            setTextColor(if (!isByAmount) primaryColor else secondaryColor)
            setTypeface(null, if (!isByAmount) Typeface.BOLD else Typeface.NORMAL)
        }

        val sortedList = when (currentSortMode) {
            SortMode.BY_AMOUNT -> mockProducts.sortedByDescending { it.holdingAmount }
            SortMode.BY_PROFIT -> mockProducts.sortedByDescending { it.dailyProfit }
        }
        binding.tvHoldingsTitle.text = "我的持仓 (${sortedList.size})"
        holdingAdapter.submitList(sortedList, totalAssets)
        holdingAdapter.setAmountHidden(isAmountHidden)
    }
}
```