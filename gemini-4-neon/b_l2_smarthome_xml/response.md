### 设计思路

本页面采用**“温润浅灰底色 + 深色环境视觉锚点 + 柔和留白卡片”**的现代智能家居设计语言，以 `#F4F6F9` 作为画布底色，搭配大圆角（`22dp`）纯白设备卡片与 `20dp` 外边距构建呼吸感与清晰层次。顶部环境概览采用深石板蓝渐变卡片搭配半透明磨砂指标栏，将温度、湿度、PM2.5 与在线设备数聚焦为首屏视觉中心；中段通过横向场景列表实现“回家/观影/会客/睡眠”一键联动，并基于 `ConstraintLayout` 的 50% 中线 `Guideline` 构建等高对称的双列核心设备控制网格。色彩语义上采用**琥珀金（灯光）、科技蓝（空调）、靛青（窗帘）、翡翠绿（净化器）**区分四类设备开启态，关闭时自动降饱和度回归中性灰，配合底部固定总控栏实现状态总览与一键全开/全关。

---

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 画布与表面色 -->
    <color name="bg_canvas">#F4F6F9</color>
    <color name="bg_surface">#FFFFFF</color>
    <color name="bg_surface_muted">#F8FAFC</color>
    <color name="bg_control_track">#EEF2F6</color>

    <!-- 边框与分割线 -->
    <color name="border_subtle">#E6EBF2</color>
    <color name="border_active">#D0DCEB</color>
    <color name="divider_soft">#E9EEF4</color>

    <!-- 顶部深色环境卡片渐变与玻璃层 -->
    <color name="hero_gradient_start">#1E293B</color>
    <color name="hero_gradient_end">#0F172A</color>
    <color name="hero_stroke">#33FFFFFF</color>
    <color name="hero_glass_bg">#1AFFFFFF</color>
    <color name="hero_text_primary">#FFFFFF</color>
    <color name="hero_text_secondary">#B8C5D6</color>

    <!-- 文字层级 -->
    <color name="text_primary">#151E2C</color>
    <color name="text_secondary">#64748B</color>
    <color name="text_tertiary">#94A3B8</color>
    <color name="text_on_dark">#FFFFFF</color>
    <color name="text_on_dark_muted">#CBD5E1</color>

    <!-- 品牌主色与语义色 -->
    <color name="brand_dark">#161E2E</color>
    <color name="brand_primary">#2563EB</color>
    <color name="brand_primary_soft">#EFF6FF</color>

    <!-- 设备专属语义色 -->
    <color name="light_accent">#F59E0B</color>
    <color name="light_accent_soft">#FEF3C7</color>

    <color name="ac_accent">#0EA5E9</color>
    <color name="ac_accent_soft">#E0F2FE</color>

    <color name="curtain_accent">#6366F1</color>
    <color name="curtain_accent_soft">#EEF2FF</color>

    <color name="purifier_accent">#10B981</color>
    <color name="purifier_accent_soft">#D1FAE5</color>

    <!-- 状态色 -->
    <color name="status_online_bg">#1F10B981</color>
    <color name="status_online_text">#059669</color>
    <color name="status_online_dot">#10B981</color>
    <color name="icon_inactive">#94A3B8</color>
    <color name="icon_badge_inactive">#EEF2F6</color>

    <!-- 交互涟漪 -->
    <color name="ripple_light">#1A0F172A</color>
    <color name="ripple_dark">#2EFFFFFF</color>
</resources>
```

---

### `res/drawable/bg_hero_env_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="135"
        android:startColor="@color/hero_gradient_start"
        android:endColor="@color/hero_gradient_end" />
    <corners android:radius="24dp" />
    <stroke
        android:width="1dp"
        android:color="@color/hero_stroke" />
</shape>
```

---

### `res/drawable/bg_glass_metric.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/hero_glass_bg" />
    <corners android:radius="16dp" />
    <stroke
        android:width="1dp"
        android:color="#1FFFFFFF" />
</shape>
```

---

### `res/drawable/bg_status_pill_online.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/status_online_bg" />
    <corners android:radius="100dp" />
</shape>
```

---

### `res/drawable/bg_dot_online.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/status_online_dot" />
    <size
        android:width="8dp"
        android:height="8dp" />
</shape>
```

---

### `res/drawable/bg_scene_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_dark" />
            <corners android:radius="18dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_scene_unselected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_light">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_surface" />
            <corners android:radius="18dp" />
            <stroke
                android:width="1dp"
                android:color="@color/border_subtle" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_device_card_on.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_surface" />
    <corners android:radius="22dp" />
    <stroke
        android:width="1dp"
        android:color="@color/border_active" />
</shape>
```

---

### `res/drawable/bg_device_card_off.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_surface_muted" />
    <corners android:radius="22dp" />
    <stroke
        android:width="1dp"
        android:color="@color/border_subtle" />
</shape>
```

---

### `res/drawable/bg_icon_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/icon_badge_inactive" />
    <corners android:radius="14dp" />
</shape>
```

---

### `res/drawable/bg_segment_container.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_control_track" />
    <corners android:radius="12dp" />
</shape>
```

---

### `res/drawable/bg_segment_active.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_surface" />
    <corners android:radius="10dp" />
    <stroke
        android:width="1dp"
        android:color="@color/border_subtle" />
</shape>
```

---

### `res/drawable/bg_circle_btn.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_light">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_control_track" />
            <corners android:radius="12dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_switch_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_primary" />
            <corners android:radius="100dp" />
            <size
                android:width="44dp"
                android:height="24dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="#CBD5E1" />
            <corners android:radius="100dp" />
            <size
                android:width="44dp"
                android:height="24dp" />
        </shape>
    </item>
