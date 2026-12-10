package com.ip312.labs

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ip312.labs.abilities.AbilityType
import com.ip312.labs.abilities.Economy

class AbilityAdapter(
    private val onBuy: (AbilityType) -> Unit
) : RecyclerView.Adapter<AbilityAdapter.Holder>() {

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.textAbilityName)
        val description: TextView = view.findViewById(R.id.textAbilityDescription)
        val info: TextView = view.findViewById(R.id.textAbilityInfo)
        val buy: Button = view.findViewById(R.id.buttonBuy)
    }

    private val items = AbilityType.entries.toList()

    private var state = ShopUiState()

    @SuppressLint("NotifyDataSetChanged")
    fun submit(newState: ShopUiState) {
        state = newState
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): Holder {
        val view = LayoutInflater
            .from(parent.context)
            .inflate(R.layout.item_ability, parent, false)

        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val type = items[position]
        val owned = state.charges[type] ?: 0

        holder.name.text = type.title
        holder.description.text = type.description
        holder.info.text =
            "Цена: ${type.price} · В запасе: $owned/${Economy.MAX_CHARGES}"

        holder.buy.isEnabled =
            state.hasPlayer &&
                    owned < Economy.MAX_CHARGES &&
                    state.coins >= type.price

        holder.buy.setOnClickListener { onBuy(type) }
    }
}
