**设计思路**
整体采用「浅雾蓝底 + 纯白浮层卡片 + 深蓝渐变主卡」的极简金融视觉语言，以 16/20dp 统一圆角与 12dp 节奏留白构建清晰层级，涨跌严格遵循国内「红涨绿跌」语义。核心资产卡使用 315° 蓝紫渐变与半透明分隔线营造质感，数据区摒弃第三方库，纯 Canvas 绘制水平控制点贝塞尔平滑折线（带纵向渐变填充）与圆头留隙环形图，兼顾性能与精致度。交互上以 ViewBinding 驱动单一状态源，眼睛图标会联动脱敏「总资产 / 收益 / 列表金额」而保留配置比例，Tab 与排序切换则实时触发重绘与列表重排，做到状态收敛、数值一致。

---

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_page">#F4F6F9</color>
    <color name="card_white">#FFFFFF</color>
    <color name="text_primary">#1A2233</color>
    <color name="text_secondary">#8A94A6</color>
    <color name="text_on_dark">#FFFFFF</color>
    <color name="text_on_dark_hint">#B8C6E8</color>
    <color name="brand_blue">#3D6DF2</color>
    <color name="brand_blue_soft">#E8EFFF</color>
    <color name="gradient_start">#1E3A8A</color>
    <color name="gradient_end">#3B82F6</color>
    <color name="rise_red">#F43F5E</color>
    <color name="fall_green">#10B981</color>
    <color name="divider">#EEF1F5</color>
    <color name="divider_on_dark">#33FFFFFF</color>
    <color name="tag_bg">#F1F5F9</color>
    <color name="grid_line">#F0F3F8</color>
    <color name="donut_cash">#3B82F6</color>
    <color name="donut_fixed">#8B5CF6</color>
    <color name="donut_equity">#F59E0B</color>
</resources>
```

---

### `res/drawable/bg_gradient_asset.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:startColor="@color/gradient_start"
        android:endColor="@color/gradient_end"
        android:type="linear" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/card_white" />
    <corners android:radius="16dp" />
</shape>
```

---

### `res/drawable/bg_tab_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_blue_soft" />
    <corners android:radius="14dp" />
</shape>
```

---

### `res/drawable/bg_tab_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@android:color/transparent" />
    <corners android:radius="14dp" />
</shape>
```

---

### `res/drawable/bg_risk_tag.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/tag_bg" />
    <corners android:radius="4dp" />
</shape>
```

---

### `res/drawable/bg_legend_dot.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/brand_blue" />
    <size android:width="8dp" android:height="8dp" />
</shape>
```

---

### `res/drawable/ic_eye_open.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#B8C6E8"
        android:pathData="M12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5C21.27,7.61 17,4.5 12,4.5zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zM12,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z" />
</vector>
```

---

### `res/drawable/ic_eye_off.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#B8C6E8"
        android:pathData="M12,7c2.76,0 5,2.24 5,5 0,0.65 -0.13,1.26 -0.36,1.83l2.92,2.92c1.51,-1.26 2.7,-2.89 3.43,-4.75 -1.73,-4.39 -6,-7.5 -11,-7.5 -1.4,0 -2.74,0.25 -3.98,0.7l2.16,2.16C10.74,7.13 11.35,7 12,7zM2,4.27l2.28,2.28 0.46,0.46C3.08,8.3 1.78,10.02 1,12c1.73,4.39 6,7.5 11,7.5 1.55,0 3.03,-0.3 4.38,-0.84l0.42,0.42L19.73,22 21,20.73 3.27,3 2,4.27zM7.53,9.8l1.55,1.55c-0.05,0.21 -0.08,0.43 -0.08,0.65 0,1.66 1.34,3 3,3 0.22,0 0.44,-0.03 0.65,-0.08l1.55,1.55c-0.67,0.33 -1.41,0.53 -2.2,0.53 -2.76,0 -5,-2.24 -5,-5 0,-0.79 0.2,-1.53 0.53,-2.2zM11.84,9.02l3.15,3.15 0.02,-0.16c0,-1.66 -1.34,-3 -3,-3l-0.17,0.01z" />
</vector>
```

---

### `res/drawable/ic_action_in.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#3D6DF2"
        android:pathData="M12,2L12,14M12,14L7,9M12,14L17,9M4,17L4,20A1,1 0,0 0,5 21L19,21A1,1 0,0 0,20 20L20,17"
        android:strokeWidth="2"
        android:strokeColor="#3D6DF2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/drawable/ic_action_out.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#3D6DF2"
        android:pathData="M12,16L12,4M12,4L7,9M12,4L17,9M4,17L4,20A1,1 0,0 0,5 21L19,21A1,1 0,0 0,20 20L20,17"
        android:strokeWidth="2"
        android:strokeColor="#3D6DF2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/drawable/ic_action_plan.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#3D6DF2"
        android:pathData="M5,4L19,4A1,1 0,0 1,20 5L20,20A1,1 0,0 1,19 21L5,21A1,1 0,0 1,4 20L4,5A1,1 0,0 1,5 4zM8,2L8,6M16,2L16,6M4,9L20,9M9,14L11,16L15,12"
        android:strokeWidth="1.8"
        android:strokeColor="#3D6DF2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/drawable/ic_action_bill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#3D6DF2"
        android:pathData="M6,2L18,2A1,1 0,0 1,19 3L19,21L15,18.5L12,21L9,18.5L5,21L5,3A1,1 0,0 1,6 2zM8,7L16,7M8,11L16,11M8,15L13,15"
        android:strokeWidth="1.8"
        android:strokeColor="#3D6DF2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    android:fillViewport="true"
    android:overScrollMode="never">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingLeft="16dp"
        android:paddingRight="16dp"
        android:paddingTop="24dp"
        android:paddingBottom="32dp">

        <!-- 页面标题 -->
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="资产总览"
            android:textColor="@color/text_primary"
            android:textSize="20sp"
            android:textStyle="bold" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:layout_marginBottom="16dp"
            android:text="数据更新于 今日 09:30"
            android:textColor="@color/text_secondary"
            android:textSize="12sp" />

        <!-- 1. 总资产核心卡片 -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_gradient_asset"
            android:elevation="6dp"
            android:padding="20dp">

            <TextView
                android:id="@+id/tvAssetLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="总资产 (元)"
                android:textColor="@color/text_on_dark_hint"
                android:textSize="13sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageView
                android:id="@+id/ivEye"
                android:layout_width="28dp"
                android:layout_height="28dp"
                android:layout_marginStart="6dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="切换金额显示"
                android:padding="4dp"
                android:src="@drawable/ic_eye_open"
                app:layout_constraintBottom_toBottomOf="@id/tvAssetLabel"
                app:layout_constraintStart_toEndOf="@id/tvAssetLabel"
                app:layout_constraintTop_toTopOf="@id/tvAssetLabel" />

            <TextView
                android:id="@+id/tvTotalAsset"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:fontFamily="sans-serif-medium"
                android:textColor="@color/text_on_dark"
                android:textSize="32sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvAssetLabel"
                tools:text="1,286,450.88" />

            <View
                android:id="@+id/vDarkDivider"
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_marginTop="20dp"
                android:background="@color/divider_on_dark"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvTotalAsset" />

            <TextView
                android:id="@+id/tvYesterdayLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:text="昨日收益 (元)"
                android:textColor="@color/text_on_dark_hint"
                android:textSize="12sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/vDarkDivider" />

            <TextView
                android:id="@+id/tvYesterdayProfit"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvYesterdayLabel"
                tools:text="+1,280.50"
                tools:textColor="@color/rise_red" />

            <TextView
                android:id="@+id/tv