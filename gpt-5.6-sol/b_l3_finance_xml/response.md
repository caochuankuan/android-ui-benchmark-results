设计采用偏专业金融工具的视觉语言，以深墨蓝作为资产主卡背景，搭配高辨识度的蓝色主色和符合国内金融习惯的红涨绿跌语义。页面使用纵向仪表盘结构，优先展示总资产与收益信息，其后依次安排趋势图、资产分布、快捷操作和持仓列表，保证信息层级清晰且便于高频浏览。折线图和环形图均通过自定义 `View` 使用 Canvas 绘制，并支持 7 日与 1 月数据切换。持仓区域使用 ViewBinding 动态填充 Mock 数据，可按持有金额或日收益排序，并联动更新汇总资产和收益信息。

以下代码默认包名为 `com.example.assetdashboard`，项目需要启用 ViewBinding，并已包含 AndroidX ConstraintLayout。

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#F4F6F8</color>
    <color name="surface">#FFFFFFFF</color>
    <color name="surface_subtle">#F8FAFC</color>

    <color name="asset_card_start">#14243A</color>
    <color name="asset_card_end">#203C5E</color>
    <color name="asset_card_border">#345274</color>

    <color name="primary">#2878F0</color>
    <color name="primary_dark">#145EC3</color>
    <color name="primary_soft">#EAF2FF</color>
    <color name="primary_line">#BFD5F6</color>

    <color name="text_primary">#17202C</color>
    <color name="text_secondary">#66717F</color>
    <color name="text_tertiary">#98A1AD</color>
    <color name="text_on_dark">#FFFFFFFF</color>
    <color name="text_on_dark_secondary">#BFCBDA</color>

    <color name="positive">#E5484D</color>
    <color name="positive_soft">#FFF0F0</color>
    <color name="negative">#169B62</color>
    <color name="negative_soft">#EAF8F1</color>

    <color name="cash">#2878F0</color>
    <color name="fixed_income">#19A974</color>
    <color name="equity">#F3A633</color>
    <color name="chart_grid">#E8ECF1</color>

    <color name="risk_low_text">#16885A</color>
    <color name="risk_low_background">#EAF8F1</color>
    <color name="risk_medium_text">#AD6C05</color>
    <color name="risk_medium_background">#FFF5DD</color>
    <color name="risk_high_text">#C13C42</color>
    <color name="risk_high_background">#FFF0F0</color>

    <color name="divider">#E9EDF2</color>
    <color name="transparent">#00000000</color>
    <color name="pressed_overlay">#14000000</color>

    <color name="quick_blue">#EAF2FF</color>
    <color name="quick_green">#EAF8F1</color>
    <color name="quick_orange">#FFF4E0</color>
    <color name="quick_purple">#F2EDFF</color>
    <color name="quick_purple_icon">#7755CC</color>
</resources>
```

### `res/drawable/bg_asset_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <gradient
        android:angle="0"
        android:endColor="@color/asset_card_end"
        android:startColor="@color/asset_card_start" />

    <corners android:radius="16dp" />

    <stroke
        android:width="1dp"
        android:color="@color/asset_card_border" />
</shape>
```

### `res/drawable/bg_card_white.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/surface" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_tab_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/primary" />
    <corners android:radius="6dp" />
</shape>
```

### `res/drawable/bg_tab_unselected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/surface_subtle" />
    <corners android:radius="6dp" />
</shape>
```

### `res/drawable/bg_sort_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/primary_soft" />
            <corners android:radius="6dp" />
            <stroke
                android:width="1dp"
                android:color="@color/primary_line" />
        </shape>
    </item>

    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface" />
            <corners android:radius="6dp" />
            <stroke
                android:width="1dp"
                android:color="@color/divider" />
        </shape>
    </item>
</selector>
```

### `res/drawable/bg_risk_low.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/risk_low_background" />
    <corners android:radius="4dp" />
</shape>
```

### `res/drawable/bg_risk_medium.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/risk_medium_background" />
    <corners android:radius="4dp" />
</shape>
```

### `res/drawable/bg_risk_high.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/risk_high_background" />
    <corners android:radius="4dp" />
</shape>
```

### `res/drawable/bg_quick_blue.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/quick_blue" />
</shape>
```

### `res/drawable/bg_quick_green.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/quick_green" />
</shape>
```

### `res/drawable/bg_quick_orange.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/quick_orange" />
</shape>
```

### `res/drawable/bg_quick_purple.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/quick_purple" />
</shape>
```

### `res/drawable/bg_chart_tooltip.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">

    <solid android:color="@color/asset_card_start" />
    <corners android:radius="5dp" />
    <padding
        android:bottom="5dp"
        android:left="8dp"
        android:right="8dp"
        android:top="5dp" />
</shape>
```

### `res/drawable/ic_eye_visible.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M2,12s3.5,-6 10,-6 10,6 10,6 -3.5,6 -10,6S2,12 2,12z"
        android:strokeColor="@color/text_on_dark_secondary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M15,12a3,3 0,1 1,-6 0a3,3 0,1 1,6 0"
        android:strokeColor="@color/text_on_dark_secondary"
        android:strokeWidth="1.8" />
