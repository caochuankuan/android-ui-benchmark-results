### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面主背景与表面色 -->
    <color name="bg_page">#FCF9F1</color>
    <color name="bg_surface_pill">#F9ECC0</color>
    <color name="bg_arrow_pill">#EFECE3</color>
    <color name="bg_mix_circle">#B7E4C0</color>
    <color name="bg_daily_mix_card">#F2EFE6</color>
    <color name="bg_song_item">#FAF8F2</color>

    <!-- 渐变Banner色值 -->
    <color name="banner_gradient_start">#7A6C18</color>
    <color name="banner_gradient_center">#5E5715</color>
    <color name="banner_gradient_end">#2A370F</color>

    <!-- 文字颜色 -->
    <color name="text_primary">#1A1A1A</color>
    <color name="text_secondary">#6A675F</color>
    <color name="text_banner_title">#FFFFFF</color>
    <color name="text_banner_subtitle">#DCD7C8</color>

    <!-- 图标与品牌色 -->
    <color name="icon_dark">#1C1B17</color>
    <color name="icon_brand_olive">#6D5B12</color>
    <color name="stroke_subtle">#E4E0D5</color>
    <color name="white">#FFFFFF</color>
</resources>
```

---

### `res/drawable/bg_top_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_surface_pill" />
    <corners android:radius="24dp" />
</shape>
```

---

### `res/drawable/bg_circle_yellow.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_surface_pill" />
</shape>
```

---

### `res/drawable/bg_arrow_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_arrow_pill" />
    <corners android:radius="18dp" />
</shape>
```

---

### `res/drawable/bg_mix_shuffle_circle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_mix_circle" />
</shape>
```

---

### `res/drawable/bg_daily_mix_container.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_daily_mix_card" />
    <corners android:radius="22dp" />
</shape>
```

---

### `res/drawable/bg_daily_mix_banner.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:centerColor="@color/banner_gradient_center"
        android:endColor="@color/banner_gradient_end"
        android:startColor="@color/banner_gradient_start"
        android:type="linear" />
    <corners
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp"
        android:topLeftRadius="22dp"
        android:topRightRadius="22dp" />
</shape>
```

---

### `res/drawable/bg_song_item_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_song_item" />
    <corners android:radius="14dp" />
</shape>
```

---

### `res/drawable/bg_circle_more.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_arrow_pill" />
</shape>
```

---

### `res/drawable/bg_mini_thumb_border.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="10dp" />
    <stroke
        android:width="1.5dp"
        android:color="#4DFFFFFF" />
</shape>
```

---

### `res/drawable/ic_pixel_music_logo.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- 外层花瓣/齿轮感圆徽章 -->
    <path
        android:fillColor="@color/icon_brand_olive"
        android:pathData="M12,2C13.6,2 14.9,3.1 16.3,3.5C17.8,3.9 19.4,3.7 20.3,4.8C21.2,5.9 20.9,7.5 21.3,9C21.7,10.4 22.8,11.6 22.8,13C22.8,14.4 21.7,15.6 21.3,17C20.9,18.5 21.2,20.1 20.3,21.2C19.4,22.3 17.8,22.1 16.3,22.5C14.9,22.9 13.6,24 12,24C10.4,24 9.1,22.9 7.7,22.5C6.2,22.1 4.6,22.3 3.7,21.2C2.8,20.1 3.1,18.5 2.7,17C2.3,15.6 1.2,14.4 1.2,13C1.2,11.6 2.3,10.4 2.7,9C3.1,7.5 2.8,5.9 3.7,4.8C4.6,3.7 6.2,3.9 7.7,3.5C9.1,3.1 10.4,2 12,2Z" />
    <!-- 内部音符 -->
    <path
        android:fillColor="@color/bg_surface_pill"
        android:pathData="M14.5,7.5V14.2C13.9,13.8 13.1,13.6 12.2,13.8C10.7,14.1 9.6,15.4 9.8,16.8C10,18.2 11.4,19.1 12.9,18.8C14.3,18.5 15.3,17.3 15.3,15.9V10.5L17.8,11.2V8.8L14.5,7.5Z" />
</vector>
```

---

### `res/drawable/ic_cloud.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark"
        android:pathData="M19.35,10.04C18.67,6.59 15.64,4 12,4C9.11,4 6.6,5.64 5.35,8.04C2.34,8.36 0,10.91 0,14C0,17.31 2.69,20 6,20H19C21.76,20 24,17.76 24,15C24,12.36 21.95,10.22 19.35,10.04Z" />
