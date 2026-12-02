## 设计思路

整体采用深色「夜间科技感」主题：以 `#0A0E14 → #111A26` 的纵向渐变作为根背景，卡片统一使用 24dp 圆角 + 1dp 弱描边，营造层次而非阴影堆叠；主色使用冷调蓝紫 `#5B8CFF`，并为灯光/空调/窗帘/净化器分别赋予琥珀、蓝、紫、绿四色图标底座，实现「一卡一色」的视觉编码。信息层级上，温度用 56sp 超大字重作为绝对视觉焦点，湿度/PM2.5/在线设备以三等分统计条降级呈现，避免信息打架。交互上场景 Chip 使用 `state_selected` 的 Selector 实现高亮，切换场景时联动全部设备默认状态，并用小幅缩放动画给予点击反馈。

---

## res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 背景 -->
    <color name="bg_root_start">#0A0E14</color>
    <color name="bg_root_end">#111A26</color>
    <color name="bg_card">#161D27</color>
    <color name="bg_card_hero_start">#1D2B47</color>
    <color name="bg_card_hero_end">#141C28</color>
    <color name="surface_option">#1B232E</color>

    <!-- 描边 -->
    <color name="stroke_soft">#232E3D</color>
    <color name="stroke_strong">#2E3A4D</color>
    <color name="divider">#1E2733</color>

    <!-- 文字 -->
    <color name="text_primary">#F2F6FC</color>
    <color name="text_secondary">#8B97A9</color>
    <color name="text_tertiary">#5D6A7C</color>
    <color name="text_on_accent">#0B1220</color>

    <!-- 主色与设备色 -->
    <color name="accent">#5B8CFF</color>
    <color name="accent_dark">#3B6BE0</color>
    <color name="accent_green">#3DDC97</color>
    <color name="accent_amber">#FFC15E</color>
    <color name="accent_purple">#A98BFF</color>

    <!-- 图标圆形底座 -->
    <color name="icon_bg_amber">#2E2517</color>
    <color name="icon_bg_blue">#17253D</color>
    <color name="icon_bg_purple">#221D38</color>
    <color name="icon_bg_green">#122C24</color>

    <!-- 滑块 -->
    <color name="slider_halo_amber">#33FFC15E</color>
    <color name="slider_track_inactive">#2A3442</color>
</resources>
```

---

## res/color/switch_thumb_tint.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:color="@color/accent" android:state_checked="true" />
    <item android:color="#7A8798" />
</selector>
```

---

## res/color/switch_track_tint.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:color="#4D5B8CFF" android:state_checked="true" />
    <item android:color="#1C2531" />
</selector>
```

---

## res/drawable/bg_root.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:endColor="@color/bg_root_end"
        android:startColor="@color/bg_root_start"
        android:type="linear" />
</shape>
```

---

## res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="24dp" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_soft" />
</shape>
```

---

## res/drawable/bg_card_hero.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:endColor="@color/bg_card_hero_end"
        android:startColor="@color/bg_card_hero_start"
        android:type="linear" />
    <corners android:radius="26dp" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_strong" />
</shape>
```

---

## res/drawable/bg_bottom_bar.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:endColor="#141B26"
        android:startColor="#1B2432"
        android:type="linear" />
    <corners android:radius="24dp" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_strong" />
</shape>
```

---

## res/drawable/bg_icon_circle.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="#FFFFFF" />
</shape>
```

---

## res/drawable/bg_badge_green.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#1B3A2F" />
    <corners android:radius="20dp" />
</shape>
```

---

## res/drawable/bg_scene_chip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <gradient
                android:angle="270"
                android:endColor="@color/accent_dark"
                android:startColor="@color/accent"
                android:type="linear" />
            <corners android:radius="20dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="#171F29" />
            <corners android:radius="20dp" />
            <stroke
                android:width="1dp"
                android:color="@color/stroke_soft" />
        </shape>
    </item>
</selector>
```

---

## res/drawable/bg_option_chip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/accent" />
            <corners android:radius="10dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/surface_option" />
            <corners android:radius="10dp" />
        </shape>
    </item>
</selector>
```

---

## res/drawable/bg_round_button.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_enabled="false">
        <shape android:shape="oval">
            <solid android:color="#141B24" />
            <stroke
                android:width="1dp"
                android:color="#1A222D" />
        </shape>
    </item>
    <item>
        <shape android:shape="oval">
            <solid android:color="#1E2734" />
            <stroke
                android:width="1dp"
                android:color="#2A3646" />
        </shape>
    </item>
</selector>
```

---

## res/drawable/ic_light.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M12,2 A7,7 0,0 1,19 9 C19,11.4 17.8,13.4 16,14.6 V17 H8 V14.6 C6.2,13.4 5,11.4 5,9 A7,7 0,0 1,12 2 Z" />
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M9,18.4 h6 v1.4 h-6 z" />
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M10,20.6 h4 v1.2 h-4 z" />
</vector>
```

---

## res/drawable/ic_ac.xml

```xml
<?xml version="1.