</vector>
```

### `res/drawable/ic_eye_hidden.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M3,3l18,18M10.6,6.2C11.1,6.1 11.5,6 12,6c6.5,0 10,6 10,6 -0.8,1.4 -1.9,2.7 -3.2,3.7M14.1,14.1A3,3 0,0 1,9.9 9.9M6.3,6.3C3.6,8 2,12 2,12s3.5,6 10,6c1.2,0 2.3,-0.2 3.3,-0.6"
        android:strokeColor="@color/text_on_dark_secondary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
</vector>
```

### `res/drawable/ic_transfer_in.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M12,3v13M7,11l5,5 5,-5M5,21h14"
        android:strokeColor="@color/primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

### `res/drawable/ic_transfer_out.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M12,21V8M7,13l5,-5 5,5M5,3h14"
        android:strokeColor="@color/negative"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

### `res/drawable/ic_plan.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M6,3v3M18,3v3M4,9h16M5,5h14a1,1 0,0 1,1 1v14a1,1 0,0 1,-1 1H5a1,1 0,0 1,-1 -1V6a1,1 0,0 1,1 -1zM8,13h3v3H8z"
        android:strokeColor="@color/equity"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
</vector>
```

### `res/drawable/ic_bill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M6,3h12a1,1 0,0 1,1 1v17l-3,-2 -4,2 -4,-2 -3,2V4a1,1 0,0 1,1 -1zM8,8h8M8,12h8M8,16h5"
        android:strokeColor="@color/quick_purple_icon"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
</vector>
```

### `res/drawable/ic_sort.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M8,6h12M8,12h8M8,18h4M4,4v16M1,17l3,3 3,-3"
        android:strokeColor="@color/text_secondary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
