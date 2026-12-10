package com.ip312.labs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ip312.labs.abilities.AbilityType
import com.ip312.labs.abilities.PurchaseResult
import com.ip312.labs.data.AbilityRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ShopViewModel(
    private val repository: AbilityRepository
) : ViewModel() {

    private val playerId = MutableStateFlow<Long?>(null)

    val state: StateFlow<ShopUiState> = playerId
        .flatMapLatest { id ->
            if (id == null) {
                flowOf(ShopUiState())
            } else {
                flow {
                    repository.ensureWallet(id)

                    emitAll(
                        repository.observeProfile(id).map {
                            ShopUiState(
                                hasPlayer = true,
                                coins = it.coins,
                                charges = it.charges
                            )
                        }
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShopUiState())

    private val _events = MutableSharedFlow<ShopEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<ShopEvent> = _events.asSharedFlow()

    fun setPlayer(id: Long?) {
        playerId.value = id
    }

    fun buy(type: AbilityType) {

        val id = playerId.value ?: return

        viewModelScope.launch {
            val event = when (val result = repository.buy(id, type)) {
                is PurchaseResult.Success -> ShopEvent.Bought(type)
                is PurchaseResult.NotEnoughCoins -> ShopEvent.NotEnoughCoins(result.missing)
                PurchaseResult.LimitReached -> ShopEvent.LimitReached
            }

            _events.tryEmit(event)
        }
    }
}
