package com.example.pixelmusic

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemDailyTrackBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import java.io.IOException
import kotlin.math.roundToInt

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding
    private val preferences by lazy { getSharedPreferences("pixelmusic", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configureInsets()

        val art = CoverArt(this)
        val quickPicks = QuickPickAdapter(art, ::showTrack)
        val dailyMix = DailyTrackAdapter(art, ::showTrack, ::showTrackMenu)
        binding.quickList.adapter = quickPicks
        binding.dailyList.adapter = dailyMix

        val byId = dailyTracks.associateBy(Track::id)
        var dailyOrder = savedInstanceState?.getStringArrayList(STATE_ORDER)
            ?.mapNotNull { byId[it] }
            ?.takeIf { it.size == dailyTracks.size }
            ?: dailyTracks

        quickPicks.submitList(quickTracks)
        dailyMix.submitList(dailyOrder)

        art.bind(binding.coverBack, "sticker_back", R.color.cover_rose, tintBackground = false)
        art.bind(binding.coverMiddle, "sticker_middle", R.color.cover_blue, tintBackground = false)
        art.bind(binding.coverFront, "sticker_front", R.color.cover_gold, tintBackground = false)

        binding.nextButton.setOnClickListener {
            val layout = binding.quickList.layoutManager as LinearLayoutManager
            val last = layout.findLastCompletelyVisibleItemPosition()
            val target = when {
                last == RecyclerView.NO_POSITION -> 0
                last >= quickPicks.itemCount - 1 -> 0
                else -> last + 1
            }
            if (quickPicks.itemCount > 0) binding.quickList.smoothScrollToPosition(target)
        }

        binding.shuffleButton.setOnClickListener {
            val shuffled = dailyOrder.shuffled()
            dailyOrder = if (shuffled == dailyOrder) shuffled.drop(1) + shuffled.first() else shuffled
            dailyMix.submitList(dailyOrder)
            if (preferences.getBoolean(PREF_SHUFFLE_FEEDBACK, true)) {
                Toast.makeText(this, R.string.shuffled, Toast.LENGTH_SHORT).show()
            }
        }

        binding.cloudButton.setOnClickListener {
            AlertDialog.Builder(this).setTitle(R.string.cloud).setMessage(R.string.cloud_message)
                .setPositiveButton(android.R.string.ok, null).show()
        }

        binding.settingsButton.setOnClickListener { showSettings() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        val adapter = binding.dailyList.adapter as DailyTrackAdapter
        outState.putStringArrayList(STATE_ORDER, ArrayList(adapter.currentList.map(Track::id)))
        super.onSaveInstanceState(outState)
    }

    private fun configureInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val safe = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(left = safe.left, top = safe.top, right = safe.right, bottom = safe.bottom)
            windowInsets
        }
        WindowCompat.getInsetsController(window, binding.root).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun showSettings() {
        val options = arrayOf(getString(R.string.shuffle_feedback))
        val checked = booleanArrayOf(preferences.getBoolean(PREF_SHUFFLE_FEEDBACK, true))
        AlertDialog.Builder(this).setTitle(R.string.settings)
            .setMultiChoiceItems(options, checked) { _, _, enabled ->
                preferences.edit().putBoolean(PREF_SHUFFLE_FEEDBACK, enabled).apply()
            }
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun showTrack(track: Track) {
        AlertDialog.Builder(this).setTitle(track.title).setMessage(track.artist)
            .setPositiveButton(android.R.string.ok, null).show()
    }

    private fun showTrackMenu(anchor: View, track: Track) {
        PopupMenu(this, anchor).apply {
            menu.add(R.string.track_details)
            setOnMenuItemClickListener {
                showTrack(track)
                true
            }
            show()
        }
    }

    private companion object {
        const val STATE_ORDER = "daily_order"
        const val PREF_SHUFFLE_FEEDBACK = "shuffle_feedback"
    }
}

private data class Track(val id: String, val title: String, val artist: String, val coverColor: Int)

private val quickTracks = listOf(
    Track("jind", "Jind Mahi (Remix)", "Mastane, Raaginder, PAV4N", R.color.cover_gold),
    Track("zikar", "Zikar", "Rito Riba, Saaheal", R.color.cover_rose),
    Track("mangda", "Mangda Wa", "Talwiinder, Kidjaywest", R.color.cover_blue),
    Track("khayaal", "Khayaal", "Talwiinder, NDS", R.color.cover_green),
    Track("afreen", "Afreen Afreen", "Rahat Fateh Ali Khan, Momina Mustehsan", R.color.cover_gold)
)

private val dailyTracks = listOf(
    Track("attach", "Attach", "Sidhu Moose Wala, Steel Banglez, Fredo", R.color.cover_rose),
    Track("levels", "Levels", "Sidhu Moose Wala, Sunny Malton", R.color.cover_blue),
    Track("same_beef", "Same Beef", "Bohemia, Sidhu Moose Wala", R.color.cover_green)
)

private object TrackDiff : DiffUtil.ItemCallback<Track>() {
    override fun areItemsTheSame(oldItem: Track, newItem: Track) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Track, newItem: Track) = oldItem == newItem
}

