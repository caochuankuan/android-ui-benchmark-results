**设计思路：**
整体采用暖橙加奶油白的“即时配送”配色，地图区域用自定义 Canvas 绘制街道、弧形路径、起终点与动态骑手标记，形成页面视觉焦点。订单状态卡悬浮覆盖地图底部，用大号倒计时和四段式进度条强化实时感；骑手卡与餐品费用卡使用统一的 24dp 圆角、轻阴影和清晰字号层级。交互上用 ViewBinding 驱动状态推进、倒计时、地图标记、费用展开收起与打赏反馈，保证页面既是完整 UI，也能直接操作演示。

```xml
文件：res/values/colors.xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_screen">#F7F5F2</color>
    <color name="card_white">#FFFFFF</color>
    <color name="white">#FFFFFF</color>
    <color name="transparent">#00000000</color>

    <color name="brand_orange">#FF6B35</color>
    <color name="brand_orange_dark">#E95520</color>
    <color name="brand_orange_light">#FFF0E8</color>
    <color name="brand_orange_border">#FFC6B4</color>
    <color name="brand_yellow">#FFC34D</color>

    <color name="ink">#1F2937</color>
    <color name="ink_secondary">#6B7280</color>
    <color name="ink_tertiary">#9CA3AF</color>

    <color name="line">#ECE8E3</color>
    <color name="soft_gray">#F3F4F6</color>

    <color name="success_green">#10B981</color>
    <color name="success_bg">#E9F9F2</color>
    <color name="danger_red">#E5484D</color>

    <color name="bg_map_top">#FFF2E8</color>
    <color name="bg_map_mid">#F7F0E8</color>
    <color name="bg_map_bottom">#EAF4EE</color>
    <color name="map_street">#FFFFFF</color>
    <color name="map_street_line">#E9E0D8</color>
    <color name="map_block">#F6E4D8</color>
    <color name="map_block_alt">#E8F1EB</color>
    <color name="shadow">#14000000</color>
</resources>
```

```xml
文件：res/drawable/bg_card.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/card_white" />
    <corners android:radius="24dp" />
</shape>
```

```xml
文件：res/drawable/bg_card_large.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/card_white" />
    <corners android:radius="28dp" />
</shape>
```

```xml
文件：res/drawable/bg_eta_pill.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:endColor="#FF5A1F"
        android:startColor="#FF8A4C" />
    <corners android:radius="18dp" />
</shape>
```

```xml
文件：res/drawable/bg_button_primary.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_orange" />
    <corners android:radius="16dp" />
</shape>
```

```xml
文件：res/drawable/bg_button_secondary.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_orange_light" />
    <stroke
        android:width="1dp"
        android:color="@color/brand_orange_border" />
    <corners android:radius="16dp" />
</shape>
```

```xml
文件：res/drawable/bg_chip_rating.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/success_bg" />
    <corners android:radius="100dp" />
</shape>
```

```xml
文件：res/drawable/bg_chip_soft.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_orange_light" />
    <corners android:radius="100dp" />
</shape>
```

```xml
文件：res/drawable/bg_avatar.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/brand_orange_light" />
</shape>
```

```xml
文件：res/drawable/bg_icon_circle.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="#F2FFFFFF" />
    <stroke
        android:width="1dp"
        android:color="#66FFFFFF" />
</shape>
```

```xml
文件：res/drawable/bg_top_button.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#D9FFFFFF" />
    <stroke
        android:width="1dp"
        android:color="#66FFFFFF" />
    <corners android:radius="20dp" />
</shape>
```

```xml
文件：res/drawable/bg_thumb_orange.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:endColor="#FFF4EC"
        android:startColor="#FFE3D2" />
    <corners android:radius="16dp" />
</shape>
```

```xml
文件：res/drawable/bg_thumb_green.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:endColor="#F4FCF7"
        android:startColor="#DFF6EA" />
    <corners android:radius="16dp" />
</shape>
```

```xml
文件：res/drawable/bg_thumb_yellow.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:endColor="#FFF9E8"
        android:startColor="#FFF2CC" />
    <corners android:radius="16dp" />
</shape>
```

```xml
文件：res/drawable/bg_thumb_pink.xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:endColor="#FFF3F6"
        android:startColor="#FFE0E8" />
    <corners android:radius="16dp" />
</shape>
```

```xml
文件：res/drawable/ic_back.xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FF1F2937"
        android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z" />
</vector>
```

```xml
文件：res/drawable/ic_phone.xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FF1F2937"
        android:pathData="M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z" />
</vector>
```

```xml
文件：res/drawable/ic_gift.xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M20,6h-2.18c0.11,-0.31 0.18,-0.65 0.18,-1 0,-1.66 -1.34,-3 -3,-3 -1.05,0 -1.96,0.54 -2.5,1.35L12,4.13l-0.5,-0.78C10.96,2.54 10.05,2 9,2 7.34,2 6,3.34 6,5c0,0.35 0.07,0.69 0.18,1H4C2.9,6 2.01,6.9 2.01,8L2,20c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V8c0,-1.1 -0.9,-2 -2,-2zM15,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM9,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM20,20H4V8h5.08L7,10.83 8.62,12 11,8.76 12,7.4l1,1.36L15.38,12 17,10.83 14.92,8H20v12z" />
</vector>
```

```xml
文件：res/drawable/ic_chevron_down.xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FF6B7280"
        android:pathData="M7.41,8.59L12,13.17l4.59,-4.58L18,10l-6,6 -6,-6 1.41,-1.41z" />
</vector>
```

```xml
文件：res/drawable/ic_clock.xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFF6B35"
        android:pathData="M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM12,20c-4.41,0 -8,-3.59 -8,-8s3.59,-8 8,-8 8,3.59 8,8 -3.59,8 -8,8zM12.5,7H11v6l5.25,3.15 0.75,-1.23 -4.5,-2.67z" />
</vector>
```

```xml
文件：res/drawable/ic_bolt.xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFF6B35"
        android:pathData="M13,2L4,14h6l-1,8 9,-12h-6l1,-8z" />
</vector>
```

```xml
文件：res/layout/activity_main.xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_screen"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOfParent="true"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingBottom="28dp">

            <com.example.foodtracker.DeliveryMapView
                android:id="@+id/mapView"
                android:layout_width="0dp"
                android:layout_height="300dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/topBar"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="16dp"
                android:layout_marginEnd="20dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:id="@+id/ivBack"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_circle"
                    android:contentDescription="返回"
                    android:elevation="3dp"
                    android:padding="9dp"
                    android:src="@drawable/ic_back"
                    android:tint="@color/ink"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvPageTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="12dp"
                    android:fontFamily="sans-serif-medium"
                    android:text="订单追踪"
                    android:textColor="@color/ink"
                    android:textSize="18sp"
                    app:layout_constraintBottom_toBottomOf="@id/ivBack"
                    app:layout_constraintStart_toEndOf="@id/ivBack"
                    app:layout_constraintTop_toTopOf="@id/ivBack" />

                <LinearLayout
                    android:id="@+id/btnSimulate"
                    android:layout_width="wrap_content"
                    android:layout_height="38dp"
                    android:background="@drawable/bg_top_button"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingStart="12dp"
                    android:paddingEnd="14dp"
                    app:layout_constraintBottom_toBottomOf="@id/ivBack"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/ivBack">

                    <ImageView
                        android:layout_width="16dp"
                        android:layout_height="16dp"
                        android:contentDescription="模拟进度"
                        android:src="@drawable/ic_bolt"
                        android:tint="@color/brand_orange" />

                    <TextView
                        android:id="@+id/tvSimulateLabel"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="5dp"
                        android:fontFamily="sans-serif-medium"
                        android:text="模拟进度"
                        android:textColor="@color/ink"
                        android:textSize="12sp" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/statusCard"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="232dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_card_large"
                android:elevation="8dp"
                android:padding="20dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <TextView
                    android:id="@+id/tvStatus"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:fontFamily="sans-serif-black"
                    android:text="骑手配送中"
                    android:textColor="@color/ink"
                    android:textSize="24sp"
                    app:layout_constraintEnd_toStartOf="@id/etaPill"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    tools:text="骑手配送中" />

                <TextView
                    android:id="@+id/tvStatusHint"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:layout_marginEnd="12dp"
                    android:lineSpacingExtra="2dp"
                    android:text="李师傅正在赶来，请保持电话畅通"
                    android:textColor="@color/ink_secondary"
                    android:textSize="13sp"
                    app:layout_constraintEnd_toStartOf="@id/etaPill"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvStatus"
                    tools:text="李师傅正在赶来，请保持电话畅通" />

                <LinearLayout
                    android:id="@+id/etaPill"
                    android:layout_width="104dp"
                    android:layout_height="72dp"
                    android:background="@drawable/bg_eta_pill"
                    android:gravity="center"
                    android:orientation="vertical"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <TextView
                        android:id="@+id/tvCountdownLabel"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:fontFamily="sans-serif"
                        android:text="预计送达"
                        android:textColor="#E8FFFFFF"
                        android:textSize="10sp" />

                    <TextView
                        android:id="@+id/tvCountdown"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:fontFamily="sans-serif-black"
                        android:includeFontPadding="false"
                        android:text="12:30"
                        android:textColor="@color/white"
                        android:textSize="25sp"
                        tools:text="12:30" />
                </LinearLayout>

                <com.example.foodtracker.OrderProgressView
                    android:id="@+id/orderProgress"
                    android:layout_width="0dp"
                    android:layout_height="86dp"
                    android:layout_marginTop="20dp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tvStatusHint" />

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:background="@drawable/bg_chip_soft"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingStart="10dp"
                    android:paddingTop="7dp"
                    android:paddingEnd="12dp"
                    android:paddingBottom="7dp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/orderProgress">

                    <ImageView
                        android:layout_width="15dp"
                        android:layout_height="15dp"
                        android:contentDescription="预计送达时间"
                        android:src="@drawable/ic_clock"
                        android:tint="@color/brand_orange" />

                    <TextView
                        android:id="@+id/tvEtaWindow"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="6dp"
                        android:fontFamily="sans-serif-medium"
                        android:text="预计 12:30 前送达"
                        android:textColor="@color/brand_orange_dark"
                        android:textSize="12sp"
                        tools:text="预计 12:30 前送达" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <LinearLayout
                android:id="@+id/riderCard"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="14dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:orientation="vertical"
                android:padding="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/statusCard">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:id="@+id/tvAvatar"
                        android:layout_width="54dp"
                        android:layout_height="54dp"
                        android:background="@drawable/bg_avatar"
                        android:fontFamily="sans-serif-black"
                        android:gravity="center"
                        android:text="李"
                        android:textColor="@color/brand_orange_dark"
                        android:textSize="22sp" />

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
                                android:text="李师傅"
                                android:textColor="@color/ink"
                                android:textSize="17sp" />

                            <TextView
                                android:id="@+id/tvRating"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginStart="8dp"
                                android:background="@drawable/bg_chip_rating"
                                android:fontFamily="sans-serif-medium"
                                android:paddingStart="8dp"
                                android:paddingTop="3dp"
                                android:paddingEnd="8dp"
                                android:paddingBottom="3dp"
                                android:text="4.9 分"
                                android:textColor="@color/success_green"
                                android:textSize="11sp" />
                        </LinearLayout>

                        <TextView
                            android:id="@+id/tvRiderMeta"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="5dp"
                            android:text="已安全送达 2,416 单 · 好评率 99%"
                            android:textColor="@color/ink_secondary"
                            android:textSize="12sp" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/tvDistance"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_chip_soft"
                        android:fontFamily="sans-serif-medium"
                        android:paddingStart="9dp"
                        android:paddingTop="5dp"
                        android:paddingEnd="9dp"
                        android:paddingBottom="5dp"
                        android:text="距你 1.2km"
                        android:textColor="@color/brand_orange_dark"
                        android:textSize="11sp" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="44dp"
                    android:layout_marginTop="16dp"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:id="@+id/btnContact"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_button_secondary"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="17dp"
                            android:layout_height="17dp"
                            android:contentDescription="联系骑手"
                            android:src="@drawable/ic_phone"
                            android:tint="@color/brand_orange_dark" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="7dp"
                            android:fontFamily="sans-serif-medium"
                            android:text="联系骑手"
                            android:textColor="@color/brand_orange_dark"
                            android:textSize="14sp" />
                    </LinearLayout>

                    <Space
                        android:layout_width="10dp"
                        android:layout_height="match_parent" />

                    <LinearLayout
                        android:id="@+id/btnTip"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_button_primary"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="17dp"
                            android:layout_height="17dp"
                            android:contentDescription="打赏骑手"
                            android:src="@drawable/ic_gift"
                            android:tint="@color/white" />

                        <TextView
                            android:id="@+id/tvTipLabel"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="7dp"
                            android:fontFamily="sans-serif-medium"
                            android:text="打赏骑手"
                            android:textColor="@color/white"
                            android:textSize="14sp" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:id="@+id/dishCard"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="14dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:orientation="vertical"
                android:padding="18dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/riderCard">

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
                        android:fontFamily="sans-serif-medium"
                        android:text="暖食小馆 · 国贸店"
                        android:textColor="@color/ink"
                        android:textSize="17sp" />

                    <TextView
                        android:id="@+id/tvStoreStatus"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:background="@drawable/bg_chip_rating"
                        android:fontFamily="sans-serif-medium"
                        android:paddingStart="9dp"
                        android:paddingTop="4dp"
                        android:paddingEnd="9dp"
                        android:paddingBottom="4dp"
                        android:text="出餐完成"
                        android:textColor="@color/success_green"
                        android:textSize="11sp" />
                </LinearLayout>

                <TextView
                    android:id="@+id/tvDishSummary"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:text="餐品明细 · 共 5 件"
                    android:textColor="@color/ink_secondary"
                    android:textSize="12sp" />

                <LinearLayout
                    android:id="@+id/dishContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:orientation="vertical" />

                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="2dp"
                    android:background="@color/line" />

                <LinearLayout
                    android:id="@+id/feeSummaryRow"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:background="?android:attr/selectableItemBackground"
                    android:clickable="true"
                    android:focusable="true"
                    android:gravity="center_vertical"
                    android:minHeight="54dp"
                    android:orientation="horizontal"
                    android:paddingTop="8dp"
                    android:paddingBottom="8dp">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:fontFamily="sans-serif-medium"
                        android:text="费用明细"
                        android:textColor="@color/ink"
                        android:textSize="14sp" />

                    <Space
                        android:layout_width="0dp"
                        android:layout_height="1dp"
                        android:layout_weight="1" />

                    <TextView
                        android:id="@+id/tvFeeToggle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="展开明细"
                        android:textColor="@color/ink_secondary"
                        android:textSize="12sp" />

                    <TextView
                        android:id="@+id/tvTotal"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="8dp"
                        android:fontFamily="sans-serif-black"
                        android:text="¥74.00"
                        android:textColor="@color/brand_orange_dark"
                        android:textSize="20sp" />

                    <ImageView
                        android:id="@+id/ivChevron"
                        android:layout_width="20dp"
                        android:layout_height="20dp"
                        android:layout_marginStart="2dp"
                        android:contentDescription="展开费用明细"
                        android:src="@drawable/ic_chevron_down"
                        android:tint="@color/ink_secondary" />
                </LinearLayout>

                <LinearLayout
                    android:id="@+id/feeDetailContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:paddingBottom="4dp"
                    android:visibility="gone"
                    tools:visibility="visible">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal"
                        android:paddingTop="5dp"
                        android:paddingBottom="5dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="商品小计"
                            android:textColor="@color/ink_secondary"
                            android:textSize="13sp" />

                        <Space
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥68.00"
                            android:textColor="@color/ink"
                            android:textSize="13sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal"
                        android:paddingTop="5dp"
                        android:paddingBottom="5dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="配送费"
                            android:textColor="@color/ink_secondary"
                            android:textSize="13sp" />

                        <Space
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥5.00"
                            android:textColor="@color/ink"
                            android:textSize="13sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal"
                        android:paddingTop="5dp"
                        android:paddingBottom="5dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="包装费"
                            android:textColor="@color/ink_secondary"
                            android:textSize="13sp" />

                        <Space
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="¥3.50"
                            android:textColor="@color/ink"
                            android:textSize="13sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal"
                        android:paddingTop="5dp"
                        android:paddingBottom="5dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="优惠"
                            android:textColor="@color/ink_secondary"
                            android:textSize="13sp" />

                        <Space
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="-¥2.50"
                            android:textColor="@color/success_green"
                            android:textSize="13sp" />
                    </LinearLayout>

                    <View
                        android:layout_width="match_parent"
                        android:layout_height="1dp"
                        android:layout_marginTop="6dp"
                        android:layout_marginBottom="4dp"
                        android:background="@color/line" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal"
                        android:paddingTop="5dp"
                        android:paddingBottom="5dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="sans-serif-medium"
                            android:text="实付总价"
                            android:textColor="@color/ink"
                            android:textSize="13sp" />

                        <Space
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="sans-serif-black"
                            android:text="¥74.00"
                            android:textColor="@color/brand_orange_dark"
                            android:textSize="15sp" />
                    </LinearLayout>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:id="@+id/deliveryInfoCard"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginTop="14dp"
                android:layout_marginEnd="18dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:orientation="vertical"
                android:padding="18dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/dishCard">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:fontFamily="sans-serif-medium"
                    android:text="送达地址"
                    android:textColor="@color/ink"
                    android:textSize="14sp" />

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="7dp"
                    android:lineSpacingExtra="3dp"
                    android:text="朝阳区建国路88号 SOHO现代城 A座 1203"
                    android:textColor="@color/ink_secondary"
                    android:textSize="13sp" />

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:text="订单号 8821 0635 · 12:18 下单"
                    android:textColor="@color/ink_tertiary"
                    android:textSize="12sp" />
            </LinearLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

```xml
文件：res/layout/item_dish.xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginTop="10dp">

    <TextView
        android:id="@+id/tvDishThumb"
        android:layout_width="52dp"
        android:layout_height="52dp"
        android:background="@drawable/bg_thumb_orange"
        android:fontFamily="sans-serif"
        android:gravity="center"
        android:text="🍱"
        android:textSize="24sp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="🍱" />

    <TextView
        android:id="@+id/tvDishName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="10dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:maxLines="1"
        android:text="招牌黑椒牛肉饭"
        android:textColor="@color/ink"
        android:textSize="14sp"
        app:layout_constraintEnd_toStartOf="@id/tvDishPrice"
        app:layout_constraintStart_toEndOf="@id/tvDishThumb"
        app:layout_constraintTop_toTopOf="@id/tvDishThumb"
        tools:text="招牌黑椒牛肉饭" />

    <TextView
        android:id="@+id/tvDishSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="5dp"
        android:layout_marginEnd="10dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:text="现炒黑椒汁 · 可选辣度"
        android:textColor="@color/ink_secondary"
        android:textSize="12sp"
        app:layout_constraintEnd_toStartOf="@id/tvDishPrice"
        app:layout_constraintStart_toStartOf="@id/tvDishName"
        app:layout_constraintTop_toBottomOf="@id/tvDishName"
        tools:text="现炒黑椒汁 · 可选辣度" />

    <TextView
        android:id="@+id/tvDishPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:fontFamily="sans-serif-medium"
        android:text="¥32.00"
        android:textColor="@color/ink"
        android:textSize="13sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvDishThumb"
        tools:text="¥32.00" />

    <TextView
        android:id="@+id/tvDishQty"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="x1"
        android:textColor="@color/ink_tertiary"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="@id/tvDishThumb"
        app:layout_constraintEnd_toEndOf="parent"
        tools:text="x1" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

