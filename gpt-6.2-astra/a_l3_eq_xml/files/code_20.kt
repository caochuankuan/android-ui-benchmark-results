package com.example.equalizer

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.equalizer.databinding.*

class MainActivity : Activity() {
    private lateinit var b: ActivityMainBinding
    private val curves = linkedMapOf(
        "FLAT" to IntArray(10),
        "ROCK" to intArrayOf(5, 4, 2, 0, -2, -1, 2, 4, 5, 4),
        "POP" to intArrayOf(-1, 2, 4, 5, 5, 3, 1, 0, 2, 4),
        "HIP HOP" to intArrayOf(6, 5, 3, 1, -1, -1, 1, 2, 3, 4),
        "JAZZ" to intArrayOf(3, 2, 1, 2, -1, -1, 0, 2, 3, 4))
    private val names = listOf("Bass Boost", "Virtualizer", "Loudness")
    private var amounts = intArrayOf(29, 0, 0)
    private var switches = booleanArrayOf(true, false, false)
    private var powered = true

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.panel.preset = state?.getString("preset") ?: "POP"
        b.panel.gains = state?.getIntArray("gains") ?: curves.getValue("POP").clone()
        b.panel.page = state?.getInt("page") ?: 0
        powered = state?.getBoolean("power", true) ?: true
        amounts = state?.getIntArray("amounts") ?: amounts
        switches = state?.getBooleanArray("switches") ?: switches
        b.presets.adapter = Rows(curves.size, { ItemPresetBinding.inflate(layoutInflater, it, false).root }) { v, i ->
            val t = ItemPresetBinding.bind(v).root
            val key = curves.keys.elementAt(i)
            t.text = key; t.isSelected = key == b.panel.preset; t.isEnabled = powered
            t.setTextColor(getColor(if (t.isSelected) R.color.white else R.color.ink))
            t.setOnClickListener { b.panel.preset = key; b.panel.gains = curves.getValue(key).clone(); refresh() }
        }
        b.effects.adapter = Rows(names.size, { ItemEffectBinding.inflate(LayoutInflater.from(it.context), it, false).root }) { v, i ->
            val row = ItemEffectBinding.bind(v)
            row.name.text = names[i]; row.toggle.contentDescription = names[i]
            row.toggle.setOnCheckedChangeListener(null)
            row.toggle.isChecked = switches[i]; row.toggle.isEnabled = powered
            row.dial.engaged = switches[i]; row.dial.value = amounts[i]; row.dial.isEnabled = powered
            row.dial.contentDescription = "${names[i]} intensity"; row.dial.invalidate()
            row.dial.onValue = { amounts[i] = it }
            row.toggle.setOnCheckedChangeListener { _, on -> switches[i] = on; row.dial.engaged = on; row.dial.invalidate() }
        }
        b.panel.onEdit = { b.presets.adapter?.notifyDataSetChanged() }
        b.back.setOnClickListener { finish() }; b.bands.setOnClickListener { b.panel.flip() }
        b.power.setOnClickListener { powered = !powered; refresh() }; refresh()
    }
    private fun refresh() {
        b.power.isSelected = powered; b.power.setColorFilter(getColor(if (powered) R.color.white else R.color.ink))
        b.panel.isEnabled = powered; b.bands.isEnabled = powered; b.panel.invalidate()
        listOf(b.panel, b.presets, b.effects).forEach { it.alpha = if (powered) 1f else 0.48f }
        b.presets.adapter?.notifyDataSetChanged(); b.effects.adapter?.notifyDataSetChanged()
    }
    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putString("preset", b.panel.preset); out.putIntArray("gains", b.panel.gains); out.putInt("page", b.panel.page)
        out.putBoolean("power", powered); out.putIntArray("amounts", amounts); out.putBooleanArray("switches", switches)
    }
    private class Rows(val count: Int, val create: (ViewGroup) -> View, val bind: (View, Int) -> Unit) : RecyclerView.Adapter<Rows.Holder>() {
        class Holder(v: View) : RecyclerView.ViewHolder(v)
        override fun getItemCount() = count
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(create(parent))
        override fun onBindViewHolder(holder: Holder, position: Int) = bind(holder.itemView, position)
    }
}