private class QuickPickAdapter(
    private val art: CoverArt,
    private val onClick: (Track) -> Unit
) : ListAdapter<Track, QuickPickAdapter.Holder>(TrackDiff) {

    class Holder(val binding: ItemQuickPickBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemQuickPickBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val track = getItem(position)
        with(holder.binding) {
            title.text = track.title
            artist.text = track.artist
            this@QuickPickAdapter.art.bind(art, track.id, track.coverColor)
            root.setOnClickListener { onClick(track) }
        }
    }
}

private class DailyTrackAdapter(
    private val art: CoverArt,
    private val onClick: (Track) -> Unit,
    private val onMore: (View, Track) -> Unit
) : ListAdapter<Track, DailyTrackAdapter.Holder>(TrackDiff) {

    class Holder(val binding: ItemDailyTrackBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemDailyTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val track = getItem(position)
        with(holder.binding) {
            title.text = track.title
            artist.text = track.artist
            this@DailyTrackAdapter.art.bind(art, track.id, track.coverColor)
            more.contentDescription = root.context.getString(R.string.track_options, track.title)
            more.setOnClickListener { onMore(it, track) }
            root.setOnClickListener { onClick(track) }
        }
    }
}

private class CoverArt(activity: Activity) {
    private val images: Map<String, Bitmap> = try {
        activity.assets.open("pixelmusic_reference.png").use { stream ->
            BitmapFactory.decodeStream(stream)?.let(::extractCovers).orEmpty()
        }
    } catch (_: IOException) {
        emptyMap()
    }

    fun bind(view: ImageView, key: String, fallbackColor: Int, tintBackground: Boolean = true) {
        val bitmap = images[key]
        view.backgroundTintList = if (bitmap == null && tintBackground) {
            ColorStateList.valueOf(ContextCompat.getColor(view.context, fallbackColor))
        } else {
            null
        }
        if (bitmap == null) view.setImageResource(R.drawable.art_fallback) else view.setImageBitmap(bitmap)
    }

    private fun extractCovers(source: Bitmap): Map<String, Bitmap> {
        fun crop(left: Int, top: Int, right: Int, bottom: Int): Bitmap {
            val x = (left * source.width / 341f).roundToInt().coerceIn(0, source.width - 1)
            val y = (top * source.height / 581f).roundToInt().coerceIn(0, source.height - 1)
            val r = (right * source.width / 341f).roundToInt().coerceIn(x + 1, source.width)
            val b = (bottom * source.height / 581f).roundToInt().coerceIn(y + 1, source.height)
            return Bitmap.createBitmap(source, x, y, r - x, b - y)
        }

        return mapOf(
            "jind" to crop(16, 138, 132, 254),
            "zikar" to crop(141, 138, 257, 254),
            "mangda" to fillPartialCover(crop(272, 143, 338, 248)),
            "attach" to crop(32, 519, 71, 558),
            "sticker_back" to crop(234, 460, 261, 487),
            "sticker_middle" to crop(252, 454, 283, 485),
            "sticker_front" to crop(275, 452, 313, 490)
        )
    }

    private fun fillPartialCover(partial: Bitmap): Bitmap {
        val side = partial.height.coerceAtLeast(partial.width)
        val output = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val destination = Rect(0, 0, partial.width, side)
        canvas.drawBitmap(partial, null, destination, null)
        canvas.save()
        canvas.translate(partial.width * 2f, 0f)
        canvas.scale(-1f, 1f)
        canvas.drawBitmap(partial, null, destination, null)
        canvas.restore()
        return output
    }
}
