package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemBandBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemPresetBinding
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private fun Context.dp(value: Float): Float {
    return value * resources.displayMetrics.density
}

private fun Context.sp(value: Float): Float {
    return value * resources.displayMetrics.scaledDensity
}

private fun formatGain(value: Int): String {
    return if (value > 0) "+$value" else value.toString()
}

data class Preset(
    val name: String,
    val gains: List<Int>
)

data class Band(
    val frequency: String,
    var gain: Int
)

data class Effect(
    val name: String,
    var percent: Int,
    var enabled: Boolean,
    val showBassWave: Boolean = false
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val presets = listOf(
        Preset("FLAT", listOf(0, 0, 0, 0, 0)),
        Preset("ROCK", listOf(5, 3, -2, 3, 5)),
        Preset("POP", listOf(-1, 2, 4, 5, 5)),
        Preset("HIP HOP", listOf(6, 4, 1, 2, 3)),
        Preset("JAZZ", listOf(3, 1, 2, 4, 3)),
        Preset("CLASSICAL", listOf(4, 2, 0, 2, 4))
    )

    private val bands = mutableListOf(
        Band("31Hz", -1),
        Band("62Hz", 2),
        Band("125Hz", 4),
        Band("250Hz", 5),
        Band("500Hz", 5)
    )

    private val effects = mutableListOf(
        Effect("Bass Boost", 29, true, showBassWave = true),
        Effect("Virtualizer", 0, false),
        Effect("Loudness", 0, false)
    )

    private var selectedPreset = 2
    private var powerEnabled = true

    private lateinit var presetAdapter: PresetAdapter
    private lateinit var bandAdapter: BandAdapter
    private lateinit var effectAdapter: EffectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        restoreState(savedInstanceState)
        setupLists()
        setupActions()
        renderPower()
        renderPresetTitle()
    }

    private fun restoreState(state: Bundle?) {
        if (state == null) return

        selectedPreset = state.getInt("selected_preset", 2)
        powerEnabled = state.getBoolean("power_enabled", true)

        state.getIntArray("band_gains")?.let { values ->
            bands.forEachIndexed { index, band ->
                values.getOrNull(index)?.let {
                    band.gain = it.coerceIn(-12, 12)
                }
            }
        }

        state.getIntArray("effect_percentages")?.let { values ->
            effects.forEachIndexed { index, effect ->
                values.getOrNull(index)?.let {
                    effect.percent = it.coerceIn(0, 100)
                }
            }
        }

        state.getBooleanArray("effect_enabled")?.let { values ->
            effects.forEachIndexed { index, effect ->
                values.getOrNull(index)?.let {
                    effect.enabled = it
                }
            }
        }
    }

    private fun setupLists() {
        presetAdapter = PresetAdapter(
            items = presets,
            selectedIndex = selectedPreset,
            onSelect = ::selectPreset
        )

        binding.presetRecycler.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = presetAdapter
            itemAnimator = null
        }

        bandAdapter = BandAdapter(bands) {
            selectedPreset = -1
            presetAdapter.updateSelection(-1)
            renderPresetTitle()
        }

        binding.bandRecycler.apply {
            layoutManager = object : LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            ) {
                override fun canScrollHorizontally(): Boolean = false
            }

            adapter = bandAdapter
            itemAnimator = null

            addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
                if (right - left != oldRight - oldLeft) {
                    post {
                        bandAdapter.notifyDataSetChanged()
                    }
                }
            }
        }

        effectAdapter = EffectAdapter(effects)

        binding.effectRecycler.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = effectAdapter
            itemAnimator = null
        }
    }

    private fun setupActions() {
        binding.backButton.setOnClickListener {
            finish()
        }

        binding.powerButton.setOnClickListener {
            powerEnabled = !powerEnabled
            renderPower()
        }

        binding.audioButton.setOnClickListener {
            selectPreset(2)

            effects[0].percent = 29
            effects[0].enabled = true
            effects[1].percent = 0
            effects[1].enabled = false
            effects[2].percent = 0
            effects[2].enabled = false

            effectAdapter.notifyDataSetChanged()
        }
    }

    private fun selectPreset(index: Int) {
        if (index !in presets.indices) return

        selectedPreset = index

        presets[index].gains.forEachIndexed { bandIndex, gain ->
            bands[bandIndex].gain = gain
        }

        presetAdapter.updateSelection(index)
        bandAdapter.notifyDataSetChanged()
        binding.presetRecycler.smoothScrollToPosition(index)
        renderPresetTitle()
    }

    private fun renderPresetTitle() {
        binding.currentPreset.text =
            presets.getOrNull(selectedPreset)?.name ?: "CUSTOM"
    }

    private fun renderPower() {
        binding.powerButton.isSelected = powerEnabled
        binding.powerButton.contentDescription =
            if (powerEnabled) "关闭均衡器" else "开启均衡器"

        binding.equalizerPanel.alpha = if (powerEnabled) 1f else 0.55f
        binding.effectRecycler.alpha = if (powerEnabled) 1f else 0.55f

        if (::bandAdapter.isInitialized) {
            bandAdapter.controlsEnabled = powerEnabled
            bandAdapter.notifyDataSetChanged()
        }

        if (::effectAdapter.isInitialized) {
            effectAdapter.controlsEnabled = powerEnabled
            effectAdapter.notifyDataSetChanged()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("selected_preset", selectedPreset)
        outState.putBoolean("power_enabled", powerEnabled)
        outState.putIntArray(
            "band_gains",
            bands.map { it.gain }.toIntArray()
        )
        outState.putIntArray(
            "effect_percentages",
            effects.map { it.percent }.toIntArray()
        )
        outState.putBooleanArray(
            "effect_enabled",
            effects.map { it.enabled }.toBooleanArray()
        )

        super.onSaveInstanceState(outState)
    }
}

