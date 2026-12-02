### 设计思路

本页面围绕「即时安心感」与「信息层级清晰度」展开设计：色彩上以柔和浅灰（`#F5F7FA`）为画布底色，搭配纯白圆角卡片（16dp）与活力橙（`#FF5A1F`）、准时绿（`#10B981`）作为核心状态强调色，区分配送进度与费用信息。空间结构采用「顶部自定义 Canvas 矢量地图 + 底部圆角悬浮信息流」的层次布局，通过 `DeliveryMapView` 绘制街区路网、起终点标记与动态贝塞尔配送弧线，直观呈现骑手实时位置。核心卡片依次承接「状态与倒计时 + 4 段式进度条」、「骑手服务与快捷交互」以及「4 道餐品明细与可折叠费用账单」，兼顾视觉呼吸感与高频操作效率。

---

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="brand_orange">#FF5A1F</color>
    <color name="brand_orange_dark">#E04812</color>
    <color name="brand_orange_soft">#FFF1EB</color>

    <color name="accent_green">#10B981</color>
    <color name="accent_green_soft">#ECFDF5</color>

    <color name="bg_page">#F5F7FA</color>
    <color name="bg_card">#FFFFFF</color>
    <color name="bg_subtle">#F8FAFC</color>
    <color name="divider_line">#EEF1F6</color>

    <color name="text_primary">#181D27</color>
    <color name="text_secondary">#525B6C</color>
    <color name="text_muted">#94A0B4</color>

    <color name="map_land">#EDF1F5</color>
    <color name="map_block">#E2E8F0</color>
    <color name="map_park">#DCFCE7</color>
    <color name="map_water">#E0F2FE</color>
    <color name="map_road">#FFFFFF</color>
    <color name="map_route_bg">#CBD5E1</color>
</resources>
```

---

### `app/src/main/res/drawable/bg_card_rounded.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="16dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider_line" />
</shape>
```

---

### `app/src/main/res/drawable/bg_pill_orange_soft.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_orange_soft" />
    <corners android:radius="100dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_pill_green_soft.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/accent_green_soft" />
    <corners android:radius="100dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_circle_translucent.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="#EBFFFFFF" />
    <stroke
        android:width="1dp"
        android:color="#E2E8F0" />
</shape>
```

---

### `app/src/main/res/drawable/bg_dish_placeholder.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="135"
        android:endColor="#FFE7D9"
        android:startColor="#FFF5EE" />
    <corners android:radius="12dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_rider_avatar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="135"
        android:endColor="#FF5A1F"
        android:startColor="#FF8A50" />
</shape>
```

---

### `app/src/main/res/drawable/bg_button_outline.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="100dp" />
    <stroke
        android:width="1dp"
        android:color="#DCE2EC" />
</shape>
```

---

### `app/src/main/res/drawable/ic_back.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M15.41,7.41L14,6l-6,6 6,6 1.41,-1.41L10.83,12z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_refresh.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M17.65,6.35C16.2,4.9 14.21,4 12,4c-4.42,0 -7.99,3.58 -7.99,8s3.57,8 7.99,8c3.73,0 6.84,-2.55 7.73,-6h-2.08c-0.82,2.33 -3.04,4 -5.65,4 -3.31,0 -6,-2.69 -6,-6s2.69,-6 6,-6c1.66,0 3.14,0.69 4.22,1.78L13,11h7V4l-2.35,2.35z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_phone.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/brand_orange"
        android:pathData="M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_tip.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_store.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M20,4H4v2h16V4zM21,14v-2l-1,-5H4l-1,5v2h1v6h10v-6h4v6h2v-6h1zM12,18H6v-4h6v4z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_arrow_down.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_secondary"
        android:pathData="M7.41,8.59L12,13.17l4.59,-4.58L18,10l-6,6 -6,-6 1.41,-1.41z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_star.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="14dp"
    android:height="14dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/accent_green"
        android:pathData="M12,17.27L18.18,21l-1.64,-7.03L22,9.24l-7.19,-0.61L12,2 9.19,8.63 2,9.24l5.46,4.73L5.82,21z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_rider_helmet.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp"
    android:height="26dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M12,3C7.58,3 4,6.58 4,11v4c0,1.1 0.9,2 2,2h1v-6H6c0,-3.31 2.69,-6 6,-6s6,2.69 6,6h-1v6h1c1.1,0 2,-0.9 2,-2v-4C20,6.58 16.42,3 12,3zM10,17h4v2h-4v-2z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_dish_bowl.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp"
    android:height="26dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/brand_orange"
        android:pathData="M2,12h20c0,4.97 -4.03,9 -9,9h-2c-4.97,0 -9,-4.03 -9,-9zM18.36,5.64l-1.41,-1.41 -1.77,1.77 1.41,1.41 1.77,-1.77zM12,3c-0.55,0 -1,0.45 -1,1v3h2V4c0,-0.55 -0.45,-1 -1,-1zM7.05,5.99L5.28,4.22 3.87,5.63l1.77,1.77 1.41,-1.41z" />
