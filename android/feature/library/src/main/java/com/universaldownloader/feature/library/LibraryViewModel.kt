package com.universaldownloader.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universaldownloader.core.domain.model.LibraryMedia
import com.universaldownloader.core.domain.usecase.ObserveLibraryUseCase
import com.universaldownloader.core.domain.usecase.SyncLibraryUseCase
import com.universaldownloader.core.domain.repository.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val observeLibrary: ObserveLibraryUseCase,
    private val syncLibrary: SyncLibraryUseCase,
    private val repository: LibraryRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val sort = MutableStateFlow("recent")
    val queryText: StateFlow<String> = query
    val sortKey: StateFlow<String> = sort
    val media: StateFlow<List<LibraryMedia>> = combine(query, sort) { q, s -> q to s }
        .flatMapLatest { (q, s) -> observeLibrary(q, s) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init { viewModelScope.launch { syncLibrary() } }
    fun setQuery(value: String) { query.value = value }
    fun setSort(value: String) { sort.value = value }
    fun deleteHistory() = viewModelScope.launch { repository.clearHistory() }
    fun removeFromLibrary(id: String) = viewModelScope.launch { repository.removeFromLibrary(id) }
    fun savePosition(id: String, position: Long) = viewModelScope.launch { repository.savePlaybackPosition(id, position) }
}