```kotlin
文件：MainActivity.kt
package com.example.foodtracker

import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.foodtracker.databinding.ActivityMainBinding
import com.example.foodtracker.databinding.ItemDishBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var countDownTimer: CountDownTimer? = null
    private var currentStep = 2
    private var feeExpanded = false
    private var tipGiven = false
    private var remainingSeconds = INITIAL_SECONDS

    private data class DishItem(
        val name: String,
        val spec: String,
        val quantity: Int,
        val unitPrice: Double,
        val emoji: String,
        val thumbRes: Int
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindow()
        populateDishes()
        bindActions()
        renderTrackingState(false)
        startCountdown()
    }

    private fun setupWindow() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_screen)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.bg_screen)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }

    private fun populateDishes() {
        val dishes = listOf(
            DishItem(
                name = "招牌黑椒牛肉饭",
                spec = "现炒黑椒汁 · 可选辣度",
                quantity = 1,
                unitPrice = 32.00,
                emoji = "🍱",
                thumbRes = R.drawable.bg_thumb_orange
            ),
            DishItem(
                name = "温泉蛋",
                spec = "流心 · 单颗",
                quantity = 1,
                unitPrice = 6.00,
                emoji = "🥚",
                thumbRes = R.drawable.bg_thumb_yellow
            ),
            DishItem(
                name = "香辣鸡翅",
                spec = "外酥里嫩 · 2 只",
                quantity = 2,
                unitPrice = 9.00,
                emoji = "🍗",
                thumbRes = R.drawable.bg_thumb_pink
            ),
            DishItem(
                name = "冰柠檬茶",
                spec = "少冰 · 少糖",
                quantity = 1,
                unitPrice = 12.00,
                emoji = "🍋",
                thumbRes = R.drawable.bg_thumb_green
            )
        )

        binding.dishContainer.removeAllViews()
        var totalQuantity = 0

        dishes.forEach { dish ->
            totalQuantity += dish.quantity
            val itemBinding = ItemDishBinding.inflate(layoutInflater, binding.dishContainer, false)
            itemBinding.tvDishThumb.text = dish.emoji
            itemBinding.tvDishThumb.setBackgroundResource(dish.thumbRes)
            itemBinding.tvDishName.text = dish.name
            itemBinding.tvDishSpec.text = dish.spec
            itemBinding.tvDishPrice.text = String.format(Locale.CHINA, "¥%.2f", dish.unitPrice)
            itemBinding.tvDishQty.text = "x${dish.quantity}"
            binding.dishContainer.addView(itemBinding.root)
        }

        binding.tvDishSummary.text = "餐品明细 · 共 $totalQuantity 件"
        binding.tvTotal.text = "¥74.00"
    }

    private fun bindActions() {
        binding.ivBack.setOnClickListener {
            animateClick(it)
            finish()
        }

        binding.btnSimulate.setOnClickListener {
            animateClick(it)
            advanceSimulation()
        }

        binding.btnContact.setOnClickListener {
            animateClick(it)
            Toast.makeText(this, "正在为你呼叫李师傅", Toast.LENGTH_SHORT).show()
        }

        binding.btnTip.setOnClickListener {
            animateClick(it)
            handleTip()
        }

        binding.feeSummaryRow.setOnClickListener {
            toggleFeeDetails()
        }
    }

    private fun handleTip() {
        if (tipGiven) {
            Toast.makeText(this, "本次订单已打赏李师傅", Toast.LENGTH_SHORT).show()
            return
        }

        tipGiven = true
        binding.tvTipLabel.text = "已打赏 ¥5"
        Toast.makeText(this, "已向李师傅打赏 ¥5.00，感谢支持", Toast.LENGTH_SHORT).show()
    }

    private fun toggleFeeDetails() {
        feeExpanded = !feeExpanded
        binding.feeDetailContainer.visibility = if (feeExpanded) View.VISIBLE else View.GONE
        binding.tvFeeToggle.text = if (feeExpanded) "收起明细" else "展开明细"

        val targetRotation = if (feeExpanded) 180f else 0f
        binding.ivChevron.animate()
            .rotation(targetRotation)
            .setDuration(180L)
            .start()

        if (feeExpanded) {
            binding.feeDetailContainer.alpha = 0f
            binding.feeDetailContainer.translationY = -8f
            binding.feeDetailContainer.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180L)
                .start()
        }
    }

    private fun advanceSimulation() {
        if (currentStep < 3) {
            currentStep += 1
            if (currentStep >= 3) {
                currentStep = 3
                remainingSeconds = 0L
                countDownTimer?.cancel()
                Toast.makeText(this, "订单已送达，本次配送完成", Toast.LENGTH_SHORT).show()
            }
            renderTrackingState(true)
            if (currentStep < 3) {
                startCountdown()
            }
        } else {
            currentStep = 2
            remainingSeconds = INITIAL_SECONDS
            renderTrackingState(false)
            startCountdown()
            Toast.makeText(this, "已重新开始模拟配送", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderTrackingState(animateMap: Boolean) {
        val delivered = currentStep == 3
        binding.orderProgress.setCurrentStep(currentStep)

        binding.tvStatus.text = when (currentStep) {
            0 -> "商家已接单"
            1 -> "商家备餐中"
            2 -> "骑手配送中"
            else -> "订单已送达"
        }

        binding.tvStatusHint.text = when (currentStep) {
            0 -> "商家正在确认订单，请稍候"
            1 -> "商家正在制作你的餐品"
            2 -> "李师傅正在赶来，请保持电话畅通"
            else -> "感谢你的耐心等待，记得给骑手一个好评"
        }

        binding.tvDistance.text = if (delivered) "已到达" else "距你 1.2km"
        binding.tvRiderMeta.text = if (delivered) {
            "已安全送达 2,417 单 · 好评率 99%"
        } else {
            "已安全送达 2,416 单 · 好评率 99%"
        }

        if (delivered) {
            binding.tvCountdownLabel.text = "订单状态"
            binding.tvCountdown.text = "已送达"
            binding.tvEtaWindow.text = "送达时间 ${formatTime(System.currentTimeMillis())} · 餐品已放在门口"
            binding.tvSimulateLabel.text = "重新演示"
            binding.mapView.setDelivered(true, animateMap)
        } else {
            binding.tvCountdownLabel.text = "预计送达"
            binding.tvSimulateLabel.text = "模拟进度"
            binding.mapView.setDelivered(false, false)
            updateCountdownUi()
        }
    }

    private fun startCountdown() {
        countDownTimer?.cancel()
        if (currentStep == 3) {
            return
        }

        countDownTimer = object : CountDownTimer(remainingSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingSeconds = (millisUntilFinished / 1000L).coerceAtLeast(0L)
                updateCountdownUi()
            }

            override fun onFinish() {
                remainingSeconds = 0L
                if (currentStep < 3) {
                    currentStep = 3
                    renderTrackingState(true)
                    Toast.makeText(this@MainActivity, "订单已送达，本次配送完成", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun updateCountdownUi() {
        if (currentStep == 3) {
            return
        }

        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        binding.tvCountdown.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

        val targetTime = System.currentTimeMillis() + remainingSeconds * 1000L
        binding.tvEtaWindow.text = "预计 ${formatTime(targetTime)} 前送达"

        val elapsed = (INITIAL_SECONDS - remainingSeconds).toFloat() / INITIAL_SECONDS.toFloat()
        val routeProgress = 0.54f + elapsed * 0.36f
        binding.mapView.setRouteProgress(routeProgress.coerceIn(0.54f, 0.90f), false)
    }

    private fun formatTime(timeMillis: Long): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timeMillis))
    }

    private fun animateClick(view: View) {
        view.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .setDuration(80L)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(120L)
                    .start()
            }
            .start()
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        super.onDestroy()
    }

    companion object {
        private const val INITIAL_SECONDS = 12 * 60L + 30L
    }
}
```

```kotlin
文件：DeliveryMapView.kt
package com.example.foodtracker

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val roadLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val routeShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val routeWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val routePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pulsePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val decorPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    private val smallTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    private val path = Path()
    private val startPoint = PointF()
    private val controlPoint = PointF()
    private val endPoint = PointF()
    private val riderPoint = PointF()

    private var progress = 0.62f
    private var delivered = false
    private var pulse = 0f
    private var pulseAnimator: ValueAnimator? = null
    private var progressAnimator: ValueAnimator? = null

    init {
        setWillNotDraw(false)
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1500L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                pulse = it.animatedValue as Float
                invalidate()
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (pulseAnimator?.isStarted != true) {
            pulseAnimator?.start()
        }
    }

    override fun onDetachedFromWindow() {
        pulseAnimator?.cancel()
        progressAnimator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateGeometry(w.toFloat(), h.toFloat())
    }

    private fun dp(value: Float): Float {
        return value * density
    }

    private fun updateGeometry(w: Float, h: Float) {
        startPoint.set(w * 0.16f, h * 0.72f)
        controlPoint.set(w * 0.46f, h * 0.16f)
        endPoint.set(w * 0.82f, h * 0.38f)
    }

    fun setRouteProgress(targetProgress: Float, animate: Boolean = true) {
        val safeTarget = targetProgress.coerceIn(0f, 1f)
        progressAnimator?.cancel()

        if (animate) {
            progressAnimator = ValueAnimator.ofFloat(progress, safeTarget).apply {
                duration = 600L
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener {
                    progress = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            progress = safeTarget
            invalidate()
        }
    }

    fun setDelivered(isDelivered: Boolean, animate: Boolean = true) {
        delivered = isDelivered
        if (isDelivered) {
            setRouteProgress(1f, animate)
        } else {
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) {
            return
        }

        drawBackground(canvas, w, h)
        drawBlocks(canvas, w, h)
        drawRoads(canvas, w, h)
        drawRoute(canvas)
        drawMarkers(canvas)
    }

    private fun drawBackground(canvas: Canvas, w: Float, h: Float) {
        val gradient = LinearGradient(
            0f,
            0f,
            w,
            h,
            intArrayOf(
                Color.parseColor("#FFF2E8"),
                Color.parseColor("#F7F0E8"),
                Color.parseColor("#EAF4EE")
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )

        bgPaint.shader = gradient
        canvas.drawRect(0f, 0f, w, h, bgPaint)
        bgPaint.shader = null

        decorPaint.style = Paint.Style.FILL
        decorPaint.color = Color.parseColor("#12FF6B35")
        canvas.drawCircle(w * 0.08f, h * 0.18f, dp(54f), decorPaint)
        decorPaint.color = Color.parseColor("#1010B981")
        canvas.drawCircle(w * 0.94f, h * 0.28f, dp(70f), decorPaint)
    }

    private fun drawBlocks(canvas: Canvas, w: Float, h: Float) {
        blockPaint.style = Paint.Style.FILL

        blockPaint.color = Color.parseColor("#F6E4D8")
        canvas.save()
        canvas.rotate(-8f, w * 0.24f, h * 0.20f)
        canvas.drawRoundRect(
            w * 0.04f,
            h * 0.10f,
            w * 0.29f,
            h * 0.24f,
            dp(12f),
            dp(12f),
            blockPaint
        )
        canvas.restore()

        blockPaint.color = Color.parseColor("#E8F1EB")
        canvas.save()
        canvas.rotate(5f, w * 0.54f, h * 0.18f)
        canvas.drawRoundRect(
            w * 0.43f,
            h * 0.10f,
            w * 0.64f,
            h * 0.22f,
            dp(12f),
            dp(12f),
            blockPaint
        )
        canvas.restore()

        blockPaint.color = Color.parseColor("#F1E6D8")
        canvas.save()
        canvas.rotate(6f, w * 0.65f, h * 0.68f)
        canvas.drawRoundRect(
            w * 0.55f,
            h * 0.57f,
            w * 0.76f,
            h * 0.70f,
            dp(12f),
            dp(12f),
            blockPaint
        )
        canvas.restore()

        blockPaint.color = Color.parseColor("#E7F0EA")
        canvas.drawRoundRect(
            w * 0.86f,
            h * 0.52f,
            w * 1.02f,
            h * 0.66f,
            dp(12f),
            dp(12f),
            blockPaint
        )
    }

    private fun drawRoads(canvas: Canvas, w: Float, h: Float) {
        val horizontal = Path().apply {
            moveTo(-dp(20f), h * 0.49f)
            cubicTo(w * 0.28f, h * 0.43f, w * 0.67f, h * 0.54f, w + dp(20f), h * 0.47f)
        }

        roadPaint.strokeWidth = dp(18f)
        roadPaint.color = Color.WHITE
        canvas.drawPath(horizontal, roadPaint)

        roadLinePaint.strokeWidth = dp(1.5f)
        roadLinePaint.color = Color.parseColor("#E9E0D8")
        roadLinePaint.pathEffect = DashPathEffect(floatArrayOf(dp(8f), dp(8f)), 0f)
        canvas.drawPath(horizontal, roadLinePaint)
        roadLinePaint.pathEffect = null

        val diagonal = Path().apply {
            moveTo(w * 0.02f, h * 0.02f)
            cubicTo(w * 0.23f, h * 0.28f, w * 0.54f, h * 0.43f, w * 0.98f, h * 0.94f)
        }

        roadPaint.strokeWidth = dp(11f)
        canvas.drawPath(diagonal, roadPaint)

        roadLinePaint.strokeWidth = dp(1.2f)
        canvas.drawPath(diagonal, roadLinePaint)

        val vertical = Path().apply {
            moveTo(w * 0.72f, -dp(10f))
            lineTo(w * 0.66f, h * 0.75f)
        }

        roadPaint.strokeWidth = dp(12f)
        canvas.drawPath(vertical, roadPaint)

        roadLinePaint.strokeWidth = dp(1.2f)
        canvas.drawPath(vertical, roadLinePaint)

        smallTextPaint.textSize = dp(9f)
        smallTextPaint.color = Color.parseColor("#B6ACA3")
        canvas.drawText("建国路", w * 0.18f, h * 0.515f, smallTextPaint)
        canvas.save()
        canvas.rotate(-62f, w * 0.83f, h * 0.24f)
        canvas.drawText("光华路", w * 0.80f, h * 0.22f, smallTextPaint)
        canvas.restore()
    }

    private fun drawRoute(canvas: Canvas) {
        if (startPoint.x == 0f || endPoint.x == 0f) {
            return
        }

        path.reset()
        path.moveTo(startPoint.x, startPoint.y)
        path.quadTo(controlPoint.x, controlPoint.y, endPoint.x, endPoint.y)

        routeShadowPaint.strokeWidth = dp(14f)
        routeShadowPaint.color = Color.parseColor("#22FF6B35")
        canvas.drawPath(path, routeShadowPaint)

        routeWhitePaint.strokeWidth = dp(8f)
        routeWhitePaint.color = Color.WHITE
        canvas.drawPath(path, routeWhitePaint)

        routePaint.strokeWidth = dp(4f)
        routePaint.color = Color.parseColor("#FF6B35")
        canvas.drawPath(path, routePaint)
    }

    private fun drawMarkers(canvas: Canvas) {
        drawEndpoint(
            canvas = canvas,
            point = startPoint,
            color = Color.parseColor("#FF6B35"),
            label = "商家"
        )

        drawEndpoint(
            canvas = canvas,
            point = endPoint,
            color = Color.parseColor("#10B981"),
            label = "你"
        )

        drawRider(canvas)
    }

    private fun drawEndpoint(canvas: Canvas, point: PointF, color: Int, label: String) {
        markerPaint.style = Paint.Style.FILL
        markerPaint.color = Color.WHITE
        canvas.drawCircle(point.x, point.y, dp(13f), markerPaint)

        markerPaint.style = Paint.Style.STROKE
        markerPaint.strokeWidth = dp(3f)
        markerPaint.color = color
        canvas.drawCircle(point.x, point.y, dp(13f), markerPaint)

        markerPaint.style = Paint.Style.FILL
        markerPaint.color = color
        canvas.drawCircle(point.x, point.y, dp(5f), markerPaint)

        drawPillLabel(
            canvas = canvas,
            text = label,
            anchorX = point.x,
            anchorY = point.y - dp(21f),
            bgColor = Color.WHITE,
            textColor = color
        )
    }

    private fun drawRider(canvas: Canvas) {
        pointAt(progress, riderPoint)

        val pulseAlpha = (50 * (1f - pulse)).toInt().coerceIn(0, 255)
        pulsePaint.style = Paint.Style.FILL
        pulsePaint.color = Color.argb(pulseAlpha, 255, 107, 53)
        canvas.drawCircle(
            riderPoint.x,
            riderPoint.y,
            dp(19f) + dp(8f) * pulse,
            pulsePaint
        )

        markerPaint.style = Paint.Style.FILL
        markerPaint.color = Color.WHITE
        canvas.drawCircle(riderPoint.x, riderPoint.y, dp(13f), markerPaint)

        markerPaint.style = Paint.Style.STROKE
        markerPaint.strokeWidth = dp(3f)
        markerPaint.color = Color.parseColor("#FF6B35")
        canvas.drawCircle(riderPoint.x, riderPoint.y, dp(13f), markerPaint)

        markerPaint.style = Paint.Style.FILL
        markerPaint.color = Color.parseColor("#FF6B35")
        canvas.drawCircle(riderPoint.x, riderPoint.y, dp(5f), markerPaint)
    }

    private fun drawPillLabel(
        canvas: Canvas,
        text: String,
        anchorX: Float,
        anchorY: Float,
        bgColor: Int,
        textColor: Int
    ) {
        pillPaint.style = Paint.Style.FILL
        pillPaint.color = bgColor

        textPaint.textSize = dp(10f)
        textPaint.color = textColor
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        textPaint.textAlign = Paint.Align.CENTER

        val textWidth = textPaint.measureText(text)
        val pillWidth = textWidth + dp(16f)
        val pillHeight = dp(20f)

        val rect = RectF(
            anchorX - pillWidth / 2f,
            anchorY - pillHeight,
            anchorX + pillWidth / 2f,
            anchorY
        )

        canvas.drawRoundRect(rect, pillHeight / 2f, pillHeight / 2f, pillPaint)

        val baseline = rect.centerY() - (textPaint.ascent() + textPaint.descent()) / 2f
        canvas.drawText(text, rect.centerX(), baseline, textPaint)
    }

    private fun pointAt(t: Float, out: PointF) {
        val safeT = t.coerceIn(0f, 1f)
        val inv = 1f - safeT
        out.x = inv * inv * startPoint.x + 2f * inv * safeT * controlPoint.x + safeT * safeT * endPoint.x
        out.y = inv * inv * startPoint.y + 2f * inv * safeT * controlPoint.y + safeT * safeT * endPoint.y
    }
}
```

