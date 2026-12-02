下面给出可直接放入 Android 项目的完整资源与实现代码。布局按 360dp 宽设计稿进行还原，并使用 ConstraintLayout、RecyclerView、ViewBinding、圆角及渐变 Drawable。

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="app_white">#FFFFFFFF</color>
    <color name="app_black">#FF080808</color>
    <color name="text_primary">#FF0B0B0B</color>
    <color name="text_secondary">#FF7D7D7D</color>
    <color name="text_tertiary">#FF989898</color>
    <color name="icon_gold">#FF9D8430</color>

    <color name="logo_pill">#FFF4F5C8</color>
    <color name="header_action">#FFF7F7DE</color>
    <color name="arrow_button">#FFEFEFEF</color>
    <color name="shuffle_button">#FFB7F3CC</color>
    <color name="shuffle_icon">#FF17452D</color>

    <color name="daily_mix_start">#FF3E5421</color>
    <color name="daily_mix_center">#FF4D6634</color>
    <color name="daily_mix_end">#FF5C744A</color>
    <color name="daily_mix_title">#FFF8F8F2</color>
    <color name="daily_mix_subtitle">#FFE2E5D9</color>

    <color name="more_button">#FFF4F4F4</color>
    <color name="album_border">#FFE7E7E7</color>
</resources>
```

### `res/drawable/bg_app_surface.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/app_white" />
    <corners
        android:topLeftRadius="30dp"
        android:topRightRadius="30dp" />
</shape>
```

### `res/drawable/bg_logo_pill.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/logo_pill" />
    <corners android:radius="20dp" />
</shape>
```

### `res/drawable/bg_header_action.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/header_action" />
</shape>
```

### `res/drawable/bg_arrow_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/arrow_button" />
    <corners android:radius="19dp" />
</shape>
```

### `res/drawable/bg_shuffle_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/shuffle_button" />
</shape>
```

### `res/drawable/bg_daily_mix_header.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:centerColor="@color/daily_mix_center"
        android:endColor="@color/daily_mix_end"
        android:startColor="@color/daily_mix_start"
        android:type="linear" />
    <corners
        android:topLeftRadius="24dp"
        android:topRightRadius="24dp" />
</shape>
```

### `res/drawable/bg_daily_mix_body.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/app_white" />
    <corners android:radius="24dp" />
</shape>
```

### `res/drawable/bg_more_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/more_button" />
</shape>
```

### `res/drawable/bg_album_cover.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/app_white" />
    <stroke
        android:width="0.5dp"
        android:color="@color/album_border" />
    <corners android:radius="12dp" />
</shape>
```

### `res/drawable/bg_small_cover.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/app_white" />
    <corners android:radius="4dp" />
</shape>
```

### `res/drawable/ic_brand_note.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M9.4,3.5 C7,4.2 7.1,6.9 9.8,7.2 C11.9,7.4 13.4,5.7 15.8,4.7 C17.4,4 19.1,4.8 18.7,6.4 C18.2,8.5 14.6,9.1 12.1,7.7"
        android:strokeColor="@color/icon_gold"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2.2" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M9.9,7 C10.2,10.3 8.7,12.8 8.5,16.2 C8.3,19.1 9.9,21.1 12,20.4 C14,19.8 14,17.1 12.2,16.6 C10.8,16.2 9.8,17 9.9,18.2"
        android:strokeColor="@color/icon_gold"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2.2" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M11.5,5.6 L16.1,3.8"
        android:strokeColor="@color/icon_gold"
        android:strokeLineCap="round"
        android:strokeWidth="2.2" />
</vector>
```

### `res/drawable/ic_cloud.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/app_black"
        android:pathData="M7,18 C4.2,18 2,15.8 2,13 C2,10.5 3.9,8.5 6.4,8.1 C7.2,5.1 9.6,2.8 12.7,2.8 C16.1,2.8 18.8,5.5 19,8.9 C20.7,9.3 22,10.8 22,12.6 C22,15.6 19.6,18 16.6,18 Z" />
