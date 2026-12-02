package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemMixTrackBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = getColor(R.color.page_background)
        window.navigationBarColor = getColor(R.color.page_background)
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val quickPicks = listOf(
            QuickPick(
                title = "Jind Mahi (Remix)",
                artist = "Mastane, Raaginder, ...",
                artworkText = "JIND\nMAHI",
                artworkBackground = R.drawable.bg_cover_one
            ),
            QuickPick(
                title = "Zikar",
                artist = "Rito Riba, Saaheal",
                artworkText = "ज़िक्र",
                artworkBackground = R.drawable.bg_cover_two
            ),
            QuickPick(
                title = "Mangwa Wala",
                artist = "Talwiinder, Kid...",
                artworkText = "MANGWA\nWALA",
                artworkBackground = R.drawable.bg_cover_three
            ),
            QuickPick(
                title = "Softly",
                artist = "Karan Aujla",
                artworkText = "SOFTLY",
                artworkBackground = R.drawable.bg_cover_one
            )
        )

        val dailyMix = listOf(
            MixTrack(
                title = "Attach",
                artist = "Sidhu Moose Wala, Steel Banglez",
                artworkText = "ATTACH",
                artworkBackground = R.drawable.bg_cover_two
            ),
            MixTrack(
                title = "Zikar",
                artist = "Rito Riba, Saaheal",
                artworkText = "ज़िक्र",
                artworkBackground = R.drawable.bg_cover_one
            ),
            MixTrack(
                title = "Mangwa Wala",
                artist = "Talwiinder, Kidjaywest",
                artworkText = "MW",
                artworkBackground = R.drawable.bg_cover_three
            )
        )

        binding.quickPicksList.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(quickPicks) { title ->
                showMessage(title)
            }
        }

        binding.dailyMixList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            isNestedScrollingEnabled = false
            adapter = MixTrackAdapter(dailyMix) { title ->
                showMessage(title)
            }
        }

        binding.quickPicksMore.setOnClickListener {
            binding.quickPicksList.smoothScrollBy(180, 0)
        }
        binding.shuffleButton.setOnClickListener {
            showMessage(dailyMix.random().title)
        }
        binding.cloudButton.setOnClickListener {
            showMessage("云端音乐")
        }
        binding.settingsButton.setOnClickListener {
            showMessage("设置")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

private data class QuickPick(
    val title: String,
    val artist: String,
    val artworkText: String,
    val artworkBackground: Int
)

private data class MixTrack(
    val title: String,
    val artist: String,
    val artworkText: String,
    val artworkBackground: Int
)

private class QuickPickAdapter(
    private val items: List<QuickPick>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<QuickPickAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemQuickPickBinding) :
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
        holder.binding.apply {
            title.text = item.title
            artist.text = item.artist
            coverArtText.text = item.artworkText
            cover.setBackgroundResource(item.artworkBackground)
            root.setOnClickListener { onClick(item.title) }
        }
    }

    override fun getItemCount(): Int = items.size
}

private class MixTrackAdapter(
    private val items: List<MixTrack>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<MixTrackAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemMixTrackBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMixTrackBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            trackTitle.text = item.title
            trackArtist.text = item.artist
            trackArtwork.text = item.artworkText
            trackArtwork.setBackgroundResource(item.artworkBackground)
            root.setOnClickListener { onClick(item.title) }
            trackMenu.setOnClickListener { onClick(item.title) }
        }
    }

    override fun getItemCount(): Int = items.size
}
