以下严格按照设计图还原的完整 Android 页面代码（Material 3 Expressive 风格薄荷鼠尾草绿主题，使用 `NestedScrollView` + `ConstraintLayout` + `ViewBinding` 实现），所有色值、圆角、分段胶囊按钮、进度条及交互状态均已完整编写，可直接放入项目预览和运行。

---

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 主背景色（鼠尾草薄荷绿） -->
    <color name="bg_screen">#88C8AC</color>

    <!-- 文字颜色 -->
    <color name="text_primary_dark">#084731</color>
    <color name="text_secondary_dark">#2B654F</color>
    <color name="text_badge_hires">#16533D</color>

    <!-- 图标颜色 -->
    <color name="icon_dark_green">#094A33</color>
    <color name="icon_on_primary_skip">#FFFFFF</color>
    <color name="icon_on_play_pause">#0D2133</color>
    <color name="icon_dock_default">#10241C</color>
    <color name="icon_dock_active">#0B5C40</color>
    <color name="icon_favorite_active">#C63B59</color>

    <!-- 按钮及容器背景色 -->
    <color name="bg_top_button">#C5E5D6</color>
    <color name="bg_action_button">#D2EDE1</color>
    <color name="bg_badge_hires">#77B599</color>
    <color name="bg_btn_skip">#126347</color>
    <color name="bg_btn_play_pause">#B2CCE8</color>
    <color name="bg_bottom_dock">#E2F2EB</color>
    <color name="bg_dock_item">#D0E2DB</color>
    <color name="bg_dock_item_active">#B6D8CA</color>

    <!-- 进度条色值 -->
    <color name="seekbar_active">#0B5C40</color>
    <color name="seekbar_inactive">#6FA98F</color>

    <!-- 水波纹反馈色 -->
    <color name="ripple_dark">#22084731</color>
    <color name="ripple_light">#33FFFFFF</color>

    <!-- 专辑封面占位渐变色 -->
    <color name="art_bg_top">#4B6D62</color>
    <color name="art_bg_mid">#2C463E</color>
    <color name="art_bg_bottom">#1D302A</color>
    <color name="art_accent_pink">#DF7599</color>
</resources>
```

---

### `app/src/main/res/drawable/bg_circle_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/bg_top_button" />
        </shape>
    </item>
</ripple>
```

---

### `app/src/main/res/drawable/bg_split_pill_left.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_top_button" />
            <corners
                android:topLeftRadius="22dp"
                android:bottomLeftRadius="22dp"
                android:topRightRadius="6dp"
                android:bottomRightRadius="6dp" />
        </shape>
    </item>
</ripple>
```

---

### `app/src/main/res/drawable/bg_split_pill_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_top_button" />
            <corners
                android:topLeftRadius="6dp"
                android:bottomLeftRadius="6dp"
                android:topRightRadius="22dp"
                android:bottomRightRadius="22dp" />
        </shape>
    </item>
</ripple>
```

---

### `app/src/main/res/drawable/bg_action_pill_left.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_action_button" />
            <corners
                android:topLeftRadius="22dp"
                android:bottomLeftRadius="22dp"
                android:topRightRadius="6dp"
                android:bottomRightRadius="6dp" />
        </shape>
    </item>
</ripple>
```

---

### `app/src/main/res/drawable/bg_action_pill_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_action_button" />
            <corners
                android:topLeftRadius="6dp"
                android:bottomLeftRadius="6dp"
                android:topRightRadius="22dp"
                android:bottomRightRadius="22dp" />
        </shape>
    </item>
</ripple>
```

---

### `app/src/main/res/drawable/bg_badge_hires.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_badge_hires" />
    <corners android:radius="12dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_seekbar_progress.xml`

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

### `app/src/main/res/drawable/bg_seekbar_thumb.xml`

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

### `app/src/main/res/drawable/bg_seekbar_stop_dot.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="4dp"
        android:height="4dp" />
    <solid android:color="@color/seekbar_active" />
