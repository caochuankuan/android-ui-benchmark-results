以下为严格还原设计图的完整 Android XML 布局与 Kotlin 实现代码（已包含配色、圆角分段容器、自定义进度条、矢量封面与图标、支持滚动的层级结构、可展开播放队列 `RecyclerView` 及完整 Mock 数据）。

> **提示**：如放入已有项目，请将 `MainActivity.kt` 顶部的 `package com.example.nowplaying` 替换为你的实际包名，并在模块 `build.gradle.kts` 中开启 `buildFeatures { viewBinding = true }`。

---

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 主背景与基础色 -->
    <color name="bg_player_mint">#86D2B4</color>
    <color name="bg_player_mint_deep">#72BC9E</color>

    <!-- 表面色与分段按钮底色 -->
    <color name="surface_top_pill">#CBE9DC</color>
    <color name="surface_top_segment">#CDE8DC</color>
    <color name="surface_action_segment">#D5ECE2</color>
    <color name="surface_bottom_bar_outer">#E8F3EE</color>
    <color name="surface_bottom_segment">#D6E2DD</color>
    <color name="surface_bottom_segment_active">#B8D9CC</color>
    <color name="surface_queue_card">#BCE6D4</color>
    <color name="surface_queue_item_active">#D5ECE2</color>

    <!-- 文字与图标前景色 -->
    <color name="text_primary_forest">#0A4A33</color>
    <color name="text_secondary_forest">#195943</color>
    <color name="text_badge_lossless">#16533D</color>
    <color name="icon_dark_forest">#0D4933</color>
    <color name="icon_bottom_charcoal">#0B1F20</color>
    <color name="icon_pause_navy">#081D24</color>
    <color name="icon_white">#FFFFFF</color>
    <color name="icon_favorite_active">#C94A6A</color>

    <!-- 控制按钮与进度条 -->
    <color name="btn_skip_emerald">#0B573E</color>
    <color name="btn_play_pause_periwinkle">#BFD5F2</color>
    <color name="seekbar_active">#005A40</color>
    <color name="seekbar_inactive">#63AE93</color>

    <!-- 按压波纹与分割线 -->
    <color name="ripple_dark_mint">#330A4A33</color>
    <color name="ripple_light">#40FFFFFF</color>
    <color name="divider_subtle">#260A4A33</color>

    <!-- 封面阴影与底色 -->
    <color name="cover_placeholder_bg">#2F4F44</color>
</resources>
```

---

### `res/drawable/bg_circle_light_mint.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/surface_top_pill" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_segment_left.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_top_segment" />
            <corners
                android:bottomLeftRadius="22dp"
                android:bottomRightRadius="6dp"
                android:topLeftRadius="22dp"
                android:topRightRadius="6dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_segment_right.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_top_segment" />
            <corners
                android:bottomLeftRadius="6dp"
                android:bottomRightRadius="22dp"
                android:topLeftRadius="6dp"
                android:topRightRadius="22dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_action_segment_left.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_action_segment" />
            <corners
                android:bottomLeftRadius="22dp"
                android:bottomRightRadius="6dp"
                android:topLeftRadius="22dp"
                android:topRightRadius="6dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_action_segment_right.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_action_segment" />
            <corners
                android:bottomLeftRadius="6dp"
                android:bottomRightRadius="22dp"
                android:topLeftRadius="6dp"
                android:topRightRadius="22dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_badge_lossless.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_player_mint_deep" />
    <corners android:radius="12dp" />
</shape>
```

---

### `res/drawable/bg_btn_skip.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_light">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/btn_skip_emerald" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_btn_play_pause.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/btn_play_pause_periwinkle" />
            <corners android:radius="26dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_bottom_bar_container.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_bottom_bar_outer" />
    <corners android:radius="32dp" />
</shape>
```

---

### `res/drawable/bg_bottom_segment_left.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_bottom_segment" />
            <corners
                android:bottomLeftRadius="24dp"
                android:bottomRightRadius="6dp"
                android:topLeftRadius="24dp"
                android:topRightRadius="6dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_bottom_segment_center.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_bottom_segment" />
            <corners android:radius="6dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_bottom_segment_right.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_bottom_segment" />
            <corners
                android:bottomLeftRadius="6dp"
                android:bottomRightRadius="24dp"
                android:topLeftRadius="6dp"
                android:topRightRadius="24dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_queue_panel.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_queue_card" />
    <corners android:radius="24dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider_subtle" />
</shape>
```

---

### `res/drawable/bg_queue_item_selected.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_queue_item_active" />
            <corners android:radius="16dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_queue_item_normal.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark_mint">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@android:color/transparent" />
            <corners android:radius="16dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/seekbar_progress.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@android:id/background"
        android:gravity="center_vertical">
        <shape android:shape="rectangle">
            <size android:height="4dp" />
            <solid android:color="@color/seekbar_inactive" />
            <corners android:radius="2dp" />
        </shape>
    </item>
    <item
        android:id="@android:id/progress"
        android:gravity="center_vertical">
        <clip>
            <shape android:shape="rectangle">
                <size android:height="4dp" />
                <solid android:color="@color/seekbar_active" />
                <corners android:radius="2dp" />
            </shape>
        </clip>
    </item>
</layer-list>
```

---

### `res/drawable/seekbar_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="16dp"
        android:height="16dp" />
    <solid android:color="@color/seekbar_active" />
</shape>
```

---

### `res/drawable/ic_chevron_down.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M7,9.5L12,14.5L17,9.5"
        android:strokeColor="@color/icon_dark_forest"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

---

### `res/drawable/ic_devices_cast.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M6,4h7c1.1,0 2,0.9 2,2v12c0,1.1 -0.9,2 -2,2H6c-1.1,0 -2,-0.9 -2,-2V6C4,4.9 4.9,4 6,4z"
        android:strokeColor="@color/icon_dark_forest"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
    <path
        android:fillColor="@color/icon_dark_forest"
        android:pathData="M9.5,14.5m-1.5,0a1.5,1.5 0,1 1,3 0a1.5,1.5 0,1 1,-3 0" />
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M18,9.5c1.1,1.3 1.1,3.7 0,5"
        android:strokeColor="@color/icon_dark_forest"
        android:strokeLineCap="round"
        android:strokeWidth="1.8" />
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M20.5,7.2c1.9,2.6 1.9,7 0,9.6"
        android:strokeColor="@color/icon_dark_forest"
        android:strokeLineCap="round"
        android:strokeWidth="1.8" />
</vector>
```

---

### `res/drawable/ic_queue_music.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark_forest"
        android:pathData="M15,6H3v2h12V6zM15,10H3v2h12V10zM3,16h8v-2H3V16zM17,6v8.18C16.69,14.07 16.35,14 16,14c-1.66,0 -3,1.34 -3,3s1.34,3 3,3s3,-1.34 3,-3V8h3V6H17z" />
</vector>
```

---

### `res/drawable/ic_lyrics.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M14,4H6C4.9,4 4,4.9 4,6v13l3,-3h7c1.1,0 2,-0.9 2,-2v-2"
        android:strokeColor="@color/icon_dark_forest"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.8" />
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M7.5,8.5h5M7.5,12h4"
        android:strokeColor="@color/icon_dark_forest"
        android:strokeLineCap="round"
        android:strokeWidth="1.8" />
    <path
        android:fillColor="@color/icon_dark_forest"
        android:pathData="M18,4v5.2c-0.3,-0.1 -0.6,-0.2 -1,-0.2c-1.4,0 -2.5,1.1 -2.5,2.5S15.6,14 17,14s2.5,-1.1 2.5,-2.5V6H22V4H18z" />
</vector>
```

---

### `res/drawable/ic_more_vert.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark_forest"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

---

### `res/drawable/ic_skip_previous.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_white"
        android:pathData="M6,6h2.2v12H6zM10,12l8.5,6V6z" />
</vector>
```

---

### `res/drawable/ic_skip_next.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_white"
        android:pathData="M5.5,18l8.5,-6L5.5,6v12zM15.8,6v12H18V6h-2.2z" />
</vector>
```

---

### `res/drawable/ic_pause.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_pause_navy"
        android:pathData="M7.5,5.5h3.2c0.4,0 0.8,0.4 0.8,0.8v11.4c0,0.4 -0.4,0.8 -0.8,0.8H7.5c-0.4,0 -0.8,-0.4 -0.8,-0.8V6.3c0,-0.4 0.4,-0.8 0.8,-0.8zM13.3,5.5h3.2c0.4,0 0.8,0.4 0.8,0.8v11.4c0,0.4 -0.4,0.8 -0.8,0.8h-3.2c-0.4,0 -0.8,-0.4 -0.8,-0.8V6.3c0,-0.4 0.4,-0.8 0.8,-0.8z" />
</vector>
```

---

### `res/drawable/ic_play.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_pause_navy"
        android:pathData="M8,5.14v13.72L18.5,12z" />
</vector>
```

---

### `res/drawable/ic_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M16,4h4v4M4,18l5.5,-5.5M14.5,7.5L20,4M16,20h4v-4M4,6l16,12"
        android:strokeColor="@color/icon_bottom_charcoal"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.9" />
</vector>
```

---

### `res/drawable/ic_repeat.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M17,2l4,4 -4,4M3,11V9c0,-1.7 1.3,-3 3,-3h15M7,22l-4,-4 4,-4M21,13v2c0,1.7 -1.3,3 -3,3H3"
        android:strokeColor="@color/icon_bottom_charcoal"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.9" />
</vector>
```

---

### `res/drawable/ic_favorite_border.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M12,20.2C12,20.2 4,14.8 4,9.2C4,6.4 6.2,4.2 8.8,4.2c1.5,0 2.8,0.8 3.2,1.9c0.4,-1.1 1.7,-1.9 3.2,-1.9C17.8,4.2 20,6.4 20,9.2C20,14.8 12,20.2 12,20.2z"
        android:strokeColor="@color/icon_bottom_charcoal"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.9" />
