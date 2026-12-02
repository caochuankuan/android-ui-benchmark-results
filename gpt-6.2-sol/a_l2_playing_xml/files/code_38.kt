package com.example.husnplayer

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.husnplayer.databinding.ActivityMainBinding
import com.example.husnplayer.databinding.DialogQueueBinding
import com.example.husnplayer.databinding.ItemTrackBinding
import java.util.Locale

private data class Track(val title: String, val artist: String, val duration: Int)

private fun timestamp(seconds: Int): String =
    String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val tracks = listOf(
        Track("Husn", "Anuv Jain", 217),
        Track("Alag Aasmaan", "Anuv Jain", 212),
        Track("Baarishein", "Anuv Jain", 207),
        Track("Gul", "Anuv Jain", 217)
    )
    private val favorites = mutableSetOf<Int>()
    private val handler = Handler(Looper.getMainLooper())
    private var current = 0
    private var positionMs = 4_000L
    private var playing = true
    private var shuffle = false
    private var repeat = false
    private var scrubbing = false
    private var output = 0
    private var anchorMs = 0L
    private val track get() = tracks[current]

    private val ticker = object : Runnable {
        override fun run() {
            val now = SystemClock.elapsedRealtime()
            val delta = now - anchorMs
            anchorMs = now
            if (playing && !scrubbing) {
                positionMs += delta
                if (positionMs >= track.duration * 1_000L) {
                    if (repeat) {
                        positionMs %= track.duration * 1_000L
                    } else {
                        current = nextIndex(1)
                        positionMs = 0L
                        renderTrack()
                    }
                }
                renderPosition()
            }
            handler.postDelayed(this, 200L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        savedInstanceState?.let { state ->
            current = state.getInt("current", 0).coerceIn(tracks.indices)
            positionMs = state.getLong("positionMs", 4_000L)
                .coerceIn(0L, track.duration * 1_000L)
            playing = state.getBoolean("playing", true)
            shuffle = state.getBoolean("shuffle", false)
            repeat = state.getBoolean("repeat", false)
            output = state.getInt("output", 0).coerceIn(0, 1)
            state.getIntArray("favorites")?.filter { it in tracks.indices }?.let(favorites::addAll)
        }

        wireControls()
        renderTrack()
        renderPlaying()
    }

    override fun onStart() {
        super.onStart()
        resetAnchor()
        handler.postDelayed(ticker, 200L)
    }

    override fun onStop() {
        handler.removeCallbacks(ticker)
        scrubbing = false
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("current", current)
        outState.putLong("positionMs", positionMs)
        outState.putBoolean("playing", playing)
        outState.putBoolean("shuffle", shuffle)
        outState.putBoolean("repeat", repeat)
        outState.putInt("output", output)
        outState.putIntArray("favorites", favorites.toIntArray())
        super.onSaveInstanceState(outState)
    }

    private fun wireControls() = with(binding) {
        closeButton.setOnClickListener { finish() }
        outputButton.setOnClickListener { showOutputs() }
        queueButton.setOnClickListener { showQueue() }
        infoButton.setOnClickListener { showTrackInfo() }
        moreButton.setOnClickListener { showOptions() }

        previousButton.setOnClickListener { selectTrack(nextIndex(-1), playing) }
        nextButton.setOnClickListener { selectTrack(nextIndex(1), playing) }
        playButton.setOnClickListener {
            playing = !playing
            resetAnchor()
            renderPlaying()
        }

        shuffleButton.setOnClickListener {
            shuffle = !shuffle
            renderModes()
        }
        repeatButton.setOnClickListener {
            repeat = !repeat
            renderModes()
        }
        favoriteButton.setOnClickListener {
            if (!favorites.add(current)) favorites.remove(current)
            renderModes()
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(bar: SeekBar) {
                scrubbing = true
            }

            override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    positionMs = progress * 1_000L
                    resetAnchor()
                    elapsed.text = timestamp(progress)
                }
            }

            override fun onStopTrackingTouch(bar: SeekBar) {
                scrubbing = false
                resetAnchor()
            }
        })
    }

    private fun nextIndex(direction: Int): Int =
        if (shuffle && tracks.size > 1) tracks.indices.filter { it != current }.random()
        else (current + direction + tracks.size) % tracks.size

    private fun resetAnchor() {
        anchorMs = SystemClock.elapsedRealtime()
    }

    private fun selectTrack(index: Int, startPlaying: Boolean) {
        current = index
        positionMs = 0L
        playing = startPlaying
        resetAnchor()
        renderTrack()
        renderPlaying()
    }

    private fun renderTrack() = with(binding) {
        songTitle.text = track.title
        songArtist.text = track.artist
        duration.text = timestamp(track.duration)
        seekBar.max = track.duration
        renderPosition()
        renderModes()
    }

    private fun renderPosition() {
        val seconds = (positionMs / 1_000L).toInt().coerceIn(0, track.duration)
        binding.seekBar.progress = seconds
        binding.elapsed.text = timestamp(seconds)
    }

    private fun renderPlaying() = with(binding.playButton) {
        setImageResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play)
        contentDescription = getString(if (playing) R.string.pause else R.string.play)
    }

    private fun renderModes() = with(binding) {
        shuffleButton.isSelected = shuffle
        repeatButton.isSelected = repeat
        val liked = current in favorites
        favoriteButton.isSelected = liked
        favoriteButton.setImageResource(
            if (liked) R.drawable.ic_heart_filled else R.drawable.ic_heart
        )
    }

    private fun showQueue() {
        val queue = DialogQueueBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.queue)
            .setView(queue.root)
            .setNegativeButton(R.string.close, null)
            .create()

        queue.root.layoutManager = LinearLayoutManager(this)
        queue.root.adapter = QueueAdapter(tracks, current) { index ->
            selectTrack(index, startPlaying = true)
            dialog.dismiss()
        }
        queue.root.scrollToPosition(current)
        dialog.show()
    }

    private fun showOutputs() {
        val choices = arrayOf(getString(R.string.output_phone), getString(R.string.output_headphones))
        AlertDialog.Builder(this)
            .setTitle(R.string.audio_output)
            .setSingleChoiceItems(choices, output) { dialog, index ->
                output = index
                dialog.dismiss()
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun showTrackInfo() {
        AlertDialog.Builder(this)
            .setTitle(R.string.track_info)
            .setMessage(getString(R.string.track_details, track.title, track.artist, timestamp(track.duration)))
            .setPositiveButton(R.string.close, null)
            .show()
    }

    private fun showOptions() {
        PopupMenu(this, binding.moreButton).apply {
            menu.add(R.string.restart).setOnMenuItemClickListener {
                selectTrack(current, playing)
                true
            }
            menu.add(R.string.track_info).setOnMenuItemClickListener {
                showTrackInfo()
                true
            }
            show()
        }
    }
}

private class QueueAdapter(
    private val tracks: List<Track>,
    private val active: Int,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<QueueAdapter.Holder>() {
    class Holder(val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = tracks.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = tracks[position]
        with(holder.binding) {
            trackTitle.text = item.title
            trackArtist.text = item.artist
            trackDuration.text = timestamp(item.duration)
            root.isSelected = position == active
            root.setOnClickListener {
                val index = holder.bindingAdapterPosition
                if (index != RecyclerView.NO_POSITION) onClick(index)
            }
        }
    }
}
