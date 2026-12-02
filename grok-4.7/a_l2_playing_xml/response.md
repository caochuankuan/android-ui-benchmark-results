**res/values/colors.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="background_color">#1A3A3A</color>
    <color name="text_primary">#FFFFFF</color>
    <color name="text_secondary">#B0B0B0</color>
    <color name="accent_color">#00CC99</color>
    <color name="progress_color">#00CC99</color>
    <color name="button_background">#00CC99</color>
    <color name="bottom_button_background">#FFFFFF</color>
</resources>
```

**res/drawable/button_shape.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/button_background" />
    <corners android:radius="50dp" />
</shape>
```

**res/drawable/bottom_button_shape.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/bottom_button_background" />
    <corners android:radius="20dp" />
</shape>
```

**res/drawable/album_art_placeholder.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#2A4A4A" />
    <corners android:radius="0dp" />
</shape>
```

**res/layout/activity_main.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/background_color"
    android:fillViewport="true">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content">

        <!-- Toolbar -->
        <androidx.appcompat.widget.Toolbar
            android:id="@+id/toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            android:background="@color/background_color"
            android:elevation="0dp"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:title="Now Playing"
            app:titleTextColor="@color/text_primary"
            app:navigationIcon="?attr/homeAsUpIndicator"
            app:subtitle="Anuv Jain" />

        <!-- Album Art -->
        <ImageView
            android:id="@+id/album_art"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:src="@drawable/album_art_placeholder"
            android:scaleType="fitCenter"
            app:layout_constraintTop_toBottomOf="@id/toolbar"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintBottom_toTopOf="@id/song_info"
            app:layout_constraintVertical_bias="0.05" />

        <!-- Song Info -->
        <LinearLayout
            android:id="@+id/song_info"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            app:layout_constraintTop_toBottomOf="@id/album_art"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintBottom_toTopOf="@id/progress_bar"
            app:layout_constraintVertical_bias="0.1">

            <TextView
                android:id="@+id/song_title"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Husn"
                android:textColor="@color/text_primary"
                android:textSize="28sp"
                android:textStyle="bold"
                android:gravity="center" />

            <TextView
                android:id="@+id/artist"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Anuv Jain"
                android:textColor="@color/text_secondary"
                android:textSize="18sp"
                android:gravity="center" />
        </LinearLayout>

        <!-- Progress Bar -->
        <LinearLayout
            android:id="@+id/progress_bar"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            app:layout_constraintTop_toBottomOf="@id/song_info"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintBottom_toTopOf="@id/controls"
            app:layout_constraintVertical_bias="0.2">

            <SeekBar
                android:id="@+id/progress_seek"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:progressTint="@color/accent_color"
                android:thumbTint="@color/accent_color" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/current_time"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:text="00:04"
                    android:textColor="@color/text_secondary"
                    android:textSize="14sp"
                    android:layout_weight="1"
                    android:gravity="center" />

                <TextView
                    android:id="@+id/total_time"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:text="03:37"
                    android:textColor="@color/text_secondary"
                    android:textSize="14sp"
                    android:layout_weight="1"
                    android:gravity="center" />
            </LinearLayout>

            <TextView
                android:id="@+id/quality"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="HI-RES LOSSLESS"
                android:textColor="@color/accent_color"
                android:textSize="12sp"
                android:gravity="center" />
        </LinearLayout>

        <!-- Playback Controls -->
        <LinearLayout
            android:id="@+id/controls"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            app:layout_constraintTop_toBottomOf="@id/progress_bar"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintHorizontal_bias="0.5"
            android:layout_marginTop="20dp">

            <Button
                android:id="@+id/btn_previous"
                android:layout_width="0dp"
                android:layout_height="60dp"
                android:background="@drawable/button_shape"
                android:text="⏮"
                android:textColor="@color/text_primary"
                android:textSize="24sp"
                android:layout_weight="1" />

            <Button
                android:id="@+id/btn_play_pause"
                android:layout_width="0dp"
                android:layout_height="60dp"
                android:background="@drawable/button_shape"
                android:text="⏸"
                android:textColor="@color/text_primary"
                android:textSize="24sp"
                android:layout_weight="1" />

            <Button
                android:id="@+id/btn_next"
                android:layout_width="0dp"
                android:layout_height="60dp"
                android:background="@drawable/button_shape"
                android:text="⏭"
                android:textColor="@color/text_primary"
                android:textSize="24sp"
                android:layout_weight="1" />
        </LinearLayout>

        <!-- Bottom Buttons -->
        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            app:layout_constraintTop_toBottomOf="@id/controls"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            android:layout_marginTop="30dp">

            <Button
                android:id="@+id/btn_share"
                android:layout_width="0dp"
                android:layout_height="60dp"
                android:background="@drawable/bottom_button_shape"
                android:text="⤴"
                android:textColor="@color/text_primary"
                android:textSize="20sp"
                android:layout_weight="1" />

            <Button
                android:id="@+id/btn_repeat"
                android:layout_width="0dp"
                android:layout_height="60dp"
                android:background="@drawable/bottom_button_shape"
                android:text="🔁"
                android:textColor="@color/text_primary"
                android:textSize="20sp"
                android:layout_weight="1" />

            <Button
                android:id="@+id/btn_like"
                android:layout_width="0dp"
                android:layout_height="60dp"
                android:background="@drawable/bottom_button_shape"
                android:text="♡"
                android:textColor="@color/text_primary"
                android:textSize="20sp"
                android:layout_weight="1" />
        </LinearLayout>

    </androidx.constraintlayout.widget.ConstraintLayout>
