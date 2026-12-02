package com.example.husnplayer

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.husnplayer.databinding.ActivityMainBinding
import java.util.Locale
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private data class Track(
        val id: String,
        val title: String,
        val artist: String,
        val durationSeconds: Int,
        val coverResource: Int
    )

    private enum class RepeatMode {
        OFF,
        ALL,
        ONE
    }

    private val tracks = listOf(
        Track(
            id = "husn",
            title = "Husn",
            artist = "Anuv Jain",
            durationSeconds = 217,
            coverResource = R.drawable.album_cover
        ),
        Track(
            id = "baarishein_demo",
            title = "Baarishein",
            artist = "Anuv Jain",
            durationSeconds = 207,
            coverResource = R.drawable.album_cover
        ),
        Track(
            id = "alag_aasmaan_demo",
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            durationSeconds = 212,
            coverResource = R.drawable.album_cover
        )
    )

    private val handler = Handler(Looper.getMainLooper())
    private val favorites = mutableSetOf<String>()

    private var currentTrackIndex = 0
    private var positionMs = 4_000L
    private var isPlaying = true
    private var shuffleEnabled = false
    private var repeatMode = RepeatMode.OFF
    private var isTracking = false
    private var lastTickTime = 0L

    private val currentTrack: Track
        get() = tracks[currentTrackIndex]

    private val ticker = object : Runnable {
        override fun run() {
            val now = SystemClock.elapsedRealtime()
            val elapsed = (now - lastTickTime).coerceAtLeast(0L)
            lastTickTime = now

            if (isPlaying && !isTracking) {
                val durationMs = currentTrack.durationSeconds * 1_000L
                positionMs = (positionMs + elapsed).coerceAtMost(durationMs)

                if (positionMs >= durationMs) {
                    handleTrackCompletion()
                } else {
                    renderProgress()
                }
            }

            handler.postDelayed(this, 200L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureSystemBars()
        restoreState(savedInstanceState)
        bindActions()
        renderTrack()
    }

    override fun onStart() {
        super.onStart()
        lastTickTime = SystemClock.elapsedRealtime()
        handler.removeCallbacks(ticker)
        handler.postDelayed(ticker, 200L)
    }

    override fun onStop() {
        handler.removeCallbacks(ticker)
        super.onStop()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus && ::binding.isInitialized) {
            configureSystemBars()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_TRACK_INDEX, currentTrackIndex)
        outState.putLong(KEY_POSITION, positionMs)
        outState.putBoolean(KEY_PLAYING, isPlaying)
        outState.putBoolean(KEY_SHUFFLE, shuffleEnabled)
        outState.putString(KEY_REPEAT, repeatMode.name)
        outState.putStringArrayList(KEY_FAVORITES, ArrayList(favorites))
        super.onSaveInstanceState(outState)
    }

    private fun configureSystemBars() {
        WindowInsetsControllerCompat(window, binding.root).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun restoreState(state: Bundle?) {
        if (state == null) return

        currentTrackIndex = state.getInt(KEY_TRACK_INDEX, 0)
            .coerceIn(tracks.indices)

        positionMs = state.getLong(KEY_POSITION, 4_000L)
            .coerceIn(0L, currentTrack.durationSeconds * 1_000L)

        isPlaying = state.getBoolean(KEY_PLAYING, true)
        shuffleEnabled = state.getBoolean(KEY_SHUFFLE, false)

        repeatMode = RepeatMode.entries.firstOrNull {
            it.name == state.getString(KEY_REPEAT)
        } ?: RepeatMode.OFF

        favorites.clear()
        favorites.addAll(state.getStringArrayList(KEY_FAVORITES).orEmpty())
    }

    private fun bindActions() {
        binding.collapseButton.setOnClickListener {
            finish()
        }

        binding.playPauseButton.setOnClickListener {
            if (!isPlaying &&
                positionMs >= currentTrack.durationSeconds * 1_000L
            ) {
                positionMs = 0L
            }

            isPlaying = !isPlaying
            lastTickTime = SystemClock.elapsedRealtime()
            renderPlaybackState()
            renderProgress()
        }

        binding.previousButton.setOnClickListener {
            if (positionMs > 3_000L) {
                positionMs = 0L
                lastTickTime = SystemClock.elapsedRealtime()
                renderProgress()
            } else {
                val previousIndex =
                    (currentTrackIndex - 1 + tracks.size) % tracks.size
                selectTrack(previousIndex)
            }
        }

        binding.nextButton.setOnClickListener {
            selectTrack(nextTrackIndex())
        }

        binding.shuffleButton.setOnClickListener {
            shuffleEnabled = !shuffleEnabled
            renderModeButtons()

            showMessage(
                if (shuffleEnabled) {
                    "随机播放已开启"
                } else {
                    "随机播放已关闭"
                }
            )
        }

        binding.repeatButton.setOnClickListener {
            repeatMode = when (repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }

            renderModeButtons()
            showMessage(repeatDescription())
        }

        binding.favoriteButton.setOnClickListener {
            toggleFavorite()
        }

        binding.outputButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("音频输出")
                .setMessage("当前为 UI 演示模式，未连接音频播放引擎。")
                .setPositiveButton("知道了", null)
                .show()
        }

        binding.queueButton.setOnClickListener {
            showQueue()
        }

        binding.lyricsButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("${currentTrack.title} · 歌词")
                .setMessage("当前 Mock 数据未包含歌词资源。")
                .setPositiveButton("关闭", null)
                .show()
        }

        binding.moreButton.setOnClickListener {
            showMoreMenu()
        }

        binding.progressSeekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        positionMs = progress * 1_000L
                        binding.currentTime.text = formatTime(progress)
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {
                    isTracking = true
                }

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    isTracking = false
                    lastTickTime = SystemClock.elapsedRealtime()

                    if (isPlaying &&
                        positionMs >= currentTrack.durationSeconds * 1_000L
                    ) {
                        handleTrackCompletion()
                    } else {
                        renderProgress()
                    }
                }
            }
        )
    }

    private fun selectTrack(index: Int) {
        currentTrackIndex = index.coerceIn(tracks.indices)
        positionMs = 0L
        isPlaying = true
        lastTickTime = SystemClock.elapsedRealtime()
        renderTrack()
    }

    private fun nextTrackIndex(): Int {
        if (!shuffleEnabled || tracks.size < 2) {
            return (currentTrackIndex + 1) % tracks.size
        }

        val offset = Random.nextInt(1, tracks.size)
        return (currentTrackIndex + offset) % tracks.size
    }

    private fun handleTrackCompletion() {
        when {
            repeatMode == RepeatMode.ONE -> {
                positionMs = 0L
                lastTickTime = SystemClock.elapsedRealtime()
                renderProgress()
            }

            shuffleEnabled -> {
                selectTrack(nextTrackIndex())
            }

            currentTrackIndex < tracks.lastIndex -> {
                selectTrack(currentTrackIndex + 1)
            }

            repeatMode == RepeatMode.ALL -> {
                selectTrack(0)
            }

            else -> {
                positionMs = currentTrack.durationSeconds * 1_000L
                isPlaying = false
                renderProgress()
                renderPlaybackState()
            }
        }
    }

    private fun renderTrack() {
        binding.songTitle.text = currentTrack.title
        binding.songArtist.text = currentTrack.artist
        binding.coverImage.setImageResource(currentTrack.coverResource)
        binding.coverImage.contentDescription =
            "${currentTrack.title} 专辑封面"

        binding.coverTitle.text = currentTrack.title.uppercase(Locale.ROOT)
        binding.coverArtist.text = currentTrack.artist.uppercase(Locale.ROOT)

        binding.progressSeekBar.max = currentTrack.durationSeconds
        binding.totalTime.text = formatTime(currentTrack.durationSeconds)

        renderProgress()
        renderPlaybackState()
        renderModeButtons()
        renderFavorite()
    }

    private fun renderProgress() {
        val seconds = (positionMs / 1_000L).toInt()
            .coerceIn(0, currentTrack.durationSeconds)

        binding.progressSeekBar.progress = seconds
        binding.currentTime.text = formatTime(seconds)
    }

    private fun renderPlaybackState() {
        binding.playPauseButton.setImageResource(
            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )

        binding.playPauseButton.contentDescription = getString(
            if (isPlaying) R.string.pause else R.string.play
        )
    }

    private fun renderModeButtons() {
        binding.shuffleButton.isSelected = shuffleEnabled
        binding.shuffleButton.contentDescription =
            if (shuffleEnabled) "关闭随机播放" else "开启随机播放"

        binding.repeatButton.isSelected = repeatMode != RepeatMode.OFF
        binding.repeatButton.contentDescription = repeatDescription()
    }

    private fun repeatDescription(): String {
        return when (repeatMode) {
            RepeatMode.OFF -> "循环播放已关闭"
            RepeatMode.ALL -> "列表循环"
            RepeatMode.ONE -> "单曲循环"
        }
    }

    private fun toggleFavorite() {
        val id = currentTrack.id

        if (!favorites.add(id)) {
            favorites.remove(id)
        }

        renderFavorite()
    }

    private fun renderFavorite() {
        val isFavorite = currentTrack.id in favorites

        binding.favoriteButton.isSelected = isFavorite
        binding.favoriteButton.setImageResource(
            if (isFavorite) {
                R.drawable.ic_heart_filled
            } else {
                R.drawable.ic_heart
            }
        )

        binding.favoriteButton.contentDescription =
            if (isFavorite) "取消收藏" else "收藏歌曲"
    }

    private fun showQueue() {
        val labels = tracks.map { track ->
            "${track.title} — ${track.artist}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("播放队列")
            .setSingleChoiceItems(labels, currentTrackIndex) { dialog, index ->
                selectTrack(index)
                dialog.dismiss()
            }
            .setNegativeButton("关闭", null)
            .show()
    }

    private fun showMoreMenu() {
        PopupMenu(this, binding.moreButton).apply {
            menu.add(0, MENU_FAVORITE, 0, "收藏 / 取消收藏")
            menu.add(0, MENU_RESTART, 1, "从头播放")
            menu.add(0, MENU_DETAILS, 2, "歌曲信息")

            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    MENU_FAVORITE -> {
                        toggleFavorite()
                        true
                    }

                    MENU_RESTART -> {
                        positionMs = 0L
                        isPlaying = true
                        lastTickTime = SystemClock.elapsedRealtime()
                        renderProgress()
                        renderPlaybackState()
                        true
                    }

                    MENU_DETAILS -> {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle(currentTrack.title)
                            .setMessage(
                                "歌手：${currentTrack.artist}\n" +
                                    "时长：${formatTime(currentTrack.durationSeconds)}\n" +
                                    "音质标签：HI-RES LOSSLESS\n" +
                                    "数据来源：本地 Mock"
                            )
                            .setPositiveButton("关闭", null)
                            .show()
                        true
                    }

                    else -> false
                }
            }

            show()
        }
    }

    private fun formatTime(seconds: Int): String {
        return String.format(
            Locale.US,
            "%02d:%02d",
            seconds / 60,
            seconds % 60
        )
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val KEY_TRACK_INDEX = "track_index"
        private const val KEY_POSITION = "position_ms"
        private const val KEY_PLAYING = "playing"
        private const val KEY_SHUFFLE = "shuffle"
        private const val KEY_REPEAT = "repeat_mode"
        private const val KEY_FAVORITES = "favorites"

        private const val MENU_FAVORITE = 1
        private const val MENU_RESTART = 2
        private const val MENU_DETAILS = 3
    }
}
