# 设计思路

整体采用「深色资产卡 + 浅色内容卡」的层次对比：顶部用深靛蓝渐变承载总资产这一核心信息，制造视觉焦点；下方统一使用 20dp 圆角白色卡片承载图表、快捷入口与持仓列表，并用 16dp 页面边距和 12dp 卡片间距形成稳定的呼吸节奏。色彩上以品牌蓝 `#3B5BFE` 作为主色，红涨绿跌作为金融语义色，配套低饱和浅色底的风险标签与快捷入口底色，保证信息可读又不刺眼。图表全部用自定义 View 绘制——折线图带渐变填充、虚线网格和入场动画，环形图带间隙分割与扫入动画，这是提升「质感」的关键。交互上用 ViewBinding 驱动：眼睛图标切换脱敏、周期 Tab 切换图表数据、排序 Tab 重排持仓列表，并且金额隐藏时全卡数字与色彩状态联动更新。代码按「Activity / Adapter / 自定义 View / drawable」分层，每个文件独立可编译。

---

## 1. `app/build.gradle`（补充配置，确认已启用 ViewBinding）

```groovy
android {
    // ...
    buildFeatures {
        viewBinding true
    }
}
```

---

## 2. `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- ========== 基础色板 ========== -->
    <color name="bg_page">#F4F6FB</color>
    <color name="surface_white">#FFFFFF</color>
    <color name="text_primary">#0F1729</color>
    <color name="text_secondary">#6B7690</color>
    <color name="text_tertiary">#9AA4BA</color>
    <color name="divider">#EEF1F7</color>

    <color name="brand">#3B5BFE</color>
    <color name="brand_dark">#2436C9</color>
    <color name="brand_light">#E8EDFF</color>

    <!-- ========== 涨跌语义色（红涨绿跌） ========== -->
    <color name="up_red">#F0435B</color>
    <color name="down_green">#0FA97A</color>
    <color name="up_red_on_dark">#FF8A9B</color>
    <color name="down_green_on_dark">#4BE3B0</color>

    <!-- ========== 资产卡渐变与文字 ========== -->
    <color name="asset_gradient_start">#2B3A63</color>
    <color name="asset_gradient_end">#161D33</color>
    <color name="asset_text_muted">#A7B3D1</color>
    <color name="asset_text_faint">#7A87AC</color>
    <color name="asset_divider">#33FFFFFF</color>

    <!-- ========== 折线图 ========== -->
    <color name="chart_line">#3B5BFE</color>
    <color name="chart_fill_top">#4D3B5BFE</color>
    <color name="chart_fill_bottom">#003B5BFE</color>
    <color name="chart_grid">#E6EAF3</color>
    <color name="chart_label">#9AA4BA</color>
    <color name="chart_dot">#FFFFFF</color>

    <!-- ========== 资产分布环 ========== -->
    <color name="donut_cash">#3B5BFE</color>
    <color name="donut_fixed">#7C5CFF</color>
    <color name="donut_equity">#20C7B0</color>

    <!-- ========== 快捷入口 ========== -->
    <color name="quick_blue_bg">#E8EDFF</color>
    <color name="quick_green_bg">#E3F8F0</color>
    <color name="quick_orange_bg">#FFF2E2</color>
    <color name="quick_purple_bg">#F0EBFF</color>
    <color name="quick_green">#0FA97A</color>
    <color name="quick_orange">#E08A16</color>
    <color name="quick_purple">#7C5CFF</color>

    <!-- ========== 风险标签 ========== -->
    <color name="tag_low_bg">#E3F8F0</color>
    <color name="tag_low_text">#0A8F66</color>
    <color name="tag_mid_low_bg">#E8EDFF</color>
    <color name="tag_mid_low_text">#3550D8</color>
    <color name="tag_mid_bg">#FFF2E2</color>
    <color name="tag_mid_text">#C2760B</color>
    <color name="tag_high_bg">#FDECEF</color>
    <color name="tag_high_text">#D93A50</color>

    <!-- ========== Tab 控件 ========== -->
    <color name="tab_track">#F1F4FA</color>
    <color name="tab_inactive_text">#8C97AE</color>

    <color name="white">#FFFFFF</color>
    <color name="transparent">#00000000</color>
</resources>
```

---

## 3. `res/drawable/bg_asset_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:endColor="@color/asset_gradient_end"
        android:startColor="@color/asset_gradient_start"
        android:type="linear" />
    <corners android:radius="26dp" />
</shape>
```

---

## 4. `res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_white" />
    <corners android:radius="20dp" />
    <stroke
        android:width="1dp"
        android:color="#F0F2F8" />
</shape>
```

---

## 5. `res/drawable/bg_quick_blue.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/quick_blue_bg" />
    <corners android:radius="14dp" />
</shape>
```

---

## 6. `res/drawable/bg_quick_green.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/quick_green_bg" />
    <corners android:radius="14dp" />
</shape>
```

---

## 7. `res/drawable/bg_quick_orange.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/quick_orange_bg" />
    <corners android:radius="14dp" />
