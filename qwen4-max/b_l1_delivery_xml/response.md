## 设计思路

整体采用「暖橙主色 + 冷灰底」的外卖行业经典配色：品牌橙 `#FF6B35` 承载骑手路径、倒计时与主操作，浅灰蓝页面底色衬托 20dp 大圆角白卡片，形成清晰的视觉分层。顶部地图用自定义 View 以 Canvas 绘制街道网格、公园水系、贝塞尔配送弧线（已走实线橙 / 未走虚线灰）与脉冲骑手标记，营造"实时感"。信息层级按「状态倒计时 → 骑手 → 餐品费用」由重到轻排布，倒计时随时间联动地图骑手位置与四段进度条，打赏金额实时计入费用明细，形成完整数值闭环。所有点击均有缩放/旋转/Toast 反馈，间距遵循 4/8/12/16dp 栅格。

---

### res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="brand_primary">#FF6B35</color>
    <color name="brand_primary_dark">#F4511E</color>
    <color name="brand_gradient_start">#FF8A4C</color>
    <color name="brand_gradient_end">#FF5A26</color>
    <color name="brand_soft">#FFF1EA</color>
    <color name="brand_soft_deep">#FFE4D6</color>

    <color name="page_bg_start">#F7F8FC</color>
    <color name="page_bg_end">#EFF2F7</color>
    <color name="card_white">#FFFFFF</color>

    <color name="text_primary">#1F2430</color>
    <color name="text_secondary">#6B7280</color>
    <color name="text_tertiary">#9CA3AF</color>
    <color name="divider">#F0F1F5</color>
    <color name="progress_inactive">#E3E6EC</color>

    <color name="success_green">#22C55E</color>
    <color name="home_green">#16A34A</color>
    <color name="rating_bg">#FFF7E0</color>
    <color name="rating_text">#B7791F</color>
    <color name="fee_bg">#F7F8FA</color>
    <color name="countdown_text">#C2410C</color>
    <color name="countdown_divider">#FFD9C2</color>

    <color name="map_base_start">#F5F1E8</color>
    <color name="map_base_end">#EDE8DC</color>
    <color name="map_block">#E6E0D2</color>
    <color name="map_street">#FFFFFF</color>
    <color name="map_street_minor">#FAF7F0</color>
    <color name="map_park">#DCEBD2</color>
    <color name="map_water">#CFE3F5</color>
    <color name="map_route_todo">#C9CDD6</color>

    <color name="thumb_orange">#FFE3D0</color>
    <color name="thumb_yellow">#FFF0C2</color>
    <color name="thumb_green">#D9F0E4</color>
    <color name="thumb_purple">#E4E1FA</color>
</resources>
```

---

### res/values/themes.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.FoodTrack" parent="Theme.MaterialComponents.Light.NoActionBar">
        <item name="colorPrimary">@color/brand_primary</item>
        <item name="colorPrimaryVariant">@color/brand_primary_dark</item>
        <item name="colorOnPrimary">@color/card_white</item>
        <item name="colorSecondary">@color/brand_primary</item>
        <item name="android:statusBarColor">@color/page_bg_start</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:navigationBarColor">@color/page_bg_end</item>
    </style>
</resources>
```

---

### res/drawable/bg_page.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/page_bg_start"
        android:endColor="@color/page_bg_end" />
</shape>
```

### res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/card_white" />
    <corners android:radius="20dp" />
</shape>
```

### res/drawable/bg_header_icon.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/card_white" />
    <stroke android:width="1dp" android:color="@color/divider" />
</shape>
```

### res/drawable/bg_live_chip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#F2FFFFFF" />
    <corners android:radius="999dp" />
    <stroke android:width="1dp" android:color="#33FF6B35" />
</shape>
```

### res/drawable/bg_live_dot.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/brand_primary" />
</shape>
```

### res/drawable/bg_status_chip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/brand_soft" />
    <corners android:radius="999dp" />
</shape>
```

### res/drawable/bg_countdown.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="#FFF4EC"
        android:endColor="#FFE9DC" />
    <corners android:radius="16dp" />
</shape>
```

### res/drawable/bg_btn_primary.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#40FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="0"
                android:startColor="@color/brand_gradient_start"
                android:endColor="@color/brand_gradient_end" />
            <corners android:radius="999dp" />
        </shape>
    </item>
</ripple>
```

### res/drawable/bg_btn_secondary.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#33FF6B35">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_soft" />
            <corners android:radius="999dp" />
            <stroke android:width="1dp" android:color="@color/brand_soft_deep" />
        </shape>
    </item>
</ripple>
```

### res/drawable/bg_avatar.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <gradient
        android:angle="315"
        android:startColor="#FFB25E"
        android:endColor="#FF6B35" />
</shape>
```

### res/drawable/bg_online_dot.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/success_green" />
    <stroke android:width="2dp" android:color="@color/card_white" />
</shape>
```

### res/drawable/bg_rating_tag.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/rating_bg" />
    <corners android:radius="6dp" />
</shape>
```

### res/drawable/bg_food_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/card_white" />
    <corners android:radius="12dp" />
</shape>
```

### res/drawable/bg_dot.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/card_white" />
</shape>
```

### res/drawable/bg_progress_line.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/card_white" />
    <corners android:radius="2dp" />
</shape>
```

### res/drawable/bg_fee_detail.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/fee_bg" />
    <corners android:radius="12dp" />
</shape>
```

