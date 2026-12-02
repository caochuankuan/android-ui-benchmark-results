下面是完整实现。顶部几行是依赖说明，不是代码。

> 说明：需在 `app/build.gradle` 中开启 `buildFeatures { viewBinding = true }`，并依赖 `androidx.constraintlayout`、`androidx.recyclerview`、`androidx.core:core-ktx`、`appcompat`。未使用 Material 组件，圆角裁切统一用 `clipToOutline` + shape 背景实现，保证复制即可运行。

---

**res/values/colors.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面主背景：暖米色 -->
    <color name="bg_cream">#F9F5EA</color>

    <!-- 顶部品牌胶囊 -->
    <color name="brand_yellow">#F5EFA6</color>
    <color name="brand_yellow_stroke">#E7DF92</color>
    <color name="brand_yellow_deep">#EDE79B</color>

    <!-- 文字 -->
    <color name="text_primary">#111110</color>
    <color name="text_secondary">#6E6C63</color>

    <!-- 图标按钮 -->
    <color name="icon_yellow">#F7D24A</color>
    <color name="icon_dark">#1B1B19</color>

    <!-- 通用 -->
    <color name="white">#FFFFFF</color>
    <color name="pill_grey">#E9E5D8</color>
    <color name="mint">#B8E4C3</color>

    <!-- 封面占位 -->
    <color name="cover_placeholder">#E6E1D2</color>

    <!-- Daily Mix 卡片 -->
    <color name="daily_mix_sub">#D7D8B2</color>
    <color name="card_cream">#FBF8EC</color>
    <color name="track_grey">#EAE6D9</color>
    <color name="thumb_dark">#3A3A38</color>
</resources>
```

---

**res/drawable/bg_brand_pill.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_yellow" />
    <corners android:radius="17dp" />
    <stroke
        android:width="1dp"
        android:color="@color/brand_yellow_stroke" />
</shape>
```

---

**res/drawable/bg_brand_icon.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_yellow_deep" />
    <corners android:radius="6dp" />
</shape>
```

---

**res/drawable/bg_circle_yellow.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/icon_yellow" />
</shape>
```

---

**res/drawable/bg_circle_dark.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/icon_dark" />
</shape>
```

---

**res/drawable/bg_arrow_pill.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/pill_grey" />
    <corners android:radius="14dp" />
</shape>
```

---

**res/drawable/bg_mint_circle.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mint" />
</shape>
```

---

**res/drawable/bg_cover_rounded.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/cover_placeholder" />
    <corners android:radius="18dp" />
</shape>
```

---

**res/drawable/bg_thumb_rounded.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/thumb_dark" />
    <corners android:radius="10dp" />
</shape>
```

---

**res/drawable/bg_track_row.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/card_cream" />
    <corners android:radius="16dp" />
</shape>
```

---

**res/drawable/bg_more_circle.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/track_grey" />
</shape>
```

---

**res/drawable/bg_daily_mix_card.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:centerColor="#565C1A"
        android:endColor="#6E742A"
        android:startColor="#3B400E" />
    <corners android:radius="24dp" />
</shape>
```

---

**res/drawable/ic_music_note.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#111110"
        android:pathData="M12,3v10.55A4,4 0 1,0 14,17V7h4V3h-6z" />
</vector>
```

---

**res/drawable/ic_cloud.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#111110"
        android:pathData="M19.35,10.04C18.67,6.59 15.64,4 12,4 9.11,4 6.6,5.64 5.35,8.04 2.34,8.36 0,10.91 0,14c0,3.31 2.69,6 6,6h13c2.76,0 5,-2.24 5,-5 0,-2.64 -2.05,-4.78 -4.65,-4.96z" />
</vector>
```

---

**res/drawable/ic_gear.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94c0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61L19.14,12.94zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6s3.6,1.62 3.6,3.6S13.98,15.6 12,15.6z" />
</vector>
```

---

**res/drawable/ic_arrow_right.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#8C8C84"
        android:pathData="M4,11h12.17l-4.59,-4.59L13,5l7,7l-7,7l-1.41,-1.41L16.17,13H4V11z" />
</vector>
```

---

**res/drawable/ic_shuffle.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#101010"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

---

**res/drawable/ic_more_vert.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#5F5F58"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

---

**res/drawable/cover_pick_1.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="270"
                android:centerColor="#DCA95E"
                android:endColor="#8B6733"
                android:startColor="#F2CE86" />
        </shape>
    </item>
    <item android:top="104dp">
        <shape android:shape="rectangle">
            <solid android:color="#79592B" />
        </shape>
    </item>
    <item
        android:bottom="44dp"
        android:left="56dp"
        android:right="56dp"
        android:top="58dp">
        <shape android:shape="oval">
            <solid android:color="#C79C60" />
        </shape>
    </item>
</layer-list>
```

---

**res/drawable/cover_pick_2.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="315"
                android:centerColor="#A02A38"
                android:endColor="#70121F"
                android:startColor="#C4404E" />
        </shape>
    </item>
    <item
        android:bottom="10dp"
        android:left="10dp"
        android:right="10dp"
        android:top="10dp">
        <shape android:shape="rectangle">
            <corners android:radius="6dp" />
            <stroke
                android:width="1.5dp"
                android:color="#F0D3BC" />
        </shape>
    </item>
    <item
        android:bottom="16dp"
        android:left="22dp"
        android:right="22dp"
        android:top="72dp">
        <shape android:shape="oval">
            <solid android:color="#5C1019" />
        </shape>
    </item>
    <item
        android:bottom="74dp"
        android:left="22dp"
        android:right="88dp"
        android:top="38dp">
        <shape android:shape="oval">
            <solid android:color="#2A0A10" />
        </shape>
    </item>
</layer-list>
```

---

**res/drawable/cover_pick_3.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="270"
                android:centerColor="#2A2825"
                android:endColor="#0E0E0D"
                android:startColor="#4A4740" />
        </shape>
    </item>
    <item
        android:bottom="74dp"
        android:left="52dp"
        android:right="52dp"
        android:top="30dp">
        <shape android:shape="oval">
            <solid android:color="#8A8377" />
        </shape>
    </item>
    <item
        android:bottom="0dp"
        android:left="40dp"
        android:right="40dp"
        android:top="94dp">
        <shape android:shape="rectangle">
            <solid android:color="#1C1B19" />
        </shape>
    </item>
</layer-list>
```

---

**res/drawable/cover_track_1.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="315"
                android:centerColor="#7C2016"
                android:endColor="#2A0E0A"
                android:startColor="#B33A2B" />
        </shape>
    </item>
    <item
        android:bottom="7dp"
        android:left="7dp"
        android:right="7dp"
        android:top="7dp">
        <shape android:shape="rectangle">
            <corners android:radius="3dp" />
            <stroke
                android:width="1dp"
                android:color="#E8C9AE" />
        </shape>
    </item>
    <item
        android:bottom="3dp"
        android:left="10dp"
        android:right="10dp"
        android:top="26dp">
        <shape android:shape="oval">
            <solid android:color="#1A0906" />
        </shape>
    </item>
</layer-list>
```

---

**res/drawable/cover_track_2.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="315"
                android:center