</shape>
```

---

## 8. `res/drawable/bg_quick_purple.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/quick_purple_bg" />
    <corners android:radius="14dp" />
</shape>
```

---

## 9. `res/drawable/bg_tab_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tab_track" />
    <corners android:radius="12dp" />
</shape>
```

---

## 10. `res/drawable/bg_tab_active.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand" />
    <corners android:radius="9dp" />
</shape>
```

---

## 11. `res/drawable/bg_tag_low.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tag_low_bg" />
    <corners android:radius="5dp" />
</shape>
```

---

## 12. `res/drawable/bg_tag_mid_low.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tag_mid_low_bg" />
    <corners android:radius="5dp" />
</shape>
```

---

## 13. `res/drawable/bg_tag_mid.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tag_mid_bg" />
    <corners android:radius="5dp" />
</shape>
```

---

## 14. `res/drawable/bg_tag_high.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tag_high_bg" />
    <corners android:radius="5dp" />
</shape>
```

---

## 15. `res/drawable/bg_dot_cash.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/donut_cash" />
    <size
        android:width="8dp"
        android:height="8dp" />
</shape>
```

---

## 16. `res/drawable/bg_dot_fixed.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/donut_fixed" />
    <size
        android:width="8dp"
        android:height="8dp" />
</shape>
```

---

## 17. `res/drawable/bg_dot_equity.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/donut_equity" />
    <size
        android:width="8dp"
        android:height="8dp" />
</shape>
```

---

## 18. `res/drawable/ic_eye_open.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M1.6,12 C4.6,6.2 8,4.2 12,4.2 C16,4.2 19.4,6.2 22.4,12 C19.4,17.8 16,19.8 12,19.8 C8,19.8 4.6,17.8 1.6,12 Z"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.6" />
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M9,12 A3,3 0 1,0 15,12 A3,3 0 1,0 9,12 Z" />
</vector>
```

---

## 19. `res/drawable/ic_eye_closed.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M1.6,12 C4.6,6.2 8,4.2 12,4.2 C16,4.2 19.4,6.2 22.4,12 C19.4,17.8 16,19.8 12,19.8 C8,19.8 4.6,17.8 1.6,12 Z"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.6" />
    <path
        android:fillColor="#00000000"
        android:pathData="M3.2,3.2 L20.8,20.8"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeWidth="1.8" />
</vector>
```

---

## 20. `res/drawable/ic_transfer_in.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M12,4 L12,15.2"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeWidth="1.9" />
    <path
        android:fillColor="#00000000"
        android:pathData="M7,10.4 L12,15.4 L17,10.4"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.9" />
    <path
        android:fillColor="#00000000"
        android:pathData="M4.5,19.2 L19.5,19.2"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeWidth="1.9" />
</vector>
```

---

## 21. `res/drawable/ic_transfer_out.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M12,15.6 L12,4.4"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeWidth="1.9" />
    <path
        android:fillColor="#00000000"
        android:pathData="M7,9.6 L12,4.6 L17,9.6"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.9" />
    <path
        android:fillColor="#00000000"
        android:pathData="M4.5,19.2 L19.5,19.2"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeWidth="1.9" />
</vector>
```

---

## 22. `res/drawable/ic_auto_invest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M4.2,7.2 L19.8,7.2 L19.8,20 L4.2,20 Z"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
    <path
        android:fillColor="#00000000"
        android:pathData="M4.2,11 L19.8,11"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeWidth="1.8" />
    <path
        android:fillColor="#00000000"
        android:pathData="M8.4,4.2 L8.4,8.2"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeWidth="1.8" />
    <path
        android:fillColor="#00000000"
        android:pathData="M15.6,4.2 L15.6,8.2"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeWidth="1.8" />
</vector>
```

---

## 23. `res/drawable/ic_bill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M6,3.4 L18,3.4 L18,20.6 L15,19 L12,20.6 L9,19 L6,20.6 Z"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
    <path
        android:fillColor="#00000000"
        android:pathData="M9.4,8.6 L14.6,8.6"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeWidth="1.7" />
    <path
        android:fillColor="#00000000"
        android:pathData="M9.4,12.6 L14.6,12.6"
        android:strokeColor="#FFFFFFFF"
        android:strokeLineCap="round"
        android:strokeWidth="1.7" />