</vector>
```

### `res/drawable/ic_settings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/app_black"
        android:fillType="evenOdd"
        android:pathData="M19.43,12.98 C19.47,12.66 19.5,12.33 19.5,12 C19.5,11.67 19.47,11.34 19.43,11.02 L21.54,9.37 C21.73,9.22 21.78,8.95 21.66,8.73 L19.66,5.27 C19.54,5.05 19.27,4.97 19.05,5.05 L16.56,6.05 C16.04,5.65 15.48,5.32 14.87,5.07 L14.49,2.42 C14.46,2.18 14.25,2 14,2 L10,2 C9.75,2 9.54,2.18 9.51,2.42 L9.13,5.07 C8.52,5.32 7.96,5.66 7.44,6.05 L4.95,5.05 C4.72,4.96 4.46,5.05 4.34,5.27 L2.34,8.73 C2.21,8.95 2.27,9.22 2.46,9.37 L4.57,11.02 C4.53,11.34 4.5,11.67 4.5,12 C4.5,12.33 4.53,12.66 4.57,12.98 L2.46,14.63 C2.27,14.78 2.22,15.05 2.34,15.27 L4.34,18.73 C4.46,18.95 4.73,19.03 4.95,18.95 L7.44,17.95 C7.96,18.35 8.52,18.68 9.13,18.93 L9.51,21.58 C9.54,21.82 9.75,22 10,22 L14,22 C14.25,22 14.46,21.82 14.49,21.58 L14.87,18.93 C15.48,18.68 16.04,18.35 16.56,17.95 L19.05,18.95 C19.28,19.04 19.54,18.95 19.66,18.73 L21.66,15.27 C21.78,15.05 21.73,14.78 21.54,14.63 Z M12,15.5 A3.5,3.5 0 1,1 12,8 A3.5,3.5 0 1,1 12,15.5 Z" />
</vector>
```

### `res/drawable/ic_arrow_right.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M4,10 L15.5,10 M11.5,6 L15.5,10 L11.5,14"
        android:strokeColor="@color/text_primary"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.7" />
</vector>
```

### `res/drawable/ic_shuffle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/shuffle_icon"
        android:pathData="M10.59,9.17 L5.41,4 L4,5.41 L9.17,10.58 L10.59,9.17 Z M14.5,4 L16.54,6.04 L4,18.59 L5.41,20 L17.96,7.46 L20,9.5 L20,4 Z M14.83,13.41 L13.41,14.82 L16.54,17.96 L14.5,20 L20,20 L20,14.5 L17.96,16.54 L14.83,13.41 Z" />
</vector>
```

### `res/drawable/ic_more_vertical.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/text_primary"
        android:pathData="M12,4 A2,2 0 1,0 12,8 A2,2 0 1,0 12,4 Z" />

    <path
        android:fillColor="@color/text_primary"
        android:pathData="M12,10 A2,2 0 1,0 12,14 A2,2 0 1,0 12,10 Z" />

    <path
        android:fillColor="@color/text_primary"
        android:pathData="M12,16 A2,2 0 1,0 12,20 A2,2 0 1,0 12,16 Z" />
</vector>
```

### `res/drawable/ic_daily_mix_art.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="90dp"
    android:height="42dp"
    android:viewportWidth="90"
    android:viewportHeight="42">

    <path
        android:fillColor="#FFF4F2E9"
        android:pathData="M5,31 C12,22 21,21 31,24 C39,12 49,10 59,18 C68,11 79,15 86,25 L86,38 L5,38 Z" />

    <path
        android:fillColor="#FF191919"
        android:pathData="M13,7 C18,4 25,5 28,10 C31,15 28,23 23,27 L12,27 C8,20 8,12 13,7 Z" />

    <path
        android:fillColor="#FF3A3A3A"
        android:pathData="M26,5 C33,4 39,8 40,15 L37,28 L27,26 C31,20 30,12 26,5 Z" />

    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M34,8 C39,8 43,12 43,17 C43,22 39,26 34,26 C29,26 26,22 26,17 C26,12 29,8 34,8 Z" />

    <path
        android:fillColor="#FF151515"
        android:pathData="M37,4 C44,5 48,10 48,18 L45,28 L35,27 C39,20 40,12 37,4 Z" />

    <path
        android:fillColor="#FF171717"
        android:pathData="M56,5 C62,3 68,6 69,12 C70,18 66,24 61,27 L51,26 C49,18 50,9 56,5 Z" />

    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M61,8 C67,8 71,12 71,18 C71,23 67,27 61,27 C56,27 53,23 53,18 C53,12 56,8 61,8 Z" />

    <path
        android:fillColor="#FF101010"
        android:pathData="M65,3 C72,4 76,10 76,17 C76,23 73,29 68,31 L59,28 C64,21 67,12 65,3 Z" />

    <path
        android:fillColor="#FF171717"
        android:pathData="M14,28 C19,25 24,27 27,32 L30,39 L9,39 C9,34 10,30 14,28 Z" />
    <path
        android:fillColor="#FF171717"
        android:pathData="M53,27 C58,25 63,27 66,32 L69,39 L48,39 C48,34 49,29 53,27 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M2,25 C9,22 13,25 18,29 M74,30 C80,24 86,24 89,28"
        android:strokeColor="#FFD25050"
        android:strokeLineCap="round"
        android:strokeWidth="2" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M3,21 L6,18 L9,21 M81,19 L84,16 L87,19"
        android:strokeColor="#FFE8E8E8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="1.4" />
