package com.example.musicplayer

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayer.databinding.ActivityMainBinding
import com.example.musicplayer.databinding.ItemQueueTrackBinding
import java.util.Locale

data class SongTrack(
    val id: Int,
    val title: String,
    val artist: String,
    val coverTitle: String,
    val durationSeconds: Int,
    val qualityLabel: String,
    var isFavorite: Boolean = false
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var queueAdapter: QueueTrackAdapter

    private val tracks = mutableListOf(
        SongTrack(
            id = 1,
            title = "Husn",
            artist = "Anuv Jain",
            coverTitle = "HUSN",
            durationSeconds = 217, // 03:37
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = false
        ),
        SongTrack(
            id = 2,
            title = "Jo Tum Mere Ho",
            artist = "Anuv Jain",
            coverTitle = "JO TUM",
            durationSeconds = 251, // 04:11
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = true
        ),
        SongTrack(
            id = 3,
            title = "Baarishein",
            artist = "Anuv Jain",
            coverTitle = "BAARISHEIN",
            durationSeconds = 207, // 03:27
            qualityLabel = "LOSSLESS",
            isFavorite = false
        ),
        SongTrack(
            id = 4,
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            coverTitle = "AASMAAN",
            durationSeconds = 213, // 03:33
            qualityLabel = "HI-RES LOSSLESS",
            isFavorite = false
        ),
        SongTrack(
            id = 5,
            title = "Gul",
            artist = "Anuv Jain",
            coverTitle = "GUL",
            durationSeconds = 217, // 03:37
            qualityLabel = "LOSSLESS",
            isFavorite = false
        )
    )

    private var currentTrackIndex = 0
    private var currentPositionSeconds = 4 // 默认初始定位 00:04，与设计图一致
    private var isPlaying = true
    private var isUserSeeking = false
    private var isShuffleEnabled = false
    private var isRepeatEnabled = false

    private val playbackHandler = Handler(Looper.getMainLooper())
    private val progressRunnable = object : Runnable {
        override fun run() {
            if (isPlaying && !isUserSeeking) {
                val duration = tracks[currentTrackIndex].durationSeconds
                if (currentPositionSeconds < duration) {
                    currentPositionSeconds++
                    binding.seekBarProgress.progress = currentPositionSeconds
                    binding.tvCurrentTime.text = formatSeconds(currentPositionSeconds)
                } else {
                    handleTrackCompletion()
                }
            }
            playbackHandler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupQueueRecyclerView()
        bindTrackToUi(tracks[currentTrackIndex], initialProgress = 4)
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        playbackHandler.removeCallbacks(progressRunnable)
        playbackHandler.postDelayed(progressRunnable, 1000L)
    }

    override fun onPause() {
        super.onPause()
        playbackHandler.removeCallbacks(progressRunnable)
    }

    private fun setupWindowInsets() {
        val initialTop = binding.contentContainer.paddingTop
        val initialBottom = binding.contentContainer.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.contentContainer) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                top = initialTop + bars.top,
                bottom = initialBottom + bars.bottom
            )
            insets
        }
    }

    private fun setupQueueRecyclerView() {
        queueAdapter = QueueTrackAdapter(
            items = tracks,
            selectedIndexProvider = { currentTrackIndex },
            onTrackClick = { selectedIndex ->
                currentTrackIndex = selectedIndex
                isPlaying = true
                bindTrackToUi(tracks[currentTrackIndex], initialProgress = 0)
                queueAdapter.notifyDataSetChanged()
            }
        )
        binding.rvQueue.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = queueAdapter
        }
    }

    private fun bindTrackToUi(track: SongTrack, initialProgress: Int) {
        currentPositionSeconds = initialProgress.coerceIn(0, track.durationSeconds)

        binding.tvSongTitle.text = track.title
        binding.tvArtistName.text = track.artist
        binding.tvCoverArtTitle.text = track.coverTitle
        binding.tvCoverArtArtist.text = track.artist.uppercase(Locale.US)
        binding.tvAudioQualityBadge.text = track.qualityLabel

        binding.seekBarProgress.max = track.durationSeconds
        binding.seekBarProgress.progress = currentPositionSeconds
        binding.tvCurrentTime.text = formatSeconds(currentPositionSeconds)
        binding.tvTotalTime.text = formatSeconds(track.durationSeconds)

        updatePlayPauseIcon()
        updateFavoriteButton(track.isFavorite)
    }

    private fun setupClickListeners() {
        binding.btnCollapse.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnMediaOutput.setOnClickListener {
            Toast.makeText(this, "Audio output: This Phone (Hi-Res DAC)", Toast.LENGTH_SHORT).show()
        }

        binding.btnQueue.setOnClickListener {
            val showQueue = !binding.layoutQueueContainer.isVisible
            binding.layoutQueueContainer.isVisible = showQueue
            if (showQueue) {
                binding.scrollRoot.post {
                    binding.scrollRoot.smoothScrollTo(0, binding.layoutQueueContainer.top)
                }
            }
        }

        binding.btnLyrics.setOnClickListener {
            Toast.makeText(this, "Synced lyrics: ${tracks[currentTrackIndex].title}", Toast.LENGTH_SHORT).show()
        }

        binding.btnMore.setOnClickListener {
            Toast.makeText(this, "Track options: ${tracks[currentTrackIndex].title}", Toast.LENGTH_SHORT).show()
        }

        binding.seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentPositionSeconds = progress
                    binding.tvCurrentTime.text = formatSeconds(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = false
            }
        })

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayPauseIcon()
        }

        binding.btnPrevious.setOnClickListener {
            if (currentPositionSeconds > 5) {
                currentPositionSeconds = 0
                binding.seekBarProgress.progress = 0
                binding.tvCurrentTime.text = formatSeconds(0)
            } else {
                currentTrackIndex = if (currentTrackIndex - 1 < 0) {
                    tracks.lastIndex
                } else {
                    currentTrackIndex - 1
                }
                bindTrackToUi(tracks[currentTrackIndex], initialProgress = 0)
                queueAdapter.notifyDataSetChanged()
            }
        }

        binding.btnNext.setOnClickListener {
            playNextTrack()
        }

        binding.btnShuffle.setOnClickListener {
            isShuffleEnabled = !isShuffleEnabled
            binding.btnShuffle.isSelected = isShuffleEnabled
        }

        binding.btnRepeat.setOnClickListener {
            isRepeatEnabled = !isRepeatEnabled
            binding.btnRepeat.isSelected = isRepeatEnabled
        }

        binding.btnFavorite.setOnClickListener {
            val track = tracks[currentTrackIndex]
            track.isFavorite = !track.isFavorite
            updateFavoriteButton(track.isFavorite)
        }
    }

    private fun handleTrackCompletion() {
        if (isRepeatEnabled) {
            bindTrackToUi(tracks[currentTrackIndex], initialProgress = 0)
        } else {
            playNextTrack()
        }
    }

    private fun playNextTrack() {
        currentTrackIndex = if (isShuffleEnabled && tracks.size > 1) {
            val candidates = tracks.indices.filter { it != currentTrackIndex }
            candidates.random()
        } else {
            (currentTrackIndex + 1) % tracks.size
        }
        bindTrackToUi(tracks[currentTrackIndex], initialProgress = 0)
        queueAdapter.notifyDataSetChanged()
    }

    private fun updatePlayPauseIcon() {
        val iconRes = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        binding.btnPlayPause.setImageResource(iconRes)
    }

    private fun updateFavoriteButton(isFavorite: Boolean) {
        binding.btnFavorite.isSelected = isFavorite
        val heartRes = if (isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
        binding.btnFavorite.setImageResource(heartRes)
    }

    companion object {
        fun formatSeconds(totalSeconds: Int): String {
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }
}

class QueueTrackAdapter(
    private val items: List<SongTrack>,
    private val selectedIndexProvider: () -> Int,
    private val onTrackClick: (Int) -> Unit
) : RecyclerView.Adapter<QueueTrackAdapter.QueueViewHolder>() {

    inner class QueueViewHolder(
        private val itemBinding: ItemQueueTrackBinding
    ) : RecyclerView.ViewHolder(itemBinding.root) {

        fun bind(track: SongTrack, position: Int, isSelected: Boolean) {
            itemBinding.root.isSelected = isSelected
            itemBinding.tvTrackIndex.text = String.format(Locale.US, "%02d", position + 1)
            itemBinding.tvItemTitle.text = track.title
            itemBinding.tvItemArtist.text = "${track.artist} • ${track.qualityLabel}"
            itemBinding.tvItemDuration.text = MainActivity.formatSeconds(track.durationSeconds)

            itemBinding.root.setOnClickListener {
                onTrackClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QueueViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemQueueTrackBinding.inflate(inflater, parent, false)
        return QueueViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QueueViewHolder, position: Int) {
        holder.bind(
            track = items[position],
            position = position,
            isSelected = position == selectedIndexProvider()
        )
    }

    override fun getItemCount(): Int = items.size
}
