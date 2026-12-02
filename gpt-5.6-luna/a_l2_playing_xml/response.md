以下代码按设计图实现了一个可运行的音乐播放页，包含：

- 薄荷绿色圆角页面背景
- 顶部导航栏
- 专辑封面区域
- 歌曲信息
- 播放进度条
- HI-RES LOSSLESS 标签
- 上一首 / 播放暂停 / 下一首按钮
- 随机、循环、收藏操作栏
- ViewBinding
- Kotlin 自定义专辑封面绘制
- 所有圆角、渐变、描边 drawable

默认包名使用：`com.example.musicui`

---

### `res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="screen_background">#153F3A</color>
    <color name="page_mint">#9CD8C8</color>
    <color name="page_mint_dark">#8CCBBB</color>
    <color name="primary_green">#075849</color>
    <color name="primary_green_2">#0B6655</color>
    <color name="text_dark">#075849</color>
    <color name="text_muted">#367B6D</color>
    <color name="white">#FFFFFF</color>
    <color name="white_70">#B8E1D7</color>
    <color name="white_85">#D9EEE9</color>
    <color name="track_background">#61B9A8</color>
    <color name="track_progress">#0A5E4E</color>
    <color name="button_blue">#B3D5EA</color>
    <color name="album_dark">#244F4A</color>
    <color name="album_green">#487B70</color>
    <color name="album_light">#9AC4B2</color>
    <color name="album_pink">#E75D8A</color>
    <color name="album_pink_dark">#AF3E67</color>
</resources>
```

---

### `res/drawable/bg_page.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/page_mint" />

    <corners
        android:topLeftRadius="21dp"
        android:topRightRadius="21dp"
        android:bottomLeftRadius="21dp"
        android:bottomRightRadius="21dp" />
</shape>
```

---

### `res/drawable/bg_top_circle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#D8F0EA" />
    <corners android:radius="50dp" />
</shape>
```

---

### `res/drawable/bg_secondary_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#D3ECE6" />
    <corners android:radius="28dp" />
</shape>
```

---

### `res/drawable/bg_play_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/button_blue" />
    <corners android:radius="20dp" />
</shape>
```

---

### `res/drawable/bg_primary_control.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/primary_green_2" />
    <corners android:radius="32dp" />
</shape>
```

---

### `res/drawable/bg_bottom_action.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">

    <item>
        <shape>
            <solid android:color="#D7ECE7" />
            <corners android:radius="28dp" />
        </shape>
    </item>

    <item
        android:left="2dp"
        android:top="2dp"
        android:right="2dp"
        android:bottom="2dp">
        <shape>
            <solid android:color="#C5E5DE" />
            <corners android:radius="26dp" />
        </shape>
    </item>

</layer-list>
```

---

### `res/drawable/bg_quality_label.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#7FC4B4" />
    <corners android:radius="12dp" />
</shape>
```

---

### `res/drawable/ic_chevron_down.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="20"
    android:viewportHeight="20">

    <path
        android:fillColor="@color/primary_green"
        android:pathData="M5.5,7.2 L10,11.7 L14.5,7.2 L15.8,8.5 L10,14.3 L4.2,8.5 Z" />
</vector>
```

---

### `res/drawable/ic_music_note.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="22"
    android:viewportHeight="22">

    <path
        android:fillColor="@color/primary_green"
        android:pathData="M14.8,3.3V14.2C14.2,13.8 13.4,13.6 12.5,13.6C10.5,13.6 8.9,14.7 8.9,16.2C8.9,17.7 10.5,18.8 12.5,18.8C14.7,18.8 16.3,17.6 16.3,15.9V7.2L19,6.4V3.3H14.8Z" />
</vector>
```

---

### `res/drawable/ic_equalizer.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="22dp"
    android:height="22dp"
    android:viewportWidth="22"
    android:viewportHeight="22">

    <path
        android:fillColor="@color/primary_green"
        android:pathData="M4,5.2H18V7H4ZM4,9.5H14V11.3H4ZM4,13.8H18V15.6H4ZM4,18.1H11V19.9H4Z" />
