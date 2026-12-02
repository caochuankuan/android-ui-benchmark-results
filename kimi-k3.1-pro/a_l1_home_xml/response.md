以下实现仅依赖 AppCompat、ConstraintLayout 和 RecyclerView。封面及拼贴画使用本地 drawable 按设计图配色重建，无需图片加载库。包名使用 `com.example.pixelmusic`，并需在模块的 `build.gradle` 中启用 `viewBinding = true`。

### app/src/main/res/values/colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="screen_background">#FBF7EA</color>
    <color name="header_capsule">#F5EDCB</color>
    <color name="icon_background">#F3EBCB</color>
    <color name="quick_arrow_background">#F0EBDD</color>

    <color name="text_primary">#1C1C18</color>
    <color name="text_secondary">#858276</color>
    <color name="text_on_green">#FFFDF3</color>
    <color name="daily_subtitle">#D8DDC5</color>

    <color name="mix_green_start">#D1ECDA</color>
    <color name="mix_green_end">#98D2AE</color>
    <color name="daily_green_start">#394318</color>
    <color name="daily_green_end">#657330</color>
    <color name="cover_accent_red">#C65359</color>

    <color name="white">#FFFFFF</color>
    <color name="collage_background">#F8F6ED</color>
    <color name="collage_pink">#E5B4B7</color>
    <color name="collage_green">#CAD7AA</color>
    <color name="collage_dark">#262821</color>

    <color name="field_sky">#E8D9B4</color>
    <color name="field_light">#D2B768</color>
    <color name="field_dark">#77712E</color>
    <color name="field_sun">#F3DE9D</color>
    <color name="field_person">#B28A61</color>

    <color name="zikar_light">#D9DB76</color>
    <color name="zikar_dark">#A9B04F</color>
    <color name="zikar_red">#C8495E</color>
    <color name="zikar_black">#181B14</color>

    <color name="dark_cover_start">#0B0D0C</color>
    <color name="dark_cover_end">#34342E</color>
    <color name="skull_bone">#D1C8A8</color>

    <color name="attach_red">#A23B3A</color>
    <color name="attach_black">#191917</color>
</resources>
```

### app/src/main/res/drawable/bg_header_capsule.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/header_capsule" />
    <corners android:radius="18dp" />
</shape>
```

### app/src/main/res/drawable/bg_circle_soft_yellow.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/icon_background" />
</shape>
```

### app/src/main/res/drawable/bg_quick_arrow.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/quick_arrow_background" />
    <corners android:radius="16dp" />
</shape>
```

### app/src/main/res/drawable/bg_cover_rounded.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/header_capsule" />
    <corners android:radius="20dp" />
</shape>
```

### app/src/main/res/drawable/fg_cover_accent.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@android:color/transparent" />
    <stroke
        android:width="3dp"
        android:color="@color/cover_accent_red" />
    <corners android:radius="20dp" />
</shape>
```

### app/src/main/res/drawable/bg_small_cover_rounded.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/quick_arrow_background" />
    <corners android:radius="6dp" />
</shape>
```

### app/src/main/res/drawable/bg_daily_mix.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="0"
        android:startColor="@color/daily_green_start"
        android:centerColor="#4C5923"
        android:endColor="@color/daily_green_end"
        android:type="linear" />
    <corners
        android:topLeftRadius="26dp"
        android:topRightRadius="26dp"
        android:bottomLeftRadius="0dp"
        android:bottomRightRadius="0dp" />
</shape>
```

### app/src/main/res/drawable/bg_mix_fab.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:angle="315"
        android:startColor="@color/mix_green_start"
        android:endColor="@color/mix_green_end"
        android:type="linear" />
</shape>
```

### app/src/main/res/drawable/ic_logo_pixel.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/text_primary"
        android:pathData="M9,3L9,15.2C8.4,14.8 7.7,14.5 6.8,14.5C4.7,14.5 3,15.9 3,17.7C3,19.5 4.7,21 6.8,21C9,21 10.7,19.6 11,17.8L11,8L19,6L19,13.2C18.4,12.8 17.7,12.5 16.8,12.5C14.7,12.5 13,13.9 13,15.7C13,17.5 14.7,19 16.8,19C19,19 20.7,17.6 21,15.8L21,2L9,3Z" />

    <path
        android:fillColor="@color/daily_green_end"
        android:pathData="M10,4.8L20,3.1L20,4.8L10,6.5Z" />
</vector>
```

