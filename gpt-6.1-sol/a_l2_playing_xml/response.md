以下实现按截图中的单屏音乐播放器还原：顶部导航、方形专辑封面、歌曲信息、进度条、播放控制和底部快捷操作。专辑封面使用占位图；接入真实封面时，可直接替换 `ivAlbumArt` 的图片资源。

启用 ViewBinding，并确保项目已包含 AndroidX ConstraintLayout：

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}
```

### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="player_background">#83C9B7</color>
    <color name="player_background_top">#8BCDBD</color>
    <color name="player_background_bottom">#79C1AE</color>
    <color name="player_dark">#14594D</color>
    <color name="player_text">#155C50</color>
    <color name="player_muted">#286E62</color>
    <color name="player_control_surface">#DCECE6</color>
    <color name="player_control_surface_alt">#D4E6E0</color>
    <color name="player_primary">#11745F</color>
    <color name="player_progress_track">#438E7D</color>
    <color name="player_light_blue">#A9C9E5</color>
    <color name="player_white">#F4FBF8</color>
    <color name="player_black">#173B35</color>
    <color name="player_album_top">#193D35</color>
    <color name="player_album_bottom">#638E7F</color>
</resources>
```

### `app/src/main/res/drawable/bg_player_gradient.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="24dp" />
    <gradient
        android:angle="270"
        android:startColor="@color/player_background_top"
        android:centerColor="@color/player_background"
        android:endColor="@color/player_background_bottom"
        android:type="linear" />
</shape>
```

### `app/src/main/res/drawable/bg_album_placeholder.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="14dp" />
    <gradient
        android:angle="135"
        android:startColor="@color/player_album_top"
        android:centerColor="#305D50"
        android:endColor="@color/player_album_bottom"
        android:type="linear" />
</shape>
```

### `app/src/main/res/drawable/bg_header_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="12dp" />
    <solid android:color="#DDF0E9" />
</shape>
```

### `app/src/main/res/drawable/bg_round_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="50dp" />
    <solid android:color="#DDF0E9" />
</shape>
```

### `app/src/main/res/drawable/bg_play_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="28dp" />
    <solid android:color="@color/player_primary" />
</shape>
```

### `app/src/main/res/drawable/bg_pause_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="18dp" />
    <solid android:color="@color/player_light_blue" />
</shape>
```

### `app/src/main/res/drawable/bg_quick_actions.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="28dp" />
    <solid android:color="#E8F3EF" />
    <stroke
        android:width="2dp"
        android:color="#F5FBF8" />
</shape>
```

### `app/src/main/res/drawable/bg_quick_action_item.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="18dp" />
    <solid android:color="#D2E3DD" />
</shape>
```

### `app/src/main/res/drawable/ic_chevron_down.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/player_dark"
        android:pathData="M7.4,9.2L12,13.8l4.6,-4.6 1.4,1.4 -6,6 -6,-6z" />
</vector>
```

### `app/src/main/res/drawable/ic_devices.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/player_dark"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M5,4.5h9a2,2 0,0 1,2 2v11a2,2 0,0 1,-2 2H5a2,2 0,0 1,-2 -2v-11a2,2 0,0 1,2 -2zM7,16.5h5M17.5,7.5h2a1.5,1.5 0,0 1,1.5 1.5v7a1.5,1.5 0,0 1,-1.5 1.5h-1M18,10l2,2 -2,2" />
</vector>
```

### `app/src/main/res/drawable/ic_queue.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/player_dark"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M4,6h12M4,11h12M4,16h7M19,12v8M15,16h8" />
</vector>
```

### `app/src/main/res/drawable/ic_add_queue.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/player_dark"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M4,6h11M4,11h9M4,16h6M18,12v8M14,16h8" />
</vector>
```

### `app/src/main/res/drawable/ic_more.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/player_dark"
        android:pathData="M12,5a1.7,1.7 0,1 0,0 3.4A1.7,1.7 0,0 0,12 5zM12,10.3a1.7,1.7 0,1 0,0 3.4 1.7,1.7 0,0 0,0 -3.4zM12,15.6a1.7,1.7 0,1 0,0 3.4 1.7,1.7 0,0 0,0 -3.4z" />
</vector>
```

### `app/src/main/res/drawable/ic_previous.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/player_white"
        android:pathData="M6,6h2v12H6zM19,6.5v11l-9,-5.5z" />
</vector>
```

### `app/src/main/res/drawable/ic_pause.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/player_black"
        android:pathData="M6,5h4v14H6zM14,5h4v14h-4z" />
