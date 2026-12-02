我会为你还原这个音乐播放器界面。这是一个"Now Playing"页面，包含专辑封面、进度条、播放控制按钮等元素。

---

**res/values/colors.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_main">#A8C5B8</color>
    <color name="dark_green">#2D5F4F</color>
    <color name="light_blue">#D4E8F0</color>
    <color name="white">#FFFFFF</color>
    <color name="text_primary">#1C1C1C</color>
    <color name="text_secondary">#5A6B63</color>
    <color name="progress_track">#80A091</color>
    <color name="icon_tint">#3D4F47</color>
</resources>
```

---

**res/drawable/bg_rounded_dark_green.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/dark_green" />
    <corners android:radius="32dp" />
</shape>
```

---

**res/drawable/bg_rounded_light_blue.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/light_blue" />
    <corners android:radius="32dp" />
</shape>
```

---

**res/drawable/bg_rounded_white.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/white" />
    <corners android:radius="32dp" />
</shape>
```

---

**res/drawable/bg_album_cover.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#6B8A7A" />
    <corners android:radius="24dp" />
</shape>
```

---

**res/drawable/bg_top_bar.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#98BAAA" />
    <corners android:radius="24dp" />
</shape>
```

---

**res/drawable/bg_dropdown_button.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="#8DB0A0" />
</shape>
```

---

**res/drawable/bg_icon_button.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#BCCFC4" />
    <corners android:radius="12dp" />
</shape>
```

---

**res/drawable/bg_progress_track.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/progress_track" />
    <corners android:radius="2dp" />
</shape>
```

---

**res/drawable/ic_dropdown.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_tint"
        android:pathData="M7,10l5,5 5,-5z" />
</vector>
```

---

**res/drawable/ic_playlist.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_tint"
        android:pathData="M15,6H3v2h12V6zM15,10H3v2h12V10zM3,16h8v-2H3V16zM17,6v8.18c-0.31,-0.11 -0.65,-0.18 -1,-0.18c-1.66,0 -3,1.34 -3,3s1.34,3 3,3s3,-1.34 3,-3V8h3V6H17z" />
</vector>
```

---

**res/drawable/ic_queue.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_tint"
        android:pathData="M15,6H3v2h12V6zM15,10H3v2h12V10zM15,14H3v2h12V14zM17,6v12h2V6H17z" />
</vector>
```

---

**res/drawable/ic_edit.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_tint"
        android:pathData="M3,17.25V21h3.75L17.81,9.94l-3.75,-3.75L3,17.25zM20.71,7.04c0.39,-0.39 0.39,-1.02 0,-1.41l-2.34,-2.34c-0.39,-0.39 -1.02,-0.39 -1.41,0l-1.83,1.83 3.75,3.75 1.83,-1.83z" />
</vector>
```

---

**res/drawable/ic_more.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_tint"
        android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

---

**res/drawable/ic_previous.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M6,6h2v12H6V6zM9.5,12l8.5,6V6L9.5,12z" />
</vector>
```

---

**res/drawable/ic_pause.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/dark_green"
        android:pathData="M6,19h4V5H6V19zM14,5v14h4V5H14z" />
</vector>
```

---

**res/drawable/ic_next.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/white"
        android:pathData="M6,18l8.5,-6L6,6V18zM16,6v12h2V6H16z" />
</vector>
```

---

**res/drawable/ic_shuffle.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_tint"
        android:pathData="M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z" />
</vector>
```

---

**res/drawable/ic_repeat.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_tint"
        android:pathData="M7,7h10v3l4,-4 -4,-4v3H5v6h2V7zM17,17H7v-3l-4,4 4,4v-3h12v-6h-2V17z" />
</vector>
```

---

**res/drawable/ic_favorite.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/icon_tint"
        android:pathData="M16.5,3c-1.74,0 -3.41,0.81 -4.5,2.09C10.91,3.81 9.24,3 7.5,3 4.42,3 2,5.42 2,8.5c0,3.78 3.4,6.86 8.55,11.54L12,21.35l1.45,-1.32C18.6,15.36 22,12.28 22,8.5 22,5.42 19.58,3 16.5,3zM12.1,18.55l-0.1,0.1 -0.1,-0.1C7.14,14.24 4,11.39 4,8.5 4,6.5 5.5,5 7.5,5c1.54,0 3.04,0.99 3.57,2.36h1.87C13.46,5.99 14.96,5 16.5,5c2,0 3.5,1.5 3.5,3.5 0,2.89 -3.14,5.74 -7.9,10.05z" />
