package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding

data class QuickPick(
    val title: String,
    val subtitle: String
)

class QuickPickAdapter(private val items: List<QuickPick>) :
    RecyclerView.Adapter<QuickPickAdapter.VH>() {

    class VH(val binding: ItemQuickPickBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemQuickPickBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.tvTitle.text = item.title
        holder.binding.tvSubtitle.text = item.subtitle
    }
}

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val picks = listOf(
            QuickPick("Jind Mahi (Rem...", "Mastane, Raaginder,..."),
            QuickPick("Zikar", "Rito Riba, Saheal"),
            QuickPick("Mangna Wa", "Talwinder, Kidd")
        )
        binding.rvQuickPicks.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity, RecyclerView.HORIZONTAL, false
            )
            adapter = QuickPickAdapter(picks)
        }
    }
}
