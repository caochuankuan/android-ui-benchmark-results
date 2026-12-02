### 设计思路

本页面采用**“北欧浅灰微暖”**的现代智能家居极简美学，以 `#F5F6F8` 浅灰底色搭配高对比度的深炭灰（`#1E2430`）顶部环境概览卡，构建清晰的视觉主次层级。设备控制区采用双列圆角卡片网格，通过**琥珀黄（照明）、晴空蓝（空调）、靛蓝（窗帘）、翡翠绿（空净）**四组语义色区分设备功能，并在开关状态切换时联动卡片边框、图标底色与控件可交互性。横向场景栏与底部全局总控栏形成“预设联动 + 应急总控”的高效操作闭环，所有交互均通过 `ViewBinding` 在 `MainActivity.kt` 中实现实时状态同步与数据驱动渲染。

---

### 1. `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 基础页面与表面色 -->
    <color name="bg_page">#F5F6F8</color>
    <color name="bg_card_active">#FFFFFF</color>
    <color name="bg_card_inactive">#F9FAFC</color>
    <color name="border_card_active">#E2E8F0</color>
    <color name="border_card_inactive">#EDF1F7</color>

    <!-- 顶部深色英雄卡片 -->
    <color name="hero_gradient_start">#1E2430</color>
    <color name="hero_gradient_end">#2D3648</color>
    <color name="hero_pill_bg">#26FFFFFF</color>
    <color name="hero_divider">#1FFFFFFF</color>

    <!-- 文字层级 -->
    <color name="text_primary">#1A1D26</color>
    <color name="text_secondary">#6B7280</color>
    <color name="text_muted">#9CA3AF</color>
    <color name="text_on_dark">#FFFFFF</color>
    <color name="text_on_dark_sub">#B8C1D1</color>

    <!-- 语义功能色（照明 / 空调 / 窗帘 / 空净） -->
    <color name="accent_amber">#F59E0B</color>
    <color name="accent_amber_soft">#FEF3C7</color>

    <color name="accent_blue">#0EA5E9</color>
    <color name="accent_blue_soft">#E0F2FE</color>

    <color name="accent_indigo">#6366F1</color>
    <color name="accent_indigo_soft">#E0E7FF</color>

    <color name="accent_emerald">#10B981</color>
    <color name="accent_emerald_soft">#D1FAE5</color>

    <!-- 控件通用色 -->
    <color name="control_bg_muted">#F1F5F9</color>
    <color name="scene_selected_bg">#1E2430</color>
    <color name="scene_unselected_border">#E5E7EB</color>
    <color name="danger_soft">#FEE2E2</color>
    <color name="danger_text">#EF4444</color>