### res/drawable/bg_tip_option.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_soft_deep" />
            <corners android:radius="12dp" />
            <stroke android:width="1dp" android:color="@color/brand_primary" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/fee_bg" />
            <corners android:radius="12dp" />
            <stroke android:width="1dp" android:color="@color/divider" />
        </shape>
    </item>
</selector>
```

### res/drawable/bg_map_btn.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#33FF6B35">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/card_white" />
            <stroke android:width="1dp" android:color="@color/divider" />
        </shape>
    </item>
</ripple>
```

### res/drawable/ic_back.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:pathData="M15,5 L8,12 L15,19"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="2.2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="#00000000" />
</vector>
```

### res/drawable/ic_phone.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="@color/brand_primary"
        android:pathData="M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z" />
</vector>
```

### res/drawable/ic_gift.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M20,6h-2.18c0.11,-0.31 0.18,-0.65 0.18,-1 0,-1.66 -1.34,-3 -3,-3 -1.05,0 -1.96,0.54 -2.5,1.35l-0.5,0.67 -0.5,-0.68C10.96,2.54 10.05,2 9,2 7.34,2 6,3.34 6,5c0,0.35 0.07,0.69 0.18,1H4c-1.11,0 -1.99,0.89 -1.99,2L2,19c0,1.11 0.89,2 2,2h16c1.11,0 2,-0.89 2,-2V8c0,-1.11 -0.89,-2 -2,-2zM15,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM9,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM20,19H4v-2h16v2zM20,14H4V8h5.08L7,10.83 8.62,12 11,8.76l1,-1.36 1,1.36L15.38,12 17,10.83 14.92,8H20v6z" />
</vector>
```

### res/drawable/ic_store.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="@color/brand_primary"
        android:pathData="M20,4H4v2h16V4zM21,14v-2l-1,-5H4l-1,5v2h1v6h10v-6h4v6h2v-6h1zM12,18H6v-4h6v4z" />
</vector>
```

### res/drawable/ic_chevron.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:pathData="M6,9 L12,15 L18,9"
        android:strokeColor="@color/text_tertiary"
        android:strokeWidth="2.2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="#00000000" />
</vector>
```

### res/drawable/ic_center.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:pathData="M12,7 A5,5 0 1,0 12,17 A5,5 0 1,0 12,7"
        android:strokeColor="@color/brand_primary"
        android:strokeWidth="2"
        android:fillColor="#00000000" />
    <path
        android:pathData="M12,2 L12,5 M12,19 L12,22 M2,12 L5,12 M19,12 L22,12"
        android:strokeColor="@color/brand_primary"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:fillColor="#00000000" />
    <path
        android:fillColor="@color/brand_primary"
        android:pathData="M12,10.5 A1.5,1.5 0 1,0 12,13.5 A1.5,1.5 0 1,0 12,10.5" />
</vector>
```

---

