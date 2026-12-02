package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import com.example.pixelmusic.databinding.ItemSongBinding

data class QuickPick(val coverRes: Int, val title: String, val artist: String)

data class Song(val coverRes: Int, val title: String, val artist: String)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvQuickPicks.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvQuickPicks.adapter = QuickPickAdapter(mockQuickPicks())

        binding.rvSongs.layoutManager = LinearLayoutManager(this)
        binding.rvSongs.adapter = SongAdapter(mockSongs())
        binding.rvSongs.isNestedScrollingEnabled = false
    }

    private fun mockQuickPicks(): List<QuickPick> = listOf(
        QuickPick(R.drawable.bg_pick_1, "Jind Mahi (Remix)", "Mastane, Raaginder, A..."),
        QuickPick(R.drawable.bg_pick_2, "Zikar", "Rito Riba, Saahael"),
        QuickPick(R.drawable.bg_pick_3, "Mangda Written", "Talwinder, Kida"),
        QuickPick(R.drawable.bg_pick_4, "Sheesha", "Harnoor, Saga")
    )

    private fun mockSongs(): List<Song> = listOf(
        Song(R.drawable.bg_cover_1, "Attach", "Sidhu Moose Wala, Steel Banglez"),
        Song(R.drawable.bg_cover_2, "295", "Sidhu Moose Wala"),
        Song(R.drawable.bg_cover_3, "G-Shit", "Sidhu Moose Wala"),
        Song(R.drawable.bg_cover_4, "Love Sick", "Talwinder, Kida")
    )

    private inner class QuickPickAdapter(
        private val items: List<QuickPick>
    ) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

        inner class QuickPickViewHolder(
            val itemBinding: ItemQuickPickBinding
        ) : RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickPickViewHolder {
            val itemBinding = ItemQuickPickBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return QuickPickViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
            val item = items[position]
            holder.itemBinding.ivCover.setBackgroundResource(item.coverRes)
            holder.itemBinding.tvTitle.text = item.title
            holder.itemBinding.tvArtist.text = item.artist
        }

        override fun getItemCount(): Int = items.size
    }

    private inner class SongAdapter(
        private val items: List<Song>
    ) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

        inner class SongViewHolder(
            val itemBinding: ItemSongBinding
        ) : RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
            val itemBinding = ItemSongBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return SongViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
            val item = items[position]
            holder.itemBinding.ivCover.setBackgroundResource(item.coverRes)
            holder.itemBinding.tvTitle.text = item.title
            holder.itemBinding.tvArtist.text = item.artist
        }

        override fun getItemCount(): Int = items.size
    }
}
