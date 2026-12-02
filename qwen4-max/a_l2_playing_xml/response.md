以下是按设计图 1:1 还原的完整实现。设计图为单页播放器（无列表项），因此不需要 RecyclerView / item 布局；页面整体置于 `NestedScrollView` 中支持滚动。所有色值、圆角、间距均从图中提取。

> 使用前提：模块 `build.gradle` 中开启 `buildFeatures { viewBinding true }`，依赖 `androidx.constraintlayout:constraintlayout` 与 `androidx.core:core-ktx`（默认模板已包含）。

---

### res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面渐变背景 -->
    <color name="screen_gradient_start">#7FC8B4</color>
    <color name="screen_gradient_end">#C9EFE1</color>

    <!-- 浅色控件表面（顶部按钮 / 右侧圆形按钮） -->
    <color name="surface_light">#E6F7F0</color>

    <!-- 主文字 / 图标深绿 -->
    <color name="ink_dark">#175E4C</color>
    <color name="title_dark">#16483A</color>
    <color name="subtitle_green">#47806E</color>

    <!-- 播放控制 -->
    <color name="control_dark">#1A6B52</color>
    <color name="pause_bg">#B9C7F1</color>
    <color name="pause_icon">#232936</color>
    <color name="control_icon_light">#FFFFFF</color>

    <!-- 音质徽章 -->
    <color name="badge_bg">#A5DCC9</color>
    <color name="badge_text">#2F6B59</color>

    <!-- 进度条 -->
    <color name="progress_track">#66AE9B</color>
    <color name="progress_active">#1A6B52</color>

    <!-- 底部工具条 -->
    <color name="bottom_bar_bg">#D9F2E8</color>
    <color name="bottom_bar_divider">#BFE4D6</color>

    <!-- 专辑封面占位渐变与文字 -->
    <color name="album_top">#9DBBB0</color>
    <color name="album_mid">#5E8478</color>
    <color name="album_bottom">#33544B</color>
    <color name="album_text">#DCEDE6</color>

    <color name="transparent">#00000000</color>
</resources>
```

---

### res/drawable/bg_screen.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/screen_gradient_start"
        android:endColor="@color/screen_gradient_end"
        android:type="linear" />
</shape>
```

---

### res/drawable/bg_circle_light.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/surface_light" />
</shape>
```

---

### res/drawable/bg_rounded_light.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_light" />
    <corners android:radius="12dp" />
</shape>
```

---

### res/drawable/bg_album_art.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="@color/album_top"
        android:centerColor="@color/album_mid"
        android:endColor="@color/album_bottom"
        android:type="linear" />
    <corners android:radius="24dp" />
</shape>
```

---

### res/drawable/bg_circle_dark.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/control_dark" />
</shape>
```

---

### res/drawable/bg_pause.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/pause_bg" />
    <corners android:radius="22dp" />
</shape>
```

---

### res/drawable/bg_badge.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/badge_bg" />
    <corners android:radius="10dp" />
</shape>
```

---

### res/drawable/bg_bottom_bar.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bottom_bar_bg" />
    <corners android:radius="28dp" />
</shape>
```

---

### res/drawable/seekbar_progress.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <size android:height="4dp" />
            <corners android:radius="2dp" />
            <solid android:color="@color/progress_track" />
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <size android:height="4dp" />
                <corners android:radius="2dp" />
                <solid android:color="@color/progress_active" />
            </shape>
        </clip>
    </item>
</layer-list>
```

---

### res/drawable/seekbar_thumb.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="12dp"
        android:height="12dp" />
    <solid android:color="@color/progress_active" />
</shape>
```

---

### res/drawable/ic_expand_more.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/ink_dark"
        android:pathData="M16.59,8.59L12,13.17 7.41,8.59 6,10l6,6 6,-6z" />
</vector>
```

---

### res/drawable/ic_cast.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/ink_dark"
        android:pathData="M21,3H3c-1.1,0 -2,0.9 -2,2v3h2V5h18v14h-7v2h7c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zM1,18v3h3c0,-1.66 -1.34,-3 -3,-3zM1,14v2c2.76,0 5,2.24 5,5h2c0,-3.87 -3.13,-7 -7,-7zM1,10v2c4.97,0 9,4.03 9,9h2c0,-6.08 -4.93,-11 -11,-11z" />
</vector>
```

---

### res/drawable/ic_queue_music.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/ink_dark"
        android:pathData="M15,6H3v2h12V6zM15,10H3v2h12v-2zM3,16h8v-2H3v2zM17,6v8.18c-0.31,-0.11 -0.65,-0.18 -1,-0.18 -1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3V8h3V6h-5