package com.example.musicplayer

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.musicplayer.databinding.ActivityMainBinding

data class Song(
    val title: String,
    val artist: String,
    val currentTime: String,
    val duration: String,
    val quality: String
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val mockSongs = listOf(
        Song(
            title = "Husn",
            artist = "Anuv Jain",
            currentTime = "00:04",
            duration = "03:37",
            quality = "HI-RES LOSSLESS"
        ),
        Song(
            title = "Baarishein",
            artist = "Anuv Jain",
            currentTime = "00:00",
            duration = "03:28",
            quality = "HI-RES LOSSLESS"
        ),
        Song(
            title = "Gul",
            artist = "Anuv Jain",
            currentTime = "00:00",
            duration = "03:37",
            quality = "HI-RES LOSSLESS"
        )
    )

    private var currentSongIndex = 0
    private var isPlaying = true
    private var isFavorite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bindSong(mockSongs[currentSongIndex])
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.ivPause.setOnClickListener {
            isPlaying = !isPlaying
            binding.ivPause.setImageResource(
                if (isPlaying) {
                    com.example.musicplayer.R.drawable.ic_pause
                } else {
                    com.example.musicplayer.R.drawable.ic_play
                }
            )
            binding.ivPause.contentDescription =
                if (isPlaying) "暂停" else "播放"
        }

        binding.ivNext.setOnClickListener {
            currentSongIndex = (currentSongIndex + 1) % mockSongs.size
            bindSong(mockSongs[currentSongIndex])
        }

        binding.ivPrevious.setOnClickListener {
            currentSongIndex =
                if (currentSongIndex == 0) mockSongs.lastIndex else currentSongIndex - 1
            bindSong(mockSongs[currentSongIndex])
        }

        binding.ivFavorite.setOnClickListener {
            isFavorite = !isFavorite
            Toast.makeText(
                this,
                if (isFavorite) "已收藏" else "已取消收藏",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.ivShuffle.setOnClickListener {
            Toast.makeText(this, "随机播放", Toast.LENGTH_SHORT).show()
        }

        binding.ivRepeat.setOnClickListener {
            Toast.makeText(this, "循环播放", Toast.LENGTH_SHORT).show()
        }

        binding.ivCollapse.setOnClickListener {
            finish()
        }

        binding.ivDevices.setOnClickListener {
            Toast.makeText(this, "播放设备", Toast.LENGTH_SHORT).show()
        }

        binding.ivQueue.setOnClickListener {
            Toast.makeText(this, "播放队列", Toast.LENGTH_SHORT).show()
        }

        binding.ivAddToQueue.setOnClickListener {
            Toast.makeText(this, "已添加到播放队列", Toast.LENGTH_SHORT).show()
        }

        binding.ivMore.setOnClickListener {
            Toast.makeText(this, "更多选项", Toast.LENGTH_SHORT).show()
        }
    }

    private fun bindSong(song: Song) {
        binding.tvSongTitle.text = song.title
        binding.tvArtist.text = song.artist
        binding.tvCurrentTime.text = song.currentTime
        binding.tvDuration.text = song.duration
        binding.tvQuality.text = song.quality
        binding.seekBar.progress = 4
        isPlaying = true
        binding.ivPause.setImageResource(R.drawable.ic_pause)
        binding.ivPause.contentDescription = "暂停"
    }
}
