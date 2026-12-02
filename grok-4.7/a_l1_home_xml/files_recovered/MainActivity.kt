package com.example.pixel music

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixel music.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val quickPicks = listOf(
            QuickPick("Jind Mahi (Rem...)", "Mastane, Raaginder,..."),
            QuickPick("Zikar", "Rito Riba, Saaheal"),
            QuickPick("Mangda W...", "Talwinder, Kid...")
        )

        val dailyMixSongs = listOf(
            DailyMixSong("Attach", "Sidu Moose Wala, Steel Bang...", "3:45"),
            DailyMixSong("Song 2", "Artist 2", "4:12"),
            DailyMixSong("Song 3", "Artist 3", "2:58")
        )

        binding.quickPicksRv.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.quickPicksRv.adapter = QuickPicksAdapter(quickPicks)

        binding.dailyMixRv.layoutManager = LinearLayoutManager(this)
        binding.dailyMixRv.adapter = DailyMixAdapter(dailyMixSongs)
    }

    data class QuickPick(val title: String, val subtitle: String)
    data class DailyMixSong(val title: String, val subtitle: String, val duration: String)

    inner class QuickPicksAdapter(private val items: List<QuickPick>) : RecyclerView.Adapter<QuickPicksAdapter.ViewHolder>() {
        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val imageView: ImageView = itemView.findViewById(R.id.cardImage)
            val titleView: TextView = itemView.findViewById(R.id.songTitle)
            val subtitleView: TextView = itemView.findViewById(R.id.songSubtitle)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.quick_pick_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.titleView.text = item.title
            holder.subtitleView.text = item.subtitle
            holder.imageView.setBackgroundResource(R.drawable.rounded_card)
        }

        override fun getItemCount(): Int = items.size
    }

    inner class DailyMixAdapter(private val items: List<DailyMixSong>) : RecyclerView.Adapter<DailyMixAdapter.ViewHolder>() {
        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val albumCover: ImageView = itemView.findViewById(R.id.albumCover)
            val titleView: TextView = itemView.findViewById(R.id.songTitle)
            val subtitleView: TextView = itemView.findViewById(R.id.songSubtitle)
            val durationView: TextView = itemView.findViewById(R.id.durationText)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.daily_mix_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.titleView.text = item.title
            holder.subtitleView.text = item.subtitle
            holder.albumCover.setBackgroundResource(R.drawable.rounded_card)
            holder.durationView.text = item.duration
        }

        override fun getItemCount(): Int = items.size
    }
}