</vector>
```

### `res/drawable/cover_jind_mahi.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="120dp"
    android:height="112dp"
    android:viewportWidth="120"
    android:viewportHeight="112">

    <path
        android:fillColor="#FFE7B27F"
        android:pathData="M0,0 H120 V112 H0 Z" />

    <path
        android:fillColor="#FFF1C994"
        android:pathData="M0,28 C22,20 42,27 63,22 C82,18 100,22 120,17 L120,54 L0,54 Z" />

    <path
        android:fillColor="#FFF3D59C"
        android:pathData="M84,7 A10,10 0 1,0 84,27 A10,10 0 1,0 84,7 Z" />

    <path
        android:fillColor="#FF8E542B"
        android:pathData="M0,43 L5,37 L9,41 L13,31 L17,39 L22,35 L28,43 L34,38 L40,44 L47,37 L52,43 L58,39 L65,45 L0,55 Z" />

    <path
        android:fillColor="#FF704126"
        android:pathData="M0,48 C18,44 36,47 53,43 C73,39 96,45 120,41 L120,59 L0,59 Z" />

    <path
        android:fillColor="#FFC88D35"
        android:pathData="M0,56 C28,52 52,57 77,53 C94,50 106,53 120,50 L120,112 L0,112 Z" />

    <path
        android:fillColor="#FFD7A447"
        android:pathData="M0,68 C29,59 51,67 75,61 C95,56 109,62 120,58 L120,74 C94,75 72,79 46,75 C25,72 11,78 0,77 Z" />

    <path
        android:fillColor="#FF9A572F"
        android:pathData="M48,40 C52,34 60,34 64,40 C66,44 64,50 60,52 L51,51 C47,48 46,44 48,40 Z" />

    <path
        android:fillColor="#FFAD7047"
        android:pathData="M47,50 C53,46 62,46 67,51 L76,69 L70,84 L53,83 L44,68 Z" />

    <path
        android:fillColor="#FFC48758"
        android:pathData="M49,52 C42,58 38,68 36,78 L44,80 C49,70 54,63 59,57 Z" />

    <path
        android:fillColor="#FFB8784C"
        android:pathData="M64,51 C73,56 78,63 83,68 L77,74 C68,68 61,62 57,58 Z" />

    <path
        android:fillColor="#FF8E4D2E"
        android:pathData="M53,80 C48,86 45,92 45,98 L57,99 L61,83 Z" />
    <path
        android:fillColor="#FF8E4D2E"
        android:pathData="M66,80 C71,88 75,92 81,96 L74,101 L60,85 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M92,24 L103,24 M94,27 L107,27"
        android:strokeColor="#FFAD493F"
        android:strokeLineCap="round"
        android:strokeWidth="1.5" />
