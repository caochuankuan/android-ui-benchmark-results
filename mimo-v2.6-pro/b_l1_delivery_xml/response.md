## 设计思路

整体配色采用「暖橙状态色 + 冷灰蓝地图色」的互补策略：地图使用低饱和的冷色底，把用户的视线自然推到下方主色的状态卡片上。全页统一使用 16dp 页边距、20~22dp 卡片圆角、999dp 胶囊按钮，层级关系依靠字重、灰度与卡片高度来体现，不依赖分割线堆叠。地图与内容区通过 -32dp 的负边距相互叠压，让状态卡片像浮在地图上的面板，避免生硬的上下切分。四段进度条和秒级倒计时共同传递「正在进行中」的时间感，而 ripple 按压反馈、进度动画、费用展开过渡则让静态页面保留呼吸般的动静对比。骑手位置由自定义 View 通过 PathMeasure 沿贝塞尔弧线计算得出，并带有呼吸光晕与缓慢行进动画。

---

## res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="brand_primary">#FF6B35</color>
    <color name="brand_primary_dark">#E8551C</color>
    <color name="brand_primary_soft">#FFF1EA</color>

    <color name="accent_green">#16A34A</color>
    <color name="accent_green_soft">#E8F8EE</color>

    <color name="bg_page">#F4F5F9</color>
    <color name="surface">#FFFFFF</color>

    <color name="text_primary">#14161F</color>
    <color name="text_secondary">#6B7280</color>
    <color name="text_tertiary">#9CA3AF</color>
    <color name="divider">#EFF1F5</color>

    <color name="map_sky_top">#E9F1FA</color>
    <color name="map_sky_bottom">#DCE8F5</color>
    <color name="map_block">#D5E3F0</color>
    <color name="map_park">#CFE7D4</color>
    <color name="map_water">#CBE1F5</color>
    <color name="map_road">#FFFFFF</color>
    <color name="map_road_light">#F8FBFF</color>
    <color name="map_lane">#DFE9F4</color>

    <color name="food_thumb_1_start">#FFB27A</color>
    <color name="food_thumb_1_end">#FF6B35</color>
    <color name="food_thumb_2_start">#8FD3A8</color>
    <color name="food_thumb_2_end">#3FA96C</color>
    <color name="food_thumb_3_start">#9CC6F5</color>
    <color name="food_thumb_3_end">#3F7EDB</color>
    <color name="food_thumb_4_start">#C9B6F2</color>
    <color name="food_thumb_4_end">#7C5CD6</color>
</resources>
```

---

## res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="22dp" />
</shape>
```

---

## res/drawable/bg_card_ripple.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#12000000">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface" />
            <corners android:radius="22dp" />
        </shape>
    </item>
</ripple>
```

---

## res/drawable/btn_primary.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#40FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_primary" />
            <corners android:radius="999dp" />
        </shape>
    </item>
</ripple>
```

---

## res/drawable/btn_outline.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#1AFF6B35">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface" />
            <corners android:radius="999dp" />
            <stroke
                android:width="1dp"
                android:color="#E3E6EE" />
        </shape>
    </item></
ripple>
```

---

## res/drawable/btn_icon_circle.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#22000000">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/surface" />
        </shape>
    </item>
</ripple>
```

---

## res/drawable/bg_avatar.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="45"
        android:endColor="@color/brand_primary"
        android:startColor="@color/food_thumb_1_start"
        android:type="linear" />
</shape>
```

---

## res/drawable/bg_tag_green.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/accent_green_soft" />
    <corners android:radius="8dp" />
</shape>
```

---

## res/drawable/bg_chip_white.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="999dp" />
</shape>
```

---

## res/drawable/bg_food_1.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="@color/food_thumb_1_end"
        android:startColor="@color/food_thumb_1_start"
        android:type="linear" />
    <corners android:radius="14dp" />
</shape>
```

---

## res/drawable/bg_food_2.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="@color/food_thumb_2_end"
        android:startColor="@color/food_thumb_2_start"
        android:type="linear" />
    <corners android:radius="14dp" />
</shape>
```

---

## res/drawable/bg_food_3.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="@color/food_thumb_3_end"
        android:startColor="@color/food_thumb_3_start"
        android:type="linear" />
    <corners android:radius="14dp" />
</shape>
```

---

## res/drawable/bg_food_4.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:endColor="@color/food_thumb_4_end"
        android:startColor="@color/food_thumb_4_start"
        android:type="linear" />
    <corners android:radius="14dp" />
</shape>
```

---

## res/drawable/ic_back.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M19,11 H6.83 L12.42,5.41 L11,4 l-8,8 8,8 1.41,-1.41 L6.83,13 H19 z" /></
vector>
```

---

## res/drawable/ic_more.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M6,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM18,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

---

## res/drawable/ic_phone.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z" /></
vector>
```

---

## res/drawable/ic_gift.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M20,6h-2.18c0.11,-0.31 0.18,-0.65 0.18,-1 0,-1.66 -1.34,-3 -3,-3 -1.05,0 -1.96,0.54 -2.5,1.35L12,4.02l-0.5,-0.67C10.96,2.54 10.05,2 9,2 7.34,2 6,3.34 6,5c0,0.35 0.07,0.69 0.18,1H4c-1.11,0 -1.99,0.89 -1.99,2L2,19c0,1.11 0.89,2 2,2h16c1.11,0 2,-0.89 2,-2V8c0,-1.11 -0.89,-2 -2,-2zM15,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM9,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM20,19H4v-2h16v2zM20,14H4V8h5.08L7,10.83 8.62,12 11,8.76l1,-1.36 1,1.36L15.38,12 17,10.83 14.92,8H20v6z" /></
vector>
```

---

## res/drawable/ic_chevron_down.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M7.41,8.59 L12,13.17 l4.59,-4.58 L18,10 l-6,6 -6,-6 1.41,-1.41z" />
</vector>
```

---

## res/drawable/ic_star.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="12dp"
    android:height="12dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/accent_green"
        android:pathData="M12,17.27 L18.18,21 l-1.64,-7.03 L22,9.24 l-7.19,-0.61 L12,2 9.19,8.63 2,9.24 l5.46,4.73 L5.82,21z" />
</vector>
```

---

## res/drawable/ic_clock.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M11.99,2C6.47,2 2,6.48 2,12s4.47,10 9.99,10C17.52,22 22,17.52 22,12S17.52,2 11.99,2zM12,20c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8zM12.5,7H11v6l5.25,3.15 0.75,-1.23 -4.5,-2.67z" />
</vector>
```

---

## res/drawable/ic_navigation.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M12,2 L4.5,20.29 l0.7,-0.71 L12,18 l6.8,1.58 0.7,0.71z" />
</vector>
```

---

