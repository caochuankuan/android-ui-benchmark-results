### res/values/colors.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_bg">#FAF6FB</color>
    <color name="top_bar_bg">#ECE3EE</color>
    <color name="primary_purple">#7A3D8C</color>
    <color name="eq_card_bg">#F4EDF6</color>
    <color name="eq_track_bg">#E0D8E2</color>
    <color name="bubble_bg">#F4C7F1</color>
    <color name="text_primary">#1A101F</color>
    <color name="text_secondary">#55495A</color>
    <color name="preset_selected_text">#FFFFFF</color>
    <color name="preset_tag_bg">#E4D8E7</color>
    <color name="effect_card_bg">#FBF8FC</color>
    <color name="arc_bg_color">#E3DCE5</color>
    <color name="switch_off_track">#E9E3EB</color>
    <color name="switch_off_border">#D3CCD5</color>
    <color name="switch_off_thumb">#7A727D</color>
    <color name="indicator_inactive">#E0D8E2</color>
    <color name="dark_thumb">#444047</color>
    <color name="white">#FFFFFF</color>
</resources>
```

---

### res/drawable/bg_preset_selected.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/primary_purple"/>
    <corners android:radius="32dp"/>
</shape>
```

### res/drawable/bg_preset_unselected.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white"/>
    <corners android:radius="32dp"/>
</shape>
```

### res/drawable/bg_eq_card.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/eq_card_bg"/>
    <corners android:radius="28dp"/>
</shape>
```

### res/drawable/bg_effect_card.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/effect_card_bg"/>
    <corners android:radius="28dp"/>
</shape>
```

### res/drawable/bg_value_bubble.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/bubble_bg"/>
</shape>
```

### res/drawable/bg_preset_tag.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/preset_tag_bg"/>
    <corners android:radius="28dp"/>
</shape>
```

### res/drawable/bg_circle_power.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/primary_purple"/>
</shape>
```

### res/drawable/eq_seekbar_drawable.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <solid android:color="@color/eq_track_bg"/>
            <corners android:radius="28dp"/>
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <solid android:color="@color/primary_purple"/>
                <corners android:radius="28dp"/>
            </shape>
        </clip>
    </item>
</layer-list>
```

### res/drawable/ic_eq_thumb.xml
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="48dp"
    android:height="48dp"
    android:viewportWidth="48"
    android:viewportHeight="48">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M24,2C26.2,2 28,3.8 28,6C28,7.1 27.5,8.1 26.8,8.8C28.7,9.3 30.5,10.2 32.1,11.4C33.1,10.3 34.7,9.9 36.2,10.4C38.4,11.2 39.6,13.6 38.8,15.8C38.4,16.9 37.5,17.8 36.4,18.2C37.4,20 38,22 38,24C38,26 37.4,28 36.4,29.8C37.5,30.2 38.4,31.1 38.8,32.2C39.6,34.4 38.4,36.8 36.2,37.6C34.7,38.1 33.1,37.7 32.1,36.6C30.5,37.8 28.7,38.7 26.8,39.2C27.5,39.9 28,40.9 28,42C28,44.2 26.2,46 24,46C21.8,46 20,44.2 20,42C20,40.9 20.5,39.9 21.2,39.2C19.3,38.7 17.5,37.8 15.9,36.6C14.9,37.7 13.3,38.1 11.8,37.6C9.6,36.8 8.4,34.4 9.2,32.2C9.6,31.1 10.5,30.2 11.6,29.8C10.6,28 10,26 10,24C10,22 10.6,20 11.6,18.2C10.5,17.8 9.6,16.9 9.2,15.8C8.4,13.6 9.6,11.2 11.8,10.4C13.3,9.9 14.9,10.3 15.9,11.4C17.5,10.2 19.3,9.3 21.2,8.8C20.5,8.1 20,7.1 20,6C20,3.8 21.8,2 24,2Z"/>
</vector>
```

### res/drawable/ic_back.xml
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/text_primary">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z"/>
</vector>
```

### res/drawable/ic_wave.xml
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/text_primary">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M3,12v-2c0,-0.55 0.45,-1 1,-1s1,0.45 1,1v2c0,0.55 -0.45,1 -1,1s-1,-0.45 -1,-1zM7,8v8c0,0.55 0.45,1 1,1s1,-0.45 1,-1v-8c0,-0.55 -0.45,-1 -1,-1s-1,0.45 -1,1zM13,4v16c0,0.55 0.45,1 1,1s1,-0.45 1,-1V4c0,-0.55 -0.45,-1 -1,-1s-1,0.45 -1,1zM17,8v8c0,0.55 0.45,1 1,1s1,-0.45 1,-1v-8c0,-0.55 -0.45,-1 -1,-1s-1,0.45 -1,1zM21,11v2c0,0.55 0.45,1 1,1s1,-0.45 1,-1v-2c0,-0.55 -0.45,-1 -1,-1s-1,0.45 -1,1z"/>
</vector>
```

### res/drawable/ic_power.xml
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/white">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M13,3h-2v10h2L13,3zM17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.41L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z"/>
</vector>
```

### res/drawable/ic_bass_wave.xml
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="48dp"
    android:height="160dp"
    android:viewportWidth="48"
    android:viewportHeight="160">
    <path
        android:strokeColor="@color/primary_purple"
        android:strokeWidth="6"
        android:fillColor="#00000000"
        android:pathData="M24,4C32,4 40,12 40,20C40,28 8,36 8,44C8,52 40,60 40,68C40,76 8,84 8,92C8,100 40,108 40,116C40,124 32,132 24,132"/>
    <path
        android:fillColor="@color/primary_purple"
        android:pathData="M24,0m-10,0a10,10 0,1 1,20 0a10,10 0,1 1,-20 0"/>
</vector>
```

### res/drawable/bg_gauge_arc.xml
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="240dp"
    android:height="140dp"
    android:viewportWidth="240"
    android:viewportHeight="140">
    <path
        android:strokeColor="@color/arc_bg_color"
        android:strokeWidth="3"
        android:fillColor="#00000000"
        android:pathData="M20,130 A100,100 0 0 1 220,130"/>
</vector>
```

### res/drawable/bg_dark_circle.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/dark_thumb"/>
    <size android:width="28dp" android:height="28dp"/>
</shape>
```

### res/drawable/dot_selected.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/primary_purple"/>
    <size android:width="16dp" android:height="16dp"/>
</shape>
```

### res/drawable/dot_unselected.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/indicator_inactive"/>
    <size android:width="12dp" android:height="12dp"/>
</shape>
```

### res/drawable/bg_switch_on.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/primary_purple"/>
    <corners android:radius="20dp"/>
    <size android:width="72dp" android:height="40dp"/>
</shape>
```

### res/drawable/bg_switch_thumb_white.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/white"/>
    <size android:width="32dp" android:height="32dp"/>
</shape>
```

### res/drawable/bg_switch_off.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/switch_off_track"/>
    <stroke android:width="1dp" android:color="@color/switch_off_border"/>
    <corners android:radius="20dp"/>
    <size android:width="72dp" android:height="40dp"/>
</shape>
```

### res/drawable/bg_switch_thumb_gray.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android