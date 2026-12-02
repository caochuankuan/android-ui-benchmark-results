package com.example.husnplayer

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.PopupMenu
import android.widget.SeekBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.husnplayer.databinding.ActivityMainBinding
import com.example.husnplayer.databinding.ItemTrackBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private data class Track(
        val title: String,
        val artist: String,
        val durationSeconds: Int
    )

    private val tracks = listOf(
        Track("Husn", "Anuv Jain", 217),
        Track("Baarishein", "Anuv Jain", 207),
        Track("Gul", "Anuv Jain", 226)
    )

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private var trackIndex = 0
    private var positionSeconds = 4
    private var isPlaying = true
    private var isShuffled = false
    private var isRepeating = false
    private var isFavorite = false

    private val playbackTick = object : Runnable {
        override fun run() {
            if (isPlaying) {
                positionSeconds++
                if (positionSeconds >= tracks[trackIndex].durationSeconds) {
                    if (isRepeating) {
                        positionSeconds = 0
                    } else {
                        selectTrack(nextIndex())
                    }
                }
                updateProgress()
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateTrack()
        updatePlayButton()
        updateModeButtons()
        bindActions()
        handler.postDelayed(playbackTick, 1000)
    }

    override fun onDestroy() {
        handler.removeCallbacks(playbackTick)
        super.onDestroy()
    }

    private fun bindActions() {
        binding.collapseButton.setOnClickListener { finish() }
        binding.libraryButton.setOnClickListener { showQueue("音乐库") }
        binding.librarySongButton.setOnClickListener { showQueue("音乐库") }
        binding.queueButton.setOnClickListener { showQueue("播放队列") }

        binding.previousButton.setOnClickListener {
            if (positionSeconds > 3) {
                positionSeconds = 0
                updateProgress()
            } else {
                selectTrack((trackIndex - 1 + tracks.size) % tracks.size)
            }
        }

        binding.nextButton.setOnClickListener { selectTrack(nextIndex()) }

        binding.playPauseButton.setOnClickListener {
            isPlaying = !isPlaying
            updatePlayButton()
        }

        binding.shuffleButton.setOnClickListener {
            isShuffled = !isShuffled
            updateModeButtons()
        }

        binding.repeatButton.setOnClickListener {
            isRepeating = !isRepeating
            updateModeButtons()
        }

        binding.favoriteButton.setOnClickListener {
            isFavorite = !isFavorite
            updateModeButtons()
        }

        binding.progressBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        positionSeconds = progress
                        binding.currentTime.text = formatTime(progress)
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
            }
        )

        binding.moreButton.setOnClickListener { anchor ->
            PopupMenu(this, anchor).apply {
                menu.add("播放队列").setOnMenuItemClickListener {
                    showQueue("播放队列")
                    true
                }
                menu.add("从头播放").setOnMenuItemClickListener {
                    positionSeconds = 0
                    isPlaying = true
                    updateProgress()
                    updatePlayButton()
                    true
                }
                show()
            }
        }
    }

    private fun nextIndex(): Int {
        if (!isShuffled || tracks.size == 1) {
            return (trackIndex + 1) % tracks.size
        }
        return (tracks.indices.filter { it != trackIndex }).random()
    }

    private fun selectTrack(index: Int) {
        trackIndex = index
        positionSeconds = 0
        updateTrack()
    }

    private fun updateTrack() {
        val track = tracks[trackIndex]
        binding.songTitle.text = track.title
        binding.artistName.text = track.artist
        binding.totalTime.text = formatTime(track.durationSeconds)
        binding.progressBar.max = track.durationSeconds
        updateProgress()
    }

    private fun updateProgress() {
        binding.progressBar.progress = positionSeconds
        binding.currentTime.text = formatTime(positionSeconds)
    }

    private fun updatePlayButton() {
        binding.playPauseButton.setImageResource(
            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )
        binding.playPauseButton.contentDescription =
            if (isPlaying) "暂停" else "播放"
    }

    private fun updateModeButtons() {
        binding.shuffleButton.alpha = if (isShuffled) 1f else 0.75f
        binding.repeatButton.alpha = if (isRepeating) 1f else 0.75f
        binding.favoriteButton.alpha = if (isFavorite) 1f else 0.75f

        binding.shuffleButton.contentDescription =
            if (isShuffled) "随机播放：开启" else "随机播放：关闭"
        binding.repeatButton.contentDescription =
            if (isRepeating) "循环播放：开启" else "循环播放：关闭"
        binding.favoriteButton.contentDescription =
            if (isFavorite) "取消收藏" else "收藏歌曲"
    }

    private fun showQueue(title: String) {
        val list = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = TrackAdapter(tracks) { index ->
                selectTrack(index)
                isPlaying = true
                updatePlayButton()
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(title)
            .setView(list)
            .setNegativeButton("关闭", null)
            .create()

        (list.adapter as TrackAdapter).onSelection = {
            selectTrack(it)
            isPlaying = true
            updatePlayButton()
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun formatTime(seconds: Int): String =
        String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)

    private class TrackAdapter(
        private val tracks: List<Track>,
        var onSelection: (Int) -> Unit
    ) : RecyclerView.Adapter<TrackAdapter.TrackHolder>() {

        class TrackHolder(val binding: ItemTrackBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackHolder {
            val binding = ItemTrackBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return TrackHolder(binding)
        }

        override fun getItemCount(): Int = tracks.size

        override fun onBindViewHolder(holder: TrackHolder, position: Int) {
            val track = tracks[position]
            holder.binding.trackTitle.text = track.title
            holder.binding.trackArtist.text = track.artist
            holder.binding.trackDuration.text = String.format(
                Locale.US,
                "%02d:%02d",
                track.durationSeconds / 60,
                track.durationSeconds % 60
            )
            holder.binding.root.setOnClickListener {
                val selected = holder.bindingAdapterPosition
                if (selected != RecyclerView.NO_POSITION) onSelection(selected)
            }
        }
    }
}
