以下为严格还原设计图的完整 Android XML + Kotlin 实现方案（默认包名为 `com.example.equalizer`，请在 `build.gradle` 中开启 `viewBinding { enable = true }`）。页面采用 `NestedScrollView` + `ConstraintLayout` 扁平层级架构，预设标签栏、五段均衡器频段、底部音效旋钮卡片均基于 `RecyclerView` 构建，支持预设联动切换、频段滑块上下拖拽调节、正弦波纹旋钮拖拽以及开关状态实时交互。

---

### `app/src/main/res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面与容器背景色 -->
    <color name="bg_page">#FCF8FC</color>
    <color name="bg_top_bar">#EFE5F0</color>
    <color name="bg_header_icon_light">#FAF4FA</color>
    <color name="bg_card_surface">#F4EFF4</color>
    <color name="bg_preset_unselected">#FFFFFF</color>
    <color name="stroke_preset_unselected">#F1EAF2</color>

    <!-- 主题紫与强调色 -->
    <color name="purple_primary">#733E82</color>
    <color name="badge_pop_bg">#E6DCE8</color>
    <color name="db_bubble_pink">#F7D6F9</color>

    <!-- 轨道、指示器与开关颜色 -->
    <color name="track_inactive">#E2DCE3</color>
    <color name="dial_track_inactive">#DFD9E0</color>
    <color name="dial_thumb_inactive">#49454F</color>
    <color name="dot_inactive">#DFD8E0</color>
    <color name="switch_off_bg">#E3DDE4</color>
    <color name="switch_off_stroke">#7A757F</color>
    <color name="switch_off_thumb">#706B75</color>

    <!-- 文本与图标颜色 -->
    <color name="text_primary">#141218</color>
    <color name="text_secondary">#2B2930</color>
    <color name="white">#FFFFFF</color>
</resources>
```

---

### `app/src/main/res/drawable/bg_circle_header_light.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bg_header_icon_light" />
</shape>
```

---

### `app/src/main/res/drawable/bg_circle_purple.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/purple_primary" />
</shape>
```

---

### `app/src/main/res/drawable/ic_arrow_back.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M19,12H5M12,19L5,12L12,5"
        android:strokeWidth="2.1"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `app/src/main/res/drawable/ic_waveform.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M4.5,11V13M8.2,8V16M12,4.5V19.5M15.8,8V16M19.5,11V13"
        android:strokeWidth="2.1"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round" />
</vector>
```

---

### `app/src/main/res/drawable/ic_power.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M12,3.5V11.5M17.3,6.7