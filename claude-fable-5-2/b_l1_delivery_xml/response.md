## 设计思路

采用现代外卖应用的视觉语言：**主色橙色系（#FF6B35）**作为品牌强调色，搭配浅灰背景与白色卡片营造层次感。顶部自定义 View 绘制简化地图，使用渐变背景 + Canvas 绘制街道网格、起终点标记、配送路径弧线及骑手位置脉冲动画。订单状态卡片采用分段式进度条设计，配合图标与连接线展示流程。骑手信息卡片横向布局头像与信息，右侧放置描边样式的快捷操作按钮。餐品明细使用 RecyclerView + 可展开的费用详情区域，点击箭头图标切换展开状态并带透明度动画。所有交互元素添加 ripple 反馈，统一 12dp 圆角与 16dp 卡片间距，确保视觉一致性与操作流畅性。

---

### **res/values/colors.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="primary_orange">#FF6B35</color>
    <color name="primary_orange_dark">#E55A2B</color>
    <color name="primary_orange_light">#FFE5DD</color>
    
    <color name="background_gray">#F5F5F5</color>
    <color name="card_white">#FFFFFF</color>
    
    <color name="text_primary">#333333</color>
    <color name="text_secondary">#666666</color>
    <color name="text_hint">#999999</color>
    
    <color name="divider_gray">#E0E0E0</color>
    <color name="border_gray">#D0D0D0</color>
    
    <color name="success_green">#4CAF50</color>
    <color name="map_grid">#E8E8E8</color>
    <color name="map_path">#FF8A65</color>
    <color name="rider_pulse">#80FF6B35</color>
</resources>
```

---

### **res/drawable/bg_card.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/card_white"/>
    <corners android:radius="12dp"/>
</shape>
```

---

### **res/drawable/bg_button_primary.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/primary_orange_dark">
    <item>
        <shape>
            <solid android:color="@color/primary_orange"/>
            <corners android:radius="20dp"/>
        </shape>
    </item>
</ripple>
```

---

### **res/drawable/bg_button_outline.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/primary_orange_light">
    <item>
        <shape>
            <stroke android:width="1.5dp" android:color="@color/primary_orange"/>
            <corners android:radius="20dp"/>
        </shape>
    </item>
</ripple>
```

---

### **res/drawable/bg_map_gradient.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="135"
        android:startColor="#FFF3E0"
        android:centerColor="#FFECB3"
        android:endColor="#FFE0B2"
        android:type="linear"/>
    <corners android:topLeftRadius="0dp" android:topRightRadius="0dp"/>
</shape>
```

---

### **res/drawable/bg_progress_active.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/primary_orange"/>
    <corners android:radius="2dp"/>
</shape>
```

---

### **res/drawable/bg_progress_inactive.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/divider_gray"/>
    <corners android:radius="2dp"/>
</shape>
```

---

### **res/drawable/bg_avatar_placeholder.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/primary_orange_light"/>
</shape>
```

---

### **res/drawable/bg_food_thumbnail.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#FFF8E1"/>
    <corners android:radius="6dp"/>
</shape>
```

---

### **res/drawable/ic_order_placed.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary_orange"
        android:pathData="M9,16.17L4.83,12l-1.42,1.41L9,19 21,7l-1.41,-1.41z"/>
</vector>
```

---

### **res/drawable/ic_cooking.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary_orange"
        android:pathData="M8.1,13.34l2.83,-2.83L3.91,3.5c-1.56,1.56 -1.56,4.09 0,5.66l4.19,4.18zM14.88,11.53c1.53,0.71 3.68,0.21 5.27,-1.38 1.91,-1.91 2.28,-4.65 0.81,-6.12 -1.46,-1.46 -4.2,-1.1 -6.12,0.81 -1.59,1.59 -2.09,3.74 -1.38,5.27L3.7,19.87l1.41,1.41L12,14.41l6.88,6.88 1.41,-1.41L13.41,13l1.47,-1.47z"/>
</vector>
```

---

### **res/drawable/ic_delivery.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/primary_orange"
        android:pathData="M18,18.5a1.5,1.5 0,0 1,-3 0,1.5 1.5,0 0,1 3,0z"/>
    <path
        android:fillColor="@color/primary_orange"
        android:pathData="M6.5,18.5A1.5,1.5 0,1 0,9 18.5,1.5 1.5,0 0,0 6.5,18.5z"/>
    <path
        android:fillColor="@color/primary_orange"
        android:pathData="M20,8h-3V4H3C1.9,4 1,4.9 1,6v11h2c0,1.66 1.34,3 3,3s3,-1.34 3,-3h6c0,1.66 1.34,3 3,3s3,-1.34 3,-3h2v-5l-3,-4zM19.5,9.5l1.96,2.5H17V9.5h2.5z"/>
</vector>
```

---

### **res/drawable/ic_complete.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/divider_gray"
        android:pathData="M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM10,17l-5,-5 1.41,-1.41L10,14.17l7.59,-7.59L19,8l-9,9z"/>
</vector>
```

---

### **res/drawable/ic_arrow_down.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_secondary"
        android:pathData="M7.41,8.59L12,13.17l4.59,-4.58L18,10l-6,6 -6,-6 1.41,-1.41z"/>
</vector>
```

---

