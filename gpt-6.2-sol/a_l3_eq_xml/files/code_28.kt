package com.example.equalizer

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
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
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.equalizer.databinding.ActivityMainBinding
import com.example.equalizer.databinding.ItemBandBinding
import com.example.equalizer.databinding.ItemBandPageBinding
import com.example.equalizer.databinding.ItemEffectBinding
import com.example.equalizer.databinding.ItemPresetBinding
import java.text.NumberFormat
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private data class Preset(val name: String, val values: IntArray)
private data class Effect(val name: String, var level: Int, var active: Boolean)

private val presets = listOf(
    Preset("FLAT", intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
    Preset("ROCK", intArrayOf(5, 4, 2, -2, -3, 0, 2, 4, 5, 5)),
    Preset("POP", intArrayOf(-1, 2, 4, 5, 5, 3, 0, -1, -2, -2)),
    Preset("HIP HOP", intArrayOf(6, 5, 3, 0, -2, -1, 1, 3, 4, 4)),
    Preset("JAZZ", intArrayOf(3, 2, 1, 2, -1, -1, 0, 2, 3, 4)),
    Preset("CLASSICAL", intArrayOf(4, 3, 2, 1, -1, -1, 0, 2, 3, 4)),
    Preset("CUSTOM", IntArray(10))
)

private val frequencies = listOf(
    "31Hz", "62Hz", "125Hz", "250Hz", "500Hz",
    "1kHz", "2kHz", "4kHz", "8kHz", "16kHz"
)

private const val POP_INDEX = 2
private val customIndex = presets.lastIndex

private fun signed(value: Int): String = if (value > 0) "+$value" else value.toString()
private fun View.color(id: Int): Int = ContextCompat.getColor(context, id)
private fun View.dp(value: Float): Float = value * resources.displayMetrics.density

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var presetAdapter: PresetAdapter
    private lateinit var bandAdapter: BandAdapter
    private lateinit var effectAdapter: EffectAdapter

    private var selectedPreset = POP_INDEX
    private var powerOn = true
    private var gains = presets[POP_INDEX].values.copyOf()
    private var customGains = IntArray(frequencies.size)
    private val effects = listOf(
        Effect("Bass Boost", 29, true),
        Effect("Virtualizer", 0, false),
        Effect("Loudness", 0, false)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoreMockState(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowCompat.getInsetsController(window, binding.root).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }

        // The circular backgrounds are 32dp; the clickable icon views are 46dp.
        binding.back.bringToFront()
        binding.reset.bringToFront()
        binding.power.bringToFront()

        presetAdapter = PresetAdapter { index ->
            selectPreset(index)
        }
        bandAdapter = BandAdapter()
        effectAdapter = EffectAdapter()
        binding.presets.adapter = presetAdapter
        binding.effects.adapter = effectAdapter
        binding.bandPager.adapter = bandAdapter
        binding.bandPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = renderBank(position)
        })

        val bank = savedInstanceState?.getInt("bank", 0)?.coerceIn(0, 1) ?: 0
        binding.bandPager.setCurrentItem(bank, false)
        renderBank(bank)
        renderPreset()
        renderPower()

        binding.back.setOnClickListener { finish() }
        binding.firstBank.setOnClickListener { binding.bandPager.setCurrentItem(0, true) }
        binding.secondBank.setOnClickListener { binding.bandPager.setCurrentItem(1, true) }
        binding.power.setOnClickListener {
            powerOn = !powerOn
            renderPower()
            bandAdapter.notifyItemRangeChanged(0, bandAdapter.itemCount)
            effectAdapter.notifyItemRangeChanged(0, effectAdapter.itemCount)
        }
        binding.reset.setOnClickListener {
            if (selectedPreset == customIndex) {
                customGains.fill(0)
            }
            selectPreset(selectedPreset)
        }
    }

    private fun selectPreset(index: Int) {
        val previous = selectedPreset
        selectedPreset = index
        gains = if (index == customIndex) customGains.copyOf() else presets[index].values.copyOf()
        renderPreset(previous)
        bandAdapter.notifyItemRangeChanged(0, bandAdapter.itemCount)
    }

    private fun changeBand(index: Int, value: Int) {
        gains[index] = value
        customGains = gains.copyOf()
        if (selectedPreset != customIndex) {
            val previous = selectedPreset
            selectedPreset = customIndex
            renderPreset(previous)
        }
    }

    private fun renderPreset(previous: Int? = null) {
        binding.presetName.text = presets[selectedPreset].name
        if (previous != null) {
            presetAdapter.notifyItemChanged(previous)
            if (previous != selectedPreset) presetAdapter.notifyItemChanged(selectedPreset)
        }
    }

    private fun renderBank(index: Int) {
        binding.firstBank.isSelected = index == 0
        binding.firstDot.isSelected = index == 0
        binding.secondBank.isSelected = index == 1
        binding.secondDot.isSelected = index == 1
    }

    private fun renderPower() {
        binding.power.isSelected = powerOn
        binding.powerDisc.isSelected = powerOn
        binding.power.imageTintList = ColorStateList.valueOf(
            binding.power.color(if (powerOn) R.color.eq_white else R.color.eq_text)
        )
        binding.power.contentDescription = getString(
            if (powerOn) R.string.eq_power_on else R.string.eq_power_off
        )
        binding.reset.isEnabled = powerOn
        binding.reset.alpha = if (powerOn) 1f else 0.45f
        binding.bandPanel.alpha = if (powerOn) 1f else 0.55f
        binding.effects.alpha = if (powerOn) 1f else 0.55f
    }

    private fun restoreMockState(state: Bundle?) {
        if (state == null) return
        selectedPreset = state.getInt("preset", POP_INDEX).coerceIn(presets.indices)
        powerOn = state.getBoolean("power", true)
        state.getIntArray("gains")?.takeIf { it.size == gains.size }?.let { gains = it }
        state.getIntArray("custom")?.takeIf { it.size == gains.size }?.let { customGains = it }
        val levels = state.getIntArray("effectLevels")
        val enabled = state.getBooleanArray("effectStates")
        effects.forEachIndexed { index, effect ->
            levels?.getOrNull(index)?.let { effect.level = it }
            enabled?.getOrNull(index)?.let { effect.active = it }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("preset", selectedPreset)
        outState.putBoolean("power", powerOn)
        outState.putIntArray("gains", gains.copyOf())
        outState.putIntArray("custom", customGains.copyOf())
        outState.putInt("bank", binding.bandPager.currentItem)
        outState.putIntArray("effectLevels", effects.map { it.level }.toIntArray())
        outState.putBooleanArray("effectStates", effects.map { it.active }.toBooleanArray())
    }

    private class PresetHolder(val ui: ItemPresetBinding) : RecyclerView.ViewHolder(ui.root)

    private inner class PresetAdapter(private val onClick: (Int) -> Unit) :
        RecyclerView.Adapter<PresetHolder>() {

        override fun getItemCount() = presets.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            PresetHolder(ItemPresetBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: PresetHolder, position: Int) {
            holder.ui.chip.apply {
                val picked = position == selectedPreset
                text = presets[position].name
                isSelected = picked
                typeface = Typeface.create("sans-serif", if (picked) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(color(if (picked) R.color.eq_white else R.color.eq_text))
                setOnClickListener {
                    val current = holder.bindingAdapterPosition
                    if (current != RecyclerView.NO_POSITION) onClick(current)
                }
            }
        }
    }

    private class BandHolder(ui: ItemBandPageBinding) : RecyclerView.ViewHolder(ui.root) {
        val bands = listOf(ui.band0, ui.band1, ui.band2, ui.band3, ui.band4)
    }

    private inner class BandAdapter : RecyclerView.Adapter<BandHolder>() {
        override fun getItemCount() = 2

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            BandHolder(ItemBandPageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: BandHolder, position: Int) {
            holder.bands.forEachIndexed { column, cell ->
                val index = position * holder.bands.size + column
                val frequency = frequencies[index]
                cell.frequency.text = frequency
                cell.slider.isEnabled = powerOn
                cell.slider.setProgress(gains[index])
                renderGain(cell, frequency, gains[index])
                cell.slider.onUserChange = { value ->
                    changeBand(index, value)
                    renderGain(cell, frequency, value)
                }
            }
        }

        private fun renderGain(cell: ItemBandBinding, frequency: String, gain: Int) {
            val value = signed(gain)
            cell.gain.text = value
            cell.slider.contentDescription = getString(R.string.eq_band_description, frequency, value)
        }
    }

    private class EffectHolder(val ui: ItemEffectBinding) : RecyclerView.ViewHolder(ui.root)

    private inner class EffectAdapter : RecyclerView.Adapter<EffectHolder>() {
        override fun getItemCount() = effects.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            EffectHolder(ItemEffectBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: EffectHolder, position: Int) {
            val ui = holder.ui
            val effect = effects[position]
            ui.name.text = effect.name
            ui.toggle.setOnCheckedChangeListener(null)
            ui.toggle.isChecked = effect.active
            ui.toggle.isEnabled = powerOn
            ui.toggle.contentDescription = getString(R.string.eq_toggle_effect, effect.name)
            ui.dial.isEnabled = powerOn
            renderEffect(ui, effect)

            ui.toggle.setOnCheckedChangeListener { _, checked ->
                effect.active = checked
                renderEffect(ui, effect)
            }
            ui.dial.onUserChange = { level ->
                effect.level = level
                if (!effect.active) ui.toggle.isChecked = true
                renderEffect(ui, effect)
            }
        }

        private fun renderEffect(ui: ItemEffectBinding, effect: Effect) {
            val displayLevel = if (effect.active) effect.level else 0
            val percent = NumberFormat.getPercentInstance().format(displayLevel / 100.0)
            ui.percent.text = percent
            ui.dial.active = effect.active
            ui.dial.setProgress(displayLevel)
            ui.dial.contentDescription = getString(R.string.eq_effect_description, effect.name, percent)
            ui.switchIcon.setImageState(
                if (effect.active) intArrayOf(android.R.attr.state_checked) else intArrayOf(),
                false
            )
        }
    }
}

abstract class LevelControl(
    context: Context,
    attrs: AttributeSet?,
    private val minimum: Int,
    private val maximum: Int,
    initial: Int,
    private val vertical: Boolean
) : View(context, attrs) {

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var startX = 0f
    private var startY = 0f
    private var tracking = false
    private var dragging = false

    protected var progress = initial
        private set

    var onUserChange: ((Int) -> Unit)? = null

    init {
        isFocusable = true
        isClickable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    fun setProgress(value: Int) {
        val clamped = value.coerceIn(minimum, maximum)
        if (clamped == progress) return
        progress = clamped
        invalidate()
    }

    protected abstract fun valueAt(x: Float, y: Float): Int

    private fun changeFromUser(value: Int): Boolean {
        val next = value.coerceIn(minimum, maximum)
        if (next == progress) return false
        setProgress(next)
        onUserChange?.invoke(next)
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.x
                startY = event.y
                tracking = true
                dragging = false
                if (vertical) parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!tracking) return false
                val dx = event.x - startX
                val dy = event.y - startY
                if (!dragging && hypot(dx, dy) > touchSlop) {
                    if (vertical && kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                        tracking = false
                        parent?.requestDisallowInterceptTouchEvent(false)
                        return true
                    }
                    dragging = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                }
                if (dragging) changeFromUser(valueAt(event.x, event.y))
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (tracking) {
                    val changed = changeFromUser(valueAt(event.x, event.y))
                    if (!dragging) performClick()
                    if (changed || dragging) sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED)
                }
                endGesture()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                endGesture()
                return true
            }
            else -> return super.onTouchEvent(event)
        }
    }

    private fun endGesture() {
        tracking = false
        dragging = false
        parent?.requestDisallowInterceptTouchEvent(false)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (isEnabled) {
            val step = when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_PLUS -> 1
                KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_MINUS -> -1
                else -> 0
            }
            if (step != 0 && changeFromUser(progress + step)) {
                sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun getAccessibilityClassName(): CharSequence = SeekBar::class.java.name

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(
            AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT,
            minimum.toFloat(),
            maximum.toFloat(),
            progress.toFloat()
        )
        if (isEnabled) {
            if (progress < maximum) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
            if (progress > minimum) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
            if (android.os.Build.VERSION.SDK_INT >= 24) {
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS)
            }
        }
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean {
        if (isEnabled) {
            val step = if (vertical) 1 else 5
            val requested = when {
                action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> progress + step
                action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> progress - step
                android.os.Build.VERSION.SDK_INT >= 24 &&
                    action == AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id ->
                    arguments?.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)?.roundToInt()
                else -> null
            }
            if (requested != null && changeFromUser(requested)) {
                sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED)
                return true
            }
        }
        return super.performAccessibilityAction(action, arguments)
    }
}

