package com.example.nowplaying

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nowplaying.databinding.ActivityMainBinding
import com.example.nowplaying.databinding.ItemQueueTrackBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var queueAdapter: QueueAdapter

    private val handler = Handler(Looper.getMainLooper())

    private val playlist = mutableListOf(
        TrackItem(
            id = 1L,
            title = "Husn",
            artist = "Anuv Jain",
            coverTitleOverlay = "HUSN",
            coverArtistOverlay = "ANUV JAIN",
            qualityBadge = "HI-RES LOSSLESS",
            durationSeconds = 217,
            initialProgressSeconds = 4,
            coverResId = R.drawable.img_album_husn,
            isFavorite = false
        ),
        TrackItem(
            id = 2L,
            title = "Gul",
            artist = "Anuv Jain",
            coverTitleOverlay = "GUL",
            coverArtistOverlay = "ANUV JAIN",
            qualityBadge = "LOSSLESS 24-BIT",
            durationSeconds = 205,
            initialProgressSeconds = 0,
            coverResId = R.drawable.img_album_gul,
            isFavorite = true
        ),
        TrackItem(
            id = 3L,
            title = "Baarishein",
            artist = "Anuv Jain",
            coverTitleOverlay = "BAARISHEIN",
            coverArtistOverlay = "ANUV JAIN",
            qualityBadge = "HI-RES LOSSLESS",
            durationSeconds = 207,
            initialProgressSeconds = 0,
            coverResId = R.drawable.img_album_baarishein,
            isFavorite = false
        ),
        TrackItem(
            id = 4L,
            title = "Alag Aasmaan",
            artist = "Anuv Jain",
            coverTitleOverlay = "ALAG AASMAAN",
            coverArtistOverlay = "ANUV JAIN",
            qualityBadge = "FLAC 96kHz",
            durationSeconds = 213,
            initialProgressSeconds = 0,
            coverResId = R.drawable.img_album_husn,
            isFavorite = false
        )
    )

    private var currentTrackIndex = 0
    private var currentSeconds = 4
    private var isPlaying = true
    private var isShuffleEnabled = false
    private var isRepeatEnabled = false
    private var isQueueExpanded = false

    private val progressTicker = object : Runnable {
        override fun run() {
            if (!isPlaying) return
            val track = playlist[currentTrackIndex]
            if (currentSeconds < track.durationSeconds) {
                currentSeconds++
                binding.seekBarProgress.progress = currentSeconds
                binding.tvCurrentTime.text = formatDuration(currentSeconds)
                handler.postDelayed(this, 1000L)
            } else {
                if (isRepeatEnabled) {
                    currentSeconds = 0
                    binding.seekBarProgress.progress = 0
                    binding.tvCurrentTime.text = formatDuration(0)
                    handler.postDelayed(this, 1000L)
                } else {
                    playNextTrack()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBarColor()
        setupQueueRecyclerView()
        bindCurrentTrack(useInitialProgress = true)
        setupClickListeners()
        setupSeekBarListener()

        if (isPlaying) {
            startTicker()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(progressTicker)
    }

    private fun setupStatusBarColor() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_player_mint)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.bg_player_mint)
    }

    private fun setupQueueRecyclerView() {
        queueAdapter = QueueAdapter(
            tracks = playlist,
            selectedIndex = currentTrackIndex,
            onTrackSelected = { selectedPosition ->
                currentTrackIndex = selectedPosition
                bindCurrentTrack(useInitialProgress = false)
                isPlaying = true
                updatePlayPauseIcon()
                startTicker()
            }
        )
        binding.rvQueue.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = queueAdapter
        }
    }

    private fun bindCurrentTrack(useInitialProgress: Boolean) {
        val track = playlist[currentTrackIndex]
        currentSeconds = if (useInitialProgress) track.initialProgressSeconds else 0

        binding.ivAlbumCover.setImageResource(track.coverResId)
        binding.tvCoverTitleOverlay.text = track.coverTitleOverlay
        binding.tvCoverArtistOverlay.text = track.coverArtistOverlay
        binding.tvTrackTitle.text = track.title
        binding.tvTrackArtist.text = track.artist
        binding.tvAudioQualityBadge.text = track.qualityBadge
        binding.tvTotalTime.text = formatDuration(track.durationSeconds)
        binding.tvCurrentTime.text = formatDuration(currentSeconds)

        binding.seekBarProgress.max = track.durationSeconds
        binding.seekBarProgress.progress = currentSeconds

        updateFavoriteIcon(track.isFavorite)
        updatePlayPauseIcon()
        queueAdapter.updateSelectedIndex(currentTrackIndex)
    }

    private fun setupClickListeners() {
        binding.btnCollapse.setOnClickListener {
            Toast.makeText(this, "已最小化播放器", Toast.LENGTH_SHORT).show()
        }

        binding.btnDevices.setOnClickListener {
            Toast.makeText(this, "当前输出：本机扬声器（Hi-Res Audio）", Toast.LENGTH_SHORT).show()
        }

        binding.btnQueue.setOnClickListener {
            isQueueExpanded = !isQueueExpanded
            binding.layoutQueueContainer.visibility = if (isQueueExpanded) View.VISIBLE else View.GONE
            if (isQueueExpanded) {
                binding.scrollRoot.post {
                    binding.scrollRoot.smoothScrollTo(0, binding.layoutQueueContainer.top)
                }
            }
        }

        binding.btnLyrics.setOnClickListener {
            val track = playlist[currentTrackIndex]
            Toast.makeText(this, "正在查看《${track.title}》歌词", Toast.LENGTH_SHORT).show()
        }

        binding.btnMore.setOnClickListener {
            val track = playlist[currentTrackIndex]
            Toast.makeText(this, "《${track.title}》 · ${track.qualityBadge}", Toast.LENGTH_SHORT).show()
        }

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayPauseIcon()
            if (isPlaying) {
                startTicker()
            } else {
                handler.removeCallbacks(progressTicker)
            }
        }

        binding.btnPrevious.setOnClickListener {
            if (currentSeconds > 5) {
                currentSeconds = 0
                binding.seekBarProgress.progress = 0
                binding.tvCurrentTime.text = formatDuration(0)
            } else {
                playPreviousTrack()
            }
        }

        binding.btnNext.setOnClickListener {
            playNextTrack()
        }

        binding.btnShuffle.setOnClickListener {
            isShuffleEnabled = !isShuffleEnabled
            binding.btnShuffle.alpha = if (isShuffleEnabled) 1.0f else 0.72f
            binding.btnShuffle.setColorFilter(
                ContextCompat.getColor(
                    this,
                    if (isShuffleEnabled) R.color.btn_skip_emerald else R.color.icon_bottom_charcoal
                )
            )
            Toast.makeText(
                this,
                if (isShuffleEnabled) "已开启随机播放" else "已关闭随机播放",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnRepeat.setOnClickListener {
            isRepeatEnabled = !isRepeatEnabled
            binding.btnRepeat.alpha = if (isRepeatEnabled) 1.0f else 0.72f
            binding.btnRepeat.setColorFilter(
                ContextCompat.getColor(
                    this,
                    if (isRepeatEnabled) R.color.btn_skip_emerald else R.color.icon_bottom_charcoal
                )
            )
            Toast.makeText(
                this,
                if (isRepeatEnabled) "已开启单曲循环" else "已关闭单曲循环",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnFavorite.setOnClickListener {
            val track = playlist[currentTrackIndex]
            val updated = track.copy(isFavorite = !track.isFavorite)
            playlist[currentTrackIndex] = updated
            updateFavoriteIcon(updated.isFavorite)
            Toast.makeText(
                this,
                if (updated.isFavorite) "已收藏《${updated.title}》" else "已取消收藏",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun setupSeekBarListener() {
        binding.seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentSeconds = progress
                    binding.tvCurrentTime.text = formatDuration(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                handler.removeCallbacks(progressTicker)
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                if (isPlaying) {
                    startTicker()
                }
            }
        })
    }

    private fun playNextTrack() {
        currentTrackIndex = if (isShuffleEnabled && playlist.size > 1) {
            var nextIndex = currentTrackIndex
            while (nextIndex == currentTrackIndex) {
                nextIndex = Random.nextInt(playlist.size)
            }
            nextIndex
        } else {
            (currentTrackIndex + 1) % playlist.size
        }
        bindCurrentTrack(useInitialProgress = false)
        if (isPlaying) {
            startTicker()
        }
    }

    private fun playPreviousTrack() {
        currentTrackIndex = if (currentTrackIndex - 1 < 0) {
            playlist.lastIndex
        } else {
            currentTrackIndex - 1
        }
        bindCurrentTrack(useInitialProgress = false)
        if (isPlaying) {
            startTicker()
        }
    }

    private fun updatePlayPauseIcon() {
        binding.btnPlayPause.setImageResource(
            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )
    }

    private fun updateFavoriteIcon(isFavorite: Boolean) {
        binding.btnFavorite.setImageResource(
            if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
        )
    }

    private fun startTicker() {
        handler.removeCallbacks(progressTicker)
        handler.postDelayed(progressTicker, 1000L)
    }

    private fun formatDuration(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    data class TrackItem(
        val id: Long,
        val title: String,
        val artist: String,
        val coverTitleOverlay: String,
        val coverArtistOverlay: String,
        val qualityBadge: String,
        val durationSeconds: Int,
        val initialProgressSeconds: Int,
        @DrawableRes val coverResId: Int,
        val isFavorite: Boolean
    )

    private class QueueAdapter(
        private val tracks: List<TrackItem>,
        private var selectedIndex: Int,
        private val onTrackSelected: (Int) -> Unit
    ) : RecyclerView.Adapter<QueueAdapter.QueueViewHolder>() {

        fun updateSelectedIndex(newIndex: Int) {
            val previousIndex = selectedIndex
            selectedIndex = newIndex
            notifyItemChanged(previousIndex)
            notifyItemChanged(selectedIndex)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QueueViewHolder {
            val binding = ItemQueueTrackBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return QueueViewHolder(binding)
        }

        override fun onBindViewHolder(holder: QueueViewHolder, position: Int) {
            holder.bind(tracks[position], position == selectedIndex)
        }

        override fun getItemCount(): Int = tracks.size

        inner class QueueViewHolder(
            private val itemBinding: ItemQueueTrackBinding
        ) : RecyclerView.ViewHolder(itemBinding.root) {

            fun bind(item: TrackItem, isSelected: Boolean) {
                itemBinding.ivItemCover.setImageResource(item.coverResId)
                itemBinding.tvItemTitle.text = item.title
                itemBinding.tvItemArtist.text = "${item.artist} · ${item.qualityBadge}"

                val minutes = item.durationSeconds / 60
                val seconds = item.durationSeconds % 60
                itemBinding.tvItemDuration.text = String.format("%02d:%02d", minutes, seconds)

                itemBinding.containerQueueItem.setBackgroundResource(
                    if (isSelected) {
                        R.drawable.bg_queue_item_selected
                    } else {
                        R.drawable.bg_queue_item_normal
                    }
                )

                itemBinding.root.setOnClickListener {
                    val pos = bindingAdapterPosition
                    if (pos != RecyclerView.NO_POSITION) {
                        onTrackSelected(pos)
                    }
                }
            }
        }
    }
}
