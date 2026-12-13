package com.example.videoplayer.player

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import com.example.videoplayer.data.manager.SmbCredentialStore
import jcifs.smb.SmbRandomAccessFile
import java.io.IOException

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class SmbDataSource(
    private val credentialStore: SmbCredentialStore
) : BaseDataSource(true) {

    private var file: SmbRandomAccessFile? = null
    private var uri: Uri? = null
    private var bytesRemaining: Long = 0
    private var opened = false

    // 256KB 先読みバッファ: ExoPlayer の小チャンク要求をまとめて読み込み、SMB 往復(RTT)を大幅削減
    private val readAheadBuffer = ByteArray(READ_AHEAD_BUFFER_SIZE)
    private var bufferPos = 0
    private var bufferLimit = 0

    override fun open(dataSpec: DataSpec): Long {
        uri = dataSpec.uri
        bufferPos = 0
        bufferLimit = 0
        transferInitializing(dataSpec)

        try {
            val url = dataSpec.uri.toString()
            val smbFile = jcifs.smb.SmbFile(url, credentialStore.contextFor(url))
            val raf = SmbRandomAccessFile(smbFile, "r")
            file = raf
            
            raf.seek(dataSpec.position)
            
            val length = if (dataSpec.length != C.LENGTH_UNSET.toLong()) {
                dataSpec.length
            } else {
                smbFile.length() - dataSpec.position
            }
            if (length < 0) {
                throw androidx.media3.datasource.DataSourceException(
                    androidx.media3.common.PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE
                )
            }
            
            bytesRemaining = length
            opened = true
            transferStarted(dataSpec)
            return length
        } catch (e: Exception) {
            runCatching { file?.close() }
            file = null
            val ioEx = e as? IOException ?: IOException(e)
            throw SmbDataSourceException(ioEx)
        }
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (bytesRemaining == 0L) return C.RESULT_END_OF_INPUT

        val maxReadable = if (bytesRemaining == C.LENGTH_UNSET.toLong()) {
            length
        } else {
            minOf(bytesRemaining, length.toLong()).toInt()
        }

        // 1. 先読みバッファに残りがあれば即座にメモリコピーで返却（ネットワーク往復ゼロ）
        val bufferedAvailable = bufferLimit - bufferPos
        if (bufferedAvailable > 0) {
            val toCopy = minOf(bufferedAvailable, maxReadable)
            System.arraycopy(readAheadBuffer, bufferPos, buffer, offset, toCopy)
            bufferPos += toCopy
            if (bytesRemaining != C.LENGTH_UNSET.toLong()) {
                bytesRemaining -= toCopy
            }
            bytesTransferred(toCopy)
            return toCopy
        }

        // 2. バッファが空で、かつ大きな読み込み要求なら直接読み込む
        if (maxReadable >= READ_AHEAD_BUFFER_SIZE) {
            val bytesRead = try {
                file?.read(buffer, offset, maxReadable) ?: -1
            } catch (e: IOException) {
                throw SmbDataSourceException(e)
            }
            if (bytesRead == -1) return C.RESULT_END_OF_INPUT
            if (bytesRead == 0) return 0
            if (bytesRemaining != C.LENGTH_UNSET.toLong()) {
                bytesRemaining -= bytesRead
            }
            bytesTransferred(bytesRead)
            return bytesRead
        }

        // 3. SMB から最大 256KB を一括先読みしてバッファに補充
        val fetchSize = if (bytesRemaining == C.LENGTH_UNSET.toLong()) {
            READ_AHEAD_BUFFER_SIZE
        } else {
            minOf(bytesRemaining, READ_AHEAD_BUFFER_SIZE.toLong()).toInt()
        }
        val fetched = try {
            file?.read(readAheadBuffer, 0, fetchSize) ?: -1
        } catch (e: IOException) {
            throw SmbDataSourceException(e)
        }
        if (fetched == -1) return C.RESULT_END_OF_INPUT
        if (fetched == 0) return 0

        bufferPos = 0
        bufferLimit = fetched
        val toCopy = minOf(fetched, maxReadable)
        System.arraycopy(readAheadBuffer, 0, buffer, offset, toCopy)
        bufferPos = toCopy
        if (bytesRemaining != C.LENGTH_UNSET.toLong()) {
            bytesRemaining -= toCopy
        }
        bytesTransferred(toCopy)
        return toCopy
    }

    override fun getUri(): Uri? = uri

    override fun close() {
        uri = null
        bufferPos = 0
        bufferLimit = 0
        try {
            file?.close()
        } catch (e: IOException) {
            throw SmbDataSourceException(e)
        } finally {
            file = null
            if (opened) {
                opened = false
                transferEnded()
            }
        }
    }

    companion object {
        private const val READ_AHEAD_BUFFER_SIZE = 256 * 1024
    }

    class SmbDataSourceException(cause: IOException) : IOException(cause)

    class Factory(private val credentialStore: SmbCredentialStore) : DataSource.Factory {
        override fun createDataSource(): DataSource = SmbDataSource(credentialStore)
    }
}