## res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/scrollRoot"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    android:fillViewport="true"
    android:scrollbars="none"
    tools:context=".MainActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical">

        <!-- ============ 地图区 ============ -->
        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="360dp">

            <com.example.ordertracking.TrackingMapView
                android:id="@+id/trackingMap"
                android:layout_width="match_parent"
                android:layout_height="match_parent" />

            <!-- 顶部悬浮栏 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_gravity="top"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="16dp"
                android:paddingTop="16dp"
                android:paddingEnd="16dp">

                <ImageView
                    android:id="@+id/btnBack"
                    android:layout_width="42dp"
                    android:layout_height="42dp"
                    android:background="@drawable/btn_icon_circle"
                    android:contentDescription="返回"
                    android:padding="11dp"
                    android:src="@drawable/ic_back"
                    app:tint="@color/text_primary" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="10dp"
                    android:background="@drawable/bg_chip_white"
                    android:fontFamily="sans-serif-medium"
                    android:paddingStart="14dp"
                    android:paddingTop="7dp"
                    android:paddingEnd="14dp"
                    android:paddingBottom="7dp"
                    android:text="订单追踪"
                    android:textColor="@color/text_primary"
                    android:textSize="14sp" />

                <Space
                    android:layout_width="0dp"
                    android:layout_height="0dp"
                    android:layout_weight="1" />

                <ImageView
                    android:id="@+id/btnMore"
                    android:layout_width="42dp"
                    android:layout_height="42dp"
                    android:background="@drawable/btn_icon_circle"
                    android:contentDescription="更多"
                    android:padding="11dp"
                    android:src="@drawable/ic_more"
                    app:tint="@color/text_primary" />
            </LinearLayout>

            <!-- 距离气泡 -->
            <LinearLayout
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="bottom|end"
                android:layout_marginEnd="16dp"
                android:layout_marginBottom="54dp"
                android:background="@drawable/bg_chip_white"
                android:elevation="2dp"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="12dp"
                android:paddingTop="8dp"
                android:paddingEnd="14dp"
                android:paddingBottom="8dp">

                <ImageView
                    android:layout_width="13dp"
                    android:layout_height="13dp"
                    android:contentDescription="骑手方向"
                    android:src="@drawable/ic_navigation"
                    app:tint="@color/brand_primary" />

                <TextView
                    android:id="@+id/tvDistance"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:fontFamily="sans-serif-medium"
                    android:text="距您 1.2 km"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp"
                    tools:text="距您 1.2 km" />
            </LinearLayout>
        </FrameLayout>

        <!-- ============ 内容区（负边距叠压） ============ -->
        <LinearLayout
            android:id="@+id/contentContainer"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="-32dp"
            android:orientation="vertical"
            android:paddingStart="16dp"
            android:paddingEnd="16dp"
            android:paddingBottom="28dp">

            <!-- ---------- 订单状态卡片 ---------- -->
            <LinearLayout
                android:id="@+id/cardStatus"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_card_ripple"
                android:elevation="6dp"
                android:orientation="vertical"
                android:padding="20dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/tvStatus"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="sans-serif-black"
                            android:text="骑手配送中"
                            android:textColor="@color/text_primary"
                            android:textSize="21sp"
                            tools:text="骑手配送中" />

                        <TextView
                            android:id="@+id/tvSubStatus"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="6dp"
                            android:text="预计 12 分钟后送达"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp"
                            tools:text="预计 12 分钟后送达" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:gravity="end"
                        android:orientation="vertical">

                        <TextView
                            android:id="@+id/tvCountdown"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="sans-serif-black"
                            android:text="12:35"
                            android:textColor="@color/brand_primary"
                            android:textSize="24sp"
                            tools:text="12:35" />

                        <TextView
                            android:id="@+id/tvCountdownLabel"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="2dp"
                            android:text="剩余时间"
                            android:textColor="@color/text_tertiary"
                            android:textSize="11sp"
                            tools:text="剩余时间" />
                    </LinearLayout>
                </LinearLayout>

                <com.example.ordertracking.StepProgressView
                    android:id="@+id/stepProgress"
                    android:layout_width="match_parent"
                    android:layout_height="62dp"
                    android:layout_marginTop="16dp" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="14dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <ImageView
                        android:layout_width="13dp"
                        android:layout_height="13dp"
                        android:contentDescription="提示"
                        android:src="@drawable/ic_clock"
                        app:tint="@color/brand_primary" />

                    <TextView
                        android:id="@+id/tvRiderHint"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="6dp"
                        android:layout_weight="1"
                        android:text="骑手正在穿越丹棱街，请注意接听电话"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp"
                        tools:text="骑手正在穿越丹棱街，请注意接听电话" />
                </LinearLayout>
            </LinearLayout>

            <!-- ---------- 骑手信息卡片 ---------- -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:elevation="4dp"
                android:orientation="vertical"
                android:padding="16dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <FrameLayout
                        android:layout_width="54dp"
                        android:layout_height="54dp">

                        <TextView
                            android:id="@+id/tvAvatar"
                            android:layout_width="match_parent"
                            android:layout_height="match_parent"
                            android:background="@drawable/bg_avatar"
                            android:fontFamily="sans-serif-medium"
                            android:gravity="center"
                            android:text="李"
                            android:textColor="@android:color/white"
                            android:textSize="20sp" />
                    </FrameLayout>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="12dp"
                        android:layout_weight="1"
                        android:orientation="vertical">

                        <LinearLayout
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:gravity="center_vertical"
                            android:orientation="horizontal">

                            <TextView
                                android:id="@+id/tvRiderName"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:fontFamily="sans-serif-medium"
                                android:text="李海涛"
                                android:textColor="@color/text_primary"
                                android:textSize="16sp"
                                tools:text="李海涛" />

                            <TextView
                                android:id="@+id/tvRiderRating"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginStart="8dp"
                                android:background="@drawable/bg_tag_green"
                                android:drawableStart="@drawable/ic_star"
                                android:drawablePadding="3dp"
                                android:fontFamily="sans-serif-medium"
                                android:paddingStart="6dp"
                                android:paddingTop="2dp"
                                android:paddingEnd="7dp"
                                android:paddingBottom="2dp"
                                android:text="4.9"
                                android:textColor="@color/accent_green"
                                android:textSize="11sp"
                                tools:text="4.9" />
                        </LinearLayout>

                        <TextView
                            android:id="@+id/tvRiderInfo"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="蜂鸟专送 · 京A·8812 · 累计 1286 单"
                            android:textColor="@color/text_tertiary"
                            android:textSize="12sp"
                            tools:text="蜂鸟专送 · 京A·8812 · 累计 1286 单" />
                    </LinearLayout>
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/btnContact"
                        android:layout_width="0dp"
                        android:layout_height="42dp"
                        android:layout_weight="1"
                        android:background="@drawable/btn_outline"
                        android:clickable="true"
                        android:focusable="true"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="联系骑手"
                        android:textColor="@color/text_primary"
                        android:textSize="14sp" />

                    <TextView
                        android:id="@+id/btnTip"
                        android:layout_width="0dp"
                        android:layout_height="42dp"
                        android:layout_marginStart="12dp"
                        android:layout_weight="1"
                        android:background="@drawable/btn_primary"
                        android:clickable="true"
                        android:focusable="true"
                        android:fontFamily="sans-serif-medium"
                        android:gravity="center"
                        android:text="打赏骑手"
                        android:textColor="@android:color/white"
                        android:textSize="14sp" />
                </LinearLayout>
            </LinearLayout>

            <!-- ---------- 餐品与费用卡片 ---------- -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:elevation="4dp"
                android:orientation="vertical"
                android:padding="20dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/tvStoreName"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:ellipsize="end"
                        android:fontFamily="sans-serif-medium"
                        android:maxLines="1"
                        android:text="西贝莜面村 · 中关村店"
                        android:textColor="@color/text_primary"
                        android:textSize="16sp"
                        tools:text="西贝莜面村 · 中关村店" />

                    <TextView
                        android:id="@+id/tvItemCount"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="共 5 件"
                        android:textColor="@color/text_tertiary"
                        android:textSize="12sp"
                        tools:text="共 5 件" />
                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="14dp"
                    android:background="@color/divider" />

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/rvFoods"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:overScrollMode="never"
                    android:scrollbars="none"
                    tools:itemCount="4"
                    tools:listitem="@layout/item_food" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="4dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:id="@+id/rowExpandFees"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:background="?attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingTop="4dp"
                    android:paddingBottom="4dp">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="费用明细"
                        android:textColor="@color/text_secondary"
                        android:textSize="14sp" />

                    <TextView
                        android:id="@+id/tvFeeSummary"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="6dp"
                        android:text="含配送费 ¥5.0"
                        android:textColor="@color/text_tertiary"
                        android:textSize="12sp"
                        tools:text="含配送费 ¥5.0" />

                    <ImageView
                        android:id="@+id/ivChevron"
                        android:layout_width="18dp"
                        android:layout_height="18dp"
                        android:contentDescription="展开费用明细"
                        android:src="@drawable/ic_chevron_down"
                        app:tint="@color/text_tertiary" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/layoutFeesDetail"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:visibility="gone"
                    tools:visibility="visible">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingTop="7dp"
                        android:paddingBottom="7dp">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="餐品小计"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvSubtotal"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="sans-serif-medium"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            tools:text="¥95.0" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingTop="7dp"
                        android:paddingBottom="7dp">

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
                            android:fontFamily="sans-serif-medium"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            tools:text="¥5.0" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingTop="7dp"
                        android:paddingBottom="7dp">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="打包费"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvPackingFee"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="sans-serif-medium"
                            android:textColor="@color/text_primary"
                            android:textSize="13sp"
                            tools:text="¥3.0" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingTop="7dp"
                        android:paddingBottom="7dp">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="平台优惠"
                            android:textColor="@color/text_secondary"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvDiscount"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="sans-serif-medium"
                            android:textColor="@color/brand_primary"
                            android:textSize="13sp"
                            tools:text="-¥10.0" />
                    </LinearLayout>
                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="14dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="实付"
                        android:textColor="@color/text_secondary"
                        android:textSize="13sp" />

                    <Space
                        android:layout_width="0dp"
                        android:layout_height="0dp"
                        android:layout_weight="1" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:fontFamily="sans-serif-medium"
                        android:text="¥"
                        android:textColor="@color/brand_primary"
                        android:textSize="13sp" />

                    <TextView
                        android:id="@+id/tvTotal"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="2dp"
                        android:fontFamily="sans-serif-black"
                        android:text="93.0"
                        android:textColor="@color/brand_primary"
                        android:textSize="22sp"
                        tools:text="93.0" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>