</shape>
```

---

### `app/src/main/res/drawable/bg_btn_skip.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_light">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_btn_skip" />
            <corners android:radius="38dp" />
        </shape>
    </item>
</ripple>
```

---

### `app/src/main/res/drawable/bg_btn_play_pause.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_btn_play_pause" />
            <corners android:radius="22dp" />
        </shape>
    </item>
</ripple>
```

---

### `app/src/main/res/drawable/bg_bottom_dock.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_bottom_dock" />
    <corners android:radius="36dp" />
</shape>
```

---

### `app/src/main/res/drawable/bg_dock_item_left.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <selector>
            <item android:state_selected="true">
                <shape android:shape="rectangle">
                    <solid android:color="@color/bg_dock_item_active" />
                    <corners
                        android:topLeftRadius="26dp"
                        android:bottomLeftRadius="26dp"
                        android:topRightRadius="8dp"
                        android:bottomRightRadius="8dp" />
                </shape>
            </item>
            <item>
                <shape android:shape="rectangle">
                    <solid android:color="@color/bg_dock_item" />
                    <corners
                        android:topLeftRadius="26dp"
                        android:bottomLeftRadius="26dp"
                        android:topRightRadius="8dp"
                        android:bottomRightRadius="8dp" />
                </shape>
            </item>
        </selector>
    </item>
</ripple>
```

---

### `app/src/main/res/drawable/bg_dock_item_center.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <selector>
            <item android:state_selected="true">
                <shape android:shape="rectangle">
                    <solid android:color="@color/bg_dock_item_active" />
                    <corners android:radius="8dp" />
                </shape>
            </item>
            <item>
                <shape android:shape="rectangle">
                    <solid android:color="@color/bg_dock_item" />
                    <corners android:radius="8dp" />
                </shape>
            </item>
        </selector>
    </item>
</ripple>
```

---

### `app/src/main/res/drawable/bg_dock_item_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_dark">
    <item>
        <selector>
            <item android:state_selected="true">
                <shape android:shape="rectangle">
                    <solid android:color="@color/bg_dock_item_active" />
                    <corners
                        android:topLeftRadius="8dp"
                        android:bottomLeftRadius="8dp"
                        android:topRightRadius="26dp"
                        android:bottomRightRadius="26dp" />
                </shape>
            </item>
            <item>
                <shape android:shape="rectangle">
                    <solid android:color="@color/bg_dock_item" />
                    <corners
                        android:topLeftRadius="8dp"
                        android:bottomLeftRadius="8dp"
                        android:topRightRadius="26dp"
                        android:bottomRightRadius="26dp" />
                </shape>
            </item>
        </selector>
    </item>
