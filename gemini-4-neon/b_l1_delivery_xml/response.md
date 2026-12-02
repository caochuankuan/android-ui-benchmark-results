### 设计思路

1. **视觉体系与色彩层级**：采用“暖橙活力 + 浅灰呼吸感”的外卖追踪配色，以 `#FF6A00` 作为路径、倒计时与主操作视觉锚点，搭配 `#F4F5F7` 页面底色与 `20dp` 圆角纯白浮层卡片，辅以翡翠绿 `#00B578` 承载“准时保障/优惠抵扣”等正向信息。
2. **空间结构与信息动线**：顶部 `300dp` 自定义 Canvas 实时配送地图与下方订单状态卡片采用 `-28dp` 重叠衔接，形成自然的视觉纵深；核心信息严格按照“现在到哪了（地图 + 状态/倒计时/4段进度）→ 谁在送（骑手卡片与快捷操作）→ 买了什么花了多少（餐品与可折叠费用明细）”自上而下递进。
3. **动态交互与数据联动**：支持点击 4 段进度节点或“模拟推进”按钮实时驱动地图骑手沿二阶贝塞尔弧线平滑移动并同步倒计时；“打赏骑手”与“费用明细展开/收起”实现跨卡片数值联动，确保页面既具备产品级静态质感，又拥有完整的交互闭环。

---

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_page">#F4F5F7</color>
    <color name="bg_card">#FFFFFF</color>
    <color name="bg_subtle">#F8F9FB</color>

    <color name="brand_primary">#FF6A00</color>
    <color name="brand_primary_dark">#E55A00</color>
    <color name="brand_primary_soft">#FFF3E8</color>
    <color name="brand_primary_border">#FFD6B3</color>

    <color name="accent_green">#00B578</color>
    <color name="accent_green_soft">#E6F8F1</color>
    <color name="accent_blue">#2B7FFF</color>
    <color name="accent_gold">#FFB800</color>

    <color name="text_primary">#1A1D24</color>
    <color name="text_secondary">#5E6573</color>
    <color name="text_tertiary">#949BA8</color>
    <color name="text_on_primary">#FFFFFF</color>

    <color name="divider">#ECEEF2</color>
    <color name="step_inactive">#E2E6ED</color>

    <color name="map_land">#F1F3F6</color>
    <color name="map_block">#E4E8EF</color>
    <color name="map_park">#D8F0E3</color>
    <color name="map_water">#D6EAFF</color>
    <color name="map_road_major">#FFFFFF</color>
    <color name="map_road_minor">#F8FAFC</color>
    <color name="map_route_remaining">#B8C4D4</color>

    <color name="dish_thumb_1">#FFF0E5</color>
    <color name="dish_thumb_2">#FFEBE8</color>
    <color name="dish_thumb_3">#FFF6DB</color>
    <color name="dish_thumb_4">#E9F8F0</color>
</resources>
```

---

### `res/drawable/bg_card_rounded.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="20dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider" />
</shape>
```

---

### `res/drawable/bg_circle_translucent.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#331A1D24">
    <item>
        <shape android:shape="oval">
            <solid android:color="#EBFFFFFF" />
            <stroke
                android:width="1dp"
                android:color="#1A1A1D24" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_pill_dark_translucent.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#CC1A1D24" />
    <corners android:radius="999dp" />
</shape>
```

---

### `res/drawable/bg_pill_primary_soft.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_primary_soft" />
    <corners android:radius="999dp" />
    <stroke
        android:width="1dp"
        android:color="@color/brand_primary_border" />
</shape>
```

---

### `res/drawable/bg_pill_green_soft.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/accent_green_soft" />
    <corners android:radius="999dp" />
</shape>
```

---

### `res/drawable/bg_btn_primary.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#33FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="0"
                android:endColor="@color/brand_primary_dark"
                android:startColor="@color/brand_primary" />
            <corners android:radius="14dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_btn_outline.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#22FF6A00">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_primary_soft" />
            <corners android:radius="14dp" />
            <stroke
                android:width="1dp"
                android:color="@color/brand_primary_border" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_avatar_rider.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="135"
        android:endColor="#FFE0C2"
        android:startColor="#FFF4E8" />
    <stroke
        android:width="2dp"
        android:color="@color/brand_primary_border" />
</shape>
```

---

### `res/drawable/bg_dish_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/dish_thumb_1" />
    <corners android:radius="14dp" />
</shape>
```

---

### `res/drawable/bg_step_dot_active.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/brand_primary_soft" />
            <size
                android:width="18dp"
                android:height="18dp" />
        </shape>
    </item>
    <item
        android:bottom="4dp"
        android:left="4dp"
        android:right="4dp"
        android:top="4dp">
        <shape android:shape="oval">
            <solid android:color="@color/brand_primary" />
        </shape>
    </item>
</layer-list>
```

---

### `res/drawable/bg_step_dot_inactive.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:bottom="4dp"
        android:left="4dp"
        android:right="4dp"
        android:top="4dp">
        <shape android:shape="oval">
            <solid android:color="@color/step_inactive" />
            <size
                android:width="10dp"
                android:height="10dp" />
        </shape>
    </item>
</layer-list>
```

---

### `res/drawable/ic_back.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M15.41,7.41L14,6l-6,6 6,6 1.41,-1.41L10.83,12z" />
</vector>
```

---

### `res/drawable/ic_refresh.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M17.65,6.35A7.958,7.958 0,0 0,12 4c-4.42,0 -7.99,3.58 -7.99,8s3.57,8 7.99,8c3.73,0 6.84,-2.55 7.73,-6h-2.08A5.99,5.99 0,0 1,12 18c-3.31,0 -6,-2.69 -6,-6s2.69,-6 6,-6c1.66,0 3.14,0.69 4.22,1.78L13,11h7V4l-2.35,2.35z" />
</vector>
```

---

### `res/drawable/ic_phone.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_on_primary"
        android:pathData="M6.62,10.79a15.05,15.05 0,0 0,6.59 6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z" />
</vector>
```

---

### `res/drawable/ic_gift.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/brand_primary"
        android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z" />
</vector>
```

---

### `res/drawable/ic_star.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="14dp"
    android:height="14dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/accent_gold"
        android:pathData="M12,17.27L18.18,21l-1.64,-7.03L22,9.24l-7.19,-0.61L12,2 9.19,8.63 2,9.24l5.46,4.73L5.82,21z" />
