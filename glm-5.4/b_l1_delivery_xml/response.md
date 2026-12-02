设计思路：整体采用暖橙（#FF6B35）为主色、深蓝灰（#1F2937）为文字色、浅米白（#F7F8FA）为背景，营造外卖场景的活力感；所有卡片统一 16dp 圆角 + 柔和投影，页面留白 16dp。地图区域用自定义 View（Canvas 绘制街道网格、弧形路径动画、起点/终点/骑手标记）。核心状态卡片用带描边的 LayerDrawable，倒计时用大号高亮数字；4 段进度条用自绘 View。费用明细折叠用展开动画，所有点击带缩放反馈与 Toast。

---

### res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="brand_orange">#FF6B35</color>
    <color name="brand_orange_light">#FFF1EA</color>
    <color name="brand_orange_dark">#E5551F</color>
    <color name="text_primary">#1F2937</color>
    <color name="text_secondary">#6B7280</color>
    <color name="text_tertiary">#9CA3AF</color>
    <color name="bg_page">#F5F6F8</color>
    <color name="card_white">#FFFFFF</color>
    <color name="divider">#EEF0F3</color>
    <color name="map_bg">#E8EDF2</color>
    <color name="map_road">#FFFFFF</color>
    <color name="map_road_minor">#F2F5F8</color>
    <color name="map_park">#D8EAD9</color>
    <color name="map_water">#CFE3F0</color>
    <color name="route_color">#FF6B35</color>
    <color name="rider_blue">#2F80ED</color>
    <color name="star_yellow">#F5A623</color>
    <color="green_success">#27AE60</color>
    <color="white">#FFFFFF</color>
    <color name="black_10">#1A000000</color>
    <color name="shadow_card">#14000000</color>
</resources>
```

### res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/card_white" />
    <corners android:radius="16dp" />
    <stroke android:width="0.5dp" android:color="@color/divider" />
</shape>
```

### res/drawable/bg_status_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:top="0dp" android:bottom="2dp">
        <shape android:shape="rectangle">
            <solid android:color="@color/card_white" />
            <corners android:radius="16dp" />
        </shape>
    </item>
    <item android:bottom="2dp">
        <shape android:shape="rectangle">
            <corners android:radius="16dp" />
            <gradient
                android:startColor="@color/brand_orange"
                android:endColor="@color/brand_orange_dark"
                android:angle="0" />
        </shape>
    </item>
</layer-list>
```

### res/drawable/bg_countdown.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_orange_light" />
    <corners android:radius="10dp" />
</shape>
```

### res/drawable/bg_btn_primary.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/black_10">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_orange" />
            <corners android:radius="20dp" />
        </shape>
    </item>
</ripple>
```

### res/drawable/bg_btn_secondary.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/black_10">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/white" />
            <corners android:radius="20dp" />
            <stroke android:width="1dp" android:color="@color/brand_orange" />
        </shape>
    </item>
</ripple>
```

### res/drawable/bg_tag_rating.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_orange_light" />
    <corners android:radius="6dp" />
</shape>
```

### res/drawable/bg_avatar_placeholder.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="oval">
            <gradient
                android:startColor="@color/brand_orange"
                android:endColor="@color/brand_orange_dark"
                android:angle="315" />
        </shape>
    </item>
    <item android:gravity="center" android:width="24dp" android:height="24dp">
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="24dp" android:height="24dp"
            android:viewportWidth="24" android:viewportHeight="24">
            <path
                android:fillColor="#FFFFFF"
                android:pathData="M12,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4zM12,14c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z" />
        </vector>
    </item>
</layer-list>
```

### res/drawable/bg_dish_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="#FDEBDD"
        android:endColor="#F7D9C4"
        android:angle="315" />
    <corners android:radius="10dp" />
</shape>
```

### res/drawable/bg_map_overlay_bottom.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="#00F5F6F8"
        android:endColor="#F5F6F8"
        android:angle="90" />
</shape>
```

### res/drawable/bg_shop_tag.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#EEF4FF" />
    <corners android:radius="6dp" />
