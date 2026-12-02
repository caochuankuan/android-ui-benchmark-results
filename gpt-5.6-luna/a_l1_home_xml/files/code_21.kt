package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemDailyMixBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = getColor(R.color.background_cream)
        window.navigationBarColor = getColor(R.color.background_cream)
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        setupQuickPicks()
        setupDailyMix()
    }

    private fun setupQuickPicks() {
        val quickPicks = listOf(
            QuickPick(
                title = "Jind Mahi (Remix)",
                subtitle = "Mastane, Raaginder,...",
                imageRes = R.drawable.bg_cover_1
            ),
            QuickPick(
                title = "Zikar",
                subtitle = "Rito Riba, Saaheal",
                imageRes = R.drawable.bg_cover_2
            ),
            QuickPick(
                title = "Mangda Wa",
                subtitle = "Talwiinder, K...",
                imageRes = R.drawable.bg_cover_3
            ),
            QuickPick(
                title = "Midnight Ride",
                subtitle = "Various Artists",
                imageRes = R.drawable.bg_cover_1
            )
        )

        binding.quickPicksRecycler.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(quickPicks)
            setHasFixedSize(true)
        }
    }

    private fun setupDailyMix() {
        val dailyMixSongs = listOf(
            DailyMixSong(
                title = "Attach",
                subtitle = "Sidhu Moose Wala, Steel Bangl...",
                imageRes = R.drawable.bg_daily_cover
            ),
            DailyMixSong(
                title = "295",
                subtitle = "Sidhu Moose Wala",
                imageRes = R.drawable.bg_cover_2
            )
        )

        binding.dailyMixRecycler.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
            adapter = DailyMixAdapter(dailyMixSongs)
            setHasFixedSize(true)
        }
    }

    data class QuickPick(
        val title: String,
        val subtitle: String,
        val imageRes: Int
    )

    data class DailyMixSong(
        val title: String,
        val subtitle: String,
        val imageRes: Int
    )

    private class QuickPickAdapter(
        private val items: List<QuickPick>
    ) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): QuickPickViewHolder {
            val binding = ItemQuickPickBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return QuickPickViewHolder(binding)
        }

        override fun onBindViewHolder(
            holder: QuickPickViewHolder,
            position: Int
        ) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        class QuickPickViewHolder(
            private val binding: ItemQuickPickBinding
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(item: QuickPick) {
                binding.coverImage.setImageResource(item.imageRes)
                binding.titleText.text = item.title
                binding.subtitleText.text = item.subtitle
            }
        }
    }

    private class DailyMixAdapter(
        private val items: List<DailyMixSong>
    ) : RecyclerView.Adapter<DailyMixAdapter.DailyMixViewHolder>() {

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): DailyMixViewHolder {
            val binding = ItemDailyMixBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return DailyMixViewHolder(binding)
        }

        override fun onBindViewHolder(
            holder: DailyMixViewHolder,
            position: Int
        ) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        class DailyMixViewHolder(
            private val binding: ItemDailyMixBinding
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(item: DailyMixSong) {
                binding.songImage.setImageResource(item.imageRes)
                binding.songTitle.text = item.title
                binding.songSubtitle.text = item.subtitle
            }
        }
    }
}