</vector>
```

---

### `res/drawable/ic_store.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/brand_primary"
        android:pathData="M20,4H4v2h16V4zM21,14v-2l-1,-5H4l-1,5v2h1v6h10v-6h4v6h2v-6h1zM12,18H6v-4h6v4z" />
</vector>
```

---

### `res/drawable/ic_chevron_down.xml`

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

### `res/drawable/ic_rider_helmet.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="30dp"
    android:height="30dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/brand_primary"
        android:pathData="M12,3C7.58,3 4,6.58 4,11v4c0,1.1 0.9,2 2,2h1v-5H6v-1c0,-3.31 2.69,-6 6,-6s6,2.69 6,6v1h-1v5h1c1.1,0 2,-0.9 2,-2v-4c0,-4.42 -3.58,-8 -8,-8z" />
    <path
        android:fillColor="#1A1D24"
        android:pathData="M9,12h6c0.55,0 1,0.45 1,1v1c0,1.66 -1.34,3 -3,3h-2c-1.66,0 -3,-1.34 -3,-3v-1c0,-0.55 0.45,-1 1,-1z" />
</vector>
```

---

### `res/drawable/ic_dish_bowl.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp"
    android:height="26dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/brand_primary"
        android:pathData="M2,12h20c0,4.97 -4.03,9 -9,9h-2c-4.97,0 -9,-4.03 -9,-9zM7,7.5c0,-1.1 0.9,-2 2,-2v1.5c-0.28,0 -0.5,0.22 -0.5,0.5S8.72,8 9,8v1.5c-1.1,0 -2,-0.9 -2,-2zM11,6.5c0,-1.1 0.9,-2 2,-2V6c-0.28,0 -0.5,0.22 -0.5,0.5S12.72,7 13,7v1.5c-1.1,0 -2,-0.9 -2,-2zM15,7.5c0,-1.1 0.9,-2 2,-2V7c-0.28,0 -0.5,0.22 -0.5,0.5S16.72,8 17,8v1.5c-1.1,0 -2,-0.9 -2,-2z" />
