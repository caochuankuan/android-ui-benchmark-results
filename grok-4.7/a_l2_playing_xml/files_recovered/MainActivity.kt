package com.example.musicplayer

import android.os.Bundle
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import com.example.musicplayer.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Mock data
        val mockSong = Song(
            title = "Husn",
            artist = "Anuv Jain",
            albumArtUrl = "https://example.com/album-art.jpg",
            currentTime = 4,
            totalTime = 217
        )

        setupToolbar()
        setupAlbumArt(mockSong.albumArtUrl)
        setupProgressBar(mockSong)
        setupControls()
        setupBottomButtons()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Now Playing"
        supportActionBar?.subtitle = "Anuv Jain"
    }

    private fun setupAlbumArt(url: String) {
        // In production use Glide/Coil
        binding.albumArt.setImageResource(R.drawable.album_art_placeholder)
    }

    private fun setupProgressBar(song: Song) {
        binding.currentTime.text = String.format("%02d:%02d", song.currentTime / 60, song.currentTime % 60)
        binding.totalTime.text = String.format("%02d:%02d", song.totalTime / 60, song.totalTime % 60)

        binding.progressSeek.max = song.totalTime
        binding.progressSeek.progress = song.currentTime

        binding.progressSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    binding.currentTime.text = String.format("%02d:%02d", progress / 60, progress % 60)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupControls() {
        binding.btnPrevious.setOnClickListener {
            // Previous
        }

        binding.btnPlayPause.setOnClickListener {
            val isPlaying = binding.btnPlayPause.text == "⏸"
            binding.btnPlayPause.text = if (isPlaying) "▶" else "⏸"
            // Toggle playback logic here
        }

        binding.btnNext.setOnClickListener {
            // Next
        }
    }

    private fun setupBottomButtons() {
        binding.btnShare.setOnClickListener {
            // Share
        }

        binding.btnRepeat.setOnClickListener {
            // Toggle repeat
        }

        binding.btnLike.setOnClickListener {
            // Toggle like
        }
    }

    data class Song(
        val title: String,
        val artist: String,
        val albumArtUrl: String,
        val currentTime: Int,
        val totalTime: Int
    )
}