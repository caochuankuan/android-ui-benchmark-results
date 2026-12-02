package com.example.equalizer

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemEffectCardBinding
import com.example.equalizer.databinding.ItemEqBandBinding
import com.example.equalizer.databinding.ItemPresetChipBinding

data class PresetModel(
    val name: String,
    val bandLevels: List<Int>
)

data class EqBandModel(
    val frequency: String,
    var level: Int
)

data class EffectModel(
    val title: String,
    var percent: Int,
    var isEnabled: Boolean
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isPowerOn = true

    private val presets = listOf(
        PresetModel("FLAT", listOf(0, 0, 0, 0, 0)),
        PresetModel("ROCK", listOf(4, 2, -1, 3, 5)),
        PresetModel("POP", listOf(-1, 2, 4, 5, 5)),
        PresetModel("HIP HOP", listOf(5, 3, 0, 2, 4)),
        PresetModel("JAZZ", listOf(2, 1, 3, 2, 4))
    )
    private var selectedPresetIndex = 2 // POP selected by default

    private val eqBands = mutableListOf(
        EqBandModel("31Hz", -1),
        EqBandModel("62Hz", 2),
        EqBandModel("125Hz", 4),
        EqBandModel("250Hz", 5),
        EqBandModel("500Hz", 5)
    )

    private val effects = mutableListOf(
        EffectModel("Bass Boost", 29, true),
        EffectModel("Virtualizer", 0, false),
        EffectModel("Loudness", 0, false)
    )

    private lateinit var presetAdapter: PresetAdapter
    private lateinit var eqBandAdapter: EqBandAdapter
    private lateinit var effectAdapter: EffectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTopBar()
        setupPresetsRecycler()
        setupEqBandsRecycler()
        setupEffectsRecycler()
    }

    private fun setupTopBar() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnWaveform.setOnClickListener {
            Toast.makeText(this, "Visualizer toggled", Toast.LENGTH_SHORT).show()
        }

        binding.btnPower.setOnClickListener {
            isPowerOn = !isPowerOn
            binding.btnPower.background = ContextCompat.getDrawable(
                this,
                if (isPowerOn) R.drawable.bg_circle_button_purple else R.drawable.bg_circle_button_light
            )
            binding.btnPower.setColorFilter(
                ContextCompat.getColor(
                    this,
                    if (isPowerOn) R.color.white else R.color.text_primary
                )
            )
            eqBandAdapter.notifyDataSetChanged()
        }
    }

    private fun setupPresetsRecycler() {
        presetAdapter = PresetAdapter(presets) { position ->
            selectedPresetIndex = position
            val preset = presets[position]
            binding.tvCurrentPreset.text = preset.name
            preset.bandLevels.forEachIndexed { idx, value ->
                if (idx < eqBands.size) {
                    eqBands[idx].level = value
                }
            }
            presetAdapter.notifyDataSetChanged()
            eqBandAdapter.notifyDataSetChanged()
        }
        binding.rvPresets.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvPresets.adapter = presetAdapter
    }

    private fun setupEqBandsRecycler() {
        eqBandAdapter = EqBandAdapter(eqBands)
        binding.rvEqBands.layoutManager = GridLayoutManager(this, 5)
        binding.rvEqBands.adapter = eqBandAdapter
    }

    private fun setupEffectsRecycler() {
        effectAdapter = EffectAdapter(effects)
        binding.rvEffects.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvEffects.adapter = effectAdapter
    }

    inner class PresetAdapter(
        private val items: List<PresetModel>,
        private val onClick: (Int) -> Unit
    ) : RecyclerView.Adapter<PresetAdapter.PresetViewHolder>() {

        inner class PresetViewHolder(val binding: ItemPresetChipBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresetViewHolder {
            val b = ItemPresetChipBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return PresetViewHolder(b)
        }

        override fun onBindViewHolder(holder: PresetViewHolder, position: Int) {
            val item = items[position]
            val isSelected = position == selectedPresetIndex
            holder.binding.tvPresetName.text = item.name
            holder.binding.tvPresetName.background = ContextCompat.getDrawable(
                holder.itemView.context,
                if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
            )
            holder.binding.tvPresetName.setTextColor(
                ContextCompat.getColor(
                    holder.itemView.context,
                    if (isSelected) R.color.white else R.color.text_primary
                )
            )
            holder.binding.tvPresetName.setTypeface(
                null,
                if (isSelected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
            )
            holder.itemView.setOnClickListener { onClick(position) }
        }

        override fun getItemCount(): Int = items.size
    }

    inner class EqBandAdapter(
        private val items: List<EqBandModel>
    ) : RecyclerView.Adapter<EqBandAdapter.EqBandViewHolder>() {

        inner class EqBandViewHolder(val binding: ItemEqBandBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EqBandViewHolder {
            val b = ItemEqBandBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return EqBandViewHolder(b)
        }

        override fun onBindViewHolder(holder: EqBandViewHolder, position: Int) {
            val band = items[position]
            holder.binding.tvFrequency.text = band.frequency
            holder.binding.tvBandValue.text = formatDb(band.level)
            holder.binding.eqSlider.setLevel(band.level)
            holder.binding.eqSlider.setPowerEnabled(isPowerOn)
            holder.binding.eqSlider.onLevelChangedListener = { newLevel ->
                band.level = newLevel
                holder.binding.tvBandValue.text = formatDb(newLevel)
            }
        }

        private fun formatDb(level: Int): String {
            return if (level > 0) "+$level" else level.toString()
        }

        override fun getItemCount(): Int = items.size
    }

    inner class EffectAdapter(
        private val items: List<EffectModel>
    ) : RecyclerView.Adapter<EffectAdapter.EffectViewHolder>() {

        inner class EffectViewHolder(val binding: ItemEffectCardBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EffectViewHolder {
            val b = ItemEffectCardBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return EffectViewHolder(b)
        }

        override fun onBindViewHolder(holder: EffectViewHolder, position: Int) {
            val effect = items[position]
            val ctx = holder.itemView.context

            holder.binding.tvEffectTitle.text = effect.title
            holder.binding.tvPercent.text = "${effect.percent}%"
            holder.binding.dialView.setDialState(effect.percent, effect.isEnabled)

            updateSwitchUi(holder.binding, effect.isEnabled)

            holder.binding.dialView.onProgressChangedListener = { newPercent ->
                effect.percent = newPercent
                holder.binding.tvPercent.text = "$newPercent%"
            }

            holder.binding.switchContainer.setOnClickListener {
                effect.isEnabled = !effect.isEnabled
                if (effect.isEnabled && effect.percent == 0) {
                    effect.percent = 25
                }
                holder.binding.tvPercent.text = "${effect.percent}%"
                holder.binding.dialView.setDialState(effect.percent, effect.isEnabled)
                updateSwitchUi(holder.binding, effect.isEnabled)
            }
        }

        private fun updateSwitchUi(binding: ItemEffectCardBinding, isOn: Boolean) {
            val ctx = binding.root.context
            binding.switchContainer.background = ContextCompat.getDrawable(
                ctx,
                if (isOn) R.drawable.bg_switch_on else R.drawable.bg_switch_off
            )
            val lp = binding.switchThumb.layoutParams as FrameLayout.LayoutParams
            lp.gravity = Gravity.CENTER_VERTICAL or if (isOn) Gravity.END else Gravity.START
            binding.switchThumb.layoutParams = lp

            binding.switchThumb.background = ContextCompat.getDrawable(
                ctx,
                if (isOn) R.drawable.bg_chip_unselected else R.drawable.bg_circle_button_purple
            )
            if (!isOn) {
                binding.switchThumb.background?.setTint(
                    ContextCompat.getColor(ctx, R.color.switch_off_thumb)
                )
            } else {
                binding.switchThumb.background?.setTintList(null)
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