</vector>
```

### `app/src/main/res/drawable/ic_play.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/player_white"
        android:pathData="M7,5.5v13l11,-6.5z" />
</vector>
```

### `app/src/main/res/drawable/ic_next.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/player_white"
        android:pathData="M16,6h2v12h-2zM5,6.5l9,5.5 -9,5.5z" />
</vector>
```

### `app/src/main/res/drawable/ic_shuffle.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/player_black"
        android:strokeWidth="1.9"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M16,4h4v4M4,7h2.5c4.5,0 6,10 10,10H20M16,14l4,3 -4,3M4,17h2.5c1.2,0 2.1,-1.1 2.9,-2.4M14.6,8.1c0.6,-0.7 1.2,-1.1 1.9,-1.1H20M16,4l4,3" />
</vector>
```

### `app/src/main/res/drawable/ic_repeat.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/player_black"
        android:strokeWidth="1.9"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M17,2l3,3 -3,3M4,11V9a4,4 0,0 1,4 -4h12M7,22l-3,-3 3,-3M20,13v2a4,4 0,0 1,-4 4H4" />
</vector>
```

### `app/src/main/res/drawable/ic_heart.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/player_black"
        android:strokeWidth="1.8"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:pathData="M20.8,8.8c0,4.2 -8.8,10 -8.8,10s-8.8,-5.8 -8.8,-10a4.6,4.6 0,0 1,8.8 -1.8 4.6,4.6 0,0 1,8.8 1.8z" />