</vector>
```

---

### `app/src/main/res/layout/item_order_dish.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:paddingVertical="10dp">

    <FrameLayout
        android:id="@+id/flDishThumb"
        android:layout_width="54dp"
        android:layout_height="54dp"
        android:background="@drawable/bg_dish_placeholder"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/ivDishThumb"
            android:layout_width="28dp"
            android:layout_height="28dp"
            android:layout_gravity="center"
            android:contentDescription="@null"
            android:src="@drawable/ic_dish_bowl" />
    </FrameLayout>

    <TextView
        android:id="@+id/tvDishName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="8dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvDishPrice"
        app:layout_constraintStart_toEndOf="@id/flDishThumb"
        app:layout_constraintTop_toTopOf="@id/flDishThumb"
        tools:text="招牌黑椒牛柳滑蛋饭" />

    <TextView
        android:id="@+id/tvDishSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:layout_marginEnd="8dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_muted"
        android:textSize="12sp"
        app:layout_constraintEnd_toStartOf="@id/tvDishQty"
        app:layout_constraintStart_toStartOf="@id/tvDishName"
        app:layout_constraintTop_toBottomOf="@id/tvDishName"
        tools:text="大份 · 微辣 · 少葱" />

    <TextView
        android:id="@+id/tvDishPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintBaseline_toBaselineOf="@id/tvDishName"
        app:layout_constraintEnd_toEndOf="parent"
        tools:text="¥32.0" />

    <TextView
        android:id="@+id/tvDishQty"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_muted"
        android:textSize="12sp"
        app:layout_constraintBaseline_toBaselineOf="@id/tvDishSpec"
        app:layout_constraintEnd_toEndOf="parent"
        tools:text="x1" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `app/src/main/res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page">

    <!-- 1. 顶部实时配送地图占位区域 -->
    <com.example.deliverytracking.DeliveryMapView
        android:id="@+id/deliveryMapView"
        android:layout_width="0dp"
        android:layout_height="260dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <!-- 顶部渐变遮罩，增强状态栏与悬浮按钮对比度 -->
    <View
        android:id="@+id/mapTopScrim"
        android:layout_width="0dp"
        android:layout_height="72dp"
        android:background="@color/map_land"
        android:alpha="0.2"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <ImageButton
        android:id="@+id/btnBack"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginStart="16dp"
        android:layout_marginTop="16dp"
        android:background="@drawable/bg_circle_translucent"
        android:contentDescription="返回"
        android:padding="8dp"
        android:src="@drawable/ic_back"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvMapLiveTag"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_circle_translucent"
        android:paddingHorizontal="12dp"
        android:paddingVertical="6dp"
        android:text="实时定位更新中"
        android:textColor="@color/text_primary"
        android:textSize="12sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="@id/btnBack"
        app:layout_constraintEnd_toStartOf="@id/btnRefreshMap"
        app:layout_constraintStart_toEndOf="@id/btnBack"
        app:layout_constraintTop_toTopOf="@id/btnBack" />

    <ImageButton
        android:id="@+id/btnRefreshMap"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginTop="16dp"
        android:layout_marginEnd="16dp"
        android:background="@drawable/bg_circle_translucent"
        android:contentDescription="刷新配送位置"
        android:padding="9dp"
        android:src="@drawable/ic_refresh"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <!-- 主体信息流（向上微叠 24dp 覆盖地图底部，形成层次感） -->
    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="-24dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:paddingBottom="28dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/deliveryMapView">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingHorizontal="16dp">

            <!-- 2. 订单状态核心卡片 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardOrderStatus"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_card_rounded"
                android:elevation="2dp"
                android:padding="18dp">

                <TextView
                    android:id="@+id/tvOrderStatusTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:textColor="@color/text_primary"
                    android:textSize="20sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    tools:text="骑手配送中" />

                <TextView
                    android:id="@+id/tvOnTimeBadge"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_pill_green_soft"
                    android:paddingHorizontal="10dp"
                    android:paddingVertical="4dp"
                    android:text="准时宝保障中"
                    android:textColor="@color/accent_green"
                    android:textSize="11sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/tvOrderStatusTitle"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tvOrderStatusTitle" />

                <TextView
                    android:id="@+id/tvEtaCountdown"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:background="@drawable/bg_pill_orange_soft"
                    android:paddingHorizontal="10dp"
                    android:paddingVertical="5dp"
                    android:textColor="@color/brand_orange"
                    android:textSize="13sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvOrderStatusTitle"
                    tools:text="预计 12:18 送达 · 剩 08 分 42 秒" />

                <TextView
                    android:id="@+id/tvDistanceHint"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintBottom_toBottomOf="@id/tvEtaCountdown"
                    app:layout_constraintStart_toEndOf="@id/tvEtaCountdown"
                    app:layout_constraintTop_toTopOf="@id/tvEtaCountdown"
                    tools:text="距您 650m" />

                <!-- 4 段式订单进度条 -->
                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/layoutProgressStepper"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="20dp"
                    app:layout_constraintTop_toBottomOf="@id/tvEtaCountdown">

                    <!-- 进度连接底线与激活线 -->
                    <View
                        android:id="@+id/lineStep1Bg"
                        android:layout_width="0dp"
                        android:layout_height="3dp"
                        android:background="@color/divider_line"
                        app:layout_constraintBottom_toBottomOf="@id/dotStep1"
                        app:layout_constraintEnd_toStartOf="@id/dotStep2"
                        app:layout_constraintStart_toEndOf="@id/dotStep1"
                        app:layout_constraintTop_toTopOf="@id/dotStep1" />

                    <View
                        android:id="@+id/lineStep2Bg"
                        android:layout_width="0dp"
                        android:layout_height="3dp"
                        android:background="@color/divider_line"
                        app:layout_constraintBottom_toBottomOf="@id/dotStep2"
                        app:layout_constraintEnd_toStartOf="@id/dotStep3"
                        app:layout_constraintStart_toEndOf="@id/dotStep2"
                        app:layout_constraintTop_toTopOf="@id/dotStep2" />

                    <View
                        android:id="@+id/lineStep3Bg"
                        android:layout_width="0dp"
                        android:layout_height="3dp"
                        android:background="@color/divider_line"
                        app:layout_constraintBottom_toBottomOf="@id/dotStep3"
                        app:layout_constraintEnd_toStartOf="@id/dotStep4"
                        app:layout_constraintStart_toEndOf="@id/dotStep3"
                        app:layout_constraintTop_toTopOf="@id/dotStep3" />

                    <!-- 4 个节点 -->
                    <View
                        android:id="@+id/dotStep1"
                        android:layout_width="12dp"
                        android:layout_height="12dp"
                        android:background="@drawable/bg_rider_avatar"
                        app:layout_constraintEnd_toStartOf="@id/dotStep2"
                        app:layout_constraintHorizontal_chainStyle="spread_inside"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <View
                        android:id="@+id/dotStep2"
                        android:layout_width="12dp"
                        android:layout_height="12dp"
                        android:background="@drawable/bg_rider_avatar"
                        app:layout_constraintEnd_toStartOf="@id/dotStep3"
                        app:layout_constraintStart_toEndOf="@id/dotStep1"
                        app:layout_constraintTop_toTopOf="parent" />

                    <View
                        android:id="@+id/dotStep3"
                        android:layout_width="14dp"
                        android:layout_height="14dp"
                        android:background="@drawable/bg_rider_avatar"
                        app:layout_constraintBottom_toBottomOf="@id/dotStep1"
                        app:layout_constraintEnd_toStartOf="@id/dotStep4"
                        app:layout_constraintStart_toEndOf="@id/dotStep2"
                        app:layout_constraintTop_toTopOf="@id/dotStep1" />

                    <View
                        android:id="@+id/dotStep4"
                        android:layout_width="12dp"
                        android:layout_height="12dp"
                        android:background="@drawable/bg_circle_translucent"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toEndOf="@id/dotStep3"
                        app:layout_constraintTop_toTopOf="parent" />

                    <!-- 节点文案 -->
                    <TextView
                        android:id="@+id/tvStep1"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="已下单"
                        android:textColor="@color/text_secondary"
                        android:textSize="11sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/dotStep1" />

                    <TextView
                        android:id="@+id/tvStep2"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="商家备餐"
                        android:textColor="@color/text_secondary"
                        android:textSize="11sp"
                        app:layout_constraintEnd_toEndOf="@id/dotStep2"
                        app:layout_constraintStart_toStartOf="@id/dotStep2"
                        app:layout_constraintTop_toBottomOf="@id/dotStep2" />

                    <TextView
                        android:id="@+id/tvStep3"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="配送中"
                        android:textColor="@color/brand_orange"
                        android:textSize="11sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="@id/dotStep3"
                        app:layout_constraintStart_toStartOf="@id/dotStep3"
                        app:layout_constraintTop_toBottomOf="@id/dotStep3" />

                    <TextView
                        android:id="@+id/tvStep4"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="已送达"
                        android:textColor="@color/text_muted"
                        android:textSize="11sp"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/dotStep4" />

                </androidx.constraintlayout.widget.ConstraintLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 3. 骑手信息卡片 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardRiderInfo"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card_rounded"
                android:padding="16dp">

                <FrameLayout
                    android:id="@+id/flRiderAvatar"
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_rider_avatar"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <ImageView
                        android:layout_width="26dp"
                        android:layout_height="26dp"
                        android:layout_gravity="center"
                        android:contentDescription="@null"
                        android:src="@drawable/ic_rider_helmet" />
                </FrameLayout>

                <TextView
                    android:id="@+id/tvRiderName"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="12dp"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toEndOf="@id/flRiderAvatar"
                    app:layout_constraintTop_toTopOf="@id/flRiderAvatar"
                    tools:text="王师傅 · 专送骑手" />

                <LinearLayout
                    android:id="@+id/layoutRiderRating"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:background="@drawable/bg_pill_green_soft"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingHorizontal="8dp"
                    android:paddingVertical="3dp"
                    app:layout_constraintStart_toStartOf="@id/tvRiderName"
                    app:layout_constraintTop_toBottomOf="@id/tvRiderName">

                    <ImageView
                        android:layout_width="12dp"
                        android:layout_height="12dp"
                        android:contentDescription="@null"
                        android:src="@drawable/ic_star" />

                    <TextView
                        android:id="@+id/tvRiderScore"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="4dp"
                        android:textColor="@color/accent_green"
                        android:textSize="11sp"
                        android:textStyle="bold"
                        tools:text="4.98分 · 准时率99%" />
                </LinearLayout>

                <!-- 快捷操作按钮：打赏 & 联系骑手 -->
                <LinearLayout
                    android:id="@+id/btnTipRider"
                    android:layout_width="wrap_content"
                    android:layout_height="34dp"
                    android:layout_marginEnd="8dp"
                    android:background="@drawable/bg_button_outline"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="horizontal"
                    android:paddingHorizontal="12dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/btnCallRider"
                    app:layout_constraintTop_toTopOf="parent">

                    <ImageView
                        android:layout_width="15dp"
                        android:layout_height="15dp"
                        android:contentDescription="@null"
                        android:src="@drawable/ic_tip" />

                    <TextView
                        android:id="@+id/tvTipLabel"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="4dp"
                        android:text="打赏"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/btnCallRider"
                    android:layout_width="wrap_content"
                    android:layout_height="34dp"
                    android:background="@drawable/bg_pill_orange_soft"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="horizontal"
                    android:paddingHorizontal="12dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <ImageView
                        android:layout_width="15dp"
                        android:layout_height="15dp"
                        android:contentDescription="@null"
                        android:src="@drawable/ic_phone" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="4dp"
                        android:text="联系"
                        android:textColor="@color/brand_orange"
                        android:textSize="12sp"
                        android:textStyle="bold" />
                </LinearLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 4. 餐品明细与费用卡片 -->
            <LinearLayout
                android:id="@+id/cardOrderDetails"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card_rounded"
                android:orientation="vertical"
                android:padding="16dp">

                <!-- 店铺头部 -->
                <LinearLayout
                    android:id="@+id/layoutStoreHeader"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingBottom="10dp">

                    <ImageView
                        android:layout_width="18dp"
                        android:layout_height="18dp"
                        android:contentDescription="@null"
                        android:src="@drawable/ic_store" />

                    <TextView
                        android:id="@+id/tvStoreName"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:layout_weight="1"
                        android:ellipsize="end"
                        android:maxLines="1"
                        android:textColor="@color/text_primary"
                        android:textSize="15sp"
                        android:textStyle="bold"
                        tools:text="林记小馆 · 现炒盖浇饭（科技园店）" />

                    <TextView
                        android:id="@+id/tvOrderCountTag"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textColor="@color/text_muted"
                        android:textSize="12sp"
                        tools:text="共4件" />
                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:background="@color/divider_line" />

                <!-- 4 道餐品列表 -->
                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/rvDishes"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:nestedScrollingEnabled="false"
                    android:overScrollMode="never"
                    tools:itemCount="4"
                    tools:listitem="@layout/item_order_dish" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="4dp"
                    android:background="@color/divider_line" />

                <!-- 可折叠的详细费用明细 -->
                <LinearLayout
                    android:id="@+id/layoutFeeBreakdown"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:paddingTop="12dp"
                    android:visibility="gone"
                    tools:visibility="visible">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal"
                        android:paddingVertical="4dp">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="餐盒打包费"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvPackingFee"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            tools:text="¥3.0" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal"
                        android:paddingVertical="4dp">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="准时达配送费"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvDeliveryFee"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            tools:text="¥4.5" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal"
                        android:paddingVertical="4dp">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="店铺满减 &amp; 平台红包"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvDiscountAmount"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/brand_orange"
                            android:textSize="13sp"
                            android:textStyle="bold"
                            tools:text="-¥12.0" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/rowRiderTip"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal"
                        android:paddingVertical="4dp"
                        android:visibility="gone"
                        tools:visibility="visible">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="骑手打赏"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvTipFee"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:textColor="@color/brand_orange"
                            android:textSize="13sp"
                            tools:text="¥5.0" />
                    </LinearLayout>

                    <View
                        android:layout_width="match_parent"
                        android:layout_height="1dp"
                        android:layout_marginTop="8dp"
                        android:background="@color/divider_line" />
                </LinearLayout>

                <!-- 费用汇总行（点击展开/收起） -->
                <LinearLayout
                    android:id="@+id/layoutTotalToggle"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingTop="12dp">

                    <TextView
                        android:id="@+id/tvToggleFeeText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="费用明细"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <ImageView
                        android:id="@+id/ivFeeArrow"
                        android:layout_width="18dp"
                        android:layout_height="18dp"
                        android:layout_marginStart="2dp"
                        android:contentDescription="展开费用明细"
                        android:src="@drawable/ic_arrow_down" />

                    <View
                        android:layout_width="0dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <TextView
                        android:id="@+id/tvSavedHint"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="8dp"
                        android:textColor="@color/brand_orange"
                        android:textSize="12sp"
                        tools:text="已省¥12.0" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="实付 "
                        android:textColor="@color/text_primary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvActualTotal"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textColor="@color/text_primary"
                        android:textSize="18sp"
                        android:textStyle="bold"
                        tools:text="¥66.5" />
                </LinearLayout>

            </LinearLayout>

        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `app/src/main/java/com/example/deliverytracking/DeliveryMapView.kt`

```kotlin
package com.example.deliverytracking

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var riderProgress: Float = 0.62f

    private val landPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_land)
        style = Paint.Style.FILL
    }

    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_block)
        style = Paint.Style.FILL
    }

    private val parkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_park)
        style = Paint.Style.FILL
    }

    private val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_water)
        style = Paint.Style.FILL
    }

    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_road)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val routeDashedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_route_bg)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val routeActivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_orange)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val markerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        setShadowLayer(8f, 0f, 3f, Color.argb(45, 0, 0, 0))
    }

    private val merchantDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        style = Paint.Style.FILL
    }

    private val userDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.accent_green)
        style = Paint.Style.FILL
    }

    private val riderPulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(48, 255, 90, 31)
        style = Paint.Style.FILL
    }

    private val riderDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_orange)
        style = Paint.Style.FILL
    }

    private val labelTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val routePath = Path()
    private val activeRoutePath = Path()
    private val waterPath = Path()
    private val pathMeasure = PathMeasure()
    private val riderPos = FloatArray(2)
    private val blockRect = RectF()

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    fun setRiderProgress(progress: Float) {
        riderProgress = progress.coerceIn(0.05f, 0.96f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val dp = resources.displayMetrics.density
        labelTextPaint.textSize = 11f * dp

        // 1. 地图背景
        canvas.drawRect(0f, 0f, w, h, landPaint)

        // 2. 河流与绿地公园装饰
        waterPath.reset()
        waterPath.moveTo(w * 0.72f, 0f)
        waterPath.cubicTo(w * 0.68f, h * 0.35f, w * 0.85f, h * 0.65f, w * 0.78f, h)
        waterPath.lineTo(w, h)
        waterPath.lineTo(w, 0f)
        waterPath.close()
        canvas.drawPath(waterPath, waterPaint)

        blockRect.set(w * 0.08f, h * 0.18f, w * 0.28f, h * 0.44f)
        canvas.drawRoundRect(blockRect, 12f * dp, 12f * dp, parkPaint)

        // 3. 街区建筑色块
        val blocks = listOf(
            RectF(w * 0.33f, h * 0.14f, w * 0.56f, h * 0.34f),
            RectF(w * 0.10f, h * 0.52f, w * 0.34f, h * 0.76f),
            RectF(w * 0.42f, h * 0.48f, w * 0.64f, h * 0.72f),
            RectF(w * 0.60f, h * 0.16f, w * 0.72f, h * 0.38f)
        )
        for (rect in blocks) {
            canvas.drawRoundRect(rect, 8f * dp, 8f * dp, blockPaint)
        }

        // 4. 模拟城市道路网格
        roadPaint.strokeWidth = 7f * dp
        canvas.drawLine(0f, h * 0.45f, w, h * 0.40f, roadPaint)
        canvas.drawLine(w * 0.30f, 0f, w * 0.38f, h, roadPaint)
        canvas.drawLine(w * 0.58f, 0f, w * 0.66f, h, roadPaint)

        roadPaint.strokeWidth = 4.5f * dp
        canvas.drawLine(0f, h * 0.74f, w * 0.82f, h * 0.78f, roadPaint)
        canvas.drawLine(w * 0.14f, 0f, w * 0.10f, h, roadPaint)

        // 5. 商家起点 -> 用户终点 配送路径弧线
        val startX = w * 0.22f
        val startY = h * 0.60f
        val endX = w * 0.80f
        val endY = h * 0.34f

        routePath.reset()
        routePath.moveTo(startX, startY)
        routePath.cubicTo(
            w * 0.36f, h * 0.22f,
            w * 0.62f, h * 0.70f,
            endX, endY
        )

        routeDashedPaint.strokeWidth = 4f * dp
        routeDashedPaint.pathEffect = DashPathEffect(floatArrayOf(8f * dp, 6f * dp), 0f)
        canvas.drawPath(routePath, routeDashedPaint)

        // 6. 已配送高亮轨迹
        pathMeasure.setPath(routePath, false)
        val totalLen = pathMeasure.length
        activeRoutePath.reset()
        pathMeasure.getSegment(0f, totalLen * riderProgress, activeRoutePath, true)

        routeActivePaint.strokeWidth = 4.5f * dp
        routeActivePaint.shader = LinearGradient(
            startX, startY, endX, endY,
            ContextCompat.getColor(context, R.color.brand_orange),
            ContextCompat.getColor(context, R.color.brand_orange_dark),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(activeRoutePath, routeActivePaint)

        // 7. 商家起点标记
        canvas.drawCircle(startX, startY, 11f * dp, markerBgPaint)
        canvas.drawCircle(startX, startY, 6f * dp, merchantDotPaint)
        canvas.drawText("商家", startX, startY + 23f * dp, labelTextPaint)

        // 8. 用户终点标记
        canvas.drawCircle(endX, endY, 11f * dp, markerBgPaint)
        canvas.drawCircle(endX, endY, 6f * dp, userDotPaint)
        canvas.drawText("我的位置", endX, endY - 16f * dp, labelTextPaint)

        // 9. 骑手当前位置脉冲标记
        pathMeasure.getPosTan(totalLen * riderProgress, riderPos, null)
        val rx = riderPos[0]
        val ry = riderPos[1]
        canvas.drawCircle(rx, ry, 20f * dp, riderPulsePaint)
        canvas.drawCircle(rx, ry, 11.5f * dp, markerBgPaint)
        canvas.drawCircle(rx, ry, 7.5f * dp, riderDotPaint)
    }
}
```

---

### `app/src/main/java/com/example/deliverytracking/MainActivity.kt`

```kotlin
package com.example.deliverytracking

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.deliverytracking.databinding.ActivityMainBinding
import com.example.deliverytracking.databinding.ItemOrderDishBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isFeeExpanded = false
    private var currentTipAmount = 0.0
    private var riderProgress = 0.62f
    private var remainingSeconds = 522L // 8分42秒
    private var countDownTimer: CountDownTimer? = null

    private val baseTotalAmount = 66.5
    private val packingFee = 3.0
    private val deliveryFee = 4.5
    private val discountAmount = 12.0

    data class DishItem(
        val name: String,
        val spec: String,
        val quantity: Int,
        val price: Double
    )

    private val mockDishes = listOf(
        DishItem("招牌黑椒牛柳滑蛋饭", "大份 · 微辣 · 少葱", 1, 32.0),
        DishItem("秘制脆皮鸡腿肉燥饭", "常规 · 加卤蛋", 1, 26.0),
        DishItem("冰镇杨梅酸梅汤", "500ml · 少冰", 1, 8.0),
        DishItem("爽口手拍黄瓜小菜", "微辣 · 蒜香", 1, 5.0)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupOrderHeader()
        setupRiderCard()
        setupDishesAndFees()
        setupInteractions()
        startLiveTrackingTimer()
    }

    private fun setupOrderHeader() {
        binding.tvOrderStatusTitle.text = "骑手配送中"
        binding.deliveryMapView.setRiderProgress(riderProgress)
        updateCountdownText()
        updateStepProgress(activeStep = 3)
    }

    private fun setupRiderCard() {
        binding.tvRiderName.text = "王师傅 · 专送骑手"
        binding.tvRiderScore.text = "4.98分 · 准时率99%"
    }

    private fun setupDishesAndFees() {
        binding.tvStoreName.text = "林记小馆 · 现炒盖浇饭（科技园店）"
        val totalCount = mockDishes.sumOf { it.quantity }
        binding.tvOrderCountTag.text = "共${totalCount}件"

        binding.rvDishes.layoutManager = LinearLayoutManager(this)
        binding.rvDishes.adapter = DishAdapter(mockDishes)

        binding.tvPackingFee.text = formatPrice(packingFee)
        binding.tvDeliveryFee.text = formatPrice(deliveryFee)
        binding.tvDiscountAmount.text = "-${formatPrice(discountAmount)}"
        binding.tvSavedHint.text = "已省${formatPrice(discountAmount)}"
        updateTotalDisplay()
    }

    private fun setupInteractions() {
        binding.btnBack.setOnClickListener {
            Toast.makeText(this, "返回订单列表", Toast.LENGTH_SHORT).show()
        }

        binding.btnRefreshMap.setOnClickListener { view ->
            view.animate().rotationBy(360f).setDuration(450).start()
            riderProgress = (riderProgress + 0.08f).let { if (it > 0.94f) 0.62f else it }
            binding.deliveryMapView.setRiderProgress(riderProgress)
            val remainingMeters = ((1f - riderProgress) * 1650).toInt().coerceAtLeast(80)
            binding.tvDistanceHint.text = "距您 ${remainingMeters}m"
            Toast.makeText(this, "已更新骑手实时位置", Toast.LENGTH_SHORT).show()
        }

        binding.layoutTotalToggle.setOnClickListener {
            isFeeExpanded = !isFeeExpanded
            binding.layoutFeeBreakdown.visibility = if (isFeeExpanded) View.VISIBLE else View.GONE
            binding.ivFeeArrow.animate()
                .rotation(if (isFeeExpanded) 180f else 0f)
                .setDuration(200)
                .start()
            binding.tvToggleFeeText.text = if (isFeeExpanded) "收起明细" else "费用明细"
        }

        binding.btnCallRider.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("联系骑手王师傅")
                .setMessage("为保护您的隐私，将使用虚拟号码拨打：138****9024")
                .setPositiveButton("立即拨打") { _, _ ->
                    Toast.makeText(this, "正在呼叫骑手王师傅...", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("取消", null)
                .show()
        }

        binding.btnTipRider.setOnClickListener {
            val tipOptions = arrayOf("打赏 ¥2.0（辛苦了）", "打赏 ¥5.0（风雨无阻）", "打赏 ¥10.0（五星好评）")
            val tipValues = doubleArrayOf(2.0, 5.0, 10.0)
            AlertDialog.Builder(this)
                .setTitle("感谢骑手准时配送")
                .setItems(tipOptions) { _, which ->
                    currentTipAmount = tipValues[which]
                    binding.tvTipLabel.text = "已赏${formatPrice(currentTipAmount)}"
                    binding.rowRiderTip.visibility = View.VISIBLE
                    binding.tvTipFee.text = formatPrice(currentTipAmount)
                    updateTotalDisplay()
                    Toast.makeText(
                        this,
                        "已向王师傅打赏 ${formatPrice(currentTipAmount)}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .setNegativeButton("取消", null)
                .show()
        }
    }

    private fun startLiveTrackingTimer() {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(remainingSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingSeconds = millisUntilFinished / 1000L
                updateCountdownText()
            }

            override fun onFinish() {
                remainingSeconds = 0L
                binding.tvOrderStatusTitle.text = "订单已送达"
                binding.tvEtaCountdown.text = "已于 12:18 准时送达"
                binding.tvDistanceHint.text = "已放至指定位置"
                binding.deliveryMapView.setRiderProgress(0.96f)
                updateStepProgress(activeStep = 4)
            }
        }.start()
    }

    private fun updateCountdownText() {
        val mins = remainingSeconds / 60
        val secs = remainingSeconds % 60
        binding.tvEtaCountdown.text = String.format(
            Locale.getDefault(),
            "预计 12:18 送达 · 剩 %02d 分 %02d 秒",
            mins,
            secs
        )
        val remainingMeters = ((1f - riderProgress) * 1650).toInt().coerceAtLeast(80)
        binding.tvDistanceHint.text = "距您 ${remainingMeters}m"
    }

    private fun updateStepProgress(activeStep: Int) {
        val activeColor = ContextCompat.getColor(this, R.color.brand_orange)
        val inactiveColor = ContextCompat.getColor(this, R.color.divider_line)
        val textActive = ContextCompat.getColor(this, R.color.brand_orange)
        val textDone = ContextCompat.getColor(this, R.color.text_secondary)
        val textPending = ContextCompat.getColor(this, R.color.text_muted)

        binding.lineStep1Bg.setBackgroundColor(if (activeStep >= 2) activeColor else inactiveColor)
        binding.lineStep2Bg.setBackgroundColor(if (activeStep >= 3) activeColor else inactiveColor)
        binding.lineStep3Bg.setBackgroundColor(if (activeStep >= 4) activeColor else inactiveColor)

        binding.dotStep4.setBackgroundResource(
            if (activeStep >= 4) R.drawable.bg_rider_avatar else R.drawable.bg_circle_translucent
        )

        binding.tvStep1.setTextColor(textDone)
        binding.tvStep2.setTextColor(textDone)
        binding.tvStep3.setTextColor(if (activeStep == 3) textActive else textDone)
        binding.tvStep4.setTextColor(if (activeStep == 4) textActive else textPending)
    }

    private fun updateTotalDisplay() {
        val finalTotal = baseTotalAmount + currentTipAmount
        binding.tvActualTotal.text = formatPrice(finalTotal)
    }

    private fun formatPrice(value: Double): String {
        return String.format(Locale.getDefault(), "¥%.1f", value)
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }

    private class DishAdapter(
        private val items: List<DishItem>
    ) : RecyclerView.Adapter<DishAdapter.DishViewHolder>() {

        class DishViewHolder(val binding: ItemOrderDishBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DishViewHolder {
            val binding = ItemOrderDishBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return DishViewHolder(binding)
        }

        override fun onBindViewHolder(holder: DishViewHolder, position: Int) {
            val item = items[position]
            holder.binding.tvDishName.text = item.name
            holder.binding.tvDishSpec.text = item.spec
            holder.binding.tvDishQty.text = "x${item.quantity}"
            holder.binding.tvDishPrice.text = String.format(Locale.getDefault(), "¥%.1f", item.price)
        }

        override fun getItemCount(): Int = items.size
    }
}
```