</selector>
```

---

### `res/drawable/bg_switch_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:bottom="2dp"
        android:left="2dp"
        android:right="2dp"
        android:top="2dp">
        <shape android:shape="oval">
            <solid android:color="@color/bg_surface" />
            <size
                android:width="20dp"
                android:height="20dp" />
        </shape>
    </item>
</layer-list>
```

---

### `res/drawable/bg_seekbar_brightness.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_control_track" />
            <corners android:radius="100dp" />
            <size android:height="8dp" />
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <gradient
                    android:angle="0"
                    android:startColor="#FBBF24"
                    android:endColor="@color/light_accent" />
                <corners android:radius="100dp" />
                <size android:height="8dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

---

### `res/drawable/bg_seekbar_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_surface" />
    <stroke
        android:width="2.5dp"
        android:color="@color/light_accent" />
    <size
        android:width="18dp"
        android:height="18dp" />
</shape>
```

---

### `res/drawable/bg_bottom_bar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/divider_soft" />
            <corners
                android:topLeftRadius="24dp"
                android:topRightRadius="24dp" />
        </shape>
    </item>
    <item android:top="1dp">
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_surface" />
            <corners
                android:topLeftRadius="24dp"
                android:topRightRadius="24dp" />
        </shape>
    </item>
</layer-list>
```

---

### `res/drawable/bg_btn_master_off.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_dark" />
            <corners android:radius="16dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_btn_master_on.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/brand_primary" />
            <corners android:radius="16dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_btn_secondary.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_light">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_control_track" />
            <corners android:radius="16dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/ic_home.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,3.17L3,11h2.5v8.5c0,0.83 0.67,1.5 1.5,1.5h3.5v-5.5h3V21H17c0.83,0 1.5,-0.67 1.5,-1.5V11H21L12,3.17z" />
