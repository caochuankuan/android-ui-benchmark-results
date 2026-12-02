package com.example.pixelmusic

import android.graphics.Color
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
import com.example.pixelmusic.databinding.ItemDailyMixTrackBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

data class MusicItem(
    val id: String,
    val title: String,
    val artist: String,
    @DrawableRes val coverRes: Int
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupStatusBar()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTopBarActions()
        setupQuickPicks()
        setupYourMixActions()
        setupDailyMixList()
    }

    private fun setupStatusBar() {
        window.statusBarColor = Color.parseColor("#FAF8F0")
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
    }

    private fun setupTopBarActions() {
        binding.pillBrand.setOnClickListener {
            showToast("PixelMusic")
        }
        binding.btnCloud.setOnClickListener {
            showToast("Cloud Library")
        }
        binding.btnSettings.setOnClickListener {
            showToast("Settings")
        }
    }

    private fun setupQuickPicks() {
        val quickPicksData = listOf(
            MusicItem(
                id = "qp_1",
                title = "Jind Mahi (Remix)",
                artist = "Mastane, Raaginder, Diljit",
                coverRes = R.drawable.cover_jind_mahi
            ),
            MusicItem(
                id = "qp_2",
                title = "Zikar",
                artist = "Rito Riba, Saaheal",
                coverRes = R.drawable.cover_zikar
            ),
            MusicItem(
                id = "qp_3",
                title = "Mangda Waqt",
                artist = "Talwiinder, Kiddaan",
                coverRes = R.drawable.cover_mangda
            ),
            MusicItem(
                id = "qp_4",
                title = "Street Dreams",
                artist = "DIVINE, Karan Aujla",
                coverRes = R.drawable.cover_street_dreams
            )
        )

        binding.rvQuickPicks.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvQuickPicks.adapter = QuickPickAdapter(quickPicksData) { item ->
            showToast("Playing ${item.title}")
        }

        binding.btnQuickPicksMore.setOnClickListener {
            showToast("All Quick Picks")
        }
    }

    private fun setupYourMixActions() {
        binding.btnShuffleMix.setOnClickListener {
            showToast("Shuffling Today's Mix")
        }
    }

    private fun setupDailyMixList() {
        val dailyMixData = listOf(
            MusicItem(
                id = "dm_1",
                title = "Attach",
                artist = "Sidhu Moose Wala, Steel Banglez, Fredo",
                coverRes = R.drawable.cover_attach
            ),
            MusicItem(
                id = "dm_2",
                title = "100 Million",
                artist = "DIVINE, Karan Aujla",
                coverRes = R.drawable.cover_street_dreams
            ),
            MusicItem(
                id = "dm_3",
                title = "Zikar",
                artist = "Rito Riba, Saaheal",
                coverRes = R.drawable.cover_zikar
            )
        )

        binding.rvDailyMix.layoutManager = LinearLayoutManager(this)
        binding.rvDailyMix.adapter = DailyMixAdapter(
            items = dailyMixData,
            onItemClick = { item -> showToast("Playing ${item.title}") },
            onMoreClick = { item -> showToast("Options for ${item.title}") }
        )
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private class QuickPickAdapter(
        private val items: List<MusicItem>,
        private val onItemClick: (MusicItem) -> Unit
    ) : RecyclerView.Adapter<QuickPickAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemQuickPickBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemQuickPickBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            with(holder.binding) {
                ivCover.setImageResource(item.coverRes)
                tvTitle.text = item.title
                tvArtist.text = item.artist
                root.setOnClickListener { onItemClick(item) }
            }
        }

        override fun getItemCount(): Int = items.size
    }

    private class DailyMixAdapter(
        private val items: List<MusicItem>,
        private val onItemClick: (MusicItem) -> Unit,
        private val onMoreClick: (MusicItem) -> Unit
    ) : RecyclerView.Adapter<DailyMixAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemDailyMixTrackBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemDailyMixTrackBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            with(holder.binding) {
                ivTrackCover.setImageResource(item.coverRes)
                tvTrackTitle.text = item.title
                tvTrackArtist.text = item.artist
                root.setOnClickListener { onItemClick(item) }
                btnMore.setOnClickListener { onMoreClick(item) }
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
