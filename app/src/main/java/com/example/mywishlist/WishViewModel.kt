package com.example.mywishlist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mywishlist.Data.Wish
import com.example.mywishlist.Data.WishRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WishListState(
    val wishes: List<Wish> = emptyList(),
    val loading: Boolean = true,
    val failed: Boolean = false
)

class WishViewModel(private val repository: WishRepository = Graph.wishRepository) : ViewModel() {
    private val listState = MutableStateFlow(WishListState())
    val state = listState.asStateFlow()
    private var listJob: Job? = null
    var saving by mutableStateOf(false)
        private set
    var actionFailed by mutableStateOf(false)
        private set

    var wishSaved by mutableStateOf(false)
        private set

    init { reload() }

    fun reload() {
        listJob?.cancel()
        listState.value = listState.value.copy(loading = true, failed = false)
        listJob = viewModelScope.launch {
            try {
                repository.getWishes().collect { listState.value = WishListState(wishes = it, loading = false) }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { listState.value = listState.value.copy(loading = false, failed = true) }
        }
    }

    suspend fun getWishById(id: Long) = withContext(Dispatchers.IO) { repository.getWishById(id) }
    fun clearError() { actionFailed = false }

    fun acknowledgeSave() { wishSaved = false }

    fun saveWish(wish: Wish) {
        if (!wishSaved) perform({ wishSaved = true }) { repository.saveWish(wish) }
    }
    fun deleteWish(wish: Wish, onDeleted: () -> Unit) = perform(onDeleted) { repository.deleteWish(wish) }

    private fun perform(onSuccess: () -> Unit, action: suspend () -> Unit) {
        if (saving) return
        saving = true
        actionFailed = false
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { action() }
                saving = false
                onSuccess()
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { saving = false; actionFailed = true }
        }
    }
}
