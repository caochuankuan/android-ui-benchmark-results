package com.example.pixelmusic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.example.pixelmusic.databinding.ActivityMainBinding
import com.example.pixelmusic.databinding.ItemQuickPickBinding
import com.example.pixelmusic.databinding.ItemSongBinding

data class MusicTrack(
    val id: Long,
    val title: String,
    val artists: String,
    val coverUrl: String
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var quickPickAdapter: QuickPickAdapter
    private lateinit var songAdapter: SongAdapter

    private val quickPicks: List<MusicTrack> = listOf(
        MusicTrack(
            id = 1L,
            title = "Jind Mahi (Remix)",
            artists = "Mastane, Raaginder, Music",
            coverUrl = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=360&h=360&fit=crop"
        ),
        MusicTrack(
            id = 2L,
            title = "Zikar",
            artists = "Rito Riba, Saaheal",
            coverUrl = "https://images.unsplash.com/photo-1516280440614-37939bbacd81?w=360&h=360&fit=crop"
        ),
        MusicTrack(
            id = 3L,
            title = "Mangda Wanga",
            artists = "Talwiinder, Kid",
            coverUrl = "https://images.unsplash.com/photo-1511379938547-c1f69419868d?w=360&h=360&fit=crop"
        ),
        MusicTrack(
            id = 4L,
            title = "Husn",
            artists = "Anuv Jain",
            coverUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=360&h=360&fit=crop"
        ),
        MusicTrack(
            id = 5L,
            title = "Ishq",
            artists = "Faheem Abdullah, Rauhan Malik",
            coverUrl = "https://images.unsplash.com/photo-1472396961693-142e6e269027?w=360&h=360&fit=crop"
        )
    )

    private val dailyMix: List<MusicTrack> = listOf(
        MusicTrack(
            id = 101L,
            title = "Attach",
            artists = "Sidhu Moose Wala, Steel Banglez",
            coverUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=160&h=160&fit=crop"
        ),
        MusicTrack(
            id = 102L,
            title = "Softly",
            artists = "Karan Aujla, Ikky",
            coverUrl = "https://images.unsplash.com/photo-1493225457124-a3eb161ffa5f?w=160&h=160&fit=crop"
        ),
        MusicTrack(
            id = 103L,
            title = "With You",
            artists = "AP Dhillon",
            coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=160&h=160&fit=crop"
        ),
        MusicTrack(
            id = 104L,
            title = "Winning Speech",
            artists = "Karan Aujla, Mxrci",
            coverUrl = "https://images.unsplash.com/photo-1506157786151-b8491531f063?w=160&h=160&fit=crop"
        ),
        MusicTrack(
            id = 105L,
            title = "Born To Shine",
            artists = "Diljit Dosanjh",
            coverUrl = "https://images.unsplash.com/photo-1507838153414-b4b713384a76?w=160&h=160&fit=crop"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureSystemBars()
        configureLists()
        configureActions()
    }

    private fun configureSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        WindowInsetsControllerCompat(window, binding.root).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true

            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            hide(WindowInsetsCompat.Type.statusBars())
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val navigationBars = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars()
            )

            val displayCutout = insets.getInsets(
                WindowInsetsCompat.Type.displayCutout()
            )

            view.updatePadding(
                left = displayCutout.left,
                top = displayCutout.top,
                right = displayCutout.right,
                bottom = navigationBars.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun configureLists() {
        quickPickAdapter = QuickPickAdapter(
            tracks = quickPicks,
            onTrackClick = ::onTrackSelected
        )

        binding.quickPicksRecycler.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                RecyclerView.HORIZONTAL,
                false
            )

            adapter = quickPickAdapter
            setHasFixedSize(true)
            itemAnimator = null
        }

        songAdapter = SongAdapter(
            initialTracks = dailyMix,
            onTrackClick = ::onTrackSelected,
            onMoreClick = ::showTrackMenu
        )

        binding.songsRecycler.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = songAdapter
            isNestedScrollingEnabled = false
            itemAnimator = null
        }
    }

    private fun configureActions() {
        binding.cloudButton.setOnClickListener {
            showMessage("音乐库：共 ${dailyMix.size} 首歌曲")
        }

        binding.settingsButton.setOnClickListener { anchor ->
            PopupMenu(this, anchor).apply {
                menu.add(0, 1, 0, "标准音质")
                menu.add(0, 2, 1, "高品质音质")
                menu.add(0, 3, 2, "关于 PixelMusic")

                setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        1 -> showMessage("已选择标准音质")
                        2 -> showMessage("已选择高品质音质")
                        3 -> showMessage("PixelMusic · 音乐推荐页面")
                    }

                    true
                }

                show()
            }
        }

        binding.morePicksButton.setOnClickListener {
            val layoutManager =
                binding.quickPicksRecycler.layoutManager as LinearLayoutManager

            val currentPosition =
                layoutManager.findFirstVisibleItemPosition().coerceAtLeast(0)

            val nextPosition = if (currentPosition + 2 < quickPickAdapter.itemCount) {
                currentPosition + 2
            } else {
                0
            }

            binding.quickPicksRecycler.smoothScrollToPosition(nextPosition)
        }

        binding.shuffleButton.setOnClickListener { view ->
            val shuffledTracks = dailyMix.shuffled()
            songAdapter.replaceTracks(shuffledTracks)

            view.animate()
                .rotationBy(180f)
                .setDuration(240L)
                .start()

            showMessage("已随机排序，第一首：${shuffledTracks.first().title}")
        }
    }

    private fun onTrackSelected(track: MusicTrack) {
        showMessage("已选择：${track.title} · ${track.artists}")
    }

    private fun showTrackMenu(anchor: View, track: MusicTrack) {
        PopupMenu(this, anchor).apply {
            menu.add(0, 1, 0, "下一首播放")
            menu.add(0, 2, 1, "收藏歌曲")
            menu.add(0, 3, 2, "查看歌手")

            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> showMessage("已加入待播队列：${track.title}")
                    2 -> showMessage("已收藏：${track.title}")
                    3 -> showMessage(track.artists)
                }

                true
            }

            show()
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

