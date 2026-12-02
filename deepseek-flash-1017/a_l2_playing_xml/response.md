本设计为单页播放器，没有列表数据，因此不需要 `item_xxx.xml` 和 RecyclerView Adapter；Mock 数据与页面交互已在 `MainActivity.kt` 中完整实现。

### res/values/colors.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_mint_top">#B6E7DC</color>
    <color name="bg_mint_bottom">#A4D8CC</color>

    <color name="deep_green">#0A6C5D</color>
    <color name="deep_green_dark">#00695A</color>
    <color name="text_primary">#0A6A5B</color>

    <color name="light_surface">#D9F3EA</color>
    <color name="light_surface_2">#D6F0E7</color>

    <color name="pause_blue_start">#B9C9F8</color>
    <color name="pause_blue_end">#AABAF4</color>

    <color name="control_green_start">#0B7766</color>
    <color name="control_green_end">#006657</color>

    <color name="progress_track">#7CB9A7</color>
    <color name="hi_res_bg">#8FCCBA</color>
    <color name="hi_res_text">#DDF4ED</color>

    <color name="cover_text">#D7EFE8</color>
    <color name="cover_bg_start">#739C8F</color>
    <color name="cover_bg_end">#3D695C</color>

    <color name="divider">#B7DFD4</color>
    <color name="white">#FFFFFF</color>
    <color name="transparent">#00000000</color>
</resources>
```

### res/drawable/bg_main_gradient.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:endColor="@color/bg_mint_bottom"
        android:startColor="@color/bg_mint_top"
        android:type="linear" />
</shape>
```

### res/drawable/bg_circle_light.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/light_surface" />
</shape>
```

### res/drawable/bg_info_button.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/light_surface" />
    <corners android:radius="12dp" />
</shape>
```

### res/drawable/bg_pause_button.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:endColor="@color/pause_blue_end"
        android:startColor="@color/pause_blue_start"
        android:type="linear" />
    <corners android:radius="28dp" />
</shape>
```

### res/drawable/bg_control_dark.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:endColor="@color/control_green_end"
        android:startColor="@color/control_green_start"
        android:type="linear" />
    <corners android:radius="30dp" />
</shape>
```

### res/drawable/bg_progress_track.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/progress_track" />
    <corners android:radius="1dp" />
</shape>
```

### res/drawable/bg_progress_fill.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/deep_green" />
    <corners android:radius="1dp" />
</shape>
```

### res/drawable/bg_progress_dot.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/deep_green" />
</shape>
```

### res/drawable/bg_hi_res_pill.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/hi_res_bg" />
    <corners android:radius="10dp" />
</shape>
```

### res/drawable/bg_bottom_bar.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/light_surface_2" />
    <corners android:radius="26dp" />
</shape>
```

### res/drawable/bg_album_cover.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:endColor="@color/cover_bg_end"
        android:startColor="@color/cover_bg_start"
        android:type="linear" />
    <corners android:radius="24dp" />
</shape>
```

### res/drawable/album_cover_art.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="320dp"
    android:height="320dp"
    android:viewportWidth="320"
    android:viewportHeight="320">

    <path
        android:fillColor="#0DFFFFFF"
        android:pathData="M0,210 C70,180 120,205 180,196 C245,185 280,200 320,178 L320,320 L0,320 Z" />

    <path
        android:fillColor="#FF2A4D43"
        android:pathData="M-15,86 C-8,38 28,10 60,18 C99,28 118,66 103,101 C89,133 52,149 22,133 C3,123 -19,109 -15,86 Z" />
    <path
        android:fillColor="#FF3A5D52"
        android:pathData="M8,95 C4,64 28,38 53,45 C79,52 89,79 76,104 C65,126 40,135 23,123 C13,116 10,107 8,95 Z" />
    <path
        android:fillColor="#FF4A6C60"
        android:pathData="M27,84 C25,66 37,53 50,56 C64,60 69,74 62,88 C57,99 45,104 37,98 C31,94 28,90 27,84 Z" />

    <path
        android:fillColor="#FF1A3E34"
        android:pathData="M206,11 C239,-8 291,-2 316,31 C339,64 324,108 294,123 C268,136 237,125 222,99 C207,72 188,46 206,11 Z" />
    <path
        android:fillColor="#FF2B5146"
        android:pathData="M219,42 C239,15 277,17 295,39 C314,63 305,94 282,105 C260,116 235,105 225,85 C217,69 210,57 219,42 Z" />
    <path
        android:fillColor="#FF0B2B23"
        android:pathData="M245,95 C256,81 275,82 283,95 C291,108 286,123 273,130 C260,137 245,129 242,116 C240,107 240,101 245,95 Z" />

    <path
        android:fillColor="#FF557368"
        android:pathData="M17,115 L43,113 L39,227 L21,227 Z" />
    <path
        android:fillColor="#FF4A675D"
        android:pathData="M239,103 L275,99 L270,238 L248,238 Z" />
    <path
        android:fillColor="#FF2F5046"
        android:pathData="M263,105 L279,103 L276,216 L264,216 Z" />

    <path
        android:fillColor="#FF5A786C"
        android:pathData="M-12,165 L45,136 L96,165 L96,220 L-12,220 Z" />
    <path
        android:fillColor="#FF27483E"
        android:pathData="M-12,165 L45,136 L96,165 L45,184 Z" />
    <path
        android:fillColor="#FF0F2C25"
        android:pathData="M18,176 L42,176 L42,208 L18,208 Z" />
    <path
        android:fillColor="#FF315248"
        android:pathData="M66,174 L84,184 L84,208 L66,208 Z" />

    <path
        android:fillColor="#FF53766A"
        android:pathData="M-10,218 C24,207 58,220 90,211 C126,201 154,218 184,212 C218,205 249,216 330,205 L330,320 L-10,320 Z" />
    <path
        android:fillColor="#FF385A4E"
        android:pathData="M-10,247 C33,233 74,246 112,237 C151,228 188,244 228,237 C266,230 298,239 330,231 L330,320 L-10,320 Z" />

    <path
        android:fillColor="#FF36544A"
        android:pathData="M166,124 C178,115 190,124 191,142 L187,221 L170,221 Z" />
    <path
        android:fillColor="#FF506D62"
        android:pathData="M171,137 C177,133 184,136 185,144 L183,222 L172,222 Z" />
    <path
        android:fillColor="#FF28473E"
        android:pathData="M158,183 C168,169 181,169 192,183 L188,226 L162,226 Z" />

    <path
        android:fillColor="#FFFF6E9B"
        android:pathData="M156,134 C161,134 165,138 165,143 C165,148 161,152 156,152 C151,152 147,148 147,143 C147,138 151,134 156,134 Z" />
    <path
        android:fillColor="#FFFF5E8F"
        android:pathData="M148,152 L164,152 L168,190 L158,204 L146,190 Z" />
    <path
        android:fillColor="#FFFF7EA6"
        android:pathData="M148,156 C139,163 137,175 130,184 L135,190 C144,181 150,171 155,163 Z" />
    <path
        android:fillColor="#FFFF5E8F"
        android:pathData="M163,156 C170,163 173,173 181,178 L177,187 C168,180 162,171 155,164 Z" />
    <path
        android:fillColor="#FFFF6E9B"
        android:pathData="M151,202 L157,202 L154,235 L147,235 Z" />
    <path
        android:fillColor="#FFFF6E9B"
        android:pathData="M159,202 L165,202 L169,235 L162,235 Z" />
    <path
        android:fillColor="#FFFF9BBB"
        android:pathData="M151,158 C148,166 150,178 155,186 L158,183 C154,174 154,166 156,159 Z" />

    <path
        android:pathData="M0,252 C46,246 80,256 128,250 C176,244 211,255 254,249 C278,246 300,249 320,246"
        android:strokeColor="#66D8EFE7"
        android:strokeLineCap="round"
        android:strokeWidth="2" />
    <path
        android:pathData="M0,266 C48,260 84,270 130,264 C175,258 214,269 256,262 C280,258 302,263 320,259"
        android:strokeColor="#33D8EFE7"
        android:strokeLineCap="round"
        android:strokeWidth="1.5" />
    <path
        android:pathData="M0,281 C58,274 94,285 145,278 C190,272 230,282 274,276 C294,273 307,275 320,273"
        android:strokeColor="#22D8EFE7"
        android:strokeLineCap="round"
        android:strokeWidth="1" />

    <path
        android:fillColor="#99233F36"
        android:pathData="M-15,294 C20,277 56,294 85,280 C112,268 152,282 184,274 C214,266 252,281 334,266 L334,325 L-15,325 Z" />
