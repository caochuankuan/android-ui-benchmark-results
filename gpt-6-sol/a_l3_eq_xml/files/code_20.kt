package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemBandBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemPresetBinding
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSIC")
    private var selectedPreset = 2
    private var equalizerEnabled = true

    private val bandsByPreset = mapOf(
        "FLAT" to listOf(
            Band("31Hz", "0", 77),
            Band("62Hz", "0", 77),
            Band("125Hz", "0", 77),
            Band("250Hz", "0", 77),
            Band("500Hz", "0", 77)
        ),
        "ROCK" to listOf(
            Band("31Hz", "+4", 119),
            Band("62Hz", "+3", 110),
            Band("125Hz", "-1", 83),
            Band("250Hz", "+2", 104),
            Band("500Hz", "+4", 119)
        ),
        "POP" to listOf(
            Band("31Hz", "-1", 88),
            Band("62Hz", "+2", 133),
            Band("125Hz", "+4", 110),
            Band("250Hz", "+5", 114),
            Band("500Hz", "+5", 114)
        ),
        "HIP HOP" to listOf(
            Band("31Hz", "+5", 140),
            Band("62Hz", "+4", 128),
            Band("125Hz", "+1", 99),
            Band("250Hz", "+2", 108),
            Band("500Hz", "+3", 119)
        ),
        "JAZZ" to listOf(
            Band("31Hz", "+1", 99),
            Band("62Hz", "+2", 108),
            Band("125Hz", "+3", 119),
            Band("250Hz", "+2", 108),
            Band("500Hz", "+1", 99)
        ),
        "CLASSIC" to listOf(
            Band("31Hz", "+2", 108),
            Band("62Hz", "+1", 99),
            Band("125Hz", "0", 77),
            Band("250Hz", "+1", 99),
            Band("500Hz", "+2", 108)
        )
    )

    private val effects = mutableListOf(
        Effect("Bass Boost", 29, true),
        Effect("Virtualizer", 0, false),
        Effect("Loudness", 0, false),
        Effect("Reverb", 0, false)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = ContextCompat.getColor(this, R.color.header_background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.page_background)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = ViewGroup.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            ViewGroup.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        binding.backButton.setOnClickListener { finish() }
        binding.powerButton.setOnClickListener {
            equalizerEnabled = !equalizerEnabled
            binding.powerButton.alpha = if (equalizerEnabled) 1f else 0.45f
            binding.equalizerPanel.alpha = if (equalizerEnabled) 1f else 0.55f
        }

        val presetAdapter = PresetAdapter(presets, selectedPreset) { position ->
            selectedPreset = position
            binding.currentPreset.text = presets[position]
            showBands(bandsByPreset.getValue(presets[position]))
        }
        binding.presetList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.presetList.adapter = presetAdapter

        binding.effectsList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.effectsList.adapter = EffectAdapter(effects)

        showBands(bandsByPreset.getValue("POP"))
    }

    private fun showBands(bands: List<Band>) {
        binding.bandsContainer.removeAllViews()
        bands.forEach { band ->
            val item = ItemBandBinding.inflate(layoutInflater, binding.bandsContainer, false)
            item.gainLabel.text = band.gain
            item.frequencyLabel.text = band.frequency
            item.fill.layoutParams = item.fill.layoutParams.apply {
                height = band.fillHeight.dp
            }
            binding.bandsContainer.addView(
                item.root,
                android.widget.LinearLayout.LayoutParams(0, 213.dp, 1f)
            )
        }
    }

    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density + 0.5f).toInt()

    private data class Band(
        val frequency: String,
        val gain: String,
        val fillHeight: Int
    )

    private data class Effect(
        val name: String,
        val percentage: Int,
        var enabled: Boolean
    )

    private class PresetAdapter(
        private val items: List<String>,
        private var selected: Int,
        private val onSelected: (Int) -> Unit
    ) : RecyclerView.Adapter<PresetAdapter.Holder>() {

        class Holder(val binding: ItemPresetBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            return Holder(
                ItemPresetBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val context = holder.itemView.context
            val active = position == selected
            holder.binding.presetName.apply {
                text = items[position]
                setBackgroundResource(
                    if (active) R.drawable.bg_selected_preset else R.drawable.bg_preset
                )
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (active) R.color.white else R.color.text_primary
                    )
                )
                setOnClickListener {
                    if (selected != position) {
                        val previous = selected
                        selected = position
                        notifyItemChanged(previous)
                        notifyItemChanged(position)
                        onSelected(position)
                    }
                }
            }
        }
    }

    private class EffectAdapter(
        private val items: MutableList<Effect>
    ) : RecyclerView.Adapter<EffectAdapter.Holder>() {

        class Holder(val binding: ItemEffectBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            return Holder(
                ItemEffectBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val effect = items[position]
            val binding = holder.binding
            binding.effectName.text = effect.name
            binding.percentage.text = "${effect.percentage}%"
            binding.gauge.value = effect.percentage
            binding.toggle.setBackgroundResource(
                if (effect.enabled) R.drawable.bg_toggle_on
                else R.drawable.bg_toggle_off
            )
            binding.toggleThumb.setBackgroundResource(
                if (effect.enabled) R.drawable.bg_toggle_thumb_on
                else R.drawable.bg_toggle_thumb_off
            )
            (binding.toggleThumb.layoutParams as android.widget.FrameLayout.LayoutParams).apply {
                gravity = Gravity.CENTER_VERTICAL or
                    if (effect.enabled) Gravity.END else Gravity.START
                binding.toggleThumb.layoutParams = this
            }
            binding.toggle.contentDescription =
                "${effect.name}，${if (effect.enabled) "已开启" else "已关闭"}"
            binding.toggle.setOnClickListener {
                effect.enabled = !effect.enabled
                notifyItemChanged(holder.bindingAdapterPosition)
            }
        }
    }
}

/**
 * 绘制效果卡片中的 270 度刻度环及当前位置圆点。
 */
class CircleGauge @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : android.view.View(context, attrs, defStyleAttr) {

    var value: Int = 0
        set(newValue) {
            field = newValue.coerceIn(0, 100)
            invalidate()
        }

    private val density = resources.displayMetrics.density
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.ring_background)
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple)
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bounds = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) / 2f - 5f * density
        bounds.set(cx - radius, cy - radius, cx + radius, cy + radius)

        canvas.drawArc(bounds, 135f, 270f, false, backgroundPaint)
        if (value > 0) {
            canvas.drawArc(bounds, 135f, 270f * value / 100f, false, activePaint)
        }

        val angle = Math.toRadians((135f + 270f * value / 100f).toDouble())
        val dotX = cx + radius * cos(angle).toFloat()
        val dotY = cy + radius * sin(angle).toFloat()
        dotPaint.color = ContextCompat.getColor(
            context,
            if (value > 0) R.color.purple else R.color.inactive_dot
        )
        canvas.drawCircle(dotX, dotY, 6.2f * density, dotPaint)
    }
}
