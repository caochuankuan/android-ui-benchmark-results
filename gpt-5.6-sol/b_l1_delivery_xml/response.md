我会按一个可直接落入常规 Android Views 工程的结构组织代码，包名统一为 `com.example.deliverytracking`，只依赖 AppCompat、ConstraintLayout、Core KTX 和 ViewBinding。地图采用自定义 `View` 绘制，不依赖地图 SDK或图片资源；餐品行用可复用的 XML item，并在 Activity 中填充完整 Mock 数据。设计采用暖橙色作为配送进度与关键操作色，搭配深灰文字、绿色服务标签和低饱和地图底色，突出状态的同时保持信息层级清晰。顶部地图由自定义 `View` 使用 Canvas 绘制街区、道路、配送路径和骑手位置，可点击模拟位置刷新。订单状态、骑手和餐品费用分别组织为独立卡片，统一使用 8dp 圆角、紧凑间距和明确的操作反馈。费用明细支持展开收起，打赏后实付金额会同步更新，倒计时和预计送达时间则根据真实时间动态计算。

> 以下代码使用包名 `com.example.deliverytracking`，并假定模块已启用 ViewBinding：`buildFeatures { viewBinding = true }`。

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_background">#F5F6F8</color>
    <color name="surface">#FFFFFF</color>
    <color name="surface_soft">#FFF7F1</color>

    <color name="text_primary">#202124</color>
    <color name="text_secondary">#6F737A</color>
    <color name="text_tertiary">#A0A4AB</color>
    <color name="divider">#ECEEF1</color>

    <color name="delivery_orange">#FF6A21</color>
    <color name="delivery_orange_dark">#E95610</color>
    <color name="delivery_orange_light">#FFF0E6</color>
    <color name="delivery_orange_pressed">#FFDCC7</color>

    <color name="service_green">#138A61</color>
    <color name="service_green_light">#E8F7F1</color>

    <color name="map_background_top">#EAF1EE</color>
    <color name="map_background_bottom">#DCE7E2</color>
    <color name="map_block">#CFDCD6</color>
    <color name="map_block_border">#C2D1CA</color>
    <color name="map_road">#F9FAF9</color>
    <color name="map_road_edge">#D5DEDA</color>
    <color name="map_route_pending">#AAB5B0</color>

    <color name="progress_pending">#DADDE2</color>
    <color name="progress_current_ring">#FFE0CC</color>

    <color name="food_orange">#FFE5D2</color>
    <color name="food_green">#DFF2E7</color>
    <color name="food_yellow">#FFF0C7</color>
    <color name="food_red">#FFE1DE</color>

    <color name="white">#FFFFFF</color>
    <color name="black">#000000</color>
    <color name="transparent">#00000000</color>
</resources>
```

### `res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="8dp" />
</shape>
```

### `res/drawable/bg_map_chip.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#F2FFFFFF" />
    <corners android:radius="8dp" />
    <padding
        android:left="10dp"
        android:top="6dp"
        android:right="10dp"
        android:bottom="6dp" />
</shape>
```

### `res/drawable/bg_status_tag.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/delivery_orange_light" />
    <corners android:radius="50dp" />
    <padding
        android:left="10dp"
        android:top="5dp"
        android:right="10dp"
        android:bottom="5dp" />
</shape>
```

### `res/drawable/bg_service_tag.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/service_green_light" />
    <corners android:radius="50dp" />
    <padding
        android:left="8dp"
        android:top="4dp"
        android:right="8dp"
        android:bottom="4dp" />
</shape>
```

### `res/drawable/bg_avatar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="270"
        android:startColor="#FFB47D"
        android:endColor="#FF742E" />
    <stroke
        android:width="2dp"
        android:color="@color/white" />
</shape>
```

### `res/drawable/bg_food_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/food_orange" />
    <corners android:radius="8dp" />
</shape>
```

### `res/drawable/bg_fee_panel.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/page_background" />
    <corners android:radius="8dp" />
</shape>
```

### `res/drawable/bg_progress_done.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/delivery_orange" />
</shape>
```

### `res/drawable/bg_progress_current.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/progress_current_ring" />
        </shape>
    </item>
    <item
        android:left="4dp"
        android:top="4dp"
        android:right="4dp"
        android:bottom="4dp">
        <shape android:shape="oval">
            <solid android:color="@color/delivery_orange" />
        </shape>
    </item>
</layer-list>
```

### `res/drawable/bg_progress_pending.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/progress_pending" />
</shape>
```

### `res/drawable/bg_progress_line_done.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/delivery_orange" />
    <corners android:radius="2dp" />
</shape>
```

### `res/drawable/bg_progress_line_pending.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/progress_pending" />
    <corners android:radius="2dp" />
