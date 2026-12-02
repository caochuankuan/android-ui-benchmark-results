下面为您提供完整还原该 Material You（Pixel Music 风格）音乐播放界面的 Android XML + Kotlin 实现方案。

所有尺寸比例、非对称分段胶囊圆角（外侧大圆角 `21dp~26dp` + 内侧微圆角 `5dp~8dp`）、自定义进度条与末端停靠圆点（M3 Track Stop Indicator）、高解析无损徽章、超大胶囊/方圆（Squircle）主控按钮、矢量插画封面及可交互播放队列（`RecyclerView`）均已完整实现，放入启用了 `viewBinding` 的 Android 工程即可直接预览与运行。

> **工程配置提示**：请确保模块级 `build.gradle.kts` 中已开启 `buildFeatures { viewBinding = true }`，且应用主题继承自 `Theme.Material3.DayNight.NoActionBar`（或 `Theme.AppCompat.Light.NoActionBar`）。

---

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面主背景色（柔和鼠尾草薄荷绿） -->
    <color name="bg_page_mint">#8AC9AE</color>

    <!-- 顶栏与歌曲操作区浅薄荷胶囊底色 -->
    <color name="bg_surface_mint_light">#C7E6D8</color>
    <color name="ripple_forest_alpha">#220B4733</color>

    <!-- 文本与图标深森林绿层级 -->
    <color name="text_primary_forest">#0B4733</color>
    <color name="text_secondary_forest">#2B6952</color>
    <color name="icon_forest_dark">#124B36</color>

    <!-- 进度条与 Hi-Res 徽章色值 -->
    <color name="seek_active_forest">#0B523A</color>
    <color name="seek_inactive_sage">#6EB096</color>
    <color name="badge_hires_bg">#75B79D</color>
    <color name="badge_hires_text">#175640</color>

    <!-- 核心播放控制区色值 -->
    <color name="btn_skip_bg">#135D43</color>
    <color name="btn_skip_icon">#F3FBF8</color>
    <color name="ripple_light_alpha">#33FFFFFF</color>

    <color name="btn_pause_bg">#B4CEE8</color>
    <color name="btn_pause_icon">#0E2231</color>
    <color name="ripple_pause_alpha">#260E2231</color>

    <!-- 底部次级控制栏色值 -->
    <color name="bottom_bar_outer_bg">#DCECE5</color>
    <color name="bottom_bar_segment_bg">#CADBD4</color>
    <color name="bottom_bar_segment_selected_bg">#AFD2C3</color>
    <color name="bottom_bar_icon">#121E18</color>

    <!-- 专辑封面排版文字色值 -->
    <color name="album_title_ivory">#E4F0EB</color>
    <color name="album_artist_ivory">#C8DCD4</color>

    <!-- 播放队列面板色值 -->
    <color name="queue_panel_bg">#DDF0E7</color>
    <color name="queue_panel_stroke">#9FD3BC</color>
    <color name="queue_item_selected_bg">#BFE0D1</color>
</resources>
```

---

### `res/drawable/bg_circle_mint_btn.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_forest_alpha">
    <item>
        <shape android:shape="oval">
            <solid android:color="@color/bg_surface_mint_light" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_top_segment_left.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_forest_alpha">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_surface_mint_light" />
            <corners
                android:bottomLeftRadius="21dp"
                android:bottomRightRadius="7dp"
                android:topLeftRadius="21dp"
                android:topRightRadius="7dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_top_segment_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_forest_alpha">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_surface_mint_light" />
            <corners
                android:bottomLeftRadius="7dp"
                android:bottomRightRadius="21dp"
                android:topLeftRadius="7dp"
                android:topRightRadius="21dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_action_segment_left.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_forest_alpha">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_surface_mint_light" />
            <corners
                android:bottomLeftRadius="22dp"
                android:bottomRightRadius="5dp"
                android:topLeftRadius="22dp"
                android:topRightRadius="5dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_action_segment_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_forest_alpha">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/bg_surface_mint_light" />
            <corners
                android:bottomLeftRadius="5dp"
                android:bottomRightRadius="22dp"
                android:topLeftRadius="5dp"
                android:topRightRadius="22dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/seekbar_progress.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@android:id/background"
        android:bottom="6dp"
        android:gravity="center_vertical"
        android:height="4dp"
        android:top="6dp">
        <shape android:shape="rectangle">
            <corners android:radius="2dp" />
            <solid android:color="@color/seek_inactive_sage" />
        </shape>
    </item>

    <item
        android:id="@android:id/progress"
        android:bottom="6dp"
        android:gravity="center_vertical"
        android:height="4dp"
        android:top="6dp">
        <scale android:scaleWidth="100%">
            <shape android:shape="rectangle">
                <corners android:radius="2dp" />
                <solid android:color="@color/seek_active_forest" />
            </shape>
        </scale>
    </item>
</layer-list>
```

---

### `res/drawable/seekbar_thumb.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="16dp"
        android:height="16dp" />
    <solid android:color="@color/seek_active_forest" />
</shape>
```

---

### `res/drawable/bg_dot_stop.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <size
        android:width="3dp"
        android:height="3dp" />
    <solid android:color="@color/seek_active_forest" />
</shape>
```

---

### `res/drawable/bg_hires_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/badge_hires_bg" />
    <corners android:radius="10dp" />
</shape>
```

---

### `res/drawable/bg_btn_skip_oval.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_light_alpha">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/btn_skip_bg" />
            <corners android:radius="43dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_btn_pause_squircle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_pause_alpha">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/btn_pause_bg" />
            <corners android:radius="26dp" />
        </shape>
    </item>
</ripple>
```

---

### `res/drawable/bg_bottom_bar_container.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bottom_bar_outer_bg" />
    <corners android:radius="32dp" />
