package com.example.wealthdashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wealthdashboard.databinding.ItemHoldingProductBinding
import java.text.DecimalFormat
import kotlin.math.abs

enum class RiskLevel {
    LOW, MID, HIGH
}

data class HoldingProduct(
    val id: String,
    val name: String,
    val categoryDesc: String,
    val riskTag: String,
    val riskLevel: RiskLevel,
    val holdingAmount: Double,
    val dailyReturn: Double,
    val returnRate: Double
)

class HoldingProductAdapter(
    private val onItemClick: (HoldingProduct) -> Unit
) : RecyclerView.Adapter<HoldingProductAdapter.ProductViewHolder>() {

    private val items = mutableListOf<HoldingProduct>()
    private var isAmountVisible = true
    private val moneyFormat = DecimalFormat("#,##0.00")

    fun submitList(newItems: List<HoldingProduct>, amountVisible: Boolean) {
        items.clear()
        items.addAll(newItems)
        isAmountVisible = amountVisible
        notifyDataSetChanged()
    }

    fun setAmountVisible(visible: Boolean) {
        if (isAmountVisible != visible) {
            isAmountVisible = visible
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemHoldingProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ProductViewHolder(
        private val binding: ItemHoldingProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: HoldingProduct) {
            val ctx = binding.root.context
            binding.tvProductName.text = product.name
            binding.tvProductCategory.text = product.categoryDesc
            binding.tvRiskTag.text = product.riskTag

            when (product.riskLevel) {
                RiskLevel.LOW -> {
                    binding.tvRiskTag.setBackgroundResource(R.drawable.bg_tag_risk_low)
                    binding.tvRiskTag.setTextColor(ContextCompat.getColor(ctx, R.color.risk_low_text))
                }
                RiskLevel.MID -> {
                    binding.tvRiskTag.setBackgroundResource(R.drawable.bg_tag_risk_mid)
                    binding.tvRiskTag.setTextColor(ContextCompat.getColor(ctx, R.color.risk_mid_text))
                }
                RiskLevel.HIGH -> {
                    binding.tvRiskTag.setBackgroundResource(R.drawable.bg_tag_risk_high)
                    binding.tvRiskTag.setTextColor(ContextCompat.getColor(ctx, R.color.risk_high_text))
                }
            }

            if (isAmountVisible) {
                binding.tvHoldingAmount.text = moneyFormat.format(product.holdingAmount)
                val dailySign = if (product.dailyReturn >= 0) "+" else "-"
                binding.tvDailyReturn.text = "$dailySign${moneyFormat.format(abs(product.dailyReturn))}"
            } else {
                binding.tvHoldingAmount.text = "****.**"
                binding.tvDailyReturn.text = "****"
            }

            val dailyColor = if (product.dailyReturn >= 0) {
                ContextCompat.getColor(ctx, R.color.profit_up)
            } else {
                ContextCompat.getColor(ctx, R.color.profit_down)
            }
            binding.tvDailyReturn.setTextColor(dailyColor)

            val rateSign = if (product.returnRate >= 0) "+" else "-"
            binding.tvReturnRate.text = String.format("%s%.2f%%", rateSign, abs(product.returnRate))
            val rateColor = if (product.returnRate >= 0) {
                ContextCompat.getColor(ctx, R.color.profit_up)
            } else {
                ContextCompat.getColor(ctx, R.color.profit_down)
            }
            binding.tvReturnRate.setTextColor(rateColor)

            binding.root.setOnClickListener { onItemClick(product) }
        }
    }
}