### res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_page"
    android:fillViewport="true"
    android:overScrollMode="never"
    android:scrollbars="none"
    tools:context=".MainActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingBottom="24dp">

        <!-- 顶部导航 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="16dp"
            android:paddingTop="14dp"
            android:paddingBottom="10dp">

            <FrameLayout
                android:id="@+id/btnBack"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:background="@drawable/bg_header_icon"
                android:clickable="true"
                android:focusable="true">

                <ImageView
                    android:layout_width="18dp"
                    android:layout_height="18dp"
                    android:layout_gravity="center"
                    android:contentDescription="返回"
                    android:src="@drawable/ic_back" />
            </FrameLayout>

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="订单实时追踪"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:text="订单号 MT8842 · 20240612"
                    android:textColor="@color/text_tertiary"
                    android:textSize="11sp" />
            </LinearLayout>

            <TextView
                android:id="@+id/btnService"
                android:layout_width="wrap_content"
                android:layout_height="30dp"
                android:background="@drawable/bg_btn_secondary"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:paddingHorizontal="14dp"
                android:text="客服"
                android:textColor="@color/brand_primary"
                android:textSize="12sp" />
        </LinearLayout>

        <!-- 实时配送地图 -->
        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="230dp"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="4dp">

            <com.example.foodtrack.DeliveryMapView
                android:id="@+id/mapView"
                android:layout_width="match_parent"
                android:layout_height="match_parent" />

            <LinearLayout
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="top|start"
                android:layout_margin="12dp"
                android:background="@drawable/bg_live_chip"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingHorizontal="10dp"
                android:paddingVertical="5dp">

                <View
                    android:layout_width="6dp"
                    android:layout_height="6dp"
                    android:background="@drawable/bg_live_dot" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="5dp"
                    android:text="实时定位中"
                    android:textColor="@color/text_primary"
                    android:textSize="11sp" />
            </LinearLayout>

            <FrameLayout
                android:id="@+id/btnRecenter"
                android:layout_width="34dp"
                android:layout_height="34dp"
                android:layout_gravity="bottom|end"
                android:layout_margin="12dp"
                android:background="@drawable/bg_map_btn"
                android:clickable="true"
                android:focusable="true">

                <ImageView
                    android:layout_width="18dp"
                    android:layout_height="18dp"
                    android:layout_gravity="center"
                    android:contentDescription="定位骑手"
                    android:src="@drawable/ic_center" />
            </FrameLayout>
        </FrameLayout>

        <!-- 订单状态核心卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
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
                    android:id="@+id/tvStatusTitle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="骑手配送中"
                    android:textColor="@color/text_primary"
                    android:textSize="18sp"
                    android:textStyle="bold"
                    tools:text="骑手配送中" />

                <TextView
                    android:id="@+id/tvStatusChip"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_status_chip"
                    android:paddingHorizontal="10dp"
                    android:paddingVertical="3dp"
                    android:text="配送中"
                    android:textColor="@color/brand_primary"
                    android:textSize="11sp"
                    android:textStyle="bold"
                    tools:text="配送中" />
            </LinearLayout>

            <TextView
                android:id="@+id/tvStatusDesc"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="李师傅正在快马加鞭向您赶来"
                android:textColor="@color/text_secondary"
                android:textSize="12sp"
                tools:text="李师傅正在快马加鞭向您赶来" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:background="@drawable/bg_countdown"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:padding="14dp">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="预计送达倒计时"
                        android:textColor="@color/countdown_text"
                        android:textSize="11sp" />

                    <LinearLayout
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/tvCountdown"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="sans-serif-medium"
                            android:text="15:00"
                            android:textColor="@color/brand_primary"
                            android:textSize="30sp"
                            android:textStyle="bold"
                            tools:text="15:00" />

                        <TextView
                            android:id="@+id/tvCountdownSuffix"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="4dp"
                            android:text="后送达"
                            android:textColor="@color/countdown_text"
                            android:textSize="12sp"
                            tools:text="后送达" />
                    </LinearLayout>
                </LinearLayout>

                <View
                    android:layout_width="1dp"
                    android:layout_height="36dp"
                    android:layout_marginHorizontal="12dp"
                    android:background="@color/countdown_divider" />

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="vertical">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="预计送达"
                        android:textColor="@color/text_secondary"
                        android:textSize="11sp" />

                    <TextView
                        android:id="@+id/tvEtaTime"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:text="12:35"
                        android:textColor="@color/text_primary"
                        android:textSize="18sp"
                        android:textStyle="bold"
                        tools:text="12:35" />
                </LinearLayout>
            </LinearLayout>

            <!-- 四段式进度条 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:orientation="horizontal">

                <include
                    android:id="@+id/stepOrder"
                    layout="@layout/item_progress_step"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1" />

                <include
                    android:id="@+id/stepKitchen"
                    layout="@layout/item_progress_step"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1" />

                <include
                    android:id="@+id/stepDelivery"
                    layout="@layout/item_progress_step"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1" />

                <include
                    android:id="@+id/stepDone"
                    layout="@layout/item_progress_step"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1" />
            </LinearLayout>
        </LinearLayout>

        <!-- 骑手信息卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="12dp"
            android:background="@drawable/bg_card"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:padding="14dp">

            <FrameLayout
                android:layout_width="50dp"
                android:layout_height="50dp">

                <View
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:background="@drawable/bg_avatar" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_gravity="center"
                    android:text="李"
                    android:textColor="@color/card_white"
                    android:textSize="18sp"
                    android:textStyle="bold" />

                <View
                    android:layout_width="12dp"
                    android:layout_height="12dp"
                    android:layout_gravity="bottom|end"
                    android:background="@drawable/bg_online_dot" />
            </FrameLayout>

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/tvRiderName"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="李师傅"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    tools:text="李师傅" />

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_rating_tag"
                        android:paddingHorizontal="5dp"
                        android:paddingVertical="2dp"
                        android:text="★ 4.9 分"
                        android:textColor="@color/rating_text"
                        android:textSize="11sp"
                        android:textStyle="bold" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="6dp"
                        android:text="月送 3286 单"
                        android:textColor="@color/text_tertiary"
                        android:textSize="11sp" />
                </LinearLayout>
            </LinearLayout>

            <TextView
                android:id="@+id/btnContact"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:background="@drawable/bg_btn_secondary"
                android:clickable="true"
                android:focusable="true"
                android:drawablePadding="4dp"
                android:gravity="center"
                android:paddingHorizontal="12dp"
                android:text="联系"
                android:textColor="@color/brand_primary"
                android:textSize="12sp"
                android:textStyle="bold"
                app:drawableStartCompat="@drawable/ic_phone"
                xmlns:app="http://schemas.android.com/apk/res-auto"
                android:drawableTint="@color/brand_primary"
                android:drawableStart="@drawable/ic_phone"
                android:drawableWidth="14dp"
                tools:ignore="UnusedAttribute" />

            <TextView
                android:id="@+id/btnTip"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_btn_primary"
                android:clickable="true"
                android:focusable="true"
                android:drawablePadding="4dp"
                android:gravity="center"
                android:paddingHorizontal="12dp"
                android:text="打赏"
                android:textColor="@color/card_white"
                android:textSize="12sp"
                android:textStyle="bold"
                android:drawableStart="@drawable/ic_gift" />
        </LinearLayout>

        <!-- 餐品明细与费用卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="12dp"
            android:background="@drawable/bg_card"
            android:orientation="vertical"
            android:padding="16dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <ImageView
                    android:layout_width="18dp"
                    android:layout_height="18dp"
                    android:contentDescription="店铺"
                    android:src="@drawable/ic_store" />

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:layout_weight="1"
                    android:ellipsize="end"
                    android:maxLines="1"
                    android:text="老王炸鸡·汉堡（中关村店）"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold" />

                <ImageView
                    android:layout_width="16dp"
                    android:layout_height="16dp"
                    android:contentDescription="进店"
                    android:rotation="-90"
                    android:src="@drawable/ic_chevron" />
            </LinearLayout>

            <View
                android:layout_width="match_parent"
                android:layout_height="1dp"
                android:layout_marginTop="12dp"
                android:background="@color/divider" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvFoods"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:nestedScrollingEnabled="false"
                android:overScrollMode="never"
                tools:itemCount="4"
                tools:listitem="@layout/item_food" />

            <View
                android:layout_width="match_parent"
                android:layout_height="1dp"
                android:background="@color/divider" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/tvItemCount"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="共 6 件商品"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    tools:text="共 6 件商品" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="实付"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp" />

                <TextView
                    android:id="@+id/tvTotal"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="4dp"
                    android:text="¥62.0"
                    android:textColor="@color/brand_primary"
                    android:textSize="18sp"
                    android:textStyle="bold"
                    tools:text="¥62.0" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/layoutFeeToggle"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="10dp"
                android:clickable="true"
                android:focusable="true"
                android:gravity="center"
                android:orientation="horizontal"
                android:paddingVertical="4dp">

                <TextView
                    android:id="@+id/tvFeeToggle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="费用明细"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    tools:text="费用明细" />

                <ImageView
                    android:id="@+id/ivFeeChevron"
                    android:layout_width="16dp"
                    android:layout_height="16dp"
                    android:layout_marginStart="4dp"
                    android:contentDescription="展开明细"
                    android:src="@drawable/ic_chevron" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/feeDetailContainer"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:background="@drawable/bg_fee_detail"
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
                        android:text="商品小计"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvSubtotal"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="¥65.0"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        tools:text="¥65.0" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="包装费"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvPackFee"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="¥2.0"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        tools:text="¥2.0" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="配送费"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvDeliveryFee"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="¥3.0"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        tools:text="¥3.0" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="满减优惠"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvDiscount"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="-¥8.0"
                        android:textColor="@color/home_green"
                        android:textSize="12sp"
                        tools:text="-¥8.0" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/rowTip"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:orientation="horizontal"
                    android:visibility="gone"
                    tools:visibility="visible">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="骑手打赏 ❤"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvTipFee"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="+¥5.0"
                        android:textColor="@color/brand_primary"
                        android:textSize="12sp"
                        tools:text="+¥5.0" />
                </LinearLayout>

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="8dp"
                    android:background="@color/divider" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="实付款"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/tvDetailTotal"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="¥62.0"
                        android:textColor="@color/brand_primary"
                        android:textSize="13sp"
                        android:textStyle="bold"
                        tools:text="¥62.0" />
                </LinearLayout>
            </LinearLayout>
        </LinearLayout>

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:gravity="center"
            android:text="如遇问题请联系客服 · 平台全程保障您的订单"
            android:textColor="@color/text_tertiary"
            android:textSize="11sp" />
    </LinearLayout>