</vector>
```

---

## 24. `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    tools:context=".MainActivity">

    <!-- ================= 页面标题 ================= -->
    <TextView
        android:id="@+id/tvPageTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="16dp"
        android:layout_marginTop="16dp"
        android:fontFamily="sans-serif-medium"
        android:text="资产总览"
        android:textColor="@color/text_primary"
        android:textSize="20sp"
        android:textStyle="bold"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvUpdateTime"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginEnd="16dp"
        android:text="更新于 今日 15:30"
        android:textColor="@color/text_tertiary"
        android:textSize="11sp"
        app:layout_constraintBottom_toBottomOf="@+id/tvPageTitle"
        app:layout_constraintEnd_toEndOf="parent" />

    <!-- ================= 滚动内容区 ================= -->
    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollContent"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="14dp"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@+id/tvPageTitle">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="16dp"
            android:paddingEnd="16dp"
            android:paddingBottom="28dp">

            <!-- ============ 1. 总资产核心卡片 ============ -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardAsset"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:background="@drawable/bg_asset_card"
                android:paddingStart="20dp"
                android:paddingTop="18dp"
                android:paddingEnd="16dp"
                android:paddingBottom="18dp">

                <androidx.constraintlayout.widget.Guideline
                    android:id="@+id/glCenter"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    app:layout_constraintGuide_percent="0.5" />

                <TextView
                    android:id="@+id/tvTotalLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="总资产 (元)"
                    android:textColor="@color/asset_text_muted"
                    android:textSize="12sp"
                    app:layout_constraintBottom_toBottomOf="@+id/ivEye"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="@+id/ivEye" />

                <ImageView
                    android:id="@+id/ivEye"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="?attr/selectableItemBackgroundBorderless"
                    android:contentDescription="显示或隐藏金额"
                    android:padding="9dp"
                    android:src="@drawable/ic_eye_open"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/asset_text_muted" />

                <TextView
                    android:id="@+id/tvTotalAmount"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:fontFamily="sans-serif-medium"
                    android:textColor="@color/white"
                    android:textSize="34sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@+id/tvTotalLabel"
                    tools:text="328,560.42" />

                <View
                    android:id="@+id/vAssetDivider"
                    android:layout_width="0dp"
                    android:layout_height="1dp"
                    android:layout_marginTop="16dp"
                    android:background="@color/asset_divider"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@+id/tvTotalAmount" />

                <TextView
                    android:id="@+id/tvYesterdayLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="昨日收益"
                    android:textColor="@color/asset_text_faint"
                    android:textSize="11sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@+id/vAssetDivider" />

                <TextView
                    android:id="@+id/tvYesterdayProfit"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:textColor="@color/up_red_on_dark"
                    android:textSize="17sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@+id/tvYesterdayLabel"
                    tools:text="+125.93" />

                <TextView
                    android:id="@+id/tvRateLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="累计收益率"
                    android:textColor="@color/asset_text_faint"
                    android:textSize="11sp"
                    app:layout_constraintStart_toStartOf="@+id/glCenter"
                    app:layout_constraintTop_toTopOf="@+id/tvYesterdayLabel" />

                <TextView
                    android:id="@+id/tvTotalRate"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:textColor="@color/up_red_on_dark"
                    android:textSize="17sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="@+id/glCenter"
                    app:layout_constraintTop_toBottomOf="@+id/tvRateLabel"
                    tools:text="+8.62%" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- ============ 2. 快捷功能入口 ============ -->
            <LinearLayout
                android:id="@+id/layoutQuickActions"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:baselineAligned="false"
                android:orientation="horizontal"
                android:paddingTop="16dp"
                android:paddingBottom="16dp">

                <LinearLayout
                    android:id="@+id/actionTransferIn"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:background="?attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical"
                    android:paddingTop="4dp"
                    android:paddingBottom="4dp">

                    <FrameLayout
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_quick_blue">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:layout_gravity="center"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_transfer_in"
                            app:tint="@color/brand" />
                    </FrameLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="转入"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionTransferOut"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:background="?attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical"
                    android:paddingTop="4dp"
                    android:paddingBottom="4dp">

                    <FrameLayout
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_quick_green">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:layout_gravity="center"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_transfer_out"
                            app:tint="@color/quick_green" />
                    </FrameLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="转出"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionPlan"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:background="?attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical"
                    android:paddingTop="4dp"
                    android:paddingBottom="4dp">

                    <FrameLayout
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_quick_orange">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:layout_gravity="center"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_auto_invest"
                            app:tint="@color/quick_orange" />
                    </FrameLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="定投计划"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionBill"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:background="?attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical"
                    android:paddingTop="4dp"
                    android:paddingBottom="4dp">

                    <FrameLayout
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_quick_purple">

                        <ImageView
                            android:layout_width="22dp"
                            android:layout_height="22dp"
                            android:layout_gravity="center"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_bill"
                            app:tint="@color/quick_purple" />
                    </FrameLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="收益账单"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>
            </LinearLayout>

            <!-- ============ 3. 收益走势折线图 ============ -->
            <LinearLayout
                android:id="@+id/cardChart"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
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
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="收益走势"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        android:textStyle="bold" />

                    <LinearLayout
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_tab_track"
                        android:orientation="horizontal"
                        android:padding="3dp">

                        <TextView
                            android:id="@+id/tabWeek"
                            android:layout_width="56dp"
                            android:layout_height="28dp"
                            android:gravity="center"
                            android:text="近7日"
                            android:textColor="@color/tab_inactive_text"
                            android:textSize="12sp"
                            tools:background="@drawable/bg_tab_active"
                            tools:textColor="@color/white" />

                        <TextView
                            android:id="@+id/tabMonth"
                            android:layout_width="56dp"
                            android:layout_height="28dp"
                            android:gravity="center"
                            android:text="近1月"
                            android:textColor="@color/tab_inactive_text"
                            android:textSize="12sp" />
                    </LinearLayout>
                </LinearLayout>

                <TextView
                    android:id="@+id/tvChartSummary"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:textColor="@color/text_tertiary"
                    android:textSize="11sp"
                    tools:text="近7日累计收益 +735.65 元" />

                <com.example.wealthdash.widget.LineChartView
                    android:id="@+id/lineChart"
                    android:layout_width="match_parent"
                    android:layout_height="176dp"
                    android:layout_marginTop="10dp" />
            </LinearLayout>

            <!-- ============ 4. 资产分布环形图 ============ -->
            <LinearLayout
                android:id="@+id/cardDonut"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:padding="16dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="资产分布"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <com.example.wealthdash.widget.DonutChartView
                        android:id="@+id/donutChart"
                        android:layout_width="128dp"
                        android:layout_height="128dp" />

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
                            android:orientation="horizontal"
                            android:paddingTop="6dp"
                            android:paddingBottom="6dp">

                            <View
                                android:layout_width="8dp"
                                android:layout_height="8dp"
                                android:background="@drawable/bg_dot_cash" />

                            <TextView
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_marginStart="8dp"
                                android:layout_weight="1"
                                android:text="现金"
                                android:textColor="@color/text_secondary"
                                android:textSize="12sp" />

                            <TextView
                                android:id="@+id/tvCashPct"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="@color/text_primary"
                                android:textSize="13sp"
                                android:textStyle="bold"
                                tools:text="32.0%" />
                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:gravity="center_vertical"
                            android:orientation="horizontal"
                            android:paddingTop="6dp"
                            android:paddingBottom="6dp">

                            <View
                                android:layout_width="8dp"
                                android:layout_height="8dp"
                                android:background="@drawable/bg_dot_fixed" />

                            <TextView
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_marginStart="8dp"
                                android:layout_weight="1"
                                android:text="固收"
                                android:textColor="@color/text_secondary"
                                android:textSize="12sp" />

                            <TextView
                                android:id="@+id/tvFixedPct"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="@color/text_primary"
                                android:textSize="13sp"
                                android:textStyle="bold"
                                tools:text="38.0%" />
                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:gravity="center_vertical"
                            android:orientation="horizontal"
                            android:paddingTop="6dp"
                            android:paddingBottom="6dp">

                            <View
                                android:layout_width="8dp"
                                android:layout_height="8dp"
                                android:background="@drawable/bg_dot_equity" />

                            <TextView
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_marginStart="8dp"
                                android:layout_weight="1"
                                android:text="权益"
                                android:textColor="@color/text_secondary"
                                android:textSize="12sp" />

                            <TextView
                                android:id="@+id/tvEquityPct"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="@color/text_primary"
                                android:textSize="13sp"
                                android:textStyle="bold"
                                tools:text="30.0%" />
                        </LinearLayout>
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <!-- ============ 5. 持仓产品列表 ============ -->
            <LinearLayout
                android:id="@+id/cardHoldings"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:orientation="vertical"
                android:paddingStart="16dp"
                android:paddingTop="16dp"
                android:paddingEnd="16dp"
                android:paddingBottom="8dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="持仓产品"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        android:textStyle="bold" />

                    <LinearLayout
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_tab_track"
                        android:orientation="horizontal"
                        android:padding="3dp">

                        <TextView
                            android:id="@+id/sortByProfit"
                            android:layout_width="58dp"
                            android:layout_height="26dp"
                            android:gravity="center"
                            android:text="按收益"
                            android:textColor="@color/tab_inactive_text"
                            android:textSize="11sp"
                            tools:background="@drawable/bg_tab_active"
                            tools:textColor="@color/white" />

                        <TextView
                            android:id="@+id/sortByAmount"
                            android:layout_width="58dp"
                            android:layout_height="26dp"
                            android:gravity="center"
                            android:text="按金额"
                            android:textColor="@color/tab_inactive_text"
                            android:textSize="11sp" />
                    </LinearLayout>
                </LinearLayout>

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/rvHoldings"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:nestedScrollingEnabled="false"
                    android:overScrollMode="never"
                    tools:itemCount="4"
                    tools:listitem="@layout/item_holding" />
            </LinearLayout>

        </LinearLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## 25. `res/layout/item_holding.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="?attr/selectableItemBackground"
    android:clickable="true"
    android:focusable="true"
    android:orientation="vertical"
    android:paddingTop="13dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <TextView
            android:id="@+id/tvProductName"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:ellipsize="end"
            android:maxLines="1"
            android:textColor="@color/text_primary"
            android:textSize="14sp"
            android:textStyle="bold"
            tools:text="安享债券180天" />

        <TextView
            android:id="@+id/tvAmount"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="12dp"
            android:textColor="@color/text_primary"
            android:textSize="15sp"
            android:textStyle="bold"
            tools:text="125,000.00" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="7dp"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <TextView
            android:id="@+id/tvRisk"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_tag_low"
            android:paddingStart="7dp"
            android:paddingTop="2dp"
            android:paddingEnd="7dp"
            android:paddingBottom="2dp"
            android:textColor="@color/tag_low_text"
            android:textSize="10sp"
            tools:text="低风险" />

        <Space
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:layout_weight="1" />

        <TextView
            android:id="@+id/tvProfit"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textColor="@color/text_tertiary"
            android:textSize="11sp"
            tools:text="日收益 +45.80 · 收益率 +3.68%" />
    </LinearLayout>

    <View
        android:id="@+id/vDivider"
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:layout_marginTop="13dp"
        android:background="@color/divider" />