</vector>
```

---

### `res/drawable/ic_previous.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/white"
        android:pathData="M6,5H8V19H6ZM18,6.2L10,12L18,17.8Z" />
</vector>
```

---

### `res/drawable/ic_next.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/white"
        android:pathData="M16,5H18V19H16ZM6,6.2L14,12L6,17.8Z" />
</vector>
```

---

### `res/drawable/ic_shuffle.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="23dp"
    android:height="23dp"
    android:viewportWidth="23"
    android:viewportHeight="23">

    <path
        android:fillColor="@color/primary_green"
        android:pathData="M16.2,4L19,6.8L16.2,9.6V7.8H14.7C13.1,7.8 12.2,8.5 11.4,9.9L8.2,15.1C7.2,16.7 6,17.5 4,17.5V15.7C5.3,15.7 6,15.3 6.7,14.2L9.9,9C11,7.2 12.4,6 14.7,6H16.2ZM16.2,13.4L19,16.2L16.2,19V17.2H14.8C13.4,17.2 12.5,16.6 11.7,15.3L10.7,13.7L11.8,12L13.1,14.2C13.5,14.9 14,15.4 14.8,15.4H16.2Z" />
</vector>
```

---

### `res/drawable/ic_repeat.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="23dp"
    android:height="23dp"
    android:viewportWidth="23"
    android:viewportHeight="23">

    <path
        android:fillColor="@color/primary_green"
        android:pathData="M6,6H16.3L14.5,4.2L15.8,2.9L19.8,6.9L15.8,10.9L14.5,9.6L16.3,7.8H6C5.4,7.8 5,8.2 5,8.8V11H3.2V8.8C3.2,7.2 4.4,6 6,6ZM17,12V14.2C17,14.8 16.6,15.2 16,15.2H5.7L7.5,17L6.2,18.3L2.2,14.3L6.2,10.3L7.5,11.6L5.7,13.4H16C16.6,13.4 17,13 17,12Z" />
</vector>
```

---

### `res/drawable/ic_heart.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="@color/primary_green"
        android:strokeWidth="1.7"
        android:strokeLineJoin="round"
        android:pathData="M12,20.2C11.7,20.2 4.2,15.6 4.2,9.8C4.2,7.5 5.8,5.8 8,5.8C9.8,5.8 11,6.9 12,8.1C13,6.9 14.2,5.8 16,5.8C18.2,5.8 19.8,7.5 19.8,9.8C19.8,15.6 12.3,20.2 12,20.2Z" />
</vector>
```

---

### `res/drawable/ic_more.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/primary_green"
        android:pathData="M12,5.2A1.5,1.5 0,1 0,12 8.2A1.5,1.5 0,1 0,12 5.2ZM12,10.5A1.5,1.5 0,1 0,12 13.5A1.5,1.5 0,1 0,12 10.5ZM12,15.8A1.5,1.5 0,1 0,12 18.8A1.5,1.5 0,1 0,12 15.8Z" />