</shape>
```

### `res/drawable/bg_button_primary.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/delivery_orange_dark" />
            <corners android:radius="8dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/delivery_orange" />
            <corners android:radius="8dp" />
        </shape>
    </item>
</selector>
```

### `res/drawable/bg_button_secondary.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/delivery_orange_pressed" />
            <corners android:radius="8dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/delivery_orange_light" />
            <corners android:radius="8dp" />
        </shape>
    </item>
</selector>
```

### `res/drawable/ic_phone.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1C10.61,21 3,13.39 3,4c0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z" />
</vector>
```

### `res/drawable/ic_gift.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/delivery_orange"
        android:pathData="M20,6h-2.18C17.93,5.69 18,5.35 18,5c0,-1.66 -1.34,-3 -3,-3 -1.05,0 -1.96,0.54 -2.5,1.35L12,4.02l-0.5,-0.68A2.99,2.99 0,0 0,9 2C7.34,2 6,3.34 6,5c0,0.35 0.07,0.69 0.18,1H4c-1.11,0 -1.99,0.89 -1.99,2L2,19c0,1.11 0.89,2 2,2h16c1.11,0 2,-0.89 2,-2V8c0,-1.11 -0.89,-2 -2,-2zM15,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1h-2c0,-1.1 0.9,-2 2,-2zM9,4c1.1,0 2,0.9 2,2H9C8.45,6 8,5.55 8,5s0.45,-1 1,-1zM20,19h-7v-5h7v5zM20,11h-7V8h7v3zM11,19H4v-5h7v5zM11,11H4V8h7v3z" />
</vector>
```

### `res/drawable/ic_chevron_down.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_secondary"
        android:pathData="M7.41,8.59 12,13.17 16.59,8.59 18,10l-6,6 -6,-6z" />
</vector>
```

### `res/drawable/ic_chevron_up.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_secondary"
        android:pathData="M7.41,15.41 12,10.83 16.59,15.41 18,14l-6,-6 -6,6z" />
</vector>
```

### `res/layout/item_food.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="72dp"
    android:paddingTop="8dp"
    android:paddingBottom="8dp">

    <TextView
        android:id="@+id/tvFoodThumb"
        android:layout_width="56dp"
        android:layout_height="56dp"
        android:background="@drawable/bg_food_thumb"
        android:gravity="center"
        android:textColor="@color/delivery_orange_dark"
        android:textSize="22sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="饭" />

    <TextView
        android:id="@+id/tvFoodName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvFoodPrice"
        app:layout_constraintStart_toEndOf="@id/tvFoodThumb"
        app:layout_constraintTop_toTopOf="@id/tvFoodThumb"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="8dp"
        tools:text="招牌黑椒牛肉饭" />

    <TextView
        android:id="@+id/tvFoodSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="@id/tvFoodThumb"
        app:layout_constraintEnd_toStartOf="@id/tvFoodQuantity"
        app:layout_constraintStart_toStartOf="@id/tvFoodName"
        tools:text="标准份 · 微辣" />

    <TextView
        android:id="@+id/tvFoodQuantity"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_secondary"
        android:textSize="13sp"
        app:layout_constraintBaseline_toBaselineOf="@id/tvFoodSpec"
        app:layout_constraintEnd_toStartOf="@id/tvFoodPrice"
        android:layout_marginEnd="16dp"
        tools:text="×1" />

    <TextView
        android:id="@+id/tvFoodPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintBaseline_toBaselineOf="@id/tvFoodName"
        app:layout_constraintEnd_toEndOf="parent"
        tools:text="¥32.00" />