</LinearLayout>
```

---

## 26. `java/com/example/wealthdash/widget/LineChartView.kt`

```kotlin
package com.example.wealthdash.widget

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import com.example.wealthdash.R

/**
 * 近 7 日 / 近 1 日收益走势折线图。
 * 支持：渐变填充、虚线网格、数据点、入场从左到右的绘制动画。
 */
class LineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.4f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = ContextCompat.getColor(context, R.color.chart_line)
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
        color = ContextCompat.getColor(context, R.color.chart_grid)
        pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(5f)), 0f)
    }

    private val dotFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.chart_dot)
    }

    private val dotStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = ContextCompat.getColor(context, R.color.chart_line)
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = dp(10f)
        color = ContextCompat.getColor(context, R.color.chart_label)
        textAlign = Paint.Align.CENTER
    }

    private val linePath = Path()
    private val fillPath = Path()

    private var values: List<Float> = emptyList()
    private var labels: List<String> = emptyList()
    private var progress = 1f
    private var animator: ValueAnimator? = null

    fun setData(newValues: List<Float>, newLabels: List<String>, animate: Boolean = true) {
        values = newValues
        labels = newLabels
        animator?.cancel()
        if (animate && newValues.isNotEmpty()) {
            progress = 0f
            invalidate()
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 680L
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    progress = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            progress = 1f
            invalidate()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val n = values.size
        if (n < 2) return

        val left = paddingLeft + dp(6f)
        val right = width - paddingRight - dp(6f)
        val top = paddingTop + dp(8f)
        val bottom = height - paddingBottom - dp(20f)
        if (right - left <= 0f || bottom - top <= 0f) return

        var minValue = values.min()
        var maxValue = values.max()
        minValue = minOf(minValue, 0f)
        maxValue = maxOf(maxValue, 0f)
        if (maxValue - minValue < 0.0001f) {
            maxValue += 1f
            minValue -= 1f
        }
        val padding = (maxValue - minValue) * 0.18f
        minValue -= padding
        maxValue += padding

        val chartHeight = bottom - top
        val stepX = (right - left) / (n - 1).toFloat()

        fun xAt(index: Int): Float = left + stepX * index
        fun yAt(value: Float): Float =
            bottom - (value - minValue) / (maxValue - minValue) * chartHeight

        // ---- 网格 ----
        val gridLines = 3
        for (i in 0..gridLines) {
            val y = top + chartHeight * i / gridLines
            canvas.drawLine(left, y, right, y, gridPaint)
        }

        // ---- 构建路径 ----
        linePath.reset()
        fillPath.reset()
        for (i in 0 until n) {
            val x = xAt(i)
            val y = yAt(values[i])
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(xAt(n - 1), bottom)
        fillPath.lineTo(xAt(0), bottom)
        fillPath.close()

        fillPaint.shader = LinearGradient(
            0f,
            top,
            0f,
            bottom,
            ContextCompat.getColor(context, R.color.chart_fill_top),
            ContextCompat.getColor(context, R.color.chart_fill_bottom),
            Shader.TileMode.CLAMP
        )

        // ---- 裁剪绘制折线 + 渐变填充 ----
        val saveCount = canvas.save()
        canvas.clipRect(0f, 0f, width * progress, height.toFloat())
        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)
        canvas.restoreToCount(saveCount)

        // ---- 数据点 ----
        for (i in 0 until n) {
            val cx = xAt(i)
            if (cx > width * progress) break
            val isLast = i == n - 1
            val radius = if (isLast) dp(4.2f) else dp(2.6f)
            val cy = yAt(values[i])
            canvas.drawCircle(cx, cy, radius, dotFillPaint)
            canvas.drawCircle(cx, cy, radius, dotStrokePaint)
        }

        // ---- 底部标签 ----
        drawLabels(canvas, n) { index -> xAt(index) }
    }

    private fun drawLabels(canvas: Canvas, size: Int, xProvider: (Int) -> Float) {
        if (labels.size != size) return
        val indices: List<Int> = if (size <= 7) {
            (0 until size).toList()
        } else {
            val count = 5
            (0 until count).map { round(it * (size - 1) / (count - 1).toFloat()) }
        }.distinct()

        val textY = height - paddingBottom - dp(4f)
        indices.forEach { index ->
            val x = xProvider(index).coerceIn(paddingLeft + dp(12f), width - paddingRight - dp(12f))
            canvas.drawText(labels[index], x, textY, labelPaint)
        }
    }

    private fun round(value: Float): Int = kotlin.math.roundToInt(value)
}
```

---

## 27. `java/com/example/wealthdash/widget/DonutChartView.kt`

```kotlin
package com.example.wealthdash.widget

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

