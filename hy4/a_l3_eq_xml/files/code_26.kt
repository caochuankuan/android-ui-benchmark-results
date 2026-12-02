package com.example.equalizer

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemSliderBinding
import com.example.equalizer.databinding.ItemTabBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTabs()
        setupSliders()
        setupEffects()
    }

    private fun setupTabs() {
        val tabs = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSIC")
        binding.rvTabs.adapter = TabAdapter(tabs, selectedIndex = 2)
    }

    private fun setupSliders() {
        // 增益范围映射 -10 ~ +10，与设计图 -1 / +2 / +4 / +5 / +5 进度完全吻合
        val sliders = listOf(
            SliderData(-1, "31Hz"),
            SliderData(2, "62Hz"),
            SliderData(4, "125Hz"),
            SliderData(5, "250Hz"),
            SliderData(5, "500Hz")
        )
        binding.rvSliders.adapter = SliderAdapter(sliders)
    }

    private fun setupEffects() {
        val effects = listOf(
            EffectData("Bass Boost", 29, enabled = true, isBass = true),
            EffectData("Virtualizer", 0, enabled = false, isBass = false),
            EffectData("Loudness", 0, enabled = false, isBass = false)
        )
        binding.rvEffects.adapter = EffectAdapter(effects)
    }

    // ---------------- Data Classes ----------------
    data class SliderData(val gain: Int, val freq: String)
    data class EffectData(val name: String, val percent: Int, val enabled: Boolean, val isBass: Boolean)

    // ---------------- Adapters ----------------
    inner class TabAdapter(
        private val items: List<String>,
        private val selectedIndex: Int
    ) : RecyclerView.Adapter<TabAdapter.TabVH>() {

        inner class TabVH(val vb: ItemTabBinding) : RecyclerView.ViewHolder(vb.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TabVH {
            return TabVH(ItemTabBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun onBindViewHolder(holder: TabVH, position: Int) {
            val isSelected = position == selectedIndex
            with(holder.vb.tvTab) {
                text = items[position]
                background = ContextCompat.getDrawable(
                    context,
                    if (isSelected) R.drawable.bg_tab_selected else R.drawable.bg_tab_default
                )
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (isSelected) R.color.white else R.color.text_dark
                    )
                )
            }
        }

        override fun getItemCount() = items.size
    }

    inner class SliderAdapter(
        private val items: List<SliderData>
    ) : RecyclerView.Adapter<SliderAdapter.SliderVH>() {

        inner class SliderVH(val vb: ItemSliderBinding) : RecyclerView.ViewHolder(vb.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderVH {
            return SliderVH(ItemSliderBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun onBindViewHolder(holder: SliderVH, position: Int) {
            val data = items[position]
            with(holder.vb) {
                tvGain.text = if (data.gain > 0) "+${data.gain}" else data.gain.toString()
                tvFreq.text = data.freq

                // 轨道总高 180dp，Thumb 24dp
                val trackH = 180.dp
                val thumbH = 24.dp
                val minP = thumbH / 2f
                val maxP = trackH - thumbH / 2f

                // 将 -10 ~ +10 线性映射至进度高度
                val ratio = (data.gain + 10) / 20f
                val progressH = minP + ratio * (maxP - minP)

                viewProgress.updateLayoutParams<FrameLayout.LayoutParams> {
                    height = progressH.toInt()
                }
                ivThumb.updateLayoutParams<FrameLayout.LayoutParams> {
                    bottomMargin = (progressH - thumbH / 2f).toInt()
                }
            }
        }

        override fun getItemCount() = items.size
    }

    inner class EffectAdapter(
        private val items: List<EffectData>
    ) : RecyclerView.Adapter<EffectAdapter.EffectVH>() {

        inner class EffectVH(val vb: ItemEffectBinding) : RecyclerView.ViewHolder(vb.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EffectVH {
            return EffectVH(ItemEffectBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun onBindViewHolder(holder: EffectVH, position: Int) {
            val data = items[position]
            with(holder.vb) {
                tvPercent.text = "${data.percent}%"
                tvName.text = data.name
                switchEffect.isChecked = data.enabled

                // 29% 且有低音增强时展示紫色波浪，0% 时展示左下角黑色指示点
                val showWave = data.isBass && data.percent > 0
                ivWave.isVisible = showWave
                ivDot.isVisible = !showWave
            }
        }

        override fun getItemCount() = items.size
    }
}