</vector>
```

---

### `res/drawable/ic_settings.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M19.14,12.94C19.18,12.64 19.2,12.33 19.2,12C19.2,11.68 19.18,11.36 19.13,11.06L21.16,9.48C21.34,9.34 21.39,9.07 21.28,8.87L19.36,5.55C19.24,5.33 18.99,5.26 18.77,5.33L16.38,6.29C15.88,5.91 15.35,5.59 14.76,5.35L14.4,2.81C14.36,2.57 14.16,2.4 13.92,2.4H10.08C9.84,2.4 9.65,2.57 9.61,2.81L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33C5.02,5.25 4.77,5.33 4.65,5.55L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48L4.89,11.06C4.84,11.36 4.8,11.69 4.8,12C4.8,12.31 4.82,12.64 4.87,12.94L2.84,14.52C2.66,14.66 2.61,14.93 2.72,15.13L4.64,18.45C4.76,18.67 5.01,18.74 5.23,18.67L7.62,17.71C8.12,18.09 8.65,18.41 9.24,18.65L9.6,21.19C9.65,21.43 9.84,21.6 10.08,21.6H13.92C14.16,21.6 14.36,21.43 14.39,21.19L14.75,18.65C15.34,18.41 15.88,18.09 16.37,17.71L18.76,18.67C18.98,18.75 19.23,18.67 19.35,18.45L21.27,15.13C21.39,14.91 21.34,14.66 21.15,14.52L19.14,12.94ZM12,15.2C10.23,15.2 8.8,13.77 8.8,12C8.8,10.23 10.23,8.8 12,8.8C13.77,8.8 15.2,10.23 15.2,12C15.2,13.77 13.77,15.2 12,15.2Z"
        android:strokeColor="@color/icon_dark"
        android:strokeLineJoin="round"
        android:strokeWidth="1.6" />
</vector>
```

---

### `res/drawable/ic_arrow_right.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M5,12H19M19,12L13,6M19,12L13,18"
        android:strokeColor="@color/icon_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2" />
</vector>
```

---

### `res/drawable/ic_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp"
    android:height="26dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M16,3H21V8M4,20L21,3M21,16V21H16M15,15L21,21M4,4L9,9"
        android:strokeColor="@color/icon_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2.1" />
</vector>
```

---

### `res/drawable/ic_more_vert.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark"
        android:pathData="M12,7C13.1,7 14,6.1 14,5C14,3.9 13.1,3 12,3C10.9,3 10,3.9 10,5C10,6.1 10.9,7 12,7ZM12,10C10.9,10 10,10.9 10,12C10,13.1 10.9,14 12,14C13.1,14 14,13.1 14,12C14,10.9 13.1,10 12,10ZM12,17C10.9,17 10,17.9 10,19C10,20.1 10.9,21 12,21C13.1,21 14,20.1 14,19C14,17.9 13.1,17 12,17Z" />
</vector>
```

---

### `res/drawable/cover_jind_mahi.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="140dp"
    android:height="140dp"
    android:viewportWidth="140"
    android:viewportHeight="140">
    <!-- 天空暖霞背景 -->
    <path
        android:fillColor="#F0D0B0"
        android:pathData="M0,0H140V60H0Z" />
    <!-- 远山/林线 -->
    <path
        android:fillColor="#9B7542"
        android:pathData="M0,45 Q35,32 70,42 T140,38 L140,65 L0,65 Z" />
    <!-- 金黄麦田/花田 -->
    <path
        android:fillColor="#D99C2B"
        android:pathData="M0,55H140V140H0Z" />
    <path
        android:fillColor="#E9B742"
        android:pathData="M0,78 Q45,65 95,82 T140,75 L140,140 L0,140 Z" />
    <!-- 人物剪影轮廓 -->
    <path
        android:fillColor="#A46444"
        android:pathData="M36,68 C48,68 58,78 58,95 C58,112 66,125 60,135 L20,135 C18,112 24,78 36,68 Z" />
    <path
        android:fillColor="#C68863"
        android:pathData="M34,56 C41,56 46,62 46,70 C46,78 40,84 34,84 C27,84 22,78 22,70 C22,62 27,56 34,56 Z" />
    <path
        android:fillColor="#8C5932"
        android:pathData="M72,112 Q88,104 102,114 L96,134 L76,134 Z" />
</vector>
```

---

### `res/drawable/cover_zikar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="140dp"
    android:height="140dp"
    android:viewportWidth="140"
    android:viewportHeight="140">
    <!-- 洋红边框与复古淡黄底 -->
    <path
        android:fillColor="#9B1B4F"
        android:pathData="M0,0H140V140H0Z" />
    <path
        android:fillColor="#FBF3A8"
        android:pathData="M6,6H134V134H6Z" />
    <!-- 地面深绿阴影 -->
