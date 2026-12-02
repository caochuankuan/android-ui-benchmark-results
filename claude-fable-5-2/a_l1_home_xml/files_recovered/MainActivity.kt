package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import com.example.pixelmusic.databinding.ItemTrackBinding

data class QuickPick(
    val title: String,
    val subtitle: String,
    @DrawableRes val art: Int
)

data class Track(
    val title: String,
    val subtitle: String,
    @DrawableRes val art: Int,
    val badge: String? = null
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val quickPicks = listOf(
        QuickPick("Jind Mahi (Rem...)", "Mastane, Raaginder, Momina", R.drawable.bg_cover_one),
        QuickPick("Zikar", "Rito Riba, Saaheal", R.drawable.bg_cover_two),
        QuickPick("Mangda Way", "Talwiinder, Kidd", R.drawable.bg_cover_three),
        QuickPick("Aura", "G Sidhu, Jay Trak", R.drawable.bg_cover_four),
        QuickPick("Sapphire", "Ed Sheeran, Arijit Singh", R.drawable.bg_cover_five)
    )

    private val tracks = listOf(
        Track("Attach", "Sidhu Moose Wala, Steel Banglez", R.drawable.bg_cover_six, "ATTACH"),
        Track("Aura", "G Sidhu, Jay Trak", R.drawable.bg_cover_four, "AURA"),
        Track("Winning Speech", "Karan Aujla", R.drawable.bg_cover_three, null),
        Track("Zikar", "Rito Riba, Saaheal", R.drawable.bg_cover_two, null),
        Track("Sapphire", "Ed Sheeran, Arijit Singh", R.drawable.bg_cover_five, null),
        Track("Jind Mahi (Remix)", "Mastane, Raaginder, Momina", R.drawable.bg_cover_one, null)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bindHeader()
        bindQuickPicks()
        bindTracks()
    }

    private fun bindHeader() {
        binding.btnCloud.setOnClickListener {
            toast("Library sync started")
        }
        binding.btnSettings.setOnClickListener {
            toast("Settings")
        }
        binding.btnQuickPicksMore.setOnClickListener {
            toast("Showing all quick picks")
        }
        binding.btnShuffleMix.setOnClickListener {
            toast("Shuffling your mix")
        }
        binding.dailyMixCard.setOnClickListener {
            toast("Playing Daily Mix")
        }
    }

    private fun bindQuickPicks() {
        binding.rvQuickPicks.apply {
            setHasFixedSize(true)
            adapter = QuickPickAdapter(quickPicks) { item ->
                toast("Playing ${item.title}")
            }
        }
    }

    private fun bindTracks() {
        binding.rvTracks.apply {
            setHasFixedSize(true)
            adapter = TrackAdapter(tracks) { item ->
                toast("Playing ${item.title}")
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

class QuickPickAdapter(
    private val items: List<QuickPick>,
    private val onClick: (QuickPick) -> Unit
) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

    class QuickPickViewHolder(val binding: ItemQuickPickBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickPickViewHolder {
        val binding = ItemQuickPickBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return QuickPickViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            ivArt.setBackgroundResource(item.art)
            tvTitle.text = item.title
            tvSubtitle.text = item.subtitle
            root.setOnClickListener { onClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size
}

class TrackAdapter(
    private val items: List<Track>,
    private val onClick: (Track) -> Unit
) : RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {

    class TrackViewHolder(val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val binding = ItemTrackBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            ivArt.setBackgroundResource(item.art)
            tvTitle.text = item.title
            tvSubtitle.text = item.subtitle
            tvBadge.text = item.badge ?: ""
            tvBadge.visibility = if (item.badge.isNullOrEmpty()) View.GONE else View.VISIBLE
            root.setOnClickListener { onClick(item) }
            btnMore.setOnClickListener {
                Toast.makeText(
                    root.context,
                    "Options for ${item.title}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun getItemCount(): Int = items.size
}