</vector>
```

### `app/src/main/res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/playerRoot"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_player_gradient"
    android:clipToOutline="true"
    android:paddingStart="18dp"
    android:paddingEnd="18dp"
    tools:context=".MainActivity">

    <ImageView
        android:id="@+id/ivCollapse"
        android:layout_width="30dp"
        android:layout_height="30dp"
        android:background="@drawable/bg_round_button"
        android:contentDescription="收起播放器"
        android:padding="7dp"
        android:src="@drawable/ic_chevron_down"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        android:layout_marginTop="14dp" />

    <TextView
        android:id="@+id/tvNowPlaying"
        android:layout_width="0dp"
        android:layout_height="30dp"
        android:gravity="center_vertical"
        android:text="Now Playing"
        android:textColor="@color/player_dark"
        android:textSize="14sp"
        android:textStyle="bold"
        app:layout_constraintStart_toEndOf="@id/ivCollapse"
        app:layout_constraintEnd_toStartOf="@id/ivDevices"
        app:layout_constraintTop_toTopOf="@id/ivCollapse"
        app:layout_constraintBottom_toBottomOf="@id/ivCollapse"
        android:layout_marginStart="16dp"
        android:layout_marginEnd="8dp" />

    <ImageView
        android:id="@+id/ivDevices"
        android:layout_width="36dp"
        android:layout_height="32dp"
        android:background="@drawable/bg_header_button"
        android:contentDescription="播放设备"
        android:padding="7dp"
        android:src="@drawable/ic_devices"
        app:layout_constraintEnd_toStartOf="@id/ivQueue"
        app:layout_constraintTop_toTopOf="@id/ivCollapse"
        app:layout_constraintBottom_toBottomOf="@id/ivCollapse"
        android:layout_marginEnd="5dp" />

    <ImageView
        android:id="@+id/ivQueue"
        android:layout_width="36dp"
        android:layout_height="32dp"
        android:background="@drawable/bg_header_button"
        android:contentDescription="播放队列"
        android:padding="7dp"
        android:src="@drawable/ic_queue"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/ivCollapse"
        app:layout_constraintBottom_toBottomOf="@id/ivCollapse" />

    <ImageView
        android:id="@+id/ivAlbumArt"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_marginTop="20dp"
        android:contentDescription="Husn 专辑封面"
        android:scaleType="centerCrop"
        android:background="@drawable/bg_album_placeholder"
        android:src="@drawable/bg_album_placeholder"
        app:layout_constraintDimensionRatio="1:1"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/ivCollapse"
        app:layout_constraintWidth_max="360dp"
        tools:ignore="ContentDescription" />

    <TextView
        android:id="@+id/tvSongTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="22dp"
        android:text="Husn"
        android:textColor="@color/player_dark"
        android:textSize="18sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toStartOf="@id/ivAddToQueue"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/ivAlbumArt"
        android:layout_marginEnd="8dp" />

    <TextView
        android:id="@+id/tvArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:text="Anuv Jain"
        android:textColor="@color/player_muted"
        android:textSize="14sp"
        app:layout_constraintEnd_toStartOf="@id/ivAddToQueue"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvSongTitle"
        android:layout_marginEnd="8dp" />

    <ImageView
        android:id="@+id/ivAddToQueue"
        android:layout_width="35dp"
        android:layout_height="35dp"
        android:background="@drawable/bg_header_button"
        android:contentDescription="添加到队列"
        android:padding="8dp"
        android:src="@drawable/ic_add_queue"
        app:layout_constraintEnd_toStartOf="@id/ivMore"
        app:layout_constraintTop_toTopOf="@id/tvSongTitle" />

    <ImageView
        android:id="@+id/ivMore"
        android:layout_width="35dp"
        android:layout_height="35dp"
        android:background="@drawable/bg_round_button"
        android:contentDescription="更多选项"
        android:padding="7dp"
        android:src="@drawable/ic_more"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/ivSongTitle" />

    <SeekBar
        android:id="@+id/seekBar"
        android:layout_width="0dp"
        android:layout_height="16dp"
        android:layout_marginTop="12dp"
        android:max="217"
        android:progress="4"
        android:progressTint="@color/player_primary"
        android:progressBackgroundTint="@color/player_progress_track"
        android:thumbTint="@color/player_primary"
        android:splitTrack="false"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvArtist" />

    <TextView
        android:id="@+id/tvCurrentTime"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="00:04"
        android:textColor="@color/player_dark"
        android:textSize="11sp"
        android:textStyle="bold"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/seekBar"
        android:layout_marginTop="6dp" />

    <TextView
        android:id="@+id/tvQuality"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_quick_action_item"
        android:paddingStart="9dp"
        android:paddingTop="3dp"
        android:paddingEnd="9dp"
        android:paddingBottom="3dp"
        android:text="HI-RES LOSSLESS"
        android:textColor="@color/player_muted"
        android:textSize="8sp"
        android:letterSpacing="0.04"
        app:layout_constraintBottom_toBottomOf="@id/tvCurrentTime"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvCurrentTime" />

    <TextView
        android:id="@+id/tvDuration"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="03:37"
        android:textColor="@color/player_dark"
        android:textSize="11sp"
        android:textStyle="bold"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/tvCurrentTime" />

    <ImageView
        android:id="@+id/ivPrevious"
        android:layout_width="0dp"
        android:layout_height="58dp"
        android:layout_marginStart="8dp"
        android:layout_marginTop="24dp"
        android:layout_marginEnd="5dp"
        android:background="@drawable/bg_play_button"
        android:contentDescription="上一首"
        android:padding="17dp"
        android:src="@drawable/ic_previous"
        app:layout_constraintEnd_toStartOf="@id/ivPause"
        app:layout_constraintHorizontal_weight="1"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvCurrentTime" />

    <ImageView
        android:id="@+id/ivPause"
        android:layout_width="0dp"
        android:layout_height="58dp"
        android:layout_marginStart="0dp"
        android:layout_marginEnd="0dp"
        android:background="@drawable/bg_pause_button"
        android:contentDescription="暂停"
        android:padding="18dp"
        android:src="@drawable/ic_pause"
        app:layout_constraintEnd_toStartOf="@id/ivNext"
        app:layout_constraintHorizontal_weight="1.1"
        app:layout_constraintStart_toEndOf="@id/ivPrevious"
        app:layout_constraintTop_toTopOf="@id/ivPrevious" />

    <ImageView
        android:id="@+id/ivNext"
        android:layout_width="0dp"
        android:layout_height="58dp"
        android:layout_marginStart="5dp"
        android:layout_marginEnd="8dp"
        android:background="@drawable/bg_play_button"
        android:contentDescription="下一首"
        android:padding="17dp"
        android:src="@drawable/ic_next"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintHorizontal_weight="1"
        app:layout_constraintStart_toEndOf="@id/ivPause"
        app:layout_constraintTop_toTopOf="@id/ivPrevious" />

    <LinearLayout
        android:id="@+id/quickActions"
        android:layout_width="0dp"
        android:layout_height="48dp"
        android:layout_marginStart="18dp"
        android:layout_marginTop="16dp"
        android:layout_marginEnd="18dp"
        android:background="@drawable/bg_quick_actions"
        android:gravity="center"
        android:orientation="horizontal"
        android:padding="4dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/ivPrevious">

        <ImageView
            android:id="@+id/ivShuffle"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_marginEnd="3dp"
            android:layout_weight="1"
            android:background="@drawable/bg_quick_action_item"
            android:contentDescription="随机播放"
            android:padding="12dp"
            android:src="@drawable/ic_shuffle" />

        <ImageView
            android:id="@+id/ivRepeat"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_marginEnd="3dp"
            android:layout_weight="1"
            android:background="@drawable/bg_quick_action_item"
            android:contentDescription="循环播放"
            android:padding="12dp"
            android:src="@drawable/ic_repeat" />

        <ImageView
            android:id="@+id/ivFavorite"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:background="@drawable/bg_quick_action_item"
            android:contentDescription="收藏歌曲"
            android:padding="12dp"
            android:src="@drawable/ic_heart" />

    </LinearLayout>

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/java/你的包名/MainActivity.kt`

将 `package` 替换为项目实际包名。下面的 Activity 绑定布局并提供基础播放按钮交互及 Mock 歌曲数据：

```kotlin
package com.example.musicplayer

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.musicplayer.databinding.ActivityMainBinding

