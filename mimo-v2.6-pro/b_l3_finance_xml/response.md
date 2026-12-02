## 设計思路

整體採用「冷靜的深藍灰基底 + 漸層主色（青藍 → 藍紫）」的理財風格配色，以大留白與統一的 20dp 圓角卡片建立層級，讓資產卡片成為視覺焦點。總資產卡片用漸層底 + 白字強化「核心數據」，漲跌用語義色（紅漲綠跌，符合中文理財習慣），並以眼睛圖標即時切換脫敏狀態。走勢圖與環形比例圖皆以自訂 View 繪製（Canvas + 漸層填充 + 手繪圓弧），比套件更輕量且可控。下方快捷入口、持倉列表透過自訂 drawable（圓角背景、風險標籤底色、排序 chip）與 RecyclerView + DiffUtil 保證交互流暢；數據與視圖通過 ViewBinding 雙向綁定，切換 Tab / 排序 / 脫敏時全局聯動刷新。

## 1. res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 背景 -->
    <color name="bg_page">#FFF4F6FA</color>
    <color name="bg_card">#FFFFFFFF</color>
    <color name="bg_card_gray">#FFF7F8FC</color>

    <!-- 主色 -->
    <color name="brand_start">#FF4E6BFF</color>
    <color name="brand_mid">#FF5B8DEF</color>
    <color name="brand_end">#FF48C6EF</color>
    <color name="brand_primary">#FF4E6BFF</color>

    <!-- 語義色 -->
    <color name="rise">#FFE5484D</color>
    <color name="fall">#FF12B76A</color>
    <color name="rise_bg">#FFFDECEC</color>
    <color name="fall_bg">#FFE9F9F1</color>

    <!-- 文字 -->
    <color name="text_primary">#FF1B2559</color>
    <color name="text_secondary">#FF6E7899</color>
    <color name="text_tertiary">#FFA0A8BF</color>
    <color name="text_on_brand">#FFFFFFFF</color>

    <!-- 環形圖配色 -->
    <color name="donut_cash">#FF4E6BFF</color>
    <color name="donut_fixed">#FF22C1DC</color>
    <color name="donut_equity">#FFFFB020</color>

    <!-- 其他 -->
    <color name="divider">#FFECEFF5</color>
    <color name="track_line">#FFEAEEF7</color>
    <color name="shadow">#14000826</color>
</resources>
```

## 2. res/values/dimens.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <dimen name="page_padding">16dp</dimen>
    <dimen name="card_radius">20dp</dimen>
    <dimen name="small_radius">12dp</dimen>
    <dimen name="space_xs">4dp</dimen>
    <dimen name="space_sm">8dp</dimen>
    <dimen name="space_md">12dp</dimen>
    <dimen name="space_lg">16dp</dimen>
    <dimen name="space_xl">24dp</dimen>
    <dimen name="text_display">34sp</dimen>
    <dimen name="text_title">18sp</dimen>
    <dimen name="text_body">14sp</dimen>
    <dimen name="text_caption">12sp</dimen>
</resources>
```

## 3. res/drawable/bg_asset_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:startColor="#FF4A57E8"
        android:centerColor="#FF5568F0"
        android:endColor="#FF3EC3E8"
        android:type="linear" />
    <corners android:radius="24dp" />
</shape>
```

## 4. res/drawable/bg_asset_card_highlight.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#22FFFFFF" />
    <corners android:radius="14dp" />
</shape>
```

## 5. res/drawable/bg_quick_action.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="#FFF2F5FF" />
</shape>
```

## 6. res/drawable/bg_tab_selected.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="#FF4E6BFF"
        android:endColor="#FF5B8DEF" />
    <corners android:radius="18dp" />
</shape>
```

## 7. res/drawable/bg_tab_unselected.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFF0F2F8" />
    <corners android:radius="18dp" />
</shape>
```

## 8. res/drawable/bg_risk_low.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFE7F7F0" />
    <corners android:radius="6dp" />
</shape>
```

## 9. res/drawable/bg_risk_mid.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFFFF4E2" />
    <corners android:radius="6dp" />
</shape>
```

## 10. res/drawable/bg_risk_high.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFFDE5E6" />
    <corners android:radius="6dp" />
</shape>
```

