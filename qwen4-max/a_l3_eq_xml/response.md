下面是按设计图 1:1 还原的完整实现。色值、间距、圆角均从图中提取。自定义控件（均衡器滑条填充逻辑、效果圆弧 View）与 Adapter 全部包含在 `MainActivity.kt` 中，放入项目即可运行（需开启 ViewBinding）。

**res/values/colors.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="eq_purple">#7B3F9D</color>
    <color name="eq_purple_dark">#6A3489</color>
    <color name="eq_bubble_text">#9C4DCC</color>
    <color name="eq_bubble_bg">#F8D8F0</color>
    <color name="eq_top_bg">#EEE8F3</color>
    <color name="eq_card_bg">#F5EFF8</color>
    <color name="eq_pill_bg">#E9DCEF</color>
    <color name="eq_chip_border">#ECE6F0</color>
    <color name="eq_track_bg">#E5DFE7</color>
    <color name="eq_arc_track">#DED7E2</color>
    <color name="eq_text_primary">#17131C</color>
    <color name="eq_text_secondary">#6E6873</color>
    <color name="eq_dot_inactive">#CFC8D4</color>
    <color name="eq_dot_dark">#3E3A42</color>
    <color name="eq_switch_off_track">#D9D3DD</color>
    <color name="eq_switch_off_thumb">#8B8792</color>
    <color name="white">#FFFFFF</color>
</resources>
```

**res/drawable/bg_circle_white.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/white" />
</shape>
```

**res/drawable/bg_circle_purple.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/eq_purple" />
</shape>
```

**res/drawable/bg_chip.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="10dp" />
    <stroke android:width="1dp" android:color="@color/eq_chip_border" />
</shape>
```

**res/drawable/bg_chip_selected.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/eq_purple" />
    <corners android:radius="17dp" />
</shape>
```

**res/drawable/bg_card.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/eq_card_bg" />
    <corners android:radius="24dp" />
</shape>
```

**res/drawable/bg_effect_card.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/eq_card_bg" />
    <corners android:radius="20dp" />
</shape>
```

**res/drawable/bg_pill_pop.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/eq_pill_bg" />
    <corners android:radius="13dp" />
</shape>
```

**res/drawable/bg_bubble.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/eq_bubble_bg" />
</shape>
```

**res/drawable/bg_track.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/eq_track_bg" />
    <corners android:radius="14dp" />
</shape>
```

**res/drawable/bg_fill.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/eq_purple" />
    <corners android:radius="14dp" />
</shape>
```

**res/drawable/bg_dot_active.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/eq_purple" />
</shape>
```

**res/drawable/bg_dot_inactive.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/eq_dot_inactive" />
</shape>
```

**res/drawable/ic_knob.xml**（白色花瓣形旋钮）

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M20,12 a8,8 0 1,0 -16,0 a8,8 0 1,0 16,0
            M23,12 a3,3 0 1,0 -6,0 a3,3 0 1,0 6,0
            M20.66,17.66 a3,3 0 1,0 -6,0 a3,3 0 1,0 6,0
            M15,20 a3,3 0 1,0 -6,0 a3,3 0 1,0 6,0
            M9.34,17.66 a3,3 0 1,0 -6,0 a3,3 0 1,0 6,0
            M7,12 a3,3 0 1,0 -6,0 a3,3 0 1,0 6,0
            M9.34,6.34 a3,3 0 1,0 -6,0 a3,3 0 1,0 6,0
            M15,4 a3,3 0 1,0 -6,0 a3,3 0 1,0 6,0
            M20.66,6.34 a3,3 0 1,0 -6,0 a3,3 0 1,0 6,0" />
</vector>
```

**res/drawable/ic_back.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M20,12 L5,12 M11,6 L5,12 L11,18"
        android:strokeColor="#17131C"
        android:strokeWidth="2.2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

**res/drawable/ic_waveform.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#17131C"
        android:pathData="M4,10 h1.8 v4 h-1.8 z
            M7.4,7 h1.8 v10 h-1.8 z
            M10.8,4.5 h1.8 v15 h-1.8 z
            M14.2,7 h1.8 v10 h-1.8 z
            M17.6,10 h1.8 v4 h-1.8 z" />
</vector>
```

**res/drawable/ic_power.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M12,4 L12,12"
        android:strokeColor="#FFFFFF"
        android:strokeWidth="2.2"
        android:strokeLineCap="round" />
    <path
        android:pathData="M7.05,6.05 a7,7 0 1,0 9.9,0"
        android:strokeColor="#FFFFFF"
        android:strokeWidth="2.2"
        android:strokeLineCap="round" />
</vector>
```

**res/drawable/switch_track.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/eq_purple" />
            <corners android:radius="11dp" />
            <size android:width="40dp" android:height="22dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/eq_switch_off_track" />
            <corners android:radius="11dp" />
            <size android:width="40dp" android:height="22dp" />
        </shape>
    </item>
</selector>
```

**res/drawable/switch_thumb.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape android:shape="oval">
            <solid android:color="@color/white" />
            <size android:width="18dp" android:height="18dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/eq_switch_off_thumb" />
            <size android:width="18dp" android:height="18dp"