</shape>
```

---

### `res/drawable/bg_bottom_segment_left.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_forest_alpha">
    <item>
        <selector>
            <item android:state_selected="true">
                <shape android:shape="rectangle">
                    <solid android:color="@color/bottom_bar_segment_selected_bg" />
                    <corners
                        android:bottomLeftRadius="26dp"
                        android:bottomRightRadius="8dp"
                        android:topLeftRadius="26dp"
                        android:topRightRadius="8dp" />
                </shape>
            </item>
            <item>
                <shape android:shape="rectangle">
                    <solid android:color="@color/bottom_bar_segment_bg" />
                    <corners
                        android:bottomLeftRadius="26dp"
                        android:bottomRightRadius="8dp"
                        android:topLeftRadius="26dp"
                        android:topRightRadius="8dp" />
                </shape>
            </item>
        </selector>
    </item>
</ripple>
```

---

### `res/drawable/bg_bottom_segment_center.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_forest_alpha">
    <item>
        <selector>
            <item android:state_selected="true">
                <shape android:shape="rectangle">
                    <solid android:color="@color/bottom_bar_segment_selected_bg" />
                    <corners android:radius="8dp" />
                </shape>
            </item>
            <item>
                <shape android:shape="rectangle">
                    <solid android:color="@color/bottom_bar_segment_bg" />
                    <corners android:radius="8dp" />
                </shape>
            </item>
        </selector>
    </item>
</ripple>
```

---

### `res/drawable/bg_bottom_segment_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_forest_alpha">
    <item>
        <selector>
            <item android:state_selected="true">
                <shape android:shape="rectangle">
                    <solid android:color="@color/bottom_bar_segment_selected_bg" />
                    <corners
                        android:bottomLeftRadius="8dp"
                        android:bottomRightRadius="26dp"
                        android:topLeftRadius="8dp"
                        android:topRightRadius="26dp" />
                </shape>
            </item>
            <item>
                <shape android:shape="rectangle">
                    <solid android:color="@color/bottom_bar_segment_bg" />
                    <corners
                        android:bottomLeftRadius="8dp"
                        android:bottomRightRadius="26dp"
                        android:topLeftRadius="8dp"
                        android:topRightRadius="26dp" />
                </shape>
            </item>
        </selector>
    </item>
</ripple>
```

---

### `res/drawable/bg_queue_panel.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/queue_panel_bg" />
    <stroke
        android:width="1dp"
        android:color="@color/queue_panel_stroke" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_queue_item.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="@color/ripple_forest_alpha">
    <item>
        <selector>
            <item android:state_selected="true">
                <shape android:shape="rectangle">
                    <solid android:color="@color/queue_item_selected_bg" />
                    <corners android:radius="14dp" />
                </shape>
            </item>
            <item>
                <shape android:shape="rectangle">
                    <solid android:color="@android:color/transparent" />
                    <corners android:radius="14dp" />
                </shape>
            </item>
        </selector>
    </item>