</vector>
```

---

### `res/layout/item_order_dish.xml`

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
        android:layout_width="56dp"
        android:layout_height="56dp"
        android:background="@drawable/bg_dish_thumb"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/ivDishIcon"
            android:layout_width="26dp"
            android:layout_height="26dp"
            android:layout_gravity="center"
            android:contentDescription="@null"
            android:src="@drawable/ic_dish_bowl" />

        <TextView
            android:id="@+id/tvDishBadge"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="top|end"
            android:layout_margin="4dp"
            android:textColor="@color/brand_primary_dark"
            android:textSize="9sp"
            android:textStyle="bold"
            tools:text="招牌" />
    </FrameLayout>

    <TextView
        android:id="@+id/tvDishName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="12dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvDishPrice"
        app:layout_constraintStart_toEndOf="@id/flDishThumb"
        app:layout_constraintTop_toTopOf="@id/flDishThumb"
        tools:text="鲜虾蟹籽云吞面" />

    <TextView
        android:id="@+id/tvDishSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_tertiary"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="@id/tvDishName"
        app:layout_constraintStart_toStartOf="@id/tvDishName"
        app:layout_constraintTop_toBottomOf="@id/tvDishName"
        tools:text="大份 · 碱水面 · 原味高汤" />

    <TextView
        android:id="@+id/tvDishQuantity"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintStart_toStartOf="@id/tvDishName"
        app:layout_constraintTop_toBottomOf="@id/tvDishSpec"
        tools:text="x1" />

    <TextView
        android:id="@+id/tvDishPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintBaseline_toBaselineOf="@id/tvDishName"
        app:layout_constraintEnd_toEndOf="parent"
        tools:text="¥32.00" />

</androidx.constraintlayout.widget.ConstraintLayout>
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
    android:fillViewport="true"
    android:overScrollMode="ifContentScrolls"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingBottom="28dp">

        <!-- 1. 顶部实时配送地图区域 -->
        <com.example.deliverytracker.DeliveryMapView
            android:id="@+id/deliveryMapView"
            android:layout_width="0dp"
            android:layout_height="300dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageButton
            android:id="@+id/btnBack"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:layout_marginStart="16dp"
            android:layout_marginTop="40dp"
            android:background="@drawable/bg_circle_translucent"
            android:contentDescription="返回"
            android:elevation="4dp"
            android:padding="10dp"
            android:src="@drawable/ic_back"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvMapBadge"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_pill_dark_translucent"
            android:elevation="4dp"
            android:paddingHorizontal="14dp"
            android:paddingVertical="7dp"
            android:textColor="@color/text_on_primary"
            android:textSize="12sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="@id/btnBack"
            app:layout_constraintEnd_toStartOf="@id/btnRefresh"
            app:layout_constraintStart_toEndOf="@id/btnBack"
            app:layout_constraintTop_toTopOf="@id/btnBack"
            tools:text="距您 1.2 km · 实时定位中" />

        <ImageButton
            android:id="@+id/btnRefresh"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:layout_marginTop="40dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_circle_translucent"
            android:contentDescription="刷新位置"
            android:elevation="4dp"
            android:padding="10dp"
            android:src="@drawable/ic_refresh"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <!-- 2. 订单状态核心卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardOrderStatus"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="-28dp"
            android:background="@drawable/bg_card_rounded"
            android:elevation="6dp"
            android:padding="18dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/deliveryMapView">

            <TextView
                android:id="@+id/tvOrderStatusTitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="8dp"
                android:textColor="@color/text_primary"
                android:textSize="22sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toStartOf="@id/tvSimulateNext"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent"
                tools:text="骑手配送中" />

            <TextView
                android:id="@+id/tvSimulateNext"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_pill_green_soft"
                android:clickable="true"
                android:focusable="true"
                android:paddingHorizontal="10dp"
                android:paddingVertical="5dp"
                android:text="模拟推进 ›"
                android:textColor="@color/accent_green"
                android:textSize="11sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="@id/tvOrderStatusTitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvOrderStatusTitle" />

            <TextView
                android:id="@+id/tvEtaPrefix"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:text="预计"
                android:textColor="@color/text_secondary"
                android:textSize="14sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvOrderStatusTitle" />

            <TextView
                android:id="@+id/tvEtaTime"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginHorizontal="4dp"
                android:textColor="@color/brand_primary"
                android:textSize="18sp"
                android:textStyle="bold"
                app:layout_constraintBaseline_toBaselineOf="@id/tvEtaPrefix"
                app:layout_constraintStart_toEndOf="@id/tvEtaPrefix"
                tools:text="13:48" />

            <TextView
                android:id="@+id/tvEtaSuffix"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="送达"
                android:textColor="@color/text_secondary"
                android:textSize="14sp"
                app:layout_constraintBaseline_toBaselineOf="@id/tvEtaPrefix"
                app:layout_constraintStart_toEndOf="@id/tvEtaTime" />

            <TextView
                android:id="@+id/tvCountdownBadge"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_pill_primary_soft"
                android:fontFamily="monospace"
                android:paddingHorizontal="10dp"
                android:paddingVertical="4dp"
                android:textColor="@color/brand_primary"
                android:textSize="12sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="@id/tvEtaPrefix"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvEtaPrefix"
                tools:text="倒计时 16:42" />

            <TextView
                android:id="@+id/tvStatusHint"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:textColor="@color/text_tertiary"
                android:textSize="12sp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvEtaPrefix"
                tools:text="准时宝保障中 · 骑手已取餐，正沿着科技南路向您驶来" />

            <!-- 4 段式订单进度条 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/layoutStepper"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvStatusHint">

                <View
                    android:id="@+id/lineStep1To2"
                    android:layout_width="0dp"
                    android:layout_height="3dp"
                    android:background="@color/brand_primary"
                    app:layout_constraintBottom_toBottomOf="@id/dotStep1"
                    app:layout_constraintEnd_toStartOf="@id/dotStep2"
                    app:layout_constraintStart_toEndOf="@id/dotStep1"
                    app:layout_constraintTop_toTopOf="@id/dotStep1" />

                <View
                    android:id="@+id/lineStep2To3"
                    android:layout_width="0dp"
                    android:layout_height="3dp"
                    android:background="@color/brand_primary"
                    app:layout_constraintBottom_toBottomOf="@id/dotStep2"
                    app:layout_constraintEnd_toStartOf="@id/dotStep3"
                    app:layout_constraintStart_toEndOf="@id/dotStep2"
                    app:layout_constraintTop_toTopOf="@id/dotStep2" />

                <View
                    android:id="@+id/lineStep3To4"
                    android:layout_width="0dp"
                    android:layout_height="3dp"
                    android:background="@color/step_inactive"
                    app:layout_constraintBottom_toBottomOf="@id/dotStep3"
                    app:layout_constraintEnd_toStartOf="@id/dotStep4"
                    app:layout_constraintStart_toEndOf="@id/dotStep3"
                    app:layout_constraintTop_toTopOf="@id/dotStep3" />

                <View
                    android:id="@+id/dotStep1"
                    android:layout_width="18dp"
                    android:layout_height="18dp"
                    android:background="@drawable/bg_step_dot_active"
                    app:layout_constraintEnd_toEndOf="@id/step1Container"
                    app:layout_constraintStart_toStartOf="@id/step1Container"
                    app:layout_constraintTop_toTopOf="parent" />

                <View
                    android:id="@+id/dotStep2"
                    android:layout_width="18dp"
                    android:layout_height="18dp"
                    android:background="@drawable/bg_step_dot_active"
                    app:layout_constraintEnd_toEndOf="@id/step2Container"
                    app:layout_constraintStart_toStartOf="@id/step2Container"
                    app:layout_constraintTop_toTopOf="parent" />

                <View
                    android:id="@+id/dotStep3"
                    android:layout_width="18dp"
                    android:layout_height="18dp"
                    android:background="@drawable/bg_step_dot_active"
                    app:layout_constraintEnd_toEndOf="@id/step3Container"
                    app:layout_constraintStart_toStartOf="@id/step3Container"
                    app:layout_constraintTop_toTopOf="parent" />

                <View
                    android:id="@+id/dotStep4"
                    android:layout_width="18dp"
                    android:layout_height="18dp"
                    android:background="@drawable/bg_step_dot_inactive"
                    app:layout_constraintEnd_toEndOf="@id/step4Container"
                    app:layout_constraintStart_toStartOf="@id/step4Container"
                    app:layout_constraintTop_toTopOf="parent" />

                <LinearLayout
                    android:id="@+id/step1Container"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical"
                    app:layout_constraintEnd_toStartOf="@id/step2Container"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/dotStep1">

                    <TextView
                        android:id="@+id/labelStep1"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="已下单"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/timeStep1"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:textColor="@color/text_tertiary"
                        android:textSize="10sp"
                        tools:text="13:12" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/step2Container"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical"
                    app:layout_constraintEnd_toStartOf="@id/step3Container"
                    app:layout_constraintStart_toEndOf="@id/step1Container"
                    app:layout_constraintTop_toBottomOf="@id/dotStep2">

                    <TextView
                        android:id="@+id/labelStep2"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="商家备餐"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/timeStep2"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:textColor="@color/text_tertiary"
                        android:textSize="10sp"
                        tools:text="13:16" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/step3Container"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical"
                    app:layout_constraintEnd_toStartOf="@id/step4Container"
                    app:layout_constraintStart_toEndOf="@id/step2Container"
                    app:layout_constraintTop_toBottomOf="@id/dotStep3">

                    <TextView
                        android:id="@+id/labelStep3"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="配送中"
                        android:textColor="@color/brand_primary"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/timeStep3"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:textColor="@color/text_tertiary"
                        android:textSize="10sp"
                        tools:text="13:29" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/step4Container"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center"
                    android:orientation="vertical"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/step3Container"
                    app:layout_constraintTop_toBottomOf="@id/dotStep4">

                    <TextView
                        android:id="@+id/labelStep4"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="已送达"
                        android:textColor="@color/text_tertiary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/timeStep4"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:textColor="@color/text_tertiary"
                        android:textSize="10sp"
                        tools:text="预计13:48" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 3. 骑手信息卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardRiderInfo"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="12dp"
            android:background="@drawable/bg_card_rounded"
            android:elevation="2dp"
            android:padding="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardOrderStatus">

            <FrameLayout
                android:id="@+id/flRiderAvatar"
                android:layout_width="50dp"
                android:layout_height="50dp"
                android:background="@drawable/bg_avatar_rider"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:layout_width="30dp"
                    android:layout_height="30dp"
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
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toEndOf="@id/flRiderAvatar"
                app:layout_constraintTop_toTopOf="@id/flRiderAvatar"
                tools:text="林志远" />

            <TextView
                android:id="@+id/tvRiderRoleTag"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_pill_green_soft"
                android:paddingHorizontal="8dp"
                android:paddingVertical="2dp"
                android:textColor="@color/accent_green"
                android:textSize="10sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="@id/tvRiderName"
                app:layout_constraintStart_toEndOf="@id/tvRiderName"
                app:layout_constraintTop_toTopOf="@id/tvRiderName"
                tools:text="专送优选骑手" />

            <LinearLayout
                android:id="@+id/layoutRiderRating"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="@id/tvRiderName"
                app:layout_constraintTop_toBottomOf="@id/tvRiderName">

                <ImageView
                    android:layout_width="14dp"
                    android:layout_height="14dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_star" />

                <TextView
                    android:id="@+id/tvRiderRating"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="3dp"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp"
                    android:textStyle="bold"
                    tools:text="4.9分" />

                <TextView
                    android:id="@+id/tvRiderMeta"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:ellipsize="end"
                    android:maxLines="1"
                    android:textColor="@color/text_tertiary"
                    android:textSize="12sp"
                    tools:text="准时率 99.4% · 已送达 3,280 单" />
            </LinearLayout>

            <TextView
                android:id="@+id/tvTipStatus"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:background="@drawable/bg_pill_primary_soft"
                android:paddingHorizontal="12dp"
                android:paddingVertical="6dp"
                android:textColor="@color/brand_primary_dark"
                android:textSize="12sp"
                android:visibility="gone"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/flRiderAvatar"
                tools:text="已打赏骑手 ¥5.00，感谢您的暖心鼓励"
                tools:visibility="visible" />

            <LinearLayout
                android:id="@+id/btnTipRider"
                android:layout_width="0dp"
                android:layout_height="44dp"
                android:layout_marginTop="14dp"
                android:layout_marginEnd="6dp"
                android:background="@drawable/bg_btn_outline"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="horizontal"
                app:layout_constraintEnd_toStartOf="@id/btnContactRider"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTipStatus">

                <ImageView
                    android:layout_width="17dp"
                    android:layout_height="17dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_gift" />

                <TextView
                    android:id="@+id/tvBtnTip"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:text="打赏骑手"
                    android:textColor="@color/brand_primary"
                    android:textSize="14sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/btnContactRider"
                android:layout_width="0dp"
                android:layout_height="44dp"
                android:layout_marginStart="6dp"
                android:layout_marginTop="14dp"
                android:background="@drawable/bg_btn_primary"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="horizontal"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/btnTipRider"
                app:layout_constraintTop_toBottomOf="@id/tvTipStatus">

                <ImageView
                    android:layout_width="17dp"
                    android:layout_height="17dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_phone" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:text="联系骑手"
                    android:textColor="@color/text_on_primary"
                    android:textSize="14sp"
                    android:textStyle="bold" />
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 4. 餐品明细与费用卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardOrderDetails"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="12dp"
            android:background="@drawable/bg_card_rounded"
            android:elevation="2dp"
            android:padding="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardRiderInfo">

            <ImageView
                android:id="@+id/ivStoreIcon"
                android:layout_width="18dp"
                android:layout_height="18dp"
                android:contentDescription="@null"
                android:src="@drawable/ic_store"
                app:layout_constraintBottom_toBottomOf="@id/tvStoreName"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvStoreName" />

            <TextView
                android:id="@+id/tvStoreName"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:layout_marginEnd="8dp"
                android:ellipsize="end"
                android:maxLines="1"
                android:textColor="@color/text_primary"
                android:textSize="15sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toStartOf="@id/tvOrderCountBadge"
                app:layout_constraintStart_toEndOf="@id/ivStoreIcon"
                app:layout_constraintTop_toTopOf="parent"
                tools:text="云吞记·广式手作面馆（科技园店）" />

            <TextView
                android:id="@+id/tvOrderCountBadge"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textColor="@color/text_tertiary"
                android:textSize="12sp"
                app:layout_constraintBaseline_toBaselineOf="@id/tvStoreName"
                app:layout_constraintEnd_toEndOf="parent"
                tools:text="共 4 件" />

            <View
                android:id="@+id/dividerStore"
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_marginTop="12dp"
                android:background="@color/divider"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvStoreName" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvDishes"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:nestedScrollingEnabled="false"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/dividerStore"
                tools:itemCount="4"
                tools:listitem="@layout/item_order_dish" />

            <View
                android:id="@+id/dividerDishes"
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_marginTop="6dp"
                android:background="@color/divider"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rvDishes" />

            <!-- 常显配送费 -->
            <TextView
                android:id="@+id/tvDeliveryFeeLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:text="蜂鸟专送费"
                android:textColor="@color/text_secondary"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/dividerDishes" />

            <TextView
                android:id="@+id/tvDeliveryFeeValue"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textColor="@color/text_primary"
                android:textSize="13sp"
                android:textStyle="bold"
                app:layout_constraintBaseline_toBaselineOf="@id/tvDeliveryFeeLabel"
                app:layout_constraintEnd_toEndOf="parent"
                tools:text="¥3.50" />

            <!-- 可展开/收起的详细费用明细 -->
            <LinearLayout
                android:id="@+id/layoutFeeDetails"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:background="@color/bg_subtle"
                android:orientation="vertical"
                android:padding="12dp"
                android:visibility="gone"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvDeliveryFeeLabel"
                tools:visibility="visible">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="餐品小计"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvSubtotalValue"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        tools:text="¥96.00" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="环保打包餐盒费"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvPackagingFeeValue"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        tools:text="¥4.00" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="店铺满减优惠"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvPromoDiscountValue"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textColor="@color/accent_green"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        tools:text="-¥15.00" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="超级吃货红包"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvCouponDiscountValue"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textColor="@color/accent_green"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        tools:text="-¥5.00" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/rowTipFee"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:orientation="horizontal"
                    android:visibility="gone"
                    tools:visibility="visible">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="骑手打赏"
                        android:textColor="@color/brand_primary_dark"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvTipFeeValue"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textColor="@color/brand_primary"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        tools:text="¥5.00" />
                </LinearLayout>
            </LinearLayout>

            <!-- 展开/收起按钮 -->
            <LinearLayout
                android:id="@+id/btnToggleFeeDetails"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="horizontal"
                android:paddingHorizontal="10dp"
                android:paddingVertical="4dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/layoutFeeDetails">

                <TextView
                    android:id="@+id/tvToggleFeeLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="展开详细费用明细"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />

                <ImageView
                    android:id="@+id/ivToggleChevron"
                    android:layout_width="18dp"
                    android:layout_height="18dp"
                    android:layout_marginStart="2dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_chevron_down" />
            </LinearLayout>

            <View
                android:id="@+id/dividerTotal"
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_marginTop="10dp"
                android:background="@color/divider"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/btnToggleFeeDetails" />

            <TextView
                android:id="@+id/tvDiscountSummary"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:textColor="@color/accent_green"
                android:textSize="12sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="@id/tvTotalPrice"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/dividerTotal"
                tools:text="共优惠 ¥20.00" />

            <TextView
                android:id="@+id/tvTotalLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginEnd="6dp"
                android:text="实付"
                android:textColor="@color/text_secondary"
                android:textSize="13sp"
                app:layout_constraintBaseline_toBaselineOf="@id/tvTotalPrice"
                app:layout_constraintEnd_toStartOf="@id/tvTotalPrice" />

            <TextView
                android:id="@+id/tvTotalPrice"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:textColor="@color/text_primary"
                android:textSize="22sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/dividerTotal"
                tools:text="¥83.50" />
        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

### `DeliveryMapView.kt`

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
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density

    private var riderProgress: Float = 0.64f
    private var riderBubbleText: String = "骑手 · 1.2km"
    private var pulseFraction: Float = 0f

    private var progressAnimator: ValueAnimator? = null
    private var pulseAnimator: ValueAnimator? = null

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

    private val roadMajorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_road_major)
        style = Paint.Style.STROKE
        strokeWidth = dp(12f)
        strokeCap = Paint.Cap.ROUND
    }

    private val roadMinorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_road_minor)
        style = Paint.Style.STROKE
        strokeWidth = dp(5f)
        strokeCap = Paint.Cap.ROUND
    }

    private val routeRemainingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_route_remaining)
        style = Paint.Style.STROKE
        strokeWidth = dp(4f)
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(dp(8f), dp(6f)), 0f)
    }

    private val routeTraveledPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_primary)
        style = Paint.Style.STROKE
        strokeWidth = dp(5f)
        strokeCap = Paint.Cap.ROUND
    }

    private val markerShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#241A1D24")
        style = Paint.Style.FILL
    }

    private val whiteFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val merchantPinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_primary_dark)
        style = Paint.Style.FILL
    }

    private val userPinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.accent_green)
        style = Paint.Style.FILL
    }

    private val riderCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_primary)
        style = Paint.Style.FILL
    }

    private val riderPulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_primary)
        style = Paint.Style.FILL
    }

    private val pinTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = dp(11f)
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }

    private val tagBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F2FFFFFF")
        style = Paint.Style.FILL
    }

    private val tagBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A1A1D24")
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
    }

    private val tagTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = dp(10.5f)
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }

    private val bubbleBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        style = Paint.Style.FILL
    }

    private val bubbleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = dp(11f)
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }

    private val topScrimPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val routePath = Path()
    private val traveledPath = Path()
    private val waterPath = Path()
    private val tempRect = RectF()
    private val posCoords = FloatArray(2)
    private val pathMeasure = PathMeasure()

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startPulseAnimation()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        pulseAnimator?.cancel()
        progressAnimator?.cancel()
    }

    private fun startPulseAnimation() {
        pulseAnimator?.cancel()
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1600L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            addUpdateListener { animator ->
                pulseFraction = animator.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun setRiderState(progress: Float, bubbleLabel: String, animate: Boolean = true) {
        val clamped = progress.coerceIn(0f, 1f)
        riderBubbleText = bubbleLabel
        progressAnimator?.cancel()
        if (!animate) {
            riderProgress = clamped
            invalidate()
            return
        }
        progressAnimator = ValueAnimator.ofFloat(riderProgress, clamped).apply {
            duration = 650L
            interpolator = DecelerateInterpolator()
            addUpdateListener { animator ->
                riderProgress = animator.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        topScrimPaint.shader = LinearGradient(
            0f, 0f, 0f, dp(90f),
            Color.parseColor("#331A1D24"),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        // 1. 底图背景
        canvas.drawRect(0f, 0f, w, h, landPaint)

        // 2. 水系与公园绿地
        waterPath.reset()
        waterPath.moveTo(w * 0.62f, h)
        waterPath.quadTo(w * 0.74f, h * 0.76f, w, h * 0.70f)
        waterPath.lineTo(w, h)
        waterPath.close()
        canvas.drawPath(waterPath, waterPaint)

        drawRoundedBlock(canvas, w * 0.05f, h * 0.22f, w * 0.25f, h * 0.44f, dp(16f), parkPaint)
        drawRoundedBlock(canvas, w * 0.56f, h * 0.18f, w * 0.76f, h * 0.36f, dp(18f), parkPaint)

        // 3. 城市建筑街区
        drawRoundedBlock(canvas, w * 0.28f, h * 0.20f, w * 0.48f, h * 0.38f, dp(10f), blockPaint)
        drawRoundedBlock(canvas, w * 0.78f, h * 0.22f, w * 0.95f, h * 0.46f, dp(10f), blockPaint)
        drawRoundedBlock(canvas, w * 0.08f, h * 0.54f, w * 0.34f, h * 0.78f, dp(10f), blockPaint)
        drawRoundedBlock(canvas, w * 0.39f, h * 0.48f, w * 0.64f, h * 0.72f, dp(10f), blockPaint)

        // 4. 次干道与主干道网格
        canvas.drawLine(0f, h * 0.28f, w, h * 0.34f, roadMinorPaint)
        canvas.drawLine(0f, h * 0.74f, w * 0.72f, h * 0.66f, roadMinorPaint)
        canvas.drawLine(w * 0.32f, 0f, w * 0.27f, h, roadMinorPaint)
        canvas.drawLine(w * 0.72f, 0f, w * 0.66f, h, roadMinorPaint)

        canvas.drawLine(0f, h * 0.48f, w, h * 0.42f, roadMajorPaint)
        canvas.drawLine(w * 0.50f, 0f, w * 0.46f, h, roadMajorPaint)
        canvas.drawLine(w * 0.12f, h, w * 0.88f, h * 0.14f, roadMajorPaint)

        // 5. 配送贝塞尔弧线路径（商家起点 -> 用户终点）
        val startX = w * 0.18f
        val startY = h * 0.66f
        val ctrlX = w * 0.49f
        val ctrlY = h * 0.24f
        val endX = w * 0.82f
        val endY = h * 0.58f

        routePath.reset()
        routePath.moveTo(startX, startY)
        routePath.quadTo(ctrlX, ctrlY, endX, endY)

        // 未完成虚线路径
        canvas.drawPath(routePath, routeRemainingPaint)

        // 已完成高亮实线路径
        pathMeasure.setPath(routePath, false)
        val totalLen = pathMeasure.length
        val currentDist = totalLen * riderProgress

        traveledPath.reset()
        pathMeasure.getSegment(0f, currentDist, traveledPath, true)
        canvas.drawPath(traveledPath, routeTraveledPaint)

        // 6. 商家起点标记与用户终点标记
        drawPinMarker(canvas, startX, startY, "商", "云吞记", merchantPinPaint)
        drawPinMarker(canvas, endX, endY, "我", "收货点", userPinPaint)

        // 7. 骑手当前位置呼吸光环、定位点与悬浮气泡
        pathMeasure.getPosTan(currentDist, posCoords, null)
        val rx = posCoords[0]
        val ry = posCoords[1]

        val maxPulseRadius = dp(26f)
        val currentPulseRadius = dp(10f) + maxPulseRadius * pulseFraction
        riderPulsePaint.alpha = ((1f - pulseFraction) * 90).toInt().coerceIn(0, 90)
        canvas.drawCircle(rx, ry, currentPulseRadius, riderPulsePaint)

        canvas.drawCircle(rx, ry + dp(2f), dp(12f), markerShadowPaint)
        canvas.drawCircle(rx, ry, dp(12f), whiteFillPaint)
        canvas.drawCircle(rx, ry, dp(8.5f), riderCorePaint)
        canvas.drawCircle(rx, ry, dp(3f), whiteFillPaint)

        drawRiderBubble(canvas, rx, ry - dp(22f), riderBubbleText)

        // 8. 顶部状态栏轻微渐变遮罩，保证悬浮按钮清晰可读
        canvas.drawRect(0f, 0f, w, dp(90f), topScrimPaint)
    }

    private fun drawRoundedBlock(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        radius: Float,
        paint: Paint
    ) {
        tempRect.set(left, top, right, bottom)
        canvas.drawRoundRect(tempRect, radius, radius, paint)
    }

    private fun drawPinMarker(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        badge: String,
        label: String,
        fillPaint: Paint
    ) {
        val radius = dp(13f)
        canvas.drawCircle(cx, cy + dp(2f), radius + dp(1.5f), markerShadowPaint)
        canvas.drawCircle(cx, cy, radius + dp(2f), whiteFillPaint)
        canvas.drawCircle(cx, cy, radius, fillPaint)

        val textY = cy - (pinTextPaint.descent() + pinTextPaint.ascent()) / 2f
        canvas.drawText(badge, cx, textY, pinTextPaint)

        val labelWidth = tagTextPaint.measureText(label) + dp(14f)
        val labelHeight = dp(20f)
        val top = cy + radius + dp(5f)
        tempRect.set(cx - labelWidth / 2f, top, cx + labelWidth / 2f, top + labelHeight)
        canvas.drawRoundRect(tempRect, dp(10f), dp(10f), tagBgPaint)
        canvas.drawRoundRect(tempRect, dp(10f), dp(10f), tagBorderPaint)

        val labelBaseline = tempRect.centerY() - (tagTextPaint.descent() + tagTextPaint.ascent()) / 2f
        canvas.drawText(label, cx, labelBaseline, tagTextPaint)
    }

    private fun drawRiderBubble(canvas: Canvas, cx: Float, bottomY: Float, text: String) {
        val textWidth = bubbleTextPaint.measureText(text)
        val bubbleWidth = textWidth + dp(18f)
        val bubbleHeight = dp(24f)
        val clampedCx = cx.coerceIn(bubbleWidth / 2f + dp(8f), width - bubbleWidth / 2f - dp(8f))

        tempRect.set(
            clampedCx - bubbleWidth / 2f,
            bottomY - bubbleHeight,
            clampedCx + bubbleWidth / 2f,
            bottomY
        )
        canvas.drawRoundRect(tempRect, dp(12f), dp(12f), bubbleBgPaint)
        val baseline = tempRect.centerY() - (bubbleTextPaint.descent() + bubbleTextPaint.ascent()) / 2f
        canvas.drawText(text, clampedCx, baseline, bubbleTextPaint)
    }
}
```

