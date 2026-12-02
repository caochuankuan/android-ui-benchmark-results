package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

data class QuickPick(
    val title: String,
    val artist: String,
    val coverRes: Int
)

class QuickPickAdapter(private val items: List<QuickPick>) :
    RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

    inner class QuickPickViewHolder(val binding: ItemQuickPickBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickPickViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemQuickPickBinding.inflate(inflater, parent, false)
        return QuickPickViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickPickViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            ivAlbum.setImageResource(item.coverRes)
            tvTitle.text = item.title
            tvArtist.text = item.artist
        }
    }

    override fun getItemCount(): Int = items.size
}

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_dark)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupQuickPicks()
    }

    private fun setupQuickPicks() {
        val mockData = listOf(
            QuickPick(
                title = "Jind Mahi (Rem...",
                artist = "Mastane, Raagin...",
                coverRes = R.drawable.mock_jind
            ),
            QuickPick(
                title = "Zikar",
                artist = "Rito Riba, Saaheal",
                coverRes = R.drawable.mock_zikar
            ),
            QuickPick(
                title = "Mangda W...",
                artist = "Talwiinder, Ki...",
                coverRes = R.drawable.mock_mangda
            ),
            QuickPick(
                title = "Dil Nu",
                artist = "AP Dhillon, Gur...",
                coverRes = R.drawable.mock_attach
            )
        )

        binding.rvQuickPicks.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = QuickPickAdapter(mockData)
            isNestedScrollingEnabled = false
            setHasFixedSize(true)
        }
    }
}