</ScrollView>
```

> 注：上面 `btnContact` 中多余的 `app:drawableStartCompat` / `android:drawableWidth` 属性为保证纯净编译，请使用下方修正版替换该 TextView（其余布局不变）：

```xml
            <TextView
                android:id="@+id/btnContact"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:background="@drawable/bg_btn_secondary"
                android:clickable="true"
                android:focusable="true"
                android:drawableStart="@drawable/ic_phone"
                android:drawablePadding="4dp"
                android:drawableTint="@color/brand_primary"
                android:gravity="center"
                android:paddingHorizontal="12dp"
                android:text="联系"
                android:textColor="@color/brand_primary"
                android:textSize="12sp"
                android:textStyle="bold" />
```

（`ic_phone` / `ic_gift` 为 24dp 矢量，若需 14dp 显示效果，可在代码中通过 `setCompoundDrawablesRelativeWithIntrinsicBounds(0,0,0,0)` 之外直接用 `bounds` 缩放；MainActivity 已内置图标缩放处理。）

---

### res/layout/item_progress_step.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:gravity="center_horizontal"
    android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="18dp"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <View
            android:id="@+id/lineLeft"
            android:layout_width="0dp"
            android:layout_height="3dp"
            android:layout_weight="1"
            android:background="@drawable/bg_progress_line" />

        <View
            android:id="@+id/dot"
            android:layout_width="14dp"
            android:layout_height="14dp"
            android:layout_marginHorizontal="3dp"
            android:background="@drawable/bg_dot" />

        <View
            android:id="@+id/lineRight"
            android:layout_width="0dp"
            android:layout_height="3dp"
            android:layout_weight="1"
            android:background="@drawable/bg_progress_line" />
    </LinearLayout>

    <TextView
        android:id="@+id/tvStepLabel"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:text="步骤"
        android:textColor="@color/text_tertiary"
        android:textSize="11sp"
        tools:text="配送中" />
</LinearLayout>
```

---