data class Song(
    val title: String,
    val artist: String,
    val currentTime: String,
    val duration: String,
    val quality: String
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val mockSongs = listOf(
        Song(
            title = "Husn",
            artist = "Anuv Jain",
            currentTime = "00:04",
            duration = "03:37",
            quality = "HI-RES LOSSLESS"
        ),
        Song(
            title = "Baarishein",
            artist = "Anuv Jain",
            currentTime = "00:00",
            duration = "03:28",
            quality = "HI-RES LOSSLESS"
        ),
        Song(
            title = "Gul",
            artist = "Anuv Jain",
            currentTime = "00:00",
            duration = "03:37",
            quality = "HI-RES LOSSLESS"
        )
    )

    private var currentSongIndex = 0
    private var isPlaying = true
    private var isFavorite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bindSong(mockSongs[currentSongIndex])
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.ivPause.setOnClickListener {
            isPlaying = !isPlaying
            binding.ivPause.setImageResource(
                if (isPlaying) {
                    com.example.musicplayer.R.drawable.ic_pause
                } else {
                    com.example.musicplayer.R.drawable.ic_play
                }
            )
            binding.ivPause.contentDescription =
                if (isPlaying) "暂停" else "播放"
        }

        binding.ivNext.setOnClickListener {
            currentSongIndex = (currentSongIndex + 1) % mockSongs.size
            bindSong(mockSongs[currentSongIndex])
        }

        binding.ivPrevious.setOnClickListener {
            currentSongIndex =
                if (currentSongIndex == 0) mockSongs.lastIndex else currentSongIndex - 1
            bindSong(mockSongs[currentSongIndex])
        }

        binding.ivFavorite.setOnClickListener {
            isFavorite = !isFavorite
            Toast.makeText(
                this,
                if (isFavorite) "已收藏" else "已取消收藏",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.ivShuffle.setOnClickListener {
            Toast.makeText(this, "随机播放", Toast.LENGTH_SHORT).show()
        }

        binding.ivRepeat.setOnClickListener {
            Toast.makeText(this, "循环播放", Toast.LENGTH_SHORT).show()
        }

        binding.ivCollapse.setOnClickListener {
            finish()
        }

        binding.ivDevices.setOnClickListener {
            Toast.makeText(this, "播放设备", Toast.LENGTH_SHORT).show()
        }

        binding.ivQueue.setOnClickListener {
            Toast.makeText(this, "播放队列", Toast.LENGTH_SHORT).show()
        }

        binding.ivAddToQueue.setOnClickListener {
            Toast.makeText(this, "已添加到播放队列", Toast.LENGTH_SHORT).show()
        }

        binding.ivMore.setOnClickListener {
            Toast.makeText(this, "更多选项", Toast.LENGTH_SHORT).show()
        }
    }

    private fun bindSong(song: Song) {
        binding.tvSongTitle.text = song.title
        binding.tvArtist.text = song.artist
        binding.tvCurrentTime.text = song.currentTime
        binding.tvDuration.text = song.duration
        binding.tvQuality.text = song.quality
        binding.seekBar.progress = 4
        isPlaying = true
        binding.ivPause.setImageResource(R.drawable.ic_pause)
        binding.ivPause.contentDescription = "暂停"
    }
}
```

布局不含列表，因此没有额外的 RecyclerView 或 `item_xxx.xml` 文件；页面内容按截图作为单屏播放器直接排布。