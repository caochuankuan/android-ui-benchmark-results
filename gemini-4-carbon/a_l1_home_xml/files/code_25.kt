package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemDailyTrackBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSystemBars()
        setupQuickPicksList()
        setupDailyMixList()
        setupClickActions()
    }

    private fun setupSystemBars() {
        window.statusBarColor = getColor(R.color.bg_page_cream)
        window.navigationBarColor = getColor(R.color.bg_page_cream)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
    }

    private fun setupQuickPicksList() {
        val quickPicks = listOf(
            MusicTrack(
                id = "qp_1",
                title = "Jind Mahi (Remix)",
                artists = "Mastane, Raaginder, Intense",
                coverRes = R.drawable.art_cover_jind_mahi
            ),
            MusicTrack(
                id = "qp_2",
                title = "Zikar",
                artists = "Rito Riba, Saaheal",
                coverRes = R.drawable.art_cover_zikar
            ),
            MusicTrack(
                id = "qp_3",
                title = "Mangda Wa",
                artists = "Talwiinder, Kidjaywest",
                coverRes = R.drawable.art_cover_mangda
            ),
            MusicTrack(
                id = "qp_4",
                title = "Street Dreams",
                artists = "DIVINE, Karan Aujla",
                coverRes = R.drawable.art_cover_street_dreams
            )
        )

        binding.rvQuickPicks.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(quickPicks) { track ->
                showToast("Playing: ${track.title}")
            }
        }
    }

    private fun setupDailyMixList() {
        val dailyTracks = listOf(
            MusicTrack(
                id = "dm_1",
                title = "Attach",
                artists = "Sidhu Moose Wala, Steel Banglez, Fredo",
                coverRes = R.drawable.art_cover_attach
            ),
            MusicTrack(
                id = "dm_2",
                title = "100 Million",
                artists = "DIVINE, Karan Aujla",
                coverRes = R.drawable.art_cover_street_dreams
            ),
            MusicTrack(
                id = "dm_3",
                title = "Dhundhala",
                artists = "Yashraj, Dropped Out, Talwiinder",
                coverRes = R.drawable.art_cover_mono_car
            )
        )

        binding.rvDailyMix.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            isNestedScrollingEnabled = false
            adapter = DailyTrackAdapter(
                items = dailyTracks,
                onTrackClick = { track -> showToast("Playing: ${track.title}") },
                onMoreClick = { track -> showToast("Options for ${track.title}") }
            )
        }
    }

    private fun setupClickActions() {
        binding.btnCloud.setOnClickListener {
            showToast("Cloud Library Synced")
        }
        binding.btnSettings.setOnClickListener {
            showToast("Settings")
        }
        binding.btnQuickPicksMore.setOnClickListener {
            showToast("All Quick Picks")
        }
        binding.btnShuffleMix.setOnClickListener {
            showToast("Shuffling Today's Mix")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

data class MusicTrack(
    val id: String,
    val title: String,
    val artists: String,
    @DrawableRes val coverRes: Int
)

class QuickPickAdapter(
    private val items: List<MusicTrack>,
    private val onItemClick: (MusicTrack) -> Unit
) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

    inner class QuickPickViewHolder(
        private val binding: ItemQuickPickBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MusicTrack) {
            binding.ivCover.setImageResource(item.coverRes)
            binding.tvTitle.text = item.title
            binding.tvArtists.text = item.artists
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickPickViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemQuickPickBinding.inflate(inflater, parent, false)
        return QuickPickViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}

class DailyTrackAdapter(
    private val items: List<MusicTrack>,
    private val onTrackClick: (MusicTrack) -> Unit,
    private val onMoreClick: (MusicTrack) -> Unit
) : RecyclerView.Adapter<DailyTrackAdapter.DailyTrackViewHolder>() {

    inner class DailyTrackViewHolder(
        private val binding: ItemDailyTrackBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MusicTrack) {
            binding.ivTrackCover.setImageResource(item.coverRes)
            binding.tvTrackTitle.text = item.title
            binding.tvTrackArtists.text = item.artists
            binding.root.setOnClickListener { onTrackClick(item) }
            binding.btnTrackMore.setOnClickListener { onMoreClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyTrackViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemDailyTrackBinding.inflate(inflater, parent, false)
        return DailyTrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DailyTrackViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
