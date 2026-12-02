### 设计思路简述

1. **视觉风格与色彩体系**：整体采用现代私人银行级的轻奢深邃风，顶部核心资产卡以深海曜石蓝渐变（`#0F172A` → `#1E293B`）搭配磨砂半透明指标舱建立视觉锚点，背景采用清透冷灰（`#F4F6F9`）衬托纯白圆角卡片，提升页面呼吸感与信息专注度。
2. **金融语义与排版层级**：严格遵循国内金融产品的“红涨绿跌”色彩语义（珊瑚红 `#EF4444` 表正收益、翡翠绿 `#10B981` 表负收益），并对核心金额与收益率启用等宽数字特性（`tnum`），配合清晰的字号字重阶梯保证数据扫视效率。
3. **自研图形与动态体验**：通过自定义 `Canvas` 实现平滑贝塞尔曲线收益折线图（含渐变面积填充、虚线网格及切换属性动画）与分段圆角资产环形图，兼顾 Android Studio 布局实时预览（`init` 默认预览态数据）与运行时的丝滑过渡。
4. **全局状态与数据闭环**：全页金融数值严格联动对齐（总资产 = 现金 + 固收 + 权益 = 四大持仓之和，昨日总收益 = 各持仓日收益之和），一键隐私脱敏开关与多维排序状态在各模块间实时同步响应。

---

### 1. `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面与卡片基础色 -->
    <color name="bg_page">#F4F6F9</color>
    <color name="bg_card_surface">#FFFFFF</color>
    <color name="stroke_card_subtle">#E8EDF5</color>
    <color name="divider_line">#EEF2F6</color>

    <!-- 顶部总资产深色卡片渐变与内嵌色 -->
    <color name="hero_start">#0F172A</color>
    <color name="hero_center">#172554</color>
    <color name="hero_end">#1E293B</color>
    <color name="hero_glass_fill">#1FFFFFFF</color>
    <color name="hero_glass_stroke">#29FFFFFF</color>
    <color name="hero_text_primary">#FFFFFF</color>
    <color name="hero_text_secondary">#94A3B8</color>
    <color name="hero_gold_accent">#FBBF24</color>

    <!-- 文本层级色 -->
    <color name="text_primary">#0F172A</color>
    <color name="text_secondary">#64748B</color>
    <color name="text_tertiary">#94A3B8</color>

    <!-- 品牌与交互主色 -->
    <color name="brand_primary">#2563EB</color>
    <color name="brand_primary_soft">#EFF6FF</color>
    <color name="tab_track_bg">#F1F5F9</color>

    <!-- 金融涨跌语义色（红涨绿跌） -->
    <color name="profit_positive">#EF4444</color>
    <color name="profit_positive_hero">#FF6B6B</color>
    <color name="profit_positive_bg">#FEF2F2</color>
    <color name="profit_negative">#10B981</color>
    <color name="profit_negative_hero">#34D399</color>
    <color name="profit_negative_bg">#ECFDF5</color>

    <!-- 图表与资产分布专属色 -->
    <color name="chart_line_blue">#2563EB</color>
    <color name="chart_fill_start">#402563EB</color>
    <color name="chart_fill_end">#002563EB</color>
    <color name="chart_grid_line">#E2E8F0</color>
    <color name="asset_cash">#3B82F6</color>
    <color name="asset_fixed_income">#F59E0B</color>
    <color name="asset_equity">#8B5CF6</color>

    <!-- 风险等级标签语义色 -->
    <color name="risk_low_text">#0284C7</color>
    <color name="risk_low_bg">#E0F2FE</color>
    <color name="risk_med_low_text">#0D9488</color>
    <color name="risk_med_low_bg">#CCFBF1</color>
    <color name="risk_med_text">#D97706</color>
    <color name="risk_med_bg">#FEF3C7</color>
    <color name="risk_med_high_text">#EA580C</color>
    <color name="risk_med_high_bg">#FFEDD5</color>
</resources>
```

---

### 2. `app/src/main/res/drawable/` 资源文件

#### `res/drawable/bg_hero_asset_card.xml`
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
    <corners android:radius="22dp" />
</shape>
```

#### `res/drawable/bg_hero_metric_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/hero_glass_fill" />
    <stroke
        android:width="1dp"
        android:color="@color/hero_glass_stroke" />
    <corners android:radius="14dp" />
</shape>
```

#### `res/drawable/bg_surface_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card_surface" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_card_subtle" />
    <corners android:radius="18dp" />
</shape>
```

#### `res/drawable/bg_tab_container.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tab_track_bg" />
    <corners android:radius="10dp" />
</shape>
```

#### `res/drawable/bg_tab_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card_surface" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_card_subtle" />
    <corners android:radius="8dp" />
</shape>
```

#### `res/drawable/bg_quick_action_icon.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#1F2563EB">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_primary_soft" />
            <corners android:radius="16dp" />
        </shape>
    </item>