</ScrollView>
```

---

## res/layout/item_food.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:paddingTop="9dp"
    android:paddingBottom="9dp">

    <ImageView
        android:id="@+id/ivThumb"
        android:layout_width="46dp"
        android:layout_height="46dp"
        android:background="@drawable/bg_food_1"
        android:contentDescription="餐品缩略图"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="10dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        app:layout_constraintEnd_toStartOf="@id/tvPrice"
        app:layout_constraintStart_toEndOf="@id/ivThumb"
        app:layout_constraintTop_toTopOf="@id/ivThumb"
        tools:text="招牌莜面鱼鱼" />

    <TextView
        android:id="@+id/tvSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:layout_marginEnd="10dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_tertiary"
        android:textSize="12sp"
        app:layout_constraintEnd_toStartOf="@id/tvPrice"
        app:layout_constraintStart_toStartOf="@id/tvName"
        app:layout_constraintTop_toBottomOf="@id/tvName"
        tools:text="微辣 · 2人份" />

    <TextView
        android:id="@+id/tvPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:fontFamily="sans-serif-medium"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/ivThumb"
        tools:text="¥38.0" />

    <TextView
        android:id="@+id/tvQty"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_tertiary"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="@id/ivThumb"
        app:layout_constraintEnd_toEndOf="parent"
        tools:text="x1" /></
androidx.constraintlayout.widget.ConstraintLayout>
```

