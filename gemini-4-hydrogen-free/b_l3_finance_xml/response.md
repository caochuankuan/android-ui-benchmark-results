### 设计思路简述

本页面采用现代私人银行（Modern Fintech Light）视觉语言，以浅冷灰（`#F4F6FA`）为画布底色、纯白微边框卡片构建清晰的信息层级，并通过深靛蓝渐变总资产主卡形成视觉焦点与权威感。色彩语义遵循国内理财习惯，以珊瑚红（`#E5484D`）标识正收益、翡翠绿（`#12B76A`）标识负收益，并使用天蓝、钴蓝与琥珀金区分现金、固收与权益三类资产。数据可视化部分完全基于原生 `Canvas` 实现平滑贝塞尔渐变折线图（支持触摸查值与 7 日/1 月周期切换）及圆环比例图，同时确保与总资产、持仓明细保持严格的数据联动与隐私脱敏同步。

---

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 页面与卡片背景 -->
    <color name="bg_page">#F4F6FA</color>
    <color name="bg_card">#FFFFFF</color>
    <color name="bg_card_subtle">#F8FAFC</color>
    <color name="stroke_card">#E8EEF5</color>
    <color name="divider_line">#EDF2F7</color>

    <!-- 总资产主卡渐变 -->
    <color name="hero_gradient_start">#121B2E</color>
    <color name="hero_gradient_center">#1C2B45</color>
    <color name="hero_gradient_end">#243B61</color>

    <!-- 品牌主色 -->
    <color name="primary_blue">#2F6BFF</color>
    <color name="primary_blue_light">#EEF4FF</color>

    <!-- 文字层级 -->
    <color name="text_primary">#0F172A</color>
    <color name="text_secondary">#64748B</color>
    <color name="text_tertiary">#94A3B8</color>
    <color name="text_on_dark">#FFFFFF</color>
    <color name="text_on_dark_muted">#B8C7E0</color>

    <!-- 涨跌语义色（红涨绿跌） -->
    <color name="gain_red">#E5484D</color>
    <color name="gain_red_bg">#FEF2F2</color>
    <color name="gain_red_on_dark">#FF7B7F</color>
    <color name="loss_green">#12B76A</color>
    <color name="loss_green_bg">#ECFDF5</color>
    <color name="loss_green_on_dark">#4ADE80</color>

    <!-- 资产分布图表色 -->
    <color name="chart_cash">#38BDF8</color>
    <color name="chart_fixed">#2F6BFF</color>
    <color name="chart_equity">#F59E0B</color>

    <!-- 风险标签色 -->
    <color name="risk_low_text">#0284C7</color>
    <color name="risk_low_bg">#E0F2FE</color>
    <color name="risk_mid_low_text">#2563EB</color>
    <color name="risk_mid_low_bg">#DBEAFE</color>
    <color name="risk_mid_text">#D97706</color>
    <color name="risk_mid_bg">#FEF3C7</color>
    <color name="risk_high_text">#DC2626</color>
    <color name="risk_high_bg">#FEE2E2</color>
</resources>
```

---

### `res/drawable/bg_hero_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:centerColor="@color/hero_gradient_center"
        android:endColor="@color/hero_gradient_end"
        android:startColor="@color/hero_gradient_start"
        android:type="linear" />
    <corners android:radius="20dp" />
    <stroke
        android:width="1dp"
        android:color="#26FFFFFF" />
</shape>
```

---

### `res/drawable/bg_hero_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#1FFFFFFF" />
    <corners android:radius="100dp" />
    <stroke
        android:width="0.75dp"
        android:color="#33FFFFFF" />
</shape>
```

---

### `res/drawable/bg_hero_metric_box.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#14FFFFFF" />
    <corners android:radius="14dp" />
    <stroke
        android:width="0.75dp"
        android:color="#1FFFFFFF" />
</shape>
```

---

### `res/drawable/bg_card_surface.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="18dp" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_card" />
</shape>
```

---

### `res/drawable/bg_holding_item.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card_subtle" />
    <corners android:radius="14dp" />
    <stroke
        android:width="1dp"
        android:color="@color/stroke_card" />
</shape>
```

---

### `res/drawable/bg_segment_container.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#F1F5F9" />
    <corners android:radius="10dp" />
</shape>
```

---

### `res/drawable/bg_segment_active.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bg_card" />
    <corners android:radius="8dp" />
    <stroke
        android:width="0.75dp"
        android:color="#E2E8F0" />
</shape>
```

---

### `res/drawable/bg_sort_pill_active.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/primary_blue_light" />
    <corners android:radius="100dp" />
    <stroke
        android:width="1dp"
        android:color="@color/primary_blue" />
</shape>
```

---

### `res/drawable/bg_sort_pill_inactive.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#F1F5F9" />
    <corners android:radius="100dp" />
</shape>
```

---

### `res/drawable/bg_action_icon_circle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/primary_