</vector>
```

### res/drawable/ic_arrow_down.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M7.41,8.59L12,13.17l4.59,-4.58L18,10l-6,6l-6,-6z" />
</vector>
```

### res/drawable/ic_queue_music.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M15,6H3v2h12V6zM15,10H3v2h12v-2zM3,16h8v-2H3v2zM19,12v6l5,-3 -5,-3z" />
</vector>
```

### res/drawable/ic_equalizer.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M4,17h3V8H4v9zM10,17h3V4h-3v13zM16,17h3v-6h-3v6z" />
</vector>
```

### res/drawable/ic_edit.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M3,17.25V21h3.75L17.81,9.94l-3.75,-3.75L3,17.25zM20.71,7.04c0.39,-0.39 0.39,-1.02 0,-1.41l-2.34,-2.34c-0.39,-0.39 -1.02,-0.39 -1.41,0l-1.83,1.83 3.75,3.75 1.83,-1.83z" />
</vector>
```

### res/drawable/ic_more_vert.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

### res/drawable/ic_previous.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M6,6h2v12H6zM9.5,12l8.5,6V6z" />
</vector>
```

### res/drawable/ic_pause.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M6,19h4V5H6v14zM14,5v14h4V5h-4z" />
</vector>
```

### res/drawable/ic_play.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M8,5v14l11,-7z" />
</vector>
```

### res/drawable/ic_next.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M6,18l8.5,-6L6,6v12zM16,6v12h2V6h-2z" />
</vector>
```

### res/drawable/ic_shuffle.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

### res/drawable/ic_repeat.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M7,7h10v3l4,-4 -4,-4v3H5v6h2V7zM17,17H7v-3l-4,4 4,4v-3h12v-6h-2v4z" />
</vector>
```

### res/drawable/ic_heart_outline.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M16.5,3c-1.74,0 -3.41,0.81 -4.5,2.09C10.91,3.81 9.24,3 7.5,3 4.42,3 2,5.42 2,8.5c0,3.78 3.4,6.86 8.55,11.54L12,21.35l1.45,-1.32C18.6,15.36 22,12.28 22,8.5 22,5.42 19.58,3 16.5,3zm-4.4,15.55 -0.1,0.1 -0.1,-0.1C7.14,14.24 4,11.39 4,8.5 4,6.5 5.5,5 7.5,5c1.54,0 3.04,0.99 3.57,2.36h1.87C13.46,5.99 14.96,5 16.5,5c2,0 3.5,1.5 3.5,3.5 0,2.89 -3.14,5.74 -7.9,10.05z" />
</vector>
```

### res/drawable/ic_heart_filled.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z" />
</vector>
```

