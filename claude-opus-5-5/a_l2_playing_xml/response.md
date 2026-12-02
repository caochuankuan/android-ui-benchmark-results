下面是完整实现，包名按 `com.example.husnplayer`，直接覆盖到工程对应路径即可编译运行。两个说明：

- 设计图只有单页、没有列表，因此不需要 `item_xxx.xml` 和 RecyclerView；页面用 `NestedScrollView` 承载，小屏可滚动。
- 专辑封面是照片，我用 `bg_album_art.xml` 做了同色系抽象占位图（含粉色人影、树影），把 `ivCover` 的 `src` 换成你自己的图即可，圆角由 `bg_cover_rounded.xml` + `clipToOutline` 保证裁剪正确。

---

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面背景渐变 -->
    <color name="bg_gradient_top">#A6C5B7</color>
    <color name="bg_gradient_center">#B7D1C5</color>
    <color name="bg_gradient_bottom">#CBE0D6</color>

    <!-- 文字 -->
    <color name="text_primary">#0E3F38</color>
    <color name="text_secondary">#2C5B51</color>
    <color name="text_muted">#4A7368</color>

    <!-- 主色 -->
    <color name="accent_dark">#0F4E45</color>
    <color name="accent_dark_pressed">#0B3B34</color>
    <color name="accent_play">#B8CCEC</color>

    <!-- 玻璃拟态白 -->
    <color name="glass_white">#99FFFFFF</color>
    <color name="glass_white_soft">#66FFFFFF</color>
    <color name="glass_white_bar">#80FFFFFF</color>

    <!-- 分割线 / 进度条 -->
    <color name="divider_soft">#33184C43</color>
    <color name="track_inactive">#33184C43</color>

    <!-- LOSSLESS 标签 -->
    <color name="pill_fill">#4DFFFFFF</color>
    <color name="pill_stroke">#59184C43</color>

    <!-- 占位封面 -->
    <color name="cover_placeholder">#3C6E5D</color>
    <color name="art_pink">#E0728E</color>

    <color name="white">#FFFFFFFF</color>
</resources>
```

---

### `app/src/main/res/drawable/bg_screen_gradient.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:centerColor="@color/bg_gradient_center"
        android:endColor="@color/bg_gradient_bottom"
        android:startColor="@color/bg_gradient_top"
        android:type="linear" />
</shape>
```

---

### `app/src/main/res/drawable/bg_circle_glass.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/glass_white" />
</shape>
```

---

### `app/src/main/res/drawable/bg_glass_segment.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="14dp" />
    <solid android:color="@color/glass_white_soft" />
</shape>
```

---

### `app/src/main/res/drawable/bg_glass_square.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="12dp" />
    <solid android:color="@color/glass_white_soft" />
</shape>
```

---

### `app/src/main/res/drawable/bg_btn_dark.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="26dp" />
    <solid android:color="@color/accent_dark" />
</shape>
```

---

### `app/src/main/res/drawable/bg_btn_play.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="26dp" />
    <solid android:color="@color/accent_play" />
</shape>
```

---

### `app/src/main/res/drawable/bg_bottom_bar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="28dp" />
    <solid android:color="@color/glass_white_bar" />
</shape>
```

---

### `app/src/main/res/drawable/bg_pill_lossless.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="10dp" />
    <solid android:color="@color/pill_fill" />
    <stroke
        android:width="1dp"
        android:color="@color/pill_stroke" />
</shape>
```

---

### `app/src/main/res/drawable/bg_cover_rounded.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <corners android:radius="20dp" />
    <solid android:color="@color/cover_placeholder" />
</shape>
```

---

### `app/src/main/res/drawable/bg_album_art.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- 底色：湿地暮绿 -->
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="270"
                android:centerColor="#3C6E5D"
                android:endColor="#12302A"
                android:startColor="#7CA890" />
        </shape>
    </item>

    <!-- 右侧树影 -->
    <item
        android:width="150dp"
        android:height="150dp"
        android:end="4dp"
        android:gravity="top|end"
        android:top="4dp">
        <shape android:shape="oval">
            <solid android:color="#4D1B3F36" />
        </shape>
    </item>

    <!-- 左侧树影 -->
    <item
        android:width="110dp"
        android:height="110dp"
        android:gravity="top|start"
        android:start="8dp"
        android:top="32dp">
        <shape android:shape="oval">
            <solid android:color="#334F8574" />
        </shape>
    </item>

    <!-- 地面倒影 -->
    <item
        android:width="320dp"
        android:height="90dp"
        android:bottom="6dp"
        android:gravity="bottom|center_horizontal">
        <shape android:shape="oval">
            <solid android:color="#33122E28" />
        </shape>
    </item>

    <!-- 粉色人影 -->
    <item
        android:width="18dp"
        android:height="52dp"
        android:gravity="center">
        <shape android:shape="rectangle">
            <corners android:radius="9dp" />
            <solid android:color="@color/art_pink" />
        </shape>
    </item>

</layer-list>
```

---

### `app/src/main/res/drawable/seekbar_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">

    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <corners android:radius="2dp" />
            <solid android:color="@color/track_inactive" />
            <size android:height="4dp" />
        </shape>
    </item>

    <item android:id="@android:id/secondaryProgress">
        <scale android:scaleWidth="100%">
            <shape android:shape="rectangle">
                <corners android:radius="2dp" />
                <solid android:color="@android:color/transparent" />
                <size android:height="4dp" />
            </shape>
        </scale>
    </item>

    <item android:id="@android:id/progress">
        <scale android:scaleWidth="100%">
            <shape android:shape