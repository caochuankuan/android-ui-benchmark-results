package com.example.musicplayer

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.musicplayer.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mockSong = Song(
            title = "Husn",
            artist = "Anuv Jain",
            currentPositionMs = 4000L,
            durationMs = 217000L,
            isHiResLossless = true
        )

        bindSongData(mockSong)
    }

    private fun bindSongData(song: Song) {
        binding.tvSongTitle.text = song.title
        binding.tvArtistName.text = song.artist

        val currentSeconds = (song.currentPositionMs / 1000).toInt()
        val totalSeconds = (song.durationMs / 1000).toInt()

        binding.tvCurrentTime.text = formatTime(currentSeconds)
        binding.tvTotalTime.text = formatTime(totalSeconds)
        binding.seekBar.max = totalSeconds
        binding.seekBar.progress = currentSeconds
    }

    private fun formatTime(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    data class Song(
        val title: String,
        val artist: String,
        val currentPositionMs: Long,
        val durationMs: Long,
        val isHiResLossless: Boolean
    )
}