</vector>
```

---

### `res/drawable/ic_movie.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M18,4l2,4h-3l-2,-4h-2l2,4h-3l-2,-4H8l2,4H7L5,4H4C2.9,4 2,4.9 2,6v12c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V4H18zM10,16.5v-5l4.5,2.5L10,16.5z" />
</vector>
```

---

### `res/drawable/ic_guest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M16,11c1.66,0 2.99,-1.34 2.99,-3S17.66,5 16,5s-3,1.34 -3,3 1.34,3 3,3zM8,11c1.66,0 2.99,-1.34 2.99,-3S9.66,5 8,5 5,6.34 5,8s1.34,3 3,3zM8,13c-2.33,0 -7,1.17 -7,3.5V19h14v-2.5c0,-2.33 -4.67,-3.5 -7,-3.5zM16,13c-0.29,0 -0.62,0.02 -0.97,0.05 1.16,0.84 1.97,1.97 1.97,3.45V19h6v-2.5c0,-2.33 -4.67,-3.5 -7,-3.5z" />
</vector>
```

---

### `res/drawable/ic_sleep.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12.34,2.02C6.59,1.82 2,6.42 2,12c0,5.52 4.48,10 10,10 3.71,0 6.93,-2.02 8.66,-5.02 -7.51,-0.25 -12.09,-8.43 -8.32,-14.96z" />
</vector>
```

---

### `res/drawable/ic_light.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9v1zM12,2C8.14,2 5,5.14 5,9c0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74 0,-3.86 -3.14,-7 -7,-7z" />
</vector>
```

---

### `res/drawable/ic_ac.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M20,11h-3.17l1.59,-1.59L17,8l-4,4v-1.17l-1,-1V6.83l1.59,-1.59L12.17,3.83 11,5V2h-2v3L7.83,3.83 6.41,5.24 8,6.83v3L7,10.83V12l-4,-4 -1.41,1.41L3.17,11H0v2h3.17l-1.59,1.59L3,16l4,-4v1.17l1,1v3l-1.59,1.59 1.41,1.41L9,19v3h2v-3l1.17,1.17 1.41,-1.41L12,17.17v-3l1,-1V12l4,4 1.41,-1.41L16.83,13H20v-2z" />
</vector>
```

---

### `res/drawable/ic_curtain.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M20,19V3H4v16H2v2h20v-2H20zM6,5h5v14H6V5zM13,5h5v14h-5V5z" />
</vector>
```

---

### `res/drawable/ic_purifier.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M14.5,17c0,1.65 -1.35,3 -3,3s-3,-1.35 -3,-3h2c0,0.55 0.45,1 1,1s1,-0.45 1,-1 -0.45,-1 -1,-1H2v-2h9.5c1.65,0 3,1.35 3,3zM19,6.5C19,4.57 17.43,3 15.5,3S12,4.57 12,6.5h2C14,5.67 14.67,5 15.5,5S17,5.67 17,6.5 16.33,8 15.5,8H2v2h13.5C17.43,10 19,8.43 19,6.5zM18.5,11H2v2h16.5c0.83,0 1.5,0.67 1.5,1.5S19.33,16 18.5,16v2c1.93,0 3.5,-1.57 3.5,-3.5S20.43,11 18.5,11z" />
</vector>
```

---

### `res/drawable/ic_power.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M13,3h-2v10h2V3zM17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z" />
</vector>
```

---

### `res/layout/item_scene.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/root_scene_card"
    android:layout_width="112dp"
    android:layout_height="wrap_content"
    android:layout_marginEnd="10dp"
    android:background="@drawable/bg_scene_unselected"
    android:clickable="true"
    android:focusable="true"
    android:paddingHorizontal="14dp"
    android:paddingVertical="14dp">

    <androidx.appcompat.widget.AppCompatImageView
        android:id="@+id/iv_scene_icon"
        android:layout_width="22dp"
        android:layout_height="22dp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:tint="@color/text_primary"
        tools:src="@drawable/ic_home" />

    <androidx.appcompat.widget.AppCompatTextView
        android:id="@+id/tv_scene_title"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="10dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/iv_scene_icon"
        tools:text="回家" />

    <androidx.appcompat.widget.AppCompatTextView
        android:id="@+id/tv_scene_subtitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="11sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tv_scene_title"
        tools:text="明亮舒适" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_canvas"
    tools:context=".MainActivity">

    <!-- 主内容滚动区域 -->
    <androidx.core.widget.NestedScrollView
        android:id="@+id/scroll_content"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:paddingBottom="24dp"
        app:layout_constraintBottom_toTopOf="@id/bottom_master_bar"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingHorizontal="20dp"
            android:paddingTop="20dp">

            <!-- 1. 顶部标题与在线状态栏 -->
            <androidx.appcompat.widget.AppCompatTextView
                android:id="@+id/tv_page_title"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:letterSpacing="-0.02"
                android:text="客厅控制中心"
                android:textColor="@color/text_primary"
                android:textSize="24sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toStartOf="@id/layout_online_pill"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <androidx.appcompat.widget.AppCompatTextView
                android:id="@+id/tv_header_subtitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textColor="@color/text_secondary"
                android:textSize="13sp"
                app:layout_constraintEnd_toStartOf="@id/layout_online_pill"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tv_page_title"
                tools:text="当前场景：回家模式" />

            <LinearLayout
                android:id="@+id/layout_online_pill"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_status_pill_online"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingHorizontal="12dp"
                android:paddingVertical="6dp"
                app:layout_constraintBottom_toBottomOf="@id/tv_header_subtitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tv_page_title">

                <View
                    android:layout_width="7dp"
                    android:layout_height="7dp"
                    android:background="@drawable/bg_dot_online" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_online_badge"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:textColor="@color/status_online_text"
                    android:textSize="12sp"
                    android:textStyle="bold"
                    tools:text="4 台在线" />
            </LinearLayout>

            <!-- 2. 顶部环境概览 Hero 卡片 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_env_overview"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:background="@drawable/bg_hero_env_card"
                android:elevation="6dp"
                android:padding="20dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tv_header_subtitle">

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_env_label"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="客厅实时环境"
                    android:textColor="@color/hero_text_secondary"
                    android:textSize="13sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_env_comfort"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_glass_metric"
                    android:paddingHorizontal="10dp"
                    android:paddingVertical="4dp"
                    android:textColor="@color/hero_text_primary"
                    android:textSize="11sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/tv_env_label"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tv_env_label"
                    tools:text="体感舒适" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_env_temp"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:includeFontPadding="false"
                    android:letterSpacing="-0.03"
                    android:textColor="@color/hero_text_primary"
                    android:textSize="40sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_env_label"
                    tools:text="24°C" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_env_temp_hint"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="10dp"
                    android:layout_marginBottom="6dp"
                    android:text="室内温度"
                    android:textColor="@color/hero_text_secondary"
                    android:textSize="13sp"
                    app:layout_constraintBottom_toBottomOf="@id/tv_env_temp"
                    app:layout_constraintStart_toEndOf="@id/tv_env_temp" />

                <!-- 三项环境指标磨砂条 -->
                <LinearLayout
                    android:id="@+id/layout_env_metrics"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:background="@drawable/bg_glass_metric"
                    android:baselineAligned="false"
                    android:orientation="horizontal"
                    android:paddingHorizontal="12dp"
                    android:paddingVertical="12dp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_env_temp">

                    <!-- 相对湿度 -->
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center_horizontal"
                        android:orientation="vertical">

                        <androidx.appcompat.widget.AppCompatTextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="相对湿度"
                            android:textColor="@color/hero_text_secondary"
                            android:textSize="11sp" />

                        <androidx.appcompat.widget.AppCompatTextView
                            android:id="@+id/tv_env_humidity"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:textColor="@color/hero_text_primary"
                            android:textSize="15sp"
                            android:textStyle="bold"
                            tools:text="52%" />
                    </LinearLayout>

                    <View
                        android:layout_width="1dp"
                        android:layout_height="26dp"
                        android:layout_gravity="center_vertical"
                        android:background="#26FFFFFF" />

                    <!-- 空气质量 -->
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1.2"
                        android:gravity="center_horizontal"
                        android:orientation="vertical">

                        <androidx.appcompat.widget.AppCompatTextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="空气质量"
                            android:textColor="@color/hero_text_secondary"
                            android:textSize="11sp" />

                        <androidx.appcompat.widget.AppCompatTextView
                            android:id="@+id/tv_env_pm25"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:textColor="#34D399"
                            android:textSize="15sp"
                            android:textStyle="bold"
                            tools:text="PM2.5 优" />
                    </LinearLayout>

                    <View
                        android:layout_width="1dp"
                        android:layout_height="26dp"
                        android:layout_gravity="center_vertical"
                        android:background="#26FFFFFF" />

                    <!-- 在线/运行设备 -->
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center_horizontal"
                        android:orientation="vertical">

                        <androidx.appcompat.widget.AppCompatTextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="设备运行"
                            android:textColor="@color/hero_text_secondary"
                            android:textSize="11sp" />

                        <androidx.appcompat.widget.AppCompatTextView
                            android:id="@+id/tv_env_device_count"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:textColor="@color/hero_text_primary"
                            android:textSize="15sp"
                            android:textStyle="bold"
                            tools:text="4/4 运行" />
                    </LinearLayout>
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 3. 快捷场景模式横向切换栏 -->
            <androidx.appcompat.widget.AppCompatTextView
                android:id="@+id/tv_scene_section"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:text="快捷场景"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/card_env_overview" />

            <androidx.appcompat.widget.AppCompatTextView
                android:id="@+id/tv_scene_tip"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="一键联动设备"
                android:textColor="@color/text_tertiary"
                android:textSize="12sp"
                app:layout_constraintBottom_toBottomOf="@id/tv_scene_section"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tv_scene_section" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rv_scenes"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:clipToPadding="false"
                android:overScrollMode="never"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tv_scene_section"
                tools:itemCount="4"
                tools:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                tools:listitem="@layout/item_scene"
                tools:orientation="horizontal" />

            <!-- 4. 核心设备控制双列网格标题 -->
            <androidx.appcompat.widget.AppCompatTextView
                android:id="@+id/tv_device_section"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:text="客厅设备"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/rv_scenes" />

            <!-- 双列对齐中线 -->
            <androidx.constraintlayout.widget.Guideline
                android:id="@+id/guideline_center"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                app:layout_constraintGuide_percent="0.5" />

            <!-- 设备卡片 1：主灯 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_light"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:layout_marginEnd="6dp"
                android:background="@drawable/bg_device_card_on"
                android:elevation="2dp"
                android:minHeight="176dp"
                android:padding="16dp"
                app:layout_constraintEnd_toStartOf="@id/guideline_center"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tv_device_section">

                <androidx.appcompat.widget.AppCompatImageView
                    android:id="@+id/iv_light_icon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_badge"
                    android:padding="9dp"
                    android:src="@drawable/ic_light"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/light_accent" />

                <androidx.appcompat.widget.SwitchCompat
                    android:id="@+id/switch_light"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:minWidth="0dp"
                    android:minHeight="0dp"
                    android:thumb="@drawable/bg_switch_thumb"
                    app:layout_constraintBottom_toBottomOf="@id/iv_light_icon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/iv_light_icon"
                    app:showText="false"
                    app:track="@drawable/bg_switch_track"
                    tools:checked="true" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_light_title"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="客厅主灯"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/iv_light_icon" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_light_status"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintEnd_toStartOf="@id/tv_light_brightness"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_light_title"
                    tools:text="已开启" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_light_brightness"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:textColor="@color/light_accent"
                    android:textSize="12sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="@id/tv_light_status"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/tv_light_status"
                    tools:text="80%" />

                <SeekBar
                    android:id="@+id/seek_bar_light"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:max="100"
                    android:maxHeight="8dp"
                    android:minHeight="8dp"
                    android:paddingStart="4dp"
                    android:paddingEnd="4dp"
                    android:progressDrawable="@drawable/bg_seekbar_brightness"
                    android:splitTrack="false"
                    android:thumb="@drawable/bg_seekbar_thumb"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_light_status"
                    tools:progress="80" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 设备卡片 2：空调 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_ac"
                android:layout_width="0dp"
                android:layout_height="0dp"
                android:layout_marginStart="6dp"
                android:background="@drawable/bg_device_card_on"
                android:elevation="2dp"
                android:padding="16dp"
                app:layout_constraintBottom_toBottomOf="@id/card_light"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/guideline_center"
                app:layout_constraintTop_toTopOf="@id/card_light">

                <androidx.appcompat.widget.AppCompatImageView
                    android:id="@+id/iv_ac_icon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_badge"
                    android:padding="9dp"
                    android:src="@drawable/ic_ac"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/ac_accent" />

                <androidx.appcompat.widget.SwitchCompat
                    android:id="@+id/switch_ac"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:minWidth="0dp"
                    android:minHeight="0dp"
                    android:thumb="@drawable/bg_switch_thumb"
                    app:layout_constraintBottom_toBottomOf="@id/iv_ac_icon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/iv_ac_icon"
                    app:showText="false"
                    app:track="@drawable/bg_switch_track"
                    tools:checked="true" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_ac_title"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="客厅空调"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/iv_ac_icon" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_ac_status"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_ac_title"
                    tools:text="制冷 · 自动风" />

                <!-- 温度加减调节条 -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_ac_status">

                    <androidx.appcompat.widget.AppCompatTextView
                        android:id="@+id/btn_ac_minus"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:background="@drawable/bg_circle_btn"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="−"
                        android:textColor="@color/text_primary"
                        android:textSize="18sp"
                        android:textStyle="bold" />

                    <androidx.appcompat.widget.AppCompatTextView
                        android:id="@+id/tv_ac_target_temp"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:gravity="center"
                        android:textColor="@color/text_primary"
                        android:textSize="18sp"
                        android:textStyle="bold"
                        tools:text="24°C" />

                    <androidx.appcompat.widget.AppCompatTextView
                        android:id="@+id/btn_ac_plus"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:background="@drawable/bg_circle_btn"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="+"
                        android:textColor="@color/text_primary"
                        android:textSize="18sp"
                        android:textStyle="bold" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 设备卡片 3：电动窗帘 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_curtain"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:layout_marginEnd="6dp"
                android:background="@drawable/bg_device_card_on"
                android:elevation="2dp"
                android:minHeight="176dp"
                android:padding="16dp"
                app:layout_constraintEnd_toStartOf="@id/guideline_center"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/card_light">

                <androidx.appcompat.widget.AppCompatImageView
                    android:id="@+id/iv_curtain_icon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_badge"
                    android:padding="9dp"
                    android:src="@drawable/ic_curtain"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/curtain_accent" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_curtain_title"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="电动窗帘"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/iv_curtain_icon" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_curtain_status"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_curtain_title"
                    tools:text="当前：已开启" />

                <!-- 开 / 暂停 / 合 三态切换 -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="34dp"
                    android:layout_marginTop="12dp"
                    android:background="@drawable/bg_segment_container"
                    android:orientation="horizontal"
                    android:padding="3dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_curtain_status">

                    <androidx.appcompat.widget.AppCompatTextView
                        android:id="@+id/btn_curtain_open"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="开"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        tools:background="@drawable/bg_segment_active" />

                    <androidx.appcompat.widget.AppCompatTextView
                        android:id="@+id/btn_curtain_pause"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="暂停"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <androidx.appcompat.widget.AppCompatTextView
                        android:id="@+id/btn_curtain_close"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="合"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

            <!-- 设备卡片 4：空气净化器 -->
            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/card_purifier"
                android:layout_width="0dp"
                android:layout_height="0dp"
                android:layout_marginStart="6dp"
                android:background="@drawable/bg_device_card_on"
                android:elevation="2dp"
                android:padding="16dp"
                app:layout_constraintBottom_toBottomOf="@id/card_curtain"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/guideline_center"
                app:layout_constraintTop_toTopOf="@id/card_curtain">

                <androidx.appcompat.widget.AppCompatImageView
                    android:id="@+id/iv_purifier_icon"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:background="@drawable/bg_icon_badge"
                    android:padding="9dp"
                    android:src="@drawable/ic_purifier"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    app:tint="@color/purifier_accent" />

                <androidx.appcompat.widget.SwitchCompat
                    android:id="@+id/switch_purifier"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:minWidth="0dp"
                    android:minHeight="0dp"
                    android:thumb="@drawable/bg_switch_thumb"
                    app:layout_constraintBottom_toBottomOf="@id/iv_purifier_icon"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/iv_purifier_icon"
                    app:showText="false"
                    app:track="@drawable/bg_switch_track"
                    tools:checked="true" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_purifier_title"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="14dp"
                    android:text="空气净化器"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/iv_purifier_icon" />

                <androidx.appcompat.widget.AppCompatTextView
                    android:id="@+id/tv_purifier_status"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:textColor="@color/text_secondary"
                    android:textSize="12sp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_purifier_title"
                    tools:text="自动档 · 运行中" />

                <!-- 档位切换：睡眠 / 自动 / 强力 -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="34dp"
                    android:layout_marginTop="12dp"
                    android:background="@drawable/bg_segment_container"
                    android:orientation="horizontal"
                    android:padding="3dp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/tv_purifier_status">

                    <androidx.appcompat.widget.AppCompatTextView
                        android:id="@+id/btn_purifier_sleep"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="睡眠"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />

                    <androidx.appcompat.widget.AppCompatTextView
                        android:id="@+id/btn_purifier_auto"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="自动"
                        android:textColor="@color/text_primary"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        tools:background="@drawable/bg_segment_active" />

                    <androidx.appcompat.widget.AppCompatTextView
                        android:id="@+id/btn_purifier_turbo"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:clickable="true"
                        android:focusable="true"
                        android:gravity="center"
                        android:text="强力"
                        android:textColor="@color/text_secondary"
                        android:textSize="12sp" />
                </LinearLayout>
            </androidx.constraintlayout.widget.ConstraintLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>

    <!-- 5. 底部全局快捷总控栏 -->
    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/bottom_master_bar"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_bottom_bar"
        android:elevation="12dp"
        android:paddingHorizontal="20dp"
        android:paddingVertical="14dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent">

        <androidx.appcompat.widget.AppCompatTextView
            android:id="@+id/tv_master_title"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:text="客厅全局总控"
            android:textColor="@color/text_primary"
            android:textSize="14sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toStartOf="@id/btn_reset_home"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <androidx.appcompat.widget.AppCompatTextView
            android:id="@+id/tv_master_summary"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:textColor="@color/text_secondary"
            android:textSize="12sp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toStartOf="@id/btn_reset_home"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tv_master_title"
            tools:text="4 台设备运行中" />

        <androidx.appcompat.widget.AppCompatTextView
            android:id="@+id/btn_reset_home"
            android:layout_width="wrap_content"
            android:layout_height="44dp"
            android:layout_marginEnd="10dp"
            android:background="@drawable/bg_btn_secondary"
            android:clickable="true"
            android:focusable="true"
            android:gravity="center"
            android:paddingHorizontal="16dp"
            android:text="恢复舒适"
            android:textColor="@color/text_primary"
            android:textSize="13sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toStartOf="@id/btn_master_power"
            app:layout_constraintTop_toTopOf="parent" />

        <androidx.appcompat.widget.AppCompatTextView
            android:id="@+id/btn_master_power"
            android:layout_width="wrap_content"
            android:layout_height="44dp"
            android:background="@drawable/bg_btn_master_off"
            android:clickable="true"
            android:drawableStart="@drawable/ic_power"
            android:drawablePadding="6dp"
            android:focusable="true"
            android:gravity="center"
            android:paddingHorizontal="18dp"
            android:text="一键全关"
            android:textColor="@color/text_on_dark"
            android:textSize="13sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `MainActivity.kt`