/**
 * 资产分布环形图。
 * 支持：分段间隙、圆角描边、从 12 点钟方向顺时针扫入的入场动画。
 */
class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Slice(val value: Float, val color: Int)

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(16f)
        strokeCap = Paint.Cap.BUTT
    }

    private val rectF = RectF()
    private var slices: List<Slice> = emptyList()
    private var progress = 1f
    private var animator: ValueAnimator? = null

    fun setData(newSlices: List<Slice>, animate: Boolean = true) {
        slices = newSlices
        animator?.cancel()
        if (animate && newSlices.isNotEmpty()) {
            progress = 0f
            invalidate()
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 760L
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    progress = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            progress = 1f
            invalidate()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (slices.isEmpty()) return

        val total = slices.sumOf { it.value.toDouble() }.toFloat()
        if (total <= 0f) return

        val size = minOf(width, height).toFloat()
        val stroke = ringPaint.strokeWidth
        val radius = size / 2f - stroke / 2f
        if (radius <= 0f) return

        val centerX = width / 2f
        val centerY = height / 2f
        rectF.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius)

        val gapAngle = 6f
        var startAngle = -90f
        var remaining = 360f * progress

        for (slice in slices) {
            if (remaining <= 0f) break
            val angle = 360f * slice.value / total
            val drawAngle = minOf(angle, remaining)
            if (drawAngle > gapAngle) {
                ringPaint.color = slice.color
                canvas.drawArc(rectF, startAngle + gapAngle / 2f, drawAngle - gapAngle, false, ringPaint)
            }
            startAngle += angle
            remaining -= angle
        }
    }
}
```

---

## 28. `java/com/example/wealthdash/HoldingAdapter.kt`

```kotlin
package com.example.wealthdash