```kotlin
文件：OrderProgressView.kt
package com.example.foodtracker

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View

class OrderProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val nodePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    private val labels = arrayOf("已下单", "商家备餐", "配送中", "已送达")
    private var currentStep = 2

    fun setCurrentStep(step: Int) {
        currentStep = step.coerceIn(0, 3)
        invalidate()
    }

    private fun dp(value: Float): Float {
        return value * density
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) {
            return
        }

        val startX = dp(18f)
        val endX = w - dp(18f)
        val gap = (endX - startX) / 3f
        val y = dp(23f)

        linePaint.strokeWidth = dp(2.5f)
        linePaint.color = Color.parseColor("#ECE8E3")
        canvas.drawLine(startX, y, endX, y, linePaint)

        linePaint.color = Color.parseColor("#FF6B35")
        canvas.drawLine(startX, y, startX + gap * currentStep, y, linePaint)

        for (index in 0..3) {
            val cx = startX + gap * index
            val isCompleted = index < currentStep
            val isCurrent = index == currentStep

            if (isCompleted) {
                nodePaint.style = Paint.Style.FILL
                nodePaint.color = Color.parseColor("#FF6B35")
                canvas.drawCircle(cx, y, dp(8f), nodePaint)
                drawCheck(canvas, cx, y)
            } else if (isCurrent) {
                nodePaint.style = Paint.Style.FILL
                nodePaint.color = Color.parseColor("#FF6B35")
                canvas.drawCircle(cx, y, dp(8.5f), nodePaint)

                if (currentStep == 3) {
                    drawCheck(canvas, cx, y)
                } else {
                    nodePaint.color = Color.WHITE
                    canvas.drawCircle(cx, y, dp(3f), nodePaint)
                }
            } else {
                nodePaint.style = Paint.Style.FILL
                nodePaint.color = Color.WHITE
                canvas.drawCircle(cx, y, dp(8.5f), nodePaint)

                nodePaint.style = Paint.Style.STROKE
                nodePaint.strokeWidth = dp(2f)
                nodePaint.color = Color.parseColor("#D8D2CB")
                canvas.drawCircle(cx, y, dp(8.5f), nodePaint)
            }

            textPaint.color = if (index <= currentStep) {
                Color.parseColor("#E95520")
            } else {
                Color.parseColor("#9CA3AF")
            }
            textPaint.textSize = dp(11f)
            textPaint.typeface = if (index == currentStep) {
                Typeface.create("sans-serif-medium", Typeface.NORMAL)
            } else {
                Typeface.create("sans-serif", Typeface.NORMAL)
            }
            canvas.drawText(labels[index], cx, y + dp(28f), textPaint)
        }
    }

    private fun drawCheck(canvas: Canvas, cx: Float, cy: Float) {
        checkPaint.strokeWidth = dp(2f)
        checkPaint.color = Color.WHITE

        val checkPath = Path().apply {
            moveTo(cx - dp(3.5f), cy)
            lineTo(cx - dp(0.5f), cy + dp(3f))
            lineTo(cx + dp(4.5f), cy - dp(3f))
        }

        canvas.drawPath(checkPath, checkPaint)
    }
}
```