package com.example.nowplaying

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nowplaying.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private data class Track(
        val title: String,
        val artist: String,
        val coverTitle: String,
        val coverArtist: String,
        val durationSeconds: Int,
        val qualityLabel: String,
        var isFavorite: Boolean = false
    )

    private val trackList = listOf(
        Track(
            title = "Husn",
            artist = "Anuv Jain",
            coverTitle = "HUSN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 217,
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = false
        ),
        Track(
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            coverTitle = "ALAG AASMAAN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 212,
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = true
        ),
        Track(
            title = "Baarishein",
            artist = "Anuv Jain",
            coverTitle = "BAARISHEIN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 207,
            qualityLabel = "LOSSLESS",
            isFavorite = false
        )
    )

    private var currentTrackIndex = 0
    private var currentPositionSeconds = 4
    private var isPlaying = true
    private var isShuffleEnabled = false
    private var isRepeatEnabled = false
    private var isUserSeeking = false

    private val handler = Handler(Looper.getMainLooper())
    private val progressRunnable = object : Runnable {
        override fun run() {
            if (isPlaying && !isUserSeeking) {
                val maxDuration = trackList[currentTrackIndex].durationSeconds
                if (currentPositionSeconds < maxDuration) {
                    currentPositionSeconds++
                    binding.seekBarProgress.progress = currentPositionSeconds
                    binding.tvCurrentTime.text = formatTime(currentPositionSeconds)
                } else {
                    if (isRepeatEnabled) {
                        currentPositionSeconds = 0
                        binding.seekBarProgress.progress = 0
                        binding.tvCurrentTime.text = formatTime(0)
                    } else {
                        switchTrack(next = true)
                    }
                }
            }
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bindTrack(trackList[currentTrackIndex], initialProgress = 4)
        setupClickListeners()
        setupSeekBar()
        handler.postDelayed(progressRunnable, 1000L)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(progressRunnable)
    }

    private fun bindTrack(track: Track, initialProgress: Int = 0) {
        currentPositionSeconds = initialProgress
        binding.tvSongTitle.text = track.title
        binding.tvArtistName.text = track.artist
        binding.tvCoverTitle.text = track.coverTitle
        binding.tvCoverArtist.text = track.coverArtist
        binding.tvLosslessBadge.text = track.qualityLabel

        binding.seekBarProgress.max = track.durationSeconds
        binding.seekBarProgress.progress = initialProgress
        binding.tvCurrentTime.text = formatTime(initialProgress)
        binding.tvTotalTime.text = formatTime(track.durationSeconds)

        updateFavoriteIcon(track.isFavorite)
        updatePlayPauseIcon()
    }

    private fun setupClickListeners() {
        binding.btnCollapse.setOnClickListener {
            showToast("Collapse player")
        }

        binding.btnDevices.setOnClickListener {
            showToast("Select audio output device")
        }

        binding.btnQueue.setOnClickListener {
            showToast("Open playback queue")
        }

        binding.btnLyrics.setOnClickListener {
            showToast("Show lyrics for ${trackList[currentTrackIndex].title}")
        }

        binding.btnMore.setOnClickListener {
            showToast("More options")
        }

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayPauseIcon()
        }

        binding.btnPrevious.setOnClickListener {
            switchTrack(next = false)
        }

        binding.btnNext.setOnClickListener {
            switchTrack(next = true)
        }

        binding.btnShuffle.setOnClickListener {
            isShuffleEnabled = !isShuffleEnabled
            binding.btnShuffle.alpha = if (isShuffleEnabled) 1.0f else 0.72f
            showToast(if (isShuffleEnabled) "Shuffle ON" else "Shuffle OFF")
        }

        binding.btnRepeat.setOnClickListener {
            isRepeatEnabled = !isRepeatEnabled
            binding.btnRepeat.alpha = if (isRepeatEnabled) 1.0f else 0.72f
            showToast(if (isRepeatEnabled) "Repeat ON" else "Repeat OFF")
        }

        binding.btnFavorite.setOnClickListener {
            val track = trackList[currentTrackIndex]
            track.isFavorite = !track.isFavorite
            updateFavoriteIcon(track.isFavorite)
        }
    }

    private fun setupSeekBar() {
        binding.seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentPositionSeconds = progress
                    binding.tvCurrentTime.text = formatTime(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = false
            }
        })
    }

    private fun switchTrack(next: Boolean) {
        currentTrackIndex = if (next) {
            if (isShuffleEnabled) {
                (trackList.indices - currentTrackIndex).random()
            } else {
                (currentTrackIndex + 1) % trackList.size
            }
        } else {
            if (currentTrackIndex - 1 < 0) trackList.size - 1 else currentTrackIndex - 1
        }
        isPlaying = true
        bindTrack(trackList[currentTrackIndex], initialProgress = 0)
    }

    private fun updatePlayPauseIcon() {
        val iconRes = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow
        binding.btnPlayPause.setImageResource(iconRes)
    }

    private fun updateFavoriteIcon(isFavorite: Boolean) {
        val iconRes = if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
        binding.btnFavorite.setImageResource(iconRes)
    }

    private fun formatTime(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
