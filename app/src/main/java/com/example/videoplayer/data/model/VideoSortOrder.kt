package com.example.videoplayer.data.model

import com.example.videoplayer.util.NaturalOrderComparator

/**
 * フォルダ内の動画一覧・連続再生順のソート種別。
 * Sort options for video files within a folder (applied to both list display and playback order).
 */
enum class VideoSortOrder {
    NAME_ASC,
    NAME_DESC,
    DATE_DESC,
    DATE_ASC,
    SIZE_DESC,
    SIZE_ASC;

    fun sort(files: List<VideoFile>): List<VideoFile> {
        val comparator = when (this) {
            NAME_ASC -> Comparator<VideoFile> { a, b ->
                NaturalOrderComparator.compare(a.name, b.name)
            }
            NAME_DESC -> Comparator<VideoFile> { a, b ->
                NaturalOrderComparator.compare(b.name, a.name)
            }
            DATE_DESC -> Comparator<VideoFile> { a, b ->
                val cmp = b.lastModified.compareTo(a.lastModified)
                if (cmp != 0) cmp else NaturalOrderComparator.compare(a.name, b.name)
            }
            DATE_ASC -> Comparator<VideoFile> { a, b ->
                val cmp = a.lastModified.compareTo(b.lastModified)
                if (cmp != 0) cmp else NaturalOrderComparator.compare(a.name, b.name)
            }
            SIZE_DESC -> Comparator<VideoFile> { a, b ->
                val cmp = b.size.compareTo(a.size)
                if (cmp != 0) cmp else NaturalOrderComparator.compare(a.name, b.name)
            }
            SIZE_ASC -> Comparator<VideoFile> { a, b ->
                val cmp = a.size.compareTo(b.size)
                if (cmp != 0) cmp else NaturalOrderComparator.compare(a.name, b.name)
            }
        }
        return files.sortedWith(comparator)
    }

    companion object {
        fun fromKey(key: String?): VideoSortOrder {
            return entries.firstOrNull { it.name == key } ?: NAME_ASC
        }
    }
}
