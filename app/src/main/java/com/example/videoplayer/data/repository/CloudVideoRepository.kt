package com.example.videoplayer.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.example.videoplayer.data.model.VideoFile
import com.example.videoplayer.util.NaturalOrderComparator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Google Drive 等のクラウドストレージ（SAF OpenMultipleDocuments で選択された動画）を
 * 仮想フォルダとして管理・一覧取得するリポジトリ。
 * Manages videos picked from cloud providers (e.g. Google Drive) via SAF OpenMultipleDocuments.
 */
class CloudVideoRepository(private val context: Context) : VideoRepository {

    companion object {
        const val CLOUD_SCHEME = "cloud"
        val GOOGLE_DRIVE_FOLDER_URI: Uri = Uri.parse("cloud://google_drive")

        private const val PREFS_NAME = "cloud_videos_prefs"
        private const val KEY_URIS = "cloud_video_uris"
        private const val CACHE_TTL_MS = 60_000L

        private val videoCache = ConcurrentHashMap<String, Pair<Long, List<VideoFile>>>()

        fun getCachedVideoFiles(folderUri: Uri): List<VideoFile>? {
            val entry = videoCache[folderUri.toString()] ?: return null
            if (System.currentTimeMillis() - entry.first > CACHE_TTL_MS) return null
            return entry.second
        }

        fun addVideos(context: Context, uris: List<Uri>) {
            val appContext = context.applicationContext
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val current = prefs.getStringSet(KEY_URIS, emptySet())?.toMutableSet() ?: mutableSetOf()
            for (uri in uris) {
                runCatching {
                    appContext.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                current.add(uri.toString())
            }
            prefs.edit().putStringSet(KEY_URIS, current).apply()
            clearCache(GOOGLE_DRIVE_FOLDER_URI)
        }

        fun clearAll(context: Context) {
            val appContext = context.applicationContext
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = prefs.getStringSet(KEY_URIS, emptySet()) ?: emptySet()
            for (uriStr in existing) {
                runCatching {
                    appContext.contentResolver.releasePersistableUriPermission(
                        Uri.parse(uriStr),
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }
            prefs.edit().remove(KEY_URIS).apply()
            clearCache(GOOGLE_DRIVE_FOLDER_URI)
        }

        fun clearCache(folderUri: Uri) {
            videoCache.remove(folderUri.toString())
        }
    }

    override suspend fun getVideoFiles(folderUri: Uri): List<VideoFile> = withContext(Dispatchers.IO) {
        getCachedVideoFiles(folderUri)?.let { return@withContext it }

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val uriStrings = prefs.getStringSet(KEY_URIS, emptySet()) ?: emptySet()
        val videoList = mutableListOf<VideoFile>()

        for (uriStr in uriStrings) {
            val uri = Uri.parse(uriStr)
            val meta = queryMetadata(uri)
            videoList.add(
                VideoFile(
                    name = meta.first,
                    uri = uri,
                    size = meta.second,
                    lastModified = meta.third,
                    isRemote = true
                )
            )
        }

        val sorted = videoList.sortedWith { a, b -> NaturalOrderComparator.compare(a.name, b.name) }
        videoCache[folderUri.toString()] = System.currentTimeMillis() to sorted
        sorted
    }

    private fun queryMetadata(uri: Uri): Triple<String, Long, Long> {
        var name = uri.lastPathSegment ?: "Cloud Video"
        var size = 0L
        var lastModified = 0L
        runCatching {
            val projection = arrayOf(
                OpenableColumns.DISPLAY_NAME,
                OpenableColumns.SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
            )
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                        name = cursor.getString(nameIdx) ?: name
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        size = cursor.getLong(sizeIdx)
                    }
                    if (modIdx >= 0 && !cursor.isNull(modIdx)) {
                        lastModified = cursor.getLong(modIdx)
                    }
                }
            }
        }
        return Triple(name, size, lastModified)
    }

    override suspend fun getSubtitleFiles(folderUri: Uri, videoFileName: String): List<Uri> = emptyList()
}
