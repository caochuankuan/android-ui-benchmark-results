package com.example.musicui

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.musicui.databinding.ActivityMainBinding
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isPlaying = true
    private var isFavorite = false
    private var isShuffle = false
    private var isRepeat = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = ContextCompat.getColor(this, R.color.screen_background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.screen_background)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickEvents()
    }

    private fun setupClickEvents() {
        binding.btnCollapse.setOnClickListener {
            binding.scrollView.smoothScrollTo(0, 0)
        }

        binding.btnPlayPause.setOnClickListener {
            isPlaying = !isPlaying
            binding.btnPlayPause.setImageResource(
                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            )
        }

        binding.btnPrevious.setOnClickListener {
            Toast.makeText(this, "上一首", Toast.LENGTH_SHORT).show()
        }

        binding.btnNext.setOnClickListener {
            Toast.makeText(this, "下一首", Toast.LENGTH_SHORT).show()
        }

        binding.btnShuffle.setOnClickListener {
            isShuffle = !isShuffle
            binding.btnShuffle.alpha = if (isShuffle) 1f else 0.55f
        }

        binding.btnRepeat.setOnClickListener {
            isRepeat = !isRepeat
            binding.btnRepeat.alpha = if (isRepeat) 1f else 0.55f
        }

        binding.btnFavorite.setOnClickListener {
            isFavorite = !isFavorite
            binding.btnFavorite.alpha = if (isFavorite) 1f else 0.6f
        }

        binding.btnDevice.setOnClickListener {
            Toast.makeText(this, "当前设备：手机扬声器", Toast.LENGTH_SHORT).show()
        }

        binding.btnQueue.setOnClickListener {
            Toast.makeText(this, "播放队列为空", Toast.LENGTH_SHORT).show()
        }

        binding.btnAddPlaylist.setOnClickListener {
            Toast.makeText(this, "已添加到歌单", Toast.LENGTH_SHORT).show()
        }

        binding.btnMore.setOnClickListener {
            Toast.makeText(this, "更多操作", Toast.LENGTH_SHORT).show()
        }
    }
}

class AlbumArtView(context: android.content.Context) : View(context) {

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val treePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val branchPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dressPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val albumRadius = 13f

    init {
        backgroundPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            500f,
            Color.rgb(91, 141, 126),
            Color.rgb(35, 76, 71),
            Shader.TileMode.CLAMP
        )

        treePaint.color = Color.rgb(31, 70, 63)
        branchPaint.color = Color.rgb(17, 48, 44)
        bodyPaint.color = Color.rgb(216, 181, 172)
        dressPaint.color = Color.rgb(218, 75, 123)

        textPaint.color = Color.argb(205, 230, 240, 231)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.create("serif", Typeface.NORMAL)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        canvas.save()
        val clipPath = Path()
        clipPath.addRoundRect(
            0f,
            0f,
            w,
            h,
            albumRadius,
            albumRadius,
            Path.Direction.CW
        )
        canvas.clipPath(clipPath)

        canvas.drawRect(0f, 0f, w, h, backgroundPaint)

        drawBackgroundLandscape(canvas, w, h)
        drawLeftTree(canvas, w, h)
        drawRightTree(canvas, w, h)
        drawPerson(canvas, w, h)
        drawAlbumTexts(canvas, w, h)

        canvas.restore()
    }

    private fun drawBackgroundLandscape(canvas: Canvas, w: Float, h: Float) {
        val horizonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(72, 111, 101)
        }

        canvas.drawRect(0f, h * 0.64f, w, h, horizonPaint)

        val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(130, 16, 49, 46)
        }

        canvas.drawRect(0f, h * 0.76f, w, h, waterPaint)

        val reflectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(80, 150, 190, 177)
        }

        canvas.drawRect(w * 0.14f, h * 0.75f, w * 0.18f, h, reflectionPaint)
        canvas.drawRect(w * 0.78f, h * 0.70f, w * 0.82f, h, reflectionPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(130, 174, 204, 190)
            strokeWidth = 2f
        }

        canvas.drawLine(0f, h * 0.64f, w, h * 0.64f, linePaint)
        canvas.drawLine(0f, h * 0.70f, w, h * 0.68f, linePaint)
    }

    private fun drawLeftTree(canvas: Canvas, w: Float, h: Float) {
        val trunkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(25, 62, 58)
            strokeWidth = 12f
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }

        canvas.drawLine(w * 0.05f, h * 0.60f, w * 0.10f, h * 0.25f, trunkPaint)
        canvas.drawLine(w * 0.10f, h * 0.31f, w * 0.20f, h * 0.39f, trunkPaint)

        val leafPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(51, 99, 88)
        }

        canvas.drawCircle(w * 0.05f, h * 0.25f, 24f, leafPaint)
        canvas.drawCircle(w * 0.12f, h * 0.23f, 28