</ripple>
```

#### `res/drawable/bg_risk_tag.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/risk_low_bg" />
    <corners android:radius="6dp" />
</shape>
```

#### `res/drawable/dot_legend.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="10dp"
        android:height="10dp" />
    <solid android:color="@color/asset_cash" />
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
        android:pathData="M2,12C3.8,7.6 7.6,5 12,5C16.4,5 20.2,7.6 22,12C20.2,16.4 16.4,19 12,19C7.6,19 3.8,16.4 2,12Z"
        android:strokeWidth="1.8"
        android:strokeColor="#94A3B8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M12,12m-3,0a3,3 0,1 1,6 0a3,3 0,1 1,-6 0"
        android:strokeWidth="1.8"
        android:strokeColor="#94A3B8" />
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
        android:pathData="M3,3L21,21"
        android:strokeWidth="1.8"
        android:strokeColor="#94A3B8"
        android:strokeLineCap="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M10.58,10.58C10.21,10.95 10,11.46 10,12C10,13.1 10.9,14 12,14C12.54,14 13.05,13.79 13.42,13.42"
        android:strokeWidth="1.8"
        android:strokeColor="#94A3B8"
        android:strokeLineCap="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M9.88,5.09C10.58,4.89 11.29,4.79 12,4.79C16.4,4.79 20.2,7.6 22,12C21.35,13.59 20.41,14.99 19.24,16.12M6.53,6.53C4.62,7.81 3.07,9.69 2,12C3.8,16.4 7.6,19 12,19C13.94,19 15.77,18.43 17.34,17.42"
        android:strokeWidth="1.8"
        android:strokeColor="#94A3B8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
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
        android:pathData="M12,4V15M12,15L8,11M12,15L16,11"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M4,15V18C4,19.1 4.9,20 6,20H18C19.1,20 20,19.1 20,18V15"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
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
        android:pathData="M12,15V4M12,4L8,8M12,4L16,8"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M4,15V18C4,19.1 4.9,20 6,20H18C19.1,20 20,19.1 20,18V15"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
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
        android:pathData="M12,21C16.97,21 21,16.97 21,12C21,7.03 16.97,3 12,3C7.03,3 3,7.03 3,12C3,16.97 7.03,21 12,21Z"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_primary" />
    <path
        android:fillColor="#00000000"
        android:pathData="M12,7V12L15.5,14"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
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
        android:pathData="M6,3H18C19.1,3 20,3.9 20,5V19C20,20.1 19.1,21 18,21H6C4.9,21 4,20.1 4,19V5C4,3.9 4.9,3 6,3Z"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_primary"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M8,8H16M8,12H16M8,16H12"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_primary"
        android:strokeLineCap="round" />
