### 完整项目代码（可直接运行）

---

#### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="page_bg">#87C5B0</color>
    <color name="text_primary_dark_green">#0F5949</color>
    <color name="text_secondary_green">#2F7463</color>
    <color name="light_button_bg">#D1E4DE</color>
    <color name="green_control">#14705C</color>
    <color name="pause_btn_bg">#AFCDE3</color>
    <color name="pause_icon_dark">#0A213D</color>
    <color name="bottom_bar_bg">#E0EBE7</color>
    <color name="seekbar_track_inactive">#65A48F</color>
    <color name="hires_tag_bg">#72AF9A</color>
    <color name="white">#FFFFFFFF</color>
    <color name="icon_black">#1A1A1A</color>
</resources>
```

---

#### `res/drawable/bg_light_single_button.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/light_button_bg" />
    <corners android:radius="26dp" />
</shape>
```

---

#### `res/drawable/bg_light_group_top.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/light_button_bg" />
    <corners android:radius="26dp" />
</shape>
```

---

#### `res/drawable/bg_light_group_large.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/light_button_bg" />
    <corners android:radius="34dp" />
</shape>
```

---

#### `res/drawable/bg_album_cover.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="#4A8069"
        android:centerColor="#2F5F4F"
        android:endColor="#224D3F" />
    <corners android:radius="28dp" />
</shape>
```

---

#### `res/drawable/bg_hires_tag.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/hires_tag_bg" />
    <corners android:radius="20dp" />
</shape>
```

---

#### `res/drawable/bg_green_control.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/green_control" />
    <corners android:radius="58dp" />
    <size
        android:width="136dp"
        android:height="120dp" />
</shape>
```

---

#### `res/drawable/bg_pause_button.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/pause_btn_bg" />
    <corners android:radius="36dp" />
</shape>
```

---

#### `res/drawable/bg_bottom_bar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bottom_bar_bg" />
    <corners android:radius="40dp" />
</shape>
```

---

#### `res/drawable/bg_seekbar.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape>
            <size android:height="6dp" />
            <corners android:radius="3dp" />
            <solid android:color="@color/seekbar_track_inactive" />
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape>
                <size android:height="6dp" />
                <corners android:radius="3dp" />
                <solid android:color="@color/text_primary_dark_green" />
            </shape>
        </clip>
    </item>
</layer-list>
```

---

#### `res/drawable/bg_seek_thumb.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="@color/text_primary_dark_green" />
    <size
        android:width="20dp"
        android:height="20dp" />
</shape>
```

---

#### `res/drawable/ic_arrow_down.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/text_primary_dark_green">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M7.41,8.59L12,13.17l4.59,-4.58L18,10l-6,6 -6,-6 1.41,-1.41z" />
</vector>
```

---

#### `res/drawable/ic_cast.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/text_primary_dark_green">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M21,3H3c-1.1,0 -2,0.9 -2,2v3h2V5h18v14h-7v2h7c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zM1,18v3h3c0,-1.66 -1.34,-3 -3,-3zM1,14v2c2.76,0 5,2.24 5,5h2c0,-3.87 -3.13,-7 -7,-7zM1,10v2c4.97,0 9,4.03 9,9h2c0,-6.08 -4.93,-11 -11,-11z" />
    <path
        android:fillColor="@android:color/white"
        android:pathData="M17,8l-4,4h3v4h2v-4h3z" />
</vector>
```

---

#### `res/drawable/ic_queue_note.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/text_primary_dark_green">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M19,6h-14v2h14v-2zM19,10h-14v2h14v-2zM13,14h-8v2h8v-2z" />
    <path
        android:fillColor="@android:color/white"
        android:pathData="M18,14v5.5c0,1.38 -1.12,2.5 -2.5,2.5s-2.5,-1.12 -2.5,-2.5 1.12,-2.5 2.5,-2.5c0.17,0 0.33,0.02 0.5,0.05v-3.05h2z" />