</shape>
```

### res/drawable/ic_chevron_down.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp" android:height="16dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="@color/text_secondary"
        android:pathData="M7.41,8.59L12,13.17l4.59,-4.58L18,10l-6,6 -6,-6z" />
</vector>
```

### res/layout/item_dish.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:paddingTop="10dp"
    android:paddingBottom="10dp">

    <View
        android:id="@+id/vThumb"
        android:layout_width="52dp"
        android:layout_height="52dp"
        android:background="@drawable/bg_dish_thumb"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvPrice"
        app:layout_constraintStart_toEndOf="@id/vThumb"
        app:layout_constraintTop_toTopOf="@id/vThumb"
        tools:text="香辣鸡腿堡" />

    <TextView
        android:id="@+id/tvSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_tertiary"
        android:textSize="12sp"
        app:layout_constraintEnd_toStartOf="@id/tvPrice"
        app:layout_constraintStart_toStartOf="@id/tvName"
        app:layout_constraintTop_toBottomOf="@id/tvName"
        tools:text="微辣 / 加芝士" />

    <TextView
        android:id="@+id/tvQty"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:textColor="@color/text_secondary"
        android:textSize="12sp"
        app:layout_constraintStart_toStartOf="@id/tvName"
        app:layout_constraintTop_toBottomOf="@id/tvSpec"
        tools:text="x1" />

    <TextView
        android:id="@+id/tvPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_primary"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="@id/vThumb"
        app:layout_constraintEnd_toEndOf="parent"
        tools:text="¥22.0" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    android:fillViewport="true">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content">

        <!-- 1. 地图区域 -->
        <com.example.deliverytrack.DeliveryMapView
            android:id="@+id/mapView"
            android:layout_width="0dp"
            android:layout_height="260dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <View
            android:id="@+id/vMapOverlay"
            android:layout_width="0dp"
            android:layout_height="60dp"
            android:background="@drawable/bg_map_overlay_bottom"
            app:layout_constraintBottom_toBottomOf="@id/mapView"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent" />

        <TextView
            android:id="@+id/tvMapHint"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="40dp"
            android:layout_marginStart="16dp"
            android:background="@drawable/bg_card"
            android:elevation="4dp"
            android:paddingStart="12dp"
            android:paddingTop="6dp"
            android:paddingEnd="12dp"
            android:paddingBottom="6dp"
            android:text="距您 1.2km · 骑手正在赶来的路上"
            android:textColor="@color/text_primary"
            android:textSize="12sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <!-- 2. 状态核心卡片 -->
        <LinearLayout
            android:id="@+id/cardStatus"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="-28dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_status_card"
            android:elevation="6dp"
            android:orientation="vertical"
            android:padding="20dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/mapView">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content">

                <TextView
                    android:id="@+id/tvStatus"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="骑手配送中"
                    android:textColor="@color/text_primary"
                    android:textSize="20sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvStatusSub"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:text="骑手已取餐，正快马加鞭向您驶来"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvStatus" />

                <TextView
                    android:id="@+id/tvCountdown"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_countdown"
                    android:paddingStart="12dp"
                    android:paddingTop="6dp"
                    android:paddingEnd="12dp"
                    android:paddingBottom="6dp"
                    android:textColor="@color/brand_orange"
                    android:textSize="18sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tvStatus"
                    tools:text="预计 12:35 送达" />

                <TextView
                    android:id="@+id/tvCountdownLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="预计送达"
                    android:textColor="@color/text_tertiary"
                    android:textSize="11sp"
                    app:layout_constraintEnd_toEndOf="@id/tvCountdown"
                    app:layout_constraintTop_toBottomOf="@id/tvCountdown" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <com.example.deliverytrack.StepProgressView
                android:id="@+id/stepProgress"
                android:layout_width="match_parent"
                android:layout_height="64dp"
                android:layout_marginTop="20dp" />

        </LinearLayout>

        <!-- 3. 骑手信息卡片 -->
        <LinearLayout
            android:id="@+id/cardRider"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="12dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_card"
            android:elevation="2dp"
            android:orientation="vertical"
            android:padding="16dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardStatus">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content">

                <ImageView
                    android:id="@+id/ivAvatar"
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_avatar_placeholder"
                    android:contentDescription="骑手头像"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvRiderName"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="12dp"
                    android:text="王师傅"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toEndOf="@id/ivAvatar"
                    app:layout_constraintTop_toTopOf="@id/ivAvatar" />

                <TextView
                    android:id="@+id/tvRiderScore"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:background="@drawable/bg_tag_rating"
                    android:paddingStart="6dp"
                    android:paddingTop="2dp"
                    android:paddingEnd="6dp"
                    android:paddingBottom="2dp"
                    android:text="★ 4.9"
                    android:textColor="@color/star_yellow"
                    android:textSize="11sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/tvRiderName"
                    app:layout_constraintStart_toEndOf="@id/tvRiderName"
                    app:layout_constraintTop_toTopOf="@id/tvRiderName" />

                <TextView
                    android:id="@+id/tvRiderMeta"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="3dp"
                    android:text="已完成 1286 单 · 准时率 98%"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="@id/tvRiderName"
                    app:layout_constraintTop_toBottomOf="@id/tvRiderName" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/btnCall"
                    android:layout_width="0dp"
                    android:layout_height="40dp"
                    android:layout_marginEnd="8dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_btn_primary"
                    android:gravity="center"
                    android:text="📞 联系骑手"
                    android:textColor="@color/white"
                    android:textSize="14sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/btnReward"
                    android:layout_width="0dp"
                    android:layout_height="40dp"
                    android:layout_marginStart="8dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_btn_secondary"
                    android:gravity="center"
                    android:text="🎁 打赏骑手"
                    android:textColor="@color/brand_orange"
                    android:textSize="14sp"
                    android:textStyle="bold" />

            </LinearLayout>

        </LinearLayout>

        <!-- 4. 餐品与费用卡片 -->
        <LinearLayout
            android:id="@+id/cardOrder"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="12dp"
            android:layout_marginEnd="16dp"
            android:layout_marginBottom="24dp"
            android:background="@drawable/bg_card"
            android:elevation="2dp"
            android:orientation="vertical"
            android:padding="16dp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardRider">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content">

                <TextView
                    android:id="@+id/tvShopName"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="汉堡先生（中关村店）"
                    android:textColor="@color/text_primary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvShopTag"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:background="@drawable/bg_shop_tag"
                    android:paddingStart="6dp"
                    android:paddingTop="2dp"
                    android:paddingEnd="6dp"
                    android:paddingBottom="2dp"
                    android:text="美团专送"
                    android:textColor="@color/rider_blue"
                    android:textSize="10sp"
                    app:layout_constraintBottom_toBottomOf="@id/tvShopName"
                    app:layout_constraintStart_toEndOf="@id/tvShopName"
                    app:layout_constraintTop_toTopOf="@id/tvShopName" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <View
                android:layout_width="match_parent"
                android:layout_height="0.5dp"
                android:layout_marginTop="12dp"
                android:background="@color/divider" />

            <LinearLayout
                android:id="@+id/layoutDishes"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:orientation="vertical" />

            <View
                android:layout_width="match_parent"
                android:layout_height="0.5dp"
                android:background="@color/divider" />

            <!-- 可展开的费用明细 -->
            <LinearLayout
                android:id="@+id/layoutFeeDetail"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:visibility="gone">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:paddingTop="10dp">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="餐品小计"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:id="@+id/tvFeeSubtotal"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent"
                        tools:text="¥91.0" />

                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:paddingTop="6dp">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="打包费"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:id="@+id/tvFeePack"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent"
                        tools:text="¥4.0" />

                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:paddingTop="6dp">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="优惠券"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:id="@+id/tvFeeCoupon"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="-¥10.0"
                        android:textColor="@color/brand_orange"
                        android:textSize="13sp"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                </androidx.constraintlayout.widget.ConstraintLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="0.5dp"
                    android:layout_marginTop="12dp"
                    android:background="@color/divider" />

            </LinearLayout>

            <!-- 汇总行（点击展开/收起） -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/layoutSummary"
                android:layout_width="match_parent"
                android:layout_height="52dp">

                <TextView
                    android:id="@+id/tvFeeDelivery"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="配送费 ¥6.0"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvTotal"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="4dp"
                    android:text="实付 ¥91.0"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/ivChevron"
                    app:layout_constraintTop_toTopOf="parent" />

                <ImageView
                    android:id="@+id/ivChevron"
                    android:layout_width="18dp"
                    android:layout_height="18dp"
                    android:contentDescription="展开明细"
                    android:src="@drawable/ic_chevron_down"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

            </androidx.constraintlayout.widget.ConstraintLayout>

        </LinearLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>