class BandSlider @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LevelControl(context, attrs, -12, 12, 4, vertical = true) {

    private val track = requireNotNull(AppCompatResources.getDrawable(context, R.drawable.bg_eq_slider_track))
    private val fill = requireNotNull(AppCompatResources.getDrawable(context, R.drawable.bg_eq_slider_fill))
    private val thumb = requireNotNull(AppCompatResources.getDrawable(context, R.drawable.ic_eq_thumb))

    private fun neutralY() = height / 2f + dp(0.5f)
    private fun unitsToPixels() = dp(4.5f)

    override fun valueAt(x: Float, y: Float): Int =
        ((neutralY() - y) / unitsToPixels()).roundToInt()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val trackWidth = min(width, dp(31f).roundToInt())
        val left = (width - trackWidth) / 2
        val right = left + trackWidth
        val center = (left + right) / 2f
        val thumbY = neutralY() - progress * unitsToPixels()
        val radius = trackWidth / 2f
        track.setBounds(left, 0, right, height)
        track.draw(canvas)
        fill.setBounds(left, (thumbY - radius).roundToInt().coerceIn(0, height), right, height)
        fill.draw(canvas)

        val halfThumb = dp(8f)
        thumb.setBounds(
            (center - halfThumb).roundToInt(), (thumbY - halfThumb).roundToInt(),
            (center + halfThumb).roundToInt(), (thumbY + halfThumb).roundToInt()
        )
        thumb.draw(canvas)
    }
}

class EffectDial @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LevelControl(context, attrs, 0, 100, 29, vertical = false) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bounds = RectF()
    private val wave = Path()
    private val trackColor = color(R.color.eq_track)
    private val accentColor = color(R.color.eq_accent)
    private val idleColor = color(R.color.eq_secondary)

    var active = true
        set(value) {
            field = value
            invalidate()
        }

    override fun valueAt(x: Float, y: Float): Int {
        val dx = x - width / 2f
        val dy = y - height / 2f
        if (hypot(dx, dy) < dp(14f)) return progress
        val angle = Math.toDegrees(atan2(dy, dx).toDouble())
        val distance = (angle - 135.0 + 720.0) % 360.0
        return when {
            distance <= 270.0 -> (distance / 270.0 * 100.0).roundToInt()
            distance < 315.0 -> 100
            else -> 0
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = (min(cx, cy) - dp(5f)).coerceAtLeast(0f)
        if (radius == 0f) return

        bounds.set(cx - radius, cy - radius, cx + radius, cy + radius)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(3f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.color = trackColor
        canvas.drawArc(bounds, 135f, 270f, false, paint)

        val sweep = if (active) 270f * progress / 100f else 0f
        if (sweep > 0f) {
            // Taper the oscillation at both ends so the wave meets the thumb cleanly.
            wave.reset()
            val steps = (sweep * 1.5f).roundToInt().coerceAtLeast(2)
            for (step in 0..steps) {
                val fraction = step.toFloat() / steps
                val degrees = fraction * sweep
                val angle = Math.toRadians((135f + degrees).toDouble())
                val taper = min(1f, min(degrees, sweep - degrees) / 9f)
                val wiggle = sin(Math.toRadians(degrees.toDouble() * 18.0)).toFloat()
                val r = radius + dp(2.6f) * wiggle * taper
                val x = cx + cos(angle).toFloat() * r
                val y = cy + sin(angle).toFloat() * r
                if (step == 0) wave.moveTo(x, y) else wave.lineTo(x, y)
            }
            paint.color = accentColor
            canvas.drawPath(wave, paint)
        }

        val angle = Math.toRadians((135f + sweep).toDouble())
        paint.style = Paint.Style.FILL
        paint.color = if (active) accentColor else idleColor
        canvas.drawCircle(
            cx + cos(angle).toFloat() * radius,
            cy + sin(angle).toFloat() * radius,
            dp(6f),
            paint
        )
    }
}
