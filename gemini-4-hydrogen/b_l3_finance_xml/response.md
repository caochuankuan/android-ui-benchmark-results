### 设计思路

1. **色彩与视觉层级**：采用专业金融仪表盘的“深海蓝金 + 极简灰白”配色体系，总资产核心卡片使用深邃藏青渐变（`#132240` → `#1E3563`）凸显资产安全感与私行质感，下方内容区采用 `#F5F7FA` 浅灰底色搭配 `#FFFFFF` 描边圆角卡片，严格遵循国内金融语义（红涨 `#E63E3A`、绿跌 `#00A870`）。
2. **自定义数据可视化**：通过 `Canvas` 实现平滑贝塞尔曲线渐变折线图（`IncomeLineChartView`，支持属性动画过渡与周期切换）和分段环形比例图（`AssetDonutChartView`），直观呈现近 7 日/近 1 月收益走势与现金、固收、权益三类资产配置。
3. **布局与交互联动**：外层使用 `NestedScrollView` + `ConstraintLayout` 保证长页面流畅滚动与对齐精度；在 `MainActivity` 中通过 `ViewBinding` 统一管理隐私脱敏（总资产与持仓列表金额同步隐藏/显示）、周期 Tab 切换、快捷入口响应及持仓列表按金额/收益双向排序。

---

### 1. `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面背景与卡片表面 -->
    <color name="bg_page">#F5F7FA</color>
    <color name="bg_card">#FFFFFF</color>
    <color name="border_card">#EEF1F6</color>
    <color name="divider_light">#E5E7EB</color>

    <!-- 核心资产卡片渐变与点缀 -->
    <color name="hero_gradient_start">#132240</color>
    <color name="hero_gradient_end">#1E3563</color>
    <color name="hero_badge_bg">#1FFFFFFF</color>
    <color name="hero_text_muted">#B8C7E0</color>
    <color name="hero_accent_gold">#F3D38C</color>

    <!-- 品牌主色 -->
    <color name="brand_primary">#246BFD</color>
    <color name="brand_primary_soft">#EEF4FF</color>
    <color name="brand_icon_bg">#F2F6FF</color>

    <!-- 文字层级 -->
    <color name="text_primary">#111827</color>
    <color name="text_secondary">#4B5563</color>
    <color name="text_muted">#9CA3AF</color>

    <!-- 涨跌语义色（红涨绿跌） -->
    <color name="profit_up">#E63E3A</color>
    <color name="profit_up_bg">#FFF1F0</color>
    <color name="profit_down">#00A870</color>
    <color name="profit_down_bg">#E8F8F2</color>

    <!-- 资产配置环形图颜色 -->
    <color name="asset_cash">#36CFC9</color>
    <color name="asset_fixed">#246BFD</color>
    <color name="asset_equity">#FF9F43</color>

    <!-- 风险标签颜色 -->
    <color name="risk_low_text">#00A870</color>
    <color name="risk_low_bg">#E8F8F2</color>
    <color name="risk_mid_text">#246BFD</color>
    <color name="risk_mid_bg">#EEF4FF</color>
    <color name="risk_high_text">#D97706</color>
    <color name="risk_high_bg">#FFF4E5</color>

    <!-- Tab 与排序胶囊 -->
    <color name="tab_container_bg">#F0F2F7</color>
    <color name="sort_inactive_bg">#F3F4F6</color>