## 11. res/drawable/ic_eye.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,5C6.5,5 2.4,8.4 1,12c1.4,3.6 5.5,7 11,7s9.6,-3.4 11,-7c-1.4,-3.6 -5.5,-7 -11,-7zM12,17c-2.8,0 -5,-2.2 -5,-5s2.2,-5 5,-5 5,2.2 5,5 -2.2,5 -5,5zM12,9c-1.7,0 -3,1.3 -3,3s1.3,3 3,3 3,-1.3 3,-3 -1.3,-3 -3,-3z" />
</vector>
```

## 12. res/drawable/ic_eye_off.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M2,5.3L3.3,4 20,20.7 18.7,22l-3,-3c-1.2,0.6 -2.5,1 -3.7,1 -5.5,0 -9.6,-3.4 -11,-7 0.6,-1.5 1.6,-2.9 2.8,-4.1L2,5.3zM12,7c0.3,0 0.6,0 0.9,0.1L9.1,9.9C9,10.6 9,11.3 9,12c0,2.8 2.2,5 5,5 0.7,0 1.4,-0.1 2,-0.2l2.2,2.2C16.8,19.2 14.6,19 12,19 6.5,19 2.4,15.6 1,12c0.6,-1.5 1.7,-2.9 3,-4.1 2,-1.7 4.3,-2.8 6.6,-3L12,7zM12,5c5.5,0 9.6,3.4 11,7 -0.4,1 -1.1,2.1 -1.9,3.1l-1.5,-1.5c0.6,-0.9 1.1,-1.8 1.4,-2.6 -1.4,-3.6 -5.5,-7 -11,-7 -0.7,0 -1.4,0.1 -2,0.2L8.3,2.5C9.5,2.2 10.7,2 12,2z" />
</vector>
```

## 13. res/drawable/ic_transfer_in.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FF4E6BFF"
        android:pathData="M12,3L12,15M12,15L7,10M12,15L17,10M5,20L19,20" />
    <path
        android:strokeColor="#FF4E6BFF"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="#00000000"
        android:pathData="M12,3L12,15M12,15L7,10M12,15L17,10M5,20L19,20" />
</vector>
```

## 14. res/drawable/ic_transfer_out.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:strokeColor="#FF22B7D9"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="#00000000"
        android:pathData="M12,15L12,3M12,3L7,8M12,3L17,8M5,20L19,20" />
</vector>
```

## 15. res/drawable/ic_plan.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:strokeColor="#FF8B5CF6"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="#00000000"
        android:pathData="M7,3L7,5M17,3L17,5M4,8L20,8M5,5L19,5C19.6,5 20,5.4 20,6L20,19C20,19.6 19.6,20 19,20L5,20C4.4,20 4,19.6 4,19L4,6C4,5.4 4.4,5 5,5ZM12,12L12,16L15,14.5" />
</vector>
```

## 16. res/drawable/ic_bill.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:strokeColor="#FFF5A623"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="#00000000"
        android:pathData="M6,3L18,3L18,21L16,19L14,21L12,19L10,21L8,19L6,21Z M6,3L6,21M9,8L15,8M9,12L15,12M9,16L13,16" />
</vector>
```

## 17. res/drawable/bg_sort_chip_selected.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FF4E6BFF" />
    <corners android:radius="16dp" />
</shape>
```

## 18. res/drawable/bg_sort_chip_unselected.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <stroke android:width="1dp" android:color="#FFE0E5F0" />
    <solid android:color="#FFFFFFFF" />
    <corners android:radius="16dp" />
</shape>
```

## 19. res/values/themes.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.AssetDashboard" parent="Theme.MaterialComponents.DayNight.NoActionBar">
        <item name="android:statusBarColor">@color/bg_page</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:windowBackground">@color/bg_page</item>
    </style>