</ripple>
```

---

### `res/drawable/img_album_husn.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="340dp"
    android:height="340dp"
    android:viewportWidth="340"
    android:viewportHeight="340">

    <!-- 天空雾灰绿渐变底色 -->
    <path android:pathData="M0,0H340V220H0Z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:endX="280"
                android:endY="220"
                android:startX="30"
                android:startY="10"
                android:type="linear">
                <item
                    android:color="#7B9E91"
                    android:offset="0.0" />
                <item
                    android:color="#5E8074"
                    android:offset="0.6" />
                <item
                    android:color="#496A5E"
                    android:offset="1.0" />
            </gradient>
        </aapt:attr>
    </path>

    <!-- 远处起伏沙丘山坡 -->
    <path
        android:fillColor="#416054"
        android:pathData="M0,212 Q95,196 190,206 T340,192 L340,232 L0,232 Z" />
    <path
        android:fillColor="#335045"
        android:pathData="M0,220 Q130,208 245,216 T340,208 L340,238 L0,238 Z" />

    <!-- 镜面水面倒影层 -->
    <path android:pathData="M0,228H340V340H0Z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:endX="170"
                android:endY="340"
                android:startX="170"
                android:startY="228"
                android:type="linear">
                <item
                    android:color="#6A8B7F"
                    android:offset="0.0" />
                <item
                    android:color="#47665B"
                    android:offset="0.55" />
                <item
                    android:color="#273F36"
                    android:offset="1.0" />
            </gradient>
        </aapt:attr>
    </path>

    <!-- 水面深色涟漪条纹 -->
    <path
        android:fillColor="#11211B"
        android:pathData="M0,264 Q52,261 98,264 Q50,267 0,266 Z" />
    <path
        android:fillColor="#11211B"
        android:pathData="M212,272 Q278,269 340,273 Q282,277 212,274 Z" />
    <path
        android:fillColor="#182C25"
        android:pathData="M88,286 Q165,284 242,287 Q165,289 88,287 Z" />

    <!-- 中央人物水中柔光倒影 -->
    <path
        android:fillAlpha="0.32"
        android:fillColor="#E2738E"
        android:pathData="M150,268 L166,268 L163,328 L152,328 Z" />
    <path
        android:fillAlpha="0.38"
        android:fillColor="#3A594D"
        android:pathData="M165,268 L180,268 L178,332 L166,332 Z" />

    <!-- 左侧雕塑感树冠与树干 -->
    <path
        android:fillColor="#385449"
        android:pathData="M28,162 L38,125 L48,125 L39,162 Z" />
    <path
        android:fillColor="#4D6F62"
        android:pathData="M24,96m-22,0a22,22 0,1 1,44 0a22,22 0,1 1,-44 0" />
    <path
        android:fillColor="#628578"
        android:pathData="M48,105m-24,0a24,24 0,1 1,48 0a24,24 0,1 1,-48 0" />
    <path
        android:fillColor="#3F5E52"
        android:pathData="M18,118m-20,0a20,20 0,1 1,40 0a20,20 0,1 1,-40 0" />
    <path
        android:fillColor="#86A99B"
        android:pathData="M42,86m-12,0a12,12 0,1 1,24 0a12,12 0,1 1,-24 0" />
    <!-- 左侧树冠黑色空洞斑块 -->
    <path
        android:fillColor="#080E0C"
        android:pathData="M26,86 C34,82 46,88 48,97 C50,104 40,108 31,105 C22,102 20,90 26,86 Z" />

    <!-- 左侧立体小屋 -->
    <path
        android:fillColor="#86A89B"
        android:pathData="M0,152 L68,152 L88,180 L0,180 Z" />
    <path
        android:fillColor="#355146"
        android:pathData="M68,152 L98,178 L88,182 L64,158 Z" />
    <path
        android:fillColor="#5B7E70"
        android:pathData="M0,180 H64 V232 H0 Z" />
    <path
        android:fillColor="#446458"
        android:pathData="M64,180 L92,180 L92,232 L64,232 Z" />
    <path
        android:fillColor="#162620"
        android:pathData="M74,196 H83 V210 H74 Z" />
    <!-- 小屋屋顶黑色侵蚀斑块 -->
    <path
        android:fillColor="#080E0C"
        android:pathData="M54,150 C64,148 76,158 73,172 C70,184 56,184 48,174 C42,166 46,152 54,150 Z" />

    <!-- 右侧背景小树干与树冠 -->
    <path
        android:fillColor="#3B584D"
        android:pathData="M316,138 C320,175 322,208 320,236 L332,236 C334,205 332,172 328,138 Z" />
    <path
        android:fillColor="#4D6E61"
        android:pathData="M322,116m-26,0a26,26 0,1 1,52 0a26,26 0,1 1,-52 0" />

    <!-- 右侧前景高大树干 -->
    <path
        android:fillColor="#537668"
        android:pathData="M276,96 C284,145 289,195 286,250 L306,250 C309,195 304,145 294,96 Z" />
    <!-- 右侧树干黑色斑块 -->
    <path
        android:fillColor="#080E0C"
        android:pathData="M291,175 C297,173 302,186 301,200 C300,210 293,212 290,202 C287,192 287,177 291,175 Z" />

    <!-- 右上巨型雕塑云朵树冠 -->
    <path
        android:fillColor="#486A5D"
        android:pathData="M216,42m-32,0a32,32 0,1 1,64 0a32,32 0,1 1,-64 0" />
    <path
        android:fillColor="#638779"
        android:pathData="M262,48m-38,0a38,38 0,1 1,76 0a38,38 0,1 1,-76 0" />
    <path
        android:fillColor="#3D5C50"
        android:pathData="M308,68m-36,0a36,36 0,1 1,72 0a36,36 0,1 1,-72 0" />
    <path
        android:fillColor="#577A6C"
        android:pathData="M245,78m-30,0a30,30 0,1 1,60 0a30,30 0,1 1,-60 0" />
    <path
        android:fillColor="#8CB0A2"
        android:pathData="M192,48m-16,0a16,16 0,1 1,32 0a16,16 0,1 1,-32 0" />
    <!-- 右上树冠黑色空洞 -->
    <path
        android:fillColor="#080E0C"
        android:pathData="M242,46 C258,38 282,45 286,62 C289,76 271,84 252,79 C235,74 230,52 242,46 Z" />

    <!-- 中央拥抱雕塑：右侧深绿男性轮廓 -->
    <path
        android:fillColor="#4A6B5E"
        android:pathData="M168,84 C175,84 180,89 180,96 C180,102 177,106 175,109 L183,122 C186,142 185,168 183,195 L182,262 L169,264 L168,198 L164,142 L162,108 C161,95 163,84 168,84 Z" />
    <path
        android:fillColor="#080E0C"
        android:pathData="M174,104 C178,105 180,114 177,120 C174,124 170,119 171,112 C171,107 172,104 174,104 Z" />
    <path
        android:fillColor="#080E0C"
        android:pathData="M168,192 C173,192 175,204 172,212 C169,217 165,212 165,202 Z" />

    <!-- 中央拥抱雕塑：左侧粉色女性轮廓与裙摆 -->
    <!-- 头部与发髻 -->
    <path
        android:fillColor="#E97D97"
        android:pathData="M160,99 C166,99 170,104 169,110 C168,116 163,119 157,118 C151,117 149,112 151,106 C153,101 156,99 160,99 Z" />
    <!-- 上身与环抱手臂 -->
    <path
        android:fillColor="#E5738E"
        android:pathData="M153,118 L165,120 L183,128 L181,135 L164,132 L163,156 L149,156 C147,140 148,126 153,118 Z" />
    <!-- 粉色百褶短裙 -->
    <path
        android:fillColor="#EB809A"
        android:pathData="M149,155 L164,155 L175,187 C162,191 146,190 135,184 Z" />
    <path
        android:fillColor="#B9506B"
        android:pathData="M153,158 L158,158 L162,188 L150,187 Z" />
    <!-- 双腿与足部 -->
    <path
        android:fillColor="#DE6C87"
        android:pathData="M151,187 L163,188 L161,226 L165,259 L174,264 L154,265 L152,226 Z" />
</vector>
```

---

### `res/drawable/ic_chevron_down.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M6.8,9.5 L12,14.7 L17.2,9.5"
        android:strokeWidth="2.1"
        android:strokeColor="@color/icon_forest_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/drawable/ic_media_output.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- 左侧手机外框 -->
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M14.5,6.2 V4.8 C14.5,3.81 13.69,3 12.7,3 H6.8 C5.81,3 5,3.81 5,4.8 V19.2 C5,20.19 5.81,21 6.8,21 H12.7 C13.69,21 14.5,20.19 14.5,19.2 V17.8"
        android:strokeWidth="1.8"
        android:strokeColor="@color/icon_forest_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <!-- 右侧扬声器锥体 -->
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M11.2,10.4 H13.1 L16.2,8 V16 L13.1,13.6 H11.2 Z"
        android:strokeWidth="1.7"
        android:strokeColor="@color/icon_forest_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <!-- 声波弧线 -->
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M18.6,9.8 C19.8,11 19.8,13 18.6,14.2"
        android:strokeWidth="1.8"
        android:strokeColor="@color/icon_forest_dark"
        android:strokeLineCap="round" />
</vector>
```

---

### `res/drawable/ic_queue_music.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M4,7.5 H14 M4,11.5 H14 M4,15.5 H10.5"
        android:strokeWidth="1.9"
        android:strokeColor="@color/icon_forest_dark"
        android:strokeLineCap="round" />
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M17.2,16.2 V7.5 H20.5"
        android:strokeWidth="1.9"
        android:strokeColor="@color/icon_forest_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="@color/icon_forest_dark"
        android:pathData="M15.2,16.5m-2.3,0a2.3,2.3 0,1 1,4.6 0a2.3,2.3 0,1 1,-4.6 0" />
