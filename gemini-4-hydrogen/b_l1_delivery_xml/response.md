### 设计思路简述

本页面采用“暖阳橙（`#FF5A26`）+ 翡翠绿（`#00B578`）+ 浅灰底（`#F5F7FA`）”的高辨识度外卖视觉配色体系，结合 16dp 卡片圆角与轻量化阴影构建清晰的层次感。顶部通过自定义 `DeliveryMapView` 利用 Canvas 绘制城市路网、公园绿地、商家与终点标识及双色贝塞尔配送轨迹，配合底部悬浮重叠加阴影卡片形成“地图沉浸式过渡”体验。核心状态卡片内置实时倒计时与可交互的 4 段式进度轴，支持进度状态切换并与地图骑手坐标平滑动画联动；骑手卡片提供虚拟号联系与打赏弹窗，打赏金额会实时同步至底部可展开/收起的费用明细卡片并动态重算实付总价。

---

### `app/src/main/res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 品牌与主强调色 -->
    <color name="brand_primary">#FF5A26</color>
    <color name="brand_primary_dark">#E04514</color>
    <color name="brand_primary_soft">#FFF1EC</color>
    <color name="brand_primary_border">#FFD5C7</color>

    <!-- 辅助状态色 -->
    <color name="accent_green">#00B578</color>
    <color name="accent_green_soft">#E6F8F1</color>
    <color name="accent_amber">#FF9F1C</color>
    <color name="accent_amber_soft">#FFF6E5</color>
    <color name="accent_blue">#2D7FF9</color>

    <!-- 中性背景与表面色 -->
    <color name="bg_page">#F4F6F9</color>
    <color name="bg_card">#FFFFFF</color>
    <color name="bg_subtle">#F7F8FA</color>
    <color name="divider_line">#EEF1F5</color>

    <!-- 文字层级 -->
    <color name="text_primary">#1A1F29</color>
    <color name="text_secondary">#5C6573</color>
    <color name="text_tertiary">#939CA8</color>
    <color name="text_inverse">#FFFFFF</color>

    <!-- 地图专用色盘 -->
    <color name="map_land">#EEF2F6</color>
    <color name="map_block">#E3E8EF</color>
    <color name="map_park">#DCF2E6</color>
    <color name="map_water">#D8ECFA</color>
    <color name="map_road_major">#FFFFFF</color>
    <color name="map_road_minor">#F8FAFC</color>
    <color name="map_route_done">#FF5A26</color>
    <color name="map_route_todo">#9AA5B4</color>
    <color name="map_shadow">#261A1F29</color>
</resources>
```

---

### `app/src/main/res/drawable/bg_status_badge.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_primary_soft" />
    <corners android:radius="999dp" />
    <stroke
        android:width="1dp"
        android:color="@color/brand_primary_border" />
</shape>
```

---

### `app/src/main/res/drawable/bg_eta_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:endColor="#FF7E36"
        android:startColor="#FF5A26" />
    <corners android:radius="12dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_rider_avatar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="135"
        android:endColor="#FFE4D6"
        android:startColor="#FFF5EF" />
    <stroke
        android:width="1.5dp"
        android:color="@color/brand_primary_border" />
</shape>
```

---

### `app/src/main/res/drawable/bg_rating_tag.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/accent_amber_soft" />
    <corners android:radius="6dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_map_top_fade.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:endColor="#00F4F6F9"
        android:startColor="#CC1A1F29" />
</shape>
```

---

### `app/src/main/res/drawable/bg_map_bottom_fade.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:endColor="#FFF4F6F9"
        android:startColor="#00F4F6F9" />
</shape>
```

---

### `app/src/main/res/drawable/bg_food_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_subtle" />
    <corners android:radius="12dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider_line" />
</shape>
```

---

### `app/src/main/res/drawable/bg_btn_outline.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="12dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider_line" />
</shape>
```

---

### `app/src/main/res/drawable/bg_btn_primary_soft.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_primary_soft" />
    <corners android:radius="12dp" />
    <stroke
        android:width="1dp"
        android:color="@color/brand_primary_border" />
