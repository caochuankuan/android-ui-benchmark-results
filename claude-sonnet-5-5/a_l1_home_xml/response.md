以下是完整实现。设计图按 360dp 宽度还原：页面背景 **#FBF8F1** 奶油白，横向卡片 120dp，主标题用 `sans-serif-black` 重黑体，Daily Mix 卡片为深橄榄渐变。

---

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面 -->
    <color name="bg_page">#FBF8F1</color>
    <color name="text_primary">#121212</color>
    <color name="text_secondary">#7B7770</color>
    <color name="divider">#EDEAE4</color>

    <!-- 品牌 / 顶部 -->
    <color name="logo_bg">#C3E4A4</color>
    <color name="logo_ink">#1F2B14</color>
    <color name="logo_accent">#E9A33C</color>
    <color name="circle_dark">#14261B</color>
    <color name="circle_light">#ECE8DF</color>

    <!-- Your Mix -->
    <color name="circle_green">#B9E2AC</color>
    <color name="icon_deep_green">#14532D</color>

    <!-- Daily Mix 卡片 -->
    <color name="daily_container">#EFEBE3</color>
    <color name="daily_grad_start">#38460F</color>
    <color name="daily_grad_end">#5F7122</color>
    <color name="daily_sub">#CCD9A7</color>

    <!-- 封面 Mock 色 -->
    <color name="cover1_start">#D8AC4A</color>
    <color name="cover1_end">#7C5E1B</color>
    <color name="cover2_start">#B03A2E</color>
    <color name="cover2_end">#6E1F16</color>
    <color name="cover2_border">#2E5B32</color>
    <color name="cover3_start">#333333</color>
    <color name="cover3_end">#0D0D0D</color>
    <color name="cover4_start">#3E3160</color>
    <color name="cover4_end">#191228</color>

    <color name="thumb_attach">#C0392B</color>
    <color name="thumb_2">#1B2A38</color>
    <color name="thumb_3">#4A1F5C</color>

    <color name="white">#FFFFFF</color>
</resources>
```

---

### `app/src/main/res/values/strings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">PixelMusic</string>
    <string name="settings">Settings</string>
    <string name="offline_mode">Offline mode</string>
    <string name="greeting">Glad to see you, Yo! ANSHU. 🍕</string>
    <string name="quick_picks">Quick Picks</string>
    <string name="your_mix">Your\nMix</string>
    <string name="your_mix_sub">Today\'s Mix for you</string>
    <string name="daily_mix">DAILY MIX</string>
    <string name="daily_mix_sub">Based on History</string>
    <string name="more_options">More options</string>
    <string name="open_more">Open more</string>
</resources>
```

---

### `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.PixelMusic" parent="Theme.AppCompat.DayNight.NoActionBar">
        <item name="android:windowBackground">@color/bg_page</item>
        <item name="android:statusBarColor">@color/bg_page</item>
        <item name="android:navigationBarColor">@color/bg_page</item>
        <item name="android:windowLightStatusBar">true</item>
    </style>
</resources>
```

---

### `app/src/main/res/drawable/bg_logo.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="11dp" />
    <solid android:color="@color/logo_bg" />
</shape>
```

---

### `app/src/main/res/drawable/ic_logo_pixel.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <!-- 耳朵 -->
    <path
        android:fillColor="@color/logo_ink"
        android:pathData="M5,4h3.2v5.2H5z" />
    <path
        android:fillColor="@color/logo_ink"
        android:pathData="M15.8,4h3.2v5.2h-3.2z" />

    <!-- 头部 -->
    <path
        android:fillColor="@color/logo_ink"
        android:pathData="M4.6,8.8h14.8v10.4H4.6z" />

    <!-- 口鼻 -->
    <path
        android:fillColor="@color/logo_bg"
        android:pathData="M9.4,14.6h5.2v4.6H9.4z" />

    <!-- 眼睛 -->
    <path
        android:fillColor="@color/logo_bg"
        android:pathData="M7.6,10.8h2.2v2.2H7.6z" />
    <path
        android:fillColor="@color/logo_bg"
        android:pathData="M14.2,10.8h2.2v2.2h-2.2z" />

    <!-- 高光 -->
    <path
        android:fillColor="@color/logo_accent"
        android:pathData="M5,4h3.2v2.2H5z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_cloud.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M7,18.5C4.24,18.5 2,16.26 2,13.5C2,10.95 3.91,8.86 6.38,8.55C7.08,5.77 9.6,3.7 12.6,3.7C15.9,3.7 18.66,6.2 19.1,9.4C20.86,10.05 22,11.73 22,13.6C22,16.1 19.98,18.5 17.5,18.5L7,18.5Z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_gear.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94c0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61L19.14,12.94zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6s3.6,1.62 3.6,3.6S13.98,15.6 12,15.6z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_arrow_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M4,11v2h12l-5.5,5.5l1.42,1.42L19.84,12l-7.92,-7.92L10.5,5.5L16,11H4z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_shuffle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="30dp"
    android:height="30dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_deep_green"
        android:pathData="M10.59,9.17L5.41,4L4,5.41l5.17,5.17zM14.5,4l2.04,2.04L4,18.59L5.41,20L17.96,7.46L20,9.5V4H14.5zM14.83,13.41l-1.41,1.41l3.13,3.13L14.5,20H20v-5.5l-2.04,2.04L14.83,13.41z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_more_vert.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2s-2,0.9 -2,2S10.9,8 12,8zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S13.1,10 12,10zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2s2,-0.9 2,-2S13.1,16 12,16z" />
</vector>
```

---

### `app/src/main/res/drawable/bg_circle_dark.xml`

```xml
<?xml version="1.0" en