### res/layout/activity_main.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_main_gradient"
    tools:context=".MainActivity">

    <ScrollView
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:fillViewport="true"
        android:overScrollMode="never"
        android:scrollbars="none"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingStart="20dp"
            android:paddingTop="16dp"
            android:paddingEnd="20dp"
            android:paddingBottom="24dp">

            <ImageButton
                android:id="@+id/btnCollapse"
                android:layout_width="42dp"
                android:layout_height="42dp"
                android:background="@drawable/bg_circle_light"
                android:contentDescription="Collapse"
                android:padding="11dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_arrow_down"
                android:tint="@color/deep_green"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvNowPlaying"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="18dp"
                android:layout_marginEnd="12dp"
                android:fontFamily="sans-serif"
                android:text="Now Playing"
                android:textColor="@color/text_primary"
                android:textSize="16sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
                app:layout_constraintEnd_toStartOf="@id/btnQueue"
                app:layout_constraintStart_toEndOf="@id/btnCollapse"
                app:layout_constraintTop_toTopOf="@id/btnCollapse" />

            <ImageButton
                android:id="@+id/btnQueue"
                android:layout_width="42dp"
                android:layout_height="42dp"
                android:layout_marginEnd="8dp"
                android:background="@drawable/bg_circle_light"
                android:contentDescription="Queue"
                android:padding="11dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_queue_music"
                android:tint="@color/deep_green"
                app:layout_constraintEnd_toStartOf="@id/btnEqualizer"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageButton
                android:id="@+id/btnEqualizer"
                android:layout_width="42dp"
                android:layout_height="42dp"
                android:background="@drawable/bg_circle_light"
                android:contentDescription="Equalizer"
                android:padding="11dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_equalizer"
                android:tint="@color/deep_green"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <FrameLayout
                android:id="@+id/albumCoverContainer"
                android:layout_width="0dp"
                android:layout_height="0dp"
                android:layout_marginTop="20dp"
                android:background="@drawable/bg_album_cover"
                android:clipToOutline="true"
                app:layout_constraintDimensionRatio="1:1"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/btnCollapse">

                <ImageView
                    android:id="@+id/ivAlbumArt"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:contentDescription="Album cover"
                    android:scaleType="centerCrop"
                    android:src="@drawable/album_cover_art"
                    tools:src="@drawable/album_cover_art" />

                <TextView
                    android:id="@+id/tvCoverTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_gravity="top|center_horizontal"
                    android:layout_marginTop="22dp"
                    android:fontFamily="sans-serif-light"
                    android:letterSpacing="0.55"
                    android:text="H U S N"
                    android:textColor="@color/cover_text"
                    android:textSize="12sp" />

                <TextView
                    android:id="@+id/tvCoverArtist"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_gravity="bottom|center_horizontal"
                    android:layout_marginBottom="20dp"
                    android:fontFamily="sans-serif-light"
                    android:letterSpacing="0.38"
                    android:text="ANUV JAIN"
                    android:textColor="@color/cover_text"
                    android:textSize="8sp" />
            </FrameLayout>

            <TextView
                android:id="@+id/tvSongTitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:layout_marginEnd="14dp"
                android:ellipsize="end"
                android:fontFamily="sans-serif"
                android:maxLines="1"
                android:text="Husn"
                android:textColor="@color/deep_green"
                android:textSize="28sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toStartOf="@id/btnEdit"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/albumCoverContainer" />

            <TextView
                android:id="@+id/tvSongArtist"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginTop="1dp"
                android:alpha="0.72"
                android:ellipsize="end"
                android:fontFamily="sans-serif"
                android:maxLines="1"
                android:text="Anuv Jain"
                android:textColor="@color/deep_green"
                android:textSize="15sp"
                app:layout_constraintEnd_toStartOf="@id/btnEdit"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvSongTitle" />

            <ImageButton
                android:id="@+id/btnEdit"
                android:layout_width="46dp"
                android:layout_height="38dp"
                android:layout_marginEnd="8dp"
                android:background="@drawable/bg_info_button"
                android:contentDescription="Edit"
                android:padding="10dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_edit"
                android:tint="@color/deep_green"
                app:layout_constraintEnd_toStartOf="@id/btnMore"
                app:layout_constraintTop_toTopOf="@id/tvSongTitle" />

            <ImageButton
                android:id="@+id/btnMore"
                android:layout_width="38dp"
                android:layout_height="38dp"
                android:background="@drawable/bg_info_button"
                android:contentDescription="More"
                android:padding="9dp"
                android:scaleType="centerInside"
                android:src="@drawable/ic_more_vert"
                android:tint="@color/deep_green"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvSongTitle" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/progressArea"
                android:layout_width="0dp"
                android:layout_height="16dp"
                android:layout_marginTop="18dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvSongArtist">

                <View
                    android:id="@+id/progressTrack"
                    android:layout_width="0dp"
                    android:layout_height="2dp"
                    android:background="@drawable/bg_progress_track"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <View
                    android:id="@+id/progressFill"
                    android:layout_width="4dp"
                    android:layout_height="2dp"
                    android:background="@drawable/bg_progress_fill"
                    app:layout_constraintBottom_toBottomOf="@id/progressTrack"
                    app:layout_constraintStart_toStartOf="@id/progressTrack"
                    app:layout_constraintTop_toTopOf="@id/progressTrack" />

                <View
                    android:id="@+id/progressDot"
                    android:layout_width="12dp"
                    android:layout_height="12dp"
                    android:background="@drawable/bg_progress_dot"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="@id/progressTrack"
                    app:layout_constraintTop_toTopOf="parent" />
            </androidx.constraintlayout.widget.ConstraintLayout>

            <TextView
                android:id="@+id/tvElapsed"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:fontFamily="sans-serif-medium"
                android:text="00:04"
                android:textColor="@color/deep_green"
                android:textSize="12sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/progressArea" />

            <TextView
                android:id="@+id/tvHiRes"
                android:layout_width="wrap_content"
                android:layout_height="20dp"
                android:background="@drawable/bg_hi_res_pill"
                android:fontFamily="sans-serif-medium"
                android:gravity="center"
                android:letterSpacing="0.08"
                android:paddingStart="10dp"
                android:paddingEnd="10dp"
                android:text="HI-RES LOSSLESS"
                android:textColor="@color/hi_res_text"
                android:textSize="8sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/progressArea" />

            <TextView
                android:id="@+id/tvDuration"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:fontFamily="sans-serif-medium"
                android:text="03:37"
                android:textColor="@color/deep_green"
                android:textSize="12sp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/progressArea" />

            <LinearLayout
                android:id="@+id/controlsRow"
                android:layout_width="0dp"
                android:layout_height="64dp"
                android:layout_marginTop="22dp"
                android:baselineAligned="false"
                android:gravity="center"
                android:orientation="horizontal"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvHiRes">

                <ImageButton
                    android:id="@+id/btnPrevious"
                    android:layout_width="0dp"
                    android:layout_height="64dp"
                    android:layout_marginEnd="10dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_control_dark"
                    android:contentDescription="Previous"
                    android:padding="20dp"
                    android:scaleType="centerInside"
                    android:src="@drawable/ic_previous"
                    android:tint="@color/light_surface" />

                <ImageButton
                    android:id="@+id/btnPlayPause"
                    android:layout_width="0dp"
                    android:layout_height="64dp"
                    android:layout_marginEnd="10dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_pause_button"
                    android:contentDescription="Pause"
                    android:padding="21dp"
                    android:scaleType="centerInside"
                    android:src="@drawable/ic_pause"
                    android:tint="@color/deep_green" />

                <ImageButton
                    android:id="@+id/btnNext"
                    android:layout_width="0dp"
                    android:layout_height="64dp"
                    android:layout_weight="1"
                    android:background="@drawable/bg_control_dark"
                    android:contentDescription="Next"
                    android:padding="20dp"
                    android:scaleType="centerInside"
                    android:src="@drawable/ic_next"
                    android:tint="@color/light_surface" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/bottomBar"
                android:layout_width="0dp"
                android:layout_height="52dp"
                android:layout_marginTop="16dp"
                android:background="@drawable/bg_bottom_bar"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/controlsRow">

                <ImageButton
                    android:id="@+id/btnShuffle"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="@null"
                    android:contentDescription="Shuffle"
                    android:padding="15dp"
                    android:scaleType="centerInside"
                    android:src="@drawable/ic_shuffle"
                    android:tint="@color/deep_green" />

                <View
                    android:layout_width="1dp"
                    android:layout_height="24dp"
                    android:background="@color/divider" />

                <ImageButton
                    android:id="@+id/btnRepeat"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="@null"
                    android:contentDescription="Repeat"
                    android:padding="15dp"
                    android:scaleType="centerInside"
                    android:src="@drawable/ic_repeat"
                    android:tint="@color/deep_green" />

                <View
                    android:layout_width="1dp"
                    android:layout_height="24dp"
                    android:background="@color/divider" />

                <ImageButton
                    android:id="@+id/btnFavorite"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:background="@null"
                    android:contentDescription="Favorite"
                    android:padding="15dp"
                    android:scaleType="centerInside"
                    android:src="@drawable/ic_heart_outline"
                    android:tint="@color/deep_green" />
            </LinearLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>
    </ScrollView>