</vector>
```

---

### `res/drawable/ic_lyrics.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- 气泡外框 -->
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M13.5,4.5 H6.2 C4.98,4.5 4,5.48 4,6.7 V19.8 L7.8,16.8 H16.8 C18.02,16.8 19,15.82 19,14.6 V12"
        android:strokeWidth="1.8"
        android:strokeColor="@color/icon_forest_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <!-- 气泡内歌词横线 -->
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M7.5,8.8 H12.8 M7.5,12.2 H11.5"
        android:strokeWidth="1.8"
        android:strokeColor="@color/icon_forest_dark"
        android:strokeLineCap="round" />
    <!-- 右上角音符 -->
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M18.2,8.8 V3.5 L21,4.3"
        android:strokeWidth="1.8"
        android:strokeColor="@color/icon_forest_dark"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="@color/icon_forest_dark"
        android:pathData="M16.7,9.2m-1.9,0a1.9,1.9 0,1 1,3.8 0a1.9,1.9 0,1 1,-3.8 0" />
</vector>
```

---

### `res/drawable/ic_more_vert.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_forest_dark"
        android:pathData="M12,6.2m-1.7,0a1.7,1.7 0,1 1,3.4 0a1.7,1.7 0,1 1,-3.4 0" />
    <path
        android:fillColor="@color/icon_forest_dark"
        android:pathData="M12,12m-1.7,0a1.7,1.7 0,1 1,3.4 0a1.7,1.7 0,1 1,-3.4 0" />
    <path
        android:fillColor="@color/icon_forest_dark"
        android:pathData="M12,17.8m-1.7,0a1.7,1.7 0,1 1,3.4 0a1.7,1.7 0,1 1,-3.4 0" />
</vector>
```

---

### `res/drawable/ic_skip_previous.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp"
    android:height="26dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/btn_skip_icon"
        android:pathData="M6.4,6.2 C7.06,6.2 7.6,6.74 7.6,7.4 V16.6 C7.6,17.26 7.06,17.8 6.4,17.8 C5.74,17.8 5.2,17.26 5.2,16.6 V7.4 C5.2,6.74 5.74,6.2 6.4,6.2 Z" />
    <path
        android:fillColor="@color/btn_skip_icon"
        android:pathData="M17.7,6.7 C18.55,6.12 19.7,6.73 19.7,7.76 V16.24 C19.7,17.27 18.55,17.88 17.7,17.3 L11.1,13.06 C10.35,12.56 10.35,11.44 11.1,10.94 Z" />
</vector>
```

---

### `res/drawable/ic_pause.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/btn_pause_icon"
        android:pathData="M8.8,5.5 C9.74,5.5 10.5,6.26 10.5,7.2 V16.8 C10.5,17.74 9.74,18.5 8.8,18.5 C7.86,18.5 7.1,17.74 7.1,16.8 V7.2 C7.1,6.26 7.86,5.5 8.8,5.5 Z" />
    <path
        android:fillColor="@color/btn_pause_icon"
        android:pathData="M15.2,5.5 C16.14,5.5 16.9,6.26 16.9,7.2 V16.8 C16.9,17.74 16.14,18.5 15.2,18.5 C14.26,18.5 13.5,17.74 13.5,16.8 V7.2 C13.5,6.26 14.26,5.5 15.2,5.5 Z" />
</vector>
```

---

### `res/drawable/ic_play.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/btn_pause_icon"
        android:pathData="M8,6.8 C8,5.75 9.15,5.1 10.05,5.66 L18.1,10.86 C18.92,11.39 18.92,12.61 18.1,13.14 L10.05,18.34 C9.15,18.9 8,18.25 8,17.2 Z" />
</vector>
```

---

### `res/drawable/ic_skip_next.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp"
    android:height="26dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/btn_skip_icon"
        android:pathData="M6.3,6.7 C5.45,6.12 4.3,6.73 4.3,7.76 V16.24 C4.3,17.27 5.45,17.88 6.3,17.3 L12.9,13.06 C13.65,12.56 13.65,11.44 12.9,10.94 Z" />
    <path
        android:fillColor="@color/btn_skip_icon"
        android:pathData="M17.6,6.2 C18.26,6.2 18.8,6.74 18.8,7.4 V16.6 C18.8,17.26 18.26,17.8 17.6,17.8 C16.94,17.8 16.4,17.26 16.4,16.6 V7.4 C16.4,6.74 16.94,6.2 17.6,6.2 Z" />
</vector>
```

---

### `res/drawable/ic_shuffle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- 左下至右上连续箭头 -->
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M5,18 L18.5,6 M14.8,6 H18.8 V10"
        android:strokeWidth="1.9"
        android:strokeColor="@color/bottom_bar_icon"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <!-- 左上至右下断开交叉箭头 -->
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M5,6 L9.6,10.1 M14.1,14.1 L18.5,18 M14.8,18 H18.8 V14"
        android:strokeWidth="1.9"
        android:strokeColor="@color/bottom_bar_icon"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/drawable/ic_repeat.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- 上半循环右向箭头 -->
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M6,10.5 V7.5 H18 M15.3,5 L18.2,7.5 L15.3,10"
        android:strokeWidth="1.9"
        android:strokeColor="@color/bottom_bar_icon"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <!-- 下半循环左向箭头 -->
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M18,13.5 V16.5 H6 M8.7,14 L5.8,16.5 L8.7,19"
        android:strokeWidth="1.9"
        android:strokeColor="@color/bottom_bar_icon"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/drawable/ic_heart_outline.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M12,19.6 L10.7,18.4 C6.2,14.3 3.5,11.8 3.5,8.7 C3.5,6.2 5.4,4.3 7.9,4.3 C9.3,4.3 10.7,5 12,6.1 C13.3,5 14.7,4.3 16.1,4.3 C18.6,4.3 20.5,6.2 20.5,8.7 C20.5,11.8 17.8,14.3 13.3,18.4 Z"
        android:strokeWidth="1.9"
        android:strokeColor="@color/bottom_bar_icon"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

---

### `res/drawable/ic_heart_filled.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/btn_skip_bg"
        android:pathData="M12,19.8 L10.6,18.5 C6,14.3 3.2,11.8 3.2,8.6 C3.2,6 5.2,4 7.8,4 C9.3,4 10.8,4.7 12,5.9 C13.2,4.7 14.7,4 16.2,4 C18.8,4 20.8,6 20.8,8.6 C20.8,11.8 18,14.3 13.4,18.5 Z" />
</vector>
```

---

### `res/layout/item_queue_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/itemRoot"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginVertical="2dp"
    android:background="@drawable/bg_queue_item"
    android:paddingHorizontal="12dp"
    android:paddingVertical="10dp">

    <TextView
        android:id="@+id/tvTrackIndex"
        android:layout_width="24dp"
        android:layout_height="wrap_content"
        android:fontFamily="sans-serif-medium"
        android:textColor="@color/text_secondary_forest"
        android:textSize="13sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="01" />

    <TextView
        android:id="@+id/tvItemTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="8dp"
        android:layout_marginEnd="12dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif-medium"
        android:maxLines="1"
        android:textColor="@color/text_primary_forest"
        android:textSize="15sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toTopOf="@id/tvItemArtist"
        app:layout_constraintEnd_toStartOf="@id/tvItemDuration"
        app:layout_constraintStart_toEndOf="@id/tvTrackIndex"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="Husn" />

    <TextView
        android:id="@+id/tvItemArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:ellipsize="end"
        android:maxLines="1"
        android:textColor="@color/text_secondary_forest"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="@id/tvItemTitle"
        app:layout_constraintStart_toStartOf="@id/tvItemTitle"
        app:layout_constraintTop_toBottomOf="@id/tvItemTitle"
        tools:text="Anuv Jain • HI-RES LOSSLESS" />

    <TextView
        android:id="@+id/tvItemDuration"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:fontFamily="sans-serif-medium"
        android:textColor="@color/text_primary_forest"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        tools:text="03:37" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/scrollRoot"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_page_mint"
    android:fillViewport="true"
    android:overScrollMode="never"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/contentContainer"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingTop="14dp"
        android:paddingBottom="20dp">

        <!-- 左右统一 22dp 基准边距 -->
        <androidx.constraintlayout.widget.Guideline
            android:id="@+id/guidelineStart"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            app:layout_constraintGuide_begin="22dp" />

        <androidx.constraintlayout.widget.Guideline
            android:id="@+id/guidelineEnd"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            app:layout_constraintGuide_end="22dp" />

        <!-- ==================== 1. 顶部导航栏 ==================== -->
        <ImageButton
            android:id="@+id/btnCollapse"
            android:layout_width="42dp"
            android:layout_height="42dp"
            android:layout_marginStart="-4dp"
            android:background="@drawable/bg_circle_mint_btn"
            android:contentDescription="Collapse Player"
            android:scaleType="centerInside"
            android:src="@drawable/ic_chevron_down"
            app:layout_constraintStart_toStartOf="@id/guidelineStart"
            app:layout_constraintTop_toTopOf="parent" />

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
            android:textColor="@color/text_primary_forest"
            android:textSize="18sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toStartOf="@id/btnMediaOutput"
            app:layout_constraintStart_toEndOf="@id/btnCollapse"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <ImageButton
            android:id="@+id/btnMediaOutput"
            android:layout_width="48dp"
            android:layout_height="42dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_top_segment_left"
            android:contentDescription="Audio Output"
            android:scaleType="centerInside"
            android:src="@drawable/ic_media_output"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toStartOf="@id/btnQueue"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <ImageButton
            android:id="@+id/btnQueue"
            android:layout_width="48dp"
            android:layout_height="42dp"
            android:layout_marginEnd="-4dp"
            android:background="@drawable/bg_top_segment_right"
            android:contentDescription="Play Queue"
            android:scaleType="centerInside"
            android:src="@drawable/ic_queue_music"
            app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
            app:layout_constraintEnd_toEndOf="@id/guidelineEnd"
            app:layout_constraintTop_toTopOf="@id/btnCollapse" />

        <!-- ==================== 2. 1:1 专辑封面卡片 ==================== -->
        <com.google.android.material.card.MaterialCardView
            android:id="@+id/cardAlbumArt"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:layout_marginTop="20dp"
            app:cardBackgroundColor="#4E6F62"
            app:cardCornerRadius="20dp"
            app:cardElevation="0dp"
            app:layout_constraintDimensionRatio="1:1"
            app:layout_constraintEnd_toEndOf="@id/guidelineEnd"
            app:layout_constraintStart_toStartOf="@id/guidelineStart"
            app:layout_constraintTop_toBottomOf="@id/btnCollapse"
            app:strokeWidth="0dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent">

                <ImageView
                    android:id="@+id/ivAlbumCover"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:contentDescription="Album Cover"
                    android:scaleType="centerCrop"
                    android:src="@drawable/img_album_husn" />

                <TextView
                    android:id="@+id/tvCoverArtTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="36dp"
                    android:fontFamily="serif"
                    android:letterSpacing="0.45"
                    android:text="HUSN"
                    android:textAllCaps="true"
                    android:textColor="@color/album_title_ivory"
                    android:textSize="18sp"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent"
                    tools:text="HUSN" />

                <TextView
                    android:id="@+id/tvCoverArtArtist"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="18dp"
                    android:fontFamily="serif"
                    android:letterSpacing="0.26"
                    android:text="ANUV JAIN"
                    android:textAllCaps="true"
                    android:textColor="@color/album_artist_ivory"
                    android:textSize="11sp"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    tools:text="ANUV JAIN" />

            </androidx.constraintlayout.widget.ConstraintLayout>
        </com.google.android.material.card.MaterialCardView>

        <!-- ==================== 3. 歌曲标题与操作按钮组 ==================== -->
        <TextView
            android:id="@+id/tvSongTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:layout_marginEnd="14dp"
            android:ellipsize="end"
            android:fontFamily="sans-serif-medium"
            android:maxLines="1"
            android:textColor="@color/text_primary_forest"
            android:textSize="24sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toStartOf="@id/btnLyrics"
            app:layout_constraintStart_toStartOf="@id/guidelineStart"
            app:layout_constraintTop_toBottomOf="@id/cardAlbumArt"
            tools:text="Husn" />

        <TextView
            android:id="@+id/tvArtistName"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:ellipsize="end"
            android:fontFamily="sans-serif"
            android:maxLines="1"
            android:textColor="@color/text_secondary_forest"
            android:textSize="16sp"
            app:layout_constraintEnd_toEndOf="@id/tvSongTitle"
            app:layout_constraintStart_toStartOf="@id/guidelineStart"
            app:layout_constraintTop_toBottomOf="@id/tvSongTitle"
            tools:text="Anuv Jain" />

        <ImageButton
            android:id="@+id/btnLyrics"
            android:layout_width="46dp"
            android:layout_height="44dp"
            android:layout_marginEnd="2dp"
            android:background="@drawable/bg_action_segment_left"
            android:contentDescription="Lyrics"
            android:scaleType="centerInside"
            android:src="@drawable/ic_lyrics"
            app:layout_constraintBottom_toBottomOf="@id/tvArtistName"
            app:layout_constraintEnd_toStartOf="@id/btnMore"
            app:layout_constraintTop_toTopOf="@id/tvSongTitle" />

        <ImageButton
            android:id="@+id/btnMore"
            android:layout_width="46dp"
            android:layout_height="44dp"
            android:background="@drawable/bg_action_segment_right"
            android:contentDescription="More Options"
            android:scaleType="centerInside"
            android:src="@drawable/ic_more_vert"
            app:layout_constraintBottom_toBottomOf="@id/btnLyrics"
            app:layout_constraintEnd_toEndOf="@id/guidelineEnd"
            app:layout_constraintTop_toTopOf="@id/btnLyrics" />

        <!-- ==================== 4. 播放进度条与无损音质标签 ==================== -->
        <SeekBar
            android:id="@+id/seekBarProgress"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="20dp"
            android:max="217"
            android:maxHeight="16dp"
            android:minHeight="16dp"
            android:paddingStart="8dp"
            android:paddingEnd="8dp"
            android:progress="4"
            android:progressDrawable="@drawable/seekbar_progress"
            android:splitTrack="false"
            android:thumb="@drawable/seekbar_thumb"
            android:thumbOffset="8dp"
            app:layout_constraintEnd_toEndOf="@id/guidelineEnd"
            app:layout_constraintStart_toStartOf="@id/guidelineStart"
            app:layout_constraintTop_toBottomOf="@id/tvArtistName" />

        <!-- M3 进度轨道右端停靠指示圆点 -->
        <View
            android:id="@+id/viewTrackEndDot"
            android:layout_width="3dp"
            android:layout_height="3dp"
            android:layout_marginEnd="8dp"
            android:background="@drawable/bg_dot_stop"
            app:layout_constraintBottom_toBottomOf="@id/seekBarProgress"
            app:layout_constraintEnd_toEndOf="@id/seekBarProgress"
            app:layout_constraintTop_toTopOf="@id/seekBarProgress" />

        <TextView
            android:id="@+id/tvCurrentTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif-medium"
            android:textColor="@color/text_primary_forest"
            android:textSize="12sp"
            android:textStyle="bold"
            app:layout_constraintBaseline_toBaselineOf="@id/tvAudioQualityBadge"
            app:layout_constraintStart_toStartOf="@id/guidelineStart"
            tools:text="00:04" />

        <TextView
            android:id="@+id/tvAudioQualityBadge"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:background="@drawable/bg_hires_badge"
            android:fontFamily="sans-serif-medium"
            android:letterSpacing="0.03"
            android:paddingHorizontal="12dp"
            android:paddingVertical="3dp"
            android:text="HI-RES LOSSLESS"
            android:textAllCaps="true"
            android:textColor="@color/badge_hires_text"
            android:textSize="10.5sp"
            android:textStyle="bold"
            app:layout_constraintEnd_toEndOf="@id/guidelineEnd"
            app:layout_constraintStart_toStartOf="@id/guidelineStart"
            app:layout_constraintTop_toBottomOf="@id/seekBarProgress"
            tools:text="HI-RES LOSSLESS" />

        <TextView
            android:id="@+id/tvTotalTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif-medium"
            android:textColor="@color/text_primary_forest"
            android:textSize="12sp"
            android:textStyle="bold"
            app:layout_constraintBaseline_toBaselineOf="@id/tvAudioQualityBadge"
            app:layout_constraintEnd_toEndOf="@id/guidelineEnd"
            tools:text="03:37" />

        <!-- ==================== 5. 主播放控制按钮组 ==================== -->
        <ImageButton
            android:id="@+id/btnPrevious"
            android:layout_width="98dp"
            android:layout_height="86dp"
            android:layout_marginTop="26dp"
            android:layout_marginEnd="6dp"
            android:background="@drawable/bg_btn_skip_oval"
            android:contentDescription="Previous Track"
            android:scaleType="centerInside"
            android:src="@drawable/ic_skip_previous"
            app:layout_constraintEnd_toStartOf="@id/btnPlayPause"
            app:layout_constraintHorizontal_chainStyle="packed"
            app:layout_constraintStart_toStartOf="@id/guidelineStart"
            app:layout_constraintTop_toBottomOf="@id/tvAudioQualityBadge" />

        <ImageButton
            android:id="@+id/btnPlayPause"
            android:layout_width="98dp"
            android:layout_height="86dp"
            android:background="@drawable/bg_btn_pause_squircle"
            android:contentDescription="Pause or Play"
            android:scaleType="centerInside"
            android:src="@drawable/ic_pause"
            app:layout_constraintBottom_toBottomOf="@id/btnPrevious"
            app:layout_constraintEnd_toStartOf="@id/btnNext"
            app:layout_constraintStart_toEndOf="@id/btnPrevious"
            app:layout_constraintTop_toTopOf="@id/btnPrevious" />

        <ImageButton
            android:id="@+id/btnNext"
            android:layout_width="98dp"
            android:layout_height="86dp"
            android:layout_marginStart="6dp"
            android:background="@drawable/bg_btn_skip_oval"
            android:contentDescription="Next Track"
            android:scaleType="centerInside"
            android:src="@drawable/ic_skip_next"
            app:layout_constraintBottom_toBottomOf="@id/btnPrevious"
            app:layout_constraintEnd_toEndOf="@id/guidelineEnd"
            app:layout_constraintStart_toEndOf="@id/btnPlayPause"
            app:layout_constraintTop_toTopOf="@id/btnPrevious" />

        <!-- ==================== 6. 底部次级控制分段胶囊 ==================== -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/layoutBottomControls"
            android:layout_width="wrap_content"
            android:layout_height="64dp"
            android:layout_marginTop="24dp"
            android:background="@drawable/bg_bottom_bar_container"
            android:padding="6dp"
            app:layout_constraintBottom_toTopOf="@id/layoutQueueContainer"
            app:layout_constraintEnd_toEndOf="@id/guidelineEnd"
            app:layout_constraintStart_toStartOf="@id/guidelineStart"
            app:layout_constraintTop_toBottomOf="@id/btnPlayPause"
            app:layout_constraintVertical_bias="0.0">

            <ImageButton
                android:id="@+id/btnShuffle"
                android:layout_width="84dp"
                android:layout_height="52dp"
                android:background="@drawable/bg_bottom_segment_left"
                android:contentDescription="Shuffle"
                android:scaleType="centerInside"
                android:src="@drawable/ic_shuffle"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageButton
                android:id="@+id/btnRepeat"
                android:layout_width="84dp"
                android:layout_height="52dp"
                android:layout_marginStart="5dp"
                android:background="@drawable/bg_bottom_segment_center"
                android:contentDescription="Repeat"
                android:scaleType="centerInside"
                android:src="@drawable/ic_repeat"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintStart_toEndOf="@id/btnShuffle"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageButton
                android:id="@+id/btnFavorite"
                android:layout_width="84dp"
                android:layout_height="52dp"
                android:layout_marginStart="5dp"
                android:background="@drawable/bg_bottom_segment_right"
                android:contentDescription="Favorite"
                android:scaleType="centerInside"
                android:src="@drawable/ic_heart_outline"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/btnRepeat"
                app:layout_constraintTop_toTopOf="parent" />

        </androidx.constraintlayout.widget.ConstraintLayout>

        <!-- ==================== 7. 可展开播放队列列表（默认隐藏，点击右上角队列按钮展开） ==================== -->
        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/layoutQueueContainer"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="20dp"
            android:background="@drawable/bg_queue_panel"
            android:padding="14dp"
            android:visibility="gone"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="@id/guidelineEnd"
            app:layout_constraintStart_toStartOf="@id/guidelineStart"
            app:layout_constraintTop_toBottomOf="@id/layoutBottomControls"
            tools:visibility="gone">

            <TextView
                android:id="@+id/tvQueueHeader"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:fontFamily="sans-serif-medium"
                android:text="Up Next Queue"
                android:textColor="@color/text_primary_forest"
                android:textSize="15sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvQueue"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:nestedScrollingEnabled="false"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvQueueHeader"
                tools:itemCount="4"
                tools:listitem="@layout/item_queue_track" />

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

