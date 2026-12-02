package com.example.nowplaying

import android.os.Bundle
import android.widget.ImageButton
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.example.nowplaying.databinding.ActivityMainBinding
import java.util.Locale

// 提示：请在模块 build.gradle 的 android {} 中开启 viewBinding = true
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var isPlaying = true
    private var isShuffleOn = false
    private var isRepeatOn = false
    private var isLiked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMockData()
        setupListeners()
    }

    private fun setupMockData() {
        binding.apply {
            tvTitle.text = "Now Playing"
            tvSong.text = "Husn"
            tvArtist.text = "Anuv Jain"
            tvBadge.text = "HI-RES LOSSLESS"
            tvTotal.text = "03:37"

            // 03:37 = 217 秒，当前 00:04
            seekBar.max = 217
            seekBar.progress = 4
            updateCurrentTime(4)
        }
    }

    private fun updateCurrentTime(seconds: Int) {
        val m = seconds / 60
        val s = seconds % 60
        binding.tvCurrent.text = String.format(Locale.getDefault(), "%02d:%02d", m, s)
    }

    private fun setupListeners() {
        binding.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                updateCurrentTime(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) = Unit
            override fun onStopTrackingTouch(sb: SeekBar?) = Unit
        })

        binding.btnPlay.setOnClickListener {
            isPlaying = !isPlaying
            binding.btnPlay.setImageResource(
                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            )
        }

        binding.btnCollapse.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnShuffle.setOnClickListener { v ->
            isShuffleOn = !isShuffleOn
            v.alpha = if (isShuffleOn) 1.0f else 0.55f
        }

        binding.btnRepeat.setOnClickListener { v ->
            isRepeatOn = !isRepeatOn
            v.alpha = if (isRepeatOn) 1.0f else 0.55f
        }

        binding.btnHeart.setOnClickListener { v ->
            isLiked = !isLiked
            (v as ImageButton).setImageResource(
                if (isLiked) R.drawable.ic_heart_filled else R.drawable.ic_heart
            )
        }

        // 其余按钮绑定空响应，保证全页面可交互且无默认态突兀
        listOf(
            binding.btnPrev,
            binding.btnNext,
            binding.btnLyrics,
            binding.btnPin,
            binding.btnEdit,
            binding.btnMore
        ).forEach { button ->
            button.setOnClickListener { /* Mock interaction consumed */ }
        }
    }
}
