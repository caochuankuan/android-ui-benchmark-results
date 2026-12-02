### 设计思路

1. 采用「浅灰蓝背景 + 纯白大圆角悬浮卡片 + 活力橙高亮」的配色体系，通过状态卡片负边距上移叠压地图，构建轻盈的视觉层级与沉浸感。
2. 地图区域由自定义 `MapTraceView` 基于 Canvas 渐变、街道网格与 `PathMeasure` 贝塞尔曲线绘制，骑手标记随倒计时平滑位移，还原「实时追踪」体感。
3. 进度条采用精确权重对齐的「底层连线 + 上层节点」方案；费用区利用 ViewBinding 对 `<include>` 的直映射能力，兼顾 `tools` 静态预览与零手动膨胀的代码简洁度。
4. 交互上除展开旋转动画外，特别设计了「打赏 → 实付金额 +5 → 明细自动展开并新增行」的数值联动闭环，让 Mock 数据具备真实产品逻辑。

> 依赖说明：基于默认现代 Android 工程（`ViewBinding` 已开启，含 `androidx.constraintlayout`、`material`、`core-ktx`），包名统一为 `com.example.tracking`。

---

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="colorPrimary">#FF7A00</color>
    <color name="colorPrimaryDark">#E66D00</color>
    <color name="colorBackground">#F4F6F9</color>
    <color name="colorCard">#FFFFFF</color>
    <color name="colorTextPrimary">#1C1E21</color>
    <color name="colorTextSecondary">#8A9099</color>
    <color name="colorTextHint">#B0B5BE</color>
    <color name="colorDivider">#EEF0F3</color>
    <color name="colorTagBg">#FFF3E6</color>
    <color name="colorSuccess">#00B578</color>
    <color name="colorMapBgStart">#E8F1F8</color>
    <color name="colorMapBgEnd">#D4E4F0</color>
    <color name="colorMapPathBg">#FFE0C2</color>
</resources>
```

---

### `res/drawable/bg_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/colorCard" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_countdown.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/colorTagBg" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_capsule.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#E6FFFFFF" />
    <stroke android:width="0.5dp" android:color="#33FFFFFF" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_btn_outline.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@android:color/transparent" />
    <stroke android:width="1dp" android:color="@color/colorDivider" />
    <corners android:radius="24dp" />
</shape>
```

### `res/drawable/bg_btn_primary.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/colorPrimary" />
    <corners android:radius="24dp" />
</shape>
```

### `res/drawable/bg_tag.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/colorTagBg" />
    <corners android:radius="6dp" />
</shape>
```

### `res/drawable/bg_fee_detail.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/colorBackground" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="45"
        android:startColor="#E2E8F0"
        android:endColor="#F1F4F8" />
    <corners android:radius="10dp" />
</shape>
```

### `res/drawable/bg_avatar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="90"
        android:startColor="#FFD194"
        android:endColor="#FF7A00" />
</shape>
```

### `res/drawable/dot_done.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/colorPrimary" />
            <size android:width="20dp" android:height="20dp" />
        </shape>
    </item>
    <item
        android:bottom="4dp"
        android:left="4dp"
        android:right="4dp"
        android:top="4dp"
        android:drawable="@drawable/ic_check" />
</layer-list>
```

### `res/drawable/dot_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/colorMapPathBg" />
            <size android:width="24dp" android:height="24dp" />
        </shape>
    </item>
    <item
        android:bottom="5dp"
        android:left="5dp"
        android:right="5dp"
        android:top="5dp">
        <shape android:shape="oval">
            <solid android:color="@color/colorPrimary" />
        </shape>
    </item>
</layer-list>
```

### `res/drawable/dot_pending.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/colorDivider" />
    <size android:width="12dp" android:height="12dp" />
</shape>
```

### `res/drawable/ic_check.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M9,16.17L4.83,12l-1.42,1.41L9,19 21,7l-1.41,-1.41z" />
</vector>
```

### `res/drawable/ic_arrow_down.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#8A9099"
        android:pathData="M7.41,8.59L12,13.17l4.59,-4.58L18,10l-6,6 -6,-6 1.41,-1.41z" />
