package com.example.husn

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.SeekBar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.husn.databinding.ActivityMainBinding
import com.example.husn.databinding.ItemTrackBinding
import java.util.Locale

private data class Track(val name: String, val artist: String, val seconds: Int)
private fun time(s: Int) = String.format(Locale.ROOT, "%02d:%02d", s / 60, s % 60)

class MainActivity : Activity() {
    private lateinit var b: ActivityMainBinding
    private val tracks = listOf(Track("Husn", "Anuv Jain", 217), Track("Husn (Demo)", "Anuv Jain", 174), Track("Husn (Instrumental)", "Anuv Jain", 203))
    private val handler = Handler(Looper.getMainLooper())
    private var index = 0
    private var position = 4
    private var playing = true
    private var shuffle = false
    private var repeat = false
    private var dragging = false
    private val favorites = mutableSetOf<Int>()
    private val tick = object : Runnable {
        override fun run() {
            if (playing && !dragging) {
                if (position < tracks[index].seconds) position++ else select(if (repeat) index else following())
                render()
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.cover.clipToOutline = true
        state?.let { index = it.getInt("index"); position = it.getInt("position"); playing = it.getBoolean("playing"); shuffle = it.getBoolean("shuffle"); repeat = it.getBoolean("repeat"); favorites.addAll(it.getIntArray("favorites").orEmptyList()) }
        b.down.setOnClickListener { finish() }
        b.play.setOnClickListener { playing = !playing; render() }
        b.next.setOnClickListener { select(following()) }
        b.prev.setOnClickListener { select(if (position > 3) index else (index + tracks.size - 1) % tracks.size) }
        b.shuffle.setOnClickListener { shuffle = !shuffle; render() }
        b.repeat.setOnClickListener { repeat = !repeat; render() }
        b.heart.setOnClickListener { if (!favorites.add(index)) favorites.remove(index); render() }
        b.output.setOnClickListener { message("Audio output", "This device") }
        b.details.setOnClickListener { val t = tracks[index]; message(t.name, "${t.artist}\n${time(t.seconds)} · HI-RES LOSSLESS") }
        b.queue.setOnClickListener { showQueue() }
        b.more.setOnClickListener {
            PopupMenu(this, b.more).apply {
                menu.add("Play queue").setOnMenuItemClickListener { showQueue(); true }
                menu.add("Track information").setOnMenuItemClickListener { b.details.performClick(); true }
            }.show()
        }
        b.seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, value: Int, user: Boolean) { if (user) { position = value; b.elapsed.text = time(value) } }
            override fun onStartTrackingTouch(bar: SeekBar) { dragging = true }
            override fun onStopTrackingTouch(bar: SeekBar) { dragging = false }
        })
        render()
    }

    private fun IntArray?.orEmptyList(): List<Int> = this?.toList() ?: emptyList()
    private fun following() = if (shuffle) tracks.indices.filter { it != index }.random() else (index + 1) % tracks.size
    private fun select(i: Int) { index = i; position = 0; playing = true; render() }
    private fun message(title: String, text: String) { AlertDialog.Builder(this).setTitle(title).setMessage(text).setPositiveButton("OK", null).show() }
    private fun render() = with(b) {
        val t = tracks[index]
        title.text = t.name; artist.text = t.artist; duration.text = time(t.seconds); elapsed.text = time(position)
        seek.max = t.seconds; seek.progress = position
        play.text = if (playing) "❚❚" else "▶︎"; play.contentDescription = if (playing) "Pause" else "Play"
        heart.text = if (index in favorites) "♥" else "♡"
        this.shuffle.setTextColor(if (this@MainActivity.shuffle) 0xff008461.toInt() else 0xff182c27.toInt())
        this.repeat.setTextColor(if (this@MainActivity.repeat) 0xff008461.toInt() else 0xff182c27.toInt())
    }
    private fun showQueue() {
        val list = RecyclerView(this).apply { layoutManager = LinearLayoutManager(this@MainActivity) }
        val dialog = AlertDialog.Builder(this).setTitle("Play queue").setView(list).setNegativeButton("Close", null).create()
        list.adapter = QueueAdapter(tracks) { select(it); dialog.dismiss() }
        dialog.show()
    }
    override fun onResume() { super.onResume(); handler.postDelayed(tick, 1000) }
    override fun onPause() { handler.removeCallbacks(tick); super.onPause() }
    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putInt("index", index); out.putInt("position", position); out.putBoolean("playing", playing)
        out.putBoolean("shuffle", shuffle); out.putBoolean("repeat", repeat); out.putIntArray("favorites", favorites.toIntArray())
    }
}

private class QueueAdapter(private val tracks: List<Track>, private val choose: (Int) -> Unit) : RecyclerView.Adapter<QueueAdapter.Row>() {
    class Row(val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, type: Int) = Row(ItemTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun getItemCount() = tracks.size
    override fun onBindViewHolder(holder: Row, position: Int) {
        val t = tracks[position]
        holder.binding.root.text = "${t.name} · ${t.artist}     ${time(t.seconds)}"
        holder.binding.root.setOnClickListener { choose(position) }
    }
}