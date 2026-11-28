package com.auraplayer.presentation.ui.screen.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auraplayer.data.local.entity.DownloadTask
import com.auraplayer.domain.repository.StorageUsage
import com.auraplayer.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val getAllDownloadsUseCase: GetAllDownloadsUseCase,
    private val getActiveDownloadsUseCase: GetActiveDownloadsUseCase,
    private val getStorageUsageUseCase: GetStorageUsageUseCase,
    private val pauseDownloadUseCase: PauseDownloadUseCase,
    private val resumeDownloadUseCase: ResumeDownloadUseCase,
    private val cancelDownloadUseCase: CancelDownloadUseCase
) : ViewModel() {

    private val _downloads = MutableStateFlow(emptyList<DownloadTask>())
    val downloads = _downloads.asStateFlow()

    private val _activeDownloads = MutableStateFlow(emptyList<DownloadTask>())
    val activeDownloads = _activeDownloads.asStateFlow()

    private val _storageUsage = MutableStateFlow<StorageUsage?>(null)
    val storageUsage = _storageUsage.asStateFlow()

    private val _selectedFilter = MutableStateFlow(DownloadFilter.ALL)
    val selectedFilter = _selectedFilter.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                getAllDownloadsUseCase(),
                getActiveDownloadsUseCase(),
                getStorageUsageUseCase()
            ) { all, active, storage ->
                _downloads.value = all
                _activeDownloads.value = active
                _storageUsage.value = storage
            }.distinctUntilChanged().collect()
        }
    }

    fun setFilter(filter: DownloadFilter) {
        _selectedFilter.value = filter
    }

    fun pauseDownload(taskId: Long) {
        viewModelScope.launch {
            pauseDownloadUseCase(taskId)
            loadData()
        }
    }

    fun resumeDownload(taskId: Long) {
        viewModelScope.launch {
            resumeDownloadUseCase(taskId)
            loadData()
        }
    }

    fun cancelDownload(taskId: Long) {
        viewModelScope.launch {
            cancelDownloadUseCase(taskId)
            loadData()
        }
    }
}

// =============================================================================
// Download Filter Enum
// =============================================================================
enum class DownloadFilter(val label: String) {
    ALL("Todos"),
    MUSIC("Música"),
    PODCASTS("Podcasts"),
    ACTIVE("Activas"),
    COMPLETED("Completadas"),
    FAILED("Fallidas")
}