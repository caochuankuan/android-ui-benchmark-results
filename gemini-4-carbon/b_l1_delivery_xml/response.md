### 设计思路简述

本页面围绕**“高效信息获取 + 缓解等待焦虑”**的核心体验目标，采用明亮现代的卡片式分层架构：以温暖活力的珊瑚橙（`#FF5722`）作为品牌主色高亮核心进度与预计送达倒计时，搭配清新的浅灰蓝定制地图底色与翡翠绿安全服务标签，构建清晰舒适的视觉节奏。布局顶部采用沉浸式自定义 `DeliveryMapView` 实时绘制城市街区、公园水系、贝塞尔配送轨迹弧线及带呼吸光晕的骑手动态标记，并通过顶部微叠卡片（`-24dp` 视觉衔接）自然过渡到核心订单状态区。交互层面支持点击顶部“模拟推进状态”或进度节点实时联动地图骑手位移与倒计时文案，骑手卡片内嵌免跳转快捷打赏面板，餐品卡片支持带旋转箭头动效的费用明细平滑展开与收起。

---

### 1. `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 品牌主色系 -->
    <color name="brand_orange">#FF5722</color>
    <color name="brand_orange_dark">#E64A19</color>
    <color name="brand_orange_soft">#FFF1EC</color>
    <color name="brand_orange_stroke">#FFD2C2</color>

    <!-- 页面背景与卡片表面 -->
    <color name="bg_page">#F4F6F9</color>
    <color name="surface_card">#FFFFFF</color>
    <color name="surface_subtle">#F8FAFC</color>
    <color name="surface_translucent">#EBFFFFFF</color>
    <color name="surface_dark_pill">#CC1E293B</color>

    <!-- 文本层级 -->
    <color name="text_primary">#111827</color>
    <color name="text_secondary">#4B5563</color>
    <color name="text_tertiary">#9CA3AF</color>
    <color name="text_white">#FFFFFF</color>

    <!-- 语义辅助色 -->
    <color name="accent_green">#10B981</color>
    <color name="accent_green_soft">#ECFDF5</color>
    <color name="accent_amber">#F59E0B</color>
    <color name="accent_amber_soft">#FFFBEB</color>

    <!-- 线条与占位 -->
    <color name="divider_line">#EEF2F6</color>
    <color name="progress_inactive">#E2E8F0</color>
    <color name="outline_gray">#CBD5E1</color>

    <!-- 地图绘制专用色 -->
    <color name="map_land">#EAEFF5</color>
    <color name="map_park">#DCFCE7</color>
    <color name="map_water">#DBEAFE</color>
    <color name="map_road_main">#FFFFFF</color>
    <color name="map_road_casing">#DDE5ED</color>
    <color name="map_merchant_pin">#1E293B</color>
</resources>
```

---

### 2. `res/drawable/*.xml`

#### `res/drawable/bg_card_surface.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_card" />
    <corners android:radius="20dp" />
    <stroke
        android:width="1dp"
        android:color="#EDF2F7" />
</shape>
```

#### `res/drawable/bg_circle_translucent.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#22000000">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/surface_translucent" />
            <stroke
                android:width="1dp"
                android:color="#1A000000" />
        </shape>
    </item>
</ripple>
```

#### `res/drawable/bg_floating_sim_btn.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#33FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_dark_pill" />
            <corners android:radius="999dp" />
        </shape>
    </item>
</ripple>
```

#### `res/drawable/bg_eta_badge.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_orange_soft" />
    <corners android:radius="10dp" />
    <stroke
        android:width="1dp"
        android:color="@color/brand_orange_stroke" />
</shape>
```

#### `res/drawable/bg_tag_green.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/accent_green_soft" />
    <corners android:radius="6dp" />
</shape>
```

#### `res/drawable/bg_tag_amber.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/accent_amber_soft" />
    <corners android:radius="6dp" />
</shape>
```

#### `res/drawable/bg_btn_outline_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#1AFF5722">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_card" />
            <corners android:radius="999dp" />
            <stroke
                android:width="1dp"
                android:color="@color/outline_gray" />
        </shape>
    </item>
</ripple>
```

#### `res/drawable/bg_btn_primary_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#33FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="0"
                android:endColor="#FF7043"
                android:startColor="@color/brand_orange" />
            <corners android:radius="999dp" />
        </shape>
    </item>
</ripple>
```

#### `res/drawable/bg_tip_chip_normal.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_card" />
    <corners android:radius="10dp" />
    <stroke
        android:width="1dp"
        android:color="@color/outline_gray" />
</shape>
```

#### `res/drawable/bg_tip_chip_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_orange_soft" />
    <corners android:radius="10dp" />
    <stroke
        android:width="1.5dp"
        android:color="@color/brand_orange" />
</shape>
```

#### `res/drawable/bg_food_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFF7ED" />
    <corners android:radius="12dp" />
    <stroke
        android:width="1dp"
        android:color="#FFEDD5" />
</shape>
```

#### `res/drawable/bg_fee_detail_box.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_subtle" />
    <corners android:radius="12dp" />
</shape>
```

#### `res/drawable/bg_step_dot_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/brand_orange" />
    <stroke
        android:width="3dp"
        android:color="@color/brand_orange_soft" />
</shape>
```

#### `res/drawable/bg_step_dot_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/progress_inactive" />
</shape>
```

#### `res/drawable/ic_arrow_back.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M15,19L8,12L15,5"
        android:strokeWidth="2.2"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

#### `res/drawable/ic_headset.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M4,13V12C4,7.58 7.58,4 12,4C16.42,4 20,7.58 20,12V13M4,13C2.9,13 2,13.9 2,15V17C2,18.1 2.9,19 4,19H6V13H4ZM20,13C21.1,13 22,13.9 22,15V17C22,18.1 21.1,19 20,19H18V13H20ZM18,19C18,20.66 16.66,22 15,22H13"
        android:strokeWidth="1.9"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

#### `res/drawable/ic_phone_call.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M6.62,10.79C8.06,13.62 10.38,15.94 13.21,17.38L15.41,15.18C15.69,14.9 16.08,14.82 16.43,14.93C17.55,15.3 18.75,15.5 20,15.5C20.55,15.5 21,15.95 21,16.5V20C21,20.55 20.55,21 20,21C10.61,21 3,13.39 3,4C3,3.45 3.45,3 4,3H7.5C8.05,3 8.5,3.45 8.5,4C8.5,5.25 8.7,6.45 9.07,7.57C9.18,7.92 9.1,8.31 8.82,8.59L6.62,10.79Z" />
</vector>
```

#### `res/drawable/ic_gift_tip.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M20,12V21H4V12M2,7H22V12H2V7ZM12,21V7M12,7H7.5C6.12,7 5,5.88 5,4.5C5,3.12 6.12,2 7.5,2C10,2 12,7 12,7ZM12,7H16.5C17.88,7 19,5.88 19,4.5C19,3.12 17.88,2 16.5,2C14,2 12,7 12,7Z"
        android:strokeWidth="2"
        android:strokeColor="@color/brand_orange"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

#### `res/drawable/ic_chevron_down.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M6,9L12,15L18,9"
        android:strokeWidth="2.2"
        android:strokeColor="@color/text_secondary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

#### `res/drawable/ic_store.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M3,9L4.5,4H19.5L21,9M3,9C3,10.66 4.34,12 6,12C7.66,12 9,10.66 9,9M3,9V20H21V9M9,9C9,10.66 10.34,12 12,12C13.66,12 15,10.66 15,9M15,9C15,10.66 16.34,12 18,12C19.66,12 21,10.66 21,9M9,20V15H15V20"
        android:strokeWidth="1.8"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

#### `res/drawable/ic_rider_avatar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="52dp"
    android:height="52dp"
    android:viewportWidth="52"
    android:viewportHeight="52">
    <path
        android:fillColor="#FFF1EC"
        android:pathData="M26,26m-26,0a26,26 0,1 1,52 0a26,26 0,1 1,-52 0" />
    <!-- 骑手衣领 -->
    <path
        android:fillColor="#FF5722"
        android:pathData="M11,45C13,37 18.5,34 26,34C33.5,34 39,37 41,45Z" />
    <!-- 骑手脸部 -->
    <path
        android:fillColor="#FDBA8C"
        android:pathData="M26,23m-8.5,0a8.5,8.5 0,1 1,17 0a8.5,8.5 0,1 1,-17 0" />
    <!-- 骑手头盔 -->
    <path
        android:fillColor="#FF5722"
        android:pathData="M16.5,21C16.5,14.5 20.8,10.5 26,10.5C31.2,10.5 35.5,14.5 35.5,21H16.5Z" />
    <path
        android:fillColor="#1E293B"
        android:pathData="M15.5,20H36.5V22.5H15.5Z" />
    <!-- 微笑眼睛 -->
    <path
        android:fillColor="#1E293B"
        android:pathData="M23,24.5m-1.2,0a1.2,1.2 0,1 1,2.4 0a1.2,1.2 0,1 1,-2.4 0" />
    <path
        android:fillColor="#1E293B"
        android:pathData="M29,24.5m-1.2,0a1.2,1.2 0,1 1,2.4 0a1.2,1.2 0,1 1,-2.4 0" />
    <path
        android:fillColor="#00000000"
        android:pathData="M23.5,27.8Q26,29.8 28.5,27.8"
        android:strokeWidth="1.4"
        android:strokeColor="#9A3412"
        android:strokeLineCap="round" />
</vector>
```

#### `res/drawable/ic_food_bowl.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FF8A65"
        android:pathData="M4,12H20C20,16.42 16.42,20 12,20C7.58,20 4,16.42 4,12Z" />
    <path
        android:fillColor="#FF5722"
        android:pathData="M8,20H16V21.5H8Z" />
    <path
        android:fillColor="#00000000"
        android:pathData="M9,6C9,7.5 10,7.5 10,9M13,5C13,6.5 14,6.5 14,8M17,6.5C17,7.8 17.8,7.8 17.8,9"
        android:strokeWidth="1.6"
        android:strokeColor="#F59E0B"
        android:strokeLineCap="round" />
</vector>
```

---

### 3. `res/layout/item_food_order.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:paddingVertical="9dp">

    <!-- 餐品缩略图占位 -->
    <FrameLayout
        android:id="@+id/fl_food_thumb"
        android:layout_width="52dp"
        android:layout_height="52dp"
        android:background="@drawable/bg_food_thumb"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/iv_food_icon"
            android:layout_width="28dp"
            android:layout_height="28dp"
            android:layout_gravity="center"
            android:contentDescription="餐品图标"
            android:src="@drawable/ic_food_bowl" />
    </FrameLayout>

    <!-- 餐品名称 -->
    <TextView
        android:id="@+id/tv_food_name"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="12dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tv_food_price"
        app:layout_constraintStart_toEndOf="@id/fl_food_thumb"
        app:layout_constraintTop_toTopOf="@id/fl_food_thumb"
        tools:text="招牌厚切安格斯炙烤牛排饭" />

    <!-- 餐品规格 -->
    <TextView
        android:id="@+id/tv_food_spec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_tertiary"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="@id/tv_food_name"
        app:layout_constraintStart_toStartOf="@id/tv_food_name"
        app:layout_constraintTop_toBottomOf="@id/tv_food_name"
        tools:text="大份 · 加流心温泉蛋 · 微辣" />

    <!-- 数量 -->
    <TextView
        android:id="@+id/tv_food_count"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintStart_toStartOf="@id/tv_food_name"
        app:layout_constraintTop_toBottomOf="@id/tv_food_spec"
        tools:text="x1" />

    <!-- 单价 -->
    <TextView
        android:id="@+id/tv_food_price"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tv_food_name"
        tools:text="¥38.00" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### 4. `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scroll_root"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:overScrollMode="never"
        android:paddingBottom="28dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content">

            <!-- 1. 顶部实时配送模拟地图区域 -->
            <com.example.deliverytracker.DeliveryMapView
                android:id="@+id/delivery_map_view"
                android:layout_width="0dp"
                android:layout_height="290dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <!-- 地图右上角：模拟状态推进胶囊按钮 -->
            <TextView
                android:id="@+id/btn_simulate_step"
                android:layout_width="wrap_content"
                android:layout_height="32dp"
                android:layout_marginEnd="16dp"
                android:layout_marginBottom="36dp"
                android:background="@drawable/bg_floating_sim_btn"
                android:gravity="center"
                android:paddingHorizontal="14dp"
                android:text="模拟推进进度 ▸"
                android:textColor="@color/text_white"
                android:textSize="12sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="@id/delivery_map_view"
                app:layout_constraintEnd_toEndOf="parent" />

            <!-- 2. 订单状态核心卡片（向上微叠在地图底部） -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_order_status"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="14dp"
                android:layout_marginTop="-24dp"
                android:background="@drawable/bg_card_surface"
                android:elevation="3dp"
                android:padding="18dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/delivery_map_view">

                <!-- 当前配送主状态 -->
                <TextView
                    android:id="@+id/tv_order_status"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="8dp"
                    android:text="骑手正在火速配送中"
                    android:textColor="@color/text_primary"
                    android:textSize="20sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toStartOf="@id/ll_eta_badge"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <!-- 辅助说明文案 -->
                <TextView
                    android:id="@+id/tv_status_desc"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:layout_marginEnd="8dp"
                    android:text="由美团专送提供准时保障，超时自动赔付"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintEnd_toStartOf="@id/ll_eta_badge"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_order_status" />

                <!-- 右侧预计送达高亮倒计时徽章 -->
                <LinearLayout
                    android:id="@+id/ll_eta_badge"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_eta_badge"
                    android:gravity="center"
                    android:orientation="vertical"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="7dp"
                    app:layout_constraintBottom_toBottomOf="@id/tv_status_desc"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tv_order_status">

                    <TextView
                        android:id="@+id/tv_eta_label"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="预计送达"
                        android:textColor="@color/brand_orange"
                        android:textSize="10sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tv_eta_countdown"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="1dp"
                        android:text="12:48 (11分)"
                        android:textColor="@color/brand_orange"
                        android:textSize="14sp"
                        android:textStyle="bold"
                        tools:text="12:48 (11分)" />
                </LinearLayout>

                <View
                    android:id="@+id/divider_status"
                    android:layout_width="0dp"
                    android:layout_height="1dp"
                    android:layout_marginTop="16dp"
                    android:background="@color/divider_line"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_status_desc" />

                <!-- 4 段式订单进度条（支持点击任意节点切换预览） -->
                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/cl_progress_stepper"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/divider_status">

                    <!-- 连接线 1-2 -->
                    <View
                        android:id="@+id/line_step_1_2"
                        android:layout_width="0dp"
                        android:layout_height="3dp"
                        android:background="@color/brand_orange"
                        app:layout_constraintBottom_toBottomOf="@id/node_step_1"
                        app:layout_constraintEnd_toStartOf="@id/node_step_2"
                        app:layout_constraintStart_toEndOf="@id/node_step_1"
                        app:layout_constraintTop_toTopOf="@id/node_step_1" />

                    <!-- 连接线 2-3 -->
                    <View
                        android:id="@+id/line_step_2_3"
                        android:layout_width="0dp"
                        android:layout_height="3dp"
                        android:background="@color/brand_orange"
                        app:layout_constraintBottom_toBottomOf="@id/node_step_1"
                        app:layout_constraintEnd_toStartOf="@id/node_step_3"
                        app:layout_constraintStart_toEndOf="@id/node_step_2"
                        app:layout_constraintTop_toTopOf="@id/node_step_1" />

                    <!-- 连接线 3-4 -->
                    <View
                        android:id="@+id/line_step_3_4"
                        android:layout_width="0dp"
                        android:layout_height="3dp"
                        android:background="@color/progress_inactive"
                        app:layout_constraintBottom_toBottomOf="@id/node_step_1"
                        app:layout_constraintEnd_toStartOf="@id/node_step_4"
                        app:layout_constraintStart_toEndOf="@id/node_step_3"
                        app:layout_constraintTop_toTopOf="@id/node_step_1" />

                    <!-- 节点 1 -->
                    <View
                        android:id="@+id/node_step_1"
                        android:layout_width="14dp"
                        android:layout_height="14dp"
                        android:background="@drawable/bg_step_dot_active"
                        app:layout_constraintEnd_toStartOf="@id/node_step_2"
                        app:layout_constraintHorizontal_chainStyle="spread_inside"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <!-- 节点 2 -->
                    <View
                        android:id="@+id/node_step_2"
                        android:layout_width="14dp"
                        android:layout_height="14dp"
                        android:background="@drawable/bg_step_dot_active"
                        app:layout_constraintBottom_toBottomOf="@id/node_step_1"
                        app:layout_constraintEnd_toStartOf="@id/node_step_3"
                        app:layout_constraintStart_toEndOf="@id/node_step_1"
                        app:layout_constraintTop_toTopOf="@id/node_step_1" />

                    <!-- 节点 3 -->
                    <View
                        android:id="@+id/node_step_3"
                        android:layout_width="16dp"
                        android:layout_height="16dp"
                        android:background="@drawable/bg_step_dot_active"
                        app:layout_constraintBottom_toBottomOf="@id/node_step_1"
                        app:layout_constraintEnd_toStartOf="@id/node_step_4"
                        app:layout_constraintStart_toEndOf="@id/node_step_2"
                        app:layout_constraintTop_toTopOf="@id/node_step_1" />

                    <!-- 节点 4 -->
                    <View
                        android:id="@+id/node_step_4"
                        android:layout_width="14dp"
                        android:layout_height="14dp"
                        android:background="@drawable/bg_step_dot_inactive"
                        app:layout_constraintBottom_toBottomOf="@id/node_step_1"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintStart_toEndOf="@id/node_step_3"
                        app:layout_constraintTop_toTopOf="@id/node_step_1" />

                    <!-- 4 段式文字标签 -->
                    <TextView
                        android:id="@+id/tv_step_1"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:paddingVertical="2dp"
                        android:text="已下单"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/node_step_1" />

                    <TextView
                        android:id="@+id/tv_step_2"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:paddingVertical="2dp"
                        android:text="商家备餐"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp"
                        app:layout_constraintEnd_toEndOf="@id/node_step_2"
                        app:layout_constraintStart_toStartOf="@id/node_step_2"
                        app:layout_constraintTop_toTopOf="@id/tv_step_1" />

                    <TextView
                        android:id="@+id/tv_step_3"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:paddingVertical="2dp"
                        android:text="配送中"
                        android:textColor="@color/brand_orange"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        app:layout_constraintEnd_toEndOf="@id/node_step_3"
                        app:layout_constraintStart_toStartOf="@id/node_step_3"
                        app:layout_constraintTop_toTopOf="@id/tv_step_1" />

                    <TextView
                        android:id="@+id/tv_step_4"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:paddingVertical="2dp"
                        android:text="已送达"
                        android:textColor="@color/text_tertiary"
                        android:textSize="12sp"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="@id/tv_step_1" />
                </androidx.constraintlayout.widget.ConstraintLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 3. 骑手信息卡片 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_rider_info"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="14dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card_surface"
                android:elevation="2dp"
                android:padding="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/card_order_status">

                <ImageView
                    android:id="@+id/iv_rider_avatar"
                    android:layout_width="50dp"
                    android:layout_height="50dp"
                    android:contentDescription="骑手头像"
                    android:src="@drawable/ic_rider_avatar"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tv_rider_name"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="12dp"
                    android:text="林晓峰"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toEndOf="@id/iv_rider_avatar"
                    app:layout_constraintTop_toTopOf="@id/iv_rider_avatar" />

                <!-- 评分标签 -->
                <TextView
                    android:id="@+id/tv_rider_rating"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:background="@drawable/bg_tag_amber"
                    android:paddingHorizontal="6dp"
                    android:paddingVertical="2dp"
                    android:text="★ 4.9 超赞骑手"
                    android:textColor="@color/accent_amber"
                    android:textSize="11sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/tv_rider_name"
                    app:layout_constraintStart_toEndOf="@id/tv_rider_name"
                    app:layout_constraintTop_toTopOf="@id/tv_rider_name" />

                <!-- 准时率与健康标签 -->
                <TextView
                    android:id="@+id/tv_rider_safety_tag"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:background="@drawable/bg_tag_green"
                    android:paddingHorizontal="7dp"
                    android:paddingVertical="2dp"
                    android:text="准时率 99.6% · 餐箱已消毒"
                    android:textColor="@color/accent_green"
                    android:textSize="11sp"
                    app:layout_constraintStart_toStartOf="@id/tv_rider_name"
                    app:layout_constraintTop_toBottomOf="@id/tv_rider_name" />

                <!-- 快捷操作按钮行：打赏 + 联系骑手 -->
                <LinearLayout
                    android:id="@+id/ll_rider_actions"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:orientation="horizontal"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/iv_rider_avatar">

                    <LinearLayout
                        android:id="@+id/btn_tip_rider"
                        android:layout_width="0dp"
                        android:layout_height="38dp"
                        android:layout_marginEnd="10dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_btn_outline_pill"
                        android:gravity="center"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="15dp"
                            android:layout_height="15dp"
                            android:contentDescription="打赏"
                            android:src="@drawable/ic_gift_tip" />

                        <TextView
                            android:id="@+id/tv_tip_btn_label"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="6dp"
                            android:text="打赏骑手"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/btn_call_rider"
                        android:layout_width="0dp"
                        android:layout_height="38dp"
                        android:layout_weight="1.2"
                        android:background="@drawable/bg_btn_primary_pill"
                        android:gravity="center"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="15dp"
                            android:layout_height="15dp"
                            android:contentDescription="联系骑手"
                            android:src="@drawable/ic_phone_call" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="6dp"
                            android:text="联系骑手"
                            android:textColor="@color/text_white"
                            android:textSize="13sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </LinearLayout>

                <!-- 内嵌快捷打赏选择面板（默认折叠） -->
                <LinearLayout
                    android:id="@+id/ll_tip_selector"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:background="@drawable/bg_fee_detail_box"
                    android:orientation="vertical"
                    android:padding="12dp"
                    android:visibility="gone"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/ll_rider_actions"
                    tools:visibility="visible">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="温暖鼓励，金额将 100% 转入骑手钱包"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/chip_tip_2"
                            android:layout_width="0dp"
                            android:layout_height="34dp"
                            android:layout_marginEnd="8dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_tip_chip_selected"
                            android:gravity="center"
                            android:text="¥2"
                            android:textColor="@color/brand_orange"
                            android:textSize="13sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/chip_tip_5"
                            android:layout_width="0dp"
                            android:layout_height="34dp"
                            android:layout_marginEnd="8dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_tip_chip_normal"
                            android:gravity="center"
                            android:text="¥5"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/chip_tip_8"
                            android:layout_width="0dp"
                            android:layout_height="34dp"
                            android:layout_marginEnd="10dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_tip_chip_normal"
                            android:gravity="center"
                            android:text="¥8"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/btn_confirm_tip"
                            android:layout_width="wrap_content"
                            android:layout_height="34dp"
                            android:background="@drawable/bg_btn_primary_pill"
                            android:gravity="center"
                            android:paddingHorizontal="16dp"
                            android:text="确认打赏"
                            android:textColor="@color/text_white"
                            android:textSize="12sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 4. 餐品明细与费用卡片 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_food_details"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="14dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card_surface"
                android:elevation="2dp"
                android:padding="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/card_rider_info">

                <!-- 店铺头部 -->
                <ImageView
                    android:id="@+id/iv_store_icon"
                    android:layout_width="20dp"
                    android:layout_height="20dp"
                    android:contentDescription="店铺图标"
                    android:src="@drawable/ic_store"
                    app:layout_constraintBottom_toBottomOf="@id/tv_store_name"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tv_store_name" />

                <TextView
                    android:id="@+id/tv_store_name"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:ellipsize="end"
                    android:maxLines="1"
                    android:text="炙味炭火烧肉饭（科技园旗舰店）"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/iv_store_icon"
                    app:layout_constraintTop_toTopOf="parent" />

                <View
                    android:id="@+id/divider_store"
                    android:layout_width="0dp"
                    android:layout_height="1dp"
                    android:layout_marginTop="12dp"
                    android:background="@color/divider_line"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_store_name" />

                <!-- 4 道餐品动态列表容器 -->
                <LinearLayout
                    android:id="@+id/ll_food_list"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:orientation="vertical"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/divider_store" />

                <View
                    android:id="@+id/divider_fees"
                    android:layout_width="0dp"
                    android:layout_height="1dp"
                    android:layout_marginTop="6dp"
                    android:background="@color/divider_line"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/ll_food_list" />

                <!-- 基础配送费常驻行 -->
                <TextView
                    android:id="@+id/tv_delivery_fee_label"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:text="准时达配送费"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/divider_fees" />

                <TextView
                    android:id="@+id/tv_delivery_fee_brief"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="¥3.50"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp"
                    app:layout_constraintBottom_toBottomOf="@id/tv_delivery_fee_label"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tv_delivery_fee_label" />

                <!-- 展开/收起详细费用触发器 -->
                <LinearLayout
                    android:id="@+id/ll_fee_toggle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingVertical="4dp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_delivery_fee_label">

                    <TextView
                        android:id="@+id/tv_fee_toggle_text"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="展开完整费用与优惠明细"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <ImageView
                        android:id="@+id/iv_fee_chevron"
                        android:layout_width="15dp"
                        android:layout_height="15dp"
                        android:layout_marginStart="4dp"
                        android:contentDescription="展开箭头"
                        android:src="@drawable/ic_chevron_down" />
                </LinearLayout>

                <!-- 可展开的详细费用明细面板 -->
                <LinearLayout
                    android:id="@+id/ll_fee_detail_container"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:background="@drawable/bg_fee_detail_box"
                    android:orientation="vertical"
                    android:padding="12dp"
                    android:visibility="gone"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/ll_fee_toggle"
                    tools:visibility="visible">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="餐品小计（共4件）"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tv_detail_subtotal"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥92.50"
                            android:textColor="@color/text_primary"
                            android:textSize="12sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="7dp"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="环保保温打包费"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tv_detail_pack_fee"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥2.00"
                            android:textColor="@color/text_primary"
                            android:textSize="12sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="7dp"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="店铺满减优惠"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tv_detail_store_promo"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="-¥12.00"
                            android:textColor="@color/brand_orange"
                            android:textSize="12sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="7dp"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="尊享会员无门槛红包"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tv_detail_vip_coupon"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="-¥5.00"
                            android:textColor="@color/brand_orange"
                            android:textSize="12sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/ll_detail_tip_row"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="7dp"
                        android:orientation="horizontal"
                        android:visibility="gone">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="骑手暖心打赏"
                            android:textColor="@color/text_secondary"
                            android:textSize="12sp" />

                        <TextView
                            android:id="@+id/tv_detail_tip_amount"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥0.00"
                            android:textColor="@color/text_primary"
                            android:textSize="12sp" />
                    </LinearLayout>
                </LinearLayout>

                <View
                    android:id="@+id/divider_total"
                    android:layout_width="0dp"
                    android:layout_height="1dp"
                    android:layout_marginTop="12dp"
                    android:background="@color/divider_line"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/ll_fee_detail_container" />

                <!-- 底部实付总计栏 -->
                <TextView
                    android:id="@+id/tv_discount_summary"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="已优惠 ¥17.00"
                    android:textColor="@color/brand_orange"
                    android:textSize="12sp"
                    app:layout_constraintBottom_toBottomOf="@id/tv_total_paid"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tv_total_paid" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="4dp"
                    android:text="实付"
                    android:textColor="@color/text_primary"
                    android:textSize="13sp"
                    app:layout_constraintBaseline_toBaselineOf="@id/tv_total_paid"
                    app:layout_constraintEnd_toStartOf="@id/tv_total_paid" />

                <TextView
                    android:id="@+id/tv_total_paid"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:text="¥81.00"
                    android:textColor="@color/text_primary"
                    android:textSize="20sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/divider_total" />

                <!-- 订单编号信息 -->
                <TextView
                    android:id="@+id/tv_order_meta"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:text="订单编号：2026120188392041  ·  在线支付"
                    android:textColor="@color/text_tertiary"
                    android:textSize="11sp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_total_paid" />

            </androidx.constraintlayout.widget.ConstraintLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>

    <!-- 顶部悬浮导航栏（返回 & 客服） -->
    <ImageButton
        android:id="@+id/btn_back"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginStart="16dp"
        android:layout_marginTop="16dp"
        android:background="@drawable/bg_circle_translucent"
        android:contentDescription="返回"
        android:elevation="4dp"
        android:src="@drawable/ic_arrow_back"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <ImageButton
        android:id="@+id/btn_customer_service"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginTop="16dp"
        android:layout_marginEnd="16dp"
        android:background="@drawable/bg_circle_translucent"
        android:contentDescription="联系客服"
        android:elevation="4dp"
        android:src="@drawable/ic_headset"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### 5. `DeliveryMapView.kt`（自定义实时配送路径地图 View）

> 文件路径建议：`app/src/main/java/com/example/deliverytracker/DeliveryMapView.kt`

```kotlin
package com.example.deliverytracker

import android.animation.ValueAnimator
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
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var riderProgress: Float = 0.62f
    private var pulseFraction: Float = 0f
    private var statusTagText: String = "距您 850m"

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val parkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_park)
        style = Paint.Style.FILL
    }
    private val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_water)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val roadCasingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_road_casing)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val roadMainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_road_main)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val routeRemainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFAB91")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(16f, 12f), 0f)
    }
    private val routeDonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_orange)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val waterPath = Path()
    private val parkPath = Path()
    private val fullRoutePath = Path()
    private val activeRoutePath = Path()
    private val pathMeasure = PathMeasure()
    private val posBuffer = FloatArray(2)
    private val bubbleRect = RectF()

    private var progressAnimator: ValueAnimator? = null
    private val pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1600L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            pulseFraction = it.animatedValue as Float
            postInvalidateOnAnimation()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!pulseAnimator.isStarted) {
            pulseAnimator.start()
        }
    }

    override fun onDetachedFromWindow() {
        pulseAnimator.cancel()
        progressAnimator?.cancel()
        super.onDetachedFromWindow()
    }

    fun updateDeliveryState(targetProgress: Float, bubbleLabel: String) {
        statusTagText = bubbleLabel
        progressAnimator?.cancel()
        progressAnimator = ValueAnimator.ofFloat(riderProgress, targetProgress.coerceIn(0f, 1f)).apply {
            duration = 650L
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                riderProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return

        bgPaint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            ContextCompat.getColor(context, R.color.map_land),
            Color.parseColor("#E2E8F0"),
            Shader.TileMode.CLAMP
        )

        val dp = resources.displayMetrics.density
        waterPaint.strokeWidth = 22f * dp
        roadCasingPaint.strokeWidth = 14f * dp
        roadMainPaint.strokeWidth = 11f * dp
        routeRemainPaint.strokeWidth = 4.5f * dp
        routeDonePaint.strokeWidth = 5f * dp

        // 城市公园绿地多边形
        parkPath.reset()
        parkPath.moveTo(w * 0.56f, h * 0.08f)
        parkPath.lineTo(w * 0.88f, h * 0.14f)
        parkPath.lineTo(w * 0.82f, h * 0.42f)
        parkPath.lineTo(w * 0.52f, h * 0.35f)
        parkPath.close()

        // 景观河道曲线
        waterPath.reset()
        waterPath.moveTo(-w * 0.05f, h * 0.78f)
        waterPath.cubicTo(w * 0.30f, h * 0.55f, w * 0.62f, h * 0.92f, w * 1.05f, h * 0.64f)

        // 商家起点 -> 用户终点 配送弧线
        val startX = w * 0.17f
        val startY = h * 0.58f
        val endX = w * 0.83f
        val endY = h * 0.44f
        fullRoutePath.reset()
        fullRoutePath.moveTo(startX, startY)
        fullRoutePath.cubicTo(
            w * 0.36f, h * 0.24f,
            w * 0.64f, h * 0.26f,
            endX, endY
        )
        pathMeasure.setPath(fullRoutePath, false)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val dp = resources.displayMetrics.density
        val sp = resources.displayMetrics.scaledDensity

        // 1. 地图底色、绿地与河道
        canvas.drawRect(0f, 0f, w, h, bgPaint)
        canvas.drawPath(parkPath, parkPaint)
        canvas.drawPath(waterPath, waterPaint)

        // 2. 模拟街区主干道与次干道网格
        drawStreet(canvas, -20f, h * 0.32f, w + 20f, h * 0.22f)
        drawStreet(canvas, -20f, h * 0.64f, w + 20f, h * 0.52f)
        drawStreet(canvas, w * 0.24f, -20f, w * 0.16f, h + 20f)
        drawStreet(canvas, w * 0.54f, -20f, w * 0.62f, h + 20f)
        drawStreet(canvas, w * 0.82f, -20f, w * 0.86f, h + 20f)

        // 3. 配送路径（虚线总路径 + 实线已完成轨迹）
        canvas.drawPath(fullRoutePath, routeRemainPaint)

        val totalLen = pathMeasure.length
        activeRoutePath.reset()
        if (totalLen > 0f) {
            pathMeasure.getSegment(0f, totalLen * riderProgress, activeRoutePath, true)
            canvas.drawPath(activeRoutePath, routeDonePaint)
        }

        // 4. 商家起点标记（商）
        pathMeasure.getPosTan(0f, posBuffer, null)
        drawEndpointPin(
            canvas = canvas,
            cx = posBuffer[0],
            cy = posBuffer[1],
            label = "商",
            bgColor = ContextCompat.getColor(context, R.color.map_merchant_pin),
            dp = dp,
            sp = sp
        )

        // 5. 用户终点标记（家）
        pathMeasure.getPosTan(totalLen, posBuffer, null)
        drawEndpointPin(
            canvas = canvas,
            cx = posBuffer[0],
            cy = posBuffer[1],
            label = "家",
            bgColor = ContextCompat.getColor(context, R.color.accent_green),
            dp = dp,
            sp = sp
        )

        // 6. 骑手实时位置动态光晕与悬浮气泡
        pathMeasure.getPosTan(totalLen * riderProgress, posBuffer, null)
        val riderX = posBuffer[0]
        val riderY = posBuffer[1]

        // 呼吸扩散圈
        val maxHaloRadius = 26f * dp
        markerPaint.style = Paint.Style.FILL
        markerPaint.color = ContextCompat.getColor(context, R.color.brand_orange)
        markerPaint.alpha = ((1f - pulseFraction) * 95).toInt()
        canvas.drawCircle(riderX, riderY, 10f * dp + maxHaloRadius * pulseFraction, markerPaint)

        // 骑手圆章主体
        markerPaint.alpha = 255
        markerPaint.color = Color.WHITE
        canvas.drawCircle(riderX, riderY, 14f * dp, markerPaint)
        markerPaint.color = ContextCompat.getColor(context, R.color.brand_orange)
        canvas.drawCircle(riderX, riderY, 11f * dp, markerPaint)

        textPaint.color = Color.WHITE
        textPaint.textSize = 10.5f * sp
        val fontMetrics = textPaint.fontMetrics
        val textCenterOffset = (fontMetrics.descent - fontMetrics.ascent) / 2 - fontMetrics.descent
        canvas.drawText("骑", riderX, riderY + textCenterOffset, textPaint)

        // 骑手上方距离/状态悬浮胶囊气泡
        textPaint.textSize = 11.5f * sp
        val labelWidth = textPaint.measureText(statusTagText) + 22f * dp
        val labelHeight = 26f * dp
        val bubbleBottom = riderY - 19f * dp
        bubbleRect.set(
            riderX - labelWidth / 2f,
            bubbleBottom - labelHeight,
            riderX + labelWidth / 2f,
            bubbleBottom
        )

        markerPaint.color = Color.parseColor("#E6111827")
        canvas.drawRoundRect(bubbleRect, 13f * dp, 13f * dp, markerPaint)

        textPaint.color = Color.WHITE
        val bubbleTextY = bubbleRect.centerY() + textCenterOffset
        canvas.drawText(statusTagText, bubbleRect.centerX(), bubbleTextY, textPaint)
    }

    private fun drawStreet(canvas: Canvas, x1: Float, y1: Float, x2: Float, y2: Float) {
        canvas.drawLine(x1, y1, x2, y2, roadCasingPaint)
        canvas.drawLine(x1, y1, x2, y2, roadMainPaint)
    }

    private fun drawEndpointPin(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        label: String,
        bgColor: Int,
        dp: Float,
        sp: Float
    ) {
        markerPaint.style = Paint.Style.FILL
        markerPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, 13.5f * dp, markerPaint)

        markerPaint.color = bgColor
        canvas.drawCircle(cx, cy, 11f * dp, markerPaint)

        textPaint.color = Color.WHITE
        textPaint.textSize = 10.5f * sp
        val fm = textPaint.fontMetrics
        val offset = (fm.descent - fm.ascent) / 2 - fm.descent
        canvas.drawText(label, cx, cy + offset, textPaint)
    }
}
```

---

### 6. `MainActivity.kt`

> 文件路径建议：`app/src/main/java/com/example/deliverytracker/MainActivity.kt`
> 请确保模块的 `build.gradle.kts` / `build.gradle` 中已开启 `buildFeatures { viewBinding = true }`。

```kotlin
package com.example.deliverytracker

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.example.deliverytracker.databinding.ActivityMainBinding
import com.example.deliverytracker.databinding.ItemFoodOrderBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var countdownTimer: CountDownTimer? = null

    data class FoodItem(
        val name: String,
        val spec: String,
        val count: Int,
        val unitPrice: Double,
        val iconTintHex: String
    )

    data class OrderStageConfig(
        val stageIndex: Int,
        val title: String,
        val subtitle: String,
        val etaBadgeTitle: String,
        val mapProgress: Float,
        val mapBubble: String,
        val remainingSeconds: Long
    )

    // 4 道精选餐品完整 Mock 数据
    private val mockFoods = listOf(
        FoodItem(
            name = "招牌厚切安格斯炙烤牛排饭",
            spec = "大份 · 加流心温泉蛋 · 微辣",
            count = 1,
            unitPrice = 38.00,
            iconTintHex = "#EA580C"
        ),
        FoodItem(
            name = "炭烤黑豚梅花肉双拼小食盒",
            spec = "标准份 · 秘制日式烧肉汁",
            count = 1,
            unitPrice = 26.00,
            iconTintHex = "#D97706"
        ),
        FoodItem(
            name = "柚子胡椒脆皮爆汁炸鸡块",
            spec = "5块装 · 附蜂蜜芥末酱",
            count = 1,
            unitPrice = 16.50,
            iconTintHex = "#F59E0B"
        ),
        FoodItem(
            name = "手捣香水柠檬鸭屎香冰茶",
            spec = "大杯 650ml · 少冰 · 五分糖",
            count = 1,
            unitPrice = 12.00,
            iconTintHex = "#10B981"
        )
    )

    // 4 段式订单实时追踪配置
    private val stageConfigs = listOf(
        OrderStageConfig(
            stageIndex = 0,
            title = "订单已提交，等待商家接单",
            subtitle = "系统已将订单推送至门店，马上为您安排制作",
            etaBadgeTitle = "预计送达",
            mapProgress = 0.04f,
            mapBubble = "等待商家接单",
            remainingSeconds = 24 * 60L
        ),
        OrderStageConfig(
            stageIndex = 1,
            title = "商家正在炭火现烤备餐中",
            subtitle = "骑手林晓峰已接单，正在赶往门店取餐",
            etaBadgeTitle = "预计送达",
            mapProgress = 0.22f,
            mapBubble = "骑手前往门店",
            remainingSeconds = 18 * 60L
        ),
        OrderStageConfig(
            stageIndex = 2,
            title = "骑手正在火速配送中",
            subtitle = "由专送提供准时保障，骑手距您仅剩 850m",
            etaBadgeTitle = "剩余时间",
            mapProgress = 0.65f,
            mapBubble = "距您 850m",
            remainingSeconds = 11 * 60L + 28L
        ),
        OrderStageConfig(
            stageIndex = 3,
            title = "餐品已准时送达，祝您用餐愉快",
            subtitle = "餐品已放置于您指定的门口取餐架，请及时享用",
            etaBadgeTitle = "送达状态",
            mapProgress = 1.0f,
            mapBubble = "已准时送达",
            remainingSeconds = 0L
        )
    )

    private var currentStageIndex = 2 // 默认展示“配送中”状态
    private var isFeeExpanded = false
    private var isTipPanelOpen = false
    private var selectedTipOption = 2
    private var confirmedTipAmount = 0.0

    // 基础账单数值
    private val packingFee = 2.00
    private val deliveryFee = 3.50
    private val storePromoDiscount = 12.00
    private val vipCouponDiscount = 5.00

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        renderFoodListAndPrices()
        setupStatusInteractions()
        setupRiderInteractions()
        setupFeeBreakdownToggle()
        setupTopBarButtons()

        // 初始化进入“配送中”状态
        applyOrderStage(currentStageIndex, animateMap = false)
    }

    private fun renderFoodListAndPrices() {
        binding.llFoodList.removeAllViews()
        var foodSubtotal = 0.0

        mockFoods.forEach { item ->
            foodSubtotal += item.unitPrice * item.count
            val itemBinding = ItemFoodOrderBinding.inflate(
                layoutInflater,
                binding.llFoodList,
                false
            )
            itemBinding.tvFoodName.text = item.name
            itemBinding.tvFoodSpec.text = item.spec
            itemBinding.tvFoodCount.text = "x${item.count}"
            itemBinding.tvFoodPrice.text = formatCurrency(item.unitPrice * item.count)
            ImageViewCompat.setImageTintList(
                itemBinding.ivFoodIcon,
                ColorStateList.valueOf(Color.parseColor(item.iconTintHex))
            )
            binding.llFoodList.addView(itemBinding.root)
        }

        updatePriceSummaryUI(foodSubtotal)
    }

    private fun updatePriceSummaryUI(foodSubtotal: Double) {
        val totalDiscount = storePromoDiscount + vipCouponDiscount
        val finalPaid = (foodSubtotal + packingFee + deliveryFee - totalDiscount + confirmedTipAmount)
            .coerceAtLeast(0.0)

        binding.tvDeliveryFeeBrief.text = formatCurrency(deliveryFee)
        binding.tvDetailSubtotal.text = formatCurrency(foodSubtotal)
        binding.tvDetailPackFee.text = formatCurrency(packingFee)
        binding.tvDetailStorePromo.text = "-${formatCurrency(storePromoDiscount)}"
        binding.tvDetailVipCoupon.text = "-${formatCurrency(vipCouponDiscount)}"
        binding.tvDiscountSummary.text = "已优惠 ${formatCurrency(totalDiscount)}"
        binding.tvTotalPaid.text = formatCurrency(finalPaid)

        if (confirmedTipAmount > 0) {
            binding.llDetailTipRow.visibility = View.VISIBLE
            binding.tvDetailTipAmount.text = formatCurrency(confirmedTipAmount)
        } else {
            binding.llDetailTipRow.visibility = View.GONE
        }
    }

    private fun setupStatusInteractions() {
        // 点击地图右下角胶囊循环推进订单阶段
        binding.btnSimulateStep.setOnClickListener {
            val nextStage = (currentStageIndex + 1) % stageConfigs.size
            applyOrderStage(nextStage, animateMap = true)
        }

        // 支持直接点击 4 段式进度节点快速预览对应状态
        val stepClickMapping = listOf(
            binding.nodeStep1 to 0,
            binding.tvStep1 to 0,
            binding.nodeStep2 to 1,
            binding.tvStep2 to 1,
            binding.nodeStep3 to 2,
            binding.tvStep3 to 2,
            binding.nodeStep4 to 3,
            binding.tvStep4 to 3
        )
        stepClickMapping.forEach { (view, targetStage) ->
            view.setOnClickListener {
                applyOrderStage(targetStage, animateMap = true)
            }
        }
    }

    private fun applyOrderStage(stageIndex: Int, animateMap: Boolean) {
        currentStageIndex = stageIndex
        val config = stageConfigs[stageIndex]

        binding.tvOrderStatus.text = config.title
        binding.tvStatusDesc.text = config.subtitle
        binding.tvEtaLabel.text = config.etaBadgeTitle

        if (animateMap) {
            binding.deliveryMapView.updateDeliveryState(config.mapProgress, config.mapBubble)
        } else {
            binding.deliveryMapView.post {
                binding.deliveryMapView.updateDeliveryState(config.mapProgress, config.mapBubble)
            }
        }

        updateStepperVisuals(stageIndex)
        startStageCountdown(config.remainingSeconds)
    }

    private fun updateStepperVisuals(activeIndex: Int) {
        val colorOrange = ContextCompat.getColor(this, R.color.brand_orange)
        val colorInactiveLine = ContextCompat.getColor(this, R.color.progress_inactive)
        val colorTextSecondary = ContextCompat.getColor(this, R.color.text_secondary)
        val colorTextTertiary = ContextCompat.getColor(this, R.color.text_tertiary)

        val nodes = listOf(
            binding.nodeStep1,
            binding.nodeStep2,
            binding.nodeStep3,
            binding.nodeStep4
        )
        val labels = listOf(
            binding.tvStep1,
            binding.tvStep2,
            binding.tvStep3,
            binding.tvStep4
        )
        val lines = listOf(
            binding.lineStep12,
            binding.lineStep23,
            binding.lineStep34
        )

        nodes.forEachIndexed { idx, node ->
            val reached = idx <= activeIndex
            node.setBackgroundResource(
                if (reached) R.drawable.bg_step_dot_active else R.drawable.bg_step_dot_inactive
            )
            node.scaleX = if (idx == activeIndex) 1.18f else 1.0f
            node.scaleY = if (idx == activeIndex) 1.18f else 1.0f
        }

        labels.forEachIndexed { idx, tv ->
            when {
                idx == activeIndex -> {
                    tv.setTextColor(colorOrange)
                    tv.paint.isFakeBoldText = true
                }
                idx < activeIndex -> {
                    tv.setTextColor(colorTextSecondary)
                    tv.paint.isFakeBoldText = false
                }
                else -> {
                    tv.setTextColor(colorTextTertiary)
                    tv.paint.isFakeBoldText = false
                }
            }
            tv.invalidate()
        }

        lines.forEachIndexed { idx, line ->
            line.setBackgroundColor(if (idx < activeIndex) colorOrange else colorInactiveLine)
        }
    }

    private fun startStageCountdown(seconds: Long) {
        countdownTimer?.cancel()
        if (seconds <= 0L) {
            binding.tvEtaCountdown.text = "12:46 已送达"
            return
        }

        countdownTimer = object : CountDownTimer(seconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSec = millisUntilFinished / 1000L
                val min = totalSec / 60L
                val sec = totalSec % 60L
                binding.tvEtaCountdown.text = String.format(
                    Locale.getDefault(),
                    "%02d分%02d秒",
                    min,
                    sec
                )
            }

            override fun onFinish() {
                binding.tvEtaCountdown.text = "即将送达"
            }
        }.start()
    }

    private fun setupRiderInteractions() {
        binding.btnCallRider.setOnClickListener {
            Toast.makeText(
                this,
                "正在通过隐私中间号呼叫骑手 林晓峰 (138****6921)...",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnTipRider.setOnClickListener {
            isTipPanelOpen = !isTipPanelOpen
            binding.llTipSelector.visibility = if (isTipPanelOpen) View.VISIBLE else View.GONE
        }

        val tipChips = listOf(
            binding.chipTip2 to 2,
            binding.chipTip5 to 5,
            binding.chipTip8 to 8
        )

        tipChips.forEach { (chipView, amount) ->
            chipView.setOnClickListener {
                selectedTipOption = amount
                updateTipChipSelection(tipChips)
            }
        }

        binding.btnConfirmTip.setOnClickListener {
            confirmedTipAmount += selectedTipOption.toDouble()
            isTipPanelOpen = false
            binding.llTipSelector.visibility = View.GONE
            binding.tvTipBtnLabel.text = "已打赏 ¥${confirmedTipAmount.toInt()}"
            binding.tvTipBtnLabel.setTextColor(ContextCompat.getColor(this, R.color.brand_orange))

            val foodSubtotal = mockFoods.sumOf { it.unitPrice * it.count }
            updatePriceSummaryUI(foodSubtotal)

            Toast.makeText(
                this,
                "感谢您的善意！¥$selectedTipOption 打赏已送达骑手林晓峰",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun updateTipChipSelection(chips: List<Pair<TextView, Int>>) {
        val orange = ContextCompat.getColor(this, R.color.brand_orange)
        val primary = ContextCompat.getColor(this, R.color.text_primary)

        chips.forEach { (tv, value) ->
            val isSelected = value == selectedTipOption
            tv.setBackgroundResource(
                if (isSelected) R.drawable.bg_tip_chip_selected else R.drawable.bg_tip_chip_normal
            )
            tv.setTextColor(if (isSelected) orange else primary)
        }
    }

    private fun setupFeeBreakdownToggle() {
        binding.llFeeToggle.setOnClickListener {
            isFeeExpanded = !isFeeExpanded
            binding.llFeeDetailContainer.visibility = if (isFeeExpanded) View.VISIBLE else View.GONE
            binding.tvFeeToggleText.text = if (isFeeExpanded) {
                "收起完整费用与优惠明细"
            } else {
                "展开完整费用与优惠明细"
            }
            binding.ivFeeChevron.animate()
                .rotation(if (isFeeExpanded) 180f else 0f)
                .setDuration(220L)
                .start()
        }
    }

    private fun setupTopBarButtons() {
        binding.btnBack.setOnClickListener {
            Toast.makeText(this, "返回订单列表", Toast.LENGTH_SHORT).show()
        }
        binding.btnCustomerService.setOnClickListener {
            Toast.makeText(this, "已为您接入订单专属在线客服", Toast.LENGTH_SHORT).show()
        }
    }

    private fun formatCurrency(value: Double): String {
        return String.format(Locale.getDefault(), "¥%.2f", value)
    }

    override fun onDestroy() {
        countdownTimer?.cancel()
        super.onDestroy()
    }
}
```