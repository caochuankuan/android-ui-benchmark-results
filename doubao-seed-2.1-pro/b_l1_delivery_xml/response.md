### 设计思路

整体采用外卖场景常见的暖橙品牌色，搭配浅灰地图底图与白色圆角卡片，保证配送信息醒目且层级清晰。顶部使用自定义 `View` + `Canvas` 绘制模拟街道、配送弧线、商家与用户标记，并让骑手图标沿路径缓慢移动。订单状态卡片上浮覆盖地图，强化实时追踪的视觉焦点；下方通过统一的 20dp 圆角卡片承载骑手、餐品与费用信息。费用明细默认展示核心金额，点击后展开包装费、优惠等细项，倒计时与进度状态由 `MainActivity` 模拟实时更新。

## res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="brand_primary">#FF6B35</color>
    <color name="brand_primary_dark">#E85524</color>
    <color name="brand_secondary">#FFB703</color>
    <color name="brand_soft">#FFF1EA</color>

    <color name="page_bg">#F6F7F9</color>
    <color name="surface">#FFFFFF</color>
    <color name="text_primary">#17181C</color>
    <color name="text_secondary">#68707D</color>
    <color name="text_tertiary">#9AA1AC</color>
    <color name="divider">#EEF0F4</color>

    <color name="map_bg_top">#EAF5F4</color>
    <color name="map_bg_bottom">#DCE7EB</color>
    <color name="map_road">#FFFFFF</color>
    <color name="map_road_minor">#F7FAFC</color>
    <color name="map_block">#D8E3E0</color>
    <color name="map_route">#FF6B35</color>
    <color name="map_route_soft">#33FF6B35</color>

    <color name="success">#22A35A</color>
    <color name="warning">#FFB020</color>
    <color name="discount">#E84A4A</color>

    <color name="star">#FFB703</color>
    <color name="avatar_bg">#FFE4D5</color>

    <color name="tracker_inactive">#D8DDE5</color>
    <color name="tracker_upcoming">#AEB6C2</color>

    <color name="food_orange">#FFF0E3</color>
    <color name="food_green">#E9F7EF</color>
    <color name="food_purple">#F1ECFF</color>
    <color name="food_blue">#E9F3FF</color>
</resources>
```

## res/values/strings.xml

```xml
<resources>
    <string name="app_name">实时外卖追踪</string>
</resources>
```

## res/values/themes.xml

```xml
<resources xmlns:tools="http://schemas.android.com/tools">
    <style name="Theme.FoodDeliveryTracker" parent="Theme.MaterialComponents.DayNight.NoActionBar">
        <item name="colorPrimary">@color/brand_primary</item>
        <item name="colorPrimaryVariant">@color/brand_primary_dark</item>
        <item name="colorOnPrimary">#FFFFFF</item>
        <item name="colorSecondary">@color/brand_secondary</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@color/page_bg</item>
        <item name="android:windowLightStatusBar">false</item>
        <item name="android:windowLightNavigationBar" tools:targetApi="o_mr1">true</item>
    </style>
</resources>
```

## res/drawable/bg_page.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/page_bg" />
</shape>
```

## res/drawable/bg_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="20dp" />
</shape>
```

## res/drawable/bg_status_highlight.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="#FFF5EE"
        android:endColor="#FFF9F4" />
    <corners android:radius="16dp" />
    <stroke
        android:width="1dp"
        android:color="#FFE3D4" />
</shape>
```

## res/drawable/bg_brand_soft.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/brand_soft" />
    <corners android:radius="999dp" />
</shape>
```

## res/drawable/bg_success_soft.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#E9F8EF" />
    <corners android:radius="999dp" />
</shape>
```

## res/drawable/bg_rating_tag.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFF8E8" />
    <corners android:radius="999dp" />
</shape>
```

## res/drawable/bg_avatar.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="135"
        android:startColor="#FF8A50"
        android:endColor="#FFC08D" />
</shape>
```

## res/drawable/bg_btn_primary.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="#FF7A40"
        android:endColor="#FF5C28" />
    <corners android:radius="14dp" />
