package com.example.pixelmusic

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val quickPicks = listOf(
        QuickPick(
            title = "Jind Mahi (Remastered)",
            artists = "Mastane, Raaginder",
            coverRes = R.drawable.cover_jind_mahi
        ),
        QuickPick(
            title = "Zikar",
            artists = "Rito Riba, Saaheal",
            coverRes = R.drawable.cover_zikar,
            accentStroke = true
        ),
        QuickPick(
            title = "Mangda Wangu",
            artists = "Talwiinder, Kid Pest",
            coverRes = R.drawable.cover_mangda
        ),
        QuickPick(
            title = "Golden Hour",
            artists = "Mastane, Raaginder",
            coverRes = R.drawable.cover_jind_mahi
        ),
        QuickPick(
            title = "Afterglow",
            artists = "Rito Riba",
            coverRes = R.drawable.cover_zikar
        ),
        QuickPick(
            title = "Midnight Stories",
            artists = "Talwiinder",
            coverRes = R.drawable.cover_mangda
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        applySystemBars()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupQuickPicks()
        setupNowPlaying()
        setupClickListeners()
    }

    @Suppress("DEPRECATION")
    @SuppressLint("InlinedApi")
    private fun applySystemBars() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.screen_background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.screen_background)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }

    private fun setupQuickPicks() {
        binding.quickPicksList.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(quickPicks) { quickPick ->
                showMessage("Playing ${quickPick.title}")
            }
            setHasFixedSize(false)
            isNestedScrollingEnabled = false
        }
    }

    private fun setupNowPlaying() {
        binding.songCover.setImageResource(R.drawable.cover_attach)
        binding.songTitle.text = "Attach"
        binding.songArtists.text = "Sidhu Moose Wala, Steel Banglez"
    }

    private fun setupClickListeners() {
        binding.cloudButton.setOnClickListener {
            showMessage("Cloud library")
        }

        binding.settingsButton.setOnClickListener {
            showMessage("Settings")
        }

        binding.quickArrowButton.setOnClickListener {
            showMessage("Quick Picks")
        }

        binding.mixFab.setOnClickListener {
            showMessage("Your Mix is shuffled")
        }

        binding.dailyMixCard.setOnClickListener {
            showMessage("Playing Daily Mix")
        }

        binding.songRow.setOnClickListener {
            showMessage("Playing Attach")
        }

        binding.moreSongButton.setOnClickListener {
            showMessage("Song options")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    data class QuickPick(
        val title: String,
        val artists: String,
        @DrawableRes val coverRes: Int,
        val accentStroke: Boolean = false
    )

    class QuickPickAdapter(
        private val items: List<QuickPick>,
        private val onItemClick: (QuickPick) -> Unit
    ) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickPickViewHolder {
            val itemBinding = ItemQuickPickBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return QuickPickViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class QuickPickViewHolder(
            private val itemBinding: ItemQuickPickBinding
        ) : RecyclerView.ViewHolder(itemBinding.root) {

            fun bind(item: QuickPick) {
                itemBinding.coverImage.setImageResource(item.coverRes)
                itemBinding.titleText.text = item.title
                itemBinding.artistsText.text = item.artists
                itemBinding.coverStroke.visibility = if (item.accentStroke) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
                itemBinding.root.setOnClickListener {
                    onItemClick(item)
                }
            }
        }
    }
}