</vector>
```

---

### 3. `app/src/main/res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/nestedScrollView"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    android:clipToPadding="false"
    android:fillViewport="true"
    android:overScrollMode="never"
    android:paddingBottom="28dp"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingHorizontal="16dp"
        android:paddingTop="16dp">

        <!-- 顶部标题栏 -->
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
            android:id="@+id/tvUpdateTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="数据更新于 今日 09:30"
            android:textColor="@color/text_tertiary"
            android:textSize="12sp"
            app:layout_constraintBaseline_toBaselineOf="@id/tvPageTitle"
            app:layout_constraintEnd_toEndOf="parent"
            tools:text="数据更新于 今日 09:30" />

        <!-- 模块 1：总资产核心卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardHeroAsset"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_hero_asset_card"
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

            <ImageView
                android:id="@+id/ivToggleEye"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:layout_marginStart="4dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="切换金额隐私显示"
                android:padding="6dp"
                android:src="@drawable/ic_eye_open"
                app:layout_constraintBottom_toBottomOf="@id/tvTotalAssetLabel"
                app:layout_constraintStart_toEndOf="@id/tvTotalAssetLabel"
                app:layout_constraintTop_toTopOf="@id/tvTotalAssetLabel" />

            <TextView
                android:id="@+id/tvSecurityBadge"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="账户安全保障中"
                android:textColor="@color/hero_gold_accent"
                android:textSize="11sp"
                app:layout_constraintBottom_toBottomOf="@id/tvTotalAssetLabel"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvTotalAssetLabel" />

            <TextView
                android:id="@+id/tvTotalAssetValue"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:fontFeatureSettings="tnum"
                android:letterSpacing="0.01"
                android:textColor="@color/hero_text_primary"
                android:textSize="32sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAssetLabel"
                tools:text="1,286,450.80" />

            <!-- 昨日收益与累计收益率双栏半透明舱 -->
            <LinearLayout
                android:id="@+id/layoutHeroMetrics"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_hero_metric_pill"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingHorizontal="16dp"
                android:paddingVertical="12dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAssetValue">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="昨日收益 (元)"
                        android:textColor="@color/hero_text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvYesterdayProfit"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:fontFeatureSettings="tnum"
                        android:textColor="@color/profit_positive_hero"
                        android:textSize="17sp"
                        android:textStyle="bold"
                        tools:text="+1,428.50" />
                </LinearLayout>

                <View
                    android:layout_width="1dp"
                    android:layout_height="28dp"
                    android:background="@color/hero_glass_stroke" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:orientation="vertical"
                    android:paddingStart="16dp"
                    android:paddingEnd="0dp">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="累计收益率"
                        android:textColor="@color/hero_text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvCumulativeRate"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:fontFeatureSettings="tnum"
                        android:textColor="@color/profit_positive_hero"
                        android:textSize="17sp"
                        android:textStyle="bold"
                        tools:text="+8.64%" />
                </LinearLayout>
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 模块 3（高频操作紧随核心资产卡）：快捷功能入口栏 -->
        <LinearLayout
            android:id="@+id/cardQuickActions"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_surface_card"
            android:baselineAligned="false"
            android:orientation="horizontal"
            android:paddingHorizontal="8dp"
            android:paddingVertical="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardHeroAsset">

            <LinearLayout
                android:id="@+id/btnActionTransferIn"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:gravity="center"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_quick_action_icon">

                    <ImageView
                        android:layout_width="24dp"
                        android:layout_height="24dp"
                        android:layout_gravity="center"
                        android:importantForAccessibility="no"
                        android:src="@drawable/ic_transfer_in" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="转入"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/btnActionTransferOut"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:gravity="center"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_quick_action_icon">

                    <ImageView
                        android:layout_width="24dp"
                        android:layout_height="24dp"
                        android:layout_gravity="center"
                        android:importantForAccessibility="no"
                        android:src="@drawable/ic_transfer_out" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="转出"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/btnActionAutoInvest"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:gravity="center"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_quick_action_icon">

                    <ImageView
                        android:layout_width="24dp"
                        android:layout_height="24dp"
                        android:layout_gravity="center"
                        android:importantForAccessibility="no"
                        android:src="@drawable/ic_auto_invest" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="定投计划"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/btnActionProfitBill"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:gravity="center"
                android:orientation="vertical">

                <FrameLayout
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_quick_action_icon">

                    <ImageView
                        android:layout_width="24dp"
                        android:layout_height="24dp"
                        android:layout_gravity="center"
                        android:importantForAccessibility="no"
                        android:src="@drawable/ic_bill" />
                </FrameLayout>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:text="收益账单"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp"
                    android:textStyle="bold" />
            </LinearLayout>
        </LinearLayout>

        <!-- 模块 2A：数据可视化区域 - 收益走势折线图卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardProfitTrend"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_surface_card"
            android:padding="18dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardQuickActions">

            <TextView
                android:id="@+id/tvTrendTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="收益走势"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvTrendSummary"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:fontFeatureSettings="tnum"
                android:textColor="@color/profit_positive"
                android:textSize="12sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTrendTitle"
                tools:text="近7日累计收益 +¥3,842.10" />

            <!-- 时间周期分段切换器 -->
            <LinearLayout
                android:id="@+id/layoutTrendTabs"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_tab_container"
                android:orientation="horizontal"
                android:padding="3dp"
                app:layout_constraintBottom_toBottomOf="@id/tvTrendSummary"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvTrendTitle">

                <TextView
                    android:id="@+id/tabPeriod7d"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_tab_selected"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="5dp"
                    android:text="近7日"
                    android:textColor="@color/brand_primary"
                    android:textSize="12sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tabPeriod1m"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="5dp"
                    android:text="近1月"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />
            </LinearLayout>

            <com.example.wealthdashboard.ProfitLineChartView
                android:id="@+id/lineChartProfit"
                android:layout_width="0dp"
                android:layout_height="190dp"
                android:layout_marginTop="14dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTrendSummary" />
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 模块 2B：数据可视化区域 - 资产分布环形比例图卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardAssetAllocation"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:background="@drawable/bg_surface_card"
            android:padding="18dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardProfitTrend">

            <TextView
                android:id="@+id/tvAllocationTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="资产配置比例"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvAllocationSubtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="稳健均衡型"
                android:textColor="@color/brand_primary"
                android:textSize="12sp"
                android:textStyle="bold"
                app:layout_constraintBaseline_toBaselineOf="@id/tvAllocationTitle"
                app:layout_constraintEnd_toEndOf="parent" />

            <com.example.wealthdashboard.AssetDonutChartView
                android:id="@+id/donutChartAllocation"
                android:layout_width="136dp"
                android:layout_height="136dp"
                android:layout_marginTop="16dp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvAllocationTitle" />

            <!-- 右侧资产分布图例明细 -->
            <LinearLayout
                android:id="@+id/layoutAllocationLegend"
                android:layout