</ScrollView>
```

**app/src/main/java/com/example/musicplayer/MainActivity.kt**
```kotlin
package com.example.musicplayer

import android.os.Bundle
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import com.example.musicplayer.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Mock data
        val mockSong = Song(
            title = "Husn",
            artist = "Anuv Jain",
            albumArtUrl = "https://example.com/album-art.jpg",
            currentTime = 4,
            totalTime = 217
        )

        setupToolbar()
        setupAlbumArt(mockSong.albumArtUrl)
        setupProgressBar(mockSong)
        setupControls()
        setupBottomButtons()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Now Playing"
        supportActionBar?.subtitle = "Anuv Jain"
    }

    private fun setupAlbumArt(url: String) {
        // In production use Glide/Coil
        binding.albumArt.setImageResource(R.drawable.album_art_placeholder)
    }

    private fun setupProgressBar(song: Song) {
        binding.currentTime.text = String.format("%02d:%02d", song.currentTime / 60, song.currentTime % 60)
        binding.totalTime.text = String.format("%02d:%02d", song.totalTime / 60, song.totalTime % 60)

        binding.progressSeek.max = song.totalTime
        binding.progressSeek.progress = song.currentTime

        binding.progressSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    binding.currentTime.text = String.format("%02d:%02d", progress / 60, progress % 60)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupControls() {
        binding.btnPrevious.setOnClickListener {
            // Previous
        }

        binding.btnPlayPause.setOnClickListener {
            val isPlaying = binding.btnPlayPause.text == "⏸"
            binding.btnPlayPause.text = if (isPlaying) "▶" else "⏸"
            // Toggle playback logic here
        }

        binding.btnNext.setOnClickListener {
            // Next
        }
    }

    private fun setupBottomButtons() {
        binding.btnShare.setOnClickListener {
            // Share
        }

        binding.btnRepeat.setOnClickListener {
            // Toggle repeat
        }

        binding.btnLike.setOnClickListener {
            // Toggle like
        }
    }

    data class Song(
        val title: String,
        val artist: String,
        val albumArtUrl: String,
        val currentTime: Int,
        val totalTime: Int
    )
}
```