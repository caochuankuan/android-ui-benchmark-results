package com.example.nowplaying

import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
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

    private val playlist = listOf(
        Track(
            title = "Husn",
            artist = "Anuv Jain",
            coverTitle = "HUSN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 217, // 03:37
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = false
        ),
        Track(
            title = "Baarishein",
            artist = "Anuv Jain",
            coverTitle = "BAARISHEIN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 207, // 03:27
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = true
        ),
        Track(
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            coverTitle = "ALAG AASMAAN",
            coverArtist = "ANUV JAIN",
            durationSeconds = 212, // 03:32
            qualityLabel = "24-BIT / 96KHZ",
            isFavorite = false
        )
    )

    private var currentTrackIndex = 0
    private var currentPositionSeconds = 4 // 与设计图 00:04 一致
    private var isPlaying = true
    private var isShuffleEnabled = false
    private var isRepeatEnabled = false
    private var isUserSeeking = false

    private val playbackHandler = Handler(Looper.getMainLooper())
    private val progressTicker = object : Runnable {
        override fun run() {
            if (isPlaying && !isUserSeeking) {
                val track = playlist[currentTrackIndex]
                if (currentPositionSeconds < track.durationSeconds) {
                    currentPositionSeconds++
                    updateProgressUi(currentPositionSeconds)
                } else {
                    if (isRepeatEnabled) {
                        currentPositionSeconds = 0
                        updateProgressUi(0)
                    } else {
                        skipToNextTrack()
                    }
                }
            }
            playbackHandler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSystemBars()
        bindTrack(playlist[currentTrackIndex], initialPosition = 4)
        setupClickListeners()
        setupSeekBar()
        updatePlayPauseUi()
        updateDockStates()
    }

    override fun onStart() {
        super.onStart()
        playbackHandler.removeCallbacks(progressTicker)
        playbackHandler.postDelayed(progressTicker, 1000L)
    }

    override fun onStop() {
        super.onStop()
        playbackHandler.removeCallbacks(progressTicker)
    }

    private fun setupSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val bgColor = ContextCompat.getColor(this, R.color.bg_screen)
        window.statusBarColor = bgColor
        window.navigationBarColor = bgColor

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        val baseTopPadding = binding.contentContainer.paddingTop
        val baseBottomPadding = binding.contentContainer.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.contentContainer) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                top = baseTopPadding + systemBars.top,
                bottom = baseBottomPadding + systemBars.bottom
            )
            insets
        }
    }

    private fun bindTrack(track: Track, initialPosition: Int = 0) {
        currentPositionSeconds = initialPosition.coerceIn(0, track.durationSeconds)

        binding.tvTrackTitle.text = track.title
        binding.tvArtistName.text = track.artist
        binding.tvCoverTopTitle.text = track.coverTitle
        binding.tvCoverBottomArtist.text = track.coverArtist
        binding.tvAudioQualityBadge.text = track.qualityLabel
        binding.tvTotalTime.text = formatTime(track.durationSeconds)

        binding.seekBarProgress.max = track.durationSeconds
        updateProgressUi(currentPositionSeconds)
        updateFavoriteUi(track.isFavorite)
    }

    private fun setupClickListeners() {
        binding.btnCollapse.setOnClickListener {
            showToast("收起正在播放页面")
        }

        binding.btnOutputDevice.setOnClickListener {
            showToast("当前输出设备：手机扬声器")
        }

        binding.btnQueue.setOnClickListener {
            showToast("播放队列：共 ${playlist.size} 首歌曲")
        }

        binding.btnLyrics.setOnClickListener {
            val track = playlist[currentTrackIndex]
            showToast("正在加载《${track.title}》歌词")
        }

        binding.btnMore.setOnClickListener {
            showToast("更多操作")
        }

        binding.btnPrevious.setOnClickListener {
            if (currentPositionSeconds > 5) {
                currentPositionSeconds = 0
                updateProgressUi(0)
            } else {
                currentTrackIndex = if (currentTrackIndex > 0) {
                    currentTrackIndex - 1
                } else {
                    playlist.lastIndex
                }
                bindTrack(playlist[currentTrackIndex], initialPosition = 0)
            }
        }

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayPauseUi()
        }

        binding.btnNext.setOnClickListener {
            skipToNextTrack()
        }

        binding.btnShuffle.setOnClickListener {
            isShuffleEnabled = !isShuffleEnabled
            updateDockStates()
            showToast(if (isShuffleEnabled) "已开启随机播放" else "已关闭随机播放")
        }

        binding.btnRepeat.setOnClickListener {
            isRepeatEnabled = !isRepeatEnabled
            updateDockStates()
            showToast(if (isRepeatEnabled) "已开启单曲循环" else "已关闭循环播放")
        }

        binding.btnFavorite.setOnClickListener {
            val track = playlist[currentTrackIndex]
            track.isFavorite = !track.isFavorite
            updateFavoriteUi(track.isFavorite)
            showToast(if (track.isFavorite) "已添加到我喜欢的音乐" else "已取消收藏")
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

    private fun skipToNextTrack() {
        currentTrackIndex = if (isShuffleEnabled && playlist.size > 1) {
            val candidates = playlist.indices.filter { it != currentTrackIndex }
            candidates.random()
        } else {
            (currentTrackIndex + 1) % playlist.size
        }
        bindTrack(playlist[currentTrackIndex], initialPosition = 0)
    }

    private fun updateProgressUi(positionSeconds: Int) {
        binding.seekBarProgress.progress = positionSeconds
        binding.tvCurrentTime.text = formatTime(positionSeconds)
    }

    private fun updatePlayPauseUi() {
        val iconRes = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow
        binding.btnPlayPause.setImageResource(iconRes)
    }

    private fun updateDockStates() {
        binding.btnShuffle.isSelected = isShuffleEnabled
        binding.btnRepeat.isSelected = isRepeatEnabled

        val defaultTint = ContextCompat.getColor(this, R.color.icon_dock_default)
        val activeTint = ContextCompat.getColor(this, R.color.icon_dock_active)

        binding.btnShuffle.imageTintList =
            ColorStateList.valueOf(if (isShuffleEnabled) activeTint else defaultTint)
        binding.btnRepeat.imageTintList =
            ColorStateList.valueOf(if (isRepeatEnabled) activeTint else defaultTint)
    }

    private fun updateFavoriteUi(isFavorite: Boolean) {
        binding.btnFavorite.isSelected = isFavorite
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
