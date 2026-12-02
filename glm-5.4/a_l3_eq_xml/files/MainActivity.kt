package com.example.equalizer

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.LayoutEqBandBinding

data class EqBand(val boostLabel: String, val freqLabel: String, val progress: Float)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val mockBands = listOf(
        EqBand("-1", "31Hz", 0.52f),
        EqBand("+2", "62Hz", 0.62f),
        EqBand("+4", "125Hz", 0.68f),
        EqBand("+5", "250Hz", 0.72f),
        EqBand("+5", "500Hz", 0.75f)
    )

    private var powerOn = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBands()
        setupBottomCards()
        setupTopBar()
    }

    private fun setupBands() {
        val bandBindings = listOf(
            binding.band1, binding.band2, binding.band3, binding.band4, binding.band5
        )
        bandBindings.zip(mockBands).forEach { (view, band) ->
            view.tvBoost.text = band.boostLabel
            view.tvFreq.text = band.freqLabel
            view.slider.progress = band.progress
            view.slider.onProgressChanged = { progress ->
                // 模拟数据回写：真实场景在这里调用 Equalizer API
                // updateBandGain(band.freqLabel, progress)
            }
        }
    }

    private fun setupBottomCards() {
        binding.arcVirtualizer.percentText = "0%"
        binding.arcVirtualizer.dotPosition = 0.3f
        binding.arcLoudness.percentText = "0%"
        binding.arcLoudness.dotPosition = 0.3f

        binding.swBass.setOnCheckedChangeListener { _, checked ->
            binding.arcLoudness // no-op placeholder to keep reference alive
            Toast.makeText(this, "Bass Boost: ${if (checked) "ON" else "OFF"}", Toast.LENGTH_SHORT).show()
        }
        binding.swVirtualizer.setOnCheckedChangeListener { _, checked ->
            binding.arcVirtualizer.percentText = if (checked) "50%" else "0%"
        }
        binding.swLoudness.setOnCheckedChangeListener { _, checked ->
            binding.arcLoudness.percentText = if (checked) "50%" else "0%"
        }
    }

    private fun setupTopBar() {
        binding.ivBack.setOnClickListener { finish() }
        binding.ivKnob.setOnClickListener {
            Toast.makeText(this, "Reset EQ", Toast.LENGTH_SHORT).show()
        }
        binding.ivPower.setOnClickListener {
            powerOn = !powerOn
            binding.ivPower.alpha = if (powerOn) 1f else 0.4f
        }
    }
}