</resources>
```

---

### 2. `res/drawable/*.xml`

#### `res/drawable/bg_hero_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="135"
        android:endColor="@color/hero_gradient_end"
        android:startColor="@color/hero_gradient_start" />
    <corners android:radius="24dp" />
</shape>
```

#### `res/drawable/bg_hero_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/hero_pill_bg" />
    <corners android:radius="50dp" />
</shape>
```

#### `res/drawable/bg_device_card_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card_active" />
    <stroke
        android:width="1dp"
        android:color="@color/border_card_active" />
    <corners android:radius="20dp" />
</shape>
```

#### `res/drawable/bg_device_card_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card_inactive" />
    <stroke
        android:width="1dp"
        android:color="@color/border_card_inactive" />
    <corners android:radius="20dp" />
</shape>
```

#### `res/drawable/bg_scene_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/scene_selected_bg" />
    <corners android:radius="16dp" />
</shape>
```

#### `res/drawable/bg_scene_unselected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card_active" />
    <stroke
        android:width="1dp"
        android:color="@color/scene_unselected_border" />
    <corners android:radius="16dp" />
</shape>
```

#### `res/drawable/bg_icon_circle_amber.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/accent_amber_soft" />
</shape>
```

#### `res/drawable/bg_icon_circle_blue.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/accent_blue_soft" />
</shape>
```

#### `res/drawable/bg_icon_circle_indigo.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/accent_indigo_soft" />
</shape>
```

#### `res/drawable/bg_icon_circle_emerald.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/accent_emerald_soft" />
</shape>
```

#### `res/drawable/bg_icon_circle_muted.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/control_bg_muted" />
</shape>
```

#### `res/drawable/bg_circle_btn.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/control_bg_muted" />
</shape>
```

#### `res/drawable/bg_pill_button_active.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/scene_selected_bg" />
    <corners android:radius="10dp" />
</shape>
```

#### `res/drawable/bg_pill_button_inactive.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/control_bg_muted" />
    <corners android:radius="10dp" />
</shape>
```

#### `res/drawable/bg_bottom_bar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/border_card_active" />
            <corners
                android:topLeftRadius="24dp"
                android:topRightRadius="24dp" />
        </shape>
    </item>
    <item android:top="1dp">
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_card_active" />
            <corners
                android:topLeftRadius="24dp"
                android:topRightRadius="24dp" />
        </shape>
    </item>
</layer-list>
```

#### `res/drawable/bg_master_btn_off.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/scene_selected_bg" />
    <corners android:radius="14dp" />
</shape>
```

#### `res/drawable/bg_master_btn_on.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/accent_emerald" />
    <corners android:radius="14dp" />
</shape>
```

#### `res/drawable/seekbar_brightness.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <solid android:color="@color/control_bg_muted" />
            <corners android:radius="6dp" />
            <size android:height="8dp" />
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <solid android:color="@color/accent_amber" />
                <corners android:radius="6dp" />
                <size android:height="8dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

#### `res/drawable/seekbar_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_card_active" />
    <stroke
        android:width="2dp"
        android:color="@color/accent_amber" />
    <size
        android:width="18dp"
        android:height="18dp" />
</shape>
```

#### 矢量图标 Drawables

##### `res/drawable/ic_humidity.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#60A5FA"
        android:pathData="M12,2.69l5.66,5.66a8,8 0,1 1,-11.31 0z" />
</vector>
```

##### `res/drawable/ic_air_quality.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#34D399"
        android:pathData="M17,8C8,10 5.9,16.17 3.82,21.34L5.71,22l1,-2.3A4.49,4.49 0,0 0,8 20C19,20 22,3 22,3c-1,2 -8,2.25 -13,3.25S2,11.5 2,13.5s1.75,3.75 1.75,3.75C7,8 17,8 17,8z" />
</vector>
```

##### `res/drawable/ic_devices.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FBBF24"
        android:pathData="M4,6h16v10H4V6zm16,-2H4c-1.1,0 -2,0.9 -2,2v10c0,1.1 0.9,2 2,2h6v2H8v2h8v-2h-2v-2h6c1.1,0 2,-0.9 2,-2V6c0,-1.1 -0.9,-2 -2,-2z" />
</vector>
```

##### `res/drawable/ic_light.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9v1zm3,-19C8.14,2 5,5.14 5,9c0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74 0,-3.86 -3.14,-7 -7,-7z" />
</vector>
```

##### `res/drawable/ic_ac.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M22,11h-4.17l3.24,-3.24 -1.41,-1.42L15,11h-2V9l4.66,-4.66 -1.42,-1.41L13,6.17V2h-2v4.17L7.76,2.93 6.34,4.34 11,9v2H9L4.34,6.34 2.93,7.76 6.17,11H2v2h4.17l-3.24,3.24 1.41,1.42L9,13h2v2l-4.66,4.66 1.42,1.41L11,17.83V22h2v-4.17l3.24,3.24 1.42,-1.41L13,15v-2h2l4.66,4.66 1.41,-1.42L17.83,13H22z" />
</vector>
```

##### `res/drawable/ic_curtain.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M20,19V3H4v16H2v2h20v-2h-2zM11,5v14H6V5h5zm2,0h5v14h-5V5z" />
</vector>
```

##### `res/drawable/ic_purifier.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M14.5,17c0,1.65 -1.35,3 -3,3s-3,-1.35 -3,-3h2c0,0.55 0.45,1 1,1s1,-0.45 1,-1 -0.45,-1 -1,-1H2v-2h9.5c1.65,0 3,1.35 3,3zM19,6.5C19,4.57 17.43,3 15.5,3S12,4.57 12,6.5h2c0,-0.83 0.67,-1.5 1.5,-1.5s1.5,0.67 1.5,1.5S16.33,8 15.5,8H2v2h13.5c1.93,0 3.5,-1.57 3.5,-3.5zm-0.5,4.5H2v2h16.5c0.83,0 1.5,0.67 1.5,1.5s-0.67,1.5 -1.5,1.5v2c1.93,0 3.5,-1.57 3.5,-3.5S20.43,11 18.5,11z" />
</vector>
```

##### `res/drawable/ic_scene_home.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z" />
</vector>
```

##### `res/drawable/ic_scene_movie.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M18,4l2,4h-3l-2,-4h-2l2,4h-3l-2,-4H8l2,4H7L5,4H4c-1.1,0 -1.99,0.9 -1.99,2L2,18c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V4h-4z" />
</vector>
```

##### `res/drawable/ic_scene_guest.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M20,3H4v10c0,2.21 1.79,4 4,4h6c2.21,0 4,-1.79 4,-4v-3h2c1.11,0 2,-0.89 2,-2V5c0,-1.11 -0.89,-2 -2,-2zm0,5h-2V5h2v3zM4,19h16v2H4z" />
</vector>
```

##### `res/drawable/ic_scene_sleep.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M12.34,2.02C6.59,1.82 2,6.42 2,12c0,5.52 4.48,10 10,10 3.71,0 6.93,-2.02 8.66,-5.02 -7.51,-0.25 -12.09,-8.43 -8.32,-14.96z" />
</vector>
```

##### `res/drawable/ic_power.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M13,3h-2v10h2V3zm4.83,2.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z" />
</vector>
```

##### `res/drawable/ic_minus.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1A1D26"
        android:pathData="M19,13H5v-2h14v2z" />
</vector>
```

##### `res/drawable/ic_plus.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#1A1D26"
        android:pathData="M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z" />
</vector>
```

---

### 3. `res/layout/item_scene_mode.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/layout_scene_root"
    android:layout_width="wrap_content"
    android:layout_height="44dp"
    android:layout_marginEnd="10dp"
    android:background="@drawable/bg_scene_unselected"
    android:gravity="center_vertical"
    android:orientation="horizontal"
    android:paddingHorizontal="16dp">

    <ImageView
        android:id="@+id/iv_scene_icon"
        android:layout_width="18dp"
        android:layout_height="18dp"
        android:contentDescription="@null"
        tools:src="@drawable/ic_scene_home"
        tools:tint="@color/text_primary" />

    <TextView
        android:id="@+id/tv_scene_name"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="8dp"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        tools:text="回家" />

</LinearLayout>
```

---

### 4. `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page"
    tools:context=".MainActivity">

    <!-- 顶部标题栏 -->
    <LinearLayout
        android:id="@+id/layout_header"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingHorizontal="20dp"
        android:paddingTop="18dp"
        android:paddingBottom="10dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <TextView
            android:id="@+id/tv_room_title"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="客厅控制中心"
            android:textColor="@color/text_primary"
            android:textSize="24sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/tv_room_subtitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:text="Living Room · 全屋智能中枢已连接"
            android:textColor="@color/text_secondary"
            android:textSize="13sp" />
    </LinearLayout>

    <!-- 主内容滚动区 -->
    <androidx.core.widget.NestedScrollView
        android:id="@+id/scroll_content"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:overScrollMode="never"
        android:paddingBottom="20dp"
        app:layout_constraintBottom_toTopOf="@id/layout_bottom_bar"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/layout_header">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingHorizontal="20dp">

            <!-- 1. 顶部环境概览英雄卡片 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_env_overview"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:background="@drawable/bg_hero_card"
                android:elevation="6dp"
                android:padding="20dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <TextView
                    android:id="@+id/tv_env_label"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="客厅实时环境"
                    android:textColor="@color/text_on_dark_sub"
                    android:textSize="13sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/tv_env_temp"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:textColor="@color/text_on_dark"
                    android:textSize="40sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_env_label"
                    tools:text="24°C" />

                <TextView
                    android:id="@+id/tv_online_badge"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_hero_pill"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="6dp"
                    android:textColor="@color/text_on_dark"
                    android:textSize="12sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    tools:text="4 台设备在线" />

                <View
                    android:id="@+id/divider_hero"
                    android:layout_width="0dp"
                    android:layout_height="1dp"
                    android:layout_marginTop="16dp"
                    android:background="@color/hero_divider"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_env_temp" />

                <!-- 三栏环境指标 -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:baselineAligned="false"
                    android:orientation="horizontal"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/divider_hero">

                    <!-- 相对湿度 -->
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="18dp"
                            android:layout_height="18dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_humidity" />

                        <LinearLayout
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:orientation="vertical">

                            <TextView
                                android:id="@+id/tv_env_humidity"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="@color/text_on_dark"
                                android:textSize="14sp"
                                android:textStyle="bold"
                                tools:text="52%" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="相对湿度"
                                android:textColor="@color/text_on_dark_sub"
                                android:textSize="11sp" />
                        </LinearLayout>
                    </LinearLayout>

                    <!-- 空气质量 -->
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1.15"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="18dp"
                            android:layout_height="18dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_air_quality" />

                        <LinearLayout
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:orientation="vertical">

                            <TextView
                                android:id="@+id/tv_env_pm25"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="@color/text_on_dark"
                                android:textSize="14sp"
                                android:textStyle="bold"
                                tools:text="PM2.5 优" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="空气质量"
                                android:textColor="@color/text_on_dark_sub"
                                android:textSize="11sp" />
                        </LinearLayout>
                    </LinearLayout>

                    <!-- 运行设备数 -->
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="0.95"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <ImageView
                            android:layout_width="18dp"
                            android:layout_height="18dp"
                            android:contentDescription="@null"
                            android:src="@drawable/ic_devices" />

                        <LinearLayout
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="8dp"
                            android:orientation="vertical">

                            <TextView
                                android:id="@+id/tv_env_active_count"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:textColor="@color/text_on_dark"
                                android:textSize="14sp"
                                android:textStyle="bold"
                                tools:text="3/4 开启" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="设备运行"
                                android:textColor="@color/text_on_dark_sub"
                                android:textSize="11sp" />
                        </LinearLayout>
                    </LinearLayout>
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 2. 快捷场景模式横向切换栏 -->
            <TextView
                android:id="@+id/tv_scene_section_title"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="22dp"
                android:text="快捷场景"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/card_env_overview" />

            <TextView
                android:id="@+id/tv_scene_hint"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="点击一键联动设备"
                android:textColor="@color/text_muted"
                android:textSize="12sp"
                app:layout_constraintBaseline_toBaselineOf="@id/tv_scene_section_title"
                app:layout_constraintEnd_toEndOf="parent" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rv_scenes"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:clipToPadding="false"
                android:orientation="horizontal"
                android:overScrollMode="never"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tv_scene_section_title"
                tools:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                tools:listitem="@layout/item_scene_mode" />

            <!-- 3. 核心设备控制双列网格 -->
            <TextView
                android:id="@+id/tv_devices_section_title"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="22dp"
                android:text="核心设备"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rv_scenes" />

            <!-- 卡片 1：主灯 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_light"
                android:layout_width="0dp"
                android:layout_height="0dp"
                android:layout_marginTop="12dp"
                android:layout_marginEnd="6dp"
                android:background="@drawable/bg_device_card_active"
                android:elevation="2dp"
                android:minHeight="178dp"
                android:padding="16dp"
                app:layout_constraintBottom_toBottomOf="@id/card_ac"
                app:layout_constraintEnd_toStartOf="@id/card_ac"
                app:layout_constraintHorizontal_weight="1"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tv_devices_section_title">

                <ImageView
                    android:id="@+id/iv_light_icon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_circle_amber"
                    android:contentDescription="客厅主灯"
                    android:padding="9dp"
                    android:src="@drawable/ic_light"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/accent_amber" />

                <androidx.appcompat.widget.SwitchCompat
                    android:id="@+id/switch_light"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    app:layout_constraintBottom_toBottomOf="@id/iv_light_icon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/iv_light_icon"
                    tools:checked="true" />

                <TextView
                    android:id="@+id/tv_light_title"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="客厅主灯"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/iv_light_icon" />

                <TextView
                    android:id="@+id/tv_light_status"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_light_title"
                    tools:text="已开启 · 暖白光" />

                <TextView
                    android:id="@+id/tv_light_brightness_label"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:text="亮度"
                    android:textColor="@color/text_muted"
                    android:textSize="11sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_light_status" />

                <TextView
                    android:id="@+id/tv_light_brightness_val"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:textColor="@color/text_primary"
                    android:textSize="12sp"
                    android:textStyle="bold"
                    app:layout_constraintBaseline_toBaselineOf="@id/tv_light_brightness_label"
                    app:layout_constraintEnd_toEndOf="parent"
                    tools:text="80%" />

                <SeekBar
                    android:id="@+id/seek_light_brightness"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="6dp"
                    android:max="100"
                    android:paddingStart="0dp"
                    android:paddingEnd="0dp"
                    android:progressDrawable="@drawable/seekbar_brightness"
                    android:splitTrack="false"
                    android:thumb="@drawable/seekbar_thumb"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_light_brightness_label"
                    tools:progress="80" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 卡片 2：空调 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_ac"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="6dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_device_card_active"
                android:elevation="2dp"
                android:minHeight="178dp"
                android:padding="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintHorizontal_weight="1"
                app:layout_constraintStart_toEndOf="@id/card_light"
                app:layout_constraintTop_toBottomOf="@id/tv_devices_section_title">

                <ImageView
                    android:id="@+id/iv_ac_icon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_circle_blue"
                    android:contentDescription="客厅空调"
                    android:padding="9dp"
                    android:src="@drawable/ic_ac"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/accent_blue" />

                <androidx.appcompat.widget.SwitchCompat
                    android:id="@+id/switch_ac"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    app:layout_constraintBottom_toBottomOf="@id/iv_ac_icon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/iv_ac_icon"
                    tools:checked="true" />

                <TextView
                    android:id="@+id/tv_ac_title"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="中央空调"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/iv_ac_icon" />

                <TextView
                    android:id="@+id/tv_ac_status"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_ac_title"
                    tools:text="制冷模式 · 运行中" />

                <LinearLayout
                    android:id="@+id/layout_ac_controls"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="18dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_ac_status">

                    <ImageButton
                        android:id="@+id/btn_ac_minus"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:background="@drawable/bg_circle_btn"
                        android:contentDescription="降低温度"
                        android:src="@drawable/ic_minus" />

                    <TextView
                        android:id="@+id/tv_ac_temp"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:textColor="@color/text_primary"
                        android:textSize="20sp"
                        android:textStyle="bold"
                        tools:text="24°C" />

                    <ImageButton
                        android:id="@+id/btn_ac_plus"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:background="@drawable/bg_circle_btn"
                        android:contentDescription="升高温度"
                        android:src="@drawable/ic_plus" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 卡片 3：电动窗帘 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_curtain"
                android:layout_width="0dp"
                android:layout_height="0dp"
                android:layout_marginTop="12dp"
                android:layout_marginEnd="6dp"
                android:background="@drawable/bg_device_card_active"
                android:elevation="2dp"
                android:minHeight="168dp"
                android:padding="16dp"
                app:layout_constraintBottom_toBottomOf="@id/card_purifier"
                app:layout_constraintEnd_toStartOf="@id/card_purifier"
                app:layout_constraintHorizontal_weight="1"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/card_light">

                <ImageView
                    android:id="@+id/iv_curtain_icon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_circle_indigo"
                    android:contentDescription="电动窗帘"
                    android:padding="9dp"
                    android:src="@drawable/ic_curtain"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/accent_indigo" />

                <TextView
                    android:id="@+id/tv_curtain_badge"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_pill_button_inactive"
                    android:paddingHorizontal="10dp"
                    android:paddingVertical="4dp"
                    android:textColor="@color/accent_indigo"
                    android:textSize="11sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/iv_curtain_icon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/iv_curtain_icon"
                    tools:text="已拉开" />

                <TextView
                    android:id="@+id/tv_curtain_title"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="电动窗帘"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/iv_curtain_icon" />

                <TextView
                    android:id="@+id/tv_curtain_status"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_curtain_title"
                    tools:text="纱帘 / 布帘联动" />

                <LinearLayout
                    android:id="@+id/layout_curtain_actions"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:orientation="horizontal"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_curtain_status">

                    <TextView
                        android:id="@+id/btn_curtain_open"
                        android:layout_width="0dp"
                        android:layout_height="34dp"
                        android:layout_marginEnd="4dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_pill_button_active"
                        android:gravity="center"
                        android:text="开"
                        android:textColor="@color/text_on_dark"
                        android:textSize="13sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/btn_curtain_pause"
                        android:layout_width="0dp"
                        android:layout_height="34dp"
                        android:layout_marginHorizontal="2dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_pill_button_inactive"
                        android:gravity="center"
                        android:text="停"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/btn_curtain_close"
                        android:layout_width="0dp"
                        android:layout_height="34dp"
                        android:layout_marginStart="4dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_pill_button_inactive"
                        android:gravity="center"
                        android:text="合"
                        android:textColor="@color/text_primary"
                        android:textSize="13sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 卡片 4：空气净化器 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_purifier"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="6dp"
                android:layout_marginTop="12dp"
                android:background="@drawable/bg_device_card_active"
                android:elevation="2dp"
                android:minHeight="168dp"
                android:padding="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintHorizontal_weight="1"
                app:layout_constraintStart_toEndOf="@id/card_curtain"
                app:layout_constraintTop_toBottomOf="@id/card_ac">

                <ImageView
                    android:id="@+id/iv_purifier_icon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_circle_emerald"
                    android:contentDescription="空气净化器"
                    android:padding="9dp"
                    android:src="@drawable/ic_purifier"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/accent_emerald" />

                <androidx.appcompat.widget.SwitchCompat
                    android:id="@+id/switch_purifier"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    app:layout_constraintBottom_toBottomOf="@id/iv_purifier_icon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/iv_purifier_icon"
                    tools:checked="true" />

                <TextView
                    android:id="@+id/tv_purifier_title"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="空气净化器"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/iv_purifier_icon" />

                <TextView
                    android:id="@+id/tv_purifier_status"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_purifier_title"
                    tools:text="运行中 · 自动档" />

                <LinearLayout
                    android:id="@+id/layout_purifier_gears"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:orientation="horizontal"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_purifier_status">

                    <TextView
                        android:id="@+id/btn_purifier_auto"
                        android:layout_width="0dp"
                        android:layout_height="34dp"
                        android:layout_marginEnd="4dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_pill_button_active"
                        android:gravity="center"
                        android:text="自动"
                        android:textColor="@color/text_on_dark"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/btn_purifier_silent"
                        android:layout_width="0dp"
                        android:layout_height="34dp"
                        android:layout_marginHorizontal="2dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_pill_button_inactive"
                        android:gravity="center"
                        android:text="静音"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/btn_purifier_turbo"
                        android:layout_width="0dp"
                        android:layout_height="34dp"
                        android:layout_marginStart="4dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_pill_button_inactive"
                        android:gravity="center"
                        android:text="强力"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>

    <!-- 4. 底部全局快捷总控栏 -->
    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/layout_bottom_bar"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_bottom_bar"
        android:elevation="12dp"
        android:paddingHorizontal="20dp"
        android:paddingVertical="14dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent">

        <TextView
            android:id="@+id/tv_bottom_summary"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginEnd="12dp"
            android:textColor="@color/text_primary"
            android:textSize="14sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toTopOf="@id/tv_bottom_sub"
            app:layout_constraintEnd_toStartOf="@id/btn_master_switch"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            tools:text="当前 3 台设备运行中" />

        <TextView
            android:id="@+id/tv_bottom_sub"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:layout_marginEnd="12dp"
            android:text="客厅智能设备全局总控"
            android:textColor="@color/text_secondary"
            android:textSize="12sp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toStartOf="@id/btn_master_switch"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tv_bottom_summary" />

        <LinearLayout
            android:id="@+id/btn_master_switch"
            android:layout_width="wrap_content"
            android:layout_height="44dp"
            android:background="@drawable/bg_master_btn_off"
            android:gravity="center"
            android:orientation="horizontal"
            android:paddingHorizontal="18dp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent">

            <ImageView
                android:layout_width="18dp"
                android:layout_height="18dp"
                android:contentDescription="@null"
                android:src="@drawable/ic_power" />

            <TextView
                android:id="@+id/tv_master_btn_text"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="6dp"
                android:text="一键全关"
                android:textColor="@color/text_on_dark"
                android:textSize="14sp"
                android:textStyle="bold" />
        </LinearLayout>
    </androidx.constraintlayout.widget.ConstraintLayout>

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### 5. `MainActivity.kt`

```kotlin
package com.example.smarthome

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smarthome.databinding.ActivityMainBinding
import com.example.smarthome.databinding.ItemSceneModeBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sceneAdapter: SceneModeAdapter
    private var isUpdatingUi = false

    // 场景枚举
    enum class SceneType {
        HOME, MOVIE, GUEST, SLEEP
    }

    // 电动窗帘三态
    enum class CurtainState(val label: String) {
        OPEN("已拉开"),
        PAUSE("已暂停"),
        CLOSE("已闭合")
    }

    // 空气净化器档位
    enum class PurifierGear(val label: String) {
        AUTO("自动档"),
        SILENT("静音档"),
        TURBO("强力档")
    }

    // 场景数据模型
    data class SceneMode(
        val type: SceneType,
        val name: String,
        val iconRes: Int,
        var isSelected: Boolean = false
    )

    // 客厅设备与环境完整状态（Mock 数据源）
    data class LivingRoomState(
        val envTemp: Int = 24,
        val envHumidity: Int = 52,
        val pm25Text: String = "PM2.5 优",
        val totalOnlineDevices: Int = 4,
        var lightOn: Boolean = true,
        var lightBrightness: Int = 80,
        var acOn: Boolean = true,
        var acTargetTemp: Int = 24,
        var curtainState: CurtainState = CurtainState.OPEN,
        var purifierOn: Boolean = true,
        var purifierGear: PurifierGear = PurifierGear.AUTO
    )

    private val roomState = LivingRoomState()
    private val sceneList = mutableListOf(
        SceneMode(SceneType.HOME, "回家", R.drawable.ic_scene_home, isSelected = true),
        SceneMode(SceneType.MOVIE, "观影", R.drawable.ic_scene_movie, isSelected = false),
        SceneMode(SceneType.GUEST, "会客", R.drawable.ic_scene_guest, isSelected = false),
        SceneMode(SceneType.SLEEP, "睡眠", R.drawable.ic_scene_sleep, isSelected = false)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSceneRecyclerView()
        setupDeviceListeners()
        renderAll()
    }

    private fun setupSceneRecyclerView() {
        sceneAdapter = SceneModeAdapter(sceneList) { selectedScene ->
            applyScenePreset(selectedScene.type)
        }
        binding.rvScenes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = sceneAdapter
        }
    }

    private fun setupDeviceListeners() {
        // 1. 主灯开关
        binding.switchLight.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingUi) return@setOnCheckedChangeListener
            roomState.lightOn = isChecked
            if (isChecked && roomState.lightBrightness == 0) {
                roomState.lightBrightness = 60
            }
            clearSceneSelection()
            renderAll()
        }

        // 1. 主灯亮度滑块实时调节
        binding.seekLightBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                roomState.lightBrightness = progress
                roomState.lightOn = progress > 0
                renderLightCard()
                renderOverviewAndBottomBar()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                clearSceneSelection()
            }
        })

        // 2. 空调开关
        binding.switchAc.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingUi) return@setOnCheckedChangeListener
            roomState.acOn = isChecked
            clearSceneSelection()
            renderAll()
        }

        // 2. 空调温度减
        binding.btnAcMinus.setOnClickListener {
            if (!roomState.acOn) {
                roomState.acOn = true
            }
            if (roomState.acTargetTemp > 16) {
                roomState.acTargetTemp -= 1
            } else {
                Toast.makeText(this, "已达最低设定温度 16°C", Toast.LENGTH_SHORT).show()
            }
            clearSceneSelection()
            renderAll()
        }

        // 2. 空调温度加
        binding.btnAcPlus.setOnClickListener {
            if (!roomState.acOn) {
                roomState.acOn = true
            }
            if (roomState.acTargetTemp < 30) {
                roomState.acTargetTemp += 1
            } else {
                Toast.makeText(this, "已达最高设定温度 30°C", Toast.LENGTH_SHORT).show()
            }
            clearSceneSelection()
            renderAll()
        }

        // 3. 电动窗帘三态切换
        binding.btnCurtainOpen.setOnClickListener {
            roomState.curtainState = CurtainState.OPEN
            clearSceneSelection()
            renderAll()
        }
        binding.btnCurtainPause.setOnClickListener {
            roomState.curtainState = CurtainState.PAUSE
            clearSceneSelection()
            renderAll()
        }
        binding.btnCurtainClose.setOnClickListener {
            roomState.curtainState = CurtainState.CLOSE
            clearSceneSelection()
            renderAll()
        }

        // 4. 空气净化器开关
        binding.switchPurifier.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingUi) return@setOnCheckedChangeListener
            roomState.purifierOn = isChecked
            clearSceneSelection()
            renderAll()
        }

        // 4. 空气净化器档位切换
        binding.btnPurifierAuto.setOnClickListener {
            roomState.purifierOn = true
            roomState.purifierGear = PurifierGear.AUTO
            clearSceneSelection()
            renderAll()
        }
        binding.btnPurifierSilent.setOnClickListener {
            roomState.purifierOn = true
            roomState.purifierGear = PurifierGear.SILENT
            clearSceneSelection()
            renderAll()
        }
        binding.btnPurifierTurbo.setOnClickListener {
            roomState.purifierOn = true
            roomState.purifierGear = PurifierGear.TURBO
            clearSceneSelection()
            renderAll()
        }

        // 5. 底部全局一键总控
        binding.btnMasterSwitch.setOnClickListener {
            val hasRunning = hasAnyRunningDevice()
            if (hasRunning) {
                // 一键全关
                roomState.lightOn = false
                roomState.acOn = false
                roomState.purifierOn = false
                roomState.curtainState = CurtainState.CLOSE
                clearSceneSelection()
                Toast.makeText(this, "已关闭客厅全部设备并合上窗帘", Toast.LENGTH_SHORT).show()
            } else {
                // 一键全开（恢复默认舒适状态）
                roomState.lightOn = true
                if (roomState.lightBrightness == 0) roomState.lightBrightness = 80
                roomState.acOn = true
                roomState.purifierOn = true
                roomState.curtainState = CurtainState.OPEN
                selectScene(SceneType.HOME)
                Toast.makeText(this, "已一键唤醒客厅设备", Toast.LENGTH_SHORT).show()
            }
            renderAll()
        }
    }

    /**
     * 切换快捷场景并联动下方设备默认状态
     */
    private fun applyScenePreset(type: SceneType) {
        selectScene(type)
        when (type) {
            SceneType.HOME -> {
                roomState.lightOn = true
                roomState.lightBrightness = 85
                roomState.acOn = true
                roomState.acTargetTemp = 24
                roomState.curtainState = CurtainState.OPEN
                roomState.purifierOn = true
                roomState.purifierGear = PurifierGear.AUTO
            }
            SceneType.MOVIE -> {
                roomState.lightOn = true
                roomState.lightBrightness = 15
                roomState.acOn = true
                roomState.acTargetTemp = 23
                roomState.curtainState = CurtainState.CLOSE
                roomState.purifierOn = true
                roomState.purifierGear = PurifierGear.SILENT
            }
            SceneType.GUEST -> {
                roomState.lightOn = true
                roomState.lightBrightness = 100
                roomState.acOn = true
                roomState.acTargetTemp = 24
                roomState.curtainState = CurtainState.OPEN
                roomState.purifierOn = true
                roomState.purifierGear = PurifierGear.TURBO
            }
            SceneType.SLEEP -> {
                roomState.lightOn = false
                roomState.acOn = true
                roomState.acTargetTemp = 26
                roomState.curtainState = CurtainState.CLOSE
                roomState.purifierOn = true
                roomState.purifierGear = PurifierGear.SILENT
            }
        }
        renderAll()
    }

    private fun selectScene(type: SceneType) {
        sceneList.forEach { it.isSelected = (it.type == type) }
        sceneAdapter.notifyDataSetChanged()
    }

    private fun clearSceneSelection() {
        if (sceneList.any { it.isSelected }) {
            sceneList.forEach { it.isSelected = false }
            sceneAdapter.notifyDataSetChanged()
        }
    }

    private fun hasAnyRunningDevice(): Boolean {
        return roomState.lightOn || roomState.acOn || roomState.purifierOn
    }

    private fun countRunningDevices(): Int {
        var count = 0
        if (roomState.lightOn) count++
        if (roomState.acOn) count++
        if (roomState.curtainState == CurtainState.OPEN) count++
        if (roomState.purifierOn) count++
        return count
    }

    private fun renderAll() {
        isUpdatingUi = true
        renderOverviewAndBottomBar()
        renderLightCard()
        renderAcCard()
        renderCurtainCard()
        renderPurifierCard()
        isUpdatingUi = false
    }

    private fun renderOverviewAndBottomBar() {
        binding.tvEnvTemp.text = "${roomState.envTemp}°C"
        binding.tvEnvHumidity.text = "${roomState.envHumidity}%"
        binding.tvEnvPm25.text = roomState.pm25Text
        binding.tvOnlineBadge.text = "${roomState.totalOnlineDevices} 台设备在线"

        val activeCount = countRunningDevices()
        binding.tvEnvActiveCount.text = "$activeCount/${roomState.totalOnlineDevices} 开启"

        if (hasAnyRunningDevice()) {
            binding.tvBottomSummary.text = "当前 $activeCount 台设备运行中"
            binding.btnMasterSwitch.setBackgroundResource(R.drawable.bg_master_btn_off)
            binding.tvMasterBtnText.text = "一键全关"
        } else {
            binding.tvBottomSummary.text = "客厅设备已全部待机"
            binding.btnMasterSwitch.setBackgroundResource(R.drawable.bg_master_btn_on)
            binding.tvMasterBtnText.text = "一键全开"
        }
    }

    private fun renderLightCard() {
        val isOn = roomState.lightOn
        binding.switchLight.isChecked = isOn
        binding.seekLightBrightness.progress = if (isOn) roomState.lightBrightness else 0
        binding.tvLightBrightnessVal.text = if (isOn) "${roomState.lightBrightness}%" else "0%"
        binding.tvLightStatus.text = if (isOn) "已开启 · 暖白光" else "已关闭"

        binding.cardLight.setBackgroundResource(
            if (isOn) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.ivLightIcon.setBackgroundResource(
            if (isOn) R.drawable.bg_icon_circle_amber else R.drawable.bg_icon_circle_muted
        )
        binding.ivLightIcon.setColorFilter(
            ContextCompat.getColor(this, if (isOn) R.color.accent_amber else R.color.text_muted)
        )
    }

    private fun renderAcCard() {
        val isOn = roomState.acOn
        binding.switchAc.isChecked = isOn
        binding.tvAcTemp.text = "${roomState.acTargetTemp}°C"
        binding.tvAcTemp.setTextColor(
            ContextCompat.getColor(this, if (isOn) R.color.text_primary else R.color.text_muted)
        )
        binding.tvAcStatus.text = if (isOn) "制冷模式 · 运行中" else "已关闭"

        binding.cardAc.setBackgroundResource(
            if (isOn) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.ivAcIcon.setBackgroundResource(
            if (isOn) R.drawable.bg_icon_circle_blue else R.drawable.bg_icon_circle_muted
        )
        binding.ivAcIcon.setColorFilter(
            ContextCompat.getColor(this, if (isOn) R.color.accent_blue else R.color.text_muted)
        )
    }

    private fun renderCurtainCard() {
        val state = roomState.curtainState
        binding.tvCurtainBadge.text = state.label
        binding.tvCurtainStatus.text = "当前状态：${state.label}"

        updateSegmentButton(binding.btnCurtainOpen, state == CurtainState.OPEN)
        updateSegmentButton(binding.btnCurtainPause, state == CurtainState.PAUSE)
        updateSegmentButton(binding.btnCurtainClose, state == CurtainState.CLOSE)
    }

    private fun renderPurifierCard() {
        val isOn = roomState.purifierOn
        binding.switchPurifier.isChecked = isOn
        binding.tvPurifierStatus.text = if (isOn) {
            "运行中 · ${roomState.purifierGear.label}"
        } else {
            "已关闭"
        }

        binding.cardPurifier.setBackgroundResource(
            if (isOn) R.drawable.bg_device_card_active else R.drawable.bg_device_card_inactive
        )
        binding.ivPurifierIcon.setBackgroundResource(
            if (isOn) R.drawable.bg_icon_circle_emerald else R.drawable.bg_icon_circle_muted
        )
        binding.ivPurifierIcon.setColorFilter(
            ContextCompat.getColor(this, if (isOn) R.color.accent_emerald else R.color.text_muted)
        )

        updateSegmentButton(binding.btnPurifierAuto, isOn && roomState.purifierGear == PurifierGear.AUTO)
        updateSegmentButton(binding.btnPurifierSilent, isOn && roomState.purifierGear == PurifierGear.SILENT)
        updateSegmentButton(binding.btnPurifierTurbo, isOn && roomState.purifierGear == PurifierGear.TURBO)
    }

    private fun updateSegmentButton(view: TextView, isActive: Boolean) {
        view.setBackgroundResource(
            if (isActive) R.drawable.bg_pill_button_active else R.drawable.bg_pill_button_inactive
        )
        view.setTextColor(
            ContextCompat.getColor(this, if (isActive) R.color.text_on_dark else R.color.text_primary)
        )
    }

    /**
     * 快捷场景横向适配器
     */
    inner class SceneModeAdapter(
        private val items: List<SceneMode>,
        private val onClick: (SceneMode) -> Unit
    ) : RecyclerView.Adapter<SceneModeAdapter.SceneViewHolder>() {

        inner class SceneViewHolder(val itemBinding: ItemSceneModeBinding) :
            RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SceneViewHolder {
            val itemBinding = ItemSceneModeBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return SceneViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: SceneViewHolder, position: Int) {
            val item = items[position]
            val context = holder.itemView.context

            holder.itemBinding.tvSceneName.text = item.name
            holder.itemBinding.ivSceneIcon.setImageResource(item.iconRes)

            if (item.isSelected) {
                holder.itemBinding.layoutSceneRoot.setBackgroundResource(R.drawable.bg_scene_selected)
                holder.itemBinding.tvSceneName.setTextColor(
                    ContextCompat.getColor(context, R.color.text_on_dark)
                )
                holder.itemBinding.ivSceneIcon.setColorFilter(
                    ContextCompat.getColor(context, R.color.text_on_dark)
                )
            } else {
                holder.itemBinding.layoutSceneRoot.setBackgroundResource(R.drawable.bg_scene_unselected)
                holder.itemBinding.tvSceneName.setTextColor(
                    ContextCompat.getColor(context, R.color.text_primary)
                )
                holder.itemBinding.ivSceneIcon.setColorFilter(
                    ContextCompat.getColor(context, R.color.text_primary)
                )
            }

            holder.itemView.setOnClickListener {
                onClick(item)
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
```