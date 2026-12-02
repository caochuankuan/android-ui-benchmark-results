设计思路：页面以“外卖订单实时追踪”为主题，采用深橙色主色调(#FF6B00)与米色背景(#F8F1E9)，营造温馨实时感。地图使用自定义LayerDrawable叠加渐变街道纹理、弧形配送路径以及商家起点、用户终点及骑手当前位置标记点。订单状态卡片整合高亮倒计时与分段式进度布局，实现“已下单 -> 商家备餐 -> 配送中 -> 已送达”的4段进度。骑手信息卡片包含圆形头像、姓名和服务评分，按钮点击有反馈效果。餐品明细卡片使用RecyclerView展示4道菜品列表，支持点击展开收起详细费用明细。整体使用ConstraintLayout优化布局，圆角统一，交互逻辑通过ViewBinding绑定Mock数据实现状态更新与倒计时。
res/values/colors.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="primary">#FF6B00</color>
    <color name="primary_dark">#E55A00</color>
    <color name="background">#F8F1E9</color>
    <color name="card_background">#FFFFFF</color>
    <color name="text_primary">#333333</color>
    <color name="text_secondary">#666666</color>
    <color name="time_color">#FF6B00</color>
    <color name="segment_filled">#FF6B00</color>
    <color name="segment_unfilled">#E0E0E0</color>
    <color name="segment_unfilled2">#BDBDBD</color>
    <color name="success">#34C759</color>
    <color name="error">#F44336</color>
</resources>
```
res/drawable/map_background.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <!-- Background gradient for streets -->
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="135"
                android:startColor="#E0F7FA"
                android:endColor="#F0F4F8" />
            <corners android:radius="8dp" />
        </shape>
    </item>
    <!-- Horizontal street lines -->
    <item android:top="35dp">
        <shape android:shape="rectangle">
            <solid android:color="#B0BEC5" />
            <size android:width="220dp" android:height="3dp" />
        </shape>
    </item>
    <item android:top="85dp">
        <shape android:shape="rectangle">
            <solid android:color="#B0BEC5" />
            <size android:width="220dp" android:height="3dp" />
        </shape>
    </item>
    <item android:top="135dp">
        <shape android:shape="rectangle">
            <solid android:color="#B0BEC5" />
            <size android:width="220dp" android:height="3dp" />
        </shape>
    </item>
    <!-- Vertical street lines -->
    <item android:left="25dp">
        <shape android:shape="rectangle">
            <solid android:color="#B0BEC5" />
            <size android:width="3dp" android:height="160dp" />
        </shape>
    </item>
    <item android:left="80dp">
        <shape android:shape="rectangle">
            <solid android:color="#B0BEC5" />
            <size android:width="3dp" android:height="160dp" />
        </shape>
    </item>
    <!-- Delivery path arc approximation (curved line) -->
    <item android:left="40dp" android:top="45dp" android:right="40dp" android:bottom="45dp">
        <shape android:shape="rectangle">
            <solid android:color="#00000000" />
            <stroke
                android:width="6dp"
                android:color="#FF6B00"
                android:lineCap="round" />
            <corners android:radius="3dp" />
        </shape>
    </item>
    <!-- Merchant start point (green circle) -->
    <item android:left="35dp" android:top="55dp">
        <shape android:shape="oval">
            <solid android:color="#4CAF50" />
            <size android:width="24dp" android:height="24dp" />
        </shape>
    </item>
    <!-- User end point (red circle) -->
    <item android:right="35dp" android:bottom="55dp">
        <shape android:shape="oval">
            <solid android:color="#F44336" />
            <size android:width="24dp" android:height="24dp" />
        </shape>
    </item>
    <!-- Rider current position (blue dot with white border) -->
    <item android:centerInParent="true">
        <shape android:shape="oval">
            <solid android:color="#2196F3" />
            <size android:width="18dp" android:height="18dp" />
            <stroke android:width="4dp" android:color="#FFFFFF" />
        </shape>
    </item>
</layer-list>
```
res/drawable/food_placeholder.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#E0E0E0" />
    <corners android:radius="4dp" />
    <size android:width="60dp" android:height="60dp" />
</shape>
```
res/drawable/rider_avatar.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="#E0E0E0" />
    <size android:width="60dp" android:height="60dp" />
</shape>
```
res/layout/activity_main.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/background"
    tools:context=".MainActivity">

    <!-- 地图占位区域 -->
    <FrameLayout
        android:id="@+id/map_container"
        android:layout_width="0dp"
        android:layout_height="200dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">
        <ImageView
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:src="@drawable/map_background"
            android:scaleType="centerCrop" />
    </FrameLayout>

    <!-- 订单状态核心卡片 -->
    <androidx.cardview.widget.CardView
        android:id="@+id/status_card"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:cardCornerRadius="16dp"
        app:cardElevation="4dp"
        app:layout_constraintTop_toBottomOf="@id/map_container"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_margin="16dp">
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">
            <TextView
                android:id="@+id/status_text"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="骑手配送中"
                android:textColor="@color/primary"
                android:textSize="18sp"
                android:textStyle="bold" />
            <TextView
                android:id="@+id/time_text"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="预计送达 18分钟"
                android:textColor="@color/text_secondary" />
            <TextView
                android:id="@+id/countdown_text"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="00:18"
                android:textColor="@color/time_color"
                android:textSize="24sp"
                android:textStyle="bold" />
            <LinearLayout
                android:id="@+id/progress_layout"
                android:layout_width="match_parent"
                android:layout_height="8dp"
                android:orientation="horizontal"
                android:layout_marginTop="8dp"
                android:weightSum="4">
                <View
                    android:layout_width="0dp"
                    android:layout_height="8dp"
                    android:layout_weight="1"
                    android:background="@color/segment_unfilled" />
                <View
                    android:layout_width="0dp"
                    android:layout_height="8dp"
                    android:layout_weight="1"
                    android:background="@color/segment_unfilled" />
                <View
                    android:layout_width="0dp"
                    android:layout_height="8dp"
                    android:layout_weight="1"
                    android:background="@color/segment_unfilled" />
                <View
                    android:layout_width="0dp"
                    android:layout_height="8dp"
                    android:layout_weight="1"
                    android:background="@color/segment_filled" />
            </LinearLayout>
        </LinearLayout>
    </androidx.cardview.widget.CardView>

    <!-- 骑手信息卡片 -->
    <androidx.cardview.widget.CardView
        android:id="@+id/rider_card"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:cardCornerRadius="16dp"
        app:cardElevation="4dp"
        app:layout_constraintTop_toBottomOf="@id/status_card"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_margin="16dp">
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:padding="16dp">
            <ImageView
                android:id="@+id/avatar_image"
                android:layout_width="60dp"
                android:layout_height="60dp"
                android:layout_gravity="center"
                android:src="@drawable/rider_avatar" />
            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="vertical"
                android:layout_marginStart="16dp">
                <TextView
                    android:id="@+id/rider_name"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="张小骑"
                    android:textSize="16sp"
                    android:textColor="@color/text_primary" />
                <TextView
                    android:id="@+id/rider_rating"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="4.9 (128)" />
            </LinearLayout>
            <Button
                android:id="@+id/contact_button"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="联系骑手"
                android:backgroundTint="@color/primary"
                android:textColor="#FFFFFF"
                android:layout_marginStart="8dp" />
            <Button
                android:id="@+id/reward_button"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="打赏"
                android:backgroundTint="#FF9800"
                android:textColor="#FFFFFF"
                android:layout_marginStart="8dp" />
        </LinearLayout>
    </androidx.cardview.widget.CardView>

    <!-- 餐品明细与费用卡片 -->
    <androidx.cardview.widget.CardView
        android:id="@+id/food_card"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:cardCornerRadius="16dp"
        app:cardElevation="4dp"
        app:layout_constraintTop_toBottomOf="@id/rider_card"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        android:layout_margin="16dp">
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">
            <TextView
                android:id="@+id/shop_name"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="老王家小炒"
                android:textSize="16sp"
                android:textColor="@color/text_primary" />
            <RecyclerView
                android:id="@+id/food_list"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp" />
            <TextView
                android:id="@+id/delivery_fee_text"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="配送费 ¥3"
                android:textSize="14sp"
                android:layout_marginTop="8dp" />
            <TextView
                android:id="@+id/total_price_text"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="实付 ¥48.5"
                android:textSize="18sp"
                android:textColor="@color/primary"
                android:textStyle="bold" />
            <Button
                android:id="@+id/expand_button"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="展开明细"
                android:layout_marginTop="8dp" />
            <TextView
                android:id="@+id/detail_text"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="展开详细费用明细：餐品 ¥45.5"
                android:visibility="gone" />
        </LinearLayout>
    </androidx.cardview.widget.CardView>
</androidx.constraintlayout.widget.ConstraintLayout>
```
res/layout/item_food.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:padding="8dp">
    <ImageView
        android:layout_width="60dp"
        android:layout_height="60dp"
        android:src="@drawable/food_placeholder" />
    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:orientation="vertical"
        android:layout_marginStart="8dp">
        <TextView
            android:id="@+id/name_text"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="宫保鸡丁"
            android:textSize="16sp" />
        <TextView
            android:id="@+id/spec_text"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="小份 1份" />
    </LinearLayout>
    <TextView
        android:id="@+id<|eos|>