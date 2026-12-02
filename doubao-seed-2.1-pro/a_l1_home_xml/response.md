**res/values/colors.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="screen_bg">#FCFAF2</color>
    <color name="text_primary">#111111</color>
    <color name="text_secondary">#6E6E6E</color>
    <color name="logo_bg_start">#F9E4A8</color>
    <color name="logo_bg_end">#FDF5D2</color>
    <color name="icon_circle_bg">#F9E9B4</color>
    <color name="quick_arrow_bg">#E9E7DE</color>
    <color name="mix_button_bg">#B7E7C8</color>
    <color name="daily_card_start">#7A7210</color>
    <color name="daily_card_center">#5E6B2E</color>
    <color name="daily_card_end">#3F6A45</color>
    <color name="song_item_bg">#F2F0E6</color>
    <color name="white">#FFFFFFFF</color>
    <color name="black">#000000</color>
</resources>
```

**res/drawable/bg_logo_pill.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="@color/logo_bg_start"
        android:endColor="@color/logo_bg_end"
        android:angle="0" />
    <corners android:radius="32dp" />
</shape>
```

**res/drawable/bg_circle_yellow.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/icon_circle_bg" />
</shape>
```

**res/drawable/bg_quick_arrow.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/quick_arrow_bg" />
    <corners android:radius="28dp" />
</shape>
```

**res/drawable/bg_mix_button.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/mix_button_bg" />
</shape>
```

**res/drawable/bg_daily_mix_card.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="@color/daily_card_start"
        android:centerColor="@color/daily_card_center"
        android:endColor="@color/daily_card_end"
        android:angle="0" />
    <corners
        android:topLeftRadius="36dp"
        android:topRightRadius="36dp"
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp" />
</shape>
```

**res/drawable/bg_song_item.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/song_item_bg" />
    <corners android:radius="20dp" />
</shape>
```

**res/drawable/bg_more_button.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="#E3E1D6" />
</shape>
```

**res/drawable/ic_logo.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="36dp"
    android:height="36dp"
    android:viewportWidth="36"
    android:viewportHeight="36">
    <path
        android:fillColor="#6B5A10"
        android:pathData="M18,3C12,3 7,7 6,13c-1,7 4,13 11,15c1,0.3 2,-0.5 2,-1.6v-2.2c-4,-0.8 -7,-4 -7,-8c0,-4.5 3.6,-8.2 8,-8.2s8,3.7 8,8.2c0,1.4 -0.4,2.7 -1,3.8c-0.4,0.8 -0.2,1.8 0.5,2.3c0.8,0.5 1.8,0.3 2.3,-0.5C31,19.8 32,17.5 32,15C32,8.4 25.7,3 18,3zM18,12c-3.3,0 -6,2.7 -6,6s2.7,6 6,6s6,-2.7 6,-6s-2.7,-6 -6,-6z" />
</vector>
```

**res/drawable/ic_cloud.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp"
    android:height="26dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#111111"
        android:pathData="M19.35,10.04C18.67,6.59 15.64,4 12,4 9.11,4 6.6,5.64 5.35,8.04 2.34,8.36 0,10.91 0,14c0,3.31 2.69,6 6,6h13c2.76,0 5,-2.24 5,-5 0,-2.64 -2.05,-4.78 -4.65,-4.96z" />
</vector>
```

**res/drawable/ic_settings.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="26dp"
    android:height="26dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#111111"
        android:pathData="M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94 0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94l-0.36,-2.54c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41l-0.36,2.54c-0.59,0.24 -1.13,0.57 -1.62,0.94l-2.39,-0.96c-0.22,-0.08 -0.47,0 -0.59,0.22l-1.92,3.32c-0.12,0.22 -0.07,0.47 0.12,0.61l2.03,1.58c-0.05,0.3 -0.09,0.63 -0.09,0.94s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61l-2.01,-1.58zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6 3.6,1.62 3.6,3.6 -1.62,3.6 -3.6,3.6z" />
</vector>
```

**res/drawable/ic_arrow_right.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#3A3A3A"
        android:pathData="M8.59,16.59L13.17,12 8.59,7.41 10,6l6,6 -6,6z" />
</vector>
```

**res/drawable/ic_shuffle.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="48dp"
    android:height="48dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#111111"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

**res/drawable/ic_more.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#111111"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

**res/drawable/cover_jind_mahi.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="#D89A4C"
       :centerColor="#C98A3A"
        android:endColor="#8C5A1F"
        android:angle="45" />
    <corners android:radius="28dp" />
</shape>
```

**res/drawable/cover_zikar.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="#F2E8A0"
       :centerColor="#E84877"
        android:endColor="#B81E52"
        android:angle="0" />
    <corners android:radius="28dp" />
    <stroke android:width="3dp" android:color="#E04070" />
</shape>
```

**res/drawable/cover_mangda.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="#1A1A1A"
       :centerColor="#2B2B2B"
        android:endColor="#0A0A0A"
        android:angle="0" />
    <corners android:radius="28dp" />
</shape>
```

**res/drawable/cover_attach.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:startColor="#F2F2F2"
       :centerColor="#B8B8B8"
        android:endColor="#1A1A1A"
        android:angle="90" />
    <corners android:radius="14dp" />
</shape>
```

**res/drawable/cover_daily_1.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:startColor="#F5F5F5"
        android:endColor="#888888"
        android:angle="45" />
    <stroke android:width="3dp" android:color="#FFFFFF" />
</shape>
```

**res/drawable/cover_daily_2.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com