</shape>
```

## res/drawable/bg_btn_secondary.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#FFF6F1" />
    <corners android:radius="14dp" />
    <stroke
        android:width="1dp"
        android:color="#FFE0D1" />
</shape>
```

## res/drawable/bg_food_orange.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/food_orange" />
    <corners android:radius="14dp" />
</shape>
```

## res/drawable/bg_food_green.xml

```xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/food_green" />
    <corners android:radius="14dp" />
</shape>
```

## res/drawable/bg_food_purple.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/food_purple" />
    <corners android:radius="14dp" />
</shape>
```

## res/drawable/bg_food_blue.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/food_blue" />
    <corners android:radius="14dp" />
</shape>
```

## res/drawable/ic_bike.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M5.5,17.5m-3.2,0a3.2,3.2 0,1 1,6.4 0a3.2,3.2 0,1 1,-6.4 0" />
    <path
        android:fillColor="#17181C"
        android:pathData="M5.5,17.5m-2.1,0a2.1,2.1 0,1 1,4.2 0a2.1,2.1 0,1 1,-4.2 0" />
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M18.5,17.5m-3.2,0a3.2,3.2 0,1 1,6.4 0a3.2,3.2 0,1 1,-6.4 0" />
    <path
        android:fillColor="#17181C"
        android:pathData="M18.5,17.5m-2.1,0a2.1,2.1 0,1 1,4.2 0a2.1,2.1 0,1 1,-4.2 0" />
    <path
        android:strokeColor="#FFFFFF"
        android:strokeWidth="1.7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="#00000000"
        android:pathData="M5.6,17.3L9.2,12.2H14.8L18.2,17.3M9.2,12.2L11.2,8.4H13.6M14.8,12.2L13.2,8.4M8,8.4H10.2" />
</vector>
```

## res/drawable/ic_store.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M4,9L5.4,4.8H18.6L20,9C20,10.2 19.2,11.1 18.1,11.4C17.2,11.7 16.2,11.2 15.7,10.4C15.2,11.2 14.2,11.8 13.1,11.8C12,11.8 11,11.2 10.5,10.4C10,11.2 9,11.7 8,11.4C6.9,11.1 4,10.2 4,9Z" />
    <path
        android:fillColor="#FFFFFF"
        android:fillAlpha="0.92"
        android:pathData="M6,12.2V19H18V12.2C17.1,12.4 16.2,12.3 15.4,11.9V19H8.6V11.9C7.8,12.3 6.9,12.4 6,12.2Z" />
    <path
        android:fillColor="#FF6B35"
        android:pathData="M10.5,15H13.5V19H10.5Z" />
</vector>
```

## res/drawable/ic_home.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M12,3.2L20,10.2V20H14.8V14.5H9.2V20H4V10.2L12,3.2Z" />
    <path
        android:fillColor="#FF6B35"
        android:pathData="M10.8,18V13.6H13.2V18H18V11.1L12,5.7L6,11.1V18H10.8Z" />
</vector>
```

## res/drawable/ic_phone.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M6.7,4.2C6.3,3.3 5.4,2.8 4.4,2.8H3.4C2.6,2.8 2,3.4 2,4.2C2,11.8 8.2,18 15.8,18C16.6,18 17.2,17.4 17.2,16.6V15.6C17.2,14.6 16.7,13.7 15.8,13.3L13.7,12.3C12.9,11.9 11.9,12.1 11.3,12.7L10.6,13.4C9.2,12.7 7.3,10.8 6.6,9.4L7.3,8.7C7.9,8.1 8.1,7.1 7.7,6.3L6.7,4.2Z" />
</vector>
```

## res/drawable/ic_tip.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">
    <path
        android:fillColor="#FF6B35"
        android:pathData="M10,1.8L12.1,6.4L17.2,6.8L13.4,10.1L14.5,15L10,12.3L5.5,15L6.6,10.1L2.8,6.8L7.9,6.4L10,1.8Z" />
</vector>
```

## res/drawable/ic_star.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android: