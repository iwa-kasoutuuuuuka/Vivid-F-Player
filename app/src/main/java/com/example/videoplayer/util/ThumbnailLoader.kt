package com.example.videoplayer.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

object ThumbnailLoader {
    private val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
    private val cacheSize = maxMemory / 8 // 利用可能メモリの1/8をサムネイルキャッシュに割り当て

    private val memoryCache = object : LruCache<String, Bitmap>(cacheSize) {
        override fun sizeOf(key: String, bitmap: Bitmap): Int {
            return bitmap.byteCount / 1024
        }
    }

    // 取得失敗したURIを記録し、スクロール往復時の無駄な再デコードを防止
    private val failedCache = ConcurrentHashMap.newKeySet<String>()

    // 同時デコード数を3並列に制限し、高速スクロール時のCPUスパイク・フレーム落ちを防止
    @OptIn(ExperimentalCoroutinesApi::class)
    private val thumbnailDispatcher = Dispatchers.IO.limitedParallelism(3)

    fun getCached(key: String): Bitmap? = memoryCache.get(key)

    fun isKnownFailed(key: String): Boolean = failedCache.contains(key)

    suspend fun loadThumbnail(context: Context, uri: Uri): Bitmap? = withContext(thumbnailDispatcher) {
        val key = uri.toString()
        memoryCache.get(key)?.let { return@withContext it }
        if (failedCache.contains(key)) return@withContext null

        // SMB動画はネットワーク遅延・通信量抑制のためスキップ
        if (uri.scheme == "smb") return@withContext null

        val appContext = context.applicationContext
        val diskFile = diskCacheFile(appContext, key)

        // 1. ディスクキャッシュから高速復元（アプリ再起動後も瞬時表示）
        if (diskFile.exists()) {
            val cached = runCatching { BitmapFactory.decodeFile(diskFile.absolutePath) }.getOrNull()
            if (cached != null) {
                memoryCache.put(key, cached)
                return@withContext cached
            }
        }

        // Google Drive 等のクラウドプロバイダでは、MediaMetadataRetriever フォールバックによる
        // ネットワーク越しの重い読み込みを避けるため ContentResolver.loadThumbnail のみ試す
        val isCloudProvider = uri.authority?.contains("com.google.android.apps.docs", ignoreCase = true) == true

        try {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    appContext.contentResolver.loadThumbnail(uri, Size(160, 100), null)
                } catch (_: Exception) {
                    if (isCloudProvider) null else loadWithRetriever(appContext, uri)
                }
            } else {
                if (isCloudProvider) null else loadWithRetriever(appContext, uri)
            }

            if (bitmap != null) {
                memoryCache.put(key, bitmap)
                saveToDisk(diskFile, bitmap)
            } else {
                failedCache.add(key)
            }
            bitmap
        } catch (_: Exception) {
            failedCache.add(key)
            null
        }
    }

    private fun diskCacheFile(context: Context, key: String): File {
        val dir = File(context.cacheDir, "video_thumbs")
        if (!dir.exists()) dir.mkdirs()
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }
        return File(dir, "$hex.jpg")
    }

    private fun saveToDisk(file: File, bitmap: Bitmap) {
        runCatching {
            val tmp = File(file.parentFile, "${file.name}.${Thread.currentThread().id}.tmp")
            FileOutputStream(tmp).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
            }
            if (!tmp.renameTo(file)) {
                tmp.delete()
            }
        }
    }

    private fun loadWithRetriever(context: Context, uri: Uri): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            val pfd = try {
                context.contentResolver.openFileDescriptor(uri, "r")
            } catch (_: Exception) {
                null
            }

            if (pfd != null) {
                pfd.use {
                    retriever.setDataSource(it.fileDescriptor)
                    extractFrame(retriever)
                }
            } else {
                retriever.setDataSource(context, uri)
                extractFrame(retriever)
            }
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {}
        }
    }

    private fun extractFrame(retriever: MediaMetadataRetriever): Bitmap? {
        val targetWidth = 160
        val targetHeight = 100
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            retriever.getScaledFrameAtTime(1_000_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, targetWidth, targetHeight)
                ?: retriever.getScaledFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, targetWidth, targetHeight)
        } else {
            val fullBitmap = retriever.getFrameAtTime(1_000_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            if (fullBitmap != null) {
                val scaled = Bitmap.createScaledBitmap(fullBitmap, targetWidth, targetHeight, true)
                if (scaled != fullBitmap) fullBitmap.recycle()
                scaled
            } else {
                null
            }
        }
    }
}
