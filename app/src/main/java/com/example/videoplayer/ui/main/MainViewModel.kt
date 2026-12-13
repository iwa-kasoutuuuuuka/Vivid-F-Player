package com.example.videoplayer.ui.main

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.videoplayer.data.manager.AppSettings
import com.example.videoplayer.data.manager.SmbCredentialStore
import com.example.videoplayer.data.model.VideoFile
import com.example.videoplayer.data.model.VideoSortOrder
import com.example.videoplayer.data.repository.CloudVideoRepository
import com.example.videoplayer.data.repository.CompositeVideoRepository
import com.example.videoplayer.data.repository.LocalVideoRepository
import com.example.videoplayer.data.repository.SmbVideoRepository
import com.example.videoplayer.util.NaturalOrderComparator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CompositeVideoRepository(application)
    private val prefs = application.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
    private val credentialStore = SmbCredentialStore.getInstance(application)

    // 再生設定はアプリ全体で共有 / Playback settings are shared app-wide
    private val settings = AppSettings.getInstance(application)
    val stopPlaybackEvent = settings.stopPlaybackEvent
    val folderSortOrderChanged = settings.folderSortOrderChanged
    val isBackgroundPlayEnabled = settings.isBackgroundPlayEnabled
    val isAutoPipEnabled = settings.isAutoPipEnabled
    val playbackSpeed = settings.playbackSpeed
    val repeatMode = settings.repeatMode
    val shuffleModeEnabled = settings.shuffleModeEnabled
    val skipSeconds = settings.skipSeconds
    val longPressSpeed = settings.longPressSpeed
    val isVoiceBoostEnabled = settings.isVoiceBoostEnabled
    val isNightModeEnabled = settings.isNightModeEnabled
    val sleepTimerMinutes = settings.sleepTimerMinutes

    private var rawVideoFiles: List<VideoFile> = emptyList()
    private var loadFilesJob: Job? = null

    private val _videoFiles = MutableStateFlow<List<VideoFile>>(emptyList())
    val videoFiles: StateFlow<List<VideoFile>> = _videoFiles

    private val _sortOrder = MutableStateFlow(VideoSortOrder.NAME_ASC)
    val sortOrder: StateFlow<VideoSortOrder> = _sortOrder

    private val _folders = MutableStateFlow<List<Uri>>(emptyList())
    val folders: StateFlow<List<Uri>> = _folders

    private val _currentFolderUri = MutableStateFlow<Uri?>(null)
    val currentFolderUri: StateFlow<Uri?> = _currentFolderUri

    init {
        loadFolders()
    }

    private fun loadFolders() {
        val uris = prefs.getStringSet("folder_uris", emptySet()) ?: emptySet()
        _folders.value = uris
            .sortedWith(NaturalOrderComparator)
            .map { Uri.parse(it) }
    }

    fun addFolder(uri: Uri) {
        val currentSet = prefs.getStringSet("folder_uris", emptySet())?.toMutableSet() ?: mutableSetOf()
        currentSet.add(uri.toString())
        prefs.edit().putStringSet("folder_uris", currentSet).apply()
        loadFolders()
    }

    /**
     * SMBフォルダを登録。認証情報はURLに含めず、暗号化ストアに保存します。
     * Registers an SMB folder; credentials are kept out of the URL and saved to the encrypted store.
     */
    fun addSmbFolder(url: String, username: String, password: String) {
        credentialStore.save(url, username, password)
        val currentSet = prefs.getStringSet("folder_uris", emptySet())?.toMutableSet() ?: mutableSetOf()
        currentSet.add(url)
        prefs.edit().putStringSet("folder_uris", currentSet).apply()
        loadFolders()
    }

    fun addCloudVideos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        CloudVideoRepository.addVideos(getApplication(), uris)
        val cloudUri = CloudVideoRepository.GOOGLE_DRIVE_FOLDER_URI
        val currentSet = prefs.getStringSet("folder_uris", emptySet())?.toMutableSet() ?: mutableSetOf()
        currentSet.add(cloudUri.toString())
        prefs.edit().putStringSet("folder_uris", currentSet).apply()
        loadFolders()
        if (_currentFolderUri.value == cloudUri) {
            loadFiles(cloudUri)
        }
    }

    fun removeFolder(uri: Uri) {
        val currentSet = prefs.getStringSet("folder_uris", emptySet())?.toMutableSet() ?: mutableSetOf()
        currentSet.remove(uri.toString())
        prefs.edit().putStringSet("folder_uris", currentSet).apply()
        settings.removeFolderSortOrder(uri.toString())
        when (uri.scheme) {
            "smb" -> {
                credentialStore.remove(uri.toString(), currentSet)
                SmbVideoRepository.clearCache(uri)
            }
            CloudVideoRepository.CLOUD_SCHEME -> {
                CloudVideoRepository.clearAll(getApplication())
            }
            else -> {
                LocalVideoRepository.clearCache(uri)
                if (uri.scheme == "content") {
                    runCatching {
                        getApplication<Application>().contentResolver.releasePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                }
            }
        }
        loadFolders()
    }

    fun setFolder(uri: Uri) {
        if (_currentFolderUri.value != uri) {
            rawVideoFiles = emptyList()
            _videoFiles.value = emptyList()
        }
        _currentFolderUri.value = uri
        _sortOrder.value = settings.getFolderSortOrder(uri.toString())
        loadFiles(uri)
    }

    fun setSortOrder(order: VideoSortOrder) {
        _sortOrder.value = order
        _currentFolderUri.value?.let { uri ->
            settings.setFolderSortOrder(uri.toString(), order)
        }
        _videoFiles.value = order.sort(rawVideoFiles)
    }

    fun getFolderSortOrder(folderUri: String): VideoSortOrder = settings.getFolderSortOrder(folderUri)

    private fun loadFiles(uri: Uri) {
        loadFilesJob?.cancel()
        loadFilesJob = viewModelScope.launch {
            val fetched = repository.getVideoFiles(uri)
            rawVideoFiles = fetched
            _videoFiles.value = _sortOrder.value.sort(fetched)
        }
    }

    fun setBackgroundPlayEnabled(enabled: Boolean) = settings.setBackgroundPlayEnabled(enabled)
    fun setAutoPipEnabled(enabled: Boolean) = settings.setAutoPipEnabled(enabled)
    fun setPlaybackSpeed(speed: Float) = settings.setPlaybackSpeed(speed)
    fun setRepeatMode(mode: Int) = settings.setRepeatMode(mode)
    fun setShuffleModeEnabled(enabled: Boolean) = settings.setShuffleModeEnabled(enabled)
    fun setSkipSeconds(seconds: Int) = settings.setSkipSeconds(seconds)
    fun setLongPressSpeed(speed: Float) = settings.setLongPressSpeed(speed)
    fun setVoiceBoostEnabled(enabled: Boolean) = settings.setVoiceBoostEnabled(enabled)
    fun setNightModeEnabled(enabled: Boolean) = settings.setNightModeEnabled(enabled)
    fun setSleepTimer(minutes: Int) = settings.setSleepTimer(minutes)
}
