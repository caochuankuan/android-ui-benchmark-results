package com.example.assetdashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.assetdashboard.databinding.ItemHoldingBinding
import java.util.Locale

enum class RiskLevel(
    val label: String,
    val chipBackground: Int,
    val textColorRes: Int
) {
    LOW("低风险", R.drawable.bg_risk_low, R.color.risk_low_text),
    MID_LOW("中低风险", R.drawable.bg_risk_mid_low, R.color.risk_mid_low_text),
    MID("中风险", R.drawable.bg_risk_mid, R.color.risk_mid_text),
    MID_HIGH("中高风险", R.drawable.bg_risk_mid_high, R.color.risk_mid_high_text)
}

data class Holding(
    val id: Int,
    val name: String,
    val riskLevel: RiskLevel,
    val amount: Float,
    val dayIncome: Float,
    val dayRatePercent: Float,
    val iconRes: Int,
    val iconBackgroundColor: Int
)

class HoldingsAdapter : RecyclerView.Adapter<HoldingsAdapter.HoldingViewHolder>() {

    private val items = mutableListOf<Holding>()
    var masked: Boolean = false
        set(value) {
            field = value
            notifyItemRangeChanged(0, itemCount)
        }

    fun submitList(list: List<Holding>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HoldingViewHolder {
        val binding = ItemHoldingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HoldingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HoldingViewHolder, position: Int) {
        holder.bind(items[position], position == itemCount - 1)
    }

    override fun getItemCount(): Int = items.size

    inner class HoldingViewHolder(
        private val binding: ItemHoldingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(holding: Holding, isLast: Boolean) {
            val context = binding.root.context

            binding.ivIcon.setImageResource(holding.iconRes)
            binding.ivIcon.backgroundTintList =
                android.content.res.ColorStateList.valueOf(holding.iconBackgroundColor)

            binding.tvName.text = holding.name

            binding.tvRisk.text = holding.riskLevel.label
            binding.tvRisk.setBackgroundResource(holding.riskLevel.chipBackground)
            binding.tvRisk.setTextColor(
                ContextCompat.getColor(context, holding.riskLevel.textColorRes)
            )

            binding.tvAmount.text = if (masked) {
                "¥ ****"
            } else {
                "¥ " + formatAmount(holding.amount)
            }

            val positive = holding.dayIncome >= 0f
            val tintColor = ContextCompat.getColor(
                context,
                if (positive) R.color.profit else R.color.loss
            )

            binding.ivChangeArrow.setColorFilter(tintColor)
            binding.ivChangeArrow.rotation = if (positive) 0f else 180f

            binding.tvDayIncome.text = if (masked) {
                "****"
            } else {
                val sign = if (positive) "+¥" else "-¥"
                sign + formatAmount(kotlin.math.abs(holding.dayIncome))
            }
            binding.tvDayIncome.setTextColor(tintColor)

            binding.tvDayRate.text = if (masked) {
                "****"
            } else {
                String.format(Locale.US, "%+.3f%%", holding.dayRatePercent)
            }
            binding.tvDayRate.setTextColor(tintColor)

            binding.divider.visibility = if (isLast) ViewGroup.GONE else ViewGroup.VISIBLE
        }

        private fun formatAmount(value: Float): String =
            String.format(Locale.US, "%,.2f", value)
    }
}
