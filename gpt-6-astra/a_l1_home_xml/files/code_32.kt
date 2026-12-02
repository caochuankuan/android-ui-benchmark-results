package com.example.pixelmusic

import android.graphics.Color
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import com.example.pixelmusic.databinding.ItemTrackBinding
import kotlin.math.PI
import kotlin.math.sin

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val coverRes: Int,
    val previewFrequency: Double
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var quickAdapter: QuickPickAdapter
    private lateinit var trackAdapter: TrackAdapter

    private var selectedSongId: Long? = null
    private var audioTrack: AudioTrack? = null
    private var toast: Toast? = null

    private val favorites = mutableSetOf<Long>()

    private val quickSongs = listOf(
        Song(
            id = 1L,
            title = "Jind Mahi (Remix)",
            artist = "Mastane, Raaginder, Traditional",
            coverRes = R.drawable.cover_jind,
            previewFrequency = 261.63
        ),
        Song(
            id = 2L,
            title = "Zikar",
            artist = "Rito Riba, Saaheal",
            coverRes = R.drawable.cover_zikar,
            previewFrequency = 293.66
        ),
        Song(
            id = 3L,
            title = "Mangda Waan",
            artist = "Talwiinder, Kidd",
            coverRes = R.drawable.cover_mangda,
            previewFrequency = 329.63
        ),
        Song(
            id = 4L,
            title = "Attach",
            artist = "Sidhu Moose Wala, Steel Banglez",
            coverRes = R.drawable.cover_attach,
            previewFrequency = 349.23
        )
    )

    private val dailySongs: List<Song>
        get() = listOf(
            quickSongs[3],
            quickSongs[1],
            quickSongs[0],
            quickSongs[2],
            Song(
                id = 5L,
                title = "Evening Fields",
                artist = "PixelMusic Sessions",
                coverRes = R.drawable.cover_jind,
                previewFrequency = 392.0
            ),
            Song(
                id = 6L,
                title = "After Hours",
                artist = "PixelMusic Sessions",
                coverRes = R.drawable.cover_mangda,
                previewFrequency = 440.0
            )
        )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.getInsetsController(window, binding.root).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true

            // 截图没有状态栏，隐藏状态栏以匹配页面顶部位置。
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior =
                androidx.core.view.WindowInsetsControllerCompat
                    .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        // 导航栏和刘海安全区仍然保留，避免内容被系统区域遮挡。
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val safeInsets = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars() or
                    WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(
                safeInsets.left,
                safeInsets.top,
                safeInsets.right,
                safeInsets.bottom
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)

        savedInstanceState?.getLongArray(KEY_FAVORITES)?.let {
            favorites.addAll(it.toList())
        }

        configureLists()
        configureActions()
        enlargeTouchTargets()
    }

    private fun configureLists() {
        quickAdapter = QuickPickAdapter(quickSongs, ::playSong)
        binding.quickList.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = quickAdapter
            setHasFixedSize(true)
            itemAnimator = null
        }

        trackAdapter = TrackAdapter(
            songs = dailySongs,
            onSongClick = ::playSong,
            onMoreClick = ::showSongMenu
        )

        binding.tracksList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = trackAdapter
            isNestedScrollingEnabled = false
            itemAnimator = null
        }
    }

    private fun configureActions() {
        binding.quickMoreButton.setOnClickListener {
            val manager = binding.quickList.layoutManager as LinearLayoutManager
            val lastVisible = manager.findLastCompletelyVisibleItemPosition()
            val nextPosition = if (lastVisible >= quickSongs.lastIndex) {
                0
            } else {
                (lastVisible + 1).coerceAtLeast(0)
            }
            binding.quickList.smoothScrollToPosition(nextPosition)
        }

        binding.shuffleButton.setOnClickListener {
            val candidates = dailySongs.filter { it.id != selectedSongId }
            val song = candidates.random()
            playSong(song)

            binding.shuffleButton.animate()
                .rotationBy(180f)
                .setDuration(250L)
                .start()
        }

        binding.cloudButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("云端音乐")
                .setMessage("当前展示本地示例曲库，共 ${dailySongs.size} 首歌曲。")
                .setPositiveButton("知道了", null)
                .show()
        }

        binding.settingsButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("PixelMusic")
                .setMessage(
                    "今日推荐已为你准备好。\n\n" +
                        "点击封面或歌曲可以试听本地合成提示音；" +
                        "点击随机播放按钮可以切换推荐歌曲。"
                )
                .setPositiveButton("关闭", null)
                .setNeutralButton("停止试听") { _, _ ->
                    stopPlayback()
                }
                .show()
        }
    }

    private fun enlargeTouchTargets() {
        listOf(
            binding.cloudButton,
            binding.settingsButton,
            binding.quickMoreButton
        ).forEach { button ->
            ViewCompat.setAccessibilityDelegate(
                button,
                androidx.core.view.AccessibilityDelegateCompat()
            )
        }
    }

    private fun playSong(song: Song) {
        if (selectedSongId == song.id) {
            stopPlayback()
            showMessage("已停止试听")
            return
        }

        releaseAudio()

        try {
            val sampleRate = 22050
            val durationSeconds = 2
            val samples = ShortArray(sampleRate * durationSeconds)

            for (index in samples.indices) {
                val time = index.toDouble() / sampleRate
                val noteIndex = (time * 4).toInt() % 4
                val multiplier = when (noteIndex) {
                    0 -> 1.0
                    1 -> 1.25
                    2 -> 1.5
                    else -> 2.0
                }
                val noteProgress = (time * 4) % 1.0
                val envelope = sin(PI * noteProgress)
                val wave = sin(
                    2.0 * PI * song.previewFrequency * multiplier * time
                )
                samples[index] = (wave * envelope * 2800).toInt().toShort()
            }

            val player = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack = player

            check(player.state == AudioTrack.STATE_INITIALIZED)
            val written = player.write(samples, 0, samples.size)
            check(written == samples.size)

            player.setLoopPoints(0, samples.size, -1)
            player.play()

            selectedSongId = song.id
            trackAdapter.setPlayingSong(song.id)
            binding.shuffleButton.contentDescription =
                "正在试听 ${song.title}，点击随机切歌"

            showMessage("示例试听：${song.title}")
        } catch (_: Exception) {
            stopPlayback()
            showMessage("当前设备无法播放示例音频")
        }
    }

    private fun showSongMenu(anchor: View, song: Song) {
        PopupMenu(this, anchor).apply {
            menu.add(
                0,
                MENU_PLAY,
                0,
                if (selectedSongId == song.id) "停止试听" else "试听"
            )
            menu.add(
                0,
                MENU_FAVORITE,
                1,
                if (favorites.contains(song.id)) "取消收藏" else "收藏歌曲"
            )
            menu.add(0, MENU_INFO, 2, "歌曲信息")

            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    MENU_PLAY -> {
                        playSong(song)
                        true
                    }

                    MENU_FAVORITE -> {
                        if (favorites.add(song.id)) {
                            showMessage("已收藏 ${song.title}")
                        } else {
                            favorites.remove(song.id)
                            showMessage("已取消收藏 ${song.title}")
                        }
                        true
                    }

                    MENU_INFO -> {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle(song.title)
                            .setMessage(song.artist)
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

    private fun stopPlayback() {
        releaseAudio()
        selectedSongId = null

        if (::trackAdapter.isInitialized) {
            trackAdapter.setPlayingSong(null)
        }

        if (::binding.isInitialized) {
            binding.shuffleButton.contentDescription = "随机播放今日推荐"
        }
    }

    private fun releaseAudio() {
        audioTrack?.let { player ->
            runCatching { player.stop() }
            player.release()
        }
        audioTrack = null
    }

    private fun showMessage(message: String) {
        toast?.cancel()
        toast = Toast.makeText(this, message, Toast.LENGTH_SHORT)
        toast?.show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLongArray(KEY_FAVORITES, favorites.toLongArray())
        super.onSaveInstanceState(outState)
    }

    override fun onStop() {
        stopPlayback()
        super.onStop()
    }

    override fun onDestroy() {
        toast?.cancel()
        releaseAudio()
        super.onDestroy()
    }

    companion object {
        private const val KEY_FAVORITES = "favorites"
        private const val MENU_PLAY = 1
        private const val MENU_FAVORITE = 2
        private const val MENU_INFO = 3
    }
}

class QuickPickAdapter(
    private val songs: List<Song>,
    private val onSongClick: (Song) -> Unit
) : RecyclerView.Adapter<QuickPickAdapter.SongViewHolder>() {

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long = songs[position].id

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SongViewHolder {
        val binding = ItemQuickPickBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SongViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        holder.bind(songs[position])
    }

    override fun getItemCount(): Int = songs.size

    inner class SongViewHolder(
        private val binding: ItemQuickPickBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(song: Song) {
            binding.cover.setImageResource(song.coverRes)
            binding.title.text = song.title
            binding.artist.text = song.artist
            binding.root.contentDescription =
                "${song.title}，${song.artist}，点击试听"
            binding.root.setOnClickListener {
                onSongClick(song)
            }
        }
    }
}

class TrackAdapter(
    private val songs: List<Song>,
    private val onSongClick: (Song) -> Unit,
    private val onMoreClick: (View, Song) -> Unit
) : RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {

    private var playingSongId: Long? = null

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long = songs[position].id

    fun setPlayingSong(songId: Long?) {
        if (playingSongId == songId) return

        val previousPosition = songs.indexOfFirst { it.id == playingSongId }
        val nextPosition = songs.indexOfFirst { it.id == songId }
        playingSongId = songId

        if (previousPosition >= 0) {
            notifyItemChanged(previousPosition)
        }
        if (nextPosition >= 0) {
            notifyItemChanged(nextPosition)
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TrackViewHolder {
        val binding = ItemTrackBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        holder.bind(songs[position])
    }

    override fun getItemCount(): Int = songs.size

    inner class TrackViewHolder(
        private val binding: ItemTrackBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(song: Song) {
            val isPlaying = song.id == playingSongId

            binding.cover.setImageResource(song.coverRes)
            binding.title.text = song.title
            binding.artist.text = song.artist
            binding.root.isSelected = isPlaying
            binding.root.contentDescription = if (isPlaying) {
                "${song.title}，正在试听，点击停止"
            } else {
                "${song.title}，${song.artist}，点击试听"
            }

            binding.root.setOnClickListener {
                onSongClick(song)
            }

            binding.moreButton.contentDescription = "${song.title}的选项"
            binding.moreButton.setOnClickListener { anchor ->
                onMoreClick(anchor, song)
            }
        }
    }
}
