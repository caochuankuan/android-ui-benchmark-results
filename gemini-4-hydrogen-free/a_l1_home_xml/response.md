下面按文件结构完整输出还原该 UI 设计图的全部代码（基于 `ConstraintLayout` + `RecyclerView` + `ViewBinding`，包含精确色值、渐变/圆角/矢量图标 Drawable 及 Mock 数据）。

---

### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_cream">#FCF9F0</color>
    <color name="bg_top_pill">#F7EBB7</color>
    <color name="bg_arrow_pill">#EBE8DF</color>
    <color name="bg_mint_circle">#B4E3B9</color>
    <color name="bg_daily_mix_card">#EFECE2</color>
    <color name="bg_track_item">#FAF8F1</color>
    <color name="bg_more_circle">#ECE9DF</color>

    <color name="banner_olive_start">#8A7C1A</color>
    <color name="banner_olive_center">#6E6313</color>
    <color name="banner_olive_end">#524B0A</color>

    <color name="logo_badge_olive">#6D5D0A</color>
    <color name="text_primary">#1D1B16</color>
    <color name="text_secondary">#656157</color>
    <color name="text_banner_title">#FFFFFF</color>
    <color name="text_banner_subtitle">#E6E1C3</color>
    <color name="icon_dark">#1D1B16</color>
    <color name="icon_arrow">#3B3830</color>
    <color name="white">#FFFFFF</color>
</resources>
```

---

### `res/drawable/bg_top_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_top_pill" />
    <corners android:radius="22dp" />
</shape>
```

---

### `res/drawable/bg_circle_yellow.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_top_pill" />
</shape>
```

---

### `res/drawable/bg_arrow_pill.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_arrow_pill" />
    <corners android:radius="17dp" />
</shape>
```

---

### `res/drawable/bg_cover_rounded_22.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_arrow_pill" />
    <corners android:radius="22dp" />
</shape>
```

---

### `res/drawable/bg_cover_rounded_10.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_arrow_pill" />
    <corners android:radius="10dp" />
</shape>
```

---

### `res/drawable/bg_circle_mint.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_mint_circle" />
</shape>
```

---

### `res/drawable/bg_daily_mix_card.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_daily_mix_card" />
    <corners android:radius="24dp" />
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
        android:centerColor="@color/banner_olive_center"
        android:endColor="@color/banner_olive_end"
        android:startColor="@color/banner_olive_start"
        android:type="linear" />
    <corners
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp"
        android:topLeftRadius="24dp"
        android:topRightRadius="24dp" />
</shape>
```

---

### `res/drawable/bg_track_item.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_track_item" />
    <corners android:radius="16dp" />
</shape>
```

---

### `res/drawable/bg_circle_more.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_more_circle" />
</shape>
```

---

### `res/drawable/bg_collage_circle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/white" />
</shape>
```

---

### `res/drawable/bg_collage_square.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="10dp" />
</shape>
```

---

### `res/drawable/ic_pixel_music_logo.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="28"
    android:viewportHeight="28">
    <path
        android:fillColor="@color/logo_badge_olive"
        android:pathData="M14,2C15.9,2 17.5,3.1 18.4,4.7C20.2,4.4 22.1,5.1 23.2,6.7C24.3,8.2 24.4,10.2 23.5,11.8C24.9,12.9 25.6,14.8 25.1,16.6C24.6,18.4 23.1,19.7 21.3,20.1C21.2,22 20,23.7 18.2,24.4C16.5,25.1 14.5,24.7 13.1,23.5C11.7,24.7 9.7,25.1 8,24.4C6.2,23.7 5,22 4.9,20.1C3.1,19.7 1.6,18.4 1.1,16.6C0.6,14.8 1.3,12.9 2.7,11.8C1.8,10.2 1.9,8.2 3,6.7C4.1,5.1 6,4.4 7.8,4.7C8.7,3.1 10.3,2 14,2Z" />
    <path
        android:fillColor="@color/bg_top_pill"
        android:pathData="M14.5,7.5V16.05C14.08,15.81 13.6,15.67 13.08,15.67C11.49,15.67 10.2,16.96 10.2,18.55C10.2,20.14 11.49,21.43 13.08,21.43C14.67,21.43 15.96,20.14 15.96,18.55V10.7H19.1V7.5H14.5Z" />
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
        android:fillColor="@color/icon_dark"
        android:pathData="M19.14,12.94C19.18,12.64 19.2,12.33 19.2,12C19.2,11.68 19.18,11.36 19.13,11.06L21.16,9.48C21.34,9.34 21.39,9.07 21.28,8.87L19.36,5.55C19.24,5.33 18.99,5.26 18.77,5.33L16.38,6.29C15.88,5.91 15.35,5.59 14.76,5.35L14.4,2.81C14.36,2.57 14.16,2.4 13.92,2.4H10.08C9.84,2.4 9.65,2.57 9.61,2.81L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33C5.02,5.25 4.77,5.33 4.65,5.55L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48L4.89,11.06C4.84,11.36 4.8,11.69 4.8,12C4.8,12.31 4.82,12.64 4.87,12.94L2.84,14.52C2.66,14.66 2.61,14.93 2.72,15.13L4.64,18.45C4.76,18.67 5.01,18.74 5.23,18.67L7.62,17.71C8.12,18.09 8.65,18.41 9.24,18.65L9.6,21.19C9.65,21.43 9.84,21.6 10.08,21.6H13.92C14.16,21.6 14.36,21.43 14.39,21.19L14.75,18.65C15.34,18.41 15.88,18.09 16.37,17.71L18.76,18.67C18.98,18.75 19.23,18.67 19.35,18.45L21.27,15.13C21.39,14.91 21.34,14.66 21.15,14.52L19.14,12.94ZM12,15.6C10.02,15.6 8.4,13.98 8.4,12C8.4,10.02 10.02,8.4 12,8.4C13.98,8.4 15.6,10.02 15.6,12C15.6,13.98 13.98,15.6 12,15.6Z" />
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
        android:fillColor="@color/icon_arrow"
        android:pathData="M16.01,11H4V13H16.01V16L20,12L16.01,8V11Z" />
</vector>
```

---

### `res/drawable/ic_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark"
        android:pathData="M10.59,9.17L5.41,4L4,5.41L9.17,10.58L10.59,9.17ZM14.5,4L16.54,6.04L4,18.59L5.41,20L17.96,7.46L20,9.5V4H14.5ZM14.83,13.41L13.42,14.82L16.55,17.95L14.5,20H20V14.5L17.96,16.54L14.83,13.41Z" />
</vector>
```

---

### `res/drawable/ic_more_vert.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com