</vector>
```

---

### `res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/screen_background"
    tools:context=".MainActivity">

    <androidx.core.widget.NestedScrollView
        android:id="@+id/scrollView"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:fillViewport="true"
        android:clipToPadding="false"
        android:overScrollMode="never">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:id="@+id/pageContainer"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:minHeight="580dp"
            android:paddingBottom="10dp"
            android:background="@drawable/bg_page">

            <ImageButton
                android:id="@+id/btnCollapse"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:layout_marginStart="9dp"
                android:layout_marginTop="11dp"
                android:background="@drawable/bg_top_circle"
                android:contentDescription="收起"
                android:padding="8dp"
                android:src="@drawable/ic_chevron_down"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <TextView
                android:id="@+id/tvNowPlaying"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="15dp"
                android:text="Now Playing"
                android:textColor="@color/primary_green"
                android:textSize="14sp"
                android:textStyle="bold"
                app:layout_constraintBottom_toBottomOf="@id/btnCollapse"
                app:layout_constraintStart_toEndOf="@id/btnCollapse"
                app:layout_constraintTop_toTopOf="@id/btnCollapse" />

            <ImageButton
                android:id="@+id/btnDevice"
                android:layout_width="38dp"
                android:layout_height="34dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_secondary_button"
                android:contentDescription="播放设备"
                android:padding="8dp"
                android:src="@drawable/ic_music_note"
                app:layout_constraintEnd_toStartOf="@id/btnQueue"
                app:layout_constraintTop_toTopOf="@id/btnCollapse" />

            <ImageButton
                android:id="@+id/btnQueue"
                android:layout_width="38dp"
                android:layout_height="34dp"
                android:layout_marginEnd="19dp"
                android:background="@drawable/bg_secondary_button"
                android:contentDescription="播放队列"
                android:padding="8dp"
                android:src="@drawable/ic_equalizer"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/btnCollapse" />

            <com.example.musicui.AlbumArtView
                android:id="@+id/albumArt"
                android:layout_width="0dp"
                android:layout_height="248dp"
                android:layout_marginStart="16dp"
                android:layout_marginTop="16dp"
                android:layout_marginEnd="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/btnCollapse" />

            <TextView
                android:id="@+id/tvSongTitle"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginTop="23dp"
                android:layout_marginEnd="16dp"
                android:text="Husn"
                android:textColor="@color/text_dark"
                android:textSize="20sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/albumArt" />

            <TextView
                android:id="@+id/tvArtist"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginTop="2dp"
                android:text="Anuv Jain"
                android:textColor="@color/text_muted"
                android:textSize="14sp"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvSongTitle" />

            <ImageButton
                android:id="@+id/btnAddPlaylist"
                android:layout_width="37dp"
                android:layout_height="37dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_secondary_button"
                android:contentDescription="添加到歌单"
                android:padding="9dp"
                android:src="@drawable/ic_music_note"
                app:layout_constraintBottom_toBottomOf="@id/tvArtist"
                app:layout_constraintEnd_toStartOf="@id/btnMore"
                app:layout_constraintTop_toTopOf="@id/tvSongTitle" />

            <ImageButton
                android:id="@+id/btnMore"
                android:layout_width="37dp"
                android:layout_height="37dp"
                android:layout_marginEnd="19dp"
                android:background="@drawable/bg_secondary_button"
                android:contentDescription="更多"
                android:padding="7dp"
                android:src="@drawable/ic_more"
                app:layout_constraintBottom_toBottomOf="@id/tvArtist"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="@id/tvSongTitle" />

            <View
                android:id="@+id/progressTrack"
                android:layout_width="0dp"
                android:layout_height="3dp"
                android:layout_marginStart="16dp"
                android:layout_marginTop="20dp"
                android:layout_marginEnd="19dp"
                android:background="@drawable/progress_track"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvArtist" />

            <View
                android:id="@+id/progressDot"
                android:layout_width="12dp"
                android:layout_height="12dp"
                android:background="@drawable/progress_dot"
                app:layout_constraintBottom_toBottomOf="@id/progressTrack"
                app:layout_constraintStart_toStartOf="@id/progressTrack"
                app:layout_constraintTop_toTopOf="@id/progressTrack" />

            <TextView
                android:id="@+id/tvCurrentTime"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginTop="14dp"
                android:text="00:04"
                android:textColor="@color/primary_green"
                android:textSize="10sp"
                android:textStyle="bold"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/progressTrack" />

            <TextView
                android:id="@+id/tvQuality"
                android:layout_width="wrap_content"
                android:layout_height="22dp"
                android:layout_marginTop="8dp"
                android:background="@drawable/bg_quality_label"
                android:gravity="center"
                android:paddingStart="9dp"
                android:paddingEnd="9dp"
                android:text="HI-RES LOSSLESS"
                android:textColor="@color/text_muted"
                android:textSize="8sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/progressTrack" />

            <TextView
                android:id="@+id/tvDuration"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:layout_marginEnd="19dp"
                android:text="03:37"
                android:textColor="@color/primary_green"
                android:textSize="10sp"
                android:textStyle="bold"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toBottomOf="@id/progressTrack" />

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/playbackControls"
                android:layout_width="0dp"
                android:layout_height="58dp"
                android:layout_marginStart="25dp"
                android:layout_marginTop="25dp"
                android:layout_marginEnd="25dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/tvQuality">

                <android.widget.ImageButton
                    android:id="@+id/btnPrevious"
                    android:layout_width="74dp"
                    android:layout_height="58dp"
                    android:background="@drawable/bg_primary_control"
                    android:contentDescription="上一首"
                    android:padding="24dp"
                    android:src="@drawable/ic_previous"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <ImageButton
                    android:id="@+id/btnPlayPause"
                    android:layout_width="74dp"
                    android:layout_height="58dp"
                    android:background="@drawable/bg_play_button"
                    android:contentDescription="播放暂停"
                    android:padding="20dp"
                    android:src="@drawable/ic_pause"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

                <ImageButton
                    android:id="@+id/btnNext"
                    android:layout_width="74dp"
                    android:layout_height="58dp"
                    android:background="@drawable/bg_primary_control"
                    android:contentDescription="下一首"
                    android:padding="24dp"
                    android:src="@drawable/ic_next"
                    app:layout_constraintBottom_toBottomOf="parent"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintTop_toTopOf="parent" />

            </androidx.constraintlayout.widget.ConstraintLayout>

            <androidx.constraintlayout.widget.ConstraintLayout
                android:id="@+id/bottomActions"
                android:layout_width="0dp"
                android:layout_height="48dp"
                android:layout_marginStart="36dp"
                android:layout_marginTop="17dp"
                android:layout_marginEnd="36dp"
                android:background="@drawable/bg_bottom_action"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/playbackControls">

                <ImageButton
                    android:id="@+id/btnShuffle"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:background="@android:color/transparent"
                    android:contentDescription="随机播放"
                    android:padding="13dp"
                    android:src="@drawable/ic_shuffle"
                    app:layout_constraintEnd_toStartOf="@id/btnRepeat"
                    app:layout_constraintStart_toStartOf="parent"
                    app:layout_constraintWidth_percent="0.3333" />

                <ImageButton
                    android:id="@+id/btnRepeat"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:background="@android:color/transparent"
                    android:contentDescription="循环播放"
                    android:padding="13dp"
                    android:src="@drawable/ic_repeat"
                    app:layout_constraintEnd_toStartOf="@id/btnFavorite"
                    app:layout_constraintStart_toEndOf="@id/btnShuffle"
                    app:layout_constraintWidth_percent="0.3333" />

                <ImageButton
                    android:id="@+id/btnFavorite"
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:background="@android:color/transparent"
                    android:contentDescription="收藏"
                    android:padding="12dp"
                    android:src="@drawable/ic_heart"
                    app:layout_constraintEnd_toEndOf="parent"
                    app:layout_constraintStart_toEndOf="@id/btnRepeat"
                    app:layout_constraintWidth_percent="0.3333" />

            </androidx.constraintlayout.widget.ConstraintLayout>

        </androidx.constraintlayout.widget.ConstraintLayout>

    </androidx.core.widget.NestedScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### `res/drawable/progress_track.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/track_background" />
    <corners android:radius="2dp" />
</shape>
```

---

### `res/drawable/progress_dot.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/track_progress" />
    <corners android:radius="8dp" />
</shape>
```

---

### `res/drawable/ic_pause.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">

    <path
        android:fillColor="@color/primary_green"
        android:pathData="M6.5,5.2H10V18.8H6.5ZM14,5.2H17.5V18.8H14Z" />
</vector>
```

---

### `MainActivity.kt`

```kotlin
package com.example.musicui

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.musicui.databinding.ActivityMainBinding
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isPlaying = true
    private var isFavorite = false
    private var isShuffle = false
    private var isRepeat = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = ContextCompat.getColor(this, R.color.screen_background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.screen_background)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickEvents()
    }

    private fun setupClickEvents() {
        binding.btnCollapse.setOnClickListener {
            binding.scrollView.smoothScrollTo(0, 0)
        }

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            binding.btnPlayPause.setImageResource(
                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            )
        }

        binding.btnPrevious.setOnClickListener {
            Toast.makeText(this, "上一首", Toast.LENGTH_SHORT).show()
        }

        binding.btnNext.setOnClickListener {
            Toast.makeText(this, "下一首", Toast.LENGTH_SHORT).show()
        }

        binding.btnShuffle.setOnClickListener {
            isShuffle = !isShuffle
            binding.btnShuffle.alpha = if (isShuffle) 1f else 0.55f
        }

        binding.btnRepeat.setOnClickListener {
            isRepeat = !isRepeat
            binding.btnRepeat.alpha = if (isRepeat) 1f else 0.55f
        }

        binding.btnFavorite.setOnClickListener {
            isFavorite = !isFavorite
            binding.btnFavorite.alpha = if (isFavorite) 1f else 0.6f
        }

        binding.btnDevice.setOnClickListener {
            Toast.makeText(this, "当前设备：手机扬声器", Toast.LENGTH_SHORT).show()
        }

        binding.btnQueue.setOnClickListener {
            Toast.makeText(this, "播放队列为空", Toast.LENGTH_SHORT).show()
        }

        binding.btnAddPlaylist.setOnClickListener {
            Toast.makeText(this, "已添加到歌单", Toast.LENGTH_SHORT).show()
        }

        binding.btnMore.setOnClickListener {
            Toast.makeText(this, "更多操作", Toast.LENGTH_SHORT).show()
        }
    }
}