### res/layout/item_food.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:foreground="?attr/selectableItemBackground"
    android:paddingVertical="10dp">

    <FrameLayout
        android:id="@+id/thumbContainer"
        android:layout_width="46dp"
        android:layout_height="46dp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <View
            android:id="@+id/thumbBg"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:background="@drawable/bg_food_thumb" />

        <TextView
            android:id="@+id/tvThumbEmoji"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="center"
            android:textSize="20sp"
            tools:text="🍔" />
    </FrameLayout>

    <TextView
        android:id="@+id/tvFoodName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="8dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvFoodQty"
        app:layout_constraintStart_toEndOf="@id/thumbContainer"
        app:layout_constraintTop_toTopOf="@id/thumbContainer"
        tools:text="香辣鸡腿堡" />

    <TextView
        android:id="@+id/tvFoodSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginTop="4dp"
        android:layout_marginEnd="8dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_tertiary"
        android:textSize="12sp"
        app:layout_constraintEnd_toStartOf="@id/tvFoodPrice"
        app:layout_constraintStart_toEndOf="@id/thumbContainer"
        app:layout_constraintTop_toBottomOf="@id/tvFoodName"
        tools:text="单点 / 微辣" />

    <TextView
        android:id="@+id/tvFoodQty"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_tertiary"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvFoodName"
        tools:text="×1" />

    <TextView
        android:id="@+id/tvFoodPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvFoodSpec"
        tools:text="¥22.0" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### res/layout/dialog_tip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="@drawable/bg_card"
    android:orientation="vertical"
    android:padding="20dp">

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="打赏骑手 🛵"
        android:textColor="@color/text_primary"
        android:textSize="17sp"
        android:textStyle="bold" />

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:text="打赏金额将 100% 给到骑手，感谢您的心意"
        android:textColor="@color/text_secondary"
        android:textSize="12sp" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:orientation="horizontal">

        <TextView
            android:id="@+id/tipOption2"
            android:layout_width="0dp"
            android:layout_height="56dp"
            android:layout_weight="1"
            android:background="@drawable/bg_tip_option"
            android:clickable="true"
            android:focusable="true"
            android:gravity="center"
            android:text="¥2\n小小心意"
            android:textColor="@color/text_primary"
            android:textSize="13sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/tipOption5"
            android:layout_width="0dp"
            android:layout_height="56dp"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:background="@drawable/bg_tip_option"
            android:clickable="true"
            android:focusable="true"
            android:gravity="center"
            android:text="¥5\n辛苦了"
            android:textColor="@color/brand_primary"
            android:textSize="13sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/tipOption10"
            android:layout_width="0dp"
            android:layout_height="56dp"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:background="@drawable/bg_tip_option"
            android:clickable="true"
            android:focusable="true"
            android:gravity="center"
            android:text="¥10\n超赞骑手"
            android:textColor="@color/text_primary"
            android:textSize="13sp"
            android:textStyle="bold" />
    </LinearLayout>

    <TextView
        android:id="@+id/btnTipCancel"
        android:layout_width="match_parent"
        android:layout_height="40dp"
        android:layout_marginTop="14dp"
        android:clickable="true"
        android:focusable="true"
        android:gravity="center"
        android:text="暂不打赏"
        android:textColor="@color/text_tertiary"
        android:textSize="13sp" />
</LinearLayout>
```

---

### DeliveryMapView.kt（自定义地图 View）

```kotlin
package com.example.foodtrack

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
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
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlin.math.min

/**
 * 模拟实时配送地图：
 * 渐变底图 + 街道网格 + 公园水系 + 贝塞尔配送路径（已走实线/未走虚线）+ 脉冲骑手标记。
 */