</vector>
```

---

### `res/drawable/ic_favorite_filled.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_favorite_active"
        android:pathData="M12,20.5C12,20.5 3.8,14.9 3.8,9.1C3.8,6.2 6.1,4 8.8,4c1.6,0 2.9,0.8 3.2,2c0.3,-1.2 1.6,-2 3.2,-2C17.9,4 20.2,6.2 20.2,9.1C20.2,14.9 12,20.5 12,20.5z" />
</vector>
```

---

### `res/drawable/img_album_husn.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="320dp"
    android:height="320dp"
    android:viewportWidth="320"
    android:viewportHeight="320">
    <!-- 背景渐变 -->
    <path android:pathData="M0,0h320v320H0z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:endX="160"
                android:endY="320"
                android:startX="160"
                android:startY="0"
                android:type="linear">
                <item
                    android:color="#749C8C"
                    android:offset="0" />
                <item
                    android:color="#4A6B5F"
                    android:offset="0.58" />
                <item
                    android:color="#22362F"
                    android:offset="1" />
            </gradient>
        </aapt:attr>
    </path>

    <!-- 远景地平线与反光水面 -->
    <path
        android:fillColor="#273D35"
        android:pathData="M0,210 Q160,198 320,212 L320,320 L0,320 Z" />
    <path
        android:fillColor="#48685B"
        android:pathData="M0,224 Q160,218 320,226 L320,262 Q160,256 0,264 Z" />

    <!-- 左侧小屋 -->
    <path
        android:fillColor="#4F7467"
        android:pathData="M0,152 L44,122 L88,152 L88,205 L0,205 Z" />
    <path
        android:fillColor="#82A99A"
        android:pathData="M0,148 L44,120 L88,148 L76,154 L44,132 L0,158 Z" />
    <path
        android:fillColor="#0E1714"
        android:pathData="M42,162 C55,154 70,162 66,176 C62,188 46,188 40,176 Z" />

    <!-- 左侧云朵树冠 -->
    <path
        android:fillColor="#557D6E"
        android:pathData="M18,74 C12,56 38,44 52,58 C68,48 84,66 72,82 C80,96 62,110 44,102 C28,110 10,92 18,74 Z" />
    <path
        android:fillColor="#0B1310"
        android:pathData="M34,68 C46,64 58,72 52,82 C44,86 30,80 34,68 Z" />

    <!-- 右侧大树 -->
    <path
        android:fillColor="#416357"
        android:pathData="M244,116 L266,116 L272,226 L238,226 Z" />
    <path
        android:fillColor="#6A9484"
        android:pathData="M168,26 C188,6 226,12 242,32 C268,14 316,28 320,66 L320,136 C284,142 246,128 228,108 C204,114 178,94 188,70 C166,64 156,40 168,26 Z" />
    <path
        android:fillColor="#09110E"
        android:pathData="M224,42 C248,36 278,52 272,78 C266,94 234,92 222,74 C214,62 214,46 224,42 Z" />
    <path
        android:fillColor="#0B1310"
        android:pathData="M250,152 C260,150 264,174 256,184 C248,186 244,162 250,152 Z" />

    <!-- 中心拥抱人物剪影（绿衣人 + 粉裙女孩） -->
    <path
        android:fillColor="#4C7365"
        android:pathData="M156,82 C164,82 170,89 170,98 C170,104 166,109 166,114 L174,146 L172,216 L160,216 L158,164 L152,216 L142,216 L146,136 L144,102 C144,89 149,82 156,82 Z" />
    <path
        android:fillColor="#E981A0"
        android:pathData="M148,102 C154,102 159,108 158,116 C157,122 152,126 154,138 L162,166 L124,166 L138,138 C134,128 136,114 142,106 Z" />
    <path
        android:fillColor="#F49CB5"
        android:pathData="M138,166 L148,166 L152,218 L142,218 Z" />
    <path
        android:fillColor="#D8698A"
        android:pathData="M130,166 L140,166 L142,216 L133,216 Z" />

    <!-- 水面投影 -->
    <path
        android:fillColor="#66F49CB5"
        android:pathData="M134,218 L158,218 L152,262 L138,262 Z" />
</vector>
```

---

### `res/drawable/img_album_gul.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="120dp"
    android:height="120dp"
    android:viewportWidth="120"
    android:viewportHeight="120">
    <path android:pathData="M0,0h120v120H0z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:endX="120"
                android:endY="120"
                android:startX="0"
                android:startY="0"
                android:type="linear">
                <item
                    android:color="#E2A48B"
                    android:offset="0" />
                <item
                    android:color="#9C5D4B"
                    android:offset="1" />
            </gradient>
        </aapt:attr>
    </path>
    <path
        android:fillColor="#F5D3C4"
        android:pathData="M60,30 A30,30 0 1,0 60.1,30 Z" />
    <path
        android:fillColor="#6E3B2F"
        android:pathData="M0,84 Q42,66 120,88 L120,120 L0,120 Z" />