### app/src/main/res/drawable/ic_cloud.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M19.35,10.04C18.67,6.59 15.64,4 12,4C9.11,4 6.6,5.64 5.35,8.04C2.34,8.36 0,10.91 0,14C0,17.31 2.69,20 6,20L19,20C21.76,20 24,17.76 24,15C24,12.36 21.95,10.22 19.35,10.04Z" />
</vector>
```

### app/src/main/res/drawable/ic_settings.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="21dp"
    android:height="21dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M19.43,12.98C19.47,12.66 19.5,12.34 19.5,12C19.5,11.66 19.47,11.34 19.43,11.02L21.54,9.37C21.73,9.22 21.78,8.95 21.66,8.73L19.66,5.27C19.54,5.05 19.27,4.97 19.05,5.05L16.56,6.05C16.04,5.65 15.48,5.32 14.87,5.07L14.5,2.42C14.47,2.18 14.25,2 14,2L10,2C9.75,2 9.54,2.18 9.5,2.42L9.13,5.07C8.52,5.32 7.96,5.66 7.44,6.05L4.95,5.05C4.72,4.97 4.46,5.05 4.34,5.27L2.34,8.73C2.21,8.95 2.27,9.22 2.46,9.37L4.57,11.02C4.53,11.34 4.5,11.67 4.5,12C4.5,12.33 4.53,12.66 4.57,12.98L2.46,14.63C2.27,14.78 2.21,15.05 2.34,15.27L4.34,18.73C4.46,18.95 4.73,19.03 4.95,18.95L7.44,17.95C7.96,18.35 8.52,18.68 9.13,18.93L9.5,21.58C9.54,21.82 9.75,22 10,22L14,22C14.25,22 14.46,21.82 14.5,21.58L14.87,18.93C15.48,18.68 16.04,18.34 16.56,17.95L19.05,18.95C19.28,19.03 19.54,18.95 19.66,18.73L21.66,15.27C21.78,15.05 21.73,14.78 21.54,14.63L19.43,12.98ZM12,15.5C10.07,15.5 8.5,13.93 8.5,12C8.5,10.07 10.07,8.5 12,8.5C13.93,8.5 15.5,10.07 15.5,12C15.5,13.93 13.93,15.5 12,15.5Z" />
</vector>
```

### app/src/main/res/drawable/ic_arrow_right.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_secondary"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M5,12L19,12M14,7L19,12L14,17" />
</vector>
```

### app/src/main/res/drawable/ic_mix_arrows.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="30dp"
    android:height="30dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="2.2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M4,7L16.5,17.5M12.5,17.5L16.5,17.5L16.5,13.5" />
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/text_primary"
        android:strokeWidth="2.2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M4,17L16.5,6.5M12.5,6.5L16.5,6.5L16.5,10.5" />
</vector>
```

### app/src/main/res/drawable/ic_more_vert.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/text_primary"
        android:pathData="M12,8C13.1,8 14,7.1 14,6C14,4.9 13.1,4 12,4C10.9,4 10,4.9 10,6C10,7.1 10.9,8 12,8ZM12,10C10.9,10 10,10.9 10,12C10,13.1 10.9,14 12,14C13.1,14 14,13.1 14,12C14,10.9 13.1,10 12,10ZM12,16C10.9,16 10,16.9 10,18C10,19.1 10.9,20 12,20C13.1,20 14,19.1 14,18C14,16.9 13.1,16 12,16Z" />