import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wealthdash.databinding.ItemHoldingBinding
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** 风险等级 */
enum class RiskLevel { LOW, MID_LOW, MID, MID_HIGH }

/** 持仓产品数据模型 */
data class Holding(
    val name: String,
    val riskLabel: String,
    val riskLevel: RiskLevel,
    val amount: Double,
    val dayProfit: Double,
    val rate: Double
)

class HoldingAdapter(
    private val items: MutableList<Holding> = mutableListOf()
) : RecyclerView.Adapter<HoldingAdapter.HoldingViewHolder>() {

    private val moneyFormat = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.CHINA))
    private val signedFormat = DecimalFormat("+#,##0.00;-#,##0.00", DecimalFormatSymbols(Locale.CHINA))
    private val signedPctFormat =
        DecimalFormat("+#,##0.00'%';-#,##0.00'%'", DecimalFormatSymbols(Locale.CHINA))

    fun submit(list: List<Holding>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HoldingViewHolder {
        val binding = ItemHoldingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HoldingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HoldingViewHolder, position: Int) {
        holder.bind(items[position], position == items.size - 1)
    }

    override fun getItemCount(): Int = items.size

    inner class HoldingViewHolder(
        private val binding: ItemHoldingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Holding, isLast: Boolean) {
            val context = binding.root.context

            binding.tvProductName.text = item.name
            binding.tvAmount.text = moneyFormat.format(item.amount)

            binding.tvRisk.text = item.riskLabel
            val (bgRes, textColorRes) = when (item.riskLevel) {
                RiskLevel.LOW -> R.drawable.bg_tag_low to R.color.tag_low_text
                RiskLevel.MID_LOW -> R.drawable.bg_tag_mid_low to R.color.tag_mid_low_text
                RiskLevel.MID -> R.drawable.bg_tag_mid to R.color.tag_mid_text
                RiskLevel.MID_HIGH -> R.drawable.bg_tag_high to R.color.tag_high_text
            }
            binding.tvRisk.setBackgroundResource(bgRes)
            binding.tvRisk.setTextColor(ContextCompat.getColor(context, textColorRes))

            binding.tvProfit.text = buildProfitText(context, item)

            binding.vDivider.visibility = if (isLast) View.GONE else View.VISIBLE
        }

        private fun buildProfitText(context: android.content.Context, item: Holding): CharSequence {
            val dayStr = signedFormat.format(item.dayProfit)
            val rateStr = signedPctFormat.format(item.rate)

            val prefix = "日收益 "
            val middle = " · 收益率 "
            val full = prefix + dayStr + middle + rateStr

            val spannable = SpannableString(full)
            val dayStart = prefix.length
            val dayEnd = dayStart + dayStr.length
            val rateStart = dayEnd + middle.length
            val rateEnd = rateStart + rateStr.length

            val dayColor = ContextCompat.getColor(
                context,
                if (item.dayProfit >= 0) R.color.up_red else R.color.down_green
            )
            val rateColor = ContextCompat.getColor(
                context,
                if (item.rate >= 0) R.color.up_red else R.color.down_green
            )

            spannable.setSpan(
                ForegroundColorSpan(dayColor),
                dayStart, dayEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            spannable.setSpan(
                ForegroundColorSpan(rateColor),
                rateStart, rateEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            return spannable
        }
    }
}
```

---

## 29. `java/com/example/wealthdash/MainActivity.kt`

```kotlin
package com.example.wealthdash

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wealthdash.databinding.ActivityMainBinding
import com.example.wealthdash.widget.DonutChartView
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private enum class Period { WEEK, MONTH }
    private enum class SortMode { PROFIT, AMOUNT }

    private lateinit var binding: ActivityMainBinding
    private lateinit var holdingAdapter: HoldingAdapter

    private var amountVisible = true
    private var currentPeriod = Period.WEEK
    private var currentSort = SortMode.PROFIT

    // ==================== Mock 数据 ====================
    private val allHoldings: List<Holding> = listOf(
        Holding(
            name = "稳盈货币A",
            riskLabel = "低风险",
            riskLevel = RiskLevel.LOW,
            amount = 105_000.00,
            dayProfit = 12.36,
            rate = 2.14
        ),
        Holding(
            name = "安享债券180天",
            riskLabel = "中低风险",
            riskLevel = RiskLevel.MID_LOW,
            amount = 125_000.00,
            dayProfit = 45.80,
            rate = 3.68
        ),
        Holding(
            name = "沪深300指数增强",
            riskLabel = "中风险",
            riskLevel = RiskLevel.MID,
            amount = 68_000.00,
            dayProfit = 96.42,
            rate = 8.45
        ),
        Holding(
            name = "全球科技精选(QDII)",
            riskLabel = "中高风险",
            riskLevel = RiskLevel.MID_HIGH,
            amount = 30_560.42,
            dayProfit = -28.65,
            rate = -3.26
        )
    )

    private val weekProfits: List<Float> =
        listOf(128.40f, -42.30f, 186.20f, 95.60f, -33.10f, 214.50f, 186.35f)
    private val weekLabels: List<String> =
        listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

    private val monthProfits: List<Float> = listOf(
        -12.4f, 45.2f, 88.6f, -23.5f, 132.8f, 76.4f, -18.9f, 96.2f, 154.7f, 62.3f,
        28.5f, -35.8f, 178.4f, 92.6f, 45.1f, 118.9f, -42.6f, 205.3f, 88.7f, 34.2f,
        156.8f, -28.4f, 132.5f, 76.9f, 98.4f, -15.7f, 186.3f, 124.8f, 62.4f, 186.35f
    )
    private val monthLabels: List<String> = (1..30).map { "${it}日" }

    // ==================== 格式化工具 ====================
    private val moneyFormat = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.CHINA))
    private val signedFormat = DecimalFormat("+#,##0.00;-#,##0.00", DecimalFormatSymbols(Locale.CHINA))
    private val signedPctFormat =
        DecimalFormat("+#,##0.00'%';-#,##0.00'%'", DecimalFormatSymbols(Locale.CHINA))

    // ==================== 派生数据 ====================
    private val totalAssets: Double = allHoldings.sumOf { it.amount }
    private val yesterdayProfit: Double = allHoldings.sumOf { it.dayProfit }
    private val cumulativeRate: Double = 8.62

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()

        renderAssetCard()
        renderDistribution()
        switchPeriod(Period.WEEK)
        switchSort(SortMode.PROFIT)
    }

    // ==================== 初始化 ====================

    private fun setupRecyclerView() {
        holdingAdapter = HoldingAdapter()
        binding.rvHoldings.layoutManager = LinearLayoutManager(this)
        binding.rvHoldings.isNestedScrollingEnabled = false
        binding.rvHoldings.adapter = holdingAdapter
    }

    private fun setupListeners() {
        binding.ivEye.setOnClickListener {
            amountVisible = !amountVisible
            renderAssetCard()
        }

        binding.tabWeek.setOnClickListener { switchPeriod(Period.WEEK) }
        binding.tabMonth.setOnClickListener { switchPeriod(Period.MONTH) }

        binding.sortByProfit.setOnClickListener { switchSort(SortMode.PROFIT) }
        binding.sortByAmount.setOnClickListener { switchSort(SortMode.AMOUNT) }

        binding.actionTransferIn.setOnClickListener { showToast("转入") }
        binding.actionTransferOut.setOnClickListener { showToast("转出") }
        binding.actionPlan.setOnClickListener { showToast("定投计划") }
        binding.actionBill.setOnClickListener { showToast("收益账单") }
    }

    // ==================== 总资产卡片 ====================

    private fun renderAssetCard() = with(binding) {
        val context = this@MainActivity
        val upColor = ContextCompat.getColor(context, R.color.up_red_on_dark)
        val downColor = ContextCompat.getColor(context, R.color.down_green_on_dark)
        val maskedColor = ContextCompat.getColor(context, R.color.asset_text_muted)

        if (amountVisible) {
            tvTotalAmount.text = moneyFormat.format(totalAssets)
            tvYesterdayProfit.text = signedFormat.format(yesterdayProfit)
            tvTotalRate.text = signedPctFormat.format(cumulativeRate)

            tvYesterdayProfit.setTextColor(if (yesterdayProfit >= 0) upColor else downColor)
            tvTotalRate.setTextColor(if (cumulativeRate >= 0) upColor else downColor)

            ivEye.setImageResource(R.drawable.ic_eye_open)
        } else {
            tvTotalAmount.text = "••••••"
            tvYesterdayProfit.text = "••••"
            tvTotalRate.text = "••••"

            tvYesterdayProfit.setTextColor(maskedColor)
            tvTotalRate.setTextColor(maskedColor)

            ivEye.setImageResource(R.drawable.ic_eye_closed)
        }
    }

    // ==================== 资产分布环 ====================

    private fun renderDistribution() {
        val cash = allHoldings.filter { it.riskLevel == RiskLevel.LOW }.sumOf { it.amount }
        val fixed = allHoldings.filter { it.riskLevel == RiskLevel.MID_LOW }.sumOf { it.amount }
        val equity = allHoldings
            .filter { it.riskLevel == RiskLevel.MID || it.riskLevel == RiskLevel.MID_HIGH }
            .sumOf { it.amount }

        val total = cash + fixed + equity
        if (total <= 0.0) return

        binding.donutChart.setData(
            listOf(
                DonutChartView.Slice(
                    cash.toFloat(),
                    ContextCompat.getColor(this, R.color.donut_cash)
                ),
                DonutChartView.Slice(
                    fixed.toFloat(),
                    ContextCompat.getColor(this, R.color.donut_fixed)
                ),
                DonutChartView.Slice(
                    equity.toFloat(),
                    ContextCompat.getColor(this, R.color.donut_equity)
                )
            )
        )

        binding.tvCashPct.text = formatPercent(cash / total * 100)
        binding.tvFixedPct.text = formatPercent(fixed / total * 100)
        binding.tvEquityPct.text = formatPercent(equity / total * 100)
    }

    // ==================== 走势周期切换 ====================

    private fun switchPeriod(period: Period) {
        currentPeriod = period

        applyTabStyle(binding.tabWeek, period == Period.WEEK)
        applyTabStyle(binding.tabMonth, period == Period.MONTH)

        val values = if (period == Period.WEEK) weekProfits else monthProfits
        val labels = if (period == Period.WEEK) weekLabels else monthLabels

        binding.lineChart.setData(values, labels)

        val sum = values.sum().toDouble()
        val rangeText = if (period == Period.WEEK) "近7日" else "近1月"
        binding.tvChartSummary.text =
            "$rangeText 累计收益 ${signedFormat.format(sum)} 元"
    }

    // ==================== 持仓排序切换 ====================

    private fun switchSort(mode: SortMode) {
        currentSort = mode

        applyTabStyle(binding.sortByProfit, mode == SortMode.PROFIT)
        applyTabStyle(binding.sortByAmount, mode == SortMode.AMOUNT)

        val sorted = when (mode) {
            SortMode.PROFIT -> allHoldings.sortedByDescending { it.dayProfit }
            SortMode.AMOUNT -> allHoldings.sortedByDescending { it.amount }
        }
        holdingAdapter.submit(sorted)
    }

    // ==================== 通用工具 ====================

    private fun applyTabStyle(tab: TextView, active: Boolean) {
        if (active) {
            tab.setBackgroundResource(R.drawable.bg_tab_active)
            tab.setTextColor(ContextCompat.getColor(this, R.color.white))
        } else {
            tab.background = null
            tab.setTextColor(ContextCompat.getColor(this, R.color.tab_inactive_text))
        }
    }

    private fun formatPercent(value: Double): String =
        String.format(Locale.CHINA, "%.1f%%", value)

    private fun showToast(action: String) {
        Toast.makeText(this, "$action 功能演示", Toast.LENGTH_SHORT).show()
    }
}
```

---

## 30. `app/src/main/AndroidManifest.xml`（确认 Activity 已注册）

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.example.wealthdash">

    <application
        android:allowBackup="true"
        android:label="资产台账"
        android:supportsRtl="true"
        android:theme="@style/Theme.MaterialComponents.Light.NoActionBar">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

---

### 交互与视觉要点复盘

1. **脱敏联动**：点击眼睛图标时，总资产、昨日收益、累计收益率同时变为 `••••` 并降为中性灰，图标同步在 `ic_eye_open` / `ic_eye_closed` 之间切换，避免「只藏一半」的割裂感。
2. **图表动画**：`LineChartView` 用 `clipRect` 从左到右「绘制」折线并带渐变填充；`DonutChartView` 用 `drawArc` 从 12 点钟方向顺时针扫入，切 Tab 与首次加载都有动效反馈。
3. **排序稳定性**：`switchSort` 基于不可变的 `allHoldings` 派生新列表交给 Adapter，来回切换不会污染原始数据。
4. **圆角与留白规范**：大卡 26dp、内容卡 20dp、快捷图标 14dp、标签 5dp、Tab 12dp/9dp 嵌套圆角，配合 16dp 页面边距 / 12dp 卡间距形成统一节奏。
5. **数字对齐**：所有金额统一使用 `DecimalFormat` + `Locale.CHINA`，千分位与正负号前缀保持一致，涨跌语义色通过 `SpannableString` 精确染色到数值片段。