---

### `MainActivity.kt`

```kotlin
package com.example.deliverytracker

import android.graphics.drawable.GradientDrawable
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
import com.example.deliverytracker.databinding.ActivityMainBinding
import com.example.deliverytracker.databinding.ItemOrderDishBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var currentStageIndex: Int = 2
    private var isFeeExpanded: Boolean = false
    private var tipAmount: Double = 0.0
    private var countDownTimer: CountDownTimer? = null
    private var remainingSeconds: Long = 16 * 60 + 42L

    private val deliveryFee = 3.50
    private val packagingFee = 4.00
    private val promoDiscount = 15.00
    private val couponDiscount = 5.00

    private val mockDishes = listOf(
        DishItem(
            name = "鲜虾蟹籽云吞面",
            spec = "大份 · 碱水面 · 原味高汤",
            quantity = 1,
            unitPrice = 32.00,
            badge = "招牌",
            thumbColorRes = R.color.dish_thumb_1
        ),
        DishItem(
            name = "脆皮烧鹅拼蜜汁叉烧",
            spec = "中份 · 配秘制酸梅酱",
            quantity = 1,
            unitPrice = 38.00,
            badge = "热销",
            thumbColorRes = R.color.dish_thumb_2
        ),
        DishItem(
            name = "港式冰镇丝袜奶茶",
            spec = "少冰 · 五分糖 · 500ml",
            quantity = 1,
            unitPrice = 14.00,
            badge = "饮品",
            thumbColorRes = R.color.dish_thumb_3
        ),
        DishItem(
            name = "白灼广东鲜嫩菜心",
            spec = "常规份 · 少油 · 豉油分装",
            quantity = 1,
            unitPrice = 12.00,
            badge = "清爽",
            thumbColorRes = R.color.dish_thumb_4
        )
    )

    private val stages = listOf(
        OrderStage(
            title = "订单已提交",
            etaTime = "13:52",
            hint = "正在通知商家接单 · 预计 1 分钟内确认",
            mapBadge = "等待商家接单 · 距您 2.8 km",
            bubbleText = "商家待接单",
            mapProgress = 0.02f,
            durationSeconds = 26 * 60L,
            stepTimes = listOf("13:12", "待接单", "待取餐", "预计13:52")
        ),
        OrderStage(
            title = "商家备餐中",
            etaTime = "13:50",
            hint = "云吞记后厨正在现煮制作 · 骑手已赶往门店取餐",
            mapBadge = "商家备餐中 · 距您 2.8 km",
            bubbleText = "骑手已到店",
            mapProgress = 0.14f,
            durationSeconds = 21 * 60 + 15L,
            stepTimes = listOf("13:12", "13:16", "待取餐", "预计13:50")
        ),
        OrderStage(
            title = "骑手配送中",
            etaTime = "13:48",
            hint = "准时宝保障中 · 骑手已取餐，正沿着科技南路向您驶来",
            mapBadge = "距您 1.2 km · 实时定位中",
            bubbleText = "骑手 · 1.2km",
            mapProgress = 0.64f,
            durationSeconds = 16 * 60 + 42L,
            stepTimes = listOf("13:12", "13:16", "13:29", "预计13:48")
        ),
        OrderStage(
            title = "订单已送达",
            etaTime = "13:45",
            hint = "餐品已按要求放置于门卫外卖柜，祝您用餐愉快！",
            mapBadge = "已送达目的地 · 感谢使用",
            bubbleText = "已送达",
            mapProgress = 1.0f,
            durationSeconds = 0L,
            stepTimes = listOf("13:12", "13:16", "13:29", "13:45")
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStaticInfo()
        setupDishList()
        setupListeners()
        applyOrderStage(currentStageIndex, animateMap = false)
        updateFeeSummary()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }

    private fun setupStaticInfo() {
        binding.tvRiderName.text = "林志远"
        binding.tvRiderRoleTag.text = "专送优选骑手"
        binding.tvRiderRating.text = "4.9分"
        binding.tvRiderMeta.text = "准时率 99.4% · 已送达 3,280 单"
        binding.tvStoreName.text = "云吞记·广式手作面馆（科技园店）"
        val totalCount = mockDishes.sumOf { it.quantity }
        binding.tvOrderCountBadge.text = "共 $totalCount 件"
    }

    private fun setupDishList() {
        binding.rvDishes.layoutManager = LinearLayoutManager(this)
        binding.rvDishes.adapter = DishAdapter(mockDishes)
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            Toast.makeText(this, "返回订单列表", Toast.LENGTH_SHORT).show()
        }

        binding.btnRefresh.setOnClickListener { view ->
            view.animate().rotationBy(360f).setDuration(450L).start()
            val stage = stages[currentStageIndex]
            binding.deliveryMapView.setRiderState(stage.mapProgress, stage.bubbleText, animate = true)
            Toast.makeText(this, "已刷新骑手实时定位", Toast.LENGTH_SHORT).show()
        }

        binding.tvSimulateNext.setOnClickListener {
            val nextIndex = (currentStageIndex + 1) % stages.size
            applyOrderStage(nextIndex, animateMap = true)
        }

        binding.step1Container.setOnClickListener { applyOrderStage(0, animateMap = true) }
        binding.step2Container.setOnClickListener { applyOrderStage(1, animateMap = true) }
        binding.step3Container.setOnClickListener { applyOrderStage(2, animateMap = true) }
        binding.step4Container.setOnClickListener { applyOrderStage(3, animateMap = true) }

        binding.btnContactRider.setOnClickListener {
            showContactRiderDialog()
        }

        binding.btnTipRider.setOnClickListener {
            showTipRiderDialog()
        }

        binding.btnToggleFeeDetails.setOnClickListener {
            toggleFeeDetails()
        }
    }

    private fun applyOrderStage(index: Int, animateMap: Boolean) {
        currentStageIndex = index
        val stage = stages[index]

        binding.tvOrderStatusTitle.text = stage.title
        binding.tvEtaTime.text = stage.etaTime
        binding.tvStatusHint.text = stage.hint
        binding.tvMapBadge.text = stage.mapBadge

        binding.tvEtaPrefix.text = if (index == 3) "已于" else "预计"
        binding.tvEtaSuffix.text = "送达"
        binding.tvSimulateNext.text = if (index == 3) "重新演示 ↺" else "模拟推进 ›"

        binding.deliveryMapView.setRiderState(stage.mapProgress, stage.bubbleText, animateMap)
        updateStepperUI(index, stage.stepTimes)
        startStageCountdown(stage)
    }

    private fun updateStepperUI(activeIndex: Int, stepTimes: List<String>) {
        val activeColor = ContextCompat.getColor(this, R.color.brand_primary)
        val primaryTextColor = ContextCompat.getColor(this, R.color.text_primary)
        val inactiveColor = ContextCompat.getColor(this, R.color.step_inactive)
        val tertiaryTextColor = ContextCompat.getColor(this, R.color.text_tertiary)

        val dots = listOf(binding.dotStep1, binding.dotStep2, binding.dotStep3, binding.dotStep4)
        val labels = listOf(binding.labelStep1, binding.labelStep2, binding.labelStep3, binding.labelStep4)
        val times = listOf(binding.timeStep1, binding.timeStep2, binding.timeStep3, binding.timeStep4)
        val lines = listOf(binding.lineStep1To2, binding.lineStep2To3, binding.lineStep3To4)

        dots.forEachIndexed { idx, dot ->
            dot.setBackgroundResource(
                if (idx <= activeIndex) R.drawable.bg_step_dot_active else R.drawable.bg_step_dot_inactive
            )
        }

        labels.forEachIndexed { idx, label ->
            val color = when {
                idx == activeIndex -> activeColor
                idx < activeIndex -> primaryTextColor
                else -> tertiaryTextColor
            }
            label.setTextColor(color)
        }

        times.forEachIndexed { idx, timeView ->
            timeView.text = stepTimes[idx]
        }

        lines.forEachIndexed { idx, line ->
            line.setBackgroundColor(if (idx < activeIndex) activeColor else inactiveColor)
        }
    }

    private fun startStageCountdown(stage: OrderStage) {
        countDownTimer?.cancel()
        remainingSeconds = stage.durationSeconds
        if (remainingSeconds <= 0L) {
            binding.tvCountdownBadge.text = "已准时送达"
            return
        }

        updateCountdownText(remainingSeconds)
        countDownTimer = object : CountDownTimer(remainingSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingSeconds = millisUntilFinished / 1000L
                updateCountdownText(remainingSeconds)
            }

            override fun onFinish() {
                binding.tvCountdownBadge.text = "即将送达"
            }
        }.start()
    }

    private fun updateCountdownText(seconds: Long) {
        val mins = seconds / 60
        val secs = seconds % 60
        binding.tvCountdownBadge.text = String.format(Locale.CHINA, "倒计时 %02d:%02d", mins, secs)
    }

    private fun showContactRiderDialog() {
        val options = arrayOf(
            "隐私号码拨打（138****6921）",
            "快捷消息：请放在门口，辛苦啦",
            "快捷消息：到楼下请电话联系我"
        )
        AlertDialog.Builder(this)
            .setTitle("联系骑手 · 林志远")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> Toast.makeText(this, "正在通过隐私保护号呼叫骑手...", Toast.LENGTH_SHORT).show()
                    1 -> Toast.makeText(this, "已发送：请放在门口，辛苦啦", Toast.LENGTH_SHORT).show()
                    2 -> Toast.makeText(this, "已发送：到楼下请电话联系我", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showTipRiderDialog() {
        val labels = arrayOf("打赏 ¥2.00（辛苦了）", "打赏 ¥5.00（准时好评）", "打赏 ¥8.00（风里雨里感谢你）", "暂不打赏")
        val amounts = doubleArrayOf(2.0, 5.0, 8.0, 0.0)

        AlertDialog.Builder(this)
            .setTitle("给骑手一点鼓励")
            .setItems(labels) { _, which ->
                tipAmount = amounts[which]
                updateFeeSummary()
                if (tipAmount > 0.0) {
                    Toast.makeText(
                        this,
                        String.format(Locale.CHINA, "已成功打赏 ¥%.2f，骑手将全额收到", tipAmount),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(this, "已取消打赏", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("关闭", null)
            .show()
    }

    private fun toggleFeeDetails() {
        isFeeExpanded = !isFeeExpanded
        binding.layoutFeeDetails.visibility = if (isFeeExpanded) View.VISIBLE else View.GONE
        binding.tvToggleFeeLabel.text = if (isFeeExpanded) "收起详细费用明细" else "展开详细费用明细"
        binding.ivToggleChevron.animate()
            .rotation(if (isFeeExpanded) 180f else 0f)
            .setDuration(220L)
            .start()
    }

    private fun updateFeeSummary() {
        val subtotal = mockDishes.sumOf { it.unitPrice * it.quantity }
        val totalDiscount = promoDiscount + couponDiscount
        val finalPay = subtotal + packagingFee + deliveryFee - totalDiscount + tipAmount

        binding.tvDeliveryFeeValue.text = formatYuan(deliveryFee)
        binding.tvSubtotalValue.text = formatYuan(subtotal)
        binding.tvPackagingFeeValue.text = formatYuan(packagingFee)
        binding.tvPromoDiscountValue.text = "-${formatYuan(promoDiscount)}"
        binding.tvCouponDiscountValue.text = "-${formatYuan(couponDiscount)}"
        binding.tvDiscountSummary.text = "共优惠 ${formatYuan(totalDiscount)}"
        binding.tvTotalPrice.text = formatYuan(finalPay)

        if (tipAmount > 0.0) {
            binding.tvTipStatus.visibility = View.VISIBLE
            binding.tvTipStatus.text = "已打赏骑手 ${formatYuan(tipAmount)}，感谢您的暖心鼓励"
            binding.tvBtnTip.text = "已打赏 ${formatYuan(tipAmount)}"
            binding.rowTipFee.visibility = View.VISIBLE
            binding.tvTipFeeValue.text = formatYuan(tipAmount)
        } else {
            binding.tvTipStatus.visibility = View.GONE
            binding.tvBtnTip.text = "打赏骑手"
            binding.rowTipFee.visibility = View.GONE
        }
    }

    private fun formatYuan(amount: Double): String = String.format(Locale.CHINA, "¥%.2f", amount)

    data class DishItem(
        val name: String,
        val spec: String,
        val quantity: Int,
        val unitPrice: Double,
        val badge: String,
        val thumbColorRes: Int
    )

    data class OrderStage(
        val title: String,
        val etaTime: String,
        val hint: String,
        val mapBadge: String,
        val bubbleText: String,
        val mapProgress: Float,
        val durationSeconds: Long,
        val stepTimes: List<String>
    )

    private class DishAdapter(
        private val items: List<DishItem>
    ) : RecyclerView.Adapter<DishAdapter.DishViewHolder>() {

        class DishViewHolder(val binding: ItemOrderDishBinding) : RecyclerView.ViewHolder(binding.root)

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
            val ctx = holder.itemView.context
            holder.binding.tvDishName.text = item.name
            holder.binding.tvDishSpec.text = item.spec
            holder.binding.tvDishQuantity.text = "x${item.quantity}"
            holder.binding.tvDishPrice.text = String.format(Locale.CHINA, "¥%.2f", item.unitPrice * item.quantity)
            holder.binding.tvDishBadge.text = item.badge

            val bg = holder.binding.flDishThumb.background.mutate()
            if (bg is GradientDrawable) {
                bg.setColor(ContextCompat.getColor(ctx, item.thumbColorRes))
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
```