</vector>
```

### app/src/main/res/drawable/cover_jind_mahi.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="270"
                android:startColor="@color/field_sky"
                android:centerColor="@color/field_light"
                android:endColor="@color/field_dark" />
        </shape>
    </item>

    <item
        android:left="76dp"
        android:top="12dp"
        android:right="14dp"
        android:bottom="72dp">
        <shape android:shape="oval">
            <solid android:color="@color/field_sun" />
        </shape>
    </item>

    <item android:top="60dp">
        <shape android:shape="rectangle">
            <gradient
                android:angle="270"
                android:startColor="@color/field_light"
                android:endColor="@color/field_dark" />
        </shape>
    </item>

    <item
        android:left="14dp"
        android:top="38dp"
        android:right="70dp"
        android:bottom="20dp">
        <shape android:shape="oval">
            <solid android:color="@color/field_person" />
        </shape>
    </item>

    <item
        android:left="26dp"
        android:top="31dp"
        android:right="61dp"
        android:bottom="67dp">
        <shape android:shape="oval">
            <solid android:color="#C49A74" />
        </shape>
    </item>

    <item
        android:left="4dp"
        android:top="89dp"
        android:right="4dp"
        android:bottom="4dp">
        <shape android:shape="rectangle">
            <gradient
                android:angle="0"
                android:startColor="#8C783B"
                android:endColor="#C2A75C" />
            <corners android:radius="8dp" />
        </shape>
    </item>
</layer-list>
```

### app/src/main/res/drawable/cover_zikar.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="315"
                android:startColor="@color/zikar_light"
                android:endColor="@color/zikar_dark" />
        </shape>
    </item>

    <item
        android:left="8dp"
        android:top="10dp"
        android:right="8dp"
        android:bottom="91dp">
        <shape android:shape="rectangle">
            <solid android:color="@color/zikar_red" />
            <corners android:radius="4dp" />
        </shape>
    </item>

    <item
        android:left="12dp"
        android:top="43dp"
        android:right="67dp"
        android:bottom="43dp">
        <shape android:shape="rectangle">
            <solid android:color="@color/zikar_black" />
            <corners android:radius="3dp" />
        </shape>
    </item>

    <item
        android:left="17dp"
        android:top="48dp"
        android:right="72dp"
        android:bottom="51dp">
        <shape android:shape="rectangle">
            <solid android:color="#647067" />
        </shape>
    </item>

    <item
        android:left="56dp"
        android:top="38dp"
        android:right="22dp"
        android:bottom="54dp">
        <shape android:shape="oval">
            <solid android:color="#C79876" />
        </shape>
    </item>

    <item
        android:left="49dp"
        android:top="54dp"
        android:right="11dp"
        android:bottom="7dp">
        <shape android:shape="rectangle">
            <gradient
                android:angle="45"
                android:startColor="@color/zikar_black"
                android:endColor="#34372A" />
            <corners android:radius="12dp" />
        </shape>
    </item>

    <item
        android:left="58dp"
        android:top="33dp"
        android:right="18dp"
        android:bottom="73dp">
        <shape android:shape="oval">
            <solid android:color="@color/zikar_black" />
        </shape>
    </item>

    <item android:top="105dp">
        <shape android:shape="rectangle">
            <solid android:color="#777D36" />
        </shape>
    </item>
</layer-list>
```

### app/src/main/res/drawable/cover_mangda.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <gradient
                android:angle="45"
                android:startColor="@color/dark_cover_start"
                android:endColor="@color/dark_cover_end" />
        </shape>
    </item>

    <item
        android:left="14dp"
        android:top="10dp"
        android:right="6dp"
        android:bottom="19dp">
        <shape android:shape="oval">
            <gradient
                android:angle="270"
                android:startColor="#777467"
                android:endColor="#20221E" />
        </shape>
    </item>

    <item
        android:left="19dp"
        android:top="17dp"
        android:right="18dp"
        android:bottom="37dp">
        <shape android:shape="oval">
            <gradient
                android:angle="315"
                android:startColor="#E0D8BD"
                android:endColor="@color/skull_bone" />
        </shape>
    </item>

    <item
        android:left="28dp"
        android:top="36dp"
        android:right="54dp"
        android:bottom="54dp">
        <shape android:shape="oval">
            <solid android:color="#292923" />
        </shape>
    </item>

    <item
        android:left="55dp"
        android:top="34dp"
        android:right="29dp"
        android:bottom="53dp">
        <shape android:shape="oval">
            <solid android:color="#292923" />
        </shape>
    </item>

    <item
        android:left="47dp"
        android:top="54dp"
        android:right="47dp"
        android:bottom="66dp">
        <shape android:shape="oval">
            <solid android:color="#3B382F" />
        </shape>
    </item>

    <item
        android:left="36dp"
        android:top="68dp"
        android:right="34dp"
        android:bottom="77dp">
        <shape android:shape="rectangle">
            <solid android:color="#8C8673" />
            <corners android:radius="3dp" />
        </shape>
    </item>
</layer-list>
```