---

## TrackingMapView.kt

```kotlin
package com.example.ordertracking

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

/**
 * 模拟实时配送地图：渐变底图 + 街道/街区 + 贝塞尔配送弧线 + 骑手当前位置。
 */
class TrackingMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density

    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val lanePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val routeBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val routeActivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private val routePath = Path()
    private val walkedPath = Path()
    private val routeMeasure = PathMeasure()
    private val riderPosition = FloatArray(2)
    private val riderTangent = FloatArray(2)
    private val blockRect = RectF()

    private var bgShader: Shader? = null
    private var riderProgress = 0.42f
    private var pulse = 0f

    private val pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1600L
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.RESTART
        interpolator = LinearInterpolator()
        addUpdateListener {
            pulse = it.animatedValue as Float
            invalidate()
        }
    }

    private val progressAnimator = ValueAnimator.ofFloat(0.40f, 0.62f).apply {
        duration = 7000L
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.REVERSE
        interpolator = AccelerateDecelerateInterpolator()
        addUpdateListener {
            riderProgress = it.animatedValue as Float
            invalidate()
        }
    }

    init {
        routeBasePaint.color = Color.parseColor("#B7C7D8")
        routeBasePaint.strokeWidth = dp(5f)
        routeBasePaint.pathEffect = DashPathEffect(floatArrayOf(dp(10f), dp(9f)), 0f)

        routeActivePaint.color = Color.parseColor("#FF6B35")
        routeActivePaint.strokeWidth = dp(5.5f)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bgShader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            Color.parseColor("#E9F1FA"),
            Color.parseColor("#DCE8F5"),
            Shader.TileMode.CLAMP
        )
        buildRoute()
    }

    private fun buildRoute() {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        routePath.reset()
        routePath.moveTo(w * 0.20f, h * 0.78f)
        routePath.cubicTo(
            w * 0.34f, h * 0.80f,
            w * 0.56f, h * 0.20f,
            w * 0.82f, h * 0.25f
        )
        routeMeasure.setPath(routePath, false)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        drawBackground(canvas, w, h)
        drawBlocks(canvas, w, h)
        drawRoads(canvas, w, h)
        drawRoute(canvas)
        drawEndMarker(canvas, w, h)
        drawStartMarker(canvas, w, h)
        drawRider(canvas)
    }

    private fun drawBackground(canvas: Canvas, w: Float, h: Float) {
        blockPaint.shader = bgShader
        canvas.drawRect(0f, 0f, w, h, blockPaint)
        blockPaint.shader = null
    }

    private fun drawBlocks(canvas: Canvas, w: Float, h: Float) {
        val radius = dp(12f)

        blockPaint.color = Color.parseColor("#D5E3F0")
        blockRect.set(w * 0.03f, h * 0.05f, w * 0.21f, h * 0.29f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)

        blockRect.set(w * 0.27f, h * 0.04f, w * 0.44f, h * 0.22f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)

        blockRect.set(w * 0.52f, h * 0.58f, w * 0.73f, h * 0.88f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)

        blockRect.set(w * 0.05f, h * 0.44f, w * 0.20f, h * 0.62f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)

        blockPaint.color = Color.parseColor("#CFE7D4")
        blockRect.set(w * 0.78f, h * 0.55f, w * 0.98f, h * 0.80f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)

        blockPaint.color = Color.parseColor("#CBE1F5")
        blockRect.set(w * 0.30f, h * 0.86f, w * 0.48f, h * 0.99f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)
    }

    private fun drawRoads(canvas: Canvas, w: Float, h: Float) {
        roadPaint.strokeWidth = dp(14f)
        roadPaint.color = Color.parseColor("#FFFFFF")
        canvas.drawLine(0f, h * 0.36f, w, h * 0.36f, roadPaint)
        canvas.drawLine(w * 0.24f, 0f, w * 0.24f, h, roadPaint)

        roadPaint.strokeWidth = dp(8f)
        roadPaint.color = Color.parseColor("#F8FBFF")
        canvas.drawLine(0f, h * 0.70f, w, h * 0.70f, roadPaint)
        canvas.drawLine(w * 0.66f, 0f, w * 0.66f, h, roadPaint)
        canvas.drawLine(w * 0.95f, h * 0.30f, w * 0.95f, h, roadPaint)

        lanePaint.color = Color.parseColor("#DFE9F4")
        lanePaint.strokeWidth = dp(1.5f)
        lanePaint.pathEffect = DashPathEffect(floatArrayOf(dp(7f), dp(7f)), 0f)
        canvas.drawLine(0f, h * 0.36f, w, h * 0.36f, lanePaint)
        canvas.drawLine(w * 0.24f, 0f, w * 0.24f, h, lanePaint)
        lanePaint.pathEffect = null
    }

    private fun drawRoute(canvas: Canvas) {
        canvas.drawPath(routePath, routeBasePaint)

        walkedPath.reset()
        val length = routeMeasure.length
        if (length <= 0f) return
        val end = length * riderProgress.coerceIn(0f, 1f)
        routeMeasure.getSegment(0f, end, walkedPath, true)
        canvas.drawPath(walkedPath, routeActivePaint)
    }

    private fun drawStartMarker(canvas: Canvas, w: Float, h: Float) {
        val cx = w * 0.20f
        val cy = h * 0.78f

        shadowPaint.color = Color.parseColor("#1A102040")
        canvas.drawCircle(cx, cy + dp(1.5f), dp(15f), shadowPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, dp(14f), markerPaint)

        markerPaint.color = Color.parseColor("#FF6B35")
        canvas.drawCircle(cx, cy, dp(8f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, dp(3f), markerPaint)
    }

    private fun drawEndMarker(canvas: Canvas, w: Float, h: Float) {
        val cx = w * 0.82f
        val cy = h * 0.25f

        haloPaint.color = Color.parseColor("#33FF6B35")
        canvas.drawCircle(cx, cy, dp(16f), haloPaint)

        shadowPaint.color = Color.parseColor("#1A102040")
        canvas.drawCircle(cx, cy + dp(1.5f), dp(13f), shadowPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, dp(12f), markerPaint)

        markerPaint.color = Color.parseColor("#14161F")
        canvas.drawCircle(cx, cy, dp(7f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, dp(2.6f), markerPaint)
    }

    private fun drawRider(canvas: Canvas) {
        val length = routeMeasure.length
        if (length <= 0f) return

        routeMeasure.getPosTan(length * riderProgress.coerceIn(0f, 1f), riderPosition, riderTangent)
        val x = riderPosition[0]
        val y = riderPosition[1]

        haloPaint.color = Color.parseColor("#26FF6B35")
        canvas.drawCircle(x, y, dp(18f) + dp(10f) * pulse, haloPaint)
        haloPaint.color = Color.parseColor("#1AFF6B35")
        canvas.drawCircle(x, y, dp(14f) + dp(6f) * pulse, haloPaint)

        shadowPaint.color = Color.parseColor("#26000000")
        canvas.drawCircle(x, y + dp(2f), dp(13f), shadowPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(12f), markerPaint)

        markerPaint.color = Color.parseColor("#FF6B35")
        canvas.drawCircle(x, y, dp(8.5f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(3f), markerPaint)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!pulseAnimator.isStarted) pulseAnimator.start()
        if (!progressAnimator.isStarted) progressAnimator.start()
    }

    override fun onDetachedFromWindow() {
        pulseAnimator.cancel()
        progressAnimator.cancel()
        super.onDetachedFromWindow()
    }
}
```

