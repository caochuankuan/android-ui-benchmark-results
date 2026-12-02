package com.example.wealthdashboard

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wealthdashboard.databinding.ItemHoldingProductBinding
import java.text.DecimalFormat

enum class RiskLevel(val label: String) {
    LOW("R1 低风险"),
    MEDIUM_LOW("R2 中低风险"),
    MEDIUM("R3 中风险"),
    MEDIUM_HIGH("R4 中高风险")
}

data class HoldingProduct(
    val id: String,
    val name: String,
    val category: String,
    val riskLevel: RiskLevel,
    val holdingAmount: Double,
    val dailyProfit: Double,
    val dailyRatePercent: Double
)

class HoldingAdapter(
    private val onItemClick: (HoldingProduct) -> Unit
) : RecyclerView.Adapter<HoldingAdapter.HoldingViewHolder>() {

    private val items = mutableListOf<HoldingProduct>()
    private var totalAssets: Double = 1.0
    private var isAmountHidden: Boolean = false

    private val amountFormat = DecimalFormat("#,##0.00")

    fun submitList(newItems: List<HoldingProduct>, totalAssetValue: Double) {
        items.clear()
        items.addAll(newItems)
        totalAssets = totalAssetValue.coerceAtLeast(1.0)
        notifyDataSetChanged()
    }

    fun setAmountHidden(hidden: Boolean) {
        if (isAmountHidden != hidden) {
            isAmountHidden = hidden
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HoldingViewHolder {
        val binding = ItemHoldingProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HoldingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HoldingViewHolder, position: Int) {
        holder.bind(items[position], position == items.lastIndex)
    }

    override fun getItemCount(): Int = items.size

    inner class HoldingViewHolder(
        private val binding: ItemHoldingProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: HoldingProduct, isLast: Boolean) {
            val ctx = binding.root.context

            binding.tvProductName.text = product.name
            binding.tvCategoryTag.text = product.category
            binding.tvRiskTag.text = product.riskLevel.label

            val (riskTextRes, riskBgRes) = when (product.riskLevel) {
                RiskLevel.LOW -> R.color.risk_low_text to R.color.risk_low_bg
                RiskLevel.MEDIUM_LOW -> R.color.risk_medium_low_text to R.color.risk_medium_low_bg
                RiskLevel.MEDIUM -> R.color.risk_medium_text to R.color.risk_medium_bg
                RiskLevel.MEDIUM_HIGH -> R.color.risk_medium_high_text to R.color.risk_medium_high_bg
            }
            binding.tvRiskTag.setTextColor(ContextCompat.getColor(ctx, riskTextRes))
            binding.tvRiskTag.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(ctx, riskBgRes))

            // 持有金额与占比
            val sharePercent = (product.holdingAmount / totalAssets) * 100.0
            binding.tvHoldingShare.text = String.format("占比 %.1f%%", sharePercent)
            binding.tvHoldingAmount.text = if (isAmountHidden) {
                "****"
            } else {
                amountFormat.format(product.holdingAmount)
            }

            // 涨跌色彩语义与日收益
            val isPositive = product.dailyProfit >= 0.0
            val profitColor = ContextCompat.getColor(
                ctx,
                if (isPositive) R.color.profit_up else R.color.profit_down
            )
            val profitBg = ContextCompat.getColor(
                ctx,
                if (isPositive) R.color.profit_up_bg else R.color.profit_down_bg
            )

            binding.tvDailyProfit.setTextColor(profitColor)
            binding.tvDailyProfit.text = if (isAmountHidden) {
                "****"
            } else {
                val sign = if (isPositive) "+" else ""
                "$sign${amountFormat.format(product.dailyProfit)}"
            }

            val rateSign = if (product.dailyRatePercent >= 0.0) "+" else ""
            binding.tvDailyRate.text = String.format("%s%.2f%%", rateSign, product.dailyRatePercent)
            binding.tvDailyRate.setTextColor(profitColor)
            binding.tvDailyRate.backgroundTintList = ColorStateList.valueOf(profitBg)

            binding.itemDivider.visibility = if (isLast) View.GONE else View.VISIBLE
            binding.root.setOnClickListener { onItemClick(product) }
        }
    }
}