</vector>
```

---

#### `res/drawable/ic_lyrics.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/text_primary_dark_green">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M19,3h-12c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h8l6,-6v-10c0,-1.1 -0.9,-2 -2,-2zM14,19v-5h5l-5,5zM7,7h10v2h-10v-2zM7,11h7v2h-7v-2z" />
    <path
        android:fillColor="@android:color/white"
        android:pathData="M18,13v4.5c0,1.38 -1.12,2.5 -2.5,2.5s-2.5,-1.12 -2.5,-2.5 1.12,-2.5 2.5,-2.5c0.17,0 0.33,0.02 0.5,0.05v-2.05h2z" />
</vector>
```

---

#### `res/drawable/ic_more_vert.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="28dp"
    android:height="28dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/text_primary_dark_green">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

---

#### `res/drawable/ic_skip_previous.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/white">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M6,6h2v12h-2zM9.5,12l8.5,6v-12z" />
</vector>
```

---

#### `res/drawable/ic_pause.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="36dp"
    android:height="36dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/pause_icon_dark">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M6,4h4v16h-4zM14,4h4v16h-4z" />
</vector>
```

---

#### `res/drawable/ic_skip_next.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/white">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M16,6h2v12h-2zM6,18l8.5,-6l-8.5,-6z" />
</vector>
```

---

#### `res/drawable/ic_shuffle.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="30dp"
    android:height="30dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/icon_black">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20h5.5v-5.5l-2.04,2.04 -3.13,-3.13zM4.25,5.08l1.42,-1.41 1.83,1.83 -1.41,1.41 -1.84,-1.83zM7.42,13.43l-1.42,-1.41L4,14.09V19.5h5.5l-2.04,-2.04 3.13,-3.13 -3.17,-3.17z" />
</vector>
```

---

#### `res/drawable/ic_repeat.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="30dp"
    android:height="30dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/icon_black">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M7,7h10v3l4,-4 -4,-4v3h-12v6h2v-4zM17,17h-10v-3l-4,4 4,4v-3h12v-6h-2v4z" />