</shape>
```

---

### `app/src/main/res/drawable/ic_back.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M15.41,7.41L14,6l-6,6 6,6 1.41,-1.41L10.83,12z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_refresh.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M17.65,6.35A7.958,7.958 0,0 0,12 4c-4.42,0 -7.99,3.58 -7.99,8s3.57,8 7.99,8c3.73,0 6.84,-2.55 7.73,-6h-2.08A5.99,5.99 0,0 1,12 18c-3.31,0 -6,-2.69 -6,-6s2.69,-6 6,-6c1.66,0 3.14,0.69 4.22,1.78L13,11h7V4l-2.35,2.35z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_phone.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_gift_tip.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/brand_primary"
        android:pathData="M20,6h-2.18c0.11,-0.31 0.18,-0.65 0.18,-1 0,-1.66 -1.34,-3 -3,-3 -1.05,0 -1.96,0.54 -2.5,1.35l-0.5,0.67 -0.5,-0.68C10.96,2.54 10.05,2 9,2 7.34,2 6,3.34 6,5c0,0.35 0.07,0.69 0.18,1H4c-1.11,0 -1.99,0.89 -1.99,2L2,19c0,1.11 0.89,2 2,2h16c1.11,0 2,-0.89 2,-2V8c0,-1.11 -0.89,-2 -2,-2zM15,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM9,4c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM20,19H4v-2h16v2zM20,14H4V8h5.08L7,10.83 8.62,12 11,8.76l1,-1.36 1,1.36L15.38,12 17,10.83 14.92,8H20v6z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_star.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="14dp"
    android:height="14dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/accent_amber"
        android:pathData="M12,17.27L18.18,21l-1.64,-7.03L22,9.24l-7.19,-0.61L12,2 9.19,8.63 2,9.24l5.46,4.73L5.82,21z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_store.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/brand_primary"
        android:pathData="M20,4H4v2h16V4zM21,14v-2l-1,-5H4l-1,5v2h1v6h10v-6h4v6h2v-6h1zM12,18H6v-4h6v4z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_chevron_down.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_secondary"
        android:pathData="M7.41,8.59L12,13.17l4.59,-4.58L18,10l-6,6 -6,-6 1.41,-1.41z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_rider_avatar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="44dp"
    android:height="44dp"
    android:viewportWidth="48"
    android:viewportHeight="48">
    <!-- 头盔主体 -->
    <path
        android:fillColor="#FF5A26"
        android:pathData="M12,22c0,-6.63 5.37,-12 12,-12s12,5.37 12,12v3H12v-3z" />
    <!-- 护目镜与帽檐 -->
    <path
        android:fillColor="#1A1F29"
        android:pathData="M14,21h20v4H14z" />
    <!-- 脸部 -->
    <path
        android:fillColor="#FFD4B8"
        android:pathData="M15,25h18c0,5.52 -4.03,10 -9,10s-9,-4.48 -9,-10z" />
    <!-- 微笑眼睛与嘴 -->
    <path
        android:fillColor="#1A1F29"
        android:pathData="M20,28.5m-1.2,0a1.2,1.2 0,1 1,2.4 0a1.2,1.2 0,1 1,-2.4 0" />
    <path
        android:fillColor="#1A1F29"
        android:pathData="M28,28.5m-1.2,0a1.2,1.2 0,1 1,2.4 0a1.2,1.2 0,1 1,-2.4 0" />
    <path
        android:fillColor="#E04514"
        android:pathData="M21.5,31.5c1.5,1.3 3.5,1.3 5,0"
        android:strokeColor="#E04514"
        android:strokeLineCap="round"
        android:strokeWidth="1.5" />
    <!-- 领口工服 -->
    <path
        android:fillColor="#FF5A26"
        android:pathData="M12,42c0,-4.42 5.37,-7 12,-7s12,2.58 12,7H12z" />
</vector>
```

---

### `app/src/main/