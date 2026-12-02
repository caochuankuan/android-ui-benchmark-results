package com.example.equalizer

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemEqBandBinding
import com.example.equalizer.databinding.ItemPresetBinding
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val bands = listOf(
        EqBand("31Hz", -1),
        EqBand("62Hz", 2),
        EqBand("125Hz", 4),
        EqBand("250Hz", 5),
        EqBand("500Hz", 5)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        window.statusBarColor = ContextCompat.getColor(this, R.color.screen_top)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupPresets()
        setupBands()
        setupEffects()

        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupPresets() {
        val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSIC")
        val presetAdapter = PresetAdapter(
            items = presets,
            selectedPosition = 2,
            onPresetClick = { preset ->
                binding.tvPopBadge.text = preset
            }
        )

        binding.rvPresets.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = presetAdapter
            itemAnimator = null
            setHasFixedSize(true)
        }
    }

    private fun setupBands() {
        val bandBindings = mutableListOf<ItemEqBandBinding>()
        for (index in 0 until binding.bandContainer.childCount) {
            bandBindings.add(
                ItemEqBandBinding.bind(binding.bandContainer.getChildAt(index))
            )
        }

        val density = resources.displayMetrics.density
        val thumbSize = 26f * density

        bands.forEachIndexed { index, band ->
            val bandBinding = bandBindings[index]
            bandBinding.tvFrequency.text = band.frequency
            bandBinding.tvValue.text = if (band.value > 0) {
                "+${band.value}"
            } else {
                band.value.toString()
            }

            bandBinding.sliderContainer.post {
                val trackHeight = bandBinding.sliderContainer.height
                if (trackHeight == 0) {
                    return@post
                }

                val fraction = ((band.value + 12f) / 24f).coerceIn(0f, 1f)
                val thumbTravel = (trackHeight - thumbSize).coerceAtLeast(0f)
                val thumbTop = ((1f - fraction) * thumbTravel).roundToInt()

                bandBinding.ivThumb.updateLayoutParams<FrameLayout.LayoutParams> {
                    topMargin = thumbTop
                }

                bandBinding.viewFill.updateLayoutParams<FrameLayout.LayoutParams> {
                    height = trackHeight - thumbTop
                }
            }
        }
    }

    private fun setupEffects() {
        val effects = mutableListOf(
            EffectState(
                title = "Bass Boost",
                percent = 29,
                enabled = true,
                showWave = true
            ),
            EffectState(
                title = "Virtualizer",
                percent = 0,
                enabled = false,
                showWave = false
            ),
            EffectState(
                title = "Loudness",
                percent = 0,
                enabled = false,
                showWave = false
            )
        )

        binding.rvEffects.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = EffectAdapter(effects)
            itemAnimator = null
            setHasFixedSize(true)
        }
    }
}

private class PresetAdapter(
    private val items: List<String>,
    private var selectedPosition: Int,
    private val onPresetClick: (String) -> Unit
) : RecyclerView.Adapter<PresetAdapter.PresetViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresetViewHolder {
        val itemBinding = ItemPresetBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PresetViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: PresetViewHolder, position: Int) {
        val isSelected = position == selectedPosition
        val density = holder.itemView.resources.displayMetrics.density
        val horizontalPadding = ((if (isSelected) 16 else 8) * density).roundToInt()

        holder.binding.tvPreset.apply {
            text = items[position]
            setPadding(horizontalPadding, 0, horizontalPadding, 0)
            gravity = if (isSelected) {
                Gravity.CENTER
            } else {
                Gravity.START or Gravity.CENTER_VERTICAL
            }
            setTextColor(
                ContextCompat.getColor(
                    context,
                    if (isSelected) R.color.white else R.color.preset_text
                )
            )
            setTypeface(
                Typeface.DEFAULT,
                if (isSelected) Typeface.BOLD else Typeface.NORMAL
            )
            background = if (isSelected) {
                ContextCompat.getDrawable(context, R.drawable.bg_preset_selected)
            } else {
                null
            }
            setOnClickListener {
                val adapterPosition = holder.bindingAdapterPosition
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    val previousPosition = selectedPosition
                    selectedPosition = adapterPosition
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)
                    onPresetClick(items[adapterPosition])
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    private class PresetViewHolder(
        val binding: ItemPresetBinding
    ) : RecyclerView.ViewHolder(binding.root)
}

private class EffectAdapter(
    private val items: MutableList<EffectState>
) : RecyclerView.Adapter<EffectAdapter.EffectViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EffectViewHolder {
        val itemBinding = ItemEffectBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EffectViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: EffectViewHolder, position: Int) {
        val effect = items[position]
        val density = holder.itemView.resources.displayMetrics.density

        holder.binding.tvEffectName.text = effect.title
        holder.binding.tvPercent.text = "${effect.percent}%"
        holder.binding.ivWave.isVisible = effect.showWave

        holder.binding.ivToggle.setImageResource(
            if (effect.enabled) R.drawable.toggle_on else R.drawable.toggle_off
        )
        holder.binding.ivToggle.contentDescription = "${effect.title} switch"

        holder.binding.viewDot.background = ContextCompat.getDrawable(
            holder.itemView.context,
            if (effect.percent > 0) {
                R.drawable.dot_effect_active
            } else {
                R.drawable.dot_effect_idle
            }
        )

        val clampedPercent = effect.percent.coerceIn(0, 100)
        val angle = Math.toRadians(135.0 + 270.0 * clampedPercent / 100.0)
        val center = 52f * density
        val radius = 43.2f * density
        val dotRadius = 4.5f * density
        val dotCenterX = center + radius * cos(angle).toFloat()
        val dotCenterY = center + radius * sin(angle).toFloat()

        holder.binding.viewDot.updateLayoutParams<FrameLayout.LayoutParams> {
            leftMargin = (dotCenterX - dotRadius).roundToInt()
            topMargin = (dotCenterY - dotRadius).roundToInt()
        }

        holder.binding.ivToggle.setOnClickListener {
            val adapterPosition = holder.bindingAdapterPosition
            if (adapterPosition != RecyclerView.NO_POSITION) {
                val currentEffect = items[adapterPosition]
                currentEffect.enabled = !currentEffect.enabled
                notifyItemChanged(adapterPosition)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    private class EffectViewHolder(
        val binding: ItemEffectBinding
    ) : RecyclerView.ViewHolder(binding.root)
}

private data class EqBand(
    val frequency: String,
    val value: Int
)

private data class EffectState(
    val title: String,
    val percent: Int,
    var enabled: Boolean,
    val showWave: Boolean
