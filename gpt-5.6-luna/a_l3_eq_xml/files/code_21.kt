package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemBandBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemPresetBinding
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.presetRecyclerView.layoutManager =
            LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)

        binding.presetRecyclerView.adapter = PresetAdapter(
            listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ"),
            selectedIndex = 2
        )

        binding.bandRecyclerView.layoutManager =
            LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)

        binding.bandRecyclerView.adapter = BandAdapter(
            listOf(
                BandModel("-1", "31Hz", 52),
                BandModel("+2", "62Hz", 61),
                BandModel("+4", "125Hz", 69),
                BandModel("+5", "250Hz", 77),
                BandModel("+5", "500Hz", 78)
            )
        )

        binding.effectRecyclerView.layoutManager =
            LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)

        binding.effectRecyclerView.adapter = EffectAdapter(
            listOf(
                EffectModel("Bass Boost", "29%", 29, true, true),
                EffectModel("Virtualizer", "0%", 0, false, false),
                EffectModel("Loudness", "0%", 0, false, false)
            )
        )
    }
}

data class BandModel(
    val value: String,
    val frequency: String,
    val progress: Int
)

data class EffectModel(
    val name: String,
    val value: String,
    val progress: Int,
    val enabled: Boolean,
    val bassStyle: Boolean
)

class PresetAdapter(
    private val items: List<String>,
    private val selectedIndex: Int
) : RecyclerView.Adapter<PresetAdapter.PresetViewHolder>() {

    class PresetViewHolder(
        val binding: ItemPresetBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresetViewHolder {
        val binding = ItemPresetBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PresetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PresetViewHolder, position: Int) {
        val binding = holder.binding
        binding.presetName.text = items[position]

        if (position == selectedIndex) {
            binding.presetName.setBackgroundResource(R.drawable.bg_preset_selected)
            binding.presetName.setTextColor(
                binding.root.context.getColor(R.color.color_white)
            )
            binding.presetName.setTypeface(null, android.graphics.Typeface.BOLD)
        } else {
            binding.presetName.setBackgroundResource(R.drawable.bg_round_white)
            binding.presetName.setTextColor(
                binding.root.context.getColor(R.color.color_text)
            )
            binding.presetName.setTypeface(null, android.graphics.Typeface.NORMAL)
        }
    }

    override fun getItemCount(): Int = items.size
}

class BandAdapter(
    private val items: List<BandModel>
) : RecyclerView.Adapter<BandAdapter.BandViewHolder>() {

    class BandViewHolder(
        val binding: ItemBandBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BandViewHolder {
        val binding = ItemBandBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BandViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BandViewHolder, position: Int) {
        val item = items[position]
        val binding = holder.binding

        binding.valueText.text = item.value
        binding.frequencyText.text = item.frequency

        val trackHeight = dp(binding.root.context, 154f)
        val fillHeight = (trackHeight * item.progress / 100f).toInt()

        val params = binding.sliderFill.layoutParams as FrameLayout.LayoutParams
        params.height = fillHeight
        params.gravity = Gravity.BOTTOM
        binding.sliderFill.layoutParams = params
    }

    override fun getItemCount(): Int = items.size
}

class EffectAdapter(
    private val items: List<EffectModel>
) : RecyclerView.Adapter<EffectAdapter.EffectViewHolder>() {

    class EffectViewHolder(
        val binding: ItemEffectBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EffectViewHolder {
        val binding = ItemEffectBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EffectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EffectViewHolder, position: Int) {
        val item = items[position]
        val binding = holder.binding

        binding.effectName.text = item.name
        binding.gaugeView.progress = item.progress
        binding.gaugeView.showBassWave = item.bassStyle
        binding.gaugeView.invalidate()

        if (item.enabled) {
            binding.switchBackground.setBackgroundResource(R.drawable.bg_switch_on)
            val params = binding.switchThumb.layoutParams as FrameLayout.LayoutParams
            params.gravity = Gravity.CENTER_VERTICAL or Gravity.END
            params.marginEnd = dp(binding.root.context, 4f)
            params.marginStart = 0
            binding.switchThumb.layoutParams = params
        } else {
            binding.switchBackground.setBackgroundResource(R.drawable.bg_switch_off)
            val params = binding.switchThumb.layoutParams as FrameLayout.LayoutParams
            params.gravity = Gravity.CENTER_VERTICAL or Gravity.START
            params.marginStart = dp(binding.root.context, 4f)
            params.marginEnd = 0
            binding.switchThumb.layoutParams = params
        }
    }

    override fun getItemCount(): Int = items.size
}

class GaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var progress: Int = 0
    var showBassWave: Boolean = false

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(context, 2f).toFloat()
        color = Color.rgb(229, 223, 229)
        strokeCap = Paint.Cap.ROUND
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.rgb(70, 64, 70)
    }

    private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(context, 3f).toFloat()
        color = Color.rgb(130, 70, 137)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height * 0.72f
        val radius = width * 0.41f

        val rectLeft = centerX - radius
        val rectTop = centerY - radius
        val rectRight = centerX + radius
        val rectBottom = centerY + radius

        canvas.drawArc(
            rectLeft,
            rectTop,
            rectRight,
            rectBottom,
            218f,
            284f,
            false,
            arcPaint
        )

        val angle = Math.toRadians((218f + 284f * progress / 100f).toDouble())
        val dotX = centerX + radius * cos(angle).toFloat()
        val dotY = centerY + radius * sin(angle).toFloat()

        canvas.drawCircle(
            dotX,
            dotY,
            dp(context, 6f).toFloat(),
            dotPaint
        )

        if (showBassWave) {
            val wavePath = Path()
            val startX = width * 0.17f
            val baseY = height * 0.30f

            wavePath.moveTo(startX + 8f, baseY)
            wavePath.cubicTo(
                startX - 8f,
                baseY + 7f,
                startX - 8f,
                baseY + 13f,
                startX + 3f,
                baseY + 18f
            )
            wavePath.cubicTo(
                startX + 13f,
                baseY + 23f,
                startX + 13f,
                baseY + 30f,
                startX + 2f,
                baseY + 35f
            )
            wavePath.cubicTo(
                startX - 8f,
                baseY + 40f,
                startX - 8f,
                baseY + 47f,
                startX + 4f,
                baseY + 52f
            )
            wavePath.cubicTo(
                startX + 14f,
                baseY + 57f,
                startX + 13f,
                baseY + 65f,
                startX + 3f,
                baseY + 70f
            )

            canvas.drawPath(wavePath, wavePaint)
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(37, 33, 39)
            textSize = dp(context, 15f).toFloat()
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.DEFAULT,
                android.graphics.Typeface.NORMAL
            )
        }

        canvas.drawText(
            "$progress%",
            centerX,
            height * 0.68f,
            textPaint
        )
    }

    private fun dp(context: Context, value: Float): Int {
        return (value * context.resources.displayMetrics.density + 0.5f).toInt()
    }
}

private fun dp(context: Context, value: Float): Int {
    return (value * context.resources.displayMetrics.density + 0.5f).toInt()
}