private class PresetAdapter(
    private val items: List<Preset>,
    private var selectedIndex: Int,
    private val onSelect: (Int) -> Unit
) : RecyclerView.Adapter<PresetAdapter.Holder>() {

    class Holder(
        val binding: ItemPresetBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ItemPresetBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.binding.presetLabel.apply {
            text = items[position].name
            isSelected = position == selectedIndex
            typeface = Typeface.create(
                "sans-serif",
                if (isSelected) Typeface.BOLD else Typeface.NORMAL
            )

            setOnClickListener {
                val index = holder.bindingAdapterPosition
                if (index != RecyclerView.NO_POSITION) {
                    onSelect(index)
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateSelection(index: Int) {
        val oldIndex = selectedIndex
        selectedIndex = index

        if (oldIndex in items.indices) {
            notifyItemChanged(oldIndex)
        }

        if (index in items.indices && index != oldIndex) {
            notifyItemChanged(index)
        }
    }
}

private class BandAdapter(
    private val items: List<Band>,
    private val onManualChange: () -> Unit
) : RecyclerView.Adapter<BandAdapter.Holder>() {

    var controlsEnabled: Boolean = true

    class Holder(
        val binding: ItemBandBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ItemBandBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val parent = holder.itemView.parent as? RecyclerView

        if (parent != null) {
            val availableWidth =
                parent.width - parent.paddingLeft - parent.paddingRight

            if (availableWidth > 0) {
                val start = availableWidth * position / items.size
                val end = availableWidth * (position + 1) / items.size

                holder.itemView.layoutParams =
                    holder.itemView.layoutParams.apply {
                        width = end - start
                    }
            }
        }

        holder.binding.apply {
            frequencyLabel.text = item.frequency
            gainLabel.text = formatGain(item.gain)

            bandSlider.onGainChanged = null
            bandSlider.gain = item.gain
            bandSlider.isEnabled = controlsEnabled
            bandSlider.contentDescription =
                "${item.frequency}，${formatGain(item.gain)} dB"

            bandSlider.onGainChanged = { gain ->
                val index = holder.bindingAdapterPosition

                if (index != RecyclerView.NO_POSITION) {
                    items[index].gain = gain
                    gainLabel.text = formatGain(gain)
                    bandSlider.contentDescription =
                        "${items[index].frequency}，${formatGain(gain)} dB"
                    onManualChange()
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size
}

private class EffectAdapter(
    private val items: List<Effect>
) : RecyclerView.Adapter<EffectAdapter.Holder>() {

    var controlsEnabled: Boolean = true

    class Holder(
        val binding: ItemEffectBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ItemEffectBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]

        holder.binding.apply {
            effectName.text = item.name
            bassWave.isVisible = item.showBassWave

            knob.onPercentChanged = null
            knob.percent = item.percent
            knob.active = item.enabled
            knob.isEnabled = controlsEnabled
            knob.contentDescription = "${item.name} ${item.percent}%"

            knob.onPercentChanged = { value ->
                val index = holder.bindingAdapterPosition

                if (index != RecyclerView.NO_POSITION) {
                    items[index].percent = value
                    knob.contentDescription =
                        "${items[index].name} $value%"
                }
            }

            effectSwitch.setOnCheckedChangeListener(null)
            effectSwitch.isChecked = item.enabled
            effectSwitch.isEnabled = controlsEnabled
            effectSwitch.contentDescription = "${item.name} 开关"

            effectSwitch.setOnCheckedChangeListener { _, checked ->
                val index = holder.bindingAdapterPosition

                if (index != RecyclerView.NO_POSITION) {
                    items[index].enabled = checked
                    knob.active = checked
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size
}

/**
 * 纵向均衡器滑块。
 *
 * 使用独立触摸区域保持窄滑轨的外观，同时改善拖动命中率。
 * 填充部分的顶部就是当前滑块位置。
 */
class VerticalBandView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trackRect = RectF()
    private val fillRect = RectF()

    private val trackColor =
        ContextCompat.getColor(context, R.color.band_track)

    private val fillColor =
        ContextCompat.getColor(context, R.color.primary)

    private val handleDrawable =
        AppCompatResources.getDrawable(context, R.drawable.ic_band_handle)

    var onGainChanged: ((Int) -> Unit)? = null

    var gain: Int = if (isInEditMode) 4 else 0
        set(value) {
            val bounded = value.coerceIn(-12, 12)
            if (field != bounded) {
                field = bounded
                invalidate()
            }
        }

    init {
        isClickable = true
        isFocusable = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val trackWidth = min(context.dp(33f), width.toFloat())
        val left = (width - trackWidth) / 2f
        val radius = trackWidth / 2f

        trackRect.set(left, 0f, left + trackWidth, height.toFloat())

        paint.style = Paint.Style.FILL
        paint.color = trackColor
        canvas.drawRoundRect(trackRect, radius, radius, paint)

        val fillTop = calculateFillTop()

        fillRect.set(
            left,
            fillTop,
            left + trackWidth,
            height.toFloat()
        )

        paint.color = fillColor
        canvas.drawRoundRect(fillRect, radius, radius, paint)

        val iconSize = context.dp(17f)
        val iconCenterY = fillTop + radius
        val iconLeft = (width - iconSize) / 2f

        handleDrawable?.apply {
            setBounds(
                iconLeft.roundToInt(),
                (iconCenterY - iconSize / 2f).roundToInt(),
                (iconLeft + iconSize).roundToInt(),
                (iconCenterY + iconSize / 2f).roundToInt()
            )
            draw(canvas)
        }
    }

    private fun calculateFillTop(): Float {
        val travel = (height - context.dp(33f)).coerceAtLeast(0f)

        /*
         * 截图中的五个值分别为 -1、+2、+4、+5、+5。
         * 以这一可见区间标定填充位置，使初始状态接近原图。
         */
        val fraction = ((gain + 12f) / 24f).coerceIn(0f, 1f)
        return travel * (1f - fraction)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        return when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                isPressed = true
                updateFromTouch(event.y)
                true
            }

            MotionEvent.ACTION_MOVE -> {
                updateFromTouch(event.y)
                true
            }

            MotionEvent.ACTION_UP -> {
                updateFromTouch(event.y)
                isPressed = false
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                true
            }

            MotionEvent.ACTION_CANCEL -> {
                isPressed = false
                parent?.requestDisallowInterceptTouchEvent(false)
                true
            }

            else -> super.onTouchEvent(event)
        }
    }

    private fun updateFromTouch(y: Float) {
        val radius = context.dp(16.5f)
        val travel = (height - radius * 2f).coerceAtLeast(1f)
        val fraction = 1f - ((y - radius) / travel).coerceIn(0f, 1f)
        val newGain = (fraction * 24f - 12f).roundToInt()

        if (newGain != gain) {
            gain = newGain
            onGainChanged?.invoke(newGain)
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}

/**
 * 底部百分比旋钮。
 *
 * 圆弧从左下方开始，经顶部到右下方，总角度 270°。
 * 支持沿圆弧拖动，或在控件内上下拖动。
 */
class PercentKnobView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arcBounds = RectF()

    private val trackColor =
        ContextCompat.getColor(context, R.color.knob_track)

    private val activeColor =
        ContextCompat.getColor(context, R.color.primary)

    private val inactiveColor =
        ContextCompat.getColor(context, R.color.knob_inactive)

    private val textColor =
        ContextCompat.getColor(context, R.color.text_primary)

    private var downY = 0f
    private var downPercent = 0

    var onPercentChanged: ((Int) -> Unit)? = null

    var percent: Int = if (isInEditMode) 29 else 0
        set(value) {
            val bounded = value.coerceIn(0, 100)
            if (field != bounded) {
                field = bounded
                invalidate()
            }
        }

    var active: Boolean = true
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    init {
        isClickable = true
        isFocusable = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = min(width, height) / 2f - context.dp(6f)

        arcBounds.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = context.dp(3f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = trackColor

        canvas.drawArc(
            arcBounds,
            135f,
            270f,
            false,
            paint
        )

        val degrees = 135f + 270f * percent / 100f
        val radians = Math.toRadians(degrees.toDouble())

        val markerX = centerX + radius * cos(radians).toFloat()
        val markerY = centerY + radius * sin(radians).toFloat()

        paint.style = Paint.Style.FILL
        paint.color = if (active) activeColor else inactiveColor

        canvas.drawCircle(
            markerX,
            markerY,
            context.dp(6.5f),
            paint
        )

        paint.color = textColor
        paint.textSize = context.sp(16f)
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        paint.textAlign = Paint.Align.CENTER

        val baseline =
            centerY - (paint.fontMetrics.ascent + paint.fontMetrics.descent) / 2f

        canvas.drawText(
            "$percent%",
            centerX,
            baseline,
            paint
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        return when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                isPressed = true
                downY = event.y
                downPercent = percent

                val centerX = width / 2f
                val centerY = height / 2f
                val deltaX = event.x - centerX
                val deltaY = event.y - centerY
                val touchDistanceSquared = deltaX * deltaX + deltaY * deltaY
                val innerRadius = min(width, height) * 0.28f

                if (touchDistanceSquared > innerRadius * innerRadius) {
                    updateFromAngle(event.x, event.y)
                    downPercent = percent
                }

                true
            }

            MotionEvent.ACTION_MOVE -> {
                val delta = (downY - event.y) / context.dp(1.3f)
                setFromUser((downPercent + delta).roundToInt())
                true
            }

            MotionEvent.ACTION_UP -> {
                isPressed = false
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                true
            }

            MotionEvent.ACTION_CANCEL -> {
                isPressed = false
                parent?.requestDisallowInterceptTouchEvent(false)
                true
            }

            else -> super.onTouchEvent(event)
        }
    }

    private fun updateFromAngle(x: Float, y: Float) {
        val angle = Math.toDegrees(
            atan2(
                (y - height / 2f).toDouble(),
                (x - width / 2f).toDouble()
            )
        ).toFloat()

        val normalized = (angle - 135f + 360f) % 360f

        val value = when {
            normalized <= 270f -> normalized / 270f * 100f
            normalized < 315f -> 100f
            else -> 0f
        }

        setFromUser(value.roundToInt())
    }

    private fun setFromUser(value: Int) {
        val bounded = value.coerceIn(0, 100)

        if (bounded != percent) {
            percent = bounded
            onPercentChanged?.invoke(bounded)
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