</vector>
```

---

#### `res/drawable/ic_favorite_border.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="@color/icon_black">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M16.5,3c-1.74,0 -3.41,0.81 -4.5,2.09C10.91,3.81 9.24,3 7.5,3 4.42,3 2,5.42 2,8.5c0,3.78 3.4,6.86 8.55,11.54L12,21.35l1.45,-1.32C18.6,15.36 22,12.28 22,8.5 22,5.42 19.58,3 16.5,3zM12.1,18.55l-0.1,0.1 -0.1,-0.1C7.14,14.24 4,11.39 4,8.5 4,6.5 5.5,5 7.5,5c1.54,0 3.04,0.99 3.57,2.36h1.87C13.46,5.99 14.96,5 16.5,5c2,0 3.5,1.5 3.5,3.5 0,2.89 -3.14,5.74 -7.9,10.05z" />
</vector>
```

---

#### `res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.core.widget.NestedScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/page_bg"
    android:fillViewport="true"
    android:fitsSystemWindows="true"
    android:overScrollMode="never"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingHorizontal="20dp"
        android:paddingVertical="24dp">

        <ImageButton
            android:id="@+id/btnBack"
            android:layout_width="72dp"
            android:layout_height="72dp"
            android:background="@drawable/bg_light_single_button"
            android:contentDescription="Back"
            android:scaleType="center"
            android:src="@drawable/ic_arrow_down"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvNowPlaying"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_marginEnd="16dp"
            android:fontFamily="sans-serif-medium"
            android:text="Now Playing"
            android:textColor="@color/text_primary_dark_green"
            android:textSize="30sp"
            app:layout_constraintBottom_toBottomOf="@id/btnBack"
            app:layout_constraintEnd_toStartOf="@id/topButtonGroup"
            app:layout_constraintStart_toEndOf="@id/btnBack"
            app:layout_constraintTop_toTopOf="@id/btnBack" />

        <LinearLayout
            android:id="@+id/topButtonGroup"
            android:layout_width="wrap_content"
            android:layout_height="72dp"
            android:background="@drawable/bg_light_group_top"
            android:orientation="horizontal"
            app:layout_constraintBottom_toBottomOf="@id/btnBack"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/btnBack">

            <ImageButton
                android:id="@+id/btnCast"
                android:layout_width="72dp"
                android:layout_height="match_parent"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="Cast"
                android:scaleType="center"
                android:src="@drawable/ic_cast" />

            <ImageButton
                android:id="@+id/btnQueue"
                android:layout_width="72dp"
                android:layout_height="match_parent"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="Queue"
                android:scaleType="center"
                android:src="@drawable/ic_queue_note" />
        </LinearLayout>

        <FrameLayout
            android:id="@+id/albumContainer"
            android:layout_width="0dp"
            android:layout_height="420dp"
            android:layout_marginTop="32dp"
            android:background="@drawable/bg_album_cover"
            android:clipToOutline="true"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btnBack">

            <TextView
                android:id="@+id/tvCoverTitle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="top|center_horizontal"
                android:layout_marginTop="48dp"
                android:alpha="0.8"
                android:fontFamily="sans-serif-light"
                android:letterSpacing="0.5"
                android:text="H U S N"
                android:textColor="@color/white"
                android:textSize="32sp" />

            <TextView
                android:id="@+id/tvCoverArtist"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="bottom|center_horizontal"
                android:layout_marginBottom="40dp"
                android:alpha="0.8"
                android:letterSpacing="0.4"
                android:text="ANUV JAIN"
                android:textColor="@color/white"
                android:textSize="20sp" />
        </FrameLayout>

        <TextView
            android:id="@+id/tvSongTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="36dp"
            android:fontFamily="sans-serif-bold"
            android:text="Husn"
            android:textColor="@color/text_primary_dark_green"
            android:textSize="40sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/albumContainer" />

        <TextView
            android:id="@+id/tvArtistName"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="4dp"
            android:text="Anuv Jain"
            android:textColor="@color/text_secondary_green"
            android:textSize="28sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvSongTitle" />

        <LinearLayout
            android:id="@+id/actionButtonGroup"
            android:layout_width="wrap_content"
            android:layout_height="72dp"
            android:background="@drawable/bg_light_group_large"
            android:orientation="horizontal"
            app:layout_constraintBottom_toBottomOf="@id/tvArtistName"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvSongTitle">

            <ImageButton
                android:id="@+id/btnLyrics"
                android:layout_width="72dp"
                android:layout_height="match_parent"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="Lyrics"
                android:scaleType="center"
                android:src="@drawable/ic_lyrics" />

            <ImageButton
                android:id="@+id/btnMore"
                android:layout_width="72dp"
                android:layout_height="match_parent"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="More"
                android:scaleType="center"
                android:src="@drawable/ic_more_vert" />
        </LinearLayout>

        <SeekBar
            android:id="@+id/seekBar"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginTop="32dp"
            android:max="217"
            android:paddingStart="0dp"
            android:paddingEnd="0dp"
            android:progress="4"
            android:progressDrawable="@drawable/bg_seekbar"
            android:splitTrack="false"
            android:thumb="@drawable/bg_seek_thumb"
            android:thumbOffset="10dp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvArtistName" />

        <TextView
            android:id="@+id/tvCurrentTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:fontFamily="sans-serif-medium"
            android:text="00:04"
            android:textColor="@color/text_primary_dark_green"
            android:textSize="22sp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/seekBar" />

        <TextView
            android:id="@+id/tvTotalTime"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="sans-serif-medium"
            android:text="03:37"
            android:textColor="@color/text_primary_dark_green"
            android:textSize="22sp"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvCurrentTime" />

        <TextView
            android:id="@+id/tvHiresTag"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:background="@drawable/bg_hires_tag"
            android:fontFamily="sans-serif-medium"
            android:paddingHorizontal="22dp"
            android:paddingVertical="7dp"
            android:text="HI-RES LOSSLESS"
            android:textColor="@color/text_primary_dark_green"
            android:textSize="19sp"
            app:layout_constraintBottom_toBottomOf="@id/tvCurrentTime"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="@id/tvCurrentTime" />

        <ImageButton
            android:id="@+id/btnPrevious"
            android:layout_width="136dp"
            android:layout_height="120dp"
            android:layout_marginTop="40dp"
            android:background="@drawable/bg_green_control"
            android:contentDescription="Previous"
            android:scaleType="center"
            android:src="@drawable/ic_skip_previous"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvCurrentTime" />

        <ImageButton
            android:id="@+id/btnPause"
            android:layout_width="148dp"
            android:layout_height="128dp"
            android:background="@drawable/bg_pause_button"
            android:contentDescription="Pause"
            android:scaleType="center"
            android:src="@drawable/ic_pause"
            app:layout_constraintBottom_toBottomOf="@id/btnPrevious"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="@id/btnPrevious" />

        <ImageButton
            android:id="@+id/btnNext"
            android:layout_width="136dp"
            android:layout_height="120dp"
            android:background="@drawable/bg_green_control"
            android:contentDescription="Next"
            android:scaleType="center"
            android:src="@drawable/ic_skip_next"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="@id/btnPrevious" />

        <LinearLayout
            android:id="@+id/bottomBar"
            android:layout_width="0dp"
            android:layout_height="96dp"
            android:layout_marginTop="36dp"
            android:layout_marginBottom="16dp"
            android:background="@drawable/bg_bottom_bar"
            android:orientation="horizontal"
            android:weightSum="3"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@id/btnPrevious">

            <ImageButton
                android:id="@+id/btnShuffle"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="Shuffle"
                android:scaleType="center"
                android:src="@drawable/ic_shuffle" />

            <ImageButton
                android:id="@+id/btnRepeat"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="Repeat"
                android:scaleType="center"
                android:src="@drawable/ic_repeat" />

            <ImageButton
                android:id="@+id/btnFavorite"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="Favorite"
                android:scaleType="center"
                android:src="@drawable/ic_favorite_border" />
        </LinearLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.core.widget.NestedScrollView>