### `MainActivity.kt`

```kotlin
package com.example.musicplayer

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayer.databinding.ActivityMainBinding
import com.example.musicplayer.databinding.ItemQueueTrackBinding
import java.util.Locale

data class SongTrack(
    val id: Int,
    val title: String,
    val artist: String,
    val coverTitle: String,
    val durationSeconds: Int,
    val qualityLabel: String,
    var isFavorite: Boolean = false
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var queueAdapter: QueueTrackAdapter

    private val tracks = mutableListOf(
        SongTrack(
            id = 1,
            title = "Husn",
            artist = "Anuv Jain",
            coverTitle = "HUSN",
            durationSeconds = 217, // 03:37
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = false
        ),
        SongTrack(
            id = 2,
            title = "Jo Tum Mere Ho",
            artist = "Anuv Jain",
            coverTitle = "JO TUM",
            durationSeconds = 251, // 04:11
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = true
        ),
        SongTrack(
            id = 3,
            title = "Baarishein",
            artist = "Anuv Jain",
            coverTitle = "BAARISHEIN",
            durationSeconds = 207, // 03:27
            qualityLabel = "LOSSLESS",
            isFavorite = false
        ),
        SongTrack(
            id = 4,
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            coverTitle = "AASMAAN",
            durationSeconds = 213, // 03:33
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = false
        ),
        SongTrack(
            id = 5,
            title = "Gul",
            artist = "Anuv Jain",
            coverTitle = "GUL",
            durationSeconds = 217, // 03:37
            qualityLabel = "LOSSLESS",
            isFavorite = false
        )
    )

    private var currentTrackIndex = 0
    private var currentPositionSeconds = 4 // 默认初始定位 00:04，与设计图一致
    private var isPlaying = true
    private var isUserSeeking = false
    private var isShuffleEnabled = false
    private var isRepeatEnabled = false

    private val playbackHandler = Handler(Looper.getMainLooper())
    private val progressRunnable = object : Runnable {
        override fun run() {
            if (isPlaying && !isUserSeeking) {
                val duration = tracks[currentTrackIndex].durationSeconds
                if (currentPositionSeconds < duration) {
                    currentPositionSeconds++
                    binding.seekBarProgress.progress = currentPositionSeconds
                    binding.tvCurrentTime.text = formatSeconds(currentPositionSeconds)
                } else {
                    handleTrackCompletion()
                }
            }
            playbackHandler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupQueueRecyclerView()
        bindTrackToUi(tracks[currentTrackIndex], initialProgress = 4)
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        playbackHandler.removeCallbacks(progressRunnable)
        playbackHandler.postDelayed(progressRunnable, 1000L)
    }

    override fun onPause() {
        super.onPause()
        playbackHandler.removeCallbacks(progressRunnable)
    }

    private fun setupWindowInsets() {
        val initialTop = binding.contentContainer.paddingTop
        val initialBottom = binding.contentContainer.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.contentContainer) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                top = initialTop + bars.top,
                bottom = initialBottom + bars.bottom
            )
            insets
        }
    }

    private fun setupQueueRecyclerView() {
        queueAdapter = QueueTrackAdapter(
            items = tracks,
            selectedIndexProvider = { currentTrackIndex },
            onTrackClick = { selectedIndex ->
                currentTrackIndex = selectedIndex
                isPlaying = true
                bindTrackToUi(tracks[currentTrackIndex], initialProgress = 0)
                queueAdapter.notifyDataSetChanged()
            }
        )
        binding.rvQueue.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = queueAdapter
        }
    }

    private fun bindTrackToUi(track: SongTrack, initialProgress: Int) {
        currentPositionSeconds = initialProgress.coerceIn(0, track.durationSeconds)

        binding.tvSongTitle.text = track.title
        binding.tvArtistName.text = track.artist
        binding.tvCoverArtTitle.text = track.coverTitle
        binding.tvCoverArtArtist.text = track.artist.uppercase(Locale.US)
        binding.tvAudioQualityBadge.text = track.qualityLabel

        binding.seekBarProgress.max = track.durationSeconds
        binding.seekBarProgress.progress = currentPositionSeconds
        binding.tvCurrentTime.text = formatSeconds(currentPositionSeconds)
        binding.tvTotalTime.text = formatSeconds(track.durationSeconds)

        updatePlayPauseIcon()
        updateFavoriteButton(track.isFavorite)
    }

    private fun setupClickListeners() {
        binding.btnCollapse.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnMediaOutput.setOnClickListener {
            Toast.makeText(this, "Audio output: This Phone (Hi-Res DAC)", Toast.LENGTH_SHORT).show()
        }

        binding.btnQueue.setOnClickListener {
            val showQueue = !binding.layoutQueueContainer.isVisible
            binding.layoutQueueContainer.isVisible = showQueue
            if (showQueue) {
                binding.scrollRoot.post {
                    binding.scrollRoot.smoothScrollTo(0, binding.layoutQueueContainer.top)
                }
            }
        }

        binding.btnLyrics.setOnClickListener {
            Toast.makeText(this, "Synced lyrics: ${tracks[currentTrackIndex].title}", Toast.LENGTH_SHORT).show()
        }

        binding.btnMore.setOnClickListener {
            Toast.makeText(this, "Track options: ${tracks[currentTrackIndex].title}", Toast.LENGTH_SHORT).show()
        }

        binding.seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentPositionSeconds = progress
                    binding.tvCurrentTime.text = formatSeconds(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = false
            }
        })

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayPauseIcon()
        }

        binding.btnPrevious.setOnClickListener {
            if (currentPositionSeconds > 5) {
                currentPositionSeconds = 0
                binding.seekBarProgress.progress = 0
                binding.tvCurrentTime.text = formatSeconds(0)
            } else {
                currentTrackIndex = if (currentTrackIndex - 1 < 0) {
                    tracks.lastIndex
                } else {
                    currentTrackIndex - 1
                }
                bindTrackToUi(tracks[currentTrackIndex], initialProgress = 0)
                queueAdapter.notifyDataSetChanged()
            }
        }

        binding.btnNext.setOnClickListener {
            playNextTrack()
        }

        binding.btnShuffle.setOnClickListener {
            isShuffleEnabled = !isShuffleEnabled
            binding.btnShuffle.isSelected = isShuffleEnabled
        }

        binding.btnRepeat.setOnClickListener {
            isRepeatEnabled = !isRepeatEnabled
            binding.btnRepeat.isSelected = isRepeatEnabled
        }

        binding.btnFavorite.setOnClickListener {
            val track = tracks[currentTrackIndex]
            track.isFavorite = !track.isFavorite
            updateFavoriteButton(track.isFavorite)
        }
    }

    private fun handleTrackCompletion() {
        if (isRepeatEnabled) {
            bindTrackToUi(tracks[currentTrackIndex], initialProgress = 0)
        } else {
            playNextTrack()
        }
    }

    private fun playNextTrack() {
        currentTrackIndex = if (isShuffleEnabled && tracks.size > 1) {
            val candidates = tracks.indices.filter { it != currentTrackIndex }
            candidates.random()
        } else {
            (currentTrackIndex + 1) % tracks.size
        }
        bindTrackToUi(tracks[currentTrackIndex], initialProgress = 0)
        queueAdapter.notifyDataSetChanged()
    }

    private fun updatePlayPauseIcon() {
        val iconRes = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        binding.btnPlayPause.setImageResource(iconRes)
    }

    private fun updateFavoriteButton(isFavorite: Boolean) {
        binding.btnFavorite.isSelected = isFavorite
        val heartRes = if (isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
        binding.btnFavorite.setImageResource(heartRes)
    }

    companion object {
        fun formatSeconds(totalSeconds: Int): String {
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }
}

class QueueTrackAdapter(
    private val items: List<SongTrack>,
    private val selectedIndexProvider: () -> Int,
    private val onTrackClick: (Int) -> Unit
) : RecyclerView.Adapter<QueueTrackAdapter.QueueViewHolder>() {

    inner class QueueViewHolder(
        private val itemBinding: ItemQueueTrackBinding
    ) : RecyclerView.ViewHolder(itemBinding.root) {

        fun bind(track: SongTrack, position: Int, isSelected: Boolean) {
            itemBinding.root.isSelected = isSelected
            itemBinding.tvTrackIndex.text = String.format(Locale.US, "%02d", position + 1)
            itemBinding.tvItemTitle.text = track.title
            itemBinding.tvItemArtist.text = "${track.artist} • ${track.qualityLabel}"
            itemBinding.tvItemDuration.text = MainActivity.formatSeconds(track.durationSeconds)

            itemBinding.root.setOnClickListener {
                onTrackClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QueueViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemQueueTrackBinding.inflate(inflater, parent, false)
        return QueueViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QueueViewHolder, position: Int) {
        holder.bind(
            track = items[position],
            position = position,
            isSelected = position == selectedIndexProvider()
        )
    }

    override fun getItemCount(): Int = items.size
}
```