</resources>
```

---

### 2. `res/drawable/*.xml`

#### `res/drawable/bg_hero_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="135"
        android:endColor="@color/hero_gradient_end"
        android:startColor="@color/hero_gradient_start"
        android:type="linear" />
    <corners android:radius="20dp" />
</shape>
```

#### `res/drawable/bg_hero_badge.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/hero_badge_bg" />
    <corners android:radius="12dp" />
</shape>
```

#### `res/drawable/bg_card_white.xml`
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

#### `res/drawable/bg_tab_container.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tab_container_bg" />
    <corners android:radius="10dp" />
</shape>
```

#### `res/drawable/bg_tab_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <stroke
        android:width="0.5dp"
        android:color="@color/border_card" />
    <corners android:radius="8dp" />
</shape>
```

#### `res/drawable/bg_quick_action_icon.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_icon_bg" />
    <corners android:radius="14dp" />
</shape>
```

#### `res/drawable/bg_sort_pill_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_primary_soft" />
    <stroke
        android:width="1dp"
        android:color="@color/brand_primary" />
    <corners android:radius="14dp" />
</shape>
```

#### `res/drawable/bg_sort_pill_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/sort_inactive_bg" />
    <corners android:radius="14dp" />
</shape>
```

#### `res/drawable/bg_tag_risk_low.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/risk_low_bg" />
    <corners android:radius="6dp" />
</shape>
```

#### `res/drawable/bg_tag_risk_mid.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/risk_mid_bg" />
    <corners android:radius="6dp" />
</shape>
```

#### `res/drawable/bg_tag_risk_high.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/risk_high_bg" />
    <corners android:radius="6dp" />
</shape>
```

#### `res/drawable/bg_dot_cash.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/asset_cash" />
    <size
        android:width="8dp"
        android:height="8dp" />
</shape>
```

#### `res/drawable/bg_dot_fixed.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/asset_fixed" />
    <size
        android:width="8dp"
        android:height="8dp" />
</shape>
```

#### `res/drawable/bg_dot_equity.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/asset_equity" />
    <size
        android:width="8dp"
        android:height="8dp" />
</shape>
```

#### `res/drawable/ic_eye_open.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M1,12C1,12 5,4 12,4C19,4 23,12 23,12C23,12 19,20 12,20C5,20 1,12 1,12Z"
        android:strokeColor="#B8C7E0"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
    <path
        android:fillColor="#00000000"
        android:pathData="M12,12m-3,0a3,3 0,1 1,6 0a3,3 0,1 1,-6 0"
        android:strokeColor="#B8C7E0"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

#### `res/drawable/ic_eye_closed.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M17.94,17.94A10.07,10.07 0,0 1,12 20C5,20 1,12 1,12A18.45,18.45 0,0 1,6.06 6.06M9.9,4.24A9.12,9.12 0,0 1,12 4C19,4 23,12 23,12A18.5,18.5 0,0 1,20.84 15.19M14.12,14.12A3,3 0,1 1,9.88 9.88"
        android:strokeColor="#B8C7E0"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
    <path
        android:fillColor="#00000000"
        android:pathData="M1,1L23,23"
        android:strokeColor="#B8C7E0"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

#### `res/drawable/ic_shield_check.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M12,22s8,-4 8,-10V5l-8,-3 -8,3v7c0,6 8,10 8,10z"
        android:strokeColor="#F3D38C"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
    <path
        android:fillColor="#00000000"
        android:pathData="M9,12l2,2 4,-4"
        android:strokeColor="#F3D38C"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

#### `res/drawable/ic_transfer_in.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M12,3v12m0,0l-4,-4m4,4l4,-4"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
    <path
        android:fillColor="#00000000"
        android:pathData="M4,17v2a2,2 0,0 0,2 2h12a2,2 0,0 0,2 -2v-2"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

#### `res/drawable/ic_transfer_out.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M12,15V3m0,0l-4,4m4,-4l4,4"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
    <path
        android:fillColor="#00000000"
        android:pathData="M4,17v2a2,2 0,0 0,2 2h12a2,2 0,0 0,2 -2v-2"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

#### `res/drawable/ic_auto_invest.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M8,2v3M16,2v3M3,9h18M5,5h14a2,2 0,0 1,2 2v12a2,2 0,0 1,-2 2H5a2,2 0,0 1,-2 -2V7a2,2 0,0 1,2 -2z"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
    <path
        android:fillColor="#00000000"
        android:pathData="M9,14l2,2 4,-4"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

#### `res/drawable/ic_bill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M6,2h12a2,2 0,0 1,2 2v17l-3,-2 -3,2 -2,-2 -2,2 -3,-2 -3,2V4a2,2 0,0 1,2 -2z"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
    <path
        android:fillColor="#00000000"
        android:pathData="M9,8h6M9,12h6M9,16h3"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

---

### 3. `res/layout/item_holding_product.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="10dp"
    android:background="@drawable/bg_card_white"
    android:clickable="true"
    android:focusable="true"
    android:paddingHorizontal="16dp"
    android:paddingVertical="14dp">

    <TextView
        android:id="@+id/tvProductName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginEnd="8dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvRiskTag"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="招商朝朝宝货币增强A" />

    <TextView
        android:id="@+id/tvRiskTag"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_tag_risk_low"
        android:paddingHorizontal="8dp"
        android:paddingVertical="3dp"
        android:textColor="@color/risk_low_text"
        android:textSize="11sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="@id/tvProductName"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvProductName"
        tools:text="R1 低风险" />

    <TextView
        android:id="@+id/tvProductCategory"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:textColor="@color/text_muted"
        android:textSize="12sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvProductName"
        tools:text="现金管理 · 灵活申赎" />

    <View
        android:id="@+id/dividerItem"
        android:layout_width="0dp"
        android:layout_height="1dp"
        android:layout_marginTop="12dp"
        android:background="@color/border_card"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvProductCategory" />

    <!-- 持有金额 -->
    <TextView
        android:id="@+id/tvHoldingLabel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:text="持有金额(元)"
        android:textColor="@color/text_muted"
        android:textSize="11sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/dividerItem" />

    <TextView
        android:id="@+id/tvHoldingAmount"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:fontFamily="sans-serif-medium"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvHoldingLabel"
        tools:text="128,450.00" />

    <!-- 最新日收益 -->
    <TextView
        android:id="@+id/tvDailyReturnLabel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:text="最新日收益"
        android:textColor="@color/text_muted"
        android:textSize="11sp"
        app:layout_constraintEnd_toStartOf="@id/tvReturnRateLabel"
        app:layout_constraintStart_toEndOf="@id/tvHoldingLabel"
        app:layout_constraintTop_toBottomOf="@id/dividerItem" />

    <TextView
        android:id="@+id/tvDailyReturn"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:fontFamily="sans-serif-medium"
        android:textColor="@color/profit_up"
        android:textSize="15sp"
        app:layout_constraintEnd_toEndOf="@id/tvDailyReturnLabel"
        app:layout_constraintStart_toStartOf="@id/tvDailyReturnLabel"
        app:layout_constraintTop_toBottomOf="@id/tvDailyReturnLabel"
        tools:text="+36.82" />

    <!-- 持有收益率 -->
    <TextView
        android:id="@+id/tvReturnRateLabel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:text="累计收益率"
        android:textColor="@color/text_muted"
        android:textSize="11sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/dividerItem" />

    <TextView
        android:id="@+id/tvReturnRate"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:fontFamily="sans-serif-medium"
        android:textColor="@color/profit_up"
        android:textSize="15sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvReturnRateLabel"
        tools:text="+2.48%" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### 4. `res/layout/activity_main.xml`

> 说明：自定义 View 包名设为 `com.example.wealthdashboard`，请确保与 Kotlin 文件包名一致。

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    android:clipToPadding="false"
    android:overScrollMode="never"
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
            android:text="财富总览"
            android:textColor="@color/text_primary"
            android:textSize="22sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvUpdateDate"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="数据更新至 12-01"
            android:textColor="@color/text_muted"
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
            android:background="@drawable/bg_hero_card"
            android:padding="20dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvPageTitle">

            <TextView
                android:id="@+id/tvTotalAssetLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="总资产(元)"
                android:textColor="@color/hero_text_muted"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageView
                android:id="@+id/ivToggleEye"
                android:layout_width="28dp"
                android:layout_height="28dp"
                android:layout_marginStart="6dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="切换金额显示"
                android:padding="4dp"
                android:src="@drawable/ic_eye_open"
                app:layout_constraintBottom_toBottomOf="@id/tvTotalAssetLabel"
                app:layout_constraintStart_toEndOf="@id/tvTotalAssetLabel"
                app:layout_constraintTop_toTopOf="@id/tvTotalAssetLabel" />

            <LinearLayout
                android:id="@+id/llSecurityBadge"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_hero_badge"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingHorizontal="10dp"
                android:paddingVertical="4dp"
                app:layout_constraintBottom_toBottomOf="@id/tvTotalAssetLabel"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvTotalAssetLabel">

                <ImageView
                    android:layout_width="14dp"
                    android:layout_height="14dp"
                    android:contentDescription="资产保障"
                    android:src="@drawable/ic_shield_check" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="4dp"
                    android:text="稳健配置中"
                    android:textColor="@color/hero_accent_gold"
                    android:textSize="11sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <TextView
                android:id="@+id/tvTotalAssetAmount"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:fontFamily="sans-serif-medium"
                android:letterSpacing="0.02"
                android:textColor="@android:color/white"
                android:textSize="32sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAssetLabel"
                tools:text="486,920.58" />

            <!-- 昨日收益 & 累计收益 容器 -->
            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_hero_badge"
                android:orientation="horizontal"
                android:paddingHorizontal="14dp"
                android:paddingVertical="12dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAssetAmount">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="昨日收益(元)"
                        android:textColor="@color/hero_text_muted"
                        android:textSize="11sp" />

                    <TextView
                        android:id="@+id/tvYesterdayReturn"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:fontFamily="sans-serif-medium"
                        android:textColor="@color/profit_up"
                        android:textSize="16sp"
                        android:textStyle="bold"
                        tools:text="+1,248.36" />
                </LinearLayout>

                <View
                    android:layout_width="1dp"
                    android:layout_height="match_parent"
                    android:layout_marginHorizontal="12dp"
                    android:layout_marginVertical="4dp"
                    android:background="#2EFFFFFF" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="累计收益 / 收益率"
                        android:textColor="@color/hero_text_muted"
                        android:textSize="11sp" />

                    <LinearLayout
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/tvTotalReturn"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="sans-serif-medium"
                            android:textColor="@color/profit_up"
                            android:textSize="16sp"
                            android:textStyle="bold"
                            tools:text="+42,618.90" />

                        <TextView
                            android:id="@+id/tvTotalReturnRate"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="6dp"
                            android:background="@drawable/bg_tag_risk_low"
                            android:paddingHorizontal="6dp"
                            android:paddingVertical="2dp"
                            android:textColor="@color/profit_up"
                            android:textSize="11sp"
                            android:textStyle="bold"
                            tools:text="+9.59%" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 2. 快捷功能入口栏 -->
        <LinearLayout
            android:id="@+id/llQuickActions"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_card_white"
            android:baselineAligned="false"
            android:orientation="horizontal"
            android:paddingVertical="14dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardHeroAsset">

            <!-- 转入 -->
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

                <ImageView
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_quick_action_icon"
                    android:contentDescription="转入"
                    android:padding="10dp"
                    android:src="@drawable/ic_transfer_in" />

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
                android:id="@+id/actionTransferOut"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">

                <ImageView
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_quick_action_icon"
                    android:contentDescription="转出"
                    android:padding="10dp"
                    android:src="@drawable/ic_transfer_out" />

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

                <ImageView
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_quick_action_icon"
                    android:contentDescription="定投计划"
                    android:padding="10dp"
                    android:src="@drawable/ic_auto_invest" />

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
                android:id="@+id/actionIncomeBill"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="vertical">

                <ImageView
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:background="@drawable/bg_quick_action_icon"
                    android:contentDescription="收益账单"
                    android:padding="10dp"
                    android:src="@drawable/ic_bill" />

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

        <!-- 3. 数据可视化区域：收益走势折线图 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardLineChart"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_card_white"
            android:padding="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/llQuickActions">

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

            <TextView
                android:id="@+id/tvPeriodReturnSummary"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textColor="@color/profit_up"
                android:textSize="13sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvChartTitle"
                tools:text="近7日累计 +4,820.40 元 (+1.02%)" />

            <!-- 周期切换 Tab -->
            <LinearLayout
                android:id="@+id/llChartPeriodTabs"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_tab_container"
                android:orientation="horizontal"
                android:padding="3dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <TextView
                    android:id="@+id/tab7Days"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_tab_selected"
                    android:clickable="true"
                    android:focusable="true"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="5dp"
                    android:text="近7日"
                    android:textColor="@color/brand_primary"
                    android:textSize="12sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tab1Month"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:clickable="true"
                    android:focusable="true"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="5dp"
                    android:text="近1月"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />
            </LinearLayout>

            <com.example.wealthdashboard.IncomeLineChartView
                android:id="@+id/lineChartView"
                android:layout_width="0dp"
                android:layout_height="176dp"
                android:layout_marginTop="14dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvPeriodReturnSummary" />
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 4. 数据可视化区域：资产分布环形图 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardDonutChart"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_card_white"
            android:padding="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardLineChart">

            <TextView
                android:id="@+id/tvDonutTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="资产分布"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="均衡配置 · 降低波动"
                android:textColor="@color/text_muted"
                android:textSize="12sp"
                app:layout_constraintBottom_toBottomOf="@id/tvDonutTitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvDonutTitle" />

            <com.example.wealthdashboard.AssetDonutChartView
                android:id="@+id/donutChartView"
                android:layout_width="132dp"
                android:layout_height="132dp"
                android:layout_marginTop="16dp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvDonutTitle" />

            <!-- 右侧图例列表 -->
            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:orientation="vertical"
                app:layout_constraintBottom_toBottomOf="@id/donutChartView"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/donutChartView"
                app:layout_constraintTop_toTopOf="@id/donutChartView">

                <!-- 现金 -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingVertical="6dp">

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:background="@drawable/bg_dot_cash" />

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:layout_weight="1"
                        android:text="现金类"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvCashPercent"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:fontFamily="sans-serif-medium"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="26.4%" />
                </LinearLayout>

                <!-- 固收 -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingVertical="6dp">

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:background="@drawable/bg_dot_fixed" />

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:layout_weight="1"
                        android:text="固收类"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvFixedPercent"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:fontFamily="sans-serif-medium"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="44.8%" />
                </LinearLayout>

                <!-- 权益 -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingVertical="6dp">

                    <View
                        android:layout_width="8dp"
                        android:layout_height="8dp"
                        android:background="@drawable/bg_dot_equity" />

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:layout_weight="1"
                        android:text="权益类"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvEquityPercent"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:fontFamily="sans-serif-medium"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="28.8%" />
                </LinearLayout>
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 5. 持仓产品列表标题与排序切换 -->
        <TextView
            android:id="@+id/tvHoldingsTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="20dp"
            android:text="持仓产品"
            android:textColor="@color/text_primary"
            android:textSize="17sp"
            android:textStyle="bold"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardDonutChart" />

        <TextView
            android:id="@+id/tvHoldingsCount"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="6dp"
            android:textColor="@color/text_muted"
            android:textSize="12sp"
            app:layout_constraintBottom_toBottomOf="@id/tvHoldingsTitle"
            app:layout_constraintStart_toEndOf="@id/tvHoldingsTitle"
            app:layout_constraintTop_toTopOf="@id/tvHoldingsTitle"
            tools:text="(4只)" />

        <LinearLayout
            android:id="@+id/llSortControls"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            app:layout_constraintBottom_toBottomOf="@id/tvHoldingsTitle"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvHoldingsTitle">

            <TextView
                android:id="@+id/btnSortByAmount"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_sort_pill_active"
                android:clickable="true"
                android:focusable="true"
                android:paddingHorizontal="12dp"
                android:paddingVertical="5dp"
                android:text="按金额 ↓"
                android:textColor="@color/brand_primary"
                android:textSize="12sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/btnSortByReturn"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_sort_pill_inactive"
                android:clickable="true"
                android:focusable="true"
                android:paddingHorizontal="12dp"
                android:paddingVertical="5dp"
                android:text="按收益"
                android:textColor="@color/text_secondary"
                android:textSize="12sp" />
        </LinearLayout>

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvHoldings"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:nestedScrollingEnabled="false"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvHoldingsTitle"
            tools:itemCount="4"
            tools:listitem="@layout/item_holding_product" />

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

### 5. 自定义可视化组件与列表适配器

#### `IncomeLineChartView.kt`
```kotlin
package com.example.wealthdashboard

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlin.math.max

data class ChartPoint(
    val dateLabel: String,
    val value: Float
)

class IncomeLineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var points: List<ChartPoint> = emptyList()
    private var animProgress: Float = 1f
    private var animator: ValueAnimator? = null

    private val density = resources.displayMetrics.density

    private val lineColor = ContextCompat.getColor(context, R.color.brand_primary)
    private val gridColor = ContextCompat.getColor(context, R.color.divider_light)
    private val labelColor = ContextCompat.getColor(context, R.color.text_muted)

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        color = lineColor
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = gridColor
        pathEffect = DashPathEffect(floatArrayOf(6f * density, 5f * density), 0f)
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = labelColor
        textSize = 11f * resources.displayMetrics.scaledDensity
    }

    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(46, 36, 107, 253)
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = lineColor
    }

    private val dotCenterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val linePath = Path()
    private val fillPath = Path()

    init {
        if (isInEditMode) {
            points = listOf(
                ChartPoint("11-25", 420f),
                ChartPoint("11-26", 680f),
                ChartPoint("11-27", 590f),
                ChartPoint("11-28", 1120f),
                ChartPoint("11-29", 1540f),
                ChartPoint("11-30", 1380f),
                ChartPoint("12-01", 1920f)
            )
        }
    }

    fun setData(newPoints: List<ChartPoint>, animate: Boolean = true) {
        points = newPoints
        animator?.cancel()
        if (animate && points.size >= 2) {
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 480L
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    animProgress = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            animProgress = 1f
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (points.size < 2) return

        val leftPad = 48f * density
        val rightPad = 14f * density
        val topPad = 14f * density
        val bottomPad = 26f * density

        val chartWidth = width - leftPad - rightPad
        val chartHeight = height - topPad - bottomPad
        if (chartWidth <= 0f || chartHeight <= 0f) return

        val rawMin = points.minOf { it.value }
        val rawMax = points.maxOf { it.value }
        val range = max(rawMax - rawMin, 1f)
        val minVal = rawMin - range * 0.12f
        val maxVal = rawMax + range * 0.12f
        val span = max(maxVal - minVal, 1f)

        // 绘制 3 条水平参考虚线与 Y 轴刻度
        val gridSteps = 2
        labelPaint.textAlign = Paint.Align.RIGHT
        for (i in 0..gridSteps) {
            val ratio = i / gridSteps.toFloat()
            val y = topPad + chartHeight * (1f - ratio)
            canvas.drawLine(leftPad, y, width - rightPad, y, gridPaint)

            val tickValue = minVal + span * ratio
            val tickLabel = String.format(Locale.CHINA, "%.0f", tickValue)
            canvas.drawText(tickLabel, leftPad - 8f * density, y + 4f * density, labelPaint)
        }

        // 计算坐标点
        val stepX = chartWidth / (points.size - 1)
        val xs = FloatArray(points.size)
        val ys = FloatArray(points.size)
        for (i in points.indices) {
            xs[i] = leftPad + stepX * i
            val normalized = (points[i].value - minVal) / span
            val targetY = topPad + chartHeight * (1f - normalized)
            val baseY = topPad + chartHeight
            ys[i] = baseY - (baseY - targetY) * animProgress
        }

        // 构建平滑贝塞尔曲线路径
        linePath.reset()
        fillPath.reset()
        linePath.moveTo(xs[0], ys[0])
        fillPath.moveTo(xs[0], topPad + chartHeight)
        fillPath.lineTo(xs[0], ys[0])

        for (i in 0 until points.size - 1) {
            val midX = (xs[i] + xs[i + 1]) / 2f
            linePath.cubicTo(midX, ys[i], midX, ys[i + 1], xs[i + 1], ys[i + 1])
            fillPath.cubicTo(midX, ys[i], midX, ys[i + 1], xs[i + 1], ys[i + 1])
        }

        fillPath.lineTo(xs.last(), topPad + chartHeight)
        fillPath.close()

        fillPaint.shader = LinearGradient(
            0f, topPad, 0f, topPad + chartHeight,
            Color.argb(72, 36, 107, 253),
            Color.argb(4, 36, 107, 253),
            Shader.TileMode.CLAMP
        )

        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)

        // 绘制末端高亮点
        val lastX = xs.last()
        val lastY = ys.last()
        canvas.drawCircle(lastX, lastY, 8f * density, haloPaint)
        canvas.drawCircle(lastX, lastY, 4.5f * density, dotPaint)
        canvas.drawCircle(lastX, lastY, 2f * density, dotCenterPaint)

        // 绘制 X 轴起止及中点日期
        val labelY = height - 6f * density
        labelPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(points.first().dateLabel, leftPad, labelY, labelPaint)

        val midIndex = points.size / 2
        labelPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(points[midIndex].dateLabel, xs[midIndex], labelY, labelPaint)

        labelPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(points.last().dateLabel, width - rightPad, labelY, labelPaint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
```

#### `AssetDonutChartView.kt`
```kotlin
package com.example.wealthdashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.min

data class AssetSegment(
    val label: String,
    val percentage: Float,
    val color: Int
)

class AssetDonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var segments: List<AssetSegment> = emptyList()
    private val density = resources.displayMetrics.density
    private val arcRect = RectF()

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 18f * density
        strokeCap = Paint.Cap.BUTT
    }

    private val centerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_muted)
        textSize = 11f * resources.displayMetrics.scaledDensity
        textAlign = Paint.Align.CENTER
    }

    private val centerValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = 15f * resources.displayMetrics.scaledDensity
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }

    init {
        if (isInEditMode) {
            segments = listOf(
                AssetSegment("现金类", 26.4f, ContextCompat.getColor(context, R.color.asset_cash)),
                AssetSegment("固收类", 44.8f, ContextCompat.getColor(context, R.color.asset_fixed)),
                AssetSegment("权益类", 28.8f, ContextCompat.getColor(context, R.color.asset_equity))
            )
        }
    }

    fun setSegments(newSegments: List<AssetSegment>) {
        segments = newSegments
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (segments.isEmpty()) return

        val strokeW = 18f * density
        val size = min(width, height).toFloat()
        val halfStroke = strokeW / 2f
        val left = (width - size) / 2f + halfStroke + 4f * density
        val top = (height - size) / 2f + halfStroke + 4f * density
        val right = (width + size) / 2f - halfStroke - 4f * density
        val bottom = (height + size) / 2f - halfStroke - 4f * density
        arcRect.set(left, top, right, bottom)

        val total = segments.sumOf { it.percentage.toDouble() }.toFloat().coerceAtLeast(1f)
        val gapAngle = if (segments.size > 1) 3f else 0f
        var startAngle = -90f

        for (segment in segments) {
            val sweep = (segment.percentage / total) * 360f - gapAngle
            if (sweep > 0f) {
                arcPaint.color = segment.color
                canvas.drawArc(arcRect, startAngle, sweep, false, arcPaint)
            }
            startAngle += sweep + gapAngle
        }

        val centerX = width / 2f
        val centerY = height / 2f
        canvas.drawText("资产配置", centerX, centerY - 4f * density, centerTitlePaint)
        canvas.drawText("${segments.size}大类", centerX, centerY + 15f * density, centerValuePaint)
    }
}
```

#### `HoldingProductAdapter.kt`
```kotlin
package com.example.wealthdashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wealthdashboard.databinding.ItemHoldingProductBinding
import java.text.DecimalFormat
import kotlin.math.abs

enum class RiskLevel {
    LOW, MID, HIGH
}

data class HoldingProduct(
    val id: String,
    val name: String,
    val categoryDesc: String,
    val riskTag: String,
    val riskLevel: RiskLevel,
    val holdingAmount: Double,
    val dailyReturn: Double,
    val returnRate: Double
)

class HoldingProductAdapter(
    private val onItemClick: (HoldingProduct) -> Unit
) : RecyclerView.Adapter<HoldingProductAdapter.ProductViewHolder>() {

    private val items = mutableListOf<HoldingProduct>()
    private var isAmountVisible = true
    private val moneyFormat = DecimalFormat("#,##0.00")

    fun submitList(newItems: List<HoldingProduct>, amountVisible: Boolean) {
        items.clear()
        items.addAll(newItems)
        isAmountVisible = amountVisible
        notifyDataSetChanged()
    }

    fun setAmountVisible(visible: Boolean) {
        if (isAmountVisible != visible) {
            isAmountVisible = visible
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemHoldingProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ProductViewHolder(
        private val binding: ItemHoldingProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: HoldingProduct) {
            val ctx = binding.root.context
            binding.tvProductName.text = product.name
            binding.tvProductCategory.text = product.categoryDesc
            binding.tvRiskTag.text = product.riskTag

            when (product.riskLevel) {
                RiskLevel.LOW -> {
                    binding.tvRiskTag.setBackgroundResource(R.drawable.bg_tag_risk_low)
                    binding.tvRiskTag.setTextColor(ContextCompat.getColor(ctx, R.color.risk_low_text))
                }
                RiskLevel.MID -> {
                    binding.tvRiskTag.setBackgroundResource(R.drawable.bg_tag_risk_mid)
                    binding.tvRiskTag.setTextColor(ContextCompat.getColor(ctx, R.color.risk_mid_text))
                }
                RiskLevel.HIGH -> {
                    binding.tvRiskTag.setBackgroundResource(R.drawable.bg_tag_risk_high)
                    binding.tvRiskTag.setTextColor(ContextCompat.getColor(ctx, R.color.risk_high_text))
                }
            }

            if (isAmountVisible) {
                binding.tvHoldingAmount.text = moneyFormat.format(product.holdingAmount)
                val dailySign = if (product.dailyReturn >= 0) "+" else "-"
                binding.tvDailyReturn.text = "$dailySign${moneyFormat.format(abs(product.dailyReturn))}"
            } else {
                binding.tvHoldingAmount.text = "****.**"
                binding.tvDailyReturn.text = "****"
            }

            val dailyColor = if (product.dailyReturn >= 0) {
                ContextCompat.getColor(ctx, R.color.profit_up)
            } else {
                ContextCompat.getColor(ctx, R.color.profit_down)
            }
            binding.tvDailyReturn.setTextColor(dailyColor)

            val rateSign = if (product.returnRate >= 0) "+" else "-"
            binding.tvReturnRate.text = String.format("%s%.2f%%", rateSign, abs(product.returnRate))
            val rateColor = if (product.returnRate >= 0) {
                ContextCompat.getColor(ctx, R.color.profit_up)
            } else {
                ContextCompat.getColor(ctx, R.color.profit_down)
            }
            binding.tvReturnRate.setTextColor(rateColor)

            binding.root.setOnClickListener { onItemClick(product) }
        }
    }
}
```

---

### 6. `MainActivity.kt`

```kotlin
package com.example.wealthdashboard

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wealthdashboard.databinding.ActivityMainBinding
import java.text.DecimalFormat
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var holdingAdapter: HoldingProductAdapter

    private val moneyFormat = DecimalFormat("#,##0.00")

    // 状态字段
    private var isAmountVisible = true
    private var isSevenDaySelected = true
    private var sortCriterion = SortCriterion.AMOUNT
    private var isSortDescending = true

    // Mock 核心资产数据
    private val totalAsset = 486920.58
    private val yesterdayReturn = 1248.36
    private val totalReturn = 42618.90
    private val totalReturnRate = 9.59

    // Mock 7日 / 1月收益曲线数据
    private val sevenDayPoints = listOf(
        ChartPoint("11-25", 320.5f),
        ChartPoint("11-26", 640.2f),
        ChartPoint("11-27", 510.8f),
        ChartPoint("11-28", 1180.0f),
        ChartPoint("11-29", 1890.4f),
        ChartPoint("11-30", 2410.6f),
        ChartPoint("12-01", 3658.9f)
    )

    private val oneMonthPoints = listOf(
        ChartPoint("11-02", 850.0f),
        ChartPoint("11-06", 1920.5f),
        ChartPoint("11-10", 1640.0f),
        ChartPoint("11-14", 3420.8f),
        ChartPoint("11-18", 4890.2f),
        ChartPoint("11-22", 6120.4f),
        ChartPoint("11-26", 7850.0f),
        ChartPoint("12-01", 10460.8f)
    )

    // Mock 持仓产品列表
    private val mockProducts = listOf(
        HoldingProduct(
            id = "p1",
            name = "招商朝朝宝货币增强A",
            categoryDesc = "现金管理 · 灵活申赎",
            riskTag = "R1 低风险",
            riskLevel = RiskLevel.LOW,
            holdingAmount = 128540.00,
            dailyReturn = 18.42,
            returnRate = 2.35
        ),
        HoldingProduct(
            id = "p2",
            name = "稳健添利纯债30天持有",
            categoryDesc = "固收理财 · 稳健票息",
            riskTag = "R2 中低风险",
            riskLevel = RiskLevel.MID,
            holdingAmount = 218140.58,
            dailyReturn = 326.80,
            returnRate = 4.68
        ),
        HoldingProduct(
            id = "p3",
            name = "沪深300指数增强C",
            categoryDesc = "权益基金 · 宽基配置",
            riskTag = "R3 中风险",
            riskLevel = RiskLevel.HIGH,
            holdingAmount = 94240.00,
            dailyReturn = 945.24,
            returnRate = 18.42
        ),
        HoldingProduct(
            id = "p4",
            name = "全球科技精选混合QDII",
            categoryDesc = "海外权益 · 成长赛道",
            riskTag = "R4 中高风险",
            riskLevel = RiskLevel.HIGH,
            holdingAmount = 46000.00,
            dailyReturn = -42.10,
            returnRate = -1.85
        )
    )

    enum class SortCriterion {
        AMOUNT, RETURN
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupHeroCard()
        setupQuickActions()
        setupLineChart()
        setupDonutChart()
        setupHoldingsList()
    }

    private fun setupHeroCard() {
        renderAssetAmounts()
        binding.ivToggleEye.setOnClickListener {
            isAmountVisible = !isAmountVisible
            renderAssetAmounts()
            holdingAdapter.setAmountVisible(isAmountVisible)
        }
    }

    private fun renderAssetAmounts() {
        if (isAmountVisible) {
            binding.ivToggleEye.setImageResource(R.drawable.ic_eye_open)
            binding.tvTotalAssetAmount.text = moneyFormat.format(totalAsset)

            val ySign = if (yesterdayReturn >= 0) "+" else "-"
            binding.tvYesterdayReturn.text = "$ySign${moneyFormat.format(abs(yesterdayReturn))}"

            val tSign = if (totalReturn >= 0) "+" else "-"
            binding.tvTotalReturn.text = "$tSign${moneyFormat.format(abs(totalReturn))}"
        } else {
            binding.ivToggleEye.setImageResource(R.drawable.ic_eye_closed)
            binding.tvTotalAssetAmount.text = "****.**"
            binding.tvYesterdayReturn.text = "****"
            binding.tvTotalReturn.text = "****"
        }

        val yColor = ContextCompat.getColor(
            this,
            if (yesterdayReturn >= 0) R.color.profit_up else R.color.profit_down
        )
        binding.tvYesterdayReturn.setTextColor(yColor)

        val tColor = ContextCompat.getColor(
            this,
            if (totalReturn >= 0) R.color.profit_up else R.color.profit_down
        )
        binding.tvTotalReturn.setTextColor(tColor)
        binding.tvTotalReturnRate.setTextColor(tColor)
        binding.tvTotalReturnRate.setBackgroundResource(
            if (totalReturnRate >= 0) R.drawable.profit_up_bg else R.drawable.profit_down_bg
        )
        val rateSign = if (totalReturnRate >= 0) "+" else "-"
        binding.tvTotalReturnRate.text = String.format("%s%.2f%%", rateSign, abs(totalReturnRate))
    }

    private fun setupQuickActions() {
        binding.actionTransferIn.setOnClickListener {
            showToast("进入「资金转入」")
        }
        binding.actionTransferOut.setOnClickListener {
            showToast("进入「资金转出」")
        }
        binding.actionAutoInvest.setOnClickListener {
            showToast("查看「定投计划」")
        }
        binding.actionIncomeBill.setOnClickListener {
            showToast("查看「收益账单」")
        }
    }

    private fun setupLineChart() {
        renderLineChartPeriod(animate = false)

        binding.tab7Days.setOnClickListener {
            if (!isSevenDaySelected) {
                isSevenDaySelected = true
                renderLineChartPeriod(animate = true)
            }
        }
        binding.tab1Month.setOnClickListener {
            if (isSevenDaySelected) {
                isSevenDaySelected = false
                renderLineChartPeriod(animate = true)
            }
        }
    }

    private fun renderLineChartPeriod(animate: Boolean) {
        if (isSevenDaySelected) {
            binding.tab7Days.setBackgroundResource(R.drawable.bg_tab_selected)
            binding.tab7Days.setTextColor(ContextCompat.getColor(this, R.color.brand_primary))
            binding.tab1Month.background = null
            binding.tab1Month.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.tvPeriodReturnSummary.text = "近7日累计 +3,658.90 元 (+0.76%)"
            binding.lineChartView.setData(sevenDayPoints, animate)
        } else {
            binding.tab1Month.setBackgroundResource(R.drawable.bg_tab_selected)
            binding.tab1Month.setTextColor(ContextCompat.getColor(this, R.color.brand_primary))
            binding.tab7Days.background = null
            binding.tab7Days.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.tvPeriodReturnSummary.text = "近1月累计 +10,460.80 元 (+2.19%)"
            binding.lineChartView.setData(oneMonthPoints, animate)
        }
    }

    private fun setupDonutChart() {
        val cashPct = 26.4f
        val fixedPct = 44.8f
        val equityPct = 28.8f

        binding.tvCashPercent.text = String.format("%.1f%%", cashPct)
        binding.tvFixedPercent.text = String.format("%.1f%%", fixedPct)
        binding.tvEquityPercent.text = String.format("%.1f%%", equityPct)

        binding.donutChartView.setSegments(
            listOf(
                AssetSegment("现金类", cashPct, ContextCompat.getColor(this, R.color.asset_cash)),
                AssetSegment("固收类", fixedPct, ContextCompat.getColor(this, R.color.asset_fixed)),
                AssetSegment("权益类", equityPct, ContextCompat.getColor(this, R.color.asset_equity))
            )
        )
    }

    private fun setupHoldingsList() {
        holdingAdapter = HoldingProductAdapter { product ->
            showToast("${product.name} · ${product.riskTag}")
        }
        binding.rvHoldings.layoutManager = LinearLayoutManager(this)
        binding.rvHoldings.adapter = holdingAdapter
        binding.tvHoldingsCount.text = "(${mockProducts.size}只)"

        binding.btnSortByAmount.setOnClickListener {
            if (sortCriterion == SortCriterion.AMOUNT) {
                isSortDescending = !isSortDescending
            } else {
                sortCriterion = SortCriterion.AMOUNT
                isSortDescending = true
            }
            renderHoldingsSort()
        }

        binding.btnSortByReturn.setOnClickListener {
            if (sortCriterion == SortCriterion.RETURN) {
                isSortDescending = !isSortDescending
            } else {
                sortCriterion = SortCriterion.RETURN
                isSortDescending = true
            }
            renderHoldingsSort()
        }

        renderHoldingsSort()
    }

    private fun renderHoldingsSort() {
        val arrow = if (isSortDescending) "↓" else "↑"
        val primaryColor = ContextCompat.getColor(this, R.color.brand_primary)
        val secondaryColor = ContextCompat.getColor(this, R.color.text_secondary)

        if (sortCriterion == SortCriterion.AMOUNT) {
            binding.btnSortByAmount.setBackgroundResource(R.drawable.bg_sort_pill_active)
            binding.btnSortByAmount.setTextColor(primaryColor)
            binding.btnSortByAmount.text = "按金额 $arrow"

            binding.btnSortByReturn.setBackgroundResource(R.drawable.bg_sort_pill_inactive)
            binding.btnSortByReturn.setTextColor(secondaryColor)
            binding.btnSortByReturn.text = "按收益"
        } else {
            binding.btnSortByReturn.setBackgroundResource(R.drawable.bg_sort_pill_active)
            binding.btnSortByReturn.setTextColor(primaryColor)
            binding.btnSortByReturn.text = "按收益 $arrow"

            binding.btnSortByAmount.setBackgroundResource(R.drawable.bg_sort_pill_inactive)
            binding.btnSortByAmount.setTextColor(secondaryColor)
            binding.btnSortByAmount.text = "按金额"
        }

        val sorted = when (sortCriterion) {
            SortCriterion.AMOUNT -> {
                if (isSortDescending) mockProducts.sortedByDescending { it.holdingAmount }
                else mockProducts.sortedBy { it.holdingAmount }
            }
            SortCriterion.RETURN -> {
                if (isSortDescending) mockProducts.sortedByDescending { it.dailyReturn }
                else mockProducts.sortedBy { it.dailyReturn }
            }
        }
        holdingAdapter.submitList(sorted, isAmountVisible)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
```

> **提示**：在 `MainActivity.kt` 的 `renderAssetAmounts()` 中，如需为累计收益率标签动态设置浅红/浅绿圆角背景，请确保 `res/drawable/` 下存在对应背景（`bg_tag_risk_low.xml` 为浅绿圆角，可复用 `bg_tag_profit_up.xml` 为浅红圆角）。补充 `res/drawable/bg_tag_profit_up.xml` 并修正 `R.drawable` 引用如下：

#### `res/drawable/bg_tag_profit_up.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/profit_up_bg" />
    <corners android:radius="6dp" />
</shape>
```

请将 `MainActivity.kt` 中 `binding.tvTotalReturnRate.setBackgroundResource(...)` 一行对应为：
```kotlin
        binding.tvTotalReturnRate.setBackgroundResource(
            if (totalReturnRate >= 0) R.drawable.bg_tag_profit_up else R.drawable.bg_tag_risk_low
        )
```