</androidx.constraintlayout.widget.ConstraintLayout>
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

    <com.example.deliverytracking.TrackingMapView
        android:id="@+id/trackingMap"
        android:layout_width="0dp"
        android:layout_height="300dp"
        android:contentDescription="配送路线地图，点击刷新骑手位置"
        android:clickable="true"
        android:focusable="true"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvPageTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="20dp"
        android:layout_marginTop="18dp"
        android:background="@drawable/bg_map_chip"
        android:elevation="3dp"
        android:text="订单配送"
        android:textColor="@color/text_primary"
        android:textSize="18sp"
        android:textStyle="bold"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvOrderNumber"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="18dp"
        android:layout_marginEnd="20dp"
        android:background="@drawable/bg_map_chip"
        android:elevation="3dp"
        android:text="订单 #4821"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvMapHint"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginEnd="16dp"
        android:layout_marginBottom="52dp"
        android:background="@drawable/bg_map_chip"
        android:elevation="2dp"
        android:text="点击地图刷新位置"
        android:textColor="@color/text_secondary"
        android:textSize="11sp"
        app:layout_constraintBottom_toBottomOf="@id/trackingMap"
        app:layout_constraintEnd_toEndOf="parent" />

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        android:layout_marginTop="236dp">

        <LinearLayout
            android:id="@+id/contentColumn"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="16dp"
            android:paddingEnd="16dp"
            android:paddingBottom="28dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardStatus"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_card"
                android:elevation="6dp"
                android:padding="18dp">

                <TextView
                    android:id="@+id/tvStatusTag"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_status_tag"
                    android:text="实时配送"
                    android:textColor="@color/delivery_orange_dark"
                    android:textSize="12sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvDeliveryStatus"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:text="骑手配送中"
                    android:textColor="@color/text_primary"
                    android:textSize="22sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toStartOf="@id/tvCountdown"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvStatusTag"
                    tools:text="骑手配送中" />

                <TextView
                    android:id="@+id/tvStatusDescription"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="5dp"
                    android:text="骑手正沿滨河路向你赶来"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp"
                    app:layout_constraintEnd_toStartOf="@id/tvCountdown"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvDeliveryStatus" />

                <TextView
                    android:id="@+id/tvCountdown"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:gravity="end"
                    android:text="29 分钟"
                    android:textColor="@color/delivery_orange"
                    android:textSize="24sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tvDeliveryStatus"
                    tools:text="29 分钟" />

                <TextView
                    android:id="@+id/tvEta"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:text="预计 12:38 送达"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintEnd_toEndOf="@id/tvCountdown"
                    app:layout_constraintTop_toBottomOf="@id/tvCountdown"
                    tools:text="预计 12:38 送达" />

                <LinearLayout
                    android:id="@+id/progressTrack"
                    android:layout_width="0dp"
                    android:layout_height="20dp"
                    android:layout_marginTop="24dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvStatusDescription">

                    <View
                        android:id="@+id/progressDot1"
                        android:layout_width="12dp"
                        android:layout_height="12dp"
                        android:background="@drawable/bg_progress_done" />

                    <View
                        android:id="@+id/progressLine1"
                        android:layout_width="0dp"
                        android:layout_height="4dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress_line_done" />

                    <View
                        android:id="@+id/progressDot2"
                        android:layout_width="12dp"
                        android:layout_height="12dp"
                        android:background="@drawable/bg_progress_done" />

                    <View
                        android:id="@+id/progressLine2"
                        android:layout_width="0dp"
                        android:layout_height="4dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress_line_done" />

                    <View
                        android:id="@+id/progressDot3"
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:background="@drawable/bg_progress_current" />

                    <View
                        android:id="@+id/progressLine3"
                        android:layout_width="0dp"
                        android:layout_height="4dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_progress_line_pending" />

                    <View
                        android:id="@+id/progressDot4"
                        android:layout_width="12dp"
                        android:layout_height="12dp"
                        android:background="@drawable/bg_progress_pending" />

                </LinearLayout>

                <LinearLayout
                    android:id="@+id/progressLabels"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:orientation="horizontal"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/progressTrack">

                    <TextView
                        android:id="@+id/tvStep1"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="start"
                        android:text="已下单"
                        android:textColor="@color/delivery_orange"
                        android:textSize="11sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tvStep2"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:text="商家备餐"
                        android:textColor="@color/delivery_orange"
                        android:textSize="11sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tvStep3"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:text="配送中"
                        android:textColor="@color/delivery_orange"
                        android:textSize="11sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tvStep4"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="end"
                        android:text="已送达"
                        android:textColor="@color/text_tertiary"
                        android:textSize="11sp" />

                </LinearLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardRider"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:padding="16dp">

                <TextView
                    android:id="@+id/tvRiderAvatar"
                    android:layout_width="54dp"
                    android:layout_height="54dp"
                    android:background="@drawable/bg_avatar"
                    android:gravity="center"
                    android:text="周"
                    android:textColor="@color/white"
                    android:textSize="20sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvRiderName"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="12dp"
                    android:text="周师傅"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toEndOf="@id/tvRiderAvatar"
                    app:layout_constraintTop_toTopOf="@id/tvRiderAvatar" />

                <TextView
                    android:id="@+id/tvRiderRating"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:background="@drawable/bg_service_tag"
                    android:text="4.9 分 · 准时送达"
                    android:textColor="@color/service_green"
                    android:textSize="11sp"
                    android:textStyle="bold"
                    app:layout_constraintBaseline_toBaselineOf="@id/tvRiderName"
                    app:layout_constraintStart_toEndOf="@id/tvRiderName" />

                <TextView
                    android:id="@+id/tvRiderInfo"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="12dp"
                    android:layout_marginTop="5dp"
                    android:text="已完成 2,836 单 · 本次由专送骑手配送"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/tvRiderAvatar"
                    app:layout_constraintTop_toBottomOf="@id/tvRiderName" />

                <TextView
                    android:id="@+id/btnContactRider"
                    android:layout_width="0dp"
                    android:layout_height="44dp"
                    android:layout_marginTop="16dp"
                    android:layout_marginEnd="5dp"
                    android:background="@drawable/bg_button_primary"
                    android:clickable="true"
                    android:drawableStart="@drawable/ic_phone"
                    android:drawablePadding="7dp"
                    android:focusable="true"
                    android:gravity="center"
                    android:text="联系骑手"
                    android:textColor="@color/white"
                    android:textSize="14sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toStartOf="@id/btnTipRider"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvRiderAvatar" />

                <TextView
                    android:id="@+id/btnTipRider"
                    android:layout_width="0dp"
                    android:layout_height="44dp"
                    android:layout_marginStart="5dp"
                    android:background="@drawable/bg_button_secondary"
                    android:clickable="true"
                    android:drawableStart="@drawable/ic_gift"
                    android:drawablePadding="7dp"
                    android:focusable="true"
                    android:gravity="center"
                    android:text="打赏 ¥5"
                    android:textColor="@color/delivery_orange_dark"
                    android:textSize="14sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/btnContactRider"
                    app:layout_constraintTop_toTopOf="@id/btnContactRider" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <LinearLayout
                android:id="@+id/cardFood"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:orientation="vertical"
                android:padding="16dp">

                <TextView
                    android:id="@+id/tvStoreName"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="谷田稻香 · 世纪大道店"
                    android:textColor="@color/text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tvStoreMeta"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:layout_marginBottom="8dp"
                    android:text="4 件餐品 · 商家已出餐"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp" />

                <include
                    android:id="@+id/foodItem1"
                    layout="@layout/item_food"
                    android:layout_width="match_parent"
                    android:layout_height="72dp" />

                <include
                    android:id="@+id/foodItem2"
                    layout="@layout/item_food"
                    android:layout_width="match_parent"
                    android:layout_height="72dp" />

                <include
                    android:id="@+id/foodItem3"
                    layout="@layout/item_food"
                    android:layout_width="match_parent"
                    android:layout_height="72dp" />

                <include
                    android:id="@+id/foodItem4"
                    layout="@layout/item_food"
                    android:layout_width="match_parent"
                    android:layout_height="72dp" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="8dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:id="@+id/feeToggle"
                    android:layout_width="match_parent"
                    android:layout_height="50dp"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/tvFeeToggleTitle"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="费用明细"
                        android:textColor="@color/text_primary"
                        android:textSize="14sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tvTotalSummary"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="实付 ¥98.40"
                        android:textColor="@color/text_primary"
                        android:textSize="14sp"
                        android:textStyle="bold"
                        tools:text="实付 ¥98.40" />

                    <ImageView
                        android:id="@+id/ivFeeArrow"
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:layout_marginStart="5dp"
                        android:contentDescription="展开费用明细"
                        android:src="@drawable/ic_chevron_down" />

                </LinearLayout>

                <LinearLayout
                    android:id="@+id/feeDetails"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_fee_panel"
                    android:orientation="vertical"
                    android:padding="12dp"
                    android:visibility="gone"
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
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvFoodSubtotal"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥99.40"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp" />

                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="配送费"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvDeliveryFee"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥3.00"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp" />

                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="红包抵扣"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvDiscount"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="-¥4.00"
                            android:textColor="@color/delivery_orange"
                            android:textSize="13sp" />

                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/tipFeeRow"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:orientation="horizontal"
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
                            android:text="¥5.00"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp" />

                    </LinearLayout>

                    <View
                        android:layout_width="match_parent"
                        android:layout_height="1dp"
                        android:layout_marginTop="12dp"
                        android:layout_marginBottom="12dp"
                        android:background="@color/divider" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="实付合计"
                            android:textColor="@color/text_primary"
                            android:textSize="14sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/tvPaidTotal"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥98.40"
                            android:textColor="@color/delivery_orange"
                            android:textSize="20sp"
                            android:textStyle="bold"
                            tools:text="¥98.40" />

                    </LinearLayout>

                </LinearLayout>

            </LinearLayout>

        </LinearLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `MainActivity.kt`