</ripple>
```

---

### `app/src/main/res/drawable/art_husn_placeholder.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="320dp"
    android:height="320dp"
    android:viewportWidth="320"
    android:viewportHeight="320">

    <!-- 雾感青绿天空背景 -->
    <path android:pathData="M0,0h320v320h-320z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:angle="270"
                android:startColor="#557A6E"
                android:centerColor="#3E5D53"
                android:endColor="#21352F"
                android:type="linear" />
        </aapt:attr>
    </path>

    <!-- 水面反射层 -->
    <path
        android:fillColor="#263E36"
        android:pathData="M0,218 Q160,208 320,218 L320,320 L0,320 Z" />

    <!-- 左侧小屋轮廓 -->
    <path
        android:fillColor="#3A5B50"
        android:pathData="M0,158 L46,144 L80,174 L80,224 L0,224 Z" />
    <path
        android:fillColor="#5B8275"
        android:pathData="M0,158 L46,144 L80,174 L0,174 Z" />

    <!-- 右侧抽象树冠与树干 -->
    <path
        android:fillColor="#2F4D43"
        android:pathData="M276,82 C250,80 232,62 238,40 C244,18 272,8 298,18 C312,24 320,36 320,52 L320,104 C306,104 290,94 276,82 Z" />
    <path
        android:fillColor="#486E61"
        android:pathData="M278,96 L296,96 L302,232 L280,232 Z" />

    <!-- 中心深绿人物剪影 -->
    <path
        android:fillColor="#4F7467"
        android:pathData="M164,96 C172,96 177,102 177,110 C177,117 173,122 173,126 L180,180 L176,248 L158,248 L156,182 L154,126 C154,112 156,96 164,96 Z" />

    <!-- 中心粉色人物剪影（呼应设计图视觉焦点） -->
    <path
        android:fillColor="#E37B9E"
        android:pathData="M148,112 C154,112 159,117 159,123 C159,128 156,132 156,136 L162,164 L168,196 L128,196 L138,164 L141,134 C141,122 142,112 148,112 Z" />
    <path
        android:fillColor="#D9688E"
        android:pathData="M142,196 L156,196 L159,254 L144,254 Z" />

    <!-- 水面柔和粉色倒影 -->
    <path
        android:fillAlpha="0.28"
        android:fillColor="#E37B9E"
        android:pathData="M142,256 L160,256 L164,302 L138,302 Z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_chevron_down.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M6,9 L12,15 L18,9"
        android:strokeWidth="2.2"
        android:strokeColor="@color/icon_dark_green"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `app/src/main/res/drawable/ic_output_device.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark_green"
        android:pathData="M6,3h8c1.1,0 2,0.9 2,2v3h-2V5H6v14h8v-3h2v3c0,1.1 -0.9,2 -2,2H6c-1.1,0 -2,-0.9 -2,-2V5c0,-1.1 0.9,-2 2,-2z" />
    <path
        android:fillColor="@color/icon_dark_green"
        android:pathData="M15,10l-3,2.5h-2v3h2l3,2.5V10zM17.5,11.2c0.9,0.7 1.5,1.7 1.5,2.8s-0.6,2.1 -1.5,2.8l-1.1,-1.3c0.5,-0.4 0.8,-0.9 0.8,-1.5s-0.3,-1.1 -0.8,-1.5l1.1,-1.3z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_queue_music.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark_green"
        android:pathData="M3,6h12v2H3V6zM3,10h12v2H3v-2zM3,14h8v2H3v-2zM17,10v6.2c-0.3,-0.1 -0.6,-0.2 -1,-0.2 -1.7,0 -3,1.3 -3,3s1.3,3 3,3 3,-1.3 3,-3v-7h3v-2h-5z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_lyrics.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark_green"
        android:pathData="M14,4H5C3.9,4 3,4.9 3,6v14l4,-4h7c1.1,0 2,-0.9 2,-2v-2h-2v2H6.2L5,15.2V6h9V4z" />
    <path
        android:fillColor="@color/icon_dark_green"
        android:pathData="M7,8h5v1.6H7V8zM7,11h4v1.6H7V11zM18,4v5.3c-0.3,-0.2 -0.6,-0.3 -1,-0.3 -1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2V6h2V4h-3z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_more_vert.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dark_green"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_skip_previous.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_on_primary_skip"
        android:pathData="M6,6h2.2v12H6V6zM10.2,12l8.3,6V6l-8.3,6z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_pause.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_on_play_pause"
        android:pathData="M7.5,5.5h2.8c0.6,0 1.1,0.5 1.1,1.1v10.8c0,0.6 -0.5,1.1 -1.1,1.1H7.5c-0.6,0 -1.1,-0.5 -1.1,-1.1V6.6c0,-0.6 0.5,-1.1 1.1,-1.1zM13.7,5.5h2.8c0.6,0 1.1,0.5 1.1,1.1v10.8c0,0.6 -0.5,1.1 -1.1,1.1h-2.8c-0.6,0 -1.1,-0.5 -1.1,-1.1V6.6c0,-0.6 0.5,-1.1 1.1,-1.1z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_play_arrow.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_on_play_pause"
        android:pathData="M8,5.5v13l10.5,-6.5L8,5.5z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_skip_next.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_on_primary_skip"
        android:pathData="M5.5,18l8.3,-6 -8.3,-6v12zM15.8,6v12H18V6h-2.2z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_shuffle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dock_default"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_repeat.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dock_default"
        android:pathData="M7,7h10v3l4,-4 -4,-4v3H5v6h2V7zM17,17H7v-3l-4,4 4,4v-3h12v-6h-2v4z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_favorite_border.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_dock_default"
        android:pathData="M16.5,3c-1.74,0 -3.41,0.81 -4.5,2.09C10.91,3.81 9.24,3 7.5,3 4.42,3 2,5.42 2,8.5c0,3.78 3.4,6.86 8.55,11.54L12,21.35l1.45,-1.32C18.6,15.36 22,12.28 22,8.5 22,5.42 19.58,3 16.5,3zM12.1,18.55l-0.1,0.1 -0.1,-0.1C7.14,14.24 4,11.39 4,8.5 4,6.5 5.5,5 7.5,5c1.54,0 3.04,0.99 3.57,2.36h1.87C13.46,5.99 14.96,5 16.5,5c2,0 3.5,1.5 3.5,3.5 0,2.89 -3.14,5.74 -7.9,10.05z" />
</vector>
```