</androidx.constraintlayout.widget.ConstraintLayout>
```

### app/src/main/java/com/example/musicplayer/MainActivity.kt
```kotlin
package com.example.musicplayer

import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.musicplayer.databinding.ActivityMainBinding
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private data class Song(
        val title: String,
        val artist: String,
        val coverTitle: String,
        val coverArtist: String,
        val elapsedSeconds: Int,
        val durationSeconds: Int
    )

    private val songs = listOf(
        Song(
            title = "Husn",
            artist = "Anuv Jain",
            coverTitle = "H U S N",
            coverArtist = "ANUV JAIN",
            elapsedSeconds = 4,
            durationSeconds = 217
        ),
        Song(
            title = "Misfits",
            artist = "Anuv Jain",
            coverTitle = "H U S N",
            coverArtist = "ANUV JAIN",
            elapsedSeconds = 0,
            durationSeconds = 204
        ),
        Song(
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            coverTitle = "H U S N",
            coverArtist = "ANUV JAIN",
            elapsedSeconds = 0,
            durationSeconds = 188
        )
    )

    private var currentIndex = 0
    private var isPlaying = true
    private var isFavorite = false
    private var isShuffleOn = true
    private var isRepeatOn = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_mint_top)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.bg_mint_bottom)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        bindSong(songs[currentIndex])
        setupActions()
        updatePlayPauseIcon()
        updateFavoriteIcon()
        updateToggleState()
    }

    private fun setupActions() {
        binding.btnCollapse.setOnClickListener { finish() }
        binding.btnQueue.setOnClickListener { }
        binding.btnEqualizer.setOnClickListener { }
        binding.btnEdit.setOnClickListener { }
        binding.btnMore.setOnClickListener { }

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayPauseIcon()
        }

        binding.btnPrevious.setOnClickListener {
            currentIndex = if (currentIndex - 1 < 0) songs.lastIndex else currentIndex - 1
            isPlaying = true
            bindSong(songs[currentIndex])
            updatePlayPauseIcon()
        }

        binding.btnNext.setOnClickListener {
            currentIndex = if (currentIndex + 1 >= songs.size) 0 else currentIndex + 1
            isPlaying = true
            bindSong(songs[currentIndex])
            updatePlayPauseIcon()
        }

        binding.btnFavorite.setOnClickListener {
            isFavorite = !isFavorite
            updateFavoriteIcon()
        }

        binding.btnShuffle.setOnClickListener {
            isShuffleOn = !isShuffleOn
            updateToggleState()
        }

        binding.btnRepeat.setOnClickListener {
            isRepeatOn = !isRepeatOn
            updateToggleState()
        }
    }

    private fun bindSong(song: Song) {
        binding.tvSongTitle.text = song.title
        binding.tvSongArtist.text = song.artist
        binding.tvCoverTitle.text = song.coverTitle
        binding.tvCoverArtist.text = song.coverArtist
        binding.tvElapsed.text = formatTime(song.elapsedSeconds)
        binding.tvDuration.text = formatTime(song.durationSeconds)
        updateProgress(song.elapsedSeconds.toFloat() / song.durationSeconds.toFloat())
    }

    private fun updateProgress(ratio: Float) {
        binding.progressTrack.post {
            val trackWidth = binding.progressTrack.width
            val dotWidth = binding.progressDot.width
            if (trackWidth <= 0 || dotWidth <= 0) return@post

            val safeRatio = ratio.coerceIn(0f, 1f)
            val dotCenter = trackWidth * safeRatio
            val maxTranslation = (trackWidth - dotWidth).coerceAtLeast(0).toFloat()
            val translationX = (dotCenter - dotWidth / 2f).coerceIn(0f, maxTranslation)
            binding.progressDot.translationX = translationX

            val fillWidth = dotCenter.roundToInt().coerceIn(1, trackWidth)
            binding.progressFill.layoutParams = binding.progressFill.layoutParams.apply {
                width = fillWidth
            }
        }
    }

    private fun updatePlayPauseIcon() {
        binding.btnPlayPause.setImageResource(
            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )
        binding.btnPlayPause.contentDescription = if (isPlaying) "Pause" else "Play"
    }

    private fun updateFavoriteIcon() {
        binding.btnFavorite.setImageResource(
            if (isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
        )
        binding.btnFavorite.alpha = 1f
    }

    private fun updateToggleState() {
        binding.btnShuffle.alpha = if (isShuffleOn) 1f else 0.5f
        binding.btnRepeat.alpha = if (isRepeatOn) 1f else 0.5f
    }

    private fun formatTime(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d".format(minutes, seconds)
    }
}
```