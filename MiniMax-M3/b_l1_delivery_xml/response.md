整体采用“暖橙品牌色＋深灰地图＋雾白卡片”的视觉体系，突出骑手位置、送达倒计时与实付金额三个核心焦点。页面以地图为视觉入口，订单状态卡略微悬浮叠加在地图底部，向下依次组织骑手、餐品和费用信息，形成清晰的任务层级。地图与四段进度条均采用 Canvas 自绘，辅以矢量图标、状态色和细腻的按压反馈，保证预览效果与运行效果一致。所有交互均基于完整 Mock 数据实现，包括倒计时联动、状态切换、费用展开、联系骑手和打赏选择，并通过 ViewBinding 完成绑定。

---

## 一、基础资源

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="primary">#FF6A3D</color>
    <color name="primary_dark">#E9552A</color>
    <color name="primary_soft">#FFF0E9</color>

    <color name="text_primary">#17212B</color>
    <color name="text_secondary">#697586</color>
    <color name="text_tertiary">#9AA3AF</color>

    <color name="page_background">#F4F6F8</color>
    <color name="surface">#FFFFFF</color>
    <color name="divider">#ECEEF1</color>

    <color name="success">#2BAE66</color>
    <color name="success_soft">#E7F7EF</color>
    <color name="rating">#F5A623</color>
    <color name="rating_soft">#FFF6E1</color>

    <color name="map_land">#EDF1E7</color>
    <color name="map_block">#E4E9DC</color>
    <color name="map_block_alt">#E9EDE2</color>
    <color name="map_park">#D8E8D1</color>
    <color name="map_road">#FFFFFF</color>
    <color name="map_road_shadow">#D9DED4</color>

    <color name="white">#FFFFFF</color>
    <color name="black">#000000</color>
    <color name="transparent">#00000000</color>
</resources>
```

### `app/src/main/res/values/strings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">美味达</string>
</resources>
```

### `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.DeliveryTracker" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:windowNoTitle">true</item>
        <item name="android:windowBackground">@color/page_background</item>
        <item name="android:colorAccent">@color/primary</item>
        <item name="colorAccent">@color/primary</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@android:color/transparent</item>
        <item name="android:windowLightStatusBar">false</item>
        <item name="android:windowDrawsSystemBarBackgrounds">true</item>
        <item name="android:windowActionModeOverlay">true</item>
    </style>
</resources>
```

---

## 二、Drawable 资源

### `app/src/main/res/drawable/bg_page.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="#FAFBFC"
        android:endColor="#F2F4F7" />
</shape>
```

### `app/src/main/res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="24dp" />
    <stroke
        android:width="1dp"
        android:color="@color/divider" />
</shape>
```

### `app/src/main/res/drawable/bg_map_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#E8FFFFFF" />
    <corners android:radius="14dp" />
    <stroke
        android:width="1dp"
        android:color="#55FFFFFF" />
</shape>
```

### `app/src/main/res/drawable/bg_live_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#26FFFFFF" />
    <corners android:radius="50dp" />
    <stroke
        android:width="1dp"
        android:color="#40FFFFFF" />
</shape>
```

### `app/src/main/res/drawable/bg_avatar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="315"
        android:startColor="#FFE6D7"
        android:endColor="#FFC4A8" />
</shape>
```

### `app/src/main/res/drawable/bg_rating_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/rating_soft" />
    <corners android:radius="10dp" />
</shape>
```

### `app/src/main/res/drawable/bg_primary_action.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/primary_d