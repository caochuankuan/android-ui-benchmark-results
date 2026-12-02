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