</vector>
```

---

### `res/drawable/img_album_baarishein.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="120dp"
    android:height="120dp"
    android:viewportWidth="120"
    android:viewportHeight="120">
    <path android:pathData="M0,0h120v120H0z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:endX="120"
                android:endY="120"
                android:startX="0"
                android:startY="0"
                android:type="linear">
                <item
                    android:color="#8AB4D0"
                    android:offset="0" />
                <item
                    android:color="#395B75"
                    android:offset="1" />
            </gradient>
        </aapt:attr>
    </path>
    <path
        android:fillColor="#66FFFFFF"
        android:pathData="M30,26 L22,52 M56,20 L48,46 M84,30 L76,56 M42,60 L34,86 M74,64 L66,90"
        android:strokeColor="#B8DDF5"
        android:strokeLineCap="round"
        android:strokeWidth="3" />
</vector>
```

---

### `res/layout/item_queue_track.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/containerQueueItem"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginVertical="3dp"
    android:background="@drawable/bg_queue_item_normal"
    android:clickable="true"
    android:focusable="true"
    android:paddingHorizontal="12dp"
    android:paddingVertical="10dp">

    <androidx.cardview.widget.CardView
        android:id="@+id/cardItemCover"
        android:layout_width="46dp"
        android:layout_height="46dp"
        app:cardBackgroundColor="@color/cover_placeholder_bg"
        app:cardCornerRadius="12dp"
        app:cardElevation="0dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/ivItemCover"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:contentDescription="@string/app_name"
            android:scaleType="centerCrop"
            tools:src="@drawable/img_album_husn" />
    </androidx.cardview.widget.CardView>

    <TextView
        android:id="@+id/tvItemTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_marginEnd="8dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:maxLines="1"
        android:textColor="@color/text_primary_forest"
        android:textSize="15sp"
        app:layout_constraintBottom_toTopOf="@id/tvItemArtist"
        app:layout_constraintEnd_toStartOf="@id/tvItemDuration"
        app:layout_constraintStart_toEndOf="@id/cardItemCover"
        app:layout_constraintTop_toTopOf="@id/cardItemCover"
        app:layout_constraintVertical_chainStyle="packed"
        tools:text="Husn" />

    <TextView
        android:id="@+id/tvItemArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary_forest"
        android:textSize="13sp"
        app:layout_constraintBottom_toBottomOf="@id/cardItemCover"
        app:layout_constraintEnd_toEndOf="@id/tvItemTitle"
        app:layout_constraintStart_toStartOf="@id/tvItemTitle"
        app:layout_constraintTop_toBottomOf="@id/tvItemTitle"
        tools:text="Anuv Jain · HI-RES LOSSLESS" />

    <TextView
        android:id="@+id/tvItemDuration"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:fontFamily="sans-serif-medium"
        android:textColor="@color/text_secondary_forest"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="03:37" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/scrollRoot"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_player_mint"
    android:clipToPadding="false"
    android:fillViewport="true"
    android:overScrollMode="ifContentScrolls"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/constraintPlayerRoot"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingHorizontal="20dp"
        android:paddingTop="14dp"
        android:paddingBottom="24dp">

        <!-- 顶部导航栏：下拉按钮 + Now Playing + 设备/队列分段胶囊 -->
        <ImageButton
            android:id="@+id/btnCollapse"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:background="@drawable/bg_circle_light_mint"
            android:contentDescription="Collapse player"
            android:padding="10dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_chevron_down"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvHeaderTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginEnd="12dp"
            android:fontFamily="sans-serif-medium"
            android:text="Now Playing"
            android:textColor="@color/text_primary_forest"
            android:textSize="18sp"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toStartOf="@id/btnDevices"
            app:layout_constraintStart_toEndOf="@id/btnCollapse"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <ImageButton
            android:id="@+id/btnDevices"
            android:layout_width="48dp"
            android:layout_height="44dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_segment_left"
            android:contentDescription="Output devices"
            android:padding="11dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_devices_cast"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toStartOf="@id/btnQueue"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <ImageButton
            android:id="@+id/btnQueue"
            android:layout_width="48dp"
            android:layout_height="44dp"
            android:background="@drawable/bg_segment_right"
            android:contentDescription="Playing queue"
            android:padding="11dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_queue_music"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <!-- 专辑封面卡片 (1:1 正方形 + 24dp 圆角) -->
        <androidx.cardview.widget.CardView
            android:id="@+id/cardAlbumCover"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:layout_marginTop="24dp"
            app:cardBackgroundColor="@color/cover_placeholder_bg"
            app:cardCornerRadius="24dp"
            app:cardElevation="4dp"
            app:layout_constraintDimensionRatio="1:1"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btnCollapse">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent">

                <ImageView
                    android:id="@+id/ivAlbumCover"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:contentDescription="Album artwork"
                    android:scaleType="centerCrop"
                    android:src="@drawable/img_album_husn"
                    tools:src="@drawable/img_album_husn" />

                <!-- 还原封面上的 H U S N 与 ANUV JAIN 排印装饰 -->
                <TextView
                    android:id="@+id/tvCoverTitleOverlay"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="34dp"
                    android:fontFamily="serif"
                    android:letterSpacing="0.42"
                    android:text="HUSN"
                    android:textColor="#EBF3EF"
                    android:textSize="17sp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    tools:text="HUSN" />

                <TextView
                    android:id="@+id/tvCoverArtistOverlay"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="20dp"
                    android:fontFamily="serif"
                    android:letterSpacing="0.24"
                    android:text="ANUV JAIN"
                    android:textColor="#D5E3DC"
                    android:textSize="11sp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    tools:text="ANUV JAIN" />

            </androidx.constraintlayout.widget.ConstraintLayout>
        </androidx.cardview.widget.CardView>

        <!-- 歌曲信息与歌词/更多分段按钮 -->
        <TextView
            android:id="@+id/tvTrackTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="28dp"
            android:layout_marginEnd="12dp"
            android:ellipsize="end"
            android:fontFamily="sans-serif-medium"
            android:maxLines="1"
            android:text="Husn"
            android:textColor="@color/text_primary_forest"
            android:textSize="25sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toStartOf="@id/btnLyrics"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardAlbumCover"
            tools:text="Husn" />

        <TextView
            android:id="@+id/tvTrackArtist"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:layout_marginEnd="12dp"
            android:ellipsize="end"
            android:maxLines="1"
            android:text="Anuv Jain"
            android:textColor="@color/text_secondary_forest"
            android:textSize="16sp"
            app:layout_constraintEnd_toStartOf="@id/btnLyrics"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvTrackTitle"
            tools:text="Anuv Jain" />

        <ImageButton
            android:id="@+id/btnLyrics"
            android:layout_width="48dp"
            android:layout_height="44dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_action_segment_left"
            android:contentDescription="Show lyrics"
            android:padding="11dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_lyrics"
            app:layout_constraintBottom_toBottomOf="@id/tvTrackArtist"
            app:layout_constraintEnd_toStartOf="@id/btnMore"
            app:layout_constraintTop_toTopOf="@id/tvTrackTitle" />

        <ImageButton
            android:id="@+id/btnMore"
            android:layout_width="48dp"
            android:layout_height="44dp"
            android:background="@drawable/bg_action_segment_right"
            android:contentDescription="More options"
            android:padding="11dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_more_vert"
            app:layout_constraintBottom_toBottomOf="@id/btnLyrics"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/btnLyrics" />

        <!-- 播放进度条 -->
        <SeekBar
            android:id="@+id/seekBarProgress"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="20dp"
            android:max="217"
            android:paddingStart="8dp"
            android:paddingEnd="8dp"
            android:progress="4"
            android:progressDrawable="@drawable/seekbar_progress"
            android:splitTrack="false"
            android:thumb="@drawable/seekbar_thumb"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvTrackArtist"
            tools:progress="4" />

        <!-- 时间与无损音质标签行 -->
        <TextView
            android:id="@+id/tvCurrentTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:fontFamily="sans-serif-medium"
            android:text="00:04"
            android:textColor="@color/text_primary_forest"
            android:textSize="12sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/seekBarProgress"
            tools:text="00:04" />

        <TextView
            android:id="@+id/tvAudioQualityBadge"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_badge_lossless"
            android:fontFamily="sans-serif-medium"
            android:letterSpacing="0.06"
            android:paddingHorizontal="12dp"
            android:paddingVertical="4dp"
            android:text="HI-RES LOSSLESS"
            android:textAllCaps="true"
            android:textColor="@color/text_badge_lossless"
            android:textSize="11sp"
            app:layout_constraintBottom_toBottomOf="@id/tvCurrentTime"
            app:layout_constraintEnd_toStartOf="@id/tvTotalTime"
            app:layout_constraintStart_toEndOf="@id/tvCurrentTime"
            app:layout_constraintTop_toTopOf="@id/tvCurrentTime"
            tools:text="HI-RES LOSSLESS" />

        <TextView
            android:id="@+id/tvTotalTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif-medium"
            android:text="03:37"
            android:textColor="@color/text_primary_forest"
            android:textSize="12sp"
            app:layout_constraintBottom_toBottomOf="@id/tvCurrentTime"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvCurrentTime"
            tools:text="03:37" />

        <!-- 主控播放按钮区：上一首（圆） / 暂停-播放（圆角矩形） / 下一首（圆） -->
        <ImageButton
            android:id="@+id/btnPrevious"
            android:layout_width="82dp"
            android:layout_height="82dp"
            android:layout_marginTop="24dp"
            android:layout_marginEnd="12dp"
            android:background="@drawable/bg_btn_skip"
            android:contentDescription="Previous track"
            android:scaleType="centerInside"
            android:src="@drawable/ic_skip_previous"
            app:layout_constraintEnd_toStartOf="@id/btnPlayPause"
            app:layout_constraintHorizontal_chainStyle="packed"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvAudioQualityBadge" />

        <ImageButton
            android:id="@+id/btnPlayPause"
            android:layout_width="92dp"
            android:layout_height="82dp"
            android:background="@drawable/bg_btn_play_pause"
            android:contentDescription="Play or pause"
            android:scaleType="centerInside"
            android:src="@drawable/ic_pause"
            app:layout_constraintBottom_toBottomOf="@id/btnPrevious"
            app:layout_constraintEnd_toStartOf="@id/btnNext"
            app:layout_constraintStart_toEndOf="@id/btnPrevious"
            app:layout_constraintTop_toTopOf="@id/btnPrevious" />

        <ImageButton
            android:id="@+id/btnNext"
            android:layout_width="82dp"
            android:layout_height="82dp"
            android:layout_marginStart="12dp"
            android:background="@drawable/bg_btn_skip"
            android:contentDescription="Next track"
            android:scaleType="centerInside"
            android:src="@drawable/ic_skip_next"
            app:layout_constraintBottom_toBottomOf="@id/btnPrevious"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toEndOf="@id/btnPlayPause"
            app:layout_constraintTop_toTopOf="@id/btnPrevious" />

        <!-- 底部三段式工具胶囊（随机 / 循环 / 喜欢） -->
        <LinearLayout
            android:id="@+id/layoutBottomSegmentBar"
            android:layout_width="276dp"
            android:layout_height="60dp"
            android:layout_marginTop="26dp"
            android:background="@drawable/bg_bottom_bar_container"
            android:gravity="center"
            android:orientation="horizontal"
            android:padding="6dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btnPlayPause">

            <ImageButton
                android:id="@+id/btnShuffle"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_marginEnd="4dp"
                android:layout_weight="1"
                android:background="@drawable/bg_bottom_segment_left"
                android:contentDescription="Shuffle"
                android:padding="12dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_shuffle" />

            <ImageButton
                android:id="@+id/btnRepeat"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_marginEnd="4dp"
                android:layout_weight="1"
                android:background="@drawable/bg_bottom_segment_center"
                android:contentDescription="Repeat"
                android:padding="12dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_repeat" />

            <ImageButton
                android:id="@+id/btnFavorite"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:background="@drawable/bg_bottom_segment_right"
                android:contentDescription="Favorite"
                android:padding="12dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_favorite_border" />
        </LinearLayout>

        <!-- 可展开的播放队列卡片（点击右上角队列按钮显示/隐藏并支持滚动） -->
        <LinearLayout
            android:id="@+id/layoutQueueContainer"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="20dp"
            android:background="@drawable/bg_queue_panel"
            android:orientation="vertical"
            android:padding="16dp"
            android:visibility="gone"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/layoutBottomSegmentBar"
            tools:visibility="gone">

            <TextView
                android:id="@+id/tvQueueHeader"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginBottom="8dp"
                android:fontFamily="sans-serif-medium"
                android:text="Up Next"
                android:textColor="@color/text_primary_forest"
                android:textSize="15sp" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvQueue"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:nestedScrollingEnabled="false"
                tools:itemCount="3"
                tools:listitem="@layout/item_queue_track" />
        </LinearLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