---

### `app/src/main/res/drawable/ic_favorite_filled.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_favorite_active"
        android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z" />
</vector>
```

---

### `app/src/main/res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/scrollRoot"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_screen"
    android:fillViewport="true"
    android:overScrollMode="never"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/contentContainer"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingStart="20dp"
        android:paddingTop="14dp"
        android:paddingEnd="20dp"
        android:paddingBottom="24dp">

        <!-- 顶部导航栏：返回/收起按钮 -->
        <ImageButton
            android:id="@+id/btnCollapse"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:background="@drawable/bg_circle_button"
            android:contentDescription="收起播放页"
            android:padding="10dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_chevron_down"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <!-- 顶部标题：Now Playing -->
        <TextView
            android:id="@+id/tvHeaderTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginEnd="12dp"
            android:ellipsize="end"
            android:fontFamily="sans-serif-medium"
            android:maxLines="1"
            android:text="Now Playing"
            android:textColor="@color/text_primary_dark"
            android:textSize="18sp"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toStartOf="@id/btnOutputDevice"
            app:layout_constraintStart_toEndOf="@id/btnCollapse"
            app:layout_constraintTop_toTopOf="@id/btnCollapse"
            tools:text="Now Playing" />

        <!-- 顶部右侧组合胶囊：音频输出设备 -->
        <ImageButton
            android:id="@+id/btnOutputDevice"
            android:layout_width="48dp"
            android:layout_height="44dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_split_pill_left"
            android:contentDescription="切换音频输出设备"
            android:padding="11dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_output_device"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toStartOf="@id/btnQueue"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <!-- 顶部右侧组合胶囊：播放队列 -->
        <ImageButton
            android:id="@+id/btnQueue"
            android:layout_width="48dp"
            android:layout_height="44dp"
            android:background="@drawable/bg_split_pill_right"
            android:contentDescription="播放队列"
            android:padding="11dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_queue_music"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <!-- 专辑封面卡片（1:1 正方形 + 24dp 圆角） -->
        <androidx.cardview.widget.CardView
            android:id="@+id/cardAlbumArt"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:layout_marginTop="24dp"
            app:cardBackgroundColor="@color/art_bg_mid"
            app:cardCornerRadius="24dp"
            app:cardElevation="0dp"
            app:cardPreventCornerOverlap="false"
            app:layout_constraintDimensionRatio="1:1"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btnCollapse">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent">

                <ImageView
                    android:id="@+id/ivAlbumArt"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:contentDescription="专辑封面"
                    android:scaleType="centerCrop"
                    android:src="@drawable/art_husn_placeholder"
                    tools:src="@drawable/art_husn_placeholder" />

                <!-- 封面顶部装饰字（与原图视觉一致） -->
                <TextView
                    android:id="@+id/tvCoverTopTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="36dp"
                    android:fontFamily="serif"
                    android:letterSpacing="0.55"
                    android:text="HUSN"
                    android:textColor="#E8FFFFFF"
                    android:textSize="17sp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    tools:text="HUSN" />

                <!-- 封面底部装饰字 -->
                <TextView
                    android:id="@+id/tvCoverBottomArtist"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="18dp"
                    android:fontFamily="serif"
                    android:letterSpacing="0.28"
                    android:text="ANUV JAIN"
                    android:textColor="#D9FFFFFF"
                    android:textSize="11sp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    tools:text="ANUV JAIN" />

            </androidx.constraintlayout.widget.ConstraintLayout>
        </androidx.cardview.widget.CardView>

        <!-- 歌曲名 -->
        <TextView
            android:id="@+id/tvTrackTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:layout_marginEnd="12dp"
            android:ellipsize="end"
            android:fontFamily="sans-serif-medium"
            android:maxLines="1"
            android:text="Husn"
            android:textColor="@color/text_primary_dark"
            android:textSize="24sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toStartOf="@id/btnLyrics"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/cardAlbumArt"
            tools:text="Husn" />

        <!-- 歌手名 -->
        <TextView
            android:id="@+id/tvArtistName"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:layout_marginEnd="12dp"
            android:ellipsize="end"
            android:fontFamily="sans-serif"
            android:maxLines="1"
            android:text="Anuv Jain"
            android:textColor="@color/text_secondary_dark"
            android:textSize="16sp"
            app:layout_constraintEnd_toStartOf="@id/btnLyrics"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvTrackTitle"
            tools:text="Anuv Jain" />

        <!-- 歌曲信息右侧组合胶囊：歌词 -->
        <ImageButton
            android:id="@+id/btnLyrics"
            android:layout_width="48dp"
            android:layout_height="44dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_action_pill_left"
            android:contentDescription="查看歌词"
            android:padding="11dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_lyrics"
            app:layout_constraintBottom_toBottomOf="@id/tvArtistName"
            app:layout_constraintEnd_toStartOf="@id/btnMore"
            app:layout_constraintTop_toTopOf="@id/tvTrackTitle" />

        <!-- 歌曲信息右侧组合胶囊：更多操作 -->
        <ImageButton
            android:id="@+id/btnMore"
            android:layout_width="48dp"
            android:layout_height="44dp"
            android:background="@drawable/bg_action_pill_right"
            android:contentDescription="更多选项"
            android:padding="11dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_more_vert"
            app:layout_constraintBottom_toBottomOf="@id/tvArtistName"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvTrackTitle" />

        <!-- 播放进度条容器（含末端 Material 3 停靠圆点） -->
        <SeekBar
            android:id="@+id/seekBarProgress"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="18dp"
            android:max="217"
            android:maxHeight="4dp"
            android:minHeight="4dp"
            android:paddingStart="8dp"
            android:paddingTop="8dp"
            android:paddingEnd="8dp"
            android:paddingBottom="8dp"
            android:progress="4"
            android:progressDrawable="@drawable/bg_seekbar_progress"
            android:splitTrack="false"
            android:thumb="@drawable/bg_seekbar_thumb"
            android:thumbOffset="8dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvArtistName"
            tools:progress="4" />

        <View
            android:id="@+id/viewSeekBarEndDot"
            android:layout_width="4dp"
            android:layout_height="4dp"
            android:layout_marginEnd="6dp"
            android:background="@drawable/bg_seekbar_stop_dot"
            android:importantForAccessibility="no"
            app:layout_constraintBottom_toBottomOf="@id/seekBarProgress"
            app:layout_constraintEnd_toEndOf="@id/seekBarProgress"
            app:layout_constraintTop_toTopOf="@id/seekBarProgress" />

        <!-- 当前播放时间 -->
        <TextView
            android:id="@+id/tvCurrentTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:fontFamily="sans-serif-medium"
            android:fontFeatureSettings="tnum"
            android:text="00:04"
            android:textColor="@color/text_primary_dark"
            android:textSize="12sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/seekBarProgress"
            tools:text="00:04" />

        <!-- 无损音质徽标 -->
        <TextView
            android:id="@+id/tvAudioQualityBadge"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_badge_hires"
            android:fontFamily="sans-serif-medium"
            android:letterSpacing="0.06"
            android:paddingStart="12dp"
            android:paddingTop="4dp"
            android:paddingEnd="12dp"
            android:paddingBottom="4dp"
            android:text="HI-RES LOSSLESS"
            android:textAllCaps="true"
            android:textColor="@color/text_badge_hires"
            android:textSize="10sp"
            app:layout_constraintBottom_toBottomOf="@id/tvCurrentTime"
            app:layout_constraintEnd_toStartOf="@id/tvTotalTime"
            app:layout_constraintStart_toEndOf="@id/tvCurrentTime"
            app:layout_constraintTop_toTopOf="@id/tvCurrentTime"
            tools:text="HI-RES LOSSLESS" />

        <!-- 总时长 -->
        <TextView
            android:id="@+id/tvTotalTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif-medium"
            android:fontFeatureSettings="tnum"
            android:text="03:37"
            android:textColor="@color/text_primary_dark"
            android:textSize="12sp"
            app:layout_constraintBaseline_toBaselineOf="@id/tvCurrentTime"
            app:layout_constraintEnd_toEndOf="parent"
            tools:text="03:37" />

        <!-- 主播放控制区：上一曲 / 播放暂停 / 下一曲 -->
        <ImageButton
            android:id="@+id/btnPrevious"
            android:layout_width="0dp"
            android:layout_height="76dp"
            android:layout_marginStart="10dp"
            android:layout_marginTop="28dp"
            android:layout_marginEnd="6dp"
            android:background="@drawable/bg_btn_skip"
            android:contentDescription="上一曲"
            android:padding="24dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_skip_previous"
            app:layout_constraintEnd_toStartOf="@id/btnPlayPause"
            app:layout_constraintHorizontal_chainStyle="spread"
            app:layout_constraintHorizontal_weight="1"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvAudioQualityBadge" />

        <ImageButton
            android:id="@+id/btnPlayPause"
            android:layout_width="0dp"
            android:layout_height="76dp"
            android:layout_marginStart="6dp"
            android:layout_marginEnd="6dp"
            android:background="@drawable/bg_btn_play_pause"
            android:contentDescription="播放或暂停"
            android:padding="22dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_pause"
            app:layout_constraintBottom_toBottomOf="@id/btnPrevious"
            app:layout_constraintEnd_toStartOf="@id/btnNext"
            app:layout_constraintHorizontal_weight="1"
            app:layout_constraintStart_toEndOf="@id/btnPrevious"
            app:layout_constraintTop_toTopOf="@id/btnPrevious" />

        <ImageButton
            android:id="@+id/btnNext"
            android:layout_width="0dp"
            android:layout_height="76dp"
            android:layout_marginStart="6dp"
            android:layout_marginEnd="10dp"
            android:background="@drawable/bg_btn_skip"
            android:contentDescription="下一曲"
            android:padding="24dp"
            android:scaleType="centerInside"
            android:src="@drawable/ic_skip_next"
            app:layout_constraintBottom_toBottomOf="@id/btnPrevious"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintHorizontal_weight="1"
            app:layout_constraintStart_toEndOf="@id/btnPlayPause"
            app:layout_constraintTop_toTopOf="@id/btnPrevious" />

        <!-- 底部悬浮分段工具栏（随机 / 循环 / 收藏） -->
        <LinearLayout
            android:id="@+id/bottomDockContainer"
            android:layout_width="0dp"
            android:layout_height="64dp"
            android:layout_marginStart="24dp"
            android:layout_marginTop="24dp"
            android:layout_marginEnd="24dp"
            android:background="@drawable/bg_bottom_dock"
            android:gravity="center"
            android:orientation="horizontal"
            android:padding="6dp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btnPlayPause"
            app:layout_constraintVertical_bias="1.0"
            app:layout_constraintWidth_max="300dp">

            <ImageButton
                android:id="@+id/btnShuffle"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_marginEnd="6dp"
                android:layout_weight="1"
                android:background="@drawable/bg_dock_item_left"
                android:contentDescription="随机播放"
                android:padding="14dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_shuffle" />

            <ImageButton
                android:id="@+id/btnRepeat"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_marginEnd="6dp"
                android:layout_weight="1"
                android:background="@drawable/bg_dock_item_center"
                android:contentDescription="循环模式"
                android:padding="14dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_repeat" />

            <ImageButton
                android:id="@+id/btnFavorite"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:background="@drawable/bg_dock_item_right"
                android:contentDescription="收藏歌曲"
                android:padding="14dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_favorite_border" />

        </LinearLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