class QuickPickAdapter(
    private val tracks: List<MusicTrack>,
    private val onTrackClick: (MusicTrack) -> Unit
) : RecyclerView.Adapter<QuickPickAdapter.QuickPickViewHolder>() {

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long {
        return tracks[position].id
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): QuickPickViewHolder {
        val binding = ItemQuickPickBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return QuickPickViewHolder(binding, onTrackClick)
    }

    override fun onBindViewHolder(
        holder: QuickPickViewHolder,
        position: Int
    ) {
        holder.bind(tracks[position])
    }

    override fun getItemCount(): Int {
        return tracks.size
    }

    class QuickPickViewHolder(
        private val binding: ItemQuickPickBinding,
        private val onTrackClick: (MusicTrack) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(track: MusicTrack) {
            binding.title.text = track.title
            binding.subtitle.text = track.artists

            binding.root.contentDescription =
                "${track.title}, ${track.artists}"

            binding.cover.load(track.coverUrl) {
                crossfade(180)
                placeholder(R.drawable.ic_cover_placeholder)
                error(R.drawable.ic_cover_placeholder)

                val radiusPixels =
                    18f * binding.root.resources.displayMetrics.density

                transformations(
                    RoundedCornersTransformation(radiusPixels)
                )
            }

            binding.root.setOnClickListener {
                onTrackClick(track)
            }
        }
    }
}

class SongAdapter(
    initialTracks: List<MusicTrack>,
    private val onTrackClick: (MusicTrack) -> Unit,
    private val onMoreClick: (View, MusicTrack) -> Unit
) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

    private val tracks = initialTracks.toMutableList()

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long {
        return tracks[position].id
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SongViewHolder {
        val binding = ItemSongBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return SongViewHolder(
            binding = binding,
            onTrackClick = onTrackClick,
            onMoreClick = onMoreClick
        )
    }

    override fun onBindViewHolder(
        holder: SongViewHolder,
        position: Int
    ) {
        holder.bind(tracks[position])
    }

    override fun getItemCount(): Int {
        return tracks.size
    }

    fun replaceTracks(newTracks: List<MusicTrack>) {
        val previousTracks = tracks.toList()

        val diffResult = androidx.recyclerview.widget.DiffUtil.calculateDiff(
            object : androidx.recyclerview.widget.DiffUtil.Callback() {

                override fun getOldListSize(): Int {
                    return previousTracks.size
                }

                override fun getNewListSize(): Int {
                    return newTracks.size
                }

                override fun areItemsTheSame(
                    oldItemPosition: Int,
                    newItemPosition: Int
                ): Boolean {
                    return previousTracks[oldItemPosition].id ==
                        newTracks[newItemPosition].id
                }

                override fun areContentsTheSame(
                    oldItemPosition: Int,
                    newItemPosition: Int
                ): Boolean {
                    return previousTracks[oldItemPosition] ==
                        newTracks[newItemPosition]
                }
            }
        )

        tracks.clear()
        tracks.addAll(newTracks)
        diffResult.dispatchUpdatesTo(this)
    }

    class SongViewHolder(
        private val binding: ItemSongBinding,
        private val onTrackClick: (MusicTrack) -> Unit,
        private val onMoreClick: (View, MusicTrack) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(track: MusicTrack) {
            binding.title.text = track.title
            binding.subtitle.text = track.artists

            binding.root.contentDescription =
                "${track.title}, ${track.artists}"

            binding.moreButton.contentDescription =
                "${track.title} 的歌曲选项"

            binding.cover.load(track.coverUrl) {
                crossfade(180)
                placeholder(R.drawable.ic_cover_placeholder)
                error(R.drawable.ic_cover_placeholder)

                val radiusPixels =
                    2f * binding.root.resources.displayMetrics.density

                transformations(
                    RoundedCornersTransformation(radiusPixels)
                )
            }

            binding.root.setOnClickListener {
                onTrackClick(track)
            }

            binding.moreButton.setOnClickListener { anchor ->
                onMoreClick(anchor, track)
            }
        }
    }
}