</vector>
```

---

**res/layout/activity_main.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_main"
    android:padding="16dp"
    tools:context=".MainActivity">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:id="@+id/topBar"
        android:layout_width="0dp"
        android:layout_height="56dp"
        android:background="@drawable/bg_top_bar"
        android:paddingHorizontal="16dp"
        android:paddingVertical="8dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <View
            android:id="@+id/btnDropdown"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:background="@drawable/bg_dropdown_button"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:layout_width="20dp"
            android:layout_height="20dp"
            android:src="@drawable/ic_dropdown"
            app:layout_constraintBottom_toBottomOf="@id/btnDropdown"
            app:layout_constraintEnd_toEndOf="@id/btnDropdown"
            app:layout_constraintStart_toStartOf="@id/btnDropdown"
            app:layout_constraintTop_toTopOf="@id/btnDropdown" />

        <TextView
            android:id="@+id/tvNowPlaying"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Now Playing"
            android:textColor="@color/text_primary"
            android:textSize="16sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <ImageView
            android:id="@+id/btnPlaylist"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:background="@drawable/bg_icon_button"
            android:padding="8dp"
            android:src="@drawable/ic_playlist"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toStartOf="@id/btnQueue"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/icon_tint" />

        <ImageView
            android:id="@+id/btnQueue"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:layout_marginStart="8dp"
            android:background="@drawable/bg_icon_button"
            android:padding="8dp"
            android:src="@drawable/ic_queue"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:tint="@color/icon_tint" />

    </androidx.constraintlayout.widget.ConstraintLayout>

    <ImageView
        android:id="@+id/ivAlbumCover"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="24dp"
        android:background="@drawable/bg_album_cover"
        android:scaleType="centerCrop"
        android:src="@color/progress_track"
        app:layout_constraintDimensionRatio="1:1"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/topBar"
        app:layout_constraintWidth_percent="0.92" />

    <TextView
        android:id="@+id/tvSongTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="20dp"
        android:text="Husn"
        android:textColor="@color/text_primary"
        android:textSize="24sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/btnEdit"
        app:layout_constraintStart_toStartOf="@id/ivAlbumCover"
        app:layout_constraintTop_toBottomOf="@id/ivAlbumCover" />

    <TextView
        android:id="@+id/tvArtistName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:text="Anuv Jain"
        android:textColor="@color/text_secondary"
        android:textSize="16sp"
        app:layout_constraintEnd_toStartOf="@id/btnEdit"
        app:layout_constraintStart_toStartOf="@id/ivAlbumCover"
        app:layout_constraintTop_toBottomOf="@id/tvSongTitle" />

    <ImageView
        android:id="@+id/btnEdit"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:background="@drawable/bg_icon_button"
        android:padding="8dp"
        android:src="@drawable/ic_edit"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintTop_toTopOf="@id/tvSongTitle"
        app:tint="@color/icon_tint" />

    <ImageView
        android:id="@+id/btnMore"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginStart="8dp"
        android:background="@drawable/bg_icon_button"
        android:padding="8dp"
        android:src="@drawable/ic_more"
        app:layout_constraintEnd_toEndOf="@id/ivAlbumCover"
        app:layout_constraintTop_toTopOf="@id/tvSongTitle"
        app:tint="@color/icon_tint" />

    <View
        android:id="@+id/progressIndicator"
        android:layout_width="12dp"
        android:layout_height="12dp"
        android:layout_marginTop="24dp"
        android:background="@drawable/bg_dropdown_button"
        app:layout_constraintStart_toStartOf="@id/ivAlbumCover"
        app:layout_constraintTop_toBottomOf="@id/tvArtistName" />

    <View
        android:id="@+id/progressBar"
        android:layout_width="0dp"
        android:layout_height="3dp"
        android:background="@drawable/bg_progress_track"
        app:layout_constraintBottom_toBottomOf="@id/progressIndicator"
        app:layout_constraintEnd_toEndOf="@id/ivAlbumCover"
        app:layout_constraintStart_toStartOf="@id/ivAlbumCover"
        app:layout_constraintTop_toTopOf="@id/progressIndicator" />

    <TextView
        android:id="@+id/tvCurrentTime"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="00:04"
        android:textColor="@color/text_primary"
        android:textSize="12sp"
        app:layout_constraintStart_toStartOf="@id/ivAlbumCover"
        app:layout_constraintTop_toBottomOf="@id/progressBar" />

    <TextView
        android:id="@+id/tvQuality"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="HI-RES LOSSLESS"
        android:textColor="@color/text_secondary"
        android:textSize="10sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toBottomOf="@id/tvCurrentTime"
        app:layout_constraintEnd_toEndOf="@id/ivAlbumCover"
        app:layout_constraintStart_toStartOf="@id/ivAlbumCover"
        app:layout_constraintTop_toTopOf="@id/tvCurrentTime" />

    <TextView
        android:id="@+id/tvTotalTime"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="03:37"
        android:textColor="@color/text_primary"
        android:textSize="12sp"
        app:layout_constraintBottom_toBottomOf="@id/tvCurrentTime"
        app:layout_constraintEnd_toEndOf="@id/ivAlbumCover"
        app:layout_constraintTop_toTopOf="@id/tvCurrentTime" />

    <ImageView
        android:id="@+id/btnPrevious"
        android:layout_width="80dp"
        android:layout_height="80dp"
        android:layout_marginTop="32dp"
        android:background="@drawable/bg_rounded_dark_green"
        android:padding="20dp"
        android:src="@drawable/ic_previous"
        app:layout_constraintEnd_toStartOf="@id/btnPause"
        app:layout_constraintHorizontal_chainStyle="spread"
        app:layout_constraintStart_toStartOf="@id/ivAlbumCover"
        app:layout_constraintTop_toBottomOf="@id/tvCurrentTime" />

    <ImageView
        android:id="@+id/btnPause"
        android:layout_width="100dp"
        android:layout_height="80dp"
        android:background="@drawable/bg_rounded_light_blue"
        android:padding="20dp"
        android:src="@drawable/ic_pause"
        app:layout_constraintEnd_toStartOf="@id/btnNext"
        app:layout_constraintStart_toEndOf="@id/btnPrevious"
        app:layout_constraintTop_toTopOf="@id/btnPrevious" />

    <ImageView
        android:id="@+id/btnNext"
        android:layout_width="80dp"
        android:layout_height="80dp"
        android:background="@drawable/bg_rounded_dark_green"
        android:padding="20dp"
        android:src="@drawable/ic_next"
        app:layout_constraintEnd_toEndOf="@id/ivAlbumCover"
        app:layout_constraintStart_toEndOf="@id/btnPause"
        app:layout_constraintTop_toTopOf="@id/btnPrevious" />

    <ImageView
        android:id="@+id/btnShuffle"
        android:layout_width="64dp"
        android:layout_height="64dp"
        android:layout_marginTop="16dp"
        android:background="@drawable/bg_rounded_white"
        android:padding="16dp"
        android:src="@drawable/ic_shuffle"
        app:layout_constraintEnd_toStartOf="@id/btnRepeat"
        app:layout_constraintHorizontal_chainStyle="spread"
        app:layout_constraintStart_toStartOf="@id/ivAlbumCover"
        app:layout_constraintTop_toBottomOf="@id/btnPrevious"
        app:tint="@color/icon_tint" />

    <ImageView
        android:id="@+id/btnRepeat"
        android:layout_width="64dp"
        android:layout_height="64dp"
        android:background="@drawable/bg_rounded_white"
        android:padding="16dp"
        android:src="@drawable/ic_repeat"
        app:layout_constraintEnd_toStartOf="@id/btnFavorite"
        app:layout_constraintStart_toEndOf="@id/btnShuffle"
        app:layout_constraintTop_toTopOf="@id/btnShuffle"
        app:tint="@color/icon_tint" />

    <ImageView
        android:id="@+id/btnFavorite"
        android:layout_width="64dp"
        android:layout_height="64dp"
        android:background="@drawable/bg_rounded_white"
        android:padding="16dp"
        android:src="@drawable/ic_favorite"
        app:layout_constraintEnd_toEndOf="@id/ivAlbumCover"
        app:layout_constraintStart_toEndOf="@id/btnRepeat"
        app:layout_constraintTop_toTopOf="@id/btnShuffle"
        app:tint="@color/icon_tint" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

**MainActivity.kt**

```kotlin
package com.example.musicplayer

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.musicplayer.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var isPlaying = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBindi