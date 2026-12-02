package com.example.equalizer

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemEffectCardBinding
import com.example.equalizer.databinding.ItemEqBandBinding
import com.example.equalizer.databinding.ItemPresetChipBinding
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var isPowerOn: Boolean = true
    private var currentPresetIndex: Int = 2 // 默认选中 POP
    private var currentBandPage: Int = 0    // 0: 31Hz-500Hz, 1: 1kHz-16kHz

    private val presets = listOf(
        EqPreset("FLAT", intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
        EqPreset("ROCK", intArrayOf(4, 3, -1, -2, 1, 3, 4, 4, 3, 2)),
        EqPreset("POP", intArrayOf(-1, 2, 4, 5, 5, 3, 1, -1, 0, 2)),
        EqPreset("HIP HOP", intArrayOf(5, 4, 2, 0, -1, -1, 1, 2, 3, 4)),
        EqPreset("JAZZ", intArrayOf(2, 1, 2, 3, -1, -1, 0, 2, 3, 2)),
        EqPreset("CLASSICAL", intArrayOf(3, 2, 1, 0, 0, 0, -1, -2, -2, -3))
    )

    private val allFrequencies = listOf(
        "31Hz", "62Hz", "125Hz", "250Hz", "500Hz",
        "1kHz", "2kHz", "4kHz", "8kHz", "16kHz"
    )

    private val currentBands: MutableList<EqBandItem> = mutableListOf()

    private val effects = mutableListOf(
        AudioEffectItem("Bass Boost", progress = 29, isEnabled = true),
        AudioEffectItem("Virtualizer", progress = 0, isEnabled = false),
        AudioEffectItem("Loudness", progress = 0, isEnabled = false),
        AudioEffectItem("Reverb", progress = 15, isEnabled = false)
    )

    private lateinit var presetAdapter: PresetAdapter
    private lateinit var eqBandAdapter: EqBandAdapter
    private lateinit var effectAdapter: EffectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBar()
        loadPresetBands(currentPresetIndex)
        setupTopBar()
        setupPresetsRecycler()
        setupEqBandsRecycler()
        setupPageIndicator()
        setupEffectsRecycler()
    }

    private fun setupStatusBar() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_top_bar)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
    }

    private fun setupTopBar() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnWaveform.setOnClickListener {
            Toast.makeText(this, "Visualizer mode toggled", Toast.LENGTH_SHORT).show()
        }

        binding.btnPower.setOnClickListener {
            isPowerOn = !isPowerOn
            updatePowerState()
        }
    }

    private fun updatePowerState() {
        binding.btnPower.setBackgroundResource(
            if (isPowerOn) R.drawable.bg_circle_purple else R.drawable.bg_circle_light
        )
        binding.btnPower.setColorFilter(
            ContextCompat.getColor(this, if (isPowerOn) R.color.white else R.color.text_primary)
        )
        binding.cardEqualizer.alpha = if (isPowerOn) 1f else 0.55f
        eqBandAdapter.setControlsEnabled(isPowerOn)
    }

    private fun setupPresetsRecycler() {
        presetAdapter = PresetAdapter(
            items = presets,
            selectedPosition = currentPresetIndex
        ) { position ->
            if (currentPresetIndex != position) {
                val previous = currentPresetIndex
                currentPresetIndex = position
                presetAdapter.updateSelected(previous, currentPresetIndex)
                loadPresetBands(currentPresetIndex)
                binding.tvCurrentPreset.text = presets[currentPresetIndex].name
                eqBandAdapter.submitBands(getVisiblePageBands())
            }
        }
        binding.rvPresets.adapter = presetAdapter
        binding.tvCurrentPreset.text = presets[currentPresetIndex].name
    }

    private fun setupEqBandsRecycler() {
        eqBandAdapter = EqBandAdapter(
            bands = getVisiblePageBands(),
            controlsEnabled = isPowerOn
        ) { localIndex, newValue ->
            val globalIndex = currentBandPage * 5 + localIndex
            if (globalIndex in currentBands.indices) {
                currentBands[globalIndex] = currentBands[globalIndex].copy(gainDb = newValue)
            }
        }
        binding.rvEqBands.adapter = eqBandAdapter
    }

    private fun setupPageIndicator() {
        binding.pageIndicatorContainer.setOnClickListener {
            currentBandPage = if (currentBandPage == 0) 1 else 0
            updatePageDots()
            eqBandAdapter.submitBands(getVisiblePageBands())
        }
        updatePageDots()
    }

    private fun updatePageDots() {
        val density = resources.displayMetrics.density
        val activeSize = (9f * density).roundToInt()
        val inactiveSize = (8f * density).roundToInt()

        binding.dotPage1.setBackgroundResource(
            if (currentBandPage == 0) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
        )
        binding.dotPage1.layoutParams = binding.dotPage1.layoutParams.apply {
            width = if (currentBandPage == 0) activeSize else inactiveSize
            height = if (currentBandPage == 0) activeSize else inactiveSize
        }

        binding.dotPage2.setBackgroundResource(
            if (currentBandPage == 1) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
        )
        binding.dotPage2.layoutParams = binding.dotPage2.layoutParams.apply {
            width = if (currentBandPage == 1) activeSize else inactiveSize
            height = if (currentBandPage == 1) activeSize else inactiveSize
        }
    }

    private fun setupEffectsRecycler() {
        effectAdapter = EffectAdapter(
            items = effects,
            onToggle = { position ->
                val item = effects[position]
                val nextEnabled = !item.isEnabled
                val nextProgress = if (nextEnabled && item.progress == 0) 30 else item.progress
                effects[position] = item.copy(isEnabled = nextEnabled, progress = nextProgress)
                effectAdapter.notifyItemChanged(position)
            },
            onProgressChanged = { position, newProgress ->
                effects[position] = effects[position].copy(progress = newProgress)
            }
        )
        binding.rvEffects.adapter = effectAdapter
    }

    private fun loadPresetBands(presetIndex: Int) {
        val gains = presets[presetIndex].gains
        currentBands.clear()
        for (i in allFrequencies.indices) {
            currentBands.add(EqBandItem(allFrequencies[i], gains[i]))
        }
    }

    private fun getVisiblePageBands(): List<EqBandItem> {
        val start = currentBandPage * 5
        return currentBands.subList(start, start + 5).toList()
    }

    data class EqPreset(
        val name: String,
        val gains: IntArray
    )

    data class EqBandItem(
        val frequency: String,
        val gainDb: Int
    )

    data class AudioEffectItem(
        val title: String,
        val progress: Int,
        val isEnabled: Boolean
    )

    private class PresetAdapter(
        private val items: List<EqPreset>,
        private var selectedPosition: Int,
        private val onClick: (Int) -> Unit
    ) : RecyclerView.Adapter<PresetAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemPresetChipBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemPresetChipBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val preset = items[position]
            val isSelected = position == selectedPosition
            val context = holder.itemView.context

            holder.binding.tvPresetName.apply {
                text = preset.name
                setBackgroundResource(
                    if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
                )
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (isSelected) R.color.white else R.color.text_primary
                    )
                )
                setTypeface(
                    Typeface.create("sans-serif-medium", Typeface.NORMAL),
                    if (isSelected) Typeface.BOLD else Typeface.NORMAL
                )
                setOnClickListener {
                    val adapterPos = holder.bindingAdapterPosition
                    if (adapterPos != RecyclerView.NO_POSITION) {
                        onClick(adapterPos)
                    }
                }
            }
        }

        override fun getItemCount(): Int = items.size

        fun updateSelected(oldPos: Int, newPos: Int) {
            selectedPosition = newPos
            notifyItemChanged(oldPos)
            notifyItemChanged(newPos)
        }
    }

    private class EqBandAdapter(
        bands: List<EqBandItem>,
        private var controlsEnabled: Boolean,
        private val onBandChanged: (Int, Int) -> Unit
    ) : RecyclerView.Adapter<EqBandAdapter.ViewHolder>() {

        private val data = bands.toMutableList()

        inner class ViewHolder(val binding: ItemEqBandBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemEqBandBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val band = data[position]
            holder.binding.tvFrequency.text = band.frequency
            holder.binding.tvDbValue.text = formatDb(band.gainDb)
            holder.binding.eqSlider.apply {
                isEnabled = controlsEnabled
                minValue = -10
                maxValue = 10
                value = band.gainDb
                onValueChangedListener = { newValue ->
                    val adapterPos = holder.bindingAdapterPosition
                    if (adapterPos != RecyclerView.NO_POSITION) {
                        data[adapterPos] = data[adapterPos].copy(gainDb = newValue)
                        holder.binding.tvDbValue.text = formatDb(newValue)
                        onBandChanged(adapterPos, newValue)
                    }
                }
            }
        }

        override fun getItemCount(): Int = data.size

        fun submitBands(newBands: List<EqBandItem>) {
            data.clear()
            data.addAll(newBands)
            notifyDataSetChanged()
        }

        fun setControlsEnabled(enabled: Boolean) {
            controlsEnabled = enabled
            notifyDataSetChanged()
        }

        private fun formatDb(value: Int): String = if (value > 0) "+$value" else value.toString()
    }

    private class EffectAdapter(
        private val items: List<AudioEffectItem>,
        private val onToggle: (Int) -> Unit,
        private val onProgressChanged: (Int, Int) -> Unit
    ) : RecyclerView.Adapter<EffectAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemEffectCardBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemEffectCardBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            val density = holder.itemView.resources.displayMetrics.density

            holder.binding.tvEffectTitle.text = item.title
            holder.binding.wavyKnob.apply {
                isActive = item.isEnabled
                progress = item.progress
                onProgressChangedListener = { newProgress ->
                    val adapterPos = holder.bindingAdapterPosition
                    if (adapterPos != RecyclerView.NO_POSITION) {
                        onProgressChanged(adapterPos, newProgress)
                    }
                }
            }

            // 更新自定义开关外观
            holder.binding.switchContainer.setBackgroundResource(
                if (item.isEnabled) R.drawable.bg_switch_track_on else R.drawable.bg_switch_track_off
            )
            holder.binding.switchThumb.setBackgroundResource(
                if (item.isEnabled) R.drawable.bg_switch_thumb_on else R.drawable.bg_switch_thumb_off
            )

            val thumbParams = holder.binding.switchThumb.layoutParams as FrameLayout.LayoutParams
            if (item.isEnabled) {
                val size = (18f * density).roundToInt()
                thumbParams.width = size
                thumbParams.height = size
                thumbParams.gravity = Gravity.CENTER_VERTICAL or Gravity.END
                thumbParams.marginStart = 0
                thumbParams.marginEnd = (3f * density).roundToInt()
            } else {
                val size = (12f * density).roundToInt()
                thumbParams.width = size
                thumbParams.height = size
                thumbParams.gravity = Gravity.CENTER_VERTICAL or Gravity.START
                thumbParams.marginStart = (6f * density).roundToInt()
                thumbParams.marginEnd = 0
            }
            holder.binding.switchThumb.layoutParams = thumbParams

            holder.binding.switchContainer.setOnClickListener {
                val adapterPos = holder.bindingAdapterPosition
                if (adapterPos != RecyclerView.NO_POSITION) {
                    onToggle(adapterPos)
                }
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
