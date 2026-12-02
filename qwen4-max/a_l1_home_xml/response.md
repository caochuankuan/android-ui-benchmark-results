# PixelMusic UI 还原实现

以下是根据设计图精确还原的完整 Android 实现。色值、间距、圆角均从设计图提取。

## res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="cream_bg">#FBF4E3</color>
    <color name="chip_yellow">#F7E8A3</color>
    <color name="ink_primary">#201A17</color>
    <color name="ink_secondary">#6E6A5E</color>
    <color name="arrow_btn_bg">#E6E2D5</color>
    <color name="mint_green">#B9E5C3</color>
    <color name="daily_gradient_start">#4C5F26</color>
    <color name="daily_gradient_end">#6E8B4F</color>
    <color name="song_card_bg">#FFFCF6</color>
    <color name="white">#FFFFFF</color>
    <color name="logo_olive">#6B7A3A</color>
</resources>
```

## res/drawable/bg_chip_yellow.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/chip_yellow" />
    <corners android:radius="22dp" />
</shape>
```

## res/drawable/bg_circle_yellow.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/chip_yellow" />
</shape>
```

## res/drawable/bg_arrow_button.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/arrow_btn_bg" />
    <corners android:radius="18dp" />
</shape>
```

## res/drawable/bg_circle_mint.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mint_green" />
</shape>
```

## res/drawable/bg_daily_mix.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="@color/daily_gradient_start"
        android:endColor="@color/daily_gradient_end"
        android:type="linear" />
    <corners android:radius="16dp" />
</shape>
```

## res/drawable/bg_song_card.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/song_card_bg" />
    <corners android:radius="12dp" />
</shape>
```

## res/drawable/bg_round_12.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="12dp" />
</shape>
```

## res/drawable/bg_round_8.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="8dp" />
</shape>
```

## res/drawable/ic_logo.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"