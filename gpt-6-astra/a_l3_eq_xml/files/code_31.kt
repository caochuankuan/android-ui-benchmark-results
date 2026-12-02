package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.os.Bundle
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemBandBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemPresetBinding
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class Preset(
    val name: String,
    val gains: List<Int>
)

private data class Band(
    val frequency: String,
    var gain: Int
)

private data class Effect(
    val name: String,
    var percent: Int,
    var enabled: Boolean
)

private fun formatGain(value: Int): String {
    return if (value > 0) "+$value" else value.toString()
}

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var presetAdapter: PresetAdapter
    private lateinit var bandAdapter: BandAdapter
    private lateinit var effectAdapter: EffectAdapter

    private val presets = listOf(
        Preset("FLAT", listOf(0, 0, 0, 0, 0)),
        Preset("ROCK", listOf(5, 3, -1, 3, 5)),
        Preset("POP", listOf(-1, 2, 4, 5, 5)),
        Preset("HIP HOP", listOf(6, 5, 1, 2, 3)),
        Preset("JAZZ", listOf(3, 2, -2, 2, 4)),
        Preset("CLASSICAL", listOf(4, 2, -1, 2, 4))
    )

    private val bands = mutableListOf(
        Band("31Hz", -1),
        Band("62Hz", 2),
        Band("125Hz", 4),
        Band("250Hz", 5),
        Band("500Hz", 5)
    )

    private val effects = mutableListOf(
        Effect("Bass Boost", 29, true),
        Effect("Virtualizer", 0, false),
        Effect("Loudness", 0, false)
    )

    private var selectedPreset = "POP"
    private var equalizerEnabled = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }

        restoreState(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurePresets()
        configureBands()
        configureEffects()
        configureToolbar()
        renderPowerState()

        binding.presetBadge.text = selectedPreset
    }

    private fun configurePresets() {
        presetAdapter = PresetAdapter(presets, selectedPreset) { preset ->
            selectedPreset = preset.name
            bands.forEachIndexed { index, band ->
                band.gain = preset.gains[index]
            }

            binding.presetBadge.text = selectedPreset
            presetAdapter.select(selectedPreset)
            bandAdapter.notifyItemRangeChanged(0, bands.size)
        }

        binding.presetList.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = presetAdapter
            itemAnimator = null
        }
    }

    private fun configureBands() {
        bandAdapter = BandAdapter(bands) {
            if (selectedPreset != "CUSTOM") {
                selectedPreset = "CUSTOM"
                binding.presetBadge.text = selectedPreset
                presetAdapter.select(selectedPreset)
            }
        }

        binding.bandList.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 5)
            adapter = bandAdapter
            itemAnimator = null
        }
    }

    private fun configureEffects() {
        effectAdapter = EffectAdapter(effects)

        binding.effectList.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = effectAdapter
            itemAnimator = null
        }
    }

    private fun configureToolbar() {
        binding.backButton.setOnClickListener {
            finish()
        }

        binding.resetButton.setOnClickListener {
            selectedPreset = "POP"
            val pop = presets.first { it.name == "POP" }

            bands.forEachIndexed { index, band ->
                band.gain = pop.gains[index]
            }

            effects[0].apply {
                percent = 29
                enabled = true
            }
            effects[1].apply {
                percent = 0
                enabled = false
            }
            effects[2].apply {
                percent = 0
                enabled = false
            }

            equalizerEnabled = true
            binding.presetBadge.text = selectedPreset
            presetAdapter.select(selectedPreset)
            bandAdapter.notifyItemRangeChanged(0, bands.size)
            effectAdapter.notifyItemRangeChanged(0, effects.size)
            renderPowerState()
        }

        binding.powerButton.setOnClickListener {
            equalizerEnabled = !equalizerEnabled
            renderPowerState()
        }
    }

    private fun renderPowerState() {
        binding.powerButton.isSelected = equalizerEnabled
        binding.powerButton.contentDescription =
            if (equalizerEnabled) "关闭均衡器" else "开启均衡器"

        binding.equalizerPanel.alpha = if (equalizerEnabled) 1f else 0.45f
        binding.effectList.alpha = if (equalizerEnabled) 1f else 0.45f
        binding.presetList.alpha = if (equalizerEnabled) 1f else 0.45f

        presetAdapter.setControlsEnabled(equalizerEnabled)
        bandAdapter.setControlsEnabled(equalizerEnabled)
        effectAdapter.setControlsEnabled(equalizerEnabled)
    }

    private fun restoreState(state: Bundle?) {
        if (state == null) return

        selectedPreset = state.getString("selected_preset", "POP")
        equalizerEnabled = state.getBoolean("equalizer_enabled", true)

        state.getIntArray("band_gains")?.let { values ->
            bands.forEachIndexed { index, band ->
                values.getOrNull(index)?.let {
                    band.gain = it.coerceIn(-12, 12)
                }
            }
        }

        val percentages = state.getIntArray("effect_percentages")
        val enabledStates = state.getBooleanArray("effect_enabled")

        effects.forEachIndexed { index, effect ->
            percentages?.getOrNull(index)?.let {
                effect.percent = it.coerceIn(0, 100)
            }
            enabledStates?.getOrNull(index)?.let {
                effect.enabled = it
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("selected_preset", selectedPreset)
        outState.putBoolean("equalizer_enabled", equalizerEnabled)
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
    private var selectedName: String,
    private val onSelected: (Preset) -> Unit
) : RecyclerView.Adapter<PresetAdapter.Holder>() {

    private var controlsEnabled = true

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

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val selected = item.name == selectedName

        holder.binding.presetText.apply {
            text = item.name
            isSelected = selected
            isEnabled = controlsEnabled
            setTextColor(
                ContextCompat.getColor(
                    context,
                    if (selected) R.color.white else R.color.text_primary
                )
            )
            setTypeface(
                Typeface.DEFAULT,
                if (selected) Typeface.BOLD else Typeface.NORMAL
            )
            setOnClickListener {
                if (controlsEnabled) {
                    onSelected(item)
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun select(name: String) {
        val previousIndex = items.indexOfFirst { it.name == selectedName }
        val nextIndex = items.indexOfFirst { it.name == name }

        selectedName = name

        if (previousIndex >= 0) notifyItemChanged(previousIndex)
        if (nextIndex >= 0 && nextIndex != previousIndex) {
            notifyItemChanged(nextIndex)
        }
    }

    fun setControlsEnabled(enabled: Boolean) {
        if (controlsEnabled == enabled) return
        controlsEnabled = enabled
        notifyItemRangeChanged(0, itemCount)
    }
}

private class BandAdapter(
    private val items: List<Band>,
    private val onGainChanged: () -> Unit
) : RecyclerView.Adapter<BandAdapter.Holder>() {

    private var controlsEnabled = true

    class Holder(val binding: ItemBandBinding) :
        RecyclerView.ViewHolder(binding.root)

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
        val band = items[position]
        val binding = holder.binding

        binding.valueText.text = formatGain(band.gain)
        binding.frequencyText.text = band.frequency

        binding.bandSlider.apply {
            onValueChanged = null
            value = band.gain
            isEnabled = controlsEnabled
            contentDescription = context.getString(
                R.string.band_accessibility,
                band.frequency,
                formatGain(band.gain)
            )

            onValueChanged = { newValue ->
                band.gain = newValue
                binding.valueText.text = formatGain(newValue)
                contentDescription = context.getString(
                    R.string.band_accessibility,
                    band.frequency,
                    formatGain(newValue)
                )
                onGainChanged()
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun setControlsEnabled(enabled: Boolean) {
        if (controlsEnabled == enabled) return
        controlsEnabled = enabled
        notifyItemRangeChanged(0, itemCount)
    }
}

private class EffectAdapter(
    private val items: List<Effect>
) : RecyclerView.Adapter<EffectAdapter.Holder>() {

    private var controlsEnabled = true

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

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val effect = items[position]
        val binding = holder.binding

        fun render() {
            binding.percentText.text = "${effect.percent}%"
            binding.effectGauge.percent = effect.percent
            binding.effectGauge.active = effect.enabled
        }

        binding.effectName.text = effect.name
        render()

        binding.effectSwitch.apply {
            setOnCheckedChangeListener(null)
            isChecked = effect.enabled
            isEnabled = controlsEnabled
            contentDescription = context.getString(
                R.string.effect_switch_accessibility,
                effect.name
            )
            setOnCheckedChangeListener { _, checked ->
                effect.enabled = checked
                render()
            }
        }

        binding.effectGauge.apply {
            isEnabled = controlsEnabled
            setOnClickListener {
                if (controlsEnabled) {
                    effect.percent =
                        if (effect.percent >= 100) 0
                        else (effect.percent + 10).coerceAtMost(100)

                    effect.enabled = true
                    binding.effectSwitch.isChecked = true
                    render()
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun setControlsEnabled(enabled: Boolean) {
        if (controlsEnabled == enabled) return
        controlsEnabled = enabled
        notifyItemRangeChanged(0, itemCount)
    }
}

class VerticalBandView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density

    private val trackDrawable = requireNotNull(
        AppCompatResources.getDrawable(context, R.drawable.bg_track)
    ).mutate()

    private val fillDrawable = requireNotNull(
        AppCompatResources.getDrawable(context, R.drawable.bg_track_fill)
    ).mutate()

    private val handleDrawable = requireNotNull(
        AppCompatResources.getDrawable(context, R.drawable.ic_band_handle)
    ).mutate()

    var onValueChanged: ((Int) -> Unit)? = null

    var value: Int = 0
        set(newValue) {
            val boundedValue = newValue.coerceIn(-12, 12)
            if (field != boundedValue) {
                field = boundedValue
                invalidate()
            }
        }

    init {
        isClickable = true
        isFocusable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val trackWidth = (31f * density).coerceAtMost(width.toFloat())
        val left = (width - trackWidth) / 2f
        val right = left + trackWidth

        trackDrawable.setBounds(
            left.roundToInt(),
            0,
            right.roundToInt(),
            height
        )
        trackDrawable.draw(canvas)

        val thumbRadius = trackWidth / 2f
        val fraction = (value + 12f) / 24f
        val travel = (height - trackWidth).coerceAtLeast(1f)
        val centerY = thumbRadius + (1f - fraction) * travel

        fillDrawable.setBounds(
            left.roundToInt(),
            (centerY - thumbRadius).roundToInt(),
            right.roundToInt(),
            height
        )
        fillDrawable.draw(canvas)

        val iconHalf = 8.5f * density
        val centerX = width / 2f

        handleDrawable.setBounds(
            (centerX - iconHalf).roundToInt(),
            (centerY - iconHalf).roundToInt(),
            (centerX + iconHalf).roundToInt(),
            (centerY + iconHalf).roundToInt()
        )
        handleDrawable.draw(canvas)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent.requestDisallowInterceptTouchEvent(true)
                isPressed = true
                updateFromTouch(event.y)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                updateFromTouch(event.y)
                return true
            }

            MotionEvent.ACTION_UP -> {
                updateFromTouch(event.y)
                isPressed = false
                parent.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                isPressed = false
                parent.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }

        return super.onTouchEvent(event)
    }

    private fun updateFromTouch(y: Float) {
        val trackWidth = (31f * density).coerceAtMost(width.toFloat())
        val radius = trackWidth / 2f
        val travel = (height - trackWidth).coerceAtLeast(1f)
        val fraction = (1f - (y - radius) / travel).coerceIn(0f, 1f)
        setValueFromUser((fraction * 24f - 12f).roundToInt())
    }

    private fun setValueFromUser(newValue: Int) {
        val bounded = newValue.coerceIn(-12, 12)
        if (bounded == value) return
        value = bounded
        onValueChanged?.invoke(value)
        sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (!isEnabled) return super.onKeyDown(keyCode, event)

        return when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                setValueFromUser(value + 1)
                true
            }

            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                setValueFromUser(value - 1)
                true
            }

            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onInitializeAccessibilityNodeInfo(
        info: AccessibilityNodeInfo
    ) {
        super.onInitializeAccessibilityNodeInfo(info)

        info.className = SeekBar::class.java.name
        info.rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(
            AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT,
            -12f,
            12f,
            value.toFloat()
        )

        if (isEnabled) {
            info.addAction(
                AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD
            )
            info.addAction(
                AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD
            )
            info.addAction(
                AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS
            )
        }
    }

    override fun performAccessibilityAction(
        action: Int,
        arguments: Bundle?
    ): Boolean {
        if (!isEnabled) {
            return super.performAccessibilityAction(action, arguments)
        }

        return when (action) {
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> {
                setValueFromUser(value + 1)
                true
            }

            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> {
                setValueFromUser(value - 1)
                true
            }

            AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id -> {
                if (
                    arguments?.containsKey(
                        AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE
                    ) == true
                ) {
                    setValueFromUser(
                        arguments.getFloat(
                            AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE
                        ).roundToInt()
                    )
                    true
                } else {
                    false
                }
            }

            else -> super.performAccessibilityAction(action, arguments)
        }
    }
}

class EffectGaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val gaugeDrawable = requireNotNull(
        AppCompatResources.getDrawable(context, R.drawable.ic_gauge_track)
    ).mutate()

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple)
        style = Paint.Style.STROKE
        strokeWidth = 2.8f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val progressPath = Path()

    var percent: Int = 29
        set(value) {
            field = value.coerceIn(0, 100)
            invalidate()
        }

    var active: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (width <= 0 || height <= 0) return

        val scale = minOf(width / 106f, height / 100f)
        val offsetX = (width - 106f * scale) / 2f
        val offsetY = (height - 100f * scale) / 2f
        val saveCount = canvas.save()

        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        gaugeDrawable.setBounds(0, 0, 106, 100)
        gaugeDrawable.draw(canvas)

        val visiblePercent = if (active) percent else 0
        val sweepDegrees = 270f * visiblePercent / 100f

        if (visiblePercent > 0) {
            progressPath.reset()

            val steps = maxOf(24, (sweepDegrees * 1.5f).roundToInt())

            for (step in 0..steps) {
                val progress = step.toFloat() / steps
                val degrees = 135f + sweepDegrees * progress
                val angle = Math.toRadians(degrees.toDouble())

                val wave = sin(progress * Math.PI * 10.0).toFloat() *
                    sin(progress * Math.PI).toFloat() * 2.3f

                val radius = 44f + wave
                val x = 53f + radius * cos(angle).toFloat()
                val y = 52f + radius * sin(angle).toFloat()

                if (step == 0) {
                    progressPath.moveTo(x, y)
                } else {
                    progressPath.lineTo(x, y)
                }
            }

            canvas.drawPath(progressPath, progressPaint)
        }

        val markerAngle = Math.toRadians(
            (135f + sweepDegrees).toDouble()
        )
        val markerX = 53f + 44f * cos(markerAngle).toFloat()
        val markerY = 52f + 44f * sin(markerAngle).toFloat()

        markerPaint.color = ContextCompat.getColor(
            context,
            if (active) R.color.purple else R.color.gauge_marker_disabled
        )

        canvas.drawCircle(markerX, markerY, 6.3f, markerPaint)
        canvas.restoreToCount(saveCount)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
