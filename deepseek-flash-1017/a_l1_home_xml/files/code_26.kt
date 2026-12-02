package com.example.pixelmusic

import android.os.Bundle
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import com.example.pixelmusic.databinding.ItemTrackBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val quickPicks = listOf(
        QuickPick(
            coverRes = R.drawable.cover_jind_mahi,
            title = "Jind Mahi (Remix)",
            subtitle = "Mastane, Raaginder, Harnoor"
        ),
        QuickPick(
            coverRes = R.drawable.cover_zikar,
            title = "Zikar",
            subtitle = "Rito Riba, Saaheal"
        ),
        QuickPick(
            coverRes = R.drawable.cover_mangda,
            title = "Mangda W",
            subtitle = "Talwinder, Kidd"
        ),
        QuickPick(
            coverRes = R.drawable.cover_attach,
            title = "Attach",
            subtitle = "Sidhu Moose Wala, Steel Bangle"
        )
    )

    private val tracks = listOf(
        Track(
            coverRes = R.drawable.cover_attach,
            title = "Attach",
            subtitle = "Sidhu Moose Wala, Steel Bangle"
        ),
        Track(
            coverRes = R.drawable.cover_jind_mahi,
            title = "Jind Mahi (Remix)",
            subtitle = "Mastane, Raaginder, Harnoor"
        ),
        Track(
            coverRes = R.drawable.cover_zikar,
            title = "Zikar",
            subtitle = "Rito Riba, Saaheal"
        ),
        Track(
            coverRes = R.drawable.cover_mangda,
            title = "Mangda W",
            subtitle = "Talwinder, Kidd"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configureSystemBars()
        setupQuickPicks()
        setupTracks()
    }

    private fun configureSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = ContextCompat.getColor(this, R.color.screen_bg)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.screen_bg)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
    }

    private fun setupQuickPicks() {
        binding.rvQuickPicks.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(quickPicks)
            setHasFixedSize(true)
            itemAnimator = null
        }
    }

    private fun setupTracks() {
        binding.rvTracks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = TrackAdapter(tracks)
            isNestedScrollingEnabled = false
            itemAnimator = null
        }
    }
}

private data class QuickPick(
    @DrawableRes val coverRes: Int,
    val title: String,
    val subtitle: String
)

private data class Track(
    @DrawableRes val coverRes: Int,
    val title: String,
    val subtitle: String
)

private class QuickPickAdapter(
    private val items: List<QuickPick>
) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): QuickPickViewHolder {
        val binding = ItemQuickPickBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuickPickViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class QuickPickViewHolder(
        private val binding: ItemQuickPickBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: QuickPick) {
            binding.ivCover.setImageResource(item.coverRes)
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = item.subtitle
        }
    }
}

private class TrackAdapter(
    private val items: List<Track>
) : RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): TrackViewHolder {
        val binding = ItemTrackBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class TrackViewHolder(
        private val binding: ItemTrackBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Track) {
            binding.ivCover.setImageResource(item.coverRes)
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = item.subtitle
        }
    }
}