</vector>
```

### `res/drawable/ic_clock.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="14dp"
    android:height="14dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FF7A00"
        android:pathData="M11.99,2C6.47,2 2,6.48 2,12s4.47,10 9.99,10C17.52,22 22,17.52 22,12S17.52,2 11.99,2zM12,20c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8zM12.5,7H11v6l5.25,3.15 0.75,-1.23 -4.5,-2.67z" />
</vector>
```

### `res/drawable/ic_phone.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1C1E21"
        android:pathData="M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z" />
</vector>
```

### `res/drawable/ic_gift.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M20,6h-2.18c0.11,-0.31 0.18,-0.65 0.18,-1 0,-1.66 -1.34,-3 -3,-3 -1.05,0 -1.96,0.54 -2.5,1.35L12,4.1 11.5,3.35C10.96,2.54 10.05,2 9,2 7.34,2 6,3.34 6,5c0,0.35 0.07,0.69 0.18,1H4c-1.11,0 -1.99,0.89 -1.99,2L2,19c0,1.11 0.89,2 2,2h16c1.11,0 2,-0.89 2,-2V8c0,-1.11 -0.89,-2 -2,-2zM9,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM15,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM20,19H4v-2h16v2zM20,15H4V9h4.08L7,10.83 8.62,12 12,7.4 15.38,12 17,10.83 15.92,9H20v6z" />
</vector>
```

### `res/drawable/ic_shop.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="16dp"
    android:height="16dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1C1E21"
        android:pathData="M20,4H4v2h16V4zM21,14v-2l-1,-5H4L3,12v2h1v6h10v-6h4v6h2v-6h1zM12,18H6v-4h6V18z" />
</vector>
```

---

### `res/layout/item_food.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:paddingVertical="6dp">

    <View
        android:id="@+id/ivThumb"
        android:layout_width="56dp"
        android:layout_height="56dp"
        android:background="@drawable/bg_thumb"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <TextView
        android:id="@+id/tvName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="8dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/colorTextPrimary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/tvCount"
        app:layout_constraintStart_toEndOf="@id/ivThumb"
        app:layout_constraintTop_toTopOf="@id/ivThumb"
        tools:text="香辣鸡腿堡" />

    <TextView
        android:id="@+id/tvSpec"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:textColor="@color/colorTextSecondary"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="@id/tvName"
        app:layout_constraintStart_toStartOf="@id/tvName"
        app:layout_constraintTop_toBottomOf="@id/tvName"
        tools:text="微辣 · 单点" />

    <TextView
        android:id="@+id/tvCount"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textColor="@color/colorTextSecondary"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/ivThumb"
        tools:text="x1" />

    <TextView
        android:id="@+id/tvPrice"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:textColor="@color/colorTextPrimary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvCount"
        tools:text="¥18.00" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `res/layout/item_fee.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:paddingVertical="3dp">

    <TextView
        android:id="@+id/tvFeeLabel"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:textColor="@color/colorTextSecondary"
        android:textSize="12sp"
        tools:text="餐品小计" />

    <TextView
        android:id="@+id/tvFeeAmount"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:gravity="end"
        android:textColor="@color/colorTextPrimary"
        android:textSize="12sp"
        tools:text="¥45.50" />

</LinearLayout>
```

