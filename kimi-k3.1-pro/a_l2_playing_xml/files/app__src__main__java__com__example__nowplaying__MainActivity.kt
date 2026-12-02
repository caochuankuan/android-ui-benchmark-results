package com.example.nowplaying

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nowplaying.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private val mockQueue = listOf(
        Track(
            title = "Husn",
            artist = "Anuv Jain",
            albumTitle = "HUSN",
            durationSeconds = 217,
            initialElapsedSeconds = 4
        ),
        Track(
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            albumTitle = "ALAG AASMAAN",
            durationSeconds = 225,
            initialElapsedSeconds = 0
        ),
        Track(
            title = "Baarishein",
            artist = "Anuv Jain",
            albumTitle = "BAARISHEIN",
            durationSeconds = 201,
            initialElapsedSeconds = 0
        ),
        Track(
            title = "Gul",
            artist = "Anuv Jain",
            albumTitle = "GUL",
            durationSeconds = 190,
            initialElapsedSeconds = 0
        )
    )

    private var trackIndex = 0
    private var elapsedSeconds = mockQueue.first().initialElapsedSeconds
    private var isPlaying = true
    private var shuffleEnabled = false
    private var repeatEnabled = false
    private var favoriteEnabled = false

    private val progressTicker = object : Runnable {
        override fun run() {
            if (!isPlaying) return

            val duration = mockQueue[trackIndex].durationSeconds
            if (elapsedSeconds < duration) {
                elapsedSeconds += 1
                updateProgressViews()
                handler.postDelayed(this, PROGRESS_INTERVAL_MS)
            } else if (repeatEnabled) {
                elapsedSeconds = 0
                updateProgressViews()
                handler.postDelayed(this, PROGRESS_INTERVAL_MS)
            } else {
                changeTrack(1)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        renderTrack()
        setupListeners()
        restartProgressTicker()
    }

    private fun setupListeners() = with(binding) {
        btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            btnPlayPause.setImageResource(
                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            )
            btnPlayPause.contentDescription = if (isPlaying) "Pause" else "Play"
            restartProgressTicker()
        }

        btnPrevious.setOnClickListener {
            changeTrack(-1)
        }

        btnNext.setOnClickListener {
            changeTrack(1)
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar,
                progress: Int,
                fromUser: Boolean
            ) {
                if (fromUser) {
                    elapsedSeconds = progress
                    updateProgressViews()
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
                handler.removeCallbacks(progressTicker)
            }

            override fun onStopTrackingTouch(seekBar: SeekBar) {
                restartProgressTicker()
            }
        })

        btnShuffle.setOnClickListener {
            shuffleEnabled = !shuffleEnabled
            updateToggleButton(btnShuffle, shuffleEnabled)
            showToast(if (shuffleEnabled) "Shuffle on" else "Shuffle off")
        }

        btnRepeat.setOnClickListener {
            repeatEnabled = !repeatEnabled
            updateToggleButton(btnRepeat, repeatEnabled)
            showToast(if (repeatEnabled) "Repeat on" else "Repeat off")
        }

        btnFavorite.setOnClickListener {
            favoriteEnabled = !favoriteEnabled
            updateToggleButton(btnFavorite, favoriteEnabled)
            showToast(
                if (favoriteEnabled) "Added to favorites" else "Removed from favorites"
            )
        }

        btnCollapse.setOnClickListener {
            showToast("Close player")
        }

        btnPip.setOnClickListener {
            showToast("Mini player")
        }

        btnQueue.setOnClickListener {
            showToast("Playing queue: ${mockQueue.size} tracks")
        }

        btnLyrics.setOnClickListener {
            showToast("Lyrics")
        }

        btnMore.setOnClickListener {
            showToast("More options")
        }
    }

    private fun changeTrack(offset: Int) {
        trackIndex = if (shuffleEnabled && offset > 0 && mockQueue.size > 1) {
            var candidate = trackIndex
            while (candidate == trackIndex) {
                candidate = mockQueue.indices.random()
            }
            candidate
        } else {
            (trackIndex + offset + mockQueue.size) % mockQueue.size
        }

        elapsedSeconds = mockQueue[trackIndex].initialElapsedSeconds
        renderTrack()
        restartProgressTicker()
    }

    private fun renderTrack() = with(binding) {
        val track = mockQueue[trackIndex]

        txtSongTitle.text = track.title
        txtArtist.text = track.artist
        txtAlbumTitle.text = track.albumTitle
        txtAlbumArtist.text = track.artist.uppercase(Locale.ROOT)
        imgAlbumArt.contentDescription = "${track.title} album artwork"

        seekBar.max = track.durationSeconds
        seekBar.progress = elapsedSeconds.coerceIn(0, track.durationSeconds)

        btnPlayPause.setImageResource(
            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )
        btnPlayPause.contentDescription = if (isPlaying) "Pause" else "Play"

        updateProgressViews()
    }

    private fun updateProgressViews() = with(binding) {
        val track = mockQueue[trackIndex]
        seekBar.progress = elapsedSeconds.coerceIn(0, track.durationSeconds)
        txtElapsed.text = formatTime(elapsedSeconds)
        txtDuration.text = formatTime(track.durationSeconds)
    }

    private fun restartProgressTicker() {
        handler.removeCallbacks(progressTicker)
        if (isPlaying) {
            handler.postDelayed(progressTicker, PROGRESS_INTERVAL_MS)
        }
    }

    private fun updateToggleButton(view: ImageView, enabled: Boolean) {
        view.isActivated = enabled
        view.alpha = if (enabled) 0.58f else 1f
    }

    private fun formatTime(totalSeconds: Int): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0)
        return String.format(
            Locale.ROOT,
            "%02d:%02d",
            safeSeconds / 60,
            safeSeconds % 60
        )
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        handler.removeCallbacks(progressTicker)
        super.onDestroy()
    }

    private data class Track(
        val title: String,
        val artist: String,
        val albumTitle: String,
        val durationSeconds: Int,
        val initialElapsedSeconds: Int
    )

    private companion object {
        const val PROGRESS_INTERVAL_MS = 1_000L
    }
}