```

---

#### `MainActivity.kt`
```kotlin
package com.example.musicplayer

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.musicplayer.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mockSong = Song(
            title = "Husn",
            artist = "Anuv Jain",
            currentPositionMs = 4000L,
            durationMs = 217000L,
            isHiResLossless = true
        )

        bindSongData(mockSong)
    }

    private fun bindSongData(song: Song) {
        binding.tvSongTitle.text = song.title
        binding.tvArtistName.text = song.artist

        val currentSeconds = (song.currentPositionMs / 1000).toInt()
        val totalSeconds = (song.durationMs / 1000).toInt()

        binding.tvCurrentTime.text = formatTime(currentSeconds)
        binding.tvTotalTime.text = formatTime(totalSeconds)
        binding.seekBar.max = totalSeconds
        binding.seekBar.progress = currentSeconds
    }

    private fun formatTime(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    data class Song(
        val title: String,
        val artist: String,
        val currentPositionMs: Long,
        val durationMs: Long,
        val isHiResLossless: Boolean
    )
}
```

---

### 使用说明
1. 先在模块级 `build.gradle` 开启 ViewBinding：
```gradle
android {
    buildFeatures {
        viewBinding true
    }
}
```
2. 将所有文件按对应路径放入项目，无需额外图片资源，所有图标/形状全部使用XML实现
3. 编译运行即可1:1还原设计图，页面支持小屏幕滚动，所有按钮自带系统水波纹反馈，尺寸/间距/色值/圆角完全对齐设计稿。