</resources>
```

## 20. res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    android:fillViewport="true"
    tools:context=".MainActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingBottom="24dp">

        <!-- 頂部標題 -->
        <RelativeLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingStart="20dp"
            android:paddingEnd="20dp"
            android:paddingTop="16dp"
            android:paddingBottom="8dp">

            <TextView
                android:id="@+id/tvTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_alignParentStart="true"
                android:layout_centerVertical="true"
                android:text="我的資產"
                android:textColor="@color/text_primary"
                android:textSize="22sp"
                android:textStyle="bold"
                tools:text="我的資產" />

            <TextView
                android:id="@+id/tvSubtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_below="@id/tvTitle"
                android:layout_alignParentStart="true"
                android:layout_marginTop="2dp"
                android:text="穩健理財，日日見漲"
                android:textColor="@color/text_secondary"
                android:textSize="13sp"
                tools:text="穩健理財，日日見漲" />
        </RelativeLayout>

        <!-- 核心資產卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardAsset"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginEnd="16dp"
            android:layout_marginTop="8dp"
            android:background="@drawable/bg_asset_card"
            android:padding="22dp">

            <TextView
                android:id="@+id/tvAssetLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="總資產 (元)"
                android:textColor="#DDFFFFFF"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                tools:text="總資產 (元)" />

            <ImageView
                android:id="@+id/ivEye"
                android:layout_width="22dp"
                android:layout_height="22dp"
                android:layout_marginStart="8dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="切換顯示"
                android:src="@drawable/ic_eye"
                app:layout_constraintBottom_toBottomOf="@id/tvAssetLabel"
                app:layout_constraintStart_toEndOf="@id/tvAssetLabel"
                app:layout_constraintTop_toTopOf="@id/tvAssetLabel" />

            <TextView
                android:id="@+id/tvAssetValue"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:textColor="@color/text_on_brand"
                android:textSize="34sp"
                android:textStyle="bold"
                android:fontFamily="sans-serif-medium"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvAssetLabel"
                tools:text="1,286,540.32" />

            <LinearLayout
                android:id="@+id/rowMetrics"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_asset_card_highlight"
                android:orientation="horizontal"
                android:paddingTop="12dp"
                android:paddingBottom="12dp"
                android:paddingStart="12dp"
                android:paddingEnd="12dp"
                app:layout_constraintTop_toBottomOf="@id/tvAssetValue">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="昨日收益"
                        android:textColor="#CCFFFFFF"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvYesterdayProfit"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:textColor="@color/text_on_brand"
                        android:textSize="18sp"
                        android:textStyle="bold"
                        tools:text="+2,345.67" />
                </LinearLayout>

                <View
                    android:layout_width="1dp"
                    android:layout_height="match_parent"
                    android:background="#33FFFFFF" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="12dp"
                    android:orientation="vertical">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="累計收益率"
                        android:textColor="#CCFFFFFF"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvTotalRate"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:textColor="@color/text_on_brand"
                        android:textSize="18sp"
                        android:textStyle="bold"
                        tools:text="+18.65%" />
                </LinearLayout>
            </LinearLayout>

            <TextView
                android:id="@+id/tvUpdateTip"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:text="數據更新於 2024-06-18 15:00"
                android:textColor="#AAFFFFFF"
                android:textSize="11sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rowMetrics"
                tools:text="數據更新於 2024-06-18 15:00" />
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 快捷入口 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:background="@color/bg_card"
            android:paddingTop="16dp"
            android:paddingBottom="16dp"
            android:layout_marginStart="16dp"
            android:layout_marginEnd="16dp">

            <LinearLayout
                android:id="@+id/quickIn"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:gravity="center"
                android:orientation="vertical"
                app:layout_constraintEnd_toStartOf="@id/quickOut"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                app:layout_constraintHorizontal_chainStyle="spread">

                <ImageView
                    android:layout_width="46dp"
                    android:layout_height="46dp"
                    android:background="@drawable/bg_quick_action"
                    android:contentDescription="轉入"
                    android:padding="11dp"
                    android:src="@drawable/ic_transfer_in" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:text="轉入"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/quickOut"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:gravity="center"
                android:orientation="vertical"
                app:layout_constraintEnd_toStartOf="@id/quickPlan"
                app:layout_constraintStart_toEndOf="@id/quickIn"
                app:layout_constraintTop_toTopOf="@id/quickIn">

                <ImageView
                    android:layout_width="46dp"
                    android:layout_height="46dp"
                    android:background="@drawable/bg_quick_action"
                    android:contentDescription="轉出"
                    android:padding="11dp"
                    android:src="@drawable/ic_transfer_out" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:text="轉出"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/quickPlan"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:gravity="center"
                android:orientation="vertical"
                app:layout_constraintEnd_toStartOf="@id/quickBill"
                app:layout_constraintStart_toEndOf="@id/quickOut"
                app:layout_constraintTop_toTopOf="@id/quickIn">

                <ImageView
                    android:layout_width="46dp"
                    android:layout_height="46dp"
                    android:background="@drawable/bg_quick_action"
                    android:contentDescription="定投計劃"
                    android:padding="11dp"
                    android:src="@drawable/ic_plan" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:text="定投計劃"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/quickBill"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:gravity="center"
                android:orientation="vertical"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/quickPlan"
                app:layout_constraintTop_toTopOf="@id/quickIn">

                <ImageView
                    android:layout_width="46dp"
                    android:layout_height="46dp"
                    android:background="@drawable/bg_quick_action"
                    android:contentDescription="收益賬單"
                    android:padding="11dp"
                    android:src="@drawable/ic_bill" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:text="收益賬單"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp" />
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 走勢圖卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginEnd="16dp"
            android:layout_marginTop="16dp"
            android:background="@color/bg_card"
            android:orientation="vertical"
            android:padding="18dp">

            <RelativeLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content">

                <TextView
                    android:id="@+id/tvTrendTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_centerVertical="true"
                    android:text="收益走勢"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:id="@+id/tabsTrend"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_alignParentEnd="true"
                    android:layout_centerVertical="true"
                    android:background="@drawable/bg_tab_unselected"
                    android:orientation="horizontal"
                    android:padding="3dp">

                    <TextView
                        android:id="@+id/tab7d"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_tab_selected"
                        android:paddingStart="14dp"
                        android:paddingEnd="14dp"
                        android:paddingTop="6dp"
                        android:paddingBottom="6dp"
                        android:text="近7日"
                        android:textColor="@color/text_on_brand"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tab1m"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:paddingStart="14dp"
                        android:paddingEnd="14dp"
                        android:paddingTop="6dp"
                        android:paddingBottom="6dp"
                        android:text="近1月"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>
            </RelativeLayout>

            <TextView
                android:id="@+id/tvTrendSummary"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:text="期間累計收益 +3,421.88"
                android:textColor="@color/rise"
                android:textSize="13sp"
                android:textStyle="bold"
                tools:text="期間累計收益 +3,421.88" />

            <com.example.assetdashboard.TrendLineView
                android:id="@+id/trendView"
                android:layout_width="match_parent"
                android:layout_height="180dp"
                android:layout_marginTop="12dp" />
        </LinearLayout>

        <!-- 資產分佈卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginEnd="16dp"
            android:layout_marginTop="16dp"
            android:background="@color/bg_card"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:padding="18dp">

            <com.example.assetdashboard.DonutChartView
                android:id="@+id/donutView"
                android:layout_width="140dp"
                android:layout_height="140dp" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="資產分佈"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <View
                        android:layout_width="10dp"
                        android:layout_height="10dp"
                        android:background="@drawable/bg_risk_mid" />

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:layout_weight="1"
                        android:text="現金貨基"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvCashPct"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="32%"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold" />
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
                        android:background="@drawable/bg_risk_low" />

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:layout_weight="1"
                        android:text="固定收益"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvFixedPct"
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
                    android:layout_marginTop="10dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <View
                        android:layout_width="10dp"
                        android:layout_height="10dp"
                        android:background="@drawable/bg_risk_high" />

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:layout_weight="1"
                        android:text="權益類"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvEquityPct"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="23%"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>

        <!-- 持倉列表 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginEnd="16dp"
            android:layout_marginTop="16dp"
            android:background="@color/bg_card"
            android:orientation="vertical"
            android:paddingTop="18dp"
            android:paddingBottom="8dp">

            <RelativeLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:paddingStart="18dp"
                android:paddingEnd="18dp">

                <TextView
                    android:id="@+id/tvHoldingsTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_centerVertical="true"
                    android:text="持倉產品"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_alignParentEnd="true"
                    android:layout_centerVertical="true"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/chipSortByReturn"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_sort_chip_selected