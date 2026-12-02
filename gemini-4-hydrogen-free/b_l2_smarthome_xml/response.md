### 设计思路

1. **色彩与视觉层级**：采用「浅灰白画布（`#F4F6FA`）+ 深靛蓝环境主卡（`#1E2B40`→`#141D2C`）+ 极简白卡片」的高对比明暗层级，突出顶部环境数据与下方可交互控件的主次关系；同时为不同设备赋予语义化功能色（主灯琥珀金 `#F59E0B`、空调冰川蓝 `#0EA5E9`、窗帘薄荷青 `#14B8A6`、净化器翡翠绿 `#10B981`），让状态一眼可辨。
2. **布局与空间秩序**：使用 `ConstraintLayout` 配合 `NestedScrollView` 与底部固定操作栏实现稳定适配，核心设备区采用等宽双列约束网格（`horizontal_weight="1"`）确保同行卡片等高对齐、留白均匀（`12dp` 间距、`20dp` 大圆角）。
3. **定制质感与状态反馈**：通过自定义矢量图标、渐变圆角卡片、双态描边切换、分段控制器与自定义 SeekBar 滑块增强触控质感；任何设备状态变更均实时联动设备运行计数、卡片激活态、场景匹配高亮以及底部全局总开关状态。

---

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Canvas & Surface -->
    <color name="bg_canvas">#F4F6FA</color>
    <color name="surface_card_active">#FFFFFF</color>
    <color name="surface_card_inactive">#F8FAFC</color>
    <color name="surface_bottom_bar">#FFFFFF</color>
    <color name="surface_segment_track">#EEF2F6</color>

    <!-- Hero Environment Card -->
    <color name="hero_gradient_start">#24344D</color>
    <color name="hero_gradient_end">#151E2E</color>
    <color name="hero_divider">#2B3D5B</color>
    <color name="hero_pill_bg">#2A3B57</color>

    <!-- Typography -->
    <color name="text_primary">#18202C</color>
    <color name="text_secondary">#64748B</color>
    <color name="text_muted">#94A3B8</color>
    <color name="text_on_dark">#FFFFFF</color>
    <color name="text_on_dark_muted">#9FB0C7</color>

    <!-- Borders & Dividers -->
    <color name="border_subtle">#E5EAF2</color>
    <color name="border_active_card">#D6E0F5</color>

    <!-- Brand & Semantic Accents -->
    <color name="accent_indigo">#3B5BDB</color>
    <color name="accent_indigo_soft">#EDF2FF</color>

    <!-- Device Functional Colors -->
    <color name="light_amber">#F59E0B</color>
    <color name="light_amber_soft">#FEF3C7</color>

    <color name="ac_blue">#0EA5E9</color>
    <color name="ac_blue_soft">#E0F2FE</color>

    <color name="curtain_teal">#0D9488</color>
    <color name="curtain_teal_soft">#CCFBF1</color>

    <color name="purifier_emerald">#10B981</color>
    <color name="purifier_emerald_soft">#D1FAE5</color>

    <color name="status_good">#34D399</color>
    <color name="danger_red">#EF4444</color>
    <color name="danger_red_soft">#FEE2E2</color>

    <!-- Controls -->
    <color name="switch_track_off">#CBD5E1</color>
    <color name="switch_track_on">#3B5BDB</color>
    <color name="seekbar_track_bg">#E2E8F0</color>
</resources>
```

---

### `res/drawable/bg_env_hero_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="135"
        android:startColor="@color/hero_gradient_start"
        android:endColor="@color/hero_gradient_end" />
    <corners android:radius="24dp" />
</shape>
```

---

### `res/drawable/bg_hero_pill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/hero_pill_bg" />
    <corners android:radius="100dp" />
</shape>
```

---

### `res/drawable/bg_device_card_active.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_card_active" />
    <stroke
        android:width="1dp"
        android:color="@color/border_active_card" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_device_card_inactive.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_card_inactive" />
    <stroke
        android:width="1dp"
        android:color="@color/border_subtle" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_scene_selected.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape