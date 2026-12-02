package com.example.pixelmusic

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Outline
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemPickBinding
import com.example.pixelmusic.databinding.ItemTrackBinding
import kotlin.math.roundToInt

private data class Song(
    val title: String,
    val artist: String,
    val artwork: Int
)

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private val attach = Song(
        "Attach", "Sidhu Moose Wala, Steel Banglez", R.drawable.cover_attach
    )
    private val jind = Song(
        "Jind Mahi (Remix)", "Mastane, Raaginder, Traditional", R.drawable.cover_jind
    )
    private val zikar = Song(
        "Zikar", "Rito Riba, Saaheal", R.drawable.cover_zikar
    )
    private val mangda = Song(
        "Mangda Waan", "Talwiinder, Kidd", R.drawable.cover_mangda
    )

    private val picks = listOf(jind, zikar, mangda)
    private val daily = mutableListOf(attach, zikar, jind, mangda)

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 只裁切顶部两个圆角，滚动时封面不会盖住外框。
        val radius = 30f * resources.displayMetrics.density
        binding.page.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(
                    0, 0, view.width, view.height + radius.roundToInt(), radius
                )
            }
        }
        binding.page.clipToOutline = true

        savedInstanceState?.getStringArrayList("dailyOrder")?.let { order ->
            val songs = daily.associateBy(Song::title)
            val restored = order.mapNotNull(songs::get)
            if (restored.size == daily.size && restored.distinct().size == daily.size) {
                daily.clear()
                daily.addAll(restored)
            }
        }

        binding.picks.adapter = PickAdapter(picks, ::showSong)
        val trackAdapter = TrackAdapter(daily, ::showSong)
        binding.tracks.adapter = trackAdapter

        binding.nextPick.setOnClickListener {
            val manager = binding.picks.layoutManager as LinearLayoutManager
            val next = if (binding.picks.canScrollHorizontally(1)) {
                (manager.findFirstVisibleItemPosition() + 1)
                    .coerceIn(0, picks.lastIndex)
            } else {
                0
            }
            manager.scrollToPositionWithOffset(next, 0)
        }

        binding.shuffle.setOnClickListener {
            val first = daily.first()
            daily.shuffle()
            if (daily.first() == first) {
                daily.add(daily.removeAt(0))
            }
            trackAdapter.notifyItemRangeChanged(0, daily.size)
            Toast.makeText(this, "Daily Mix shuffled", Toast.LENGTH_SHORT).show()
        }

        binding.cloud.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Cloud library")
                .setItems(picks.map(Song::title).toTypedArray()) { _, index ->
                    showSong(picks[index])
                }
                .setNegativeButton("Close", null)
                .show()
        }

        binding.settings.setOnClickListener {
            val showArtists = trackAdapter.showArtists
            AlertDialog.Builder(this)
                .setTitle("Settings")
                .setMultiChoiceItems(
                    arrayOf("Show Daily Mix artists"),
                    booleanArrayOf(showArtists)
                ) { _, _, checked ->
                    trackAdapter.showArtists = checked
                }
                .setPositiveButton("Done", null)
                .show()
        }
        trackAdapter.showArtists = savedInstanceState?.getBoolean("showArtists", true) ?: true
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList("dailyOrder", ArrayList(daily.map(Song::title)))
        outState.putBoolean("showArtists", (binding.tracks.adapter as TrackAdapter).showArtists)
    }

    private fun showSong(song: Song) {
        AlertDialog.Builder(this)
            .setIcon(song.artwork)
            .setTitle(song.title)
            .setMessage(song.artist)
            .setPositiveButton("Close", null)
            .show()
    }
}

private class PickAdapter(
    private val songs: List<Song>,
    private val onClick: (Song) -> Unit
) : RecyclerView.Adapter<PickAdapter.Holder>() {

    class Holder(val binding: ItemPickBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val inflater = LayoutInflater.from(parent.context)
        return Holder(ItemPickBinding.inflate(inflater, parent, false))
    }

    override fun getItemCount(): Int = songs.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val song = songs[position]
        with(holder.binding) {
            art.setImageResource(song.artwork)
            // 原图第三张比前两张小，约有 5dp 内缩。
            val inset = if (song.artwork == R.drawable.cover_mangda) {
                (5 * root.resources.displayMetrics.density).roundToInt()
            } else {
                0
            }
            art.scaleX = 1f - 2f * inset / (116f * root.resources.displayMetrics.density)
            art.scaleY = art.scaleX
            title.text = song.title
            artist.text = song.artist
            root.setOnClickListener { onClick(song) }
        }
    }
}

private class TrackAdapter(
    private val songs: List<Song>,
    private val onClick: (Song) -> Unit
) : RecyclerView.Adapter<TrackAdapter.Holder>() {

    var showArtists = true
        set(value) {
            if (field == value) return
            field = value
            notifyItemRangeChanged(0, songs.size)
        }

    class Holder(val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val inflater = LayoutInflater.from(parent.context)
        return Holder(ItemTrackBinding.inflate(inflater, parent, false))
    }

    override fun getItemCount(): Int = songs.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val song = songs[position]
        with(holder.binding) {
            art.setImageResource(song.artwork)
            title.text = song.title
            artist.text = song.artist
            artist.visibility = if (showArtists) View.VISIBLE else View.GONE
            root.setOnClickListener { onClick(song) }
            more.contentDescription = "Options for ${song.title}"
            more.setOnClickListener { anchor ->
                PopupMenu(anchor.context, anchor).apply {
                    menu.add("Track details")
                    setOnMenuItemClickListener {
                        onClick(song)
                        true
                    }
                }.show()
            }
        }
    }
}