### app/src/main/res/drawable/cover_attach.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="#F2EEE2" />
        </shape>
    </item>

    <item android:bottom="88dp">
        <shape android:shape="rectangle">
            <solid android:color="@color/attach_red" />
        </shape>
    </item>

    <item
        android:left="5dp"
        android:top="35dp"
        android:right="68dp"
        android:bottom="7dp">
        <shape android:shape="oval">
            <solid android:color="@color/attach_black" />
        </shape>
    </item>

    <item
        android:left="39dp"
        android:top="29dp"
        android:right="28dp"
        android:bottom="4dp">
        <shape android:shape="oval">
            <solid android:color="#292924" />
        </shape>
    </item>

    <item
        android:left="74dp"
        android:top="43dp"
        android:right="3dp"
        android:bottom="4dp">
        <shape android:shape="oval">
            <solid android:color="@color/attach_black" />
        </shape>
    </item>

    <item
        android:left="16dp"
        android:top="24dp"
        android:right="63dp"
        android:bottom="73dp">
        <shape android:shape="oval">
            <solid android:color="#33332D" />
        </shape>
    </item>

    <item
        android:left="49dp"
        android:top="20dp"
        android:right="38dp"
        android:bottom="75dp">
        <shape android:shape="oval">
            <solid android:color="#33332D" />
        </shape>
    </item>
</layer-list>
```

### app/src/main/res/drawable/img_daily_mix_collage.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/collage_background" />
            <corners android:radius="21dp" />
        </shape>
    </item>

    <item
        android:left="5dp"
        android:top="6dp"
        android:right="60dp"
        android:bottom="6dp">
        <shape android:shape="oval">
            <solid android:color="@color/collage_pink" />
        </shape>
    </item>

    <item
        android:left="32dp"
        android:top="6dp"
        android:right="34dp"
        android:bottom="6dp">
        <shape android:shape="oval">
            <solid android:color="@color/collage_green" />
        </shape>
    </item>

    <item
        android:left="59dp"
        android:top="6dp"
        android:right="5dp"
        android:bottom="6dp">
        <shape android:shape="oval">
            <solid android:color="#E6DFCE" />
        </shape>
    </item>

    <item
        android:left="12dp"
        android:top="11dp"
        android:right="67dp"
        android:bottom="20dp">
        <shape android:shape="oval">
            <solid android:color="@color/collage_dark" />
        </shape>
    </item>

    <item
        android:left="9dp"
        android:top="22dp"
        android:right="64dp"
        android:bottom="8dp">
        <shape android:shape="rectangle">
            <solid android:color="@color/collage_dark" />
            <corners android:radius="4dp" />
        </shape>
    </item>

    <item
        android:left="41dp"
        android:top="10dp"
        android:right="40dp"
        android:bottom="20dp">
        <shape android:shape="oval">
            <solid android:color="#55594B" />
        </shape>
    </item>

    <item
        android:left="37dp"
        android:top="21dp"
        android:right="36dp"
        android:bottom="8dp">
        <shape android:shape="rectangle">
            <solid android:color="#F0EEE5" />
            <corners android:radius="4dp" />
        </shape>
    </item>

    <item
        android:left="67dp"
        android:top="11dp"
        android:right="14dp"
        android:bottom="20dp">
        <shape android:shape="oval">
            <solid android:color="@color/collage_dark" />
        </shape>
    </item>

    <item
        android:left="64dp"
        android:top="22dp"
        android:right="10dp"
        android:bottom="8dp">
        <shape android:shape="rectangle">
            <solid android:color="@color/collage_dark" />
            <corners android:radius="4dp" />
        </shape>
    </item>
</layer-list>
```