</vector>
```

### `res/drawable/cover_zikar.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="120dp"
    android:height="112dp"
    android:viewportWidth="120"
    android:viewportHeight="112">

    <path
        android:fillColor="#FFF09AB4"
        android:pathData="M0,0 H120 V112 H0 Z" />

    <path
        android:fillColor="#FFFAEBCB"
        android:pathData="M17,5 L24,8 L32,4 L40,8 L48,4 L56,8 L65,4 L73,8 L82,5 L91,9 L101,5 L106,18 L102,30 L106,42 L102,55 L106,68 L102,81 L105,94 L96,104 L83,101 L71,106 L59,102 L47,106 L35,102 L23,106 L13,96 L17,83 L13,70 L17,57 L13,44 L17,31 L13,19 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M18,8 L15,21 L18,34 L15,48 L18,61 L15,76 L18,91 L16,102 M103,10 L106,22 L103,36 L106,49 L103,63 L106,78 L103,95"
        android:strokeColor="#FFD53C70"
        android:strokeLineCap="round"
        android:strokeWidth="2.5" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M27,29 L34,45 L41,22 L49,47 L57,25 M64,27 L62,47 L73,47 M78,25 L91,25 L82,46 L92,46"
        android:strokeColor="#FFC92964"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="3.2" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M35,52 C48,47 67,48 82,52 M42,57 C57,54 69,55 78,58"
        android:strokeColor="#FFE05A83"
        android:strokeLineCap="round"
        android:strokeWidth="2" />

    <path
        android:fillColor="#FF171717"
        android:pathData="M26,60 C37,56 51,58 60,64 L70,76 L94,82 L91,101 L66,99 L55,86 L42,82 L30,82 Z" />

    <path
        android:fillColor="#FF303030"
        android:pathData="M54,48 C62,43 74,46 78,54 C81,61 77,70 70,73 L60,70 C54,66 51,54 54,48 Z" />

    <path
        android:fillColor="#FF171717"
        android:pathData="M54,51 C57,43 70,40 77,48 L80,57 C72,54 64,52 54,55 Z" />

    <path
        android:fillColor="#FF282828"
        android:pathData="M59,76 L72,72 L82,82 L77,93 L64,92 L55,84 Z" />

    <path
        android:fillColor="#FF242424"
        android:pathData="M27,63 C33,58 40,58 45,62 L47,75 L38,80 L28,77 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M19,17 L22,14 L25,17 M92,16 L95,13 L98,16 M17,87 L20,84 L23,87"
        android:strokeColor="#FFD83C75"
        android:strokeLineCap="round"
        android:strokeWidth="1.5" />
</vector>
```

### `res/drawable/cover_mangda.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="120dp"
    android:height="112dp"
    android:viewportWidth="120"
    android:viewportHeight="112">

    <path
        android:fillColor="#FF101010"
        android:pathData="M0,0 H120 V112 H0 Z" />

    <path
        android:fillColor="#FF242321"
        android:pathData="M0,112 C7,91 23,82 43,79 L84,78 C105,82 116,93 120,112 Z" />

    <path
        android:fillColor="#FF827A68"
        android:pathData="M48,8 C70,2 96,12 104,35 C110,54 101,79 83,89 L52,88 C34,80 28,65 31,47 C33,28 37,13 48,8 Z" />

    <path
        android:fillColor="#FF9A917A"
        android:pathData="M51,17 C72,10 91,21 97,40 C101,54 94,70 80,77 L59,76 C44,71 39,56 42,41 C44,29 46,21 51,17 Z" />

    <path
        android:fillColor="#FF171616"
        android:pathData="M31,49 C29,29 38,7 59,4 C82,1 102,13 107,31 C95,24 84,22 72,25 C58,28 47,35 31,49 Z" />

    <path
        android:fillColor="#FF38342E"
        android:pathData="M36,51 C41,38 48,31 58,29 C45,43 42,58 45,77 L36,69 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M50,43 C56,39 62,39 67,42 M76,41 C82,39 88,41 91,45"
        android:strokeColor="#FF27231F"
        android:strokeLineCap="round"
        android:strokeWidth="2.3" />

    <path
        android:fillColor="#FF171514"
        android:pathData="M51,45 A2,2 0 1,0 51,49 A2,2 0 1,0 51,45 Z" />
    <path
        android:fillColor="#FF171514"
        android:pathData="M78,44 A2,2 0 1,0 78,48 A2,2 0 1,0 78,44 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M70,45 C68,54 68,58 72,60 M58,66 C66,70 75,69 81,65"
        android:strokeColor="#FF514A3E"
        android:strokeLineCap="round"
        android:strokeWidth="1.6" />

    <path
        android:fillColor="#FF111111"
        android:pathData="M0,110 C10,88 25,81 42,80 L46,112 Z" />
    <path
        android:fillColor="#FF101010"
        android:pathData="M92,82 C106,86 116,95 120,112 L86,112 Z" />