### `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/colorBackground"
    android:clipToPadding="false"
    android:overScrollMode="never"
    android:paddingBottom="32dp"
    tools:context=".MainActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical">

        <!-- 1. 实时地图区 -->
        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="260dp">

            <com.example.tracking.MapTraceView
                android:id="@+id/mapView"
                android:layout_width="match_parent"
                android:layout_height="match_parent" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="top|center_horizontal"
                android:layout_marginTop="20dp"
                android:background="@drawable/bg_capsule"
                android:paddingHorizontal="14dp"
                android:paddingVertical="7dp"
                android:text="🛰️ 实时追踪 · GPS 信号良好"
                android:textColor="@color/colorTextPrimary"
                android:textSize="12sp"
                android:textStyle="bold" />

        </FrameLayout>

        <!-- 2. 订单状态卡片 (负边距叠压地图) -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/cardStatus"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="-28dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_card"
            android:elevation="6dp"
            android:padding="20dp">

            <TextView
                android:id="@+id/tvStatusTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="骑手配送中"
                android:textColor="@color/colorTextPrimary"
                android:textSize="18sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvEta"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:drawableStart="@drawable/ic_clock"
                android:drawablePadding="5dp"
                android:gravity="center_vertical"
                android:text="预计 12:45 送达"
                android:textColor="@color/colorTextSecondary"
                android:textSize="12sp"
                app:layout_constraintBottom_toBottomOf="@id/tvStatusTitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvStatusTitle" />

            <TextView
                android:id="@+id/tvCountdown"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:background="@drawable/bg_countdown"
                android:gravity="center"
                android:padding="12dp"
                android:textColor="@color/colorTextPrimary"
                android:textSize="14sp"
                app:layout_constraintTop_toBottomOf="@id/tvStatusTitle"
                tools:text="距送达还剩  08:24" />

            <!-- 4 段式进度条：底层精确权重连线 + 上层节点 -->
            <FrameLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                app:layout_constraintTop_toBottomOf="@id/tvCountdown">

                <!-- 灰底全线：左右各留 0.5 个节点宽 (weightSum=8 留 1) -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="2dp"
                    android:layout_marginTop="11dp"
                    android:orientation="horizontal"
                    android:weightSum="8">
                    <View android:layout_width="0dp" android:layout_height="0dp" android:layout_weight="1" />
                    <View android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="6" android:background="@color/colorDivider" />
                    <View android:layout_width="0dp" android:layout_height="0dp" android:layout_weight="1" />
                </LinearLayout>

                <!-- 橙色已走线：占中间 6 份里的 4 份 (抵达第 3 节点) -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="2dp"
                    android:layout_marginTop="11dp"
                    android:orientation="horizontal"
                    android:weightSum="8">
                    <View android:layout_width="0dp" android:layout_height="0dp" android:layout_weight="1" />
                    <LinearLayout android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="6" android:orientation="horizontal" android:weightSum="6">
                        <View android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="4" android:background="@color/colorPrimary" />
                        <View android:layout_width="0dp" android:layout_height="0dp" android:layout_weight="2" />
                    </LinearLayout>
                    <View android:layout_width="0dp" android:layout_height="0dp" android:layout_weight="1" />
                </LinearLayout>

                <!-- 节点层 -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:gravity="center_horizontal" android:orientation="vertical">
                        <ImageView android:layout_width="24dp" android:layout_height="24dp" android:scaleType="centerInside" android:src="@drawable/dot_done" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="6dp" android:text="已下单" android:textColor="@color/colorTextSecondary" android:textSize="11sp" />
                    </LinearLayout>

                    <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:gravity="center_horizontal" android:orientation="vertical">
                        <ImageView android:layout_width="24dp" android:layout_height="24dp" android:scaleType="centerInside" android:src="@drawable/dot_done" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="6dp" android:text="商家备餐" android:textColor="@color/colorTextSecondary" android:textSize="11sp" />
                    </LinearLayout>

                    <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:gravity="center_horizontal" android:orientation="vertical">
                        <ImageView android:layout_width="24dp" android:layout_height="24dp" android:scaleType="centerInside" android:src="@drawable/dot_active" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="6dp" android:text="配送中" android:textColor="@color/colorPrimary" android:textSize="11sp" android:textStyle="bold" />
                    </LinearLayout>

                    <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:gravity="center_horizontal" android:orientation="vertical">
                        <ImageView android:layout_width="24dp" android:layout_height="24dp" android:scaleType="centerInside" android:src="@drawable/dot_pending" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="6dp" android:text="已送达" android:textColor="@color/colorTextHint" android:textSize="11sp" />
                    </LinearLayout>

                </LinearLayout>
            </FrameLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- 3. 骑手信息卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="16dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_card"
            android:elevation="2dp"
            android:orientation="vertical"
            android:padding="18dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content">

                <View
                    android:id="@+id/ivAvatar"
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:background="@drawable/bg_avatar"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvRiderName"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="12dp"
                    android:text="李师傅"
                    android:textColor="@color/colorTextPrimary"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toEndOf="@id/ivAvatar"
                    app:layout_constraintTop_toTopOf="@id/ivAvatar" />

                <TextView
                    android:id="@+id/tvRiderTag"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:background="@drawable/bg_tag"
                    android:paddingHorizontal="6dp"
                    android:paddingVertical="2dp"
                    android:text="⭐ 4.9 服务之星"
                    android:textColor="@color/colorPrimary"
                    android:textSize="10sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/tvRiderName"
                    app:layout_constraintStart_toEndOf="@id/tvRiderName"
                    app:layout_constraintTop_toTopOf="@id/tvRiderName" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="12dp"
                    android:layout_marginTop="4dp"
                    android:text="已安全配送 1,204 单"
                    android:textColor="@color/colorTextSecondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toEndOf="@id/ivAvatar"
                    app:layout_constraintTop_toBottomOf="@id/tvRiderName" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:orientation="horizontal"
                android:weightSum="2">

                <TextView
                    android:id="@+id/btnContact"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="6dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_btn_outline"
                    android:drawableStart="@drawable/ic_phone"
                    android:drawablePadding="6dp"
                    android:gravity="center"
                    android:paddingVertical="9dp"
                    android:text="联系骑手"
                    android:textColor="@color/colorTextPrimary"
                    android:textSize="13sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/btnTip"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_btn_primary"
                    android:drawableStart="@drawable/ic_gift"
                    android:drawablePadding="6dp"
                    android:gravity="center"
                    android:paddingVertical="9dp"
                    android:text="打赏骑手"
                    android:textColor="#FFFFFF"
                    android:textSize="13sp"
                    android:textStyle="bold" />

            </LinearLayout>
        </LinearLayout>

        <!-- 4. 餐品与费用卡片 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginTop="16dp"
            android:layout_marginEnd="16dp"
            android:background="@drawable/bg_card"
            android:elevation="2dp"
            android:orientation="vertical"
            android:padding="20dp">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:drawableStart="@drawable/ic_shop"
                android:drawablePadding="8dp"
                android:gravity="center_vertical"
                android:text="塔斯汀·中国汉堡 (望京店)"
                android:textColor="@color/colorTextPrimary"
                android:textSize="15sp"
                android:textStyle="bold" />

            <View
                android:layout_width="match_parent"
                android:layout_height="1dp"
                android:layout_marginVertical="16dp"
                android:background="@color/colorDivider" />

            <include android:id="@+id/food1" layout="@layout/item_food" />
            <include android:id="@+id/food2" layout="@layout/item_food" />
            <include android:id="@+id/food3" layout="@layout/item_food" />
            <include android:id="@+id/food4" layout="@layout/item_food" />

            <View
                android:layout_width="match_parent"
                android:layout_height="1dp"
                android:layout_marginVertical="16dp"
                android:background="@color/colorDivider" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content">

                <TextView
                    android:id="@+id/tvTotalLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="实付"
                    android:textColor="@color/colorTextSecondary"
                    android:textSize="13sp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tvTotalAmount"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="8dp"
                    android:textColor="@color/colorPrimary"
                    android:textSize="20sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toEndOf="@id/tvTotalLabel"
                    app:layout_constraintTop_toTopOf="parent"
                    tools:text="¥48.50" />

                <LinearLayout
                    android:id="@+id/btnToggleDetail"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:padding="4dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="费用明细"
                        android:textColor="@color/colorTextSecondary"
                        android:textSize="12sp" />

                    <ImageView
                        android:id="@+id/ivArrow"
                        android:layout_width="16dp"
                        android:layout_height="16dp"
                        android:layout_marginStart="2dp"
                        android:src="@drawable/ic_arrow_down" />

                </LinearLayout>

            </androidx.constraintlayout.widget.ConstraintLayout>

            <LinearLayout
                android:id="@+id/layoutFeeDetail"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_fee_detail"
                android:orientation="vertical"
                android:padding="14dp"
                android:visibility="gone"
                tools:visibility="visible">

                <include android:id="@+id/feeSubtotal" layout="@layout/item_fee" />
                <include android:id="@+id/feeDiscount" layout="@layout/item_fee" />
                <include android:id="@+id/feeDelivery" layout="@layout/item_fee" />
                <include android:id="@+id/feePackage" layout="@layout/item_fee" />

                <include
                    android:id="@+id/feeTip"
                    layout="@layout/item_fee"
                    android:visibility="gone" />

            </LinearLayout>

        </LinearLayout>

    </LinearLayout>