```kotlin
package com.example.smarthome

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smarthome.databinding.ActivityMainBinding
import com.example.smarthome.databinding.ItemSceneBinding

enum class SceneType(val displayName: String) {
    HOME("回家模式"),
    MOVIE("观影模式"),
    GUEST("会客模式"),
    SLEEP("睡眠模式")
}

enum class CurtainState(val label: String) {
    OPEN("已开启"),
    PAUSED("已暂停"),
    CLOSED("已闭合")
}

enum class PurifierGear(val label: String) {
    SLEEP("睡眠档"),
    AUTO("自动档"),
    TURBO("强力档")
}

data class SceneItem(
    val type: SceneType,
    val title: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int
)

data class LivingRoomState(
    val envTemp: Int = 24,
    val envHumidity: Int = 52,
    val pm25Level: String = "PM2.5 优",
    val totalOnlineDevices: Int = 4,
    val selectedScene: SceneType? = SceneType.HOME,
    val lightOn: Boolean = true,
    val lightBrightness: Int = 80,
    val acOn: Boolean = true,
    val acTargetTemp: Int = 24,
    val curtainState: CurtainState = CurtainState.OPEN,
    val purifierOn: Boolean = true,
    val purifierGear: PurifierGear = PurifierGear.AUTO
) {
    val activeDeviceCount: Int
        get() {
            var count = 0
            if (lightOn) count++
            if (acOn) count++
            if (curtainState == CurtainState.OPEN) count++
            if (purifierOn) count++
            return count
        }

    val isAnyDeviceActive: Boolean
        get() = lightOn || acOn || purifierOn || curtainState != CurtainState.CLOSED
}

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sceneAdapter: SceneAdapter
    private var uiState = LivingRoomState()
    private var isRendering = false

    private val mockScenes = listOf(
        SceneItem(SceneType.HOME, "回家", "明亮舒适", R.drawable.ic_home),
        SceneItem(SceneType.MOVIE, "观影", "柔光沉浸", R.drawable.ic_movie),
        SceneItem(SceneType.GUEST, "会客", "通透清爽", R.drawable.ic_guest),
        SceneItem(SceneType.SLEEP, "睡眠", "静谧助眠", R.drawable.ic_sleep)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSceneRecyclerView()
        setupDeviceListeners()
        setupMasterControlListeners()
        renderState()
    }

    private fun setupSceneRecyclerView() {
        sceneAdapter = SceneAdapter(mockScenes) { scene ->
            applyScenePreset(scene.type)
        }
        binding.rvScenes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = sceneAdapter
            itemAnimator = null
        }
    }

    private fun setupDeviceListeners() {
        // 1. 客厅主灯：开关与亮度滑块联动
        binding.switchLight.setOnCheckedChangeListener { _, isChecked ->
            if (isRendering) return@setOnCheckedChangeListener
            val adjustedBrightness = if (isChecked && uiState.lightBrightness == 0) 60 else uiState.lightBrightness
            uiState = uiState.copy(
                selectedScene = null,
                lightOn = isChecked,
                lightBrightness = adjustedBrightness
            )
            renderState()
        }

        binding.seekBarLight.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser || isRendering) return
                uiState = uiState.copy(
                    selectedScene = null,
                    lightOn = progress > 0,
                    lightBrightness = progress
                )
                renderState()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        // 2. 客厅空调：开关与目标温度加减（16°C ~ 30°C）
        binding.switchAc.setOnCheckedChangeListener { _, isChecked ->
            if (isRendering) return@setOnCheckedChangeListener
            uiState = uiState.copy(
                selectedScene = null,
                acOn = isChecked
            )
            renderState()
        }

        binding.btnAcMinus.setOnClickListener {
            val nextTemp = (uiState.acTargetTemp - 1).coerceAtLeast(MIN_AC_TEMP)
            uiState = uiState.copy(
                selectedScene = null,
                acOn = true,
                acTargetTemp = nextTemp
            )
            renderState()
        }

        binding.btnAcPlus.setOnClickListener {
            val nextTemp = (uiState.acTargetTemp + 1).coerceAtMost(MAX_AC_TEMP)
            uiState = uiState.copy(
                selectedScene = null,
                acOn = true,
                acTargetTemp = nextTemp
            )
            renderState()
        }

        // 3. 电动窗帘：开 / 暂停 / 合 三态切换
        binding.btnCurtainOpen.setOnClickListener { updateCurtainState(CurtainState.OPEN) }
        binding.btnCurtainPause.setOnClickListener { updateCurtainState(CurtainState.PAUSED) }
        binding.btnCurtainClose.setOnClickListener { updateCurtainState(CurtainState.CLOSED) }

        // 4. 空气净化器：开关与档位切换
        binding.switchPurifier.setOnCheckedChangeListener { _, isChecked ->
            if (isRendering) return@setOnCheckedChangeListener
            uiState = uiState.copy(
                selectedScene = null,
                purifierOn = isChecked
            )
            renderState()
        }

        binding.btnPurifierSleep.setOnClickListener { updatePurifierGear(PurifierGear.SLEEP) }
        binding.btnPurifierAuto.setOnClickListener { updatePurifierGear(PurifierGear.AUTO) }
        binding.btnPurifierTurbo.setOnClickListener { updatePurifierGear(PurifierGear.TURBO) }
    }

    private fun setupMasterControlListeners() {
        binding.btnResetHome.setOnClickListener {
            applyScenePreset(SceneType.HOME)
            Toast.makeText(this, "已恢复回家舒适模式", Toast.LENGTH_SHORT).show()
        }

        binding.btnMasterPower.setOnClickListener {
            if (uiState.isAnyDeviceActive) {
                uiState = uiState.copy(
                    selectedScene = null,
                    lightOn = false,
                    acOn = false,
                    curtainState = CurtainState.CLOSED,
                    purifierOn = false
                )
                Toast.makeText(this, "已关闭客厅全部设备", Toast.LENGTH_SHORT).show()
            } else {
                uiState = uiState.copy(
                    selectedScene = SceneType.HOME,
                    lightOn = true,
                    lightBrightness = 80,
                    acOn = true,
                    acTargetTemp = 24,
                    curtainState = CurtainState.OPEN,
                    purifierOn = true,
                    purifierGear = PurifierGear.AUTO
                )
                Toast.makeText(this, "已一键开启客厅常用设备", Toast.LENGTH_SHORT).show()
            }
            renderState()
        }
    }

    private fun applyScenePreset(sceneType: SceneType) {
        uiState = when (sceneType) {
            SceneType.HOME -> uiState.copy(
                selectedScene = SceneType.HOME,
                lightOn = true,
                lightBrightness = 80,
                acOn = true,
                acTargetTemp = 24,
                curtainState = CurtainState.OPEN,
                purifierOn = true,
                purifierGear = PurifierGear.AUTO
            )
            SceneType.MOVIE -> uiState.copy(
                selectedScene = SceneType.MOVIE,
                lightOn = true,
                lightBrightness = 20,
                acOn = true,
                acTargetTemp = 23,
                curtainState = CurtainState.CLOSED,
                purifierOn = true,
                purifierGear = PurifierGear.SLEEP
            )
            SceneType.GUEST -> uiState.copy(
                selectedScene = SceneType.GUEST,
                lightOn = true,
                lightBrightness = 100,
                acOn = true,
                acTargetTemp = 22,
                curtainState = CurtainState.OPEN,
                purifierOn = true,
                purifierGear = PurifierGear.TURBO
            )
            SceneType.SLEEP -> uiState.copy(
                selectedScene = SceneType.SLEEP,
                lightOn = false,
                lightBrightness = 10,
                acOn = true,
                acTargetTemp = 26,
                curtainState = CurtainState.CLOSED,
                purifierOn = true,
                purifierGear = PurifierGear.SLEEP
            )
        }
        renderState()
    }

    private fun updateCurtainState(newState: CurtainState) {
        uiState = uiState.copy(
            selectedScene = null,
            curtainState = newState
        )
        renderState()
    }

    private fun updatePurifierGear(newGear: PurifierGear) {
        uiState = uiState.copy(
            selectedScene = null,
            purifierOn = true,
            purifierGear = newGear
        )
        renderState()
    }

    private fun renderState() {
        isRendering = true

        // 1. 顶部与环境概览
        binding.tvHeaderSubtitle.text = uiState.selectedScene?.let { "当前场景：${it.displayName}" } ?: "当前场景：自定义调节"
        binding.tvOnlineBadge.text = "${uiState.totalOnlineDevices} 台在线"
        binding.tvEnvTemp.text = "${uiState.envTemp}°C"
        binding.tvEnvComfort.text = when {
            uiState.envTemp in 22..26 -> "体感舒适"
            uiState.envTemp < 22 -> "室内偏凉"
            else -> "室内偏暖"
        }
        binding.tvEnvHumidity.text = "${uiState.envHumidity}%"
        binding.tvEnvPm25.text = uiState.pm25Level
        binding.tvEnvDeviceCount.text = "${uiState.activeDeviceCount}/${uiState.totalOnlineDevices} 运行"

        // 2. 场景选中态
        sceneAdapter.updateSelectedScene(uiState.selectedScene)

        // 3. 主灯卡片
        binding.cardLight.setBackgroundResource(
            if (uiState.lightOn) R.drawable.bg_device_card_on else R.drawable.bg_device_card_off
        )
        applyIconBadgeStyle(
            imageView = binding.ivLightIcon,
            active = uiState.lightOn,
            activeIconColor = R.color.light_accent,
            activeBadgeColor = R.color.light_accent_soft
        )
        binding.switchLight.isChecked = uiState.lightOn
        binding.tvLightStatus.text = if (uiState.lightOn) "已开启" else "已关闭"
        binding.tvLightBrightness.text = if (uiState.lightOn) "${uiState.lightBrightness}%" else "0%"
        binding.tvLightBrightness.setTextColor(
            ContextCompat.getColor(
                this,
                if (uiState.lightOn) R.color.light_accent else R.color.text_tertiary
            )
        )
        binding.seekBarLight.progress = if (uiState.lightOn) uiState.lightBrightness else 0
        binding.seekBarLight.alpha = if (uiState.lightOn) 1.0f else 0.45f

        // 4. 空调卡片
        binding.cardAc.setBackgroundResource(
            if (uiState.acOn) R.drawable.bg_device_card_on else R.drawable.bg_device_card_off
        )
        applyIconBadgeStyle(
            imageView = binding.ivAcIcon,
            active = uiState.acOn,
            activeIconColor = R.color.ac_accent,
            activeBadgeColor = R.color.ac_accent_soft
        )
        binding.switchAc.isChecked = uiState.acOn
        binding.tvAcStatus.text = if (uiState.acOn) "制冷 · 自动风" else "已关闭"
        binding.tvAcTargetTemp.text = "${uiState.acTargetTemp}°C"
        binding.tvAcTargetTemp.setTextColor(
            ContextCompat.getColor(
                this,
                if (uiState.acOn) R.color.text_primary else R.color.text_tertiary
            )
        )
        binding.btnAcMinus.alpha = if (uiState.acOn) 1.0f else 0.5f
        binding.btnAcPlus.alpha = if (uiState.acOn) 1.0f else 0.5f

        // 5. 电动窗帘卡片
        val curtainActive = uiState.curtainState != CurtainState.CLOSED
        binding.cardCurtain.setBackgroundResource(
            if (curtainActive) R.drawable.bg_device_card_on else R.drawable.bg_device_card_off
        )
        applyIconBadgeStyle(
            imageView = binding.ivCurtainIcon,
            active = curtainActive,
            activeIconColor = R.color.curtain_accent,
            activeBadgeColor = R.color.curtain_accent_soft
        )
        binding.tvCurtainStatus.text = "当前：${uiState.curtainState.label}"
        styleSegmentButton(binding.btnCurtainOpen, uiState.curtainState == CurtainState.OPEN)
        styleSegmentButton(binding.btnCurtainPause, uiState.curtainState == CurtainState.PAUSED)
        styleSegmentButton(binding.btnCurtainClose, uiState.curtainState == CurtainState.CLOSED)

        // 6. 空气净化器卡片
        binding.cardPurifier.setBackgroundResource(
            if (uiState.purifierOn) R.drawable.bg_device_card_on else R.drawable.bg_device_card_off
        )
        applyIconBadgeStyle(
            imageView = binding.ivPurifierIcon,
            active = uiState.purifierOn,
            activeIconColor = R.color.purifier_accent,
            activeBadgeColor = R.color.purifier_accent_soft
        )
        binding.switchPurifier.isChecked = uiState.purifierOn
        binding.tvPurifierStatus.text = if (uiState.purifierOn) "${uiState.purifierGear.label} · 运行中" else "已关闭"
        styleSegmentButton(binding.btnPurifierSleep, uiState.purifierOn && uiState.purifierGear == PurifierGear.SLEEP)
        styleSegmentButton(binding.btnPurifierAuto, uiState.purifierOn && uiState.purifierGear == PurifierGear.AUTO)
        styleSegmentButton(binding.btnPurifierTurbo, uiState.purifierOn && uiState.purifierGear == PurifierGear.TURBO)

        // 7. 底部全局总控栏
        binding.tvMasterSummary.text = if (uiState.activeDeviceCount > 0) {
            "${uiState.activeDeviceCount} 台设备运行中"
        } else {
            "全部设备已待机"
        }
        if (uiState.isAnyDeviceActive) {
            binding.btnMasterPower.text = "一键全关"
            binding.btnMasterPower.setBackgroundResource(R.drawable.bg_btn_master_off)
        } else {
            binding.btnMasterPower.text = "一键全开"
            binding.btnMasterPower.setBackgroundResource(R.drawable.bg_btn_master_on)
        }

        isRendering = false
    }

    private fun applyIconBadgeStyle(
        imageView: ImageView,
        active: Boolean,
        @ColorRes activeIconColor: Int,
        @ColorRes activeBadgeColor: Int
    ) {
        val iconColor = ContextCompat.getColor(this, if (active) activeIconColor else R.color.icon_inactive)
        val badgeColor = ContextCompat.getColor(this, if (active) activeBadgeColor else R.color.icon_badge_inactive)
        ImageViewCompat.setImageTintList(imageView, ColorStateList.valueOf(iconColor))
        ViewCompat.setBackgroundTintList(imageView, ColorStateList.valueOf(badgeColor))
    }

    private fun styleSegmentButton(button: TextView, selected: Boolean) {
        if (selected) {
            button.setBackgroundResource(R.drawable.bg_segment_active)
            button.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
            button.setTypeface(null, Typeface.BOLD)
        } else {
            button.background = null
            button.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            button.setTypeface(null, Typeface.NORMAL)
        }
    }

    private class SceneAdapter(
        private val items: List<SceneItem>,
        private val onSceneClick: (SceneItem) -> Unit
    ) : RecyclerView.Adapter<SceneAdapter.SceneViewHolder>() {

        private var selectedScene: SceneType? = SceneType.HOME

        fun updateSelectedScene(scene: SceneType?) {
            if (selectedScene == scene) return
            selectedScene = scene
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SceneViewHolder {
            val binding = ItemSceneBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return SceneViewHolder(binding)
        }

        override fun onBindViewHolder(holder: SceneViewHolder, position: Int) {
            holder.bind(items[position], items[position].type == selectedScene)
        }

        override fun getItemCount(): Int = items.size

        inner class SceneViewHolder(
            private val itemBinding: ItemSceneBinding
        ) : RecyclerView.ViewHolder(itemBinding.root) {

            fun bind(item: SceneItem, isSelected: Boolean) {
                val context = itemBinding.root.context
                itemBinding.ivSceneIcon.setImageResource(item.iconRes)
                itemBinding.tvSceneTitle.text = item.title
                itemBinding.tvSceneSubtitle.text = item.subtitle

                if (isSelected) {
                    itemBinding.rootSceneCard.setBackgroundResource(R.drawable.bg_scene_selected)
                    itemBinding.tvSceneTitle.setTextColor(ContextCompat.getColor(context, R.color.text_on_dark))
                    itemBinding.tvSceneSubtitle.setTextColor(ContextCompat.getColor(context, R.color.text_on_dark_muted))
                    ImageViewCompat.setImageTintList(
                        itemBinding.ivSceneIcon,
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_on_dark))
                    )
                } else {
                    itemBinding.rootSceneCard.setBackgroundResource(R.drawable.bg_scene_unselected)
                    itemBinding.tvSceneTitle.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    itemBinding.tvSceneSubtitle.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    ImageViewCompat.setImageTintList(
                        itemBinding.ivSceneIcon,
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_primary))
                    )
                }

                itemBinding.rootSceneCard.setOnClickListener {
                    onSceneClick(item)
                }
            }
        }
    }

    companion object {
        private const val MIN_AC_TEMP = 16
        private const val MAX_AC_TEMP = 30
    }
}
```

> 使用说明：请确保模块级 `build.gradle(.kts)` 中已启用 `buildFeatures { viewBinding = true }`，并包含标准依赖 `androidx.appcompat:appcompat`、`androidx.constraintlayout:constraintlayout`、`androidx.recyclerview:recyclerview` 与 `androidx.core:core-ktx`。