```kotlin
package com.example.deliverytracking

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.Window
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.transition.TransitionManager
import com.example.deliverytracking.databinding.ActivityMainBinding
import com.example.deliverytracking.databinding.ItemFoodBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val handler = Handler(Looper.getMainLooper())
    private var feesExpanded = false
    private var hasTipped = false
    private var riderProgress = 0.66f

    private val basePaidTotal = 98.40
    private val tipAmount = 5.00
    private val deliveryDeadlineMillis by lazy {
        System.currentTimeMillis() + DELIVERY_DURATION_MILLIS
    }

    private val foods = listOf(
        FoodItem(
            name = "招牌黑椒牛肉饭",
            specification = "标准份 · 微辣",
            quantity = 1,
            unitPrice = 32.00,
            thumbText = "牛",
            thumbColor = R.color.food_orange
        ),
        FoodItem(
            name = "照烧鸡排饭",
            specification = "加溏心蛋 · 正常饭量",
            quantity = 1,
            unitPrice = 29.80,
            thumbText = "鸡",
            thumbColor = R.color.food_yellow
        ),
        FoodItem(
            name = "清炒时蔬",
            specification = "少油 · 单份",
            quantity = 1,
            unitPrice = 16.80,
            thumbText = "蔬",
            thumbColor = R.color.food_green
        ),
        FoodItem(
            name = "红豆椰奶西米露",
            specification = "常温 · 500ml",
            quantity = 1,
            unitPrice = 20.80,
            thumbText = "饮",
            thumbColor = R.color.food_red
        )
    )

    private val countdownRunnable = object : Runnable {
        override fun run() {
            updateCountdown()
            handler.postDelayed(this, COUNTDOWN_REFRESH_INTERVAL)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureSystemBars()
        bindMockData()
        bindInteractions()

        binding.trackingMap.setRiderProgress(riderProgress, animate = false)
        handler.post(countdownRunnable)
    }

    private fun configureSystemBars() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.map_background_top)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.page_background)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        window.attributes = window.attributes.apply {
            flags = flags and Window.FEATURE_ACTION_BAR.inv()
        }
    }

    private fun bindMockData() {
        val itemBindings = listOf(
            binding.foodItem1,
            binding.foodItem2,
            binding.foodItem3,
            binding.foodItem4
        )

        itemBindings.zip(foods).forEach { (itemBinding, food) ->
            bindFoodItem(itemBinding, food)
        }

        binding.tvFoodSubtotal.text = formatCurrency(foods.sumOf { it.totalPrice })
        binding.tvDeliveryFee.text = formatCurrency(3.00)
        binding.tvDiscount.text = "-${formatCurrency(4.00)}"
        updatePaidTotal()
    }

    private fun bindFoodItem(itemBinding: ItemFoodBinding, food: FoodItem) {
        itemBinding.tvFoodName.text = food.name
        itemBinding.tvFoodSpec.text = food.specification
        itemBinding.tvFoodQuantity.text = "×${food.quantity}"
        itemBinding.tvFoodPrice.text = formatCurrency(food.totalPrice)
        itemBinding.tvFoodThumb.text = food.thumbText
        itemBinding.tvFoodThumb.backgroundTintList =
            ContextCompat.getColorStateList(this, food.thumbColor)
    }

    private fun bindInteractions() {
        binding.feeToggle.setOnClickListener {
            setFeesExpanded(!feesExpanded)
        }

        binding.btnContactRider.setOnClickListener {
            binding.btnContactRider.isEnabled = false
            binding.btnContactRider.alpha = 0.72f
            binding.btnContactRider.text = "正在呼叫"

            Toast.makeText(
                this,
                "正在通过隐私号码联系周师傅",
                Toast.LENGTH_SHORT
            ).show()

            handler.postDelayed({
                if (!isFinishing && !isDestroyed) {
                    binding.btnContactRider.isEnabled = true
                    binding.btnContactRider.alpha = 1f
                    binding.btnContactRider.text = "联系骑手"
                    binding.btnContactRider.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_phone,
                        0,
                        0,
                        0
                    )
                }
            }, CONTACT_FEEDBACK_DURATION)
        }

        binding.btnTipRider.setOnClickListener {
            if (hasTipped) {
                Toast.makeText(this, "已为骑手打赏 ¥5.00", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            hasTipped = true
            binding.btnTipRider.text = "已打赏 ¥5"
            binding.btnTipRider.setCompoundDrawablesWithIntrinsicBounds(
                R.drawable.ic_gift,
                0,
                0,
                0
            )
            binding.tipFeeRow.visibility = View.VISIBLE
            updatePaidTotal()
            setFeesExpanded(true)

            Toast.makeText(
                this,
                "打赏已送达，感谢你的认可",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.trackingMap.setOnClickListener {
            riderProgress = (riderProgress + 0.07f).coerceAtMost(0.88f)
            binding.trackingMap.setRiderProgress(riderProgress, animate = true)

            binding.tvMapHint.text = "骑手位置已更新"
            binding.tvStatusDescription.text = when {
                riderProgress >= 0.84f -> "骑手即将到达，请留意电话"
                riderProgress >= 0.74f -> "骑手已进入你所在的街区"
                else -> "骑手正沿滨河路向你赶来"
            }

            handler.removeCallbacks(resetMapHintRunnable)
            handler.postDelayed(resetMapHintRunnable, MAP_HINT_DURATION)
        }
    }

    private val resetMapHintRunnable = Runnable {
        if (!isFinishing && !isDestroyed) {
            binding.tvMapHint.text = "点击地图刷新位置"
        }
    }

    private fun setFeesExpanded(expanded: Boolean) {
        if (feesExpanded == expanded &&
            binding.feeDetails.visibility == if (expanded) View.VISIBLE else View.GONE
        ) {
            return
        }

        feesExpanded = expanded
        TransitionManager.beginDelayedTransition(binding.contentColumn)

        binding.feeDetails.visibility = if (expanded) View.VISIBLE else View.GONE
        binding.ivFeeArrow.setImageResource(
            if (expanded) R.drawable.ic_chevron_up
            else R.drawable.ic_chevron_down
        )
        binding.ivFeeArrow.contentDescription =
            if (expanded) "收起费用明细" else "展开费用明细"
    }

    private fun updatePaidTotal() {
        val paidTotal = basePaidTotal + if (hasTipped) tipAmount else 0.0
        val formatted = formatCurrency(paidTotal)

        binding.tvPaidTotal.text = formatted
        binding.tvTotalSummary.text = "实付 $formatted"
    }

    private fun updateCountdown() {
        val remainingMillis =
            (deliveryDeadlineMillis - System.currentTimeMillis()).coerceAtLeast(0L)

        val remainingMinutes = ceil(
            remainingMillis / 60_000.0
        ).toInt()

        val etaFormatter = SimpleDateFormat("HH:mm", Locale.CHINA)
        val etaText = etaFormatter.format(Date(deliveryDeadlineMillis))

        binding.tvCountdown.text = when {
            remainingMillis <= 0L -> "即将送达"
            remainingMinutes <= 1 -> "1 分钟"
            else -> "$remainingMinutes 分钟"
        }
        binding.tvEta.text = "预计 $etaText 送达"

        if (remainingMillis <= 5 * 60_000L) {
            binding.tvDeliveryStatus.text = "骑手即将到达"
            binding.tvStatusDescription.text = "请保持电话畅通，准备接收餐品"
        }
    }

    private fun formatCurrency(value: Double): String {
        return String.format(Locale.CHINA, "¥%.2f", value)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private data class FoodItem(
        val name: String,
        val specification: String,
        val quantity: Int,
        val unitPrice: Double,
        val thumbText: String,
        val thumbColor: Int
    ) {
        val totalPrice: Double
            get() = unitPrice * quantity
    }

    private companion object {
        const val DELIVERY_DURATION_MILLIS = 29 * 60 * 1000L
        const val COUNTDOWN_REFRESH_INTERVAL = 1000L
        const val CONTACT_FEEDBACK_DURATION = 1800L
        const val MAP_HINT_DURATION = 1800L
    }
}
```