### app/src/main/res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/screen_background"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/pageScroll"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:clipToPadding="false"
        android:fillViewport="true"
        android:overScrollMode="ifContentScrolls"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingTop="14dp"
            android:paddingBottom="36dp">

            <LinearLayout
                android:id="@+id/headerCapsule"
                android:layout_width="wrap_content"
                android:layout_height="36dp"
                android:layout_marginStart="20dp"
                android:background="@drawable/bg_header_capsule"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="10dp"
                android:paddingEnd="12dp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent">

                <ImageView
                    android:layout_width="22dp"
                    android:layout_height="22dp"
                    android:contentDescription="PixelMusic"
                    android:src="@drawable/ic_logo_pixel" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="7dp"
                    android:fontFamily="sans-serif"
                    android:includeFontPadding="false"
                    android:text="PixelMusic"
                    android:textColor="@color/text_primary"
                    android:textSize="15sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <ImageButton
                android:id="@+id/settingsButton"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:layout_marginEnd="20dp"
                android:background="@drawable/bg_circle_soft_yellow"
                android:contentDescription="Settings"
                android:padding="6dp"
                android:src="@drawable/ic_settings"
                app:layout_constraintBottom_toBottomOf="@id/headerCapsule"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/headerCapsule" />

            <ImageButton
                android:id="@+id/cloudButton"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:layout_marginEnd="10dp"
                android:background="@drawable/bg_circle_soft_yellow"
                android:contentDescription="Cloud library"
                android:padding="7dp"
                android:src="@drawable/ic_cloud"
                app:layout_constraintBottom_toBottomOf="@id/headerCapsule"
                app:layout_constraintEnd_toStartOf="@id/settingsButton"
                app:layout_constraintTop_toTopOf="@id/headerCapsule" />

            <TextView
                android:id="@+id/greetingText"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="20dp"
                android:layout_marginEnd="16dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:maxLines="2"
                android:text="Glad to see you, Yo! ANSHU. 🍕"
                android:textColor="@color/text_primary"
                android:textSize="19sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/headerCapsule" />

            <TextView
                android:id="@+id/quickPicksTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="20dp"
                android:layout_marginTop="22dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:text="Quick Picks"
                android:textColor="@color/text_primary"
                android:textSize="17sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/greetingText" />

            <ImageButton
                android:id="@+id/quickArrowButton"
                android:layout_width="40dp"
                android:layout_height="32dp"
                android:layout_marginEnd="24dp"
                android:background="@drawable/bg_quick_arrow"
                android:contentDescription="Open Quick Picks"
                android:padding="7dp"
                android:src="@drawable/ic_arrow_right"
                app:layout_constraintBottom_toBottomOf="@id/quickPicksTitle"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/quickPicksTitle" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/quickPicksList"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:clipToPadding="false"
                android:nestedScrollingEnabled="false"
                android:overScrollMode="never"
                android:paddingStart="16dp"
                android:paddingEnd="20dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickPicksTitle"
                tools:itemCount="3"
                tools:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
                tools:listitem="@layout/item_quick_pick"
                tools:orientation="horizontal" />

            <TextView
                android:id="@+id/yourMixTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="24dp"
                android:layout_marginTop="24dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:lineSpacingMultiplier="0.92"
                android:text="Your\nMix"
                android:textColor="@color/text_primary"
                android:textSize="38sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/quickPicksList" />

            <TextView
                android:id="@+id/yourMixSubtitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="30dp"
                android:layout_marginTop="8dp"
                android:fontFamily="sans-serif"
                android:includeFontPadding="false"
                android:text="Today's Mix for you"
                android:textColor="@color/text_secondary"
                android:textSize="12sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/yourMixTitle" />

            <ImageButton
                android:id="@+id/mixFab"
                android:layout_width="76dp"
                android:layout_height="76dp"
                android:layout_marginEnd="24dp"
                android:background="@drawable/bg_mix_fab"
                android:contentDescription="Shuffle Your Mix"
                android:elevation="6dp"
                android:padding="23dp"
                android:src="@drawable/ic_mix_arrows"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/yourMixTitle" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/dailyMixCard"
                android:layout_width="0dp"
                android:layout_height="64dp"
                android:layout_marginStart="20dp"
                android:layout_marginTop="40dp"
                android:layout_marginEnd="20dp"
                android:background="@drawable/bg_daily_mix"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/yourMixSubtitle">

                <TextView
                    android:id="@+id/dailyMixTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="16dp"
                    android:layout_marginTop="8dp"
                    android:fontFamily="sans-serif"
                    android:includeFontPadding="false"
                    android:letterSpacing="0.04"
                    android:text="DAILY MIX"
                    android:textColor="@color/text_on_green"
                    android:textSize="20sp"
                    android:textStyle="bold"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <TextView
                    android:id="@+id/dailyMixSubtitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="16dp"
                    android:fontFamily="sans-serif"
                    android:includeFontPadding="false"
                    android:text="Based on History"
                    android:textColor="@color/daily_subtitle"
                    android:textSize="12sp"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toBottomOf="@id/dailyMixTitle" />

                <ImageView
                    android:id="@+id/dailyMixCollage"
                    android:layout_width="86dp"
                    android:layout_height="42dp"
                    android:layout_marginEnd="12dp"
                    android:contentDescription="Daily Mix artists"
                    android:src="@drawable/img_daily_mix_collage"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/songRow"
                android:layout_width="0dp"
                android:layout_height="76dp"
                android:layout_marginStart="20dp"
                android:layout_marginEnd="20dp"
                app:layout_constraintBottom_toBottomOf="parent"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/dailyMixCard">

                <ImageView
                    android:id="@+id/songCover"
                    android:layout_width="40dp"
                    android:layout_height="40dp"
                    android:layout_marginStart="12dp"
                    android:layout_marginTop="12dp"
                    android:background="@drawable/bg_small_cover_rounded"
                    android:clipToOutline="true"
                    android:contentDescription="Attach cover"
                    android:scaleType="centerCrop"
                    android:src="@drawable/cover_attach"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <LinearLayout
                    android:id="@+id/songTextContainer"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="12dp"
                    android:layout_marginEnd="8dp"
                    android:orientation="vertical"
                    app:layout_constraintBottom_toBottomOf="@id/songCover"
                    app:layout_constraintEnd_toStartOf="@id/moreSongButton"
                    app:layout_constraintStart_toEndOf="@id/songCover"
                    app:layout_constraintTop_toTopOf="@id/songCover">

                    <TextView
                        android:id="@+id/songTitle"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:ellipsize="end"
                        android:fontFamily="sans-serif"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="Attach"
                        android:textColor="@color/text_primary"
                        android:textSize="14sp"
                        android:textStyle="bold" />

                    <TextView
                        android:id="@+id/songArtists"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:ellipsize="end"
                        android:fontFamily="sans-serif"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="Sidhu Moose Wala, Steel Banglez"
                        android:textColor="@color/text_secondary"
                        android:textSize="11sp" />
                </LinearLayout>

                <ImageButton
                    android:id="@+id/moreSongButton"
                    android:layout_width="36dp"
                    android:layout_height="44dp"
                    android:layout_marginEnd="4dp"
                    android:background="@android:color/transparent"
                    android:contentDescription="More options"
                    android:padding="7dp"
                    android:src="@drawable/ic_more_vert"
                    app:layout_constraintBottom_toBottomOf="@id/songCover"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="@id/songCover" />
            </androidx.constraintlayout.widget.ConstraintLayout>
        </androidx.constraintlayout.widget.ConstraintLayout>
    </androidx.core.widget.NestedScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