</vector>
```

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_background"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/dashboardScrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="16dp"
            android:paddingTop="18dp"
            android:paddingEnd="16dp"
            android:paddingBottom="32dp">

            <TextView
                android:id="@+id/tvPageTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="sans-serif-medium"
                android:text="我的资产"
                android:textColor="@color/text_primary"
                android:textSize="24sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/tvUpdateTime"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="数据更新至今日 15:30"
                android:textColor="@color/text_tertiary"
                android:textSize="12sp" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/assetCard"
                android:layout_width="match_parent"
                android:layout_height="210dp"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_asset_card"
                android:elevation="2dp"
                android:padding="20dp">

                <TextView
                    android:id="@+id/tvTotalAssetLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="总资产（元）"
                    android:textColor="@color/text_on_dark_secondary"
                    android:textSize="13sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <ImageButton
                    android:id="@+id/btnToggleVisibility"
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:layout_marginStart="4dp"
                    android:background="?attr/selectableItemBackgroundBorderless"
                    android:contentDescription="隐藏总资产"
                    android:padding="6dp"
                    android:src="@drawable/ic_eye_visible"
                    app:layout_constraintBottom_toBottomOf="@id/tvTotalAssetLabel"
                    app:layout_constraintStart_toEndOf="@id/tvTotalAssetLabel"
                    app:layout_constraintTop_toTopOf="@id/tvTotalAssetLabel" />

                <TextView
                    android:id="@+id/tvTotalAsset"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:fontFamily="sans-serif-medium"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:textColor="@color/text_on_dark"
                    android:textSize="32sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvTotalAssetLabel"
                    tools:text="¥ 586,320.48" />

                <View
                    android:id="@+id/cardDivider"
                    android:layout_width="0dp"
                    android:layout_height="1dp"
                    android:layout_marginTop="20dp"
                    android:background="#2EFFFFFF"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvTotalAsset" />

                <TextView
                    android:id="@+id/tvYesterdayLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="17dp"
                    android:text="昨日收益"
                    android:textColor="@color/text_on_dark_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/cardDivider" />

                <TextView
                    android:id="@+id/tvYesterdayProfit"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:fontFamily="sans-serif-medium"
                    android:textColor="@color/positive"
                    android:textSize="18sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvYesterdayLabel"
                    tools:text="+386.24" />

                <View
                    android:id="@+id/verticalDivider"
                    android:layout_width="1dp"
                    android:layout_height="50dp"
                    android:background="#2EFFFFFF"
                    app:layout_constraintBottom_toBottomOf="@id/tvYesterdayProfit"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tvYesterdayLabel" />

                <TextView
                    android:id="@+id/tvAccumulatedLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="累计收益率"
                    android:textColor="@color/text_on_dark_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toEndOf="@id/verticalDivider"
                    app:layout_constraintTop_toTopOf="@id/tvYesterdayLabel" />

                <TextView
                    android:id="@+id/tvAccumulatedRate"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:fontFamily="sans-serif-medium"
                    android:textColor="@color/positive"
                    android:textSize="18sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="@id/tvAccumulatedLabel"
                    app:layout_constraintTop_toBottomOf="@id/tvAccumulatedLabel"
                    tools:text="+8.62%" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <LinearLayout
                android:id="@+id/quickActions"
                android:layout_width="match_parent"
                android:layout_height="104dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card_white"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="8dp"
                android:paddingEnd="8dp">

                <LinearLayout
                    android:id="@+id/actionTransferIn"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="?attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_quick_blue"
                        android:contentDescription="转入"
                        android:padding="10dp"
                        android:src="@drawable/ic_transfer_in" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="转入"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionTransferOut"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="?attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_quick_green"
                        android:contentDescription="转出"
                        android:padding="10dp"
                        android:src="@drawable/ic_transfer_out" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="转出"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionPlan"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="?attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_quick_orange"
                        android:contentDescription="定投计划"
                        android:padding="10dp"
                        android:src="@drawable/ic_plan" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="定投计划"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/actionBill"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="?attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical">

                    <ImageView
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:background="@drawable/bg_quick_purple"
                        android:contentDescription="收益账单"
                        android:padding="10dp"
                        android:src="@drawable/ic_bill" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="收益账单"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp" />
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:id="@+id/trendCard"
                android:layout_width="match_parent"
                android:layout_height="330dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card_white"
                android:orientation="vertical"
                android:padding="16dp">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="40dp">

                    <TextView
                        android:id="@+id/tvTrendTitle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:fontFamily="sans-serif-medium"
                        android:text="收益走势"
                        android:textColor="@color/text_primary"
                        android:textSize="17sp"
                        android:textStyle="bold"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <LinearLayout
                        android:id="@+id/periodTabs"
                        android:layout_width="wrap_content"
                        android:layout_height="32dp"
                        android:background="@drawable/bg_tab_unselected"
                        android:orientation="horizontal"
                        android:padding="2dp"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent">

                        <TextView
                            android:id="@+id/tabSevenDays"
                            android:layout_width="58dp"
                            android:layout_height="28dp"
                            android:background="@drawable/bg_tab_selected"
                            android:gravity="center"
                            android:text="近 7 日"
                            android:textColor="@color/surface"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tabOneMonth"
                            android:layout_width="58dp"
                            android:layout_height="28dp"
                            android:background="@drawable/bg_tab_unselected"
                            android:gravity="center"
                            android:text="近 1 月"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />
                    </LinearLayout>
                </androidx.constraintlayout.widget.ConstraintLayout>

                <TextView
                    android:id="@+id/tvPeriodProfit"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:fontFamily="sans-serif-medium"
                    android:textColor="@color/positive"
                    android:textSize="22sp"
                    android:textStyle="bold"
                    tools:text="+¥ 2,284.72" />

                <TextView
                    android:id="@+id/tvPeriodCaption"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="近 7 日累计收益"
                    android:textColor="@color/text_tertiary"
                    android:textSize="12sp" />

                <com.example.assetdashboard.view.ProfitLineChartView
                    android:id="@+id/profitChart"
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_marginTop="8dp"
                    android:layout_weight="1"
                    android:contentDescription="收益走势折线图"
                    tools:background="@color/surface_subtle" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/distributionCard"
                android:layout_width="match_parent"
                android:layout_height="238dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card_white"
                android:orientation="vertical"
                android:padding="16dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:fontFamily="sans-serif-medium"
                    android:text="资产分布"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_marginTop="8dp"
                    android:layout_weight="1"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <com.example.assetdashboard.view.AssetDonutChartView
                        android:id="@+id/assetDonutChart"
                        android:layout_width="0dp"
                        android:layout_height="168dp"
                        android:layout_weight="1"
                        android:contentDescription="资产分布环形图" />

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical"
                        android:paddingStart="12dp">

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:gravity="center_vertical"
                            android:orientation="horizontal">

                            <View
                                android:layout_width="8dp"
                                android:layout_height="8dp"
                                android:background="@color/cash" />

                            <TextView
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_marginStart="8dp"
                                android:layout_weight="1"
                                android:text="现金管理"
                                android:textColor="@color/text_secondary"
                                android:textSize="13sp" />

                            <TextView
                                android:id="@+id/tvCashPercent"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:fontFamily="sans-serif-medium"
                                android:textColor="@color/text_primary"
                                android:textSize="13sp"
                                tools:text="28%" />
                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="20dp"
                            android:gravity="center_vertical"
                            android:orientation="horizontal">

                            <View
                                android:layout_width="8dp"
                                android:layout_height="8dp"
                                android:background="@color/fixed_income" />

                            <TextView
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_marginStart="8dp"
                                android:layout_weight="1"
                                android:text="固定收益"
                                android:textColor="@color/text_secondary"
                                android:textSize="13sp" />

                            <TextView
                                android:id="@+id/tvFixedPercent"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:fontFamily="sans-serif-medium"
                                android:textColor="@color/text_primary"
                                android:textSize="13sp"
                                tools:text="42%" />
                        </LinearLayout>

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="20dp"
                            android:gravity="center_vertical"
                            android:orientation="horizontal">

                            <View
                                android:layout_width="8dp"
                                android:layout_height="8dp"
                                android:background="@color/equity" />

                            <TextView
                                android:layout_width="0dp"
                                android:layout_height="wrap_content"
                                android:layout_marginStart="8dp"
                                android:layout_weight="1"
                                android:text="权益投资"
                                android:textColor="@color/text_secondary"
                                android:textSize="13sp" />

                            <TextView
                                android:id="@+id/tvEquityPercent"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:fontFamily="sans-serif-medium"
                                android:textColor="@color/text_primary"
                                android:textSize="13sp"
                                tools:text="30%" />
                        </LinearLayout>
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:id="@+id/holdingsCard"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card_white"
                android:orientation="vertical"
                android:paddingTop="16dp"
                android:paddingBottom="4dp">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="40dp"
                    android:paddingStart="16dp"
                    android:paddingEnd="16dp">

                    <TextView
                        android:id="@+id/tvHoldingsTitle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:fontFamily="sans-serif-medium"
                        android:text="持仓产品"
                        android:textColor="@color/text_primary"
                        android:textSize="17sp"
                        android:textStyle="bold"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:id="@+id/btnSort"
                        android:layout_width="116dp"
                        android:layout_height="32dp"
                        android:background="@drawable/bg_sort_button"
                        android:clickable="true"
                        android:drawableStart="@drawable/ic_sort"
                        android:drawablePadding="6dp"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="按金额排序"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp"
                        app:layout_constraintBottom_toBottomOf="parent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />
                </androidx.constraintlayout.widget.ConstraintLayout>

                <LinearLayout
                    android:id="@+id/holdingsContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:orientation="vertical"
                    tools:itemCount="4"
                    tools:listitem="@layout/item_holding" />
            </LinearLayout>
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

### `res/layout/item_holding.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/itemRoot"
        android:layout_width="match_parent"
        android:layout_height="118dp"
        android:background="?attr/selectableItemBackground"
        android:clickable="true"
        android:focusable="true"
        android:paddingStart="16dp"
        android:paddingEnd="16dp">

        <TextView
            android:id="@+id/tvProductName"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:ellipsize="end"
            android:fontFamily="sans-serif-medium"
            android:maxLines="1"
            android:textColor="@color/text_primary"
            android:textSize="15sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toStartOf="@id/tvRiskTag"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            android:layout_marginTop="17dp"
            tools:text="稳健精选固收 90 天" />

        <TextView
            android:id="@+id/tvRiskTag"
            android:layout_width="wrap_content"
            android:layout_height="22dp"
            android:layout_marginStart="8dp"
            android:background="@drawable/bg_risk_low"
            android:gravity="center"
            android:minWidth="48dp"
            android:paddingStart="7dp"
            android:paddingEnd="7dp"
            android:textColor="@color/risk_low_text"
            android:textSize="10sp"
            app:layout_constraintBottom_toBottomOf="@id/tvProductName"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvProductName"
            tools:text="低风险" />

        <TextView
            android:id="@+id/tvAmountLabel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="18dp"
            android:text="持有金额"
            android:textColor="@color/text_tertiary"
            android:textSize="11sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvProductName" />

        <TextView
            android:id="@+id/tvDailyProfitLabel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="最新日收益"
            android:textColor="@color/text_tertiary"
            android:textSize="11sp"
            app:layout_constraintStart_toStartOf="@id/profitGuide"
            app:layout_constraintTop_toTopOf="@id/tvAmountLabel" />

        <TextView
            android:id="@+id/tvRateLabel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="收益率"
            android:textColor="@color/text_tertiary"
            android:textSize="11sp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvAmountLabel" />

        <TextView
            android:id="@+id/tvHoldingAmount"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="5dp"
            android:fontFamily="sans-serif-medium"
            android:textColor="@color/text_primary"
            android:textSize="14sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvAmountLabel"
            tools:text="¥ 246,200.00" />

        <TextView
            android:id="@+id/tvDailyProfit"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif-medium"
            android:textColor="@color/positive"
            android:textSize="14sp"
            app:layout_constraintStart_toStartOf="@id/tvDailyProfitLabel"
            app:layout_constraintTop_toTopOf="@id/tvHoldingAmount"
            tools:text="+168.35" />

        <TextView
            android:id="@+id/tvYieldRate"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif-medium"
            android:textColor="@color/positive"
            android:textSize="14sp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvHoldingAmount"
            tools:text="+4.28%" />

        <androidx.constraintlayout.widget.Guideline
            android:id="@+id/profitGuide"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            app:layout_constraintGuide_percent="0.48" />

        <View
            android:layout_width="0dp"
            android:layout_height="1dp"
            android:background="@color/divider"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>