### `app/src/main/java/com/example/nowplaying/MainActivity.kt`

```kotlin
package com.example.nowplaying

import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import com.example.nowplaying.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private data class Track(
        val title: String,
        val artist: String,
        val coverTitle: String,
        val coverArtist: String,
        val durationSeconds: Int,
        val qualityLabel: String,
        var isFavorite: Boolean = false
    )

    private val playlist = listOf(
        Track(
            title = "Husn",
            artist = "Anuv Jain",
            coverTitle = "HUSN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 217, // 03:37
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = false
        ),
        Track(
            title = "Baarishein",
            artist = "Anuv Jain",
            coverTitle = "BAARISHEIN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 207, // 03:27
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = true
        ),
        Track(
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            coverTitle = "ALAG AASMAAN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 212, // 03:32
            qualityLabel = "24-BIT / 96KHZ",
            isFavorite = false
        )
    )

    private var currentTrackIndex = 0
    private var currentPositionSeconds = 4 // 与设计图 00:04 一致
    private var isPlaying = true
    private var isShuffleEnabled = false
    private var isRepeatEnabled = false
    private var isUserSeeking = false

    private val playbackHandler = Handler(Looper.getMainLooper())
    private val progressTicker = object : Runnable {
        override fun run() {
            if (isPlaying && !isUserSeeking) {
                val track = playlist[currentTrackIndex]
                if (currentPositionSeconds < track.durationSeconds) {
                    currentPositionSeconds++
                    updateProgressUi(currentPositionSeconds)
                } else {
                    if (isRepeatEnabled) {
                        currentPositionSeconds = 0
                        updateProgressUi(0)
                    } else {
                        skipToNextTrack()
                    }
                }
            }
            playbackHandler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSystemBars()
        bindTrack(playlist[currentTrackIndex], initialPosition = 4)
        setupClickListeners()
        setupSeekBar()
        updatePlayPauseUi()
        updateDockStates()
    }

    override fun onStart() {
        super.onStart()
        playbackHandler.removeCallbacks(progressTicker)
        playbackHandler.postDelayed(progressTicker, 1000L)
    }

    override fun onStop() {
        super.onStop()
        playbackHandler.removeCallbacks(progressTicker)
    }

    private fun setupSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val bgColor = ContextCompat.getColor(this, R.color.bg_screen)
        window.statusBarColor = bgColor
        window.navigationBarColor = bgColor

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        val baseTopPadding = binding.contentContainer.paddingTop
        val baseBottomPadding = binding.contentContainer.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.contentContainer) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                top = baseTopPadding + systemBars.top,
                bottom = baseBottomPadding + systemBars.bottom
            )
            insets
        }
    }

    private fun bindTrack(track: Track, initialPosition: Int = 0) {
        currentPositionSeconds = initialPosition.coerceIn(0, track.durationSeconds)

        binding.tvTrackTitle.text = track.title
        binding.tvArtistName.text = track.artist
        binding.tvCoverTopTitle.text = track.coverTitle
        binding.tvCoverBottomArtist.text = track.coverArtist
        binding.tvAudioQualityBadge.text = track.qualityLabel
        binding.tvTotalTime.text = formatTime(track.durationSeconds)

        binding.seekBarProgress.max = track.durationSeconds
        updateProgressUi(currentPositionSeconds)
        updateFavoriteUi(track.isFavorite)
    }

    private fun setupClickListeners() {
        binding.btnCollapse.setOnClickListener {
            showToast("收起正在播放页面")
        }

        binding.btnOutputDevice.setOnClickListener {
            showToast("当前输出设备：手机扬声器")
        }

        binding.btnQueue.setOnClickListener {
            showToast("播放队列：共 ${playlist.size} 首歌曲")
        }

        binding.btnLyrics.setOnClickListener {
            val track = playlist[currentTrackIndex]
            showToast("正在加载《${track.title}》歌词")
        }

        binding.btnMore.setOnClickListener {
            showToast("更多操作")
        }

        binding.btnPrevious.setOnClickListener {
            if (currentPositionSeconds > 5) {
                currentPositionSeconds = 0
                updateProgressUi(0)
            } else {
                currentTrackIndex = if (currentTrackIndex > 0) {
                    currentTrackIndex - 1
                } else {
                    playlist.lastIndex
                }
                bindTrack(playlist[currentTrackIndex], initialPosition = 0)
            }
        }

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayPauseUi()
        }

        binding.btnNext.setOnClickListener {
            skipToNextTrack()
        }

        binding.btnShuffle.setOnClickListener {
            isShuffleEnabled = !isShuffleEnabled
            updateDockStates()
            showToast(if (isShuffleEnabled) "已开启随机播放" else "已关闭随机播放")
        }

        binding.btnRepeat.setOnClickListener {
            isRepeatEnabled = !isRepeatEnabled
            updateDockStates()
            showToast(if (isRepeatEnabled) "已开启单曲循环" else "已关闭循环播放")
        }

        binding.btnFavorite.setOnClickListener {
            val track = playlist[currentTrackIndex]
            track.isFavorite = !track.isFavorite
            updateFavoriteUi(track.isFavorite)
            showToast(if (track.isFavorite) "已添加到我喜欢的音乐" else "已取消收藏")
        }
    }

    private fun setupSeekBar() {
        binding.seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentPositionSeconds = progress
                    binding.tvCurrentTime.text = formatTime(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = false
            }
        })
    }

    private fun skipToNextTrack() {
        currentTrackIndex = if (isShuffleEnabled && playlist.size > 1) {
            val candidates = playlist.indices.filter { it != currentTrackIndex }
            candidates.random()
        } else {
            (currentTrackIndex + 1) % playlist.size
        }
        bindTrack(playlist[currentTrackIndex], initialPosition = 0)
    }

    private fun updateProgressUi(positionSeconds: Int) {
        binding.seekBarProgress.progress = positionSeconds
        binding.tvCurrentTime.text = formatTime(positionSeconds)
    }

    private fun updatePlayPauseUi() {
        val iconRes = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow
        binding.btnPlayPause.setImageResource(iconRes)
    }

    private fun updateDockStates() {
        binding.btnShuffle.isSelected = isShuffleEnabled
        binding.btnRepeat.isSelected = isRepeatEnabled

        val defaultTint = ContextCompat.getColor(this, R.color.icon_dock_default)
        val activeTint = ContextCompat.getColor(this, R.color.icon_dock_active)

        binding.btnShuffle.imageTintList =
            ColorStateList.valueOf(if (isShuffleEnabled) activeTint else defaultTint)
        binding.btnRepeat.imageTintList =
            ColorStateList.valueOf(if (isRepeatEnabled) activeTint else defaultTint)
    }

    private fun updateFavoriteUi(isFavorite: Boolean) {
        binding.btnFavorite.isSelected = isFavorite
        val iconRes = if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
        binding.btnFavorite.setImageResource(iconRes)
    }

    private fun formatTime(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
```

---

### 使用说明
1. 请确保模块 `build.gradle(.kts)` 中已开启 `viewBinding = true`，并引入 `androidx.constraintlayout`、`androidx.cardview` 及 `androidx.core:core-ktx`。
2. 如需替换专辑封面为真实图片，直接将 `ivAlbumArt` 的 `android:src` 替换为对应图片资源（或通过 Glide/Coil 加载）并隐藏 `tvCoverTopTitle` / `tvCoverBottomArtist` 即可。