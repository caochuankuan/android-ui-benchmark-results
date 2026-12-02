下面按设计图还原这套「Now Playing」播放页。

**使用前提**（现代 Android 模板默认都已具备）：`ConstraintLayout`、`Material Components`（用于 `MaterialCardView` 圆角封面）、`RecyclerView`，并在 `build.gradle` 中开启 `viewBinding = true`。封面用了一个渐变占位 drawable，接入真实封面时把 `ivCover` 的 `src` 换成你的图片资源即可。

---

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面背景渐变 -->
    <color name="green_bg_top">#B4DCC8</color>
    <color name="green_bg_bottom">#8CC2A8</color>

    <!-- 文本 -->
    <color name="green_ink">#0E3B2B</color>
    <color name="green_ink_soft">#2C5B48</color>

    <!-- 主色块（上一首 / 下一首圆钮） -->
    <color name="green_deep">#12543D</color>
    <color name="green_deep_press">#0C3F2D</color>

    <!-- 浅色圆钮 / 浅色标签 -->
    <color name="green_soft">#CBE8D9</color>
    <color name="green_soft_2">#BEDFD0</color>
    <color name="green_surface">#EFF6F2</color>

    <!-- 封面 / 播放键 -->
    <color name="green_cover">#2E6B56</color>
    <color name="lavender">#BFCFF6</color>
    <color name="lavender_deep">#A9BFF0</color>

    <!-- 杂项 -->
    <color name="divider">#D2E5DB</color>
    <color name="track_inactive">#E6F4EC</color>
    <color name="track_active">#FFFFFF</color>
    <color name="icon_on_dark">#E4F3EB</color>
    <color name="white">#FFFFFF</color>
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
        android:endColor="@color/green_bg_bottom"
        android:startColor="@color/green_bg_top"
        android:type="linear" />
</shape>
```

---

### `app/src/main/res/drawable/bg_circle_