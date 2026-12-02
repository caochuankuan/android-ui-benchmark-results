package com.example.ordertracking

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ordertracking.databinding.ItemFoodBinding
import java.util.Locale

data class FoodItem(
    val name: String,
    val spec: String,
    val quantity: Int,
    val price: Double,
    val thumbRes: Int
)

class FoodAdapter(private val items: List<FoodItem>) :
    RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    class FoodViewHolder(val binding: ItemFoodBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvName.text = item.name
        holder.binding.tvSpec.text = item.spec
        holder.binding.tvQty.text = String.format(Locale.CHINA, "x%d", item.quantity)
        holder.binding.tvPrice.text = String.format(Locale.CHINA, "¥%.1f", item.price)
        holder.binding.ivThumb.setBackgroundResource(item.thumbRes)
    }

    override fun getItemCount(): Int = items.size
}
