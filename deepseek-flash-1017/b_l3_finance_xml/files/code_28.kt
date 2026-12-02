package com.example.wealthdash

import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wealthdash.databinding.ItemHoldingBinding
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** 风险等级 */
enum class RiskLevel { LOW, MID_LOW, MID, MID_HIGH }

/** 持仓产品数据模型 */
data class Holding(
    val name: String,
    val riskLabel: String,
    val riskLevel: RiskLevel,
    val amount: Double,
    val dayProfit: Double,
    val rate: Double
)

class HoldingAdapter(
    private val items: MutableList<Holding> = mutableListOf()
) : RecyclerView.Adapter<HoldingAdapter.HoldingViewHolder>() {

    private val moneyFormat = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.CHINA))
    private val signedFormat = DecimalFormat("+#,##0.00;-#,##0.00", DecimalFormatSymbols(Locale.CHINA))
    private val signedPctFormat =
        DecimalFormat("+#,##0.00'%';-#,##0.00'%'", DecimalFormatSymbols(Locale.CHINA))

    fun submit(list: List<Holding>) {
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
        holder.bind(items[position], position == items.size - 1)
    }

    override fun getItemCount(): Int = items.size

    inner class HoldingViewHolder(
        private val binding: ItemHoldingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Holding, isLast: Boolean) {
            val context = binding.root.context

            binding.tvProductName.text = item.name
            binding.tvAmount.text = moneyFormat.format(item.amount)

            binding.tvRisk.text = item.riskLabel
            val (bgRes, textColorRes) = when (item.riskLevel) {
                RiskLevel.LOW -> R.drawable.bg_tag_low to R.color.tag_low_text
                RiskLevel.MID_LOW -> R.drawable.bg_tag_mid_low to R.color.tag_mid_low_text
                RiskLevel.MID -> R.drawable.bg_tag_mid to R.color.tag_mid_text
                RiskLevel.MID_HIGH -> R.drawable.bg_tag_high to R.color.tag_high_text
            }
            binding.tvRisk.setBackgroundResource(bgRes)
            binding.tvRisk.setTextColor(ContextCompat.getColor(context, textColorRes))

            binding.tvProfit.text = buildProfitText(context, item)

            binding.vDivider.visibility = if (isLast) View.GONE else View.VISIBLE
        }

        private fun buildProfitText(context: android.content.Context, item: Holding): CharSequence {
            val dayStr = signedFormat.format(item.dayProfit)
            val rateStr = signedPctFormat.format(item.rate)

            val prefix = "日收益 "
            val middle = " · 收益率 "
            val full = prefix + dayStr + middle + rateStr

            val spannable = SpannableString(full)
            val dayStart = prefix.length
            val dayEnd = dayStart + dayStr.length
            val rateStart = dayEnd + middle.length
            val rateEnd = rateStart + rateStr.length

            val dayColor = ContextCompat.getColor(
                context,
                if (item.dayProfit >= 0) R.color.up_red else R.color.down_green
            )
            val rateColor = ContextCompat.getColor(
                context,
                if (item.rate >= 0) R.color.up_red else R.color.down_green
            )

            spannable.setSpan(
                ForegroundColorSpan(dayColor),
                dayStart, dayEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            spannable.setSpan(
                ForegroundColorSpan(rateColor),
                rateStart, rateEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            return spannable
        }
    }
}