class AlbumArtView(context: android.content.Context) : View(context) {

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val treePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val branchPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dressPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val albumRadius = 13f

    init {
        backgroundPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            500f,
            Color.rgb(91, 141, 126),
            Color.rgb(35, 76, 71),
            Shader.TileMode.CLAMP
        )

        treePaint.color = Color.rgb(31, 70, 63)
        branchPaint.color = Color.rgb(17, 48, 44)
        bodyPaint.color = Color.rgb(216, 181, 172)
        dressPaint.color = Color.rgb(218, 75, 123)

        textPaint.color = Color.argb(205, 230, 240, 231)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.create("serif", Typeface.NORMAL)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        canvas.save()
        val clipPath = Path()
        clipPath.addRoundRect(
            0f,
            0f,
            w,
            h,
            albumRadius,
            albumRadius,
            Path.Direction.CW
        )
        canvas.clipPath(clipPath)

        canvas.drawRect(0f, 0f, w, h, backgroundPaint)

        drawBackgroundLandscape(canvas, w, h)
        drawLeftTree(canvas, w, h)
        drawRightTree(canvas, w, h)
        drawPerson(canvas, w, h)
        drawAlbumTexts(canvas, w, h)

        canvas.restore()
    }

    private fun drawBackgroundLandscape(canvas: Canvas, w: Float, h: Float) {
        val horizonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(72, 111, 101)
        }

        canvas.drawRect(0f, h * 0.64f, w, h, horizonPaint)

        val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(130, 16, 49, 46)
        }

        canvas.drawRect(0f, h * 0.76f, w, h, waterPaint)

        val reflectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(80, 150, 190, 177)
        }

        canvas.drawRect(w * 0.14f, h * 0.75f, w * 0.18f, h, reflectionPaint)
        canvas.drawRect(w * 0.78f, h * 0.70f, w * 0.82f, h, reflectionPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(130, 174, 204, 190)
            strokeWidth = 2f
        }

        canvas.drawLine(0f, h * 0.64f, w, h * 0.64f, linePaint)
        canvas.drawLine(0f, h * 0.70f, w, h * 0.68f, linePaint)
    }

    private fun drawLeftTree(canvas: Canvas, w: Float, h: Float) {
        val trunkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(25, 62, 58)
            strokeWidth = 12f
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }

        canvas.drawLine(w * 0.05f, h * 0.60f, w * 0.10f, h * 0.25f, trunkPaint)
        canvas.drawLine(w * 0.10f, h * 0.31f, w * 0.20f, h * 0.39f, trunkPaint)

        val leafPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(51, 99, 88)
        }

        canvas.drawCircle(w * 0.05f, h * 0.25f, 24f, leafPaint)
        canvas.drawCircle(w * 0.12f, h * 0.23f, 28