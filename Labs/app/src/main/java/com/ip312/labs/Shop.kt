package com.ip312.labs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ip312.labs.abilities.Economy
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class Shop : Fragment() {

    private val shopViewModel: ShopViewModel by viewModel()
    private val mainViewModel: MainViewModel by activityViewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.shop, container, false)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerAbilities)
        val textPlayer = view.findViewById<TextView>(R.id.textShopPlayer)
        val textEmpty = view.findViewById<TextView>(R.id.textShopEmpty)

        val adapter = AbilityAdapter { type -> shopViewModel.buy(type) }

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
        recycler.adapter = adapter

        var playerName: String? = null

        fun render(state: ShopUiState) {
            adapter.submit(state)

            textPlayer.text =
                if (state.hasPlayer) "Игрок: $playerName · Монеты: ${state.coins}"
                else "Игрок не выбран"

            textEmpty.visibility = if (state.hasPlayer) View.GONE else View.VISIBLE
        }

        mainViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            playerName = user?.name
            shopViewModel.setPlayer(user?.id)
            render(shopViewModel.state.value)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch { shopViewModel.state.collect { render(it) } }

                launch {
                    shopViewModel.events.collect { event ->
                        val message = when (event) {
                            is ShopEvent.Bought -> "Куплено: ${event.type.title}"
                            is ShopEvent.NotEnoughCoins -> "Не хватает монет: ${event.missing}"
                            ShopEvent.LimitReached ->
                                "Достигнут лимит зарядов (не больше ${Economy.MAX_CHARGES})"
                        }

                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