### `TrackingMapView.kt`

```kotlin
package com.example.deliverytracking

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import kotlin.math.atan2

class TrackingMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blockBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val roadEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val minorRoadPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pendingRoutePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val completedRoutePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val markerStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelTextPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val routePath = Path()
    private val completedRoutePath = Path()
    private val routeMeasure = PathMeasure()
    private val position = FloatArray(2)
    private val tangent = FloatArray(2)

    private var riderProgress = 0.66f
    private var progressAnimator: ValueAnimator? = null

    init {
        isClickable = true
        isFocusable = true

        blockPaint.color = color(R.color.map_block)
        blockBorderPaint.apply {
            color = color(R.color.map_block_border)
            style = Paint.Style.STROKE
            strokeWidth = dp(1f)
        }

        roadEdgePaint.apply {
            color = color(R.color.map_road_edge)
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        roadPaint.apply {
            color = color(R.color.map_road)
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        minorRoadPaint.apply {
            color = Color.argb(150, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = dp(9f)
            strokeCap = Paint.Cap.ROUND
        }

        pendingRoutePaint.apply {
            color = color(R.color.map_route_pending)
            style = Paint.Style.STROKE
            strokeWidth = dp(4f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(6f)), 0f)
        }

        completedRoutePaint.apply {
            color = color(R.color.delivery_orange)
            style = Paint.Style.STROKE
            strokeWidth = dp(5f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        markerStrokePaint.apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(2f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        labelPaint.apply {
            color = Color.argb(232, 255, 255, 255)
            style = Paint.Style.FILL
            setShadowLayer(dp(4f), 0f, dp(2f), Color.argb(35, 0, 0, 0))
        }

        labelTextPaint.apply {
            color = color(R.color.text_primary)
            textSize = sp(11f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    fun setRiderProgress(progress: Float, animate: Boolean = true) {
        val target = progress.coerceIn(0f, 1f)
        progressAnimator?.cancel()

        if (!animate) {
            riderProgress = target
            invalidate()
            return
        }

        progressAnimator = ValueAnimator.ofFloat(riderProgress, target).apply {
            duration = 650L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                riderProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        drawBackground(canvas)
        drawBlocks(canvas)
        drawRoads(canvas)
        buildRoute()
        drawRoute(canvas)
        drawLocationMarkers(canvas)
        drawRider(canvas)
    }

    private fun drawBackground(canvas: Canvas) {
        backgroundPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            height.toFloat(),
            color(R.color.map_background_top),
            color(R.color.map_background_bottom),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)
        backgroundPaint.shader = null
    }

    private fun drawBlocks(canvas: Canvas) {
        val blocks = listOf(
            RectF(0.03f, 0.16f, 0.23f, 0.38f),
            RectF(0.31f, 0.08f, 0.53f, 0.28f),
            RectF(0.64f, 0.08f, 0.83f, 0.27f),
            RectF(0.86f, 0.10f, 1.04f, 0.32f),
            RectF(-0.04f, 0.48f, 0.19f, 0.66f),
            RectF(0.28f, 0.42f, 0.48f, 0.62f),
            RectF(0.58f, 0.39f, 0.79f, 0.57f),
            RectF(0.84f, 0.42f, 1.04f, 0.61f),
            RectF(0.03f, 0.76f, 0.25f, 0.96f),
            RectF(0.35f, 0.72f, 0.56f, 0.94f),
            RectF(0.67f, 0.70f, 0.88f, 0.92f)
        )

        blocks.forEach { normalized ->
            val rect = RectF(
                normalized.left * width,
                normalized.top * height,
                normalized.right * width,
                normalized.bottom * height
            )
            canvas.drawRoundRect(rect, dp(7f), dp(7f), blockPaint)
            canvas.drawRoundRect(rect, dp(7f), dp(7f), blockBorderPaint)
        }

        markerPaint.color = Color.argb(75, 58, 139, 102)
        canvas.drawCircle(width * 0.54f, height * 0.22f, dp(13f), markerPaint)
        canvas.drawCircle(width * 0.76f, height * 0.77f, dp(9f), markerPaint)
    }

    private fun drawRoads(canvas: Canvas) {
        val mainRoad = Path().apply {
            moveTo(-dp(20f), height * 0.72f)
            cubicTo(
                width * 0.25f,
                height * 0.55f,
                width * 0.57f,
                height * 0.46f,
                width + dp(20f),
                height * 0.22f
            )
        }

        roadEdgePaint.strokeWidth = dp(30f)
        roadPaint.strokeWidth = dp(26f)
        canvas.drawPath(mainRoad, roadEdgePaint)
        canvas.drawPath(mainRoad, roadPaint)

        val crossRoad = Path().apply {
            moveTo(width * 0.25f, -dp(12f))
            cubicTo(
                width * 0.27f,
                height * 0.32f,
                width * 0.30f,
                height * 0.62f,
                width * 0.34f,
                height + dp(18f)
            )
        }

        roadEdgePaint.strokeWidth = dp(22f)
        roadPaint.strokeWidth = dp(18f)
        canvas.drawPath(crossRoad, roadEdgePaint)
        canvas.drawPath(crossRoad, roadPaint)

        canvas.drawLine(
            width * 0.58f,
            -dp(10f),
            width * 0.59f,
            height + dp(10f),
            minorRoadPaint
        )
        canvas.drawLine(
            -dp(10f),
            height * 0.36f,
            width + dp(10f),
            height * 0.34f,
            minorRoadPaint
        )
        canvas.drawLine(
            width * 0.82f,
            -dp(10f),
            width * 0.79f,
            height + dp(10f),
            minorRoadPaint
        )
    }

    private fun buildRoute() {
        routePath.reset()
        routePath.moveTo(width * 0.14f, height * 0.77f)
        routePath.cubicTo(
            width * 0.30f,
            height * 0.62f,
            width * 0.54f,
            height * 0.55f,
            width * 0.65f,
            height * 0.40f
        )
        routePath.cubicTo(
            width * 0.72f,
            height * 0.31f,
            width * 0.78f,
            height * 0.27f,
            width * 0.86f,
            height * 0.22f
        )
        routeMeasure.setPath(routePath, false)
    }

    private fun drawRoute(canvas: Canvas) {
        canvas.drawPath(routePath, pendingRoutePaint)

        completedRoutePath.reset()
        routeMeasure.getSegment(
            0f,
            routeMeasure.length * riderProgress,
            completedRoutePath,
            true
        )
        canvas.drawPath(completedRoutePath, completedRoutePaint)
    }

    private fun drawLocationMarkers(canvas: Canvas) {
        val merchant = PointF(width * 0.14f, height * 0.77f)
        val destination = PointF(width * 0.86f, height * 0.22f)

        drawMerchantMarker(canvas, merchant)
        drawDestinationMarker(canvas, destination)

        drawLabel(
            canvas = canvas,
            text = "谷田稻香",
            centerX = merchant.x,
            bottomY = merchant.y - dp(18f)
        )

        drawLabel(
            canvas = canvas,
            text = "送达位置",
            centerX = destination.x,
            bottomY = destination.y - dp(18f)
        )
    }

    private fun drawMerchantMarker(canvas: Canvas, point: PointF) {
        markerPaint.color = Color.argb(38, 0, 0, 0)
        canvas.drawCircle(point.x, point.y + dp(3f), dp(12f), markerPaint)

        markerPaint.color = color(R.color.delivery_orange)
        canvas.drawCircle(point.x, point.y, dp(11f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawRoundRect(
            point.x - dp(5f),
            point.y - dp(4f),
            point.x + dp(5f),
            point.y + dp(5f),
            dp(2f),
            dp(2f),
            markerPaint
        )

        markerStrokePaint.color = color(R.color.delivery_orange)
        markerStrokePaint.strokeWidth = dp(1.5f)
        canvas.drawLine(
            point.x - dp(6f),
            point.y - dp(4f),
            point.x,
            point.y - dp(8f),
            markerStrokePaint
        )
        canvas.drawLine(
            point.x,
            point.y - dp(8f),
            point.x + dp(6f),
            point.y - dp(4f),
            markerStrokePaint
        )
    }

    private fun drawDestinationMarker(canvas: Canvas, point: PointF) {
        markerPaint.color = Color.argb(38, 0, 0, 0)
        canvas.drawCircle(point.x, point.y + dp(3f), dp(12f), markerPaint)

        markerPaint.color = color(R.color.service_green)
        canvas.drawCircle(point.x, point.y, dp(11f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(point.x, point.y, dp(4f), markerPaint)
    }

    private fun drawRider(canvas: Canvas) {
        routeMeasure.getPosTan(
            routeMeasure.length * riderProgress,
            position,
            tangent
        )

        val x = position[0]
        val y = position[1]
        val angle = Math.toDegrees(
            atan2(tangent[1], tangent[0]).toDouble()
        ).toFloat()

        markerPaint.color = Color.argb(42, 0, 0, 0)
        canvas.drawCircle(x, y + dp(4f), dp(17f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(16f), markerPaint)

        markerPaint.color = color(R.color.delivery_orange)
        canvas.drawCircle(x, y, dp(13f), markerPaint)

        canvas.save()
        canvas.rotate(angle, x, y)

        markerStrokePaint.color = Color.WHITE
        markerStrokePaint.strokeWidth = dp(1.8f)

        canvas.drawCircle(x - dp(5f), y + dp(4f), dp(3.5f), markerStrokePaint)
        canvas.drawCircle(x + dp(5f), y + dp(4f), dp(3.5f), markerStrokePaint)
        canvas.drawLine(
            x - dp(5f),
            y + dp(4f),
            x,
            y - dp(2f),
            markerStrokePaint
        )
        canvas.drawLine(
            x,
            y - dp(2f),
            x + dp(5f),
            y + dp(4f),
            markerStrokePaint
        )
        canvas.drawLine(
            x - dp(2f),
            y + dp(4f),
            x + dp(2f),
            y + dp(4f),
            markerStrokePaint
        )
        canvas.drawCircle(x, y - dp(6f), dp(2f), markerPaint.apply {
            color = Color.WHITE
        })

        canvas.restore()
    }

    private fun drawLabel(
        canvas: Canvas,
        text: String,
        centerX: Float,
        bottomY: Float
    ) {
        val horizontalPadding = dp(8f)
        val verticalPadding = dp(5f)
        val textWidth = labelTextPaint.measureText(text)
        val fontMetrics = labelTextPaint.fontMetrics
        val textHeight = fontMetrics.descent - fontMetrics.ascent

        val left = (centerX - textWidth / 2f - horizontalPadding)
            .coerceIn(dp(6f), width - textWidth - horizontalPadding * 2f - dp(6f))
        val top = bottomY - textHeight - verticalPadding * 2f
        val rect = RectF(
            left,
            top,
            left + textWidth + horizontalPadding * 2f,
            bottomY
        )

        canvas.drawRoundRect(rect, dp(6f), dp(6f), labelPaint)
        canvas.drawText(
            text,
            rect.left + horizontalPadding,
            rect.top + verticalPadding - fontMetrics.ascent,
            labelTextPaint
        )
    }

    override fun onDetachedFromWindow() {
        progressAnimator?.cancel()
        super.onDetachedFromWindow()
    }

    private fun color(resourceId: Int): Int {
        return ContextCompat.getColor(context, resourceId)
    }

    private fun dp(value: Float): Float = value * density

    private fun sp(value: Float): Float {
        return value * resources.displayMetrics.scaledDensity
    }
}
```