### `MainActivity.kt`
```kotlin
package com.example.nowplaying

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nowplaying.databinding.ActivityMainBinding
import com.example.nowplaying.databinding.ItemQueueTrackBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var queueAdapter: QueueAdapter

    private val handler = Handler(Looper.getMainLooper())

    private val playlist = mutableListOf(
        TrackItem(
            id = 1L,
            title = "Husn",
            artist = "Anuv Jain",
            coverTitleOverlay = "HUSN",
            coverArtistOverlay = "ANUV JAIN",
            qualityBadge = "HI-RES LOSSLESS",
            durationSeconds = 217,
            initialProgressSeconds = 4,
            coverResId = R.drawable.img_album_husn,
            isFavorite = false
        ),
        TrackItem(
            id = 2L,
            title = "Gul",
            artist = "Anuv Jain",
            coverTitleOverlay = "GUL",
            coverArtistOverlay = "ANUV JAIN",
            qualityBadge = "LOSSLESS 24-BIT",
            durationSeconds = 205,
            initialProgressSeconds = 0,
            coverResId = R.drawable.img_album_gul,
            isFavorite = true
        ),
        TrackItem(
            id = 3L,
            title = "Baarishein",
            artist = "Anuv Jain",
            coverTitleOverlay = "BAARISHEIN",
            coverArtistOverlay = "ANUV JAIN",
            qualityBadge = "HI-RES LOSSLESS",
            durationSeconds = 207,
            initialProgressSeconds = 0,
            coverResId = R.drawable.img_album_baarishein,
            isFavorite = false
        ),
        TrackItem(
            id = 4L,
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            coverTitleOverlay = "ALAG AASMAAN",
            coverArtistOverlay = "ANUV JAIN",
            qualityBadge = "FLAC 96kHz",
            durationSeconds = 213,
            initialProgressSeconds = 0,
            coverResId = R.drawable.img_album_husn,
            isFavorite = false
        )
    )

    private var currentTrackIndex = 0
    private var currentSeconds = 4
    private var isPlaying = true
    private var isShuffleEnabled = false
    private var isRepeatEnabled = false
    private var isQueueExpanded = false

    private val progressTicker = object : Runnable {
        override fun run() {
            if (!isPlaying) return
            val track = playlist[currentTrackIndex]
            if (currentSeconds < track.durationSeconds) {
                currentSeconds++
                binding.seekBarProgress.progress = currentSeconds
                binding.tvCurrentTime.text = formatDuration(currentSeconds)
                handler.postDelayed(this, 1000L)
            } else {
                if (isRepeatEnabled) {
                    currentSeconds = 0
                    binding.seekBarProgress.progress = 0
                    binding.tvCurrentTime.text = formatDuration(0)
                    handler.postDelayed(this, 1000L)
                } else {
                    playNextTrack()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBarColor()
        setupQueueRecyclerView()
        bindCurrentTrack(useInitialProgress = true)
        setupClickListeners()
        setupSeekBarListener()

        if (isPlaying) {
            startTicker()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(progressTicker)
    }

    private fun setupStatusBarColor() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_player_mint)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.bg_player_mint)
    }

    private fun setupQueueRecyclerView() {
        queueAdapter = QueueAdapter(
            tracks = playlist,
            selectedIndex = currentTrackIndex,
            onTrackSelected = { selectedPosition ->
                currentTrackIndex = selectedPosition
                bindCurrentTrack(useInitialProgress = false)
                isPlaying = true
                updatePlayPauseIcon()
                startTicker()
            }
        )
        binding.rvQueue.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = queueAdapter
        }
    }

    private fun bindCurrentTrack(useInitialProgress: Boolean) {
        val track = playlist[currentTrackIndex]
        currentSeconds = if (useInitialProgress) track.initialProgressSeconds else 0

        binding.ivAlbumCover.setImageResource(track.coverResId)
        binding.tvCoverTitleOverlay.text = track.coverTitleOverlay
        binding.tvCoverArtistOverlay.text = track.coverArtistOverlay
        binding.tvTrackTitle.text = track.title
        binding.tvTrackArtist.text = track.artist
        binding.tvAudioQualityBadge.text = track.qualityBadge
        binding.tvTotalTime.text = formatDuration(track.durationSeconds)
        binding.tvCurrentTime.text = formatDuration(currentSeconds)

        binding.seekBarProgress.max = track.durationSeconds
        binding.seekBarProgress.progress = currentSeconds

        updateFavoriteIcon(track.isFavorite)
        updatePlayPauseIcon()
        queueAdapter.updateSelectedIndex(currentTrackIndex)
    }

    private fun setupClickListeners() {
        binding.btnCollapse.setOnClickListener {
            Toast.makeText(this, "已最小化播放器", Toast.LENGTH_SHORT).show()
        }

        binding.btnDevices.setOnClickListener {
            Toast.makeText(this, "当前输出：本机扬声器（Hi-Res Audio）", Toast.LENGTH_SHORT).show()
        }

        binding.btnQueue.setOnClickListener {
            isQueueExpanded = !isQueueExpanded
            binding.layoutQueueContainer.visibility = if (isQueueExpanded) View.VISIBLE else View.GONE
            if (isQueueExpanded) {
                binding.scrollRoot.post {
                    binding.scrollRoot.smoothScrollTo(0, binding.layoutQueueContainer.top)
                }
            }
        }

        binding.btnLyrics.setOnClickListener {
            val track = playlist[currentTrackIndex]
            Toast.makeText(this, "正在查看《${track.title}》歌词", Toast.LENGTH_SHORT).show()
        }

        binding.btnMore.setOnClickListener {
            val track = playlist[currentTrackIndex]
            Toast.makeText(this, "《${track.title}》 · ${track.qualityBadge}", Toast.LENGTH_SHORT).show()
        }

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayPauseIcon()
            if (isPlaying) {
                startTicker()
            } else {
                handler.removeCallbacks(progressTicker)
            }
        }

        binding.btnPrevious.setOnClickListener {
            if (currentSeconds > 5) {
                currentSeconds = 0
                binding.seekBarProgress.progress = 0
                binding.tvCurrentTime.text = formatDuration(0)
            } else {
                playPreviousTrack()
            }
        }

        binding.btnNext.setOnClickListener {
            playNextTrack()
        }

        binding.btnShuffle.setOnClickListener {
            isShuffleEnabled = !isShuffleEnabled
            binding.btnShuffle.alpha = if (isShuffleEnabled) 1.0f else 0.72f
            binding.btnShuffle.setColorFilter(
                ContextCompat.getColor(
                    this,
                    if (isShuffleEnabled) R.color.btn_skip_emerald else R.color.icon_bottom_charcoal
                )
            )
            Toast.makeText(
                this,
                if (isShuffleEnabled) "已开启随机播放" else "已关闭随机播放",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnRepeat.setOnClickListener {
            isRepeatEnabled = !isRepeatEnabled
            binding.btnRepeat.alpha = if (isRepeatEnabled) 1.0f else 0.72f
            binding.btnRepeat.setColorFilter(
                ContextCompat.getColor(
                    this,
                    if (isRepeatEnabled) R.color.btn_skip_emerald else R.color.icon_bottom_charcoal
                )
            )
            Toast.makeText(
                this,
                if (isRepeatEnabled) "已开启单曲循环" else "已关闭单曲循环",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnFavorite.setOnClickListener {
            val track = playlist[currentTrackIndex]
            val updated = track.copy(isFavorite = !track.isFavorite)
            playlist[currentTrackIndex] = updated
            updateFavoriteIcon(updated.isFavorite)
            Toast.makeText(
                this,
                if (updated.isFavorite) "已收藏《${updated.title}》" else "已取消收藏",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun setupSeekBarListener() {
        binding.seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentSeconds = progress
                    binding.tvCurrentTime.text = formatDuration(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                handler.removeCallbacks(progressTicker)
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                if (isPlaying) {
                    startTicker()
                }
            }
        })
    }

    private fun playNextTrack() {
        currentTrackIndex = if (isShuffleEnabled && playlist.size > 1) {
            var nextIndex = currentTrackIndex
            while (nextIndex == currentTrackIndex) {
                nextIndex = Random.nextInt(playlist.size)
            }
            nextIndex
        } else {
            (currentTrackIndex + 1) % playlist.size
        }
        bindCurrentTrack(useInitialProgress = false)
        if (isPlaying) {
            startTicker()
        }
    }

    private fun playPreviousTrack() {
        currentTrackIndex = if (currentTrackIndex - 1 < 0) {
            playlist.lastIndex
        } else {
            currentTrackIndex - 1
        }
        bindCurrentTrack(useInitialProgress = false)
        if (isPlaying) {
            startTicker()
        }
    }

    private fun updatePlayPauseIcon() {
        binding.btnPlayPause.setImageResource(
            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )
    }

    private fun updateFavoriteIcon(isFavorite: Boolean) {
        binding.btnFavorite.setImageResource(
            if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
        )
    }

    private fun startTicker() {
        handler.removeCallbacks(progressTicker)
        handler.postDelayed(progressTicker, 1000L)
    }

    private fun formatDuration(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    data class TrackItem(
        val id: Long,
        val title: String,
        val artist: String,
        val coverTitleOverlay: String,
        val coverArtistOverlay: String,
        val qualityBadge: String,
        val durationSeconds: Int,
        val initialProgressSeconds: Int,
        @DrawableRes val coverResId: Int,
        val isFavorite: Boolean
    )

    private class QueueAdapter(
        private val tracks: List<TrackItem>,
        private var selectedIndex: Int,
        private val onTrackSelected: (Int) -> Unit
    ) : RecyclerView.Adapter<QueueAdapter.QueueViewHolder>() {

        fun updateSelectedIndex(newIndex: Int) {
            val previousIndex = selectedIndex
            selectedIndex = newIndex
            notifyItemChanged(previousIndex)
            notifyItemChanged(selectedIndex)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QueueViewHolder {
            val binding = ItemQueueTrackBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return QueueViewHolder(binding)
        }

        override fun onBindViewHolder(holder: QueueViewHolder, position: Int) {
            holder.bind(tracks[position], position == selectedIndex)
        }

        override fun getItemCount(): Int = tracks.size

        inner class QueueViewHolder(
            private val itemBinding: ItemQueueTrackBinding
        ) : RecyclerView.ViewHolder(itemBinding.root) {

            fun bind(item: TrackItem, isSelected: Boolean) {
                itemBinding.ivItemCover.setImageResource(item.coverResId)
                itemBinding.tvItemTitle.text = item.title
                itemBinding.tvItemArtist.text = "${item.artist} · ${item.qualityBadge}"

                val minutes = item.durationSeconds / 60
                val seconds = item.durationSeconds % 60
                itemBinding.tvItemDuration.text = String.format("%02d:%02d", minutes, seconds)

                itemBinding.containerQueueItem.setBackgroundResource(
                    if (isSelected) {
                        R.drawable.bg_queue_item_selected
                    } else {
                        R.drawable.bg_queue_item_normal
                    }
                )

                itemBinding.root.setOnClickListener {
                    val pos = bindingAdapterPosition
                    if (pos != RecyclerView.NO_POSITION) {
                        onTrackSelected(pos)
                    }
                }
            }
        }
    }
}
```