</vector>
```

### `res/drawable/cover_attach.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="80dp"
    android:height="80dp"
    android:viewportWidth="80"
    android:viewportHeight="80">

    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M0,0 H80 V80 H0 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M8,28 L13,10 L18,28 M10.5,21 L15.5,21 M21,10 L21,28 M17,10 L25,10 M29,10 L29,28 M25,28 L33,10 L37,28 M31,21 L35,21 M40,10 L40,28 M36,10 L44,10 M47,28 L52,10 L57,28 M49,21 L55,21 M60,10 L60,28 M56,10 L64,10 M67,28 L72,10 L77,28"
        android:strokeColor="#FFE44B3B"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="2.1" />

    <path
        android:fillColor="#FF101010"
        android:pathData="M14,67 C15,60 18,57 22,57 C27,57 29,61 30,67 L33,76 L10,76 Z" />
    <path
        android:fillColor="#FF181818"
        android:pathData="M38,68 C39,61 42,58 46,58 C50,58 53,62 54,68 L57,76 L34,76 Z" />
    <path
        android:fillColor="#FF111111"
        android:pathData="M60,68 C61,61 64,58 68,58 C72,58 75,62 76,68 L79,76 L56,76 Z" />

    <path
        android:fillColor="#FF252525"
        android:pathData="M18,53 C18,49 20,47 22,47 C25,47 27,49 27,53 L26,58 L19,58 Z" />
    <path
        android:fillColor="#FF252525"
        android:pathData="M42,54 C42,50 44,48 47,48 C50,48 51,50 51,54 L50,59 L43,59 Z" />
    <path
        android:fillColor="#FF252525"
        android:pathData="M64,54 C64,50 66,48 69,48 C72,48 74,50 74,54 L73,59 L65,59 Z" />

    <path
        android:fillColor="@android:color/transparent"
        android:pathData="M5,43 L11,43 M69,42 L76,42 M8,46 L12,46"
        android:strokeColor="#FFB6B6B6"
        android:strokeLineCap="round"
        android:strokeWidth="1" />
