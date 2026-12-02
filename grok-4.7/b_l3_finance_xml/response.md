设计思路：采用现代金融仪表盘风格，使用深蓝主调配色辅以绿色/红色涨跌语义，体现专业信任与增长感。总资产卡片作为页面核心，使用ConstraintLayout布局大字体资产金额、眼睛图标切换明文/星号遮挡，并带语义颜色标识昨日收益与累计收益率。数据可视化区包含时间Tab切换和对应的折线图（通过自定义Canvas绘制带渐变填充），以及资产分布环形比例图（通过自定义PieChart绘制圆环扇区）。快捷入口栏为横向排列的4个操作按钮，持仓产品列表使用RecyclerView展示，支持按收益/金额排序切换。整体布局合理使用ConstraintLayout，圆角规范、间距留白协调，自定义Drawable提升视觉质感，无外部依赖库。

res/values/colors.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="primary_color">#007AFF</color>
    <color name="accent_color">#34C759</color>
    <color name="negative_color">#FF3B30</color>
    <color name="text_primary">#1C1C1E</color>
    <color name="text_secondary">#555555</color>
    <color name="card_background">#FFFFFF</color>
    <color name="background_color">#F5F5F5</color>
    <color name="mask_color">#D1D1D1</color>
</resources>
```

res/drawable/ic_eye.xml
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#666666"
        android:pathData="M12,9C10.34,9 9,10.34 9,12C9,13.66 10.34,15 12,15C13.66,15 15,13.66 15,12C15,10.34 13.66,9 12,9M12,7C14.76,7 17.19,8.55 18.91,11.5C17.67,14.45 15.64,16 12,16C8.36,16 6.32,14.45 5.09,11.5C6.81,8.55 9.24,7 12,7M12,4C7,4 2.73,7.11 1,11.5C2.73,15.89 7,19 12,19C17,19 21.27,15.89 23,11.5C21.27,7.11 17,4 12,4Z" />
</vector>
```

res/drawable/button_bg.xml
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#007AFF" />
    <cornerradius android:radius="12dp" />
</shape>
```

res/drawable/rounded_card.xml
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFFFFF" />
    <cornerradius android:radius="16dp" />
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
    android:background="@color/background_color"
    tools:context=".MainActivity">

    <!-- Total Assets Card -->
    <androidx.cardview.widget.CardView
        android:id="@+id/total_assets_card"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:cardBackgroundColor="@color/card_background"
        app:cardCornerRadius="16dp"
        app:cardElevation="4dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_margin="16dp">
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">
            <TextView
                android:id="@+id/total_assets_text"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="¥1,234,567"
                android:textSize="32sp"
                android:textColor="@color/text_primary" />
            <Button
                android:id="@+id/eye_button"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:background="@drawable/ic_eye"
                android:layout_marginTop="8dp" />
            <TextView
                android:id="@+id/yesterday_yield"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="昨日收益: +¥123 (+1.23%)"
                android:textSize="16sp"
                android:textColor="@color/accent_color"
                android:layout_marginTop="8dp" />
            <TextView
                android:id="@+id/cumulative_yield"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="累计收益率: 5.67%"
                android:textSize="16sp"
                android:textColor="@color/text_secondary"
                android:layout_marginTop="8dp" />
        </LinearLayout>
    </androidx.cardview.widget.CardView>

    <!-- Data Visualization -->
    <com.google.android.material.tabs.TabLayout
        android:id="@+id/tabs"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:layout_constraintTop_toBottomOf="@id/total_assets_card"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_margin="16dp" />

    <com.example.dashboard.LineChartView
        android:id="@+id/line_chart"
        android:layout_width="0dp"
        android:layout_height="200dp"
        app:layout_constraintTop_toBottomOf="@id/tabs"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_margin="16dp" />

    <com.example.dashboard.PieChartView
        android:id="@+id/pie_chart"
        android:layout_width="0dp"
        android:layout_height="200dp"
        app:layout_constraintTop_toBottomOf="@id/line_chart"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_margin="16dp" />

    <!-- Quick Actions -->
    <LinearLayout
        android:id="@+id/quick_actions"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        app:layout_constraintTop_toBottomOf="@id/pie_chart"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_margin="16dp">
        <Button
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:background="@drawable/button_bg"
            android:text="转入"
            android:textColor="#FFFFFF" />
        <Button
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:background="@drawable/button_bg"
            android:text="转出"
            android:textColor="#FFFFFF" />
        <Button
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:background="@drawable/button_bg"
            android:text="定投计划"
            android:textColor="#FFFFFF" />
        <Button
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:background="@drawable/button_bg"
            android:text="收益账<|eos|>