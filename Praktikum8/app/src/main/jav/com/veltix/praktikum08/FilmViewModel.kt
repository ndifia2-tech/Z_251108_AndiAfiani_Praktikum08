
package com.veltix.praktikum8

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FilmViewModel(
    private val repository: FilmRepository = FilmRepository()
) : ViewModel() {

    private val _films = MutableStateFlow<List<Film>>(emptyList())
    val films: StateFlow<List<Film>> = _films

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _total = MutableStateFlow(0)
    val total: StateFlow<Int> = _total

    private val _offset = MutableStateFlow(0)
    val offset: StateFlow<Int> = _offset

    private val _endReached = MutableStateFlow(false)
    val endReached: StateFlow<Boolean> = _endReached

    var term: String = ""
        private set

    private val limit = 5

    init {
        loadFilms()
    }

    fun loadFilms() {
        if (_isLoading.value) return

        _offset.value = 0
        _endReached.value = false
        _films.value = emptyList()

        loadPage(0)
    }

    fun loadNextPage() {
        if (_isLoading.value || _endReached.value) return

        val nextOffset = _offset.value + limit

        if (nextOffset >= _total.value) {
            _endReached.value = true
            return
        }

        loadPage(nextOffset)
    }

    fun search(newTerm: String) {
        term = newTerm
        loadFilms()
    }

    fun loadAllFilms() {
        term = ""
        loadFilms()
    }

    private fun loadPage(targetOffset: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = repository.getFilms(
                    query = term,
                    limit = limit,
                    offset = targetOffset
                )

                _total.value = result.total
                _offset.value = targetOffset

                if (targetOffset == 0) {
                    _films.value = result.items
                } else {
                    _films.value = _films.value + result.items
                }

                _endReached.value =
                    _films.value.size >= result.total ||
                            result.items.isEmpty()

            } catch (e: Exception) {
                _error.value = e.message ?: "Gagal memuat film"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