---

## StepProgressView.kt

```kotlin
package com.example.ordertracking

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

/**
 * 4 段式订单进度条：已下单 -> 商家备餐 -> 配送中 -> 已送达。
 * 支持浮点进度以便做平滑推进动画。
 */
class StepProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density
    private fun sp(value: Float): Float = value * resources.displayMetrics.scaledDensity

    private val labels = arrayOf("已下单", "商家备餐", "配送中", "已送达")

    private val activeColor = Color.parseColor("#FF6B35")
    private val trackColor = Color.parseColor("#E7EAF1")
    private val ringColor = Color.parseColor("#D7DCE5")
    private val textActive = Color.parseColor("#14161F")
    private val textInactive = Color.parseColor("#9CA3AF")

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3f)
        strokeCap = Paint.Cap.ROUND
        color = trackColor
    }
    private val activeLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3f)
        strokeCap = Paint.Cap.ROUND
        color = activeColor
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.6f)
    }
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.WHITE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
    }
    private val checkPath = Path()

    private var animatedStep = 0f
    private var animator: ValueAnimator? = null

    fun setCurrentStep(step: Int, animate: Boolean = true) {
        val target = step.coerceIn(0, labels.size - 1).toFloat()
        animator?.cancel()
        if (!animate) {
            animatedStep = target
            invalidate()
            return
        }
        animator = ValueAnimator.ofFloat(animatedStep, target).apply {
            duration = 480L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                animatedStep = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredWidth = MeasureSpec.getSize(widthMeasureSpec)
        val desiredHeight = dp(62f).toInt()
        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize(desiredHeight, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        if (w <= 0f) return

        val segment = w / labels.size
        val centerY = dp(13f)
        val radius = dp(7f)
        val gap = dp(4f)

        for (i in 0 until labels.size - 1) {
            val x1 = segment * i + segment / 2f + radius + gap
            val x2 = segment * (i + 1) + segment / 2f - radius - gap
            canvas.drawLine(x1, centerY, x2, centerY, trackPaint)
            val t = (animatedStep - i).coerceIn(0f, 1f)
            if (t > 0f) {
                canvas.drawLine(x1, centerY, x1 + (x2 - x1) * t, centerY, activeLinePaint)
            }
        }

        for (i in labels.indices) {
            val cx = segment * i + segment / 2f
            val done = animatedStep >= i + 1 - 0.001f
            val current = !done && animatedStep >= i - 0.001f

            when {
                done -> {
                    dotPaint.color = activeColor
                    canvas.drawCircle(cx, centerY, radius, dotPaint)

                    checkPath.reset()
                    checkPath.moveTo(cx - radius * 0.42f, centerY + radius * 0.02f)
                    checkPath.lineTo(cx - radius * 0.08f, centerY + radius * 0.38f)
                    checkPath.lineTo(cx + radius * 0.46f, centerY - radius * 0.34f)
                    canvas.drawPath(checkPath, checkPaint)
                }

                current -> {
                    haloPaint.color = Color.parseColor("#33FF6B35")
                    canvas.drawCircle(cx, centerY, radius + dp(4.5f), haloPaint)

                    dotPaint.color = activeColor
                    canvas.drawCircle(cx, centerY, radius, dotPaint)

                    dotPaint.color = Color.WHITE
                    canvas.drawCircle(cx, centerY, radius * 0.38f, dotPaint)
                }

                else -> {
                    dotPaint.color = Color.WHITE
                    canvas.drawCircle(cx, centerY, radius, dotPaint)

                    ringPaint.color = ringColor
                    canvas.drawCircle(cx, centerY, radius, ringPaint)
                }
            }

            textPaint.color = if (done || current) textActive else textInactive
            val textY = centerY + radius + dp(18f)
            canvas.drawText(labels[i], cx, textY, textPaint)
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
```