</ScrollView>
```

---

### `MapTraceView.kt`
```kotlin
package com.example.tracking

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class MapTraceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 14f
        alpha = 150
        style = Paint.Style.STROKE
    }
    private val pathBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.colorMapPathBg)
        strokeWidth = 12f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val pathPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.colorPrimary)
        strokeWidth = 6f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 26f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val riderFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.colorPrimary)
        style = Paint.Style.FILL
    }
    private val riderBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val routePath = Path()
    private var pathMeasure: PathMeasure? = null
    private var progress = 0.55f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bgPaint.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            ContextCompat.getColor(context, R.color.colorMapBgStart),
            ContextCompat.getColor(context, R.color.colorMapBgEnd),
            Shader.TileMode.CLAMP
        )

        val startX = w * 0.18f
        val startY = h * 0.78f
        val endX = w * 0.82f
        val endY = h * 0.28f

        routePath.reset()
        routePath.moveTo(startX, startY)
        routePath.cubicTo(w * 0.35f, h * 0.88f, w * 0.60f, h * 0.14f, endX, endY)
        pathMeasure = PathMeasure(routePath, false)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // 模拟街道网格
        canvas.save()
        canvas.rotate(-15f, w / 2f, h / 2f)
        for (i in -2..6) {
            val y = h * (i / 5f)
            canvas.drawLine(-120f, y, w + 120f, y, roadPaint)
        }
        for (i in -1..4) {
            val x = w * (i / 3f)
            canvas.drawLine(x, -120f, x, h + 120f, roadPaint)
        }
        canvas.restore()

        // 路径底 + 已走高亮
        canvas.drawPath(routePath, pathBgPaint)
        pathMeasure?.let { pm ->
            val walked = Path()
            if (pm.getSegment(0f, pm.length * progress, walked, true)) {
                canvas.drawPath(walked, pathPaint)
            }
        }

        val startX = w * 0.18f
        val startY = h * 0.78f
        val endX = w * 0.82f
        val endY = h * 0.28f

        drawMarker(canvas, startX, startY, "商", ContextCompat.getColor(context, R.color.colorTextPrimary))
        drawMarker(canvas, endX, endY, "我", ContextCompat.getColor(context, R.color.colorSuccess))

        // 骑手实时位置
        pathMeasure?.let { pm ->
            val pos = FloatArray(2)
            pm.getPosTan(pm.length * progress, pos, null)
            canvas.drawCircle(pos[0], pos[1], 17f, riderBorder)
            canvas.drawCircle(pos[0], pos[1], 12f, riderFill)
            canvas.drawCircle(pos[0] + 4f, pos[1] - 4f, 3f, riderBorder)
        }
    }

    private fun drawMarker(canvas: Canvas, x: Float, y: Float, label: String, color: Int) {
        markerPaint.color = color
        markerPaint.style = Paint.Style.FILL
        canvas.drawCircle(x, y, 18f, markerPaint)

        markerPaint.color = Color.WHITE
        markerPaint.style = Paint.Style.STROKE
        markerPaint.strokeWidth = 3f
        canvas.drawCircle(x, y, 18f, markerPaint)

        val fm = textPaint.fontMetrics
        canvas.drawText(label, x, y - (fm.ascent + fm.descent) / 2f, textPaint)

        markerPaint.color = color
        markerPaint.style = Paint.Style.FILL
        val tri = Path().apply {
            moveTo(x - 6f, y + 14f)
            lineTo(x + 6f, y + 14f)
            lineTo(x, y + 24f)
            close()
        }
        canvas.drawPath(tri, markerPaint)
    }

    fun setRiderProgress(p: Float) {
        progress = p.coerceIn(0f, 1f)
        invalidate()
    }
}
```

### `MainActivity.kt`
```kotlin
package com.example.tracking

import android.graphics.Typeface
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.tracking.databinding.ActivityMainBinding
import com.example.tracking.databinding.ItemFeeBinding
import com.google.android.material.snackbar.Snackbar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var countDownTimer: CountDownTimer

    private var baseTotal = 48.50
    private var hasTipped = false
    private var isExpanded = false

    data class Food(val name: String, val spec: String, val count: Int, val price: Double)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMockData()
        setupInteractions()
        startTracking()
    }

    private fun setupMockData() {
        val foods = listOf(
            Food("香辣鸡腿堡", "微辣 · 单点", 1, 18.00),
            Food("盐酥鸡米花", "大份 · 附番茄酱", 1, 12.00),
            Food("冰镇柠檬茶", "少冰 · 七分糖", 2, 7.50),
            Food("现炸粗薯条", "原味 · 附番茄酱", 1, 8.00)
        )

        // <include> 带 id 时 ViewBinding 直接生成子 Binding 类型
        val binds = listOf(binding.food1, binding.food2, binding.food3, binding.food4)
        foods.forEachIndexed { index, food ->
            binds[index].apply {
                tvName.text = food.name
                tvSpec.text = food.spec
                tvCount.text = "x${food.count}"
                tvPrice.text = "¥${String.format(Locale.CHINA, "%.2f", food.price * food.count)}"
            }
        }

        binding.feeSubtotal.setFee("餐品小计", "¥45.50")
        binding.feeDiscount.setFee("满减优惠", "-¥10.00")
        binding.feeDelivery.setFee("配送费", "¥3.00")
        binding.feePackage.setFee("包装费", "¥2.00")
        binding.tvTotalAmount.text = "¥${String.format(Locale.CHINA, "%.2f", baseTotal)}"
    }

    private fun ItemFeeBinding.setFee(label: String, amount: String) {
        tvFeeLabel.text = label
        tvFeeAmount.text = amount
    }

    private fun setupInteractions() {
        binding.btnToggleDetail.setOnClickListener {
            isExpanded = !isExpanded
            binding.layoutFeeDetail.visibility = if (isExpanded) View.VISIBLE else View.GONE
            binding.ivArrow.animate()
                .rotation(if (isExpanded) 180f else 0f)
                .setDuration(250L)
                .start()
        }

        binding.btnContact.setOnClickListener {
            Snackbar.make(binding.root, "正在呼叫 李师傅 · 138****6621", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnTip.setOnClickListener {
            if (hasTipped) {
                Snackbar.make(binding.root, "已打赏过啦，感谢您的认可 ❤️", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            hasTipped = true

            // 数值联动：实付 +5，明细新增行并自动展开
            baseTotal += 5.00
            binding.tvTotalAmount.text = "¥${String.format(Locale.CHINA, "%.2f", baseTotal)}"

            binding.feeTip.setFee("骑手打赏", "+¥5.00")
            binding.feeTip.tvFeeAmount.setTextColor(
                ContextCompat.getColor(this, R.color.colorPrimary)
            )
            binding.feeTip.root.visibility = View.VISIBLE

            if (!isExpanded) binding.btnToggleDetail.performClick()
            Snackbar.make(binding.root, "打赏成功！已计入实付金额", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun startTracking() {
        val totalMillis = 8 * 60 * 1000L + 24 * 1000L

        countDownTimer = object : CountDownTimer(totalMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSec = millisUntilFinished / 1000
                val timeStr = String.format(Locale.CHINA, "%02d:%02d", totalSec / 60, totalSec % 60)
                val fullText = "距送达还剩  $timeStr"

                val spannable = SpannableString(fullText)
                val start = fullText.indexOf(timeStr)
                val end = start + timeStr.length
                spannable.setSpan(StyleSpan(Typeface.BOLD), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                spannable.setSpan(
                    ForegroundColorSpan(ContextCompat.getColor(this@MainActivity, R.color.colorPrimary)),
                    start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                spannable.setSpan(RelativeSizeSpan(1.25f), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                binding.tvCountdown.text = spannable

                // 骑手沿贝塞尔曲线从 55% 平滑移动至 85%
                val elapsed = 1f - (millisUntilFinished.toFloat() / totalMillis.toFloat())
                binding.mapView.setRiderProgress(0.55f + elapsed * 0.30f)
            }

            override fun onFinish() {
                binding.tvCountdown.text = "骑手已送达，请及时取餐 🎉"
                binding.tvStatusTitle.text = "订单已送达"
                binding.mapView.setRiderProgress(1f)
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::countDownTimer.isInitialized) countDownTimer.cancel()
    }
}
```