</vector>
```

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_app_surface"
    android:clipToOutline="true"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/content"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:minHeight="716dp"
            android:paddingBottom="24dp">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/headerLogo"
                android:layout_width="148dp"
                android:layout_height="38dp"
                android:layout_marginStart="17dp"
                android:layout_marginTop="9dp"
                android:background="@drawable/bg_logo_pill"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:id="@+id/brandIcon"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:layout_marginStart="8dp"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_brand_note"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/brandText"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:layout_marginEnd="8dp"
                    android:fontFamily="sans-serif"
                    android:includeFontPadding="false"
                    android:text="PixelMusic"
                    android:textColor="@color/text_primary"
                    android:textSize="17sp"
                    android:textStyle="bold"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/brandIcon"
                    app:layout_constraintTop_toTopOf="parent" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <ImageView
                android:id="@+id/cloudButton"
                android:layout_width="37dp"
                android:layout_height="37dp"
                android:layout_marginTop="9dp"
                android:layout_marginEnd="56dp"
                android:background="@drawable/bg_header_action"
                android:contentDescription="云音乐"
                android:padding="10dp"
                android:src="@drawable/ic_cloud"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageView
                android:id="@+id/settingsButton"
                android:layout_width="38dp"
                android:layout_height="38dp"
                android:layout_marginTop="9dp"
                android:layout_marginEnd="13dp"
                android:background="@drawable/bg_header_action"
                android:contentDescription="设置"
                android:padding="9dp"
                android:src="@drawable/ic_settings"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/greetingText"
                android:layout_width="0dp"
                android:layout_height="28dp"
                android:layout_marginStart="19dp"
                android:layout_marginTop="54dp"
                android:layout_marginEnd="5dp"
                android:autoSizeMaxTextSize="20sp"
                android:autoSizeMinTextSize="18sp"
                android:autoSizeStepGranularity="1sp"
                android:autoSizeTextType="uniform"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:maxLines="1"
                android:text="Glad to see you, Yo! ANSHU."
                android:textColor="@color/text_primary"
                android:textSize="20sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toStartOf="@id/pizzaText"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/pizzaText"
                android:layout_width="28dp"
                android:layout_height="32dp"
                android:layout_marginStart="299dp"
                android:layout_marginTop="49dp"
                android:fontFamily="sans-serif"
                android:gravity="center"
                android:includeFontPadding="false"
                android:text="🍕"
                android:textSize="24sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/quickPicksTitle"
                android:layout_width="wrap_content"
                android:layout_height="22dp"
                android:layout_marginStart="19dp"
                android:layout_marginTop="102dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:text="Quick Picks"
                android:textColor="@color/text_primary"
                android:textSize="18sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageButton
                android:id="@+id/quickNextButton"
                android:layout_width="51dp"
                android:layout_height="37dp"
                android:layout_marginTop="94dp"
                android:layout_marginEnd="14dp"
                android:background="@drawable/bg_arrow_button"
                android:contentDescription="下一组推荐"
                android:padding="18dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_arrow_right"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/quickPicksRecycler"
                android:layout_width="0dp"
                android:layout_height="153dp"
                android:layout_marginTop="14dp"
                android:clipToPadding="false"
                android:nestedScrollingEnabled="false"
                android:overScrollMode="never"
                android:paddingStart="18dp"
                android:paddingEnd="18dp"
                android:scrollbars="none"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickPicksTitle"
                tools:itemCount="3"
                tools:listitem="@layout/item_quick_pick" />

            <TextView
                android:id="@+id/yourMixTitle"
                android:layout_width="130dp"
                android:layout_height="66dp"
                android:layout_marginStart="25dp"
                android:layout_marginTop="28dp"
                android:fontFamily="sans-serif-black"
                android:gravity="start|top"
                android:includeFontPadding="false"
                android:lineSpacingExtra="-8dp"
                android:text="Your
Mix"
                android:textColor="@color/text_primary"
                android:textSize="34sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickPicksRecycler" />

            <TextView
                android:id="@+id/yourMixSubtitle"
                android:layout_width="wrap_content"
                android:layout_height="18dp"
                android:layout_marginStart="32dp"
                android:layout_marginTop="3dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:text="Today's Mix for you"
                android:textColor="@color/text_secondary"
                android:textSize="12sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/yourMixTitle" />

            <FrameLayout
                android:id="@+id/shuffleButton"
                android:layout_width="78dp"
                android:layout_height="78dp"
                android:layout_marginTop="319dp"
                android:layout_marginEnd="29dp"
                android:background="@drawable/bg_shuffle_button"
                android:clickable="true"
                android:contentDescription="随机播放"
                android:elevation="6dp"
                android:focusable="true"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:layout_width="30dp"
                    android:layout_height="30dp"
                    android:layout_gravity="center"
                    android:contentDescription="@null"
                    android:src="@drawable/ic_shuffle" />

            </FrameLayout>

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/dailyMixCard"
                android:layout_width="0dp"
                android:layout_height="253dp"
                android:layout_marginStart="18dp"
                android:layout_marginTop="33dp"
                android:layout_marginEnd="15dp"
                android:background="@drawable/bg_daily_mix_body"
                android:elevation="3dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/yourMixSubtitle">

                <androidx.constraintlayout.widget.ConstraintLayout
                    android:id="@+id/dailyMixHeader"
                    android:layout_width="0dp"
                    android:layout_height="63dp"
                    android:background="@drawable/bg_daily_mix_header"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent">

                    <TextView
                        android:id="@+id/dailyMixTitle"
                        android:layout_width="wrap_content"
                        android:layout_height="24dp"
                        android:layout_marginStart="18dp"
                        android:layout_marginTop="12dp"
                        android:fontFamily="sans-serif"
                        android:includeFontPadding="false"
                        android:text="DAILY MIX"
                        android:textColor="@color/daily_mix_title"
                        android:textSize="19sp"
                        android:textStyle="bold"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                    <TextView
                        android:id="@+id/dailyMixSubtitle"
                        android:layout_width="wrap_content"
                        android:layout_height="18dp"
                        android:layout_marginStart="18dp"
                        android:layout_marginTop="4dp"
                        android:fontFamily="sans-serif"
                        android:includeFontPadding="false"
                        android:text="Based on History"
                        android:textColor="@color/daily_mix_subtitle"
                        android:textSize="12sp"
                        app:layout_constraintStart_toStartOf="parent"
                        app:layout_constraintTop_toBottomOf="@id/dailyMixTitle" />

                    <ImageView
                        android:id="@+id/dailyMixArt"
                        android:layout_width="86dp"
                        android:layout_height="40dp"
                        android:layout_marginTop="11dp"
                        android:layout_marginEnd="14dp"
                        android:contentDescription="@null"
                        android:src="@drawable/ic_daily_mix_art"
                        app:layout_constraintEnd_toEndOf="parent"
                        app:layout_constraintTop_toTopOf="parent" />

                </androidx.constraintlayout.widget.ConstraintLayout>

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/dailyTracksRecycler"
                    android:layout_width="0dp"
                    android:layout_height="190dp"
                    android:clipToPadding="true"
                    android:nestedScrollingEnabled="false"
                    android:overScrollMode="never"
                    android:paddingTop="10dp"
                    android:scrollbars