### app/src/main/res/layout/item_quick_pick.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="116dp"
    android:layout_height="wrap_content"
    android:layout_marginStart="4dp"
    android:layout_marginEnd="4dp">

    <FrameLayout
        android:id="@+id/coverContainer"
        android:layout_width="116dp"
        android:layout_height="116dp"
        android:background="@drawable/bg_cover_rounded"
        android:clipToOutline="true"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <ImageView
            android:id="@+id/coverImage"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:contentDescription="Album cover"
            android:scaleType="centerCrop"
            tools:src="@drawable/cover_jind_mahi" />

        <View
            android:id="@+id/coverStroke"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:background="@drawable/fg_cover_accent"
            android:visibility="gone"
            tools:visibility="gone" />
    </FrameLayout>

    <TextView
        android:id="@+id/titleText"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="7dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_primary"
        android:textSize="13sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/coverContainer"
        tools:text="Jind Mahi (Remastered)" />

    <TextView
        android:id="@+id/artistsText"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="3dp"
        android:ellipsize="end"
        android:fontFamily="sans-serif"
        android:includeFontPadding="false"
        android:maxLines="1"
        android:textColor="@color/text_secondary"
        android:textSize="10sp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/titleText"
        tools:text="Mastane, Raaginder" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### app/src/main/java/com/example/pixelmusic/MainActivity.kt

