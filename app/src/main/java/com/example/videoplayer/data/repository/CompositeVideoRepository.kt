package com.example.videoplayer.data.repository

import android.content.Context
import android.net.Uri
import com.example.videoplayer.data.model.VideoFile

class CompositeVideoRepository(private val context: Context) : VideoRepository {
    private val localRepository = LocalVideoRepository(context)
    private val smbRepository = SmbVideoRepository(
        com.example.videoplayer.data.manager.SmbCredentialStore.getInstance(context)
    )
    private val cloudRepository = CloudVideoRepository(context)

    fun getCachedVideoFiles(folderUri: Uri): List<VideoFile>? {
        return when (folderUri.scheme) {
            "smb" -> SmbVideoRepository.getCachedVideoFiles(folderUri)
            CloudVideoRepository.CLOUD_SCHEME -> CloudVideoRepository.getCachedVideoFiles(folderUri)
            else -> LocalVideoRepository.getCachedVideoFiles(folderUri)
        }
    }

    override suspend fun getVideoFiles(folderUri: Uri): List<VideoFile> {
        return when (folderUri.scheme) {
            "smb" -> smbRepository.getVideoFiles(folderUri)
            CloudVideoRepository.CLOUD_SCHEME -> cloudRepository.getVideoFiles(folderUri)
            else -> localRepository.getVideoFiles(folderUri)
        }
    }

    override suspend fun getSubtitleFiles(folderUri: Uri, videoFileName: String): List<Uri> {
        return when (folderUri.scheme) {
            "smb" -> smbRepository.getSubtitleFiles(folderUri, videoFileName)
            CloudVideoRepository.CLOUD_SCHEME -> cloudRepository.getSubtitleFiles(folderUri, videoFileName)
            else -> localRepository.getSubtitleFiles(folderUri, videoFileName)
        }
    }
}
