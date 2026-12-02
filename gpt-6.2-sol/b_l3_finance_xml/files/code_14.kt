package com.example.wealthdashboard

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.wealthdashboard.databinding.ActivityMainBinding
import com.example.wealthdashboard.databinding.ItemProductBinding
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isAssetVisible = true
    private var sortByYield = true

    private data class Product(
        val name: String,
        val risk: String,
        val riskLevel: Int,
        val amount: Double,
        val gain: Double,
        val rate: Double
    )

    private val products = listOf(
        Product("稳盈一年持有", "中低风险", 1, 98650.00, 36.48, 0.037),
        Product("悦享短债精选", "低风险", 0, 72380.50, 18.62, 0.025),
        Product("成长优选混合", "中风险", 2, 68420.30, -12.80, -0.018),
        Product("日日添利现金", "低风险", 0, 47090.00, 4.15, 0.009)
    )

    private val moneyFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        renderAssetValues()
        renderProducts()
        setupInteractions()
    }

    private fun setupInteractions() {
        binding.eyeButton.setOnClickListener {
            isAssetVisible = !isAssetVisible
            renderAssetValues()
        }

        binding.tabWeek.setOnClickListener {
            binding.yieldChart.setPeriod(YieldChartView.Period.WEEK)
            updateTabs(isWeek = true)
        }

        binding.tabMonth.setOnClickListener {
            binding.yieldChart.setPeriod(YieldChartView.Period.MONTH)
            updateTabs(isWeek = false)
        }

        binding.sortButton.setOnClickListener {
            sortByYield = !sortByYield
            binding.sortButton.text = if (sortByYield) "按收益 ↓" else "按金额 ↓"
            renderProducts()
        }

        binding.actionTransferIn.setOnClickListener { showMessage("转入") }
        binding.actionTransferOut.setOnClickListener { showMessage("转出") }
        binding.actionPlan.setOnClickListener { showMessage("定投计划") }
        binding.actionBill.setOnClickListener { showMessage("收益账单") }
    }

    private fun updateTabs(isWeek: Boolean) {
        val selectedBackground = R.drawable.bg_tab_selected
        val unselectedBackground = R.drawable.bg_tab_unselected
        binding.tabWeek.setBackgroundResource(
            if (isWeek) selectedBackground else unselectedBackground
        )
        binding.tabMonth.setBackgroundResource(
            if (isWeek) unselectedBackground else selectedBackground
        )
        binding.tabWeek.setTextColor(
            ContextCompat.getColor(this, if (isWeek) R.color.white else R.color.text_secondary)
        )
        binding.tabMonth.setTextColor(
            ContextCompat.getColor(this, if (isWeek) R.color.text_secondary else R.color.white)
        )
    }

    private fun renderAssetValues() {
        binding.totalAssetText.text =
            if (isAssetVisible) "¥ 286,540.80" else "¥ •••,•••.••"
        binding.yesterdayGainText.text =
            if (isAssetVisible) "+¥ 128.64" else "+¥ •••.••"
        binding.totalRateText.text = if (isAssetVisible) "+8.26%" else "•••%"
        binding.eyeButton.text = if (isAssetVisible) "◉" else "◎"
    }

    private fun renderProducts() {
        val sorted = if (sortByYield) {
            products.sortedByDescending { it.rate }
        } else {
            products.sortedByDescending { it.amount }
        }

        binding.productContainer.removeAllViews()
        sorted.forEachIndexed { index, product ->
            val itemBinding = ItemProductBinding.inflate(
                LayoutInflater.from(this),
                binding.productContainer,
                false
            )
            bindProduct(itemBinding, product)
            binding.productContainer.addView(itemBinding.root)

            if (index < sorted.lastIndex) {
                val divider = View(this).apply {
                    setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.divider))
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(1)
                    )
                }
                binding.productContainer.addView(divider)
            }
        }
    }

    private fun bindProduct(item: ItemProductBinding, product: Product) {
        item.productName.text = product.name
        item.riskTag.text = product.risk
        item.riskTag.setBackgroundResource(
            when (product.riskLevel) {
                0 -> R.drawable.bg_pill_mint
                1 -> R.drawable.bg_pill_blue
                else -> R.drawable.bg_pill_purple
            }
        )
        item.riskTag.setTextColor(
            ContextCompat.getColor(
                this,
                when (product.riskLevel) {
                    0 -> R.color.mint_dark
                    1 -> R.color.blue_fixed
                    else -> R.color.purple_equity
                }
            )
        )

        val gainColor = if (product.gain >= 0) R.color.mint_dark else R.color.red_gain
        item.dailyGain.setTextColor(ContextCompat.getColor(this, gainColor))
        item.dailyGain.text = String.format(
            Locale.CHINA,
            "今日收益  %s¥ %s",
            if (product.gain >= 0) "+" else "−",
            moneyFormat.format(kotlin.math.abs(product.gain))
        )
        item.dailyRate.text = String.format(
            Locale.CHINA,
            "日收益率  %s%.2f%%",
            if (product.rate >= 0) "+" else "",
            product.rate * 100
        )
        item.holdingAmount.text = "¥ ${moneyFormat.format(product.amount)}"
    }

    private fun showMessage(action: String) {
        Toast.makeText(this, "$action功能已就绪", Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

class YieldChartView @JvmOverloads constructor(
    context: android.content.Context,
    attrs: android.util.AttributeSet? = null
) : View(context, attrs) {

    enum class Period { WEEK, MONTH }

    private var period = Period.WEEK
    private val lineColor = Color.rgb(48, 190, 153)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lineColor
        strokeWidth = dp(2.5f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(237, 240, 245)
        strokeWidth = dp(1f)
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lineColor
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(150, 160, 176)
        textSize = dp(10f)
        textAlign = Paint.Align.CENTER
    }

    fun setPeriod(value: Period) {
        period = value
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val left = dp(22f)
        val right = width - dp(16f)
        val top = dp(17f)
        val bottom = height - dp(28f)
        if (right <= left || bottom <= top) return

        for (i in 0..3) {
            val y = top + (bottom - top) * i / 3f
            canvas.drawLine(left, y, right, y, gridPaint)
        }

        val weekValues = floatArrayOf(0.38f, 0.47f, 0.42f, 0.62f, 0.56f, 0.76f, 0.88f)
        val monthValues = floatArrayOf(
            0.28f, 0.34f, 0.31f, 0.44f, 0.40f, 0.52f, 0.48f, 0.62f,
            0.56f, 0.68f, 0.61f, 0.72f, 0.69f, 0.84f, 0.79f, 0.91f
        )
        val values = if (period == Period.WEEK) weekValues else monthValues
        val points = values.mapIndexed { index, value ->
            val x = left + (right - left) * index / (values.size - 1)
            val y = bottom - value * (bottom - top)
            x to y
        }

        val linePath = Path().apply {
            points.forEachIndexed { index, point ->
                if (index == 0) moveTo(point.first, point.second)
                else lineTo(point.first, point.second)
            }
        }
        val areaPath = Path(linePath).apply {
            lineTo(points.last().first, bottom)
            lineTo(points.first().first, bottom)
            close()
        }

        fillPaint.shader = LinearGradient(
            0f,
            top,
            0f,
            bottom,
            Color.argb(72, 66, 201, 165),
            Color.argb(0, 66, 201, 165),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(areaPath, fillPaint)
        fillPaint.shader = null
        canvas.drawPath(linePath, linePaint)

        points.forEachIndexed { index, point ->
            if (index == points.lastIndex) {
                canvas.drawCircle(point.first, point.second, dp(5f), dotPaint)
                canvas.drawCircle(point.first, point.second, dp(5f), pointPaint)
            }
        }

        val labels = if (period == Period.WEEK) {
            listOf("06/12", "06/14", "06/16", "06/18")
        } else {
            listOf("近30日", "近20日", "近10日", "今天")
        }
        labels.forEachIndexed { index, label ->
            val x = left + (right - left) * index / (labels.size - 1)
            canvas.drawText(label, x, height - dp(7f), labelPaint)
        }
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}

class AssetDonutView @JvmOverloads constructor(
    context: android.content.Context,
    attrs: android.util.AttributeSet? = null
) : View(context, attrs) {

    private val colors = intArrayOf(
        Color.rgb(66, 201, 165),
        Color.rgb(110, 156, 246),
        Color.rgb(165, 132, 232)
    )
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(15f)
        strokeCap = Paint.Cap.ROUND
    }
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(28, 41, 64)
        textAlign = Paint.Align.CENTER
        textSize = dp(15f)
        typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.DEFAULT,
            android.graphics.Typeface.BOLD
        )
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(126, 138, 158)
        textAlign = Paint.Align.CENTER
        textSize = dp(9f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = max(0f, minOf(width, height) / 2f - dp(13f))
        val bounds = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        ringPaint.color = Color.rgb(241, 244, 248)
        canvas.drawArc(bounds, 0f, 360f, false, ringPaint)

        val values = floatArrayOf(25f, 45f, 30f)
        var startAngle = -90f
        values.forEachIndexed { index, value ->
            ringPaint.color = colors[index]
            val sweep = value / 100f * 360f - 4f
            canvas.drawArc(bounds, startAngle, sweep, false, ringPaint)
            startAngle += value / 100f * 360f
        }

        canvas.drawText("100%", cx, cy + dp(1f), centerPaint)
        canvas.drawText("资产配置", cx, cy + dp(17f), subPaint)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