</layout>
```

### `MainActivity.kt`

```kotlin
package com.example.assetdashboard

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.assetdashboard.databinding.ActivityMainBinding
import com.example.assetdashboard.databinding.ItemHoldingBinding
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var assetVisible = true
    private var selectedPeriod = Period.SEVEN_DAYS
    private var sortMode = SortMode.AMOUNT
    private var sortDescending = true

    private val holdings = mutableListOf(
        HoldingProduct(
            name = "稳健精选固收 90 天",
            risk = RiskLevel.LOW,
            category = AssetCategory.FIXED_INCOME,
            amount = 246_200.00,
            dailyProfit = 168.35,
            yieldRate = 4.28
        ),
        HoldingProduct(
            name = "现金宝灵活理财",
            risk = RiskLevel.LOW,
            category = AssetCategory.CASH,
            amount = 164_120.48,
            dailyProfit = 35.82,
            yieldRate = 2.16
        ),
        HoldingProduct(
            name = "沪深 300 指数增强",
            risk = RiskLevel.MEDIUM,
            category = AssetCategory.EQUITY,
            amount = 108_000.00,
            dailyProfit = 214.70,
            yieldRate = 12.64
        ),
        HoldingProduct(
            name = "科技成长混合精选",
            risk = RiskLevel.HIGH,
            category = AssetCategory.EQUITY,
            amount = 68_000.00,
            dailyProfit = -32.63,
            yieldRate = -1.82
        )
    )

    private val sevenDayData = listOf(
        86f, 142f, 118f, 296f, 264f, 592f, 386.24f
    )

    private val monthData = listOf(
        92f, 138f, 86f, 176f, 235f, 198f, 310f, 276f,
        352f, 418f, 386f, 495f, 462f, 538f, 504f, 610f,
        568f, 642f, 718f, 684f, 755f, 696f, 782f, 845f,
        806f, 912f, 875f, 946f, 1018f, 1086f
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureSystemBars()
        bindSummaryData()
        bindDistributionData()
        bindChartData()
        renderHoldings()
        bindInteractions()
    }

    private fun configureSystemBars() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.page_background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.page_background)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility or
                android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }

    private fun bindSummaryData() {
        val totalAsset = holdings.sumOf { it.amount }
        val yesterdayProfit = holdings.sumOf { it.dailyProfit }
        val accumulatedRate = weightedYieldRate()

        binding.tvTotalAsset.text = if (assetVisible) {
            formatCurrency(totalAsset, showSymbol = true)
        } else {
            "¥ ••••••••"
        }

        binding.tvYesterdayProfit.text = formatSignedNumber(yesterdayProfit)
        binding.tvAccumulatedRate.text = formatSignedPercent(accumulatedRate)

        binding.tvYesterdayProfit.setTextColor(profitColor(yesterdayProfit))
        binding.tvAccumulatedRate.setTextColor(profitColor(accumulatedRate))

        binding.btnToggleVisibility.setImageResource(
            if (assetVisible) R.drawable.ic_eye_visible
            else R.drawable.ic_eye_hidden
        )
        binding.btnToggleVisibility.contentDescription =
            if (assetVisible) "隐藏总资产" else "显示总资产"
    }

    private fun bindDistributionData() {
        val total = holdings.sumOf { it.amount }.coerceAtLeast(1.0)
        val cash = holdings
            .filter { it.category == AssetCategory.CASH }
            .sumOf { it.amount }
        val fixedIncome = holdings
            .filter { it.category == AssetCategory.FIXED_INCOME }
            .sumOf { it.amount }
        val equity = holdings
            .filter { it.category == AssetCategory.EQUITY }
            .sumOf { it.amount }

        val cashPercent = (cash / total * 100.0).toFloat()
        val fixedPercent = (fixedIncome / total * 100.0).toFloat()
        val equityPercent = (equity / total * 100.0).toFloat()

        binding.assetDonutChart.setDistribution(
            cash = cashPercent,
            fixedIncome = fixedPercent,
            equity = equityPercent,
            totalAsset = total
        )

        binding.tvCashPercent.text = "${cashPercent.toInt()}%"
        binding.tvFixedPercent.text = "${fixedPercent.toInt()}%"
        binding.tvEquityPercent.text =
            "${100 - cashPercent.toInt() - fixedPercent.toInt()}%"
    }

    private fun bindChartData() {
        if (selectedPeriod == Period.SEVEN_DAYS) {
            val labels = listOf("06/14", "06/15", "06/16", "06/17", "06/18", "06/19", "今日")
            binding.profitChart.setChartData(sevenDayData, labels)
            binding.tvPeriodProfit.text = "+¥ 2,284.72"
            binding.tvPeriodCaption.text = "近 7 日累计收益"
        } else {
            val labels = listOf("05/21", "05/28", "06/04", "06/11", "今日")
            binding.profitChart.setChartData(monthData, labels)
            binding.tvPeriodProfit.text = "+¥ 16,842.56"
            binding.tvPeriodCaption.text = "近 1 月累计收益"
        }

        updatePeriodTabs()
    }

    private fun updatePeriodTabs() {
        val sevenSelected = selectedPeriod == Period.SEVEN_DAYS

        binding.tabSevenDays.setBackgroundResource(
            if (sevenSelected) R.drawable.bg_tab_selected
            else R.drawable.bg_tab_unselected
        )
        binding.tabOneMonth.setBackgroundResource(
            if (sevenSelected) R.drawable.bg_tab_unselected
            else R.drawable.bg_tab_selected
        )

        binding.tabSevenDays.setTextColor(
            ContextCompat.getColor(
                this,
                if (sevenSelected) R.color.surface else R.color.text_secondary
            )
        )
        binding.tabOneMonth.setTextColor(
            ContextCompat.getColor(
                this,
                if (sevenSelected) R.color.text_secondary else R.color.surface
            )
        )
    }

    private fun bindInteractions() {
        binding.btnToggleVisibility.setOnClickListener {
            assetVisible = !assetVisible
            bindSummaryData()
        }

        binding.tabSevenDays.setOnClickListener {
            if (selectedPeriod != Period.SEVEN_DAYS) {
                selectedPeriod = Period.SEVEN_DAYS
                bindChartData()
            }
        }

        binding.tabOneMonth.setOnClickListener {
            if (selectedPeriod != Period.ONE_MONTH) {
                selectedPeriod = Period.ONE_MONTH
                bindChartData()
            }
        }

        binding.btnSort.setOnClickListener {
            when (sortMode) {
                SortMode.AMOUNT -> {
                    sortMode = SortMode.PROFIT
                    sortDescending = true
                }

                SortMode.PROFIT -> {
                    if (sortDescending) {
                        sortDescending = false
                    } else {
                        sortMode = SortMode.AMOUNT
                        sortDescending = true
                    }
                }
            }
            renderHoldings()
        }

        binding.actionTransferIn.setOnClickListener {
            showActionMessage("进入转入资产")
        }
        binding.actionTransferOut.setOnClickListener {
            showActionMessage("进入转出资产")
        }
        binding.actionPlan.setOnClickListener {
            showActionMessage("查看定投计划")
        }
        binding.actionBill.setOnClickListener {
            showActionMessage("查看收益账单")
        }
    }

    private fun renderHoldings() {
        binding.holdingsContainer.removeAllViews()

        val sorted = when (sortMode) {
            SortMode.AMOUNT -> {
                if (sortDescending) holdings.sortedByDescending { it.amount }
                else holdings.sortedBy { it.amount }
            }

            SortMode.PROFIT -> {
                if (sortDescending) holdings.sortedByDescending { it.dailyProfit }
                else holdings.sortedBy { it.dailyProfit }
            }
        }

        sorted.forEach { product ->
            val itemBinding = ItemHoldingBinding.inflate(
                LayoutInflater.from(this),
                binding.holdingsContainer,
                false
            )

            itemBinding.tvProductName.text = product.name
            itemBinding.tvHoldingAmount.text = formatCurrency(product.amount, showSymbol = true)
            itemBinding.tvDailyProfit.text = formatSignedNumber(product.dailyProfit)
            itemBinding.tvYieldRate.text = formatSignedPercent(product.yieldRate)

            val semanticColor = profitColor(product.dailyProfit)
            itemBinding.tvDailyProfit.setTextColor(semanticColor)
            itemBinding.tvYieldRate.setTextColor(profitColor(product.yieldRate))

            bindRiskStyle(itemBinding, product.risk)

            itemBinding.itemRoot.setOnClickListener {
                showActionMessage("${product.name}：查看持仓详情")
            }

            binding.holdingsContainer.addView(itemBinding.root)
        }

        binding.btnSort.text = when (sortMode) {
            SortMode.AMOUNT -> {
                if (sortDescending) "金额：高到低" else "金额：低到高"
            }

            SortMode.PROFIT -> {
                if (sortDescending) "收益：高到低" else "收益：低到高"
            }
        }
    }

    private fun bindRiskStyle(
        itemBinding: ItemHoldingBinding,
        riskLevel: RiskLevel
    ) {
        when (riskLevel) {
            RiskLevel.LOW -> {
                itemBinding.tvRiskTag.text = "低风险"
                itemBinding.tvRiskTag.setBackgroundResource(R.drawable.bg_risk_low)
                itemBinding.tvRiskTag.setTextColor(
                    ContextCompat.getColor(this, R.color.risk_low_text)
                )
            }

            RiskLevel.MEDIUM -> {
                itemBinding.tvRiskTag.text = "中风险"
                itemBinding.tvRiskTag.setBackgroundResource(R.drawable.bg_risk_medium)
                itemBinding.tvRiskTag.setTextColor(
                    ContextCompat.getColor(this, R.color.risk_medium_text)
                )
            }

            RiskLevel.HIGH -> {
                itemBinding.tvRiskTag.text = "中高风险"
                itemBinding.tvRiskTag.setBackgroundResource(R.drawable.bg_risk_high)
                itemBinding.tvRiskTag.setTextColor(
                    ContextCompat.getColor(this, R.color.risk_high_text)
                )
            }
        }
    }

    private fun weightedYieldRate(): Double {
        val total = holdings.sumOf { it.amount }
        if (total == 0.0) return 0.0

        return holdings.sumOf { it.amount * it.yieldRate } / total
    }

    private fun profitColor(value: Double): Int {
        return when {
            value > 0.0 -> ContextCompat.getColor(this, R.color.positive)
            value < 0.0 -> ContextCompat.getColor(this, R.color.negative)
            else -> ContextCompat.getColor(this, R.color.text_secondary)
        }
    }

    private fun formatCurrency(value: Double, showSymbol: Boolean): String {
        val formatter = NumberFormat.getNumberInstance(Locale.CHINA).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        val valueText = formatter.format(value)
        return if (showSymbol) "¥ $valueText" else valueText
    }

    private fun formatSignedNumber(value: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale.CHINA).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return when {
            value > 0.0 -> "+${formatter.format(value)}"
            value < 0.0 -> "-${formatter.format(abs(value))}"
            else -> formatter.format(value)
        }
    }

    private fun formatSignedPercent(value: Double): String {
        return when {
            value > 0.0 -> String.format(Locale.CHINA, "+%.2f%%", value)
            value < 0.0 -> String.format(Locale.CHINA, "-%.2f%%", abs(value))
            else -> "0.00%"
        }
    }

    private fun showActionMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private data class HoldingProduct(
        val name: String,
        val risk: RiskLevel,
        val category: AssetCategory,
        val amount: Double,
        val dailyProfit: Double,
        val yieldRate: Double
    )

    private enum class RiskLevel {
        LOW,
        MEDIUM,
        HIGH
    }

    private enum class AssetCategory {
        CASH,
        FIXED_INCOME,
        EQUITY
    }

    private enum class Period {
        SEVEN_DAYS,
        ONE_MONTH
    }

    private enum class SortMode {
        AMOUNT,
        PROFIT
    }
}
```

### `view/ProfitLineChartView.kt`

```kotlin
package com.example.assetdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.example.assetdashboard.R
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class ProfitLineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_grid)
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_tertiary)
        textSize = sp(10f)
        textAlign = Paint.Align.CENTER
    }

    private val selectedLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary_line)
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
    }

    private val selectedOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        setShadowLayer(dp(4f), 0f, dp(1f), 0x33000000)
    }

    private val selectedInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
        style = Paint.Style.FILL
    }

    private val tooltipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.asset_card_start)
        style = Paint.Style.FILL
    }

    private val tooltipTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
    }

    private var values: List<Float> = emptyList()
    private var labels: List<String> = emptyList()
    private var selectedIndex = -1
    private val points = mutableListOf<Pair<Float, Float>>()

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
        isClickable = true
    }

    fun setChartData(newValues: List<Float>, newLabels: List<String>) {
        values = newValues
        labels = newLabels
        selectedIndex = if (newValues.isNotEmpty()) newValues.lastIndex else -1
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (values.size < 2) return

        val left = dp(4f)
        val right = width - dp(4f)
        val top = dp(28f)
        val bottom = height - dp(28f)
        val chartHeight = bottom - top
        val chartWidth = right - left

        drawGrid(canvas, left, right, top, bottom)

        val dataMin = values.minOrNull() ?: 0f
        val dataMax = values.maxOrNull() ?: 1f
        val rangePadding = max((dataMax - dataMin) * 0.18f, 1f)
        val minValue = dataMin - rangePadding
        val maxValue = dataMax + rangePadding
        val valueRange = maxValue - minValue

        points.clear()
        values.forEachIndexed { index, value ->
            val x = left + chartWidth * index / values.lastIndex.toFloat()
            val normalized = (value - minValue) / valueRange
            val y = bottom - chartHeight * normalized
            points += x to y
        }

        val linePath = buildSmoothPath(points)
        val fillPath = Path(linePath).apply {
            lineTo(points.last().first, bottom)
            lineTo(points.first().first, bottom)
            close()
        }

        fillPaint.shader = LinearGradient(
            0f,
            top,
            0f,
            bottom,
            intArrayOf(
                0x4D2878F0,
                0x142878F0,
                0x002878F0
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )

        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)
        drawLabels(canvas, left, right, bottom)

        if (selectedIndex in points.indices) {
            drawSelection(canvas, selectedIndex, top, bottom, left, right)
        }
    }

    private fun drawGrid(
        canvas: Canvas,
        left: Float,
        right: Float,
        top: Float,
        bottom: Float
    ) {
        repeat(4) { index ->
            val y = top + (bottom - top) * index / 3f
            canvas.drawLine(left, y, right, y, gridPaint)
        }
    }

    private fun buildSmoothPath(source: List<Pair<Float, Float>>): Path {
        val path = Path()
        val first = source.first()
        path.moveTo(first.first, first.second)

        for (index in 1 until source.size) {
            val previous = source[index - 1]
            val current = source[index]
            val controlX = (previous.first + current.first) / 2f
            path.cubicTo(
                controlX,
                previous.second,
                controlX,
                current.second,
                current.first,
                current.second
            )
        }
        return path
    }

    private fun drawLabels(
        canvas: Canvas,
        left: Float,
        right: Float,
        bottom: Float
    ) {
        if (labels.isEmpty()) return

        labels.forEachIndexed { index, label ->
            val x = if (labels.size == values.size) {
                left + (right - left) * index / max(labels.lastIndex, 1).toFloat()
            } else {
                left + (right - left) * index / max(labels.lastIndex, 1).toFloat()
            }

            labelPaint.textAlign = when (index) {
                0 -> Paint.Align.LEFT
                labels.lastIndex -> Paint.Align.RIGHT
                else -> Paint.Align.CENTER
            }

            canvas.drawText(label, x, bottom + dp(20f), labelPaint)
        }
    }

    private fun drawSelection(
        canvas: Canvas,
        index: Int,
        top: Float,
        bottom: Float,
        left: Float,
        right: Float
    ) {
        val point = points[index]
        canvas.drawLine(point.first, top, point.first, bottom, selectedLinePaint)
        canvas.drawCircle(point.first, point.second, dp(6f), selectedOuterPaint)
        canvas.drawCircle(point.first, point.second, dp(3.2f), selectedInnerPaint)

        val valueText = formatProfit(values[index])
        val textWidth = tooltipTextPaint.measureText(valueText)
        val tooltipWidth = textWidth + dp(18f)
        val tooltipHeight = dp(28f)

        var tooltipLeft = point.first - tooltipWidth / 2f
        tooltipLeft = max(left, min(tooltipLeft, right - tooltipWidth))

        var tooltipTop = point.second - tooltipHeight - dp(12f)
        if (tooltipTop < 0f) {
            tooltipTop = point.second + dp(12f)
        }

        val rect = RectF(
            tooltipLeft,
            tooltipTop,
            tooltipLeft + tooltipWidth,
            tooltipTop + tooltipHeight
        )

        canvas.drawRoundRect(rect, dp(5f), dp(5f), tooltipPaint)

        val baseline = rect.centerY() -
            (tooltipTextPaint.ascent() + tooltipTextPaint.descent()) / 2f
        canvas.drawText(valueText, rect.centerX(), baseline, tooltipTextPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (points.isEmpty()) return super.onTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                selectedIndex = points.indices.minByOrNull { index ->
                    abs(points[index].first - event.x)
                } ?: -1
                invalidate()
                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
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

    private fun formatProfit(value: Float): String {
        val formatter = NumberFormat.getNumberInstance(Locale.CHINA).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }

        return when {
            value > 0f -> "+¥${formatter.format(value)}"
            value < 0f -> "-¥${formatter.format(abs(value))}"
            else -> "¥0.00"
        }
    }

    private fun dp(value: Float): Float = value * density

    private fun sp(value: Float): Float = value * scaledDensity
}
```

### `view/AssetDonutChartView.kt`

```kotlin
package com.example.assetdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.assetdashboard.R
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.min

class AssetDonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(18f)
        strokeCap = Paint.Cap.BUTT
    }

    private val centerLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_tertiary)
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
    }

    private val centerValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = sp(16f)
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.DEFAULT,
            android.graphics.Typeface.BOLD
        )
    }

    private val segmentColors = intArrayOf(
        ContextCompat.getColor(context, R.color.cash),
        ContextCompat.getColor(context, R.color.fixed_income),
        ContextCompat.getColor(context, R.color.equity)
    )

    private var segments = floatArrayOf(28f, 42f, 30f)
    private var totalAsset = 0.0

    fun setDistribution(
        cash: Float,
        fixedIncome: Float,
        equity: Float,
        totalAsset: Double
    ) {
        segments = floatArrayOf(cash, fixedIncome, equity)
        this.totalAsset = totalAsset
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = min(width, height).toFloat()
        val strokeInset = arcPaint.strokeWidth / 2f + dp(4f)
        val left = (width - size) / 2f + strokeInset
        val top = (height - size) / 2f + strokeInset
        val right = (width + size) / 2f - strokeInset
        val bottom = (height + size) / 2f - strokeInset
        val arcBounds = RectF(left, top, right, bottom)

        val gapAngle = 3f
        var startAngle = -90f

        segments.forEachIndexed { index, percentage ->
            val fullSweep = percentage / 100f * 360f
            val visibleSweep = (fullSweep - gapAngle).coerceAtLeast(0f)

            arcPaint.color = segmentColors[index]
            canvas.drawArc(
                arcBounds,
                startAngle + gapAngle / 2f,
                visibleSweep,
                false,
                arcPaint
            )

            startAngle += fullSweep
        }

        val centerX = width / 2f
        val centerY = height / 2f

        canvas.drawText(
            "总资产",
            centerX,
            centerY - dp(7f),
            centerLabelPaint
        )

        val valueBaseline = centerY + dp(17f) -
            (centerValuePaint.ascent() + centerValuePaint.descent()) / 2f

        canvas.drawText(
            compactCurrency(totalAsset),
            centerX,
            valueBaseline,
            centerValuePaint
        )
    }

    private fun compactCurrency(value: Double): String {
        return if (value >= 10_000.0) {
            String.format(Locale.CHINA, "¥%.2f万", value / 10_000.0)
        } else {
            val formatter = NumberFormat.getNumberInstance(Locale.CHINA).apply {
                maximumFractionDigits = 0
            }
            "¥${formatter.format(value)}"
        }
    }

    private fun dp(value: Float): Float = value * density

    private fun sp(value: Float): Float = value * scaledDensity
}
```

项目模块还需要开启 ViewBinding：

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}
```

所需基础依赖如下，版本可沿用项目现有版本：

```kotlin
dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
}
```