```kotlin
package com.example.pixelmusic

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val quickPicks = listOf(
        QuickPick(
            title = "Jind Mahi (Remastered)",
            artists = "Mastane, Raaginder",
            coverRes = R.drawable.cover_jind_mahi
        ),
        QuickPick(
            title = "Zikar",
            artists = "Rito Riba, Saaheal",
            coverRes = R.drawable.cover_zikar,
            accentStroke = true
        ),
        QuickPick(
            title = "Mangda Wangu",
            artists = "Talwiinder, Kid Pest",
            coverRes = R.drawable.cover_mangda
        ),
        QuickPick(
            title = "Golden Hour",
            artists = "Mastane, Raaginder",
            coverRes = R.drawable.cover_jind_mahi
        ),
        QuickPick(
            title = "Afterglow",
            artists = "Rito Riba",
            coverRes = R.drawable.cover_zikar
        ),
        QuickPick(
            title = "Midnight Stories",
            artists = "Talwiinder",
            coverRes = R.drawable.cover_mangda
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        applySystemBars()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupQuickPicks()
        setupNowPlaying()
        setupClickListeners()
    }

    @Suppress("DEPRECATION")
    @SuppressLint("InlinedApi")
    private fun applySystemBars() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.screen_background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.screen_background)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }

    private fun setupQuickPicks() {
        binding.quickPicksList.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(quickPicks) { quickPick ->
                showMessage("Playing ${quickPick.title}")
            }
            setHasFixedSize(false)
            isNestedScrollingEnabled = false
        }
    }

    private fun setupNowPlaying() {
        binding.songCover.setImageResource(R.drawable.cover_attach)
        binding.songTitle.text = "Attach"
        binding.songArtists.text = "Sidhu Moose Wala, Steel Banglez"
    }

    private fun setupClickListeners() {
        binding.cloudButton.setOnClickListener {
            showMessage("Cloud library")
        }

        binding.settingsButton.setOnClickListener {
            showMessage("Settings")
        }

        binding.quickArrowButton.setOnClickListener {
            showMessage("Quick Picks")
        }

        binding.mixFab.setOnClickListener {
            showMessage("Your Mix is shuffled")
        }

        binding.dailyMixCard.setOnClickListener {
            showMessage("Playing Daily Mix")
        }

        binding.songRow.setOnClickListener {
            showMessage("Playing Attach")
        }

        binding.moreSongButton.setOnClickListener {
            showMessage("Song options")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    data class QuickPick(
        val title: String,
        val artists: String,
        @DrawableRes val coverRes: Int,
        val accentStroke: Boolean = false
    )

    class QuickPickAdapter(
        private val items: List<QuickPick>,
        private val onItemClick: (QuickPick) -> Unit
    ) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickPickViewHolder {
            val itemBinding = ItemQuickPickBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return QuickPickViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class QuickPickViewHolder(
            private val itemBinding: ItemQuickPickBinding
        ) : RecyclerView.ViewHolder(itemBinding.root) {

            fun bind(item: QuickPick) {
                itemBinding.coverImage.setImageResource(item.coverRes)
                itemBinding.titleText.text = item.title
                itemBinding.artistsText.text = item.artists
                itemBinding.coverStroke.visibility = if (item.accentStroke) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
                itemBinding.root.setOnClickListener {
                    onItemClick(item)
                }
            }
        }
    }
}
```