---

## FoodAdapter.kt

```kotlin
package com.example.ordertracking

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ordertracking.databinding.ItemFoodBinding
import java.util.Locale

data class FoodItem(
    val name: String,
    val spec: String,
    val quantity: Int,
    val price: Double,
    val thumbRes: Int
)

class FoodAdapter(private val items: List<FoodItem>) :
    RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    class FoodViewHolder(val binding: ItemFoodBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvName.text = item.name
        holder.binding.tvSpec.text = item.spec
        holder.binding.tvQty.text = String.format(Locale.CHINA, "x%d", item.quantity)
        holder.binding.tvPrice.text = String.format(Locale.CHINA, "¥%.1f", item.price)
        holder.binding.ivThumb.setBackgroundResource(item.thumbRes)
    }

    override fun getItemCount(): Int = items.size
}
```

---

## MainActivity.kt

```kotlin
package com.example.ordertracking

import android.os.Bundle
import android.os.CountDownTimer
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ordertracking.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val foods = listOf(
        FoodItem("招牌莜面鱼鱼", "微辣 · 2人份", 1, 38.0, R.drawable.bg_food_1),
        FoodItem("黄米凉糕", "冰镇 · 小份", 1, 22.0, R.drawable.bg_food_2),
        FoodItem("炭烤羊肉串", "孜然 · 5串", 2, 9.5, R.drawable.bg_food_3),
        FoodItem("手撕包菜", "少油 · 少盐", 1, 16.0, R.drawable.bg_food_4)
    )

    private val deliveryFee = 5.0
    private val packingFee = 3.0
    private val discount = 10.0

    private var stage = 2
    private var totalSeconds = 12 * 60 + 35
    private var timer: CountDownTimer? = null
    private var feesExpanded = false
    private var tipped = false

    private val stageTitles = arrayOf("订单已下单", "商家备餐中", "骑手配送中", "订单已送达")
    private val stageSubtitles = arrayOf(
        "等待商家确认订单",
        "商家正在出餐，请稍候",
        "预计 12 分钟后送达",
        "订单已完成，感谢您的使用"
    )
    private val stageHints = arrayOf(
        "已通知商家，请耐心等待",
        "商家正在精心制作您的餐品",
        "骑手正在穿越丹棱街，请注意接听电话",
        "祝您用餐愉快，期待再次为您服务"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFoodList()
        setupTotals()
        setupActions()

        binding.stepProgress.setCurrentStep(stage, false)
        applyStage()
    }

    private fun setupFoodList() {
        binding.rvFoods.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = FoodAdapter(foods)
            isNestedScrollingEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
    }

    private fun setupTotals() {
        val subtotal = foods.sumOf { it.price * it.quantity }
        val total = subtotal + deliveryFee + packingFee - discount
        val itemCount = foods.sumOf { it.quantity }

        binding.tvSubtotal.text = formatMoney(subtotal)
        binding.tvDeliveryFee.text = formatMoney(deliveryFee)
        binding.tvPackingFee.text = formatMoney(packingFee)
        binding.tvDiscount.text = "-" + formatMoney(discount)
        binding.tvTotal.text = formatMoney(total)
        binding.tvFeeSummary.text = "含配送费 " + formatMoney(deliveryFee)
        binding.tvItemCount.text = "共 $itemCount 件"
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnMore.setOnClickListener {
            toast("暂无更多操作")
        }

        binding.cardStatus.setOnClickListener {
            advanceStage()
        }

        binding.btnContact.setOnClickListener {
            toast("正在呼叫 ${binding.tvRiderName.text}…")
        }

        binding.btnTip.setOnClickListener {
            handleTip()
        }

        binding.rowExpandFees.setOnClickListener {
            toggleFees()
        }
    }

    private fun advanceStage() {
        if (stage >= stageTitles.size - 1) {
            toast("订单已送达，感谢您的使用")
            return
        }
        stage += 1
        applyStage()
    }

    private fun applyStage() {
        binding.tvStatus.text = stageTitles[stage]
        binding.tvSubStatus.text = stageSubtitles[stage]
        binding.tvRiderHint.text = stageHints[stage]
        binding.stepProgress.setCurrentStep(stage)

        if (stage >= 3) {
            timer?.cancel()
            timer = null
            binding.tvCountdown.text = "已送达"
            binding.tvCountdownLabel.text = "订单完成"
        } else {
            binding.tvCountdownLabel.text = "剩余时间"
            updateCountdownText()
            startTimer()
        }
    }

    private fun startTimer() {
        timer?.cancel()
        if (stage >= 3) return
        timer = object : CountDownTimer(totalSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                totalSeconds = ((millisUntilFinished + 999L) / 1000L).toInt()
                updateCountdownText()
            }

            override fun onFinish() {
                totalSeconds = 0
                if (stage < 3) {
                    stage = 3
                    applyStage()
                }
            }
        }.start()
    }

    private fun updateCountdownText() {
        if (stage >= 3) return
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        binding.tvCountdown.text = String.format(Locale.CHINA, "%d:%02d", minutes, seconds)
    }

    private fun handleTip() {
        if (tipped) {
            toast("您已经打赏过骑手了")
            return
        }
        tipped = true
        binding.btnTip.text = "已打赏 ¥5"
        binding.btnTip.isEnabled = false
        binding.btnTip.alpha = 0.75f
        toast("已打赏骑手 ¥5，感谢您的支持")
    }

    private fun toggleFees() {
        feesExpanded = !feesExpanded
        TransitionManager.beginDelayedTransition(
            binding.contentContainer,
            AutoTransition().setDuration(220L)
        )
        binding.layoutFeesDetail.visibility = if (feesExpanded) View.VISIBLE else View.GONE
        binding.ivChevron.animate()
            .rotation(if (feesExpanded) 180f else 0f)
            .setDuration(220L)
            .start()
    }

    private fun formatMoney(value: Double): String =
        String.format(Locale.CHINA, "¥%.1f", value)

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        timer?.cancel()
        timer = null
        super.onDestroy()
    }
}
```

---

依赖说明：需在 `build.gradle` 中开启 ViewBinding，并引入 `androidx.recyclerview:recyclerview`、`androidx.appcompat:appcompat`、`androidx.constraintlayout:constraintlayout`（自定义 View 已内置，无需额外库）。