### **res/layout/activity_main.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/background_gray"
    tools:context=".MainActivity">

    <com.example.deliverytracker.MapView
        android:id="@+id/mapView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:background="@drawable/bg_map_gradient"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintHeight_percent="0.38"/>

    <androidx.core.widget.NestedScrollView
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:fillViewport="true"
        app:layout_constraintTop_toBottomOf="@id/mapView"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintBottom_toBottomOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingTop="16dp"
            android:paddingBottom="24dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardOrderStatus"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginEnd="16dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:padding="20dp">

                <TextView
                    android:id="@+id/tvStatusTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="骑手配送中"
                    android:textColor="@color/text_primary"
                    android:textSize="20sp"
                    android:textStyle="bold"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintStart_toStartOf="parent"/>

                <TextView
                    android:id="@+id/tvEta"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="预计 15 分钟送达"
                    android:textColor="@color/primary_orange"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    android:layout_marginTop="8dp"
                    app:layout_constraintTop_toBottomOf="@id/tvStatusTitle"
                    app:layout_constraintStart_toStartOf="parent"/>

                <LinearLayout
                    android:id="@+id/layoutProgress"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal"
                    android:layout_marginTop="24dp"
                    app:layout_constraintTop_toBottomOf="@id/tvEta"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintEnd_toEndOf="parent">

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical"
                        android:gravity="center">

                        <ImageView
                            android:id="@+id/ivProgress1"
                            android:layout_width="32dp"
                            android:layout_height="32dp"
                            android:src="@drawable/ic_order_placed"
                            android:contentDescription="已下单"/>

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="已下单"
                            android:textColor="@color/primary_orange"
                            android:textSize="12sp"
                            android:layout_marginTop="6dp"/>
                    </LinearLayout>

                    <View
                        android:id="@+id/progressLine1"
                        android:layout_width="0dp"
                        android:layout_height="3dp"
                        android:layout_weight="1"
                        android:layout_gravity="center_vertical"
                        android:layout_marginBottom="28dp"
                        android:background="@drawable/bg_progress_active"/>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical"
                        android:gravity="center">

                        <ImageView
                            android:id="@+id/ivProgress2"
                            android:layout_width="32dp"
                            android:layout_height="32dp"
                            android:src="@drawable/ic_cooking"
                            android:contentDescription="商家备餐"/>

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="商家备餐"
                            android:textColor="@color/primary_orange"
                            android:textSize="12sp"
                            android:layout_marginTop="6dp"/>
                    </LinearLayout>

                    <View
                        android:id="@+id/progressLine2"
                        android:layout_width="0dp"
                        android:layout_height="3dp"
                        android:layout_weight="1"
                        android:layout_gravity="center_vertical"
                        android:layout_marginBottom="28dp"
                        android:background="@drawable/bg_progress_active"/>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical"
                        android:gravity="center">

                        <ImageView
                            android:id="@+id/ivProgress3"
                            android:layout_width="32dp"
                            android:layout_height="32dp"
                            android:src="@drawable/ic_delivery"
                            android:contentDescription="配送中"/>

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="配送中"
                            android:textColor="@color/primary_orange"
                            android:textSize="12sp"
                            android:layout_marginTop="6dp"/>
                    </LinearLayout>

                    <View
                        android:id="@+id/progressLine3"
                        android:layout_width="0dp"
                        android:layout_height="3dp"
                        android:layout_weight="1"
                        android:layout_gravity="center_vertical"
                        android:layout_marginBottom="28dp"
                        android:background="@drawable/bg_progress_inactive"/>

                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:orientation="vertical"
                        android:gravity="center">

                        <ImageView
                            android:id="@+id/ivProgress4"
                            android:layout_width="32dp"
                            android:layout_height="32dp"
                            android:src="@drawable/ic_complete"
                            android:contentDescription="已送达"/>

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="已送达"
                            android:textColor="@color/text_hint"
                            android:textSize="12sp"
                            android:layout_marginTop="6dp"/>
                    </LinearLayout>

                </LinearLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/cardRider"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginEnd="16dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_card"
                android:elevation="2dp"
                android:padding="16dp">

                <View
                    android:id="@+id/ivRiderAvatar"
                    android:layout_width="56dp"
                    android:layout_height="56dp"
                    android:background="@drawable/bg_avatar_placeholder"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintBottom_toBottomOf="parent"/>

                <TextView
                    android:id="@+id/tvRiderName"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="李师傅"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold"
                    android:layout_marginStart="12dp"
                    app:layout_constraintTop_toTopOf="@id/ivRiderAvatar"
                    app:layout_constraintStart_toEndOf="@id/ivRiderAvatar"/>

                <TextView
                    android:id="@+id/tvRiderRating"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="⭐ 4.9 分 · 已送 2347 单"
                    android:textColor="@color/text_secondary"
                    android:textSize="13sp"
                    android:layout_marginStart="12dp"
                    android:layout_marginTop="6dp"
                    app:layout_constraintTop_toBottomOf="@id/tvRiderName"
                    app:layout_constraintStart_toEndOf="@id/ivRiderAvatar"/>

                <Button
                    android:id="@+id/btnContactRider"
                    android:layout_width="wrap_content"
                    android:layout_height="36dp"
                    android:text="联系骑手"
                    android:textColor="@color/primary_orange"
                    android:textSize="13sp"
                    android:background="@drawable/bg_button_outline"
                    android:paddingStart="16dp"
                    android:paddingEnd="16dp"
                    android:minWidth="0dp"
                    android:minHeight="0dp"
                    app:layout_constraintTop_toTopOf="parent"
                    app:layout_constraintEnd_toStartOf="@id/btnTip"/>

                <Button
                    android:id="@+id/btnTip"
                    android:layout_width="wrap_content"
                    android:layout_height="36dp"
                    android:text="打赏"
                    android:textColor="@color/card_white"
                    android:textSize="13sp"
                    android:background="@drawable/bg_button_primary"
                    android:paddingStart="20dp"
                    android:paddingEnd="20dp"
                    android:minWidth="0dp"
                    android:min