</androidx.core.widget.NestedScrollView>
```

### StepProgressView.kt（res 同级，包 `com.example.deliverytrack`）

```kotlin
package com.example.deliverytrack

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.example.deliverytrack.R

class StepProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var currentStep = 2 // 0..3

    private val steps = listOf("已下单", "商家备餐", "配送中", "已送达")

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 3f.dp()
        strokeCap = Paint.Cap.ROUND
        color = context.getColor(R.color.divider)
    }

    private val activeLinePaint = Paint(linePaint).apply {
        color = context.getColor(R.color.brand_orange)
    }

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f.dp()
        color = context.getColor(R.color.brand_orange)
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 11f.dp()
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    fun setStep(step: Int) {
        currentStep = step.coerceIn(0, 3)
        invalidate()
    }

    private fun Float.dp() = this * resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val cy = 12f.dp()
        val stepW = w / steps.size
        val cxList = steps.indices.map { stepW * it + stepW / 2 }

        // 连接线
        for (i in 0 until steps.size - 1) {
            val paint = if (i < currentStep) activeLinePaint else linePaint
            canvas.drawLine(cxList[i] + 10f.dp(), cy, cxList[i + 1] - 10f.dp(), cy, paint)
        }

        // 圆点与文字
        for (i in steps.indices) {
            val cx = cxList[i]
            val done = i <= currentStep
            circlePaint.color = context.getColor(
                if (done) R.color.brand_orange else R.color.divider
            )
            canvas.drawCircle(cx, cy, 5f.dp(), circlePaint)
            if (i == currentStep) {
                canvas.drawCircle(cx, cy, 10f.dp(), ringPaint)
            }
            textPaint.color = context.getColor(
                if (done) R.color.text_primary else R.color.text_tertiary
            )
            canvas.drawText(steps[i], cx, cy + 22f.dp(), textPaint)
        }
    }
}
```

### DeliveryMapView.kt

```kotlin
package com.example.deliverytrack

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val density get() = resources.displayMetrics.density
    private fun Float.dp() = this * density

    private val bgPaint = Paint().apply {
        shader = LinearGradient(0f, 0f, 0f, 600f.dp(),
            Color.parseColor("#EAF0F6"), Color.parseColor("#E3EAF2"), Shader.TileMode.CLAMP)
    }
    private val parkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#DCEBD8") }
    private val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D2E6F2") }
    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E9EFF5") }
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; strokeWidth = 14f.dp()
    }
    private val roadMinorPaint = Paint(roadPaint).apply { strokeWidth = 6f.dp() }
    private val roadDashPaint = Paint(roadPaint).apply { strokeWidth = 1.5f.dp(); color = Color.parseColor("#D5DCE4") }

    private val routePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF6B35")
        style = Paint.Style.STROKE
        strokeWidth = 5f.dp()
        strokeCap = Paint.Cap.ROUND
    }
    private val routeGlowPaint = Paint(routePaint).apply {
        strokeWidth = 12f.dp(); alpha = 40
    }
    private val pinShopPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5A623") }
    private val pinHomePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#27AE60") }
    private val pinCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val riderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2F80ED") }
    private val riderRingPaint = Paint(riderPaint).apply {
        style = Paint.Style.STROKE; strokeWidth = 3f.dp(); alpha = 90
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1F2937"); textSize = 11f.dp(); isFakeBoldText = true
    }
    private val labelBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

    private val routePath = Path()
    private val pathMeasure = PathMeasure()
    private val pos = FloatArray(2)
    private val blockRect = RectF()

    private var progress = 0.55f
    private var ringPhase = 0f

    init {
        val anim = ValueAnimator.ofFloat(0.5f, 0.62f).apply {
            duration = 6000
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
        }
        val ringAnim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1500
            repeatMode = ValueAnimator.RESTART
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { ringPhase = it.animatedValue as Float; invalidate() }
        }
        anim.start(); ringAnim.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // 城市街区
        blockPaint.color = Color.parseColor("#E9EFF5")
        val cell = 70f.dp()
        var y = 10f.dp()
        var row = 0
        while (y < h) {
            var x = 10f.dp() + (if (row % 2 == 1) cell / 2 else 0f)
            while (x < w) {
                blockRect.set(x, y, x + cell - 8f.dp(), y + cell - 8f.dp())
                canvas.drawRoundRect(blockRect, 6f.dp(), 6f.dp(), blockPaint)
                x += cell
            }
            y += cell
            row++
        }
        // 公园与水域
        canvas.drawRoundRect(RectF(w * 0.05f, h * 0.55f, w * 0.30f, h * 0.85f), 10f.dp(), 10f.dp(), parkPaint)
        canvas.drawRoundRect(RectF(w * 0.72f, h * 0.08f, w * 1.05f, h * 0.30f), 10f.dp(), 10f.dp(), waterPaint)

        // 主干道
        canvas.drawLine(0f, h * 0.38f, w, h * 0.38f, roadPaint)
        canvas.drawLine(w * 0.62f, 0f, w * 0.62f, h, roadPaint)
        // 次干道
        canvas.drawLine(0f, h * 0.72f, w, h * 0.72f, roadMinorPaint)
        canvas.drawLine(w * 0.25f, 0f, w * 0.25f, h, roadMinorPaint)
        // 中心虚线
        canvas.drawLine(0f, h * 0.38f, w, h * 0.38f, roadDashPaint)

        // 起点（商家）与终点（家）
        val start = floatArrayOf(w * 0.16f, h * 0.24f)
        val end = floatArrayOf(w * 0.84f, h * 0.66f)

        // 弧形配送路径
        routePath.reset()
        routePath.moveTo(start[0], start[1])
        routePath.cubicTo(
            w * 0.40f, h * 0.10f,
            w * 0.85f, h * 0.28f,
            end[0], end[1]
        )
        canvas.drawPath(routePath, routeGlowPaint)
        canvas.drawPath(routePath, routePaint)

        // 起终点标记
        drawPin(canvas, start, pinShopPaint, "商家·汉堡先生", above = true)
        drawPin(canvas, end, pinHomePaint, "我家", above = true)

        // 骑手当前位置
        pathMeasure.setPath(routePath, false)
        pathMeasure.getPosTan(pathMeasure.length * progress, pos, null)
        val ripple = (8f + 10f * ringPhase).dp()
        riderRingPaint.alpha = (90 * (1 - ringPhase)).toInt()
        canvas.drawCircle(pos[0], pos[1], ripple, riderRingPaint)
        canvas.drawCircle(pos[0], pos[1], 9f.dp(), riderPaint)
        canvas.drawCircle(pos[0], pos[1], 4f.dp(), pinCorePaint)
    }

    private fun drawPin(canvas: Canvas, p: FloatArray, paint: Paint, label: String, above: Boolean) {
        canvas.drawCircle(p[0], p[1], 8f.dp(), paint)
        canvas.drawCircle(p[0], p[1], 3.5f.dp(), pinCorePaint)
        val tw = textPaint.measureText(label)
        val pad = 6f.dp()
        val top = if (above) p[1] - 30f.dp() else p[1] + 12f.dp()
        val rect = RectF(p[0] - tw / 2 - pad, top, p[0] + tw / 2 + pad, top + 20f.dp())
        canvas.drawRoundRect(rect, 8f.dp(), 8f.dp(), labelBgPaint)
        canvas.drawText(label, p[0], top + 14f.dp(), textPaint.apply { textAlign = Paint.Align.CENTER })
    }
}
```

### MainActivity.kt

```kotlin
package com.example.deliverytrack

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.animation.ScaleAnimation
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.deliverytrack.databinding.ActivityMainBinding

data class Dish(
    val name: String,
    val spec: String,
    val quantity: Int,
    val price: Double
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val dishes = listOf(
        Dish("香辣鸡腿堡", "微辣 / 加芝士", 2, 22.0),
        Dish("双层牛肉堡", "标准 / 不要酸黄瓜", 1, 26.0),
        Dish("黄金薯条(大)", "加番茄酱 x2", 1, 13.0),
        Dish("冰爽可乐", "大杯 / 少冰", 2, 4.0)
    )

    private var deliveryFee = 6.0
    private var packFee = 4.0
    private var couponFee = 10.0

    private var feeExpanded = false
    private var countdownSeconds = 18 * 60 + 30

    private val countdownRunnable = object : Runnable {
        override fun run() {
            countdownSeconds--
            val m = countdownSeconds / 60
            val s = countdownSeconds % 60
            binding.tvCountdown.text = "约 %d 分 %02d 秒".format(m, s)
            binding.root.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDishes()
        setupFees()
        setupInteractions()
        binding.root.post(countdownRunnable)
    }

    override fun onDestroy() {
        binding.root.removeCallbacks(countdownRunnable)
        super.onDestroy()
    }

    private fun subtotal(): Double = dishes.sumOf { it.price * it.quantity }
    private fun total(): Double = subtotal() + deliveryFee + packFee - couponFee

    @SuppressLint("SetTextI18n")
    private fun setupDishes() {
        dishes.forEach { dish ->
            val item = layoutInflater.inflate(R.layout.item_dish, binding.layoutDishes, false)
            item.findViewById<TextView>(R.id.tvName).text = dish.name
            item.findViewById<TextView>(R.id.tvSpec).text = dish.spec
            item.findViewById<TextView>(R.id.tvQty).text = "x${dish.quantity}"
            item.findViewById<TextView>(R.id.tvPrice).text = "¥%.1f".format(dish.price)
            binding.layoutDishes.addView(item)
        }
    }

    @SuppressLint("SetTextI18n")
    private fun setupFees() {
        binding.tvFeeSubtotal.text = "¥%.1f".format(subtotal())
        binding.tvFeePack.text = "¥%.1f".format(packFee)
        binding.tvFeeCoupon.text = "-¥%.1f".format(couponFee)
        binding.tvFeeDelivery.text = "配送费 ¥%.1f".format(deliveryFee)
        binding.tvTotal.text = "实付 ¥%.1f".format(total())
    }

    private fun setupInteractions() {
        // 展开/收起费用明细
        binding.layoutSummary.setOnClickListener { v ->
            bounce(v)
            feeExpanded = !feeExpanded
            binding.layoutFeeDetail.isVisible = feeExpanded
            binding.ivChevron.animate()
                .rotation(if (feeExpanded) 180f else 0f)
                .setDuration(200)
                .start()
        }

        // 联系骑手
        binding.btnCall.setOnClickListener { v ->
            bounce(v)
            Toast.makeText(this, "正在呼叫骑手 王师傅…", Toast.LENGTH_SHORT).show()
        }

        // 打赏
        binding.btnReward.setOnClickListener { v ->
            bounce(v)
            Toast.makeText(this, "已收到您的打赏 🎁 骑手非常感谢！", Toast.LENGTH_SHORT).show()
        }
    }

    private fun bounce(view: View) {
        val anim = ScaleAnimation(
            1f, 0.94f, 1f, 0.94f,
            view.width / 2f, view.height / 2f
        ).apply {
            duration = 100
            repeatMode = ScaleAnimation.REVERSE
            repeatCount = 1
        }
        view.startAnimation(anim)
    }
}
```

---

### 接入说明

1. 包名统一为 `com.example.deliverytrack`，如你的项目包名不同，请全局替换（两个自定义 View 的 `package` 声明 + 布局中的全限定类名 + `MainActivity` 的 import）。
2. 在 `build.gradle` 中启用 ViewBinding：`android { buildFeatures { viewBinding = true } }`。
3. `ObjectAnimator` import 在 MainActivity 中未直接使用，编译器仅会警告 unused，可删可留；不影响编译。
4. 交互闭环：费用明细点击汇总行展开（带箭头旋转 + 缩放反馈）；三个按钮均有缩放动画 + Toast 反馈；地图骑手沿弧线路径往复移动并有呼吸波纹；倒计时每秒联动更新。