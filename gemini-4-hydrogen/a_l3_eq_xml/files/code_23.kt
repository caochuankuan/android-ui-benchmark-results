package com.example.equalizer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemAudioEffectBinding
import com.example.equalizer.databinding.ItemPresetChipBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    data class EqPreset(
        val name: String,
        val page1Bands: MutableList<Int>,
        val page2Bands: MutableList<Int>
    )

    data class AudioEffectItem(
        val name: String,
        var progress: Int,
        var enabled: Boolean
    )

    private val presets = listOf(
        EqPreset("FLAT", mutableListOf(0, 0, 0, 0, 0), mutableListOf(0, 0, 0, 0, 0)),
        EqPreset("ROCK", mutableListOf(4, 3, -1, 2, 4), mutableListOf(5, 4, 3, 2, 3)),
        EqPreset("POP", mutableListOf(-1, 2, 4, 5, 5), mutableListOf(4, 2, 1, 2, 3)),
        EqPreset("HIP HOP", mutableListOf(5, 4, 1, 3, -1), mutableListOf(2, 3, 4, 2, 3)),
        EqPreset("JAZZ", mutableListOf(3, 2, -2, 2, 4), mutableListOf(4, 3, 2, 1, 2))
    )

    private val effects = mutableListOf(
        AudioEffectItem("Bass Boost", 29, true),
        AudioEffectItem("Virtualizer", 0, false),
        AudioEffectItem("Loudness", 0, false)
    )

    private var selectedPresetIndex = 2 // POP
    private var currentBandPage = 0 // 0: 31Hz..500Hz, 1: 1kHz..16kHz
    private var isPowerOn = true

    private lateinit var presetAdapter: PresetAdapter
    private lateinit var effectAdapter: AudioEffectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTopBar()
        setupPresetsRecycler()
        setupEqualizerSliders()
        setupPageDots()
        setupEffectsRecycler()

        applyPresetToUi(presets[selectedPresetIndex])
    }

    private fun setupTopBar() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnPower.setOnClickListener {
            isPowerOn = !isPowerOn
            binding.btnPower.alpha = if (isPowerOn) 1.0f else 0.45f
            binding.cardEqualizer.alpha = if (isPowerOn) 1.0f else 0.5f
        }
    }

    private fun setupPresetsRecycler() {
        presetAdapter = PresetAdapter(presets, selectedPresetIndex) { position ->
            selectedPresetIndex = position
            applyPresetToUi(presets[position])
        }
        binding.rvPresets.adapter = presetAdapter
    }

    private fun setupEqualizerSliders() {
        val sliders = listOf(
            binding.slider1,
            binding.slider2,
            binding.slider3,
            binding.slider4,
            binding.slider5
        )
        val dbLabels = listOf(
            binding.tvDb1,
            binding.tvDb2,
            binding.tvDb3,
            binding.tvDb4,
            binding.tvDb5
        )

        sliders.forEachIndexed { index, slider ->
            slider.minDb = -10
            slider.maxDb = 10
            slider.onValueChanged = { newDb ->
                dbLabels[index].text = formatDb(newDb)
                val activePreset = presets[selectedPresetIndex]
                if (currentBandPage == 0) {
                    activePreset.page1Bands[index] = newDb
                } else {
                    activePreset.page2Bands[index] = newDb
                }
            }
        }
    }

    private fun setupPageDots() {
        binding.dotPage1.setOnClickListener {
            if (currentBandPage != 0) {
                currentBandPage = 0
                updatePageUi()
            }
        }
        binding.dotPage2.setOnClickListener {
            if (currentBandPage != 1) {
                currentBandPage = 1
                updatePageUi()
            }
        }
    }

    private fun updatePageUi() {
        binding.dotPage1.setBackgroundResource(
            if (currentBandPage == 0) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
        )
        binding.dotPage2.setBackgroundResource(
            if (currentBandPage == 1) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
        )

        val freqLabels = if (currentBandPage == 0) {
            listOf("31Hz", "62Hz", "125Hz", "250Hz", "500Hz")
        } else {
            listOf("1kHz", "2kHz", "4kHz", "8kHz", "16kHz")
        }

        binding.tvFreq1.text = freqLabels[0]
        binding.tvFreq2.text = freqLabels[1]
        binding.tvFreq3.text = freqLabels[2]
        binding.tvFreq4.text = freqLabels[3]
        binding.tvFreq5.text = freqLabels[4]

        applyPresetToUi(presets[selectedPresetIndex])
    }

    private fun applyPresetToUi(preset: EqPreset) {
        binding.tvSelectedPreset.text = preset.name
        val bands = if (currentBandPage == 0) preset.page1Bands else preset.page2Bands

        val sliders = listOf(
            binding.slider1,
            binding.slider2,
            binding.slider3,
            binding.slider4,
            binding.slider5
        )
        val dbLabels = listOf(
            binding.tvDb1,
            binding.tvDb2,
            binding.tvDb3,
            binding.tvDb4,
            binding.tvDb5
        )

        bands.forEachIndexed { index, dbValue ->
            sliders[index].currentDb = dbValue
            dbLabels[index].text = formatDb(dbValue)
        }
    }

    private fun formatDb(db: Int): String {
        return if (db > 0) "+$db" else "$db"
    }

    private fun setupEffectsRecycler() {
        effectAdapter = AudioEffectAdapter(effects)
        binding.rvEffects.adapter = effectAdapter
    }

    inner class PresetAdapter(
        private val items: List<EqPreset>,
        private var selectedPos: Int,
        private val onSelect: (Int) -> Unit
    ) : RecyclerView.Adapter<PresetAdapter.PresetViewHolder>() {

        inner class PresetViewHolder(val binding: ItemPresetChipBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresetViewHolder {
            val itemBinding = ItemPresetChipBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return PresetViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: PresetViewHolder, position: Int) {
            val preset = items[position]
            val isSelected = position == selectedPos
            holder.binding.tvPreset.text = preset.name
            holder.binding.tvPreset.setBackgroundResource(
                if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
            )
            holder.binding.tvPreset.setTextColor(
                ContextCompat.getColor(
                    holder.itemView.context,
                    if (isSelected) R.color.white else R.color.text_primary
                )
            )
            holder.binding.tvPreset.setOnClickListener {
                val oldPos = selectedPos
                selectedPos = holder.bindingAdapterPosition
                if (selectedPos != RecyclerView.NO_POSITION) {
                    notifyItemChanged(oldPos)
                    notifyItemChanged(selectedPos)
                    onSelect(selectedPos)
                }
            }
        }

        override fun getItemCount(): Int = items.size
    }

    inner class AudioEffectAdapter(
        private val items: List<AudioEffectItem>
    ) : RecyclerView.Adapter<AudioEffectAdapter.EffectViewHolder>() {

        inner class EffectViewHolder(val binding: ItemAudioEffectBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EffectViewHolder {
            val itemBinding = ItemAudioEffectBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return EffectViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: EffectViewHolder, position: Int) {
            val item = items[position]
            val b = holder.binding

            b.tvEffectName.text = item.name
            b.knobView.progress = item.progress
            b.knobView.isEffectEnabled = item.enabled
            updateSwitchUi(b, item.enabled, animate = false)

            b.knobView.onProgressChanged = { newProgress ->
                item.progress = newProgress
                if (newProgress > 0 && !item.enabled) {
                    item.enabled = true
                    b.knobView.isEffectEnabled = true
                    updateSwitchUi(b, true, animate = true)
                }
            }

            b.switchContainer.setOnClickListener {
                item.enabled = !item.enabled
                b.knobView.isEffectEnabled = item.enabled
                updateSwitchUi(b, item.enabled, animate = true)
            }
        }

        private fun updateSwitchUi(
            b: ItemAudioEffectBinding,
            enabled: Boolean,
            animate: Boolean
        ) {
            b.switchContainer.setBackgroundResource(
                if (enabled) R.drawable.bg_switch_on else R.drawable.bg_switch_off
            )
            b.switchThumb.setBackgroundResource(
                if (enabled) R.drawable.bg_switch_thumb_on else R.drawable.bg_switch_thumb_off
            )
            val density = b.root.resources.displayMetrics.density
            val targetX = if (enabled) 18f * density else 0f
            if (animate) {
                b.switchThumb.animate().translationX(targetX).setDuration(150).start()
            } else {
                b.switchThumb.translationX = targetX
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