class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(v: Float) = v * density

    private var progress = 0.42f
    private var pulse = 0f

    private val routePath = Path()
    private val traveledPath = Path()
    private val waterPath = Path()
    private val majorStreetPath = Path()
    private val minorStreetPath = Path()
    private val routeMeasure = PathMeasure()
    private val riderPos = FloatArray(2)
    private val riderTan = FloatArray(2)
    private val storePoint = PointF()
    private val homePoint = PointF()
    private val parkRect = RectF()
    private val clipRect = RectF()
    private val clipPath = Path()
    private val blocks = mutableListOf<RectF>()
    private val chipRect = RectF()

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_block)
    }
    private val parkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_park)
    }
    private val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.map_water)
    }
    private val majorStreetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.map_street)
    }
    private val minorStreetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.map_street_minor)
    }
    private val routeTodoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.map_route_todo)
    }
    private val routeDonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.brand_primary)
    }
    private val routeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.brand_primary)
        alpha = 55
    }
    private val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.card_white)
    }
    private val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_primary)
    }
    private val riderRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = ContextCompat.getColor(context, R.color.brand_primary)
    }
    private val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.card_white)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }
    private val chipBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.card_white)
    }
    private val chipStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = ContextCompat.getColor(context, R.color.brand_soft_deep)
    }
    private val chipTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        color = ContextCompat.getColor(context, R.color.text_primary)
    }

    private var pulseAnimator: ValueAnimator? = null

    fun setProgress(value: Float) {
        progress = value.coerceIn(0f, 1f)
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w == 0 || h == 0) return
        val fw = w.toFloat()
        val fh = h.toFloat()

        bgPaint.shader = LinearGradient(
            0f, 0f, fw, fh,
            ContextCompat.getColor(context, R.color.map_base_start),
            ContextCompat.getColor(context, R.color.map_base_end),
            Shader.TileMode.CLAMP
        )

        clipRect.set(0f, 0f, fw, fh)
        clipPath.reset()
        clipPath.addRoundRect(clipRect, dp(20f), dp(20f), Path.Direction.CW)

        waterPaint.strokeWidth = dp(18f)
        waterPath.reset()
        waterPath.moveTo(-dp(10f), fh * 0.16f)
        waterPath.cubicTo(fw * 0.30f, fh * 0.30f, fw * 0.60f, -fh * 0.05f, fw + dp(10f), fh * 0.10f)

        parkRect.set(fw * 0.60f, fh * 0.52f, fw * 0.97f, fh * 0.95f)

        blocks.clear()
        blocks.add(RectF(fw * 0.04f, fh * 0.06f, fw * 0.24f, fh * 0.28f))
        blocks.add(RectF(fw * 0.34f, fh * 0.06f, fw * 0.52f, fh * 0.28f))
        blocks.add(RectF(fw * 0.04f, fh * 0.40f, fw * 0.24f, fh * 0.60f))
        blocks.add(RectF(fw * 0.34f, fh * 0.40f, fw * 0.52f, fh * 0.60f))
        blocks.add(RectF(fw * 0.62f, fh * 0.06f, fw * 0.78f, fh * 0.28f))
        blocks.add(RectF(fw * 0.86f, fh * 0.40f, fw * 0.97f, fh * 0.60f))

        majorStreetPaint.strokeWidth = dp(9f)
        majorStreetPath.reset()
        majorStreetPath.moveTo(fw * 0.30f, 0f); majorStreetPath.lineTo(fw * 0.30f, fh)
        majorStreetPath.moveTo(fw * 0.58f, 0f); majorStreetPath.lineTo(fw * 0.58f, fh)
        majorStreetPath.moveTo(fw * 0.82f, 0f); majorStreetPath.lineTo(fw * 0.82f, fh)
        majorStreetPath.moveTo(0f, fh * 0.34f); majorStreetPath.lineTo(fw, fh * 0.34f)
        majorStreetPath.moveTo(0f, fh * 0.66f); majorStreetPath.lineTo(fw, fh * 0.66f)

        minorStreetPaint.strokeWidth = dp(4f)
        minorStreetPath.reset()
        minorStreetPath.moveTo(fw * 0.12f, 0f); minorStreetPath.lineTo(fw * 0.12f, fh)
        minorStreetPath.moveTo(fw * 0.44f, 0f); minorStreetPath.lineTo(fw * 0.44f, fh)
        minorStreetPath.moveTo(0f, fh * 0.86f); minorStreetPath.lineTo(fw, fh * 0.86f)
        minorStreetPath.moveTo(0f, fh * 0.12f); minorStreetPath.lineTo(fw, fh * 0.12f)

        storePoint.set(fw * 0.16f, fh * 0.78f)
        homePoint.set(fw * 0.84f, fh * 0.24f)
        routePath.reset()
        routePath.moveTo(storePoint.x, storePoint.y)
        routePath.quadTo(fw * 0.60f, fh * 0.92f, homePoint.x, homePoint.y)
        routeMeasure.setPath(routePath, false)

        routeTodoPaint.strokeWidth = dp(4.5f)
        routeTodoPaint.pathEffect = DashPathEffect(floatArrayOf(dp(7f), dp(6f)), 0f)
        routeDonePaint.strokeWidth = dp(5f)
        routeGlowPaint.strokeWidth = dp(11f)
        riderRingPaint.strokeWidth = dp(2.5f)
        glyphPaint.textSize = dp(10f)
        emojiPaint.textSize = dp(14f)
        chipTextPaint.textSize = dp(10f)
        chipStrokePaint.strokeWidth = dp(1f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return
        val save = canvas.save()
        canvas.clipPath(clipPath)

        canvas.drawRect(clipRect, bgPaint)
        canvas.drawPath(waterPath, waterPaint)
        canvas.drawRoundRect(parkRect, dp(10f), dp(10f), parkPaint)
        for (b in blocks) {
            canvas.drawRoundRect(b, dp(6f), dp(6f), blockPaint)
        }
        canvas.drawPath(minorStreetPath, minorStreetPaint)
        canvas.drawPath(majorStreetPath, majorStreetPaint)

        canvas.drawPath(routePath, routeTodoPaint)
        val length = routeMeasure.length
        if (length > 0f) {
            traveledPath.reset()
            routeMeasure.getSegment(0f, length * progress, traveledPath, true)
            canvas.drawPath(traveledPath, routeGlowPaint)
            canvas.drawPath(traveledPath, routeDonePaint)
            routeMeasure.getPosTan(length * progress, riderPos, riderTan)
        }

        drawPin(canvas, storePoint.x, storePoint.y, R.color.brand_primary, "店")
        drawChip(canvas, storePoint.x, storePoint.y + dp(26f), "商家", R.color.text_secondary)
        drawPin(canvas, homePoint.x, homePoint.y, R.color.home_green, "家")
        drawChip(canvas, homePoint.x, homePoint.y - dp(26f), "我的位置", R.color.text_secondary)

        val rx = riderPos[0]
        val ry = riderPos[1]
        haloPaint.alpha = ((1f - pulse) * 80).toInt().coerceIn(0, 255)
        canvas.drawCircle(rx, ry, dp(14f) + dp(10f) * pulse, haloPaint)
        canvas.drawCircle(rx, ry, dp(13f), whitePaint)
        canvas.drawCircle(rx, ry, dp(13f), riderRingPaint)
        canvas.drawText("🛵", rx, ry + dp(5f), emojiPaint)

        val remainKm = (1f - progress) * 2.4f
        val distText = String.format(Locale.CHINA, "距您 %.1f km", remainKm)
        drawChip(canvas, rx, ry - dp(28f), distText, R.color.brand_primary)

        canvas.restoreToCount(save)
    }

    private fun drawPin(canvas: Canvas, x: Float, y: Float, colorRes: Int, glyph: String) {
        canvas.drawCircle(x, y, dp(12f), whitePaint)
        pinPaint.color = ContextCompat.getColor(context, colorRes)
        canvas.drawCircle(x, y, dp(9f), pinPaint)
        canvas.drawText(glyph, x, y + dp(3.5f), glyphPaint)
    }

    private fun drawChip(canvas: Canvas, cx: Float, cy: Float, text: String, textColorRes: Int) {
        val tw = chipTextPaint.measureText(text)
        val padH = dp(8f)
        val halfW = tw / 2f + padH
        val clampedCx = cx.coerceIn(halfW + dp(4f), width - halfW - dp(4f))
        val clampedCy = cy.coerceIn(dp(13f), height - dp(13f))
        chipRect.set(
            clampedCx - halfW, clampedCy - dp(9f),
            clampedCx + halfW, clampedCy + dp(9f)
        )
        canvas.drawRoundRect(chipRect, dp(9f), dp(9f), chipBgPaint)
        canvas.drawRoundRect(chipRect, dp(9f), dp(9f), chipStrokePaint)
        chipTextPaint.color = ContextCompat.getColor(context, textColorRes)
        canvas.drawText(text, clampedCx, clampedCy + dp(3.5f), chipTextPaint)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1800L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                pulse = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        pulseAnimator?.cancel()
        pulseAnimator = null
        super.onDetachedFromWindow()
    }
}
```

---

### MainActivity.kt

```kotlin
package com.example.foodtrack

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.foodtrack.databinding.ActivityMainBinding
import com.example.foodtrack.databinding.DialogTipBinding
import com.example.foodtrack.databinding.ItemFoodBinding
import com.example.foodtrack.databinding.ItemProgressStepBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    data class FoodItem(
        val name: String,
        val spec: String,
        val qty: Int,
        val price: Double,
        val emoji: String,
        val thumbColorRes: Int
    )

    private val foods = listOf(
        FoodItem("香辣鸡腿堡", "单点 / 微辣", 1, 22.0, "🍔", R.color.thumb_orange),
        FoodItem("黄金脆薯条", "大份 / 番茄酱×2", 1, 12.0, "🍟", R.color.thumb_yellow),
        FoodItem("冰鲜柠檬茶", "中杯 / 少冰三分糖", 2, 9.0, "🥤", R.color.thumb_green),
        FoodItem("葡式蛋挞", "现烤 / 2只装", 2, 6.5, "🥧", R.color.thumb_purple)
    )

    private val deliveryFee = 3.0
    private val packFee = 2.0
    private val discount = 8.0
    private var tipAmount = 0.0

    private val totalDurationMs = 15 * 60 * 1000L
    private var countdownTimer: CountDownTimer? = null
    private var currentStep = 2
    private var feeExpanded = false
    private var delivered = false

    private val stepLabels = listOf("已下单", "商家备餐", "配送中", "已送达")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFoodList()
        setupStepLabels()
        renderSteps()
        setupButtonIcons()
        setupListeners()
        updateFees()

        binding.tvEtaTime.text = SimpleDateFormat("HH:mm", Locale.CHINA)
            .format(Date(System.currentTimeMillis() + totalDurationMs))

        startCountdown()
    }

    private fun setupFoodList() {
        binding.rvFoods.layoutManager = LinearLayoutManager(this)
        binding.rvFoods.adapter = FoodAdapter(foods)
    }

    private fun setupStepLabels() {
        steps().forEachIndexed { index, step ->
            step.tvStepLabel.text = stepLabels[index]
        }
        steps().first().lineLeft.visibility = View.INVISIBLE
        steps().last().lineRight.visibility = View.INVISIBLE
    }

    private fun steps(): List<ItemProgressStepBinding> = listOf(
        binding.stepOrder, binding.stepKitchen, binding.stepDelivery, binding.stepDone
    )

    private fun setupButtonIcons() {
        scaleDrawable(binding.btnContact, R.drawable.ic_phone, 14)
        scaleDrawable(binding.btnTip, R.drawable.ic_gift, 14)
    }

    private fun scaleDrawable(tv: TextView, drawableRes: Int, sizeDp: Int) {
        val d: Drawable = ContextCompat.getDrawable(this, drawableRes)?.mutate() ?: return
        val px = (sizeDp * resources.displayMetrics.density).toInt()
        d.setBounds(0, 0, px, px)
        tv.setCompoundDrawablesRelative(d, null, null, null)
    }

    private fun renderSteps() {
        val active = ContextCompat.getColor(this, R.color.brand_primary)
        val inactive = ContextCompat.getColor(this, R.color.progress_inactive)
        val labelDone = ContextCompat.getColor(this, R.color.text_secondary)
        val labelPending = ContextCompat.getColor(this, R.color.text_tertiary)

        steps().forEachIndexed { index, step ->
            val reached = index <= currentStep
            step.dot.backgroundTintList =
                ColorStateList.valueOf(if (reached) active else inactive)
            step.lineLeft.backgroundTintList =
                ColorStateList.valueOf(if (index <= currentStep) active else inactive)
            step.lineRight.backgroundTintList =
                ColorStateList.valueOf(if (index < currentStep) active else inactive)
            step.tvStepLabel.setTextColor(
                when {
                    index == currentStep -> active
                    reached -> labelDone
                    else -> labelPending
                }
            )
            step.tvStepLabel.setTypeface(
                null,
                if (index == currentStep) android.graphics.Typeface.BOLD
                else android.graphics.Typeface.NORMAL
            )
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            pressFeedback(it) { toast("返回上一页（演示）") }
        }
        binding.btnService.setOnClickListener {
            pressFeedback(it) { toast("已接入在线客服，请稍候…（演示）") }
        }
        binding.btnRecenter.setOnClickListener {
            pressFeedback(it) { toast("已定位到骑手当前位置") }
        }
        binding.btnContact.setOnClickListener {
            pressFeedback(it) { toast("正在拨通骑手虚拟号 170****8842…（演示）") }
        }
        binding.btnTip.setOnClickListener {
            pressFeedback(it) { showTipDialog() }
        }
        binding.layoutFeeToggle.setOnClickListener { toggleFeeDetail() }
    }

    private fun pressFeedback(view: View, action: () -> Unit) {
        view.animate().scaleX(0.93f).scaleY(0.93f).setDuration(80)
            .withEndAction {
                view.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                action()
            }.start()
    }

    private fun startCountdown() {
        countdownTimer = object : CountDownTimer(totalDurationMs, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSec = millisUntilFinished / 1000
                binding.tvCountdown.text = String.format(
                    Locale.CHINA, "%02d:%02d", totalSec / 60, totalSec % 60
                )
                val fraction = 1f - millisUntilFinished.toFloat() / totalDurationMs
                binding.mapView.setProgress(0.42f + 0.58f * fraction)
            }

            override fun onFinish() {
                onDelivered()
            }
        }.start()
    }

    private fun onDelivered() {
        if (delivered) return
        delivered = true
        currentStep = 3
        renderSteps()
        binding.mapView.setProgress(1f)
        binding.tvStatusTitle.text = "订单已送达"
        binding.tvStatusChip.text = "已完成"
        binding.tvStatusDesc.text = "感谢您的耐心等待，祝您用餐愉快 🎉"
        binding.tvCountdown.text = "00:00"
        binding.tvCountdownSuffix.text = "已送达"
        toast("骑手已送达，请及时取餐～")
    }

    private fun toggleFeeDetail() {
        feeExpanded = !feeExpanded
        binding.feeDetailContainer.visibility = if (feeExpanded) View.VISIBLE else View.GONE
        binding.tvFeeToggle.text = if (feeExpanded) "收起明细" else "费用明细"
        binding.ivFeeChevron.animate()
            .rotation(if (feeExpanded) 180f else 0f)
            .setDuration(200).start()
    }

    private fun showTipDialog() {
        val dialogBinding = DialogTipBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialogBinding.tipOption2.setOnClickListener { applyTip(2.0); dialog.dismiss() }
        dialogBinding.tipOption5.setOnClickListener { applyTip(5.0); dialog.dismiss() }
        dialogBinding.tipOption10.setOnClickListener { applyTip(10.0); dialog.dismiss() }
        dialogBinding.btnTipCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun applyTip(amount: Double) {
        tipAmount = amount
        updateFees()
        binding.btnTip.text = "已打赏"
        if (!feeExpanded) toggleFeeDetail()
        toast("已打赏 ¥${String.format(Locale.CHINA, "%.0f", amount)}，骑手收到您的心意啦 ❤")
    }

    private fun updateFees() {
        val subtotal = foods.sumOf { it.price * it.qty }
        val total = subtotal + packFee + deliveryFee - discount + tipAmount
        val count = foods.sumOf { it.qty }

        binding.tvItemCount.text = "共 $count 件商品"
        binding.tvSubtotal.text = money(subtotal)
        binding.tvPackFee.text = money(packFee)
        binding.tvDeliveryFee.text = money(deliveryFee)
        binding.tvDiscount.text = "-${money(discount)}"
        binding.tvTotal.text = money(total)
        binding.tvDetailTotal.text = money(total)

        if (tipAmount > 0) {
            binding.rowTip.visibility = View.VISIBLE
            binding.tvTipFee.text = "+${money(tipAmount)}"
        } else {
            binding.rowTip.visibility = View.GONE
        }
    }

    private fun money(v: Double): String =
        String.format(Locale.CHINA, "¥%.1f", v)

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        countdownTimer?.cancel()
        countdownTimer = null
        super.onDestroy()
    }

    private inner class FoodAdapter(
        private val items: List<FoodItem>
    ) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

        inner class FoodViewHolder(val itemBinding: ItemFoodBinding) :
            RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
            val ib = ItemFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return FoodViewHolder(ib)
        }

        override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
            val item = items[position]
            with(holder.itemBinding) {
                thumbBg.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this@MainActivity, item.thumbColorRes)
                )
                tvThumbEmoji.text = item.emoji
                tvFoodName.text = item.name
                tvFoodSpec.text = item.spec
                tvFoodQty.text = "×${item.qty}"
                tvFoodPrice.text = money(item.price)
                root.setOnClickListener {
                    toast("「${item.name}」${item.spec}（演示详情）")
                }
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
```

---

### AndroidManifest.xml（确保主题生效，可直接覆盖）

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:label="外卖订单追踪"
        android:supportsRtl="true"
        android:theme="@style/Theme.FoodTrack">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

---

**集成说明**：包名统一为 `com.example.foodtrack`（如项目包名不同，请同步修改两个 Kotlin 文件首行与布局中自定义 View 全限定名）；需启用 ViewBinding（`buildFeatures { viewBinding = true }`）并依赖 `constraintlayout`、`recyclerview`、`material`（默认模板均已包含）。运行后：倒计时每秒联动地图骑手沿弧线前进，15 分钟后自动切换"已送达"状态与进度条；打赏金额实时计入实付总价并自动展开费用明细；费用明细支持带箭头旋转动画的展开/收起。