package com.example.videoplayer.data.model

import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito

class VideoSortOrderTest {

    private val dummyUri: Uri = Mockito.mock(Uri::class.java)

    private fun file(name: String, size: Long = 100L, lastModified: Long = 1000L): VideoFile =
        VideoFile(name = name, uri = dummyUri, size = size, lastModified = lastModified)

    @Test
    fun sortByNameAsc_usesCaseInsensitiveNaturalOrder() {
        val input = listOf(
            file("ep10.mp4"),
            file("EP2.mp4"),
            file("ep1.mp4"),
            file("ep20.mp4")
        )
        val result = VideoSortOrder.NAME_ASC.sort(input).map { it.name }
        assertEquals(listOf("ep1.mp4", "EP2.mp4", "ep10.mp4", "ep20.mp4"), result)
    }

    @Test
    fun sortByNameDesc_reversesNaturalOrder() {
        val input = listOf(
            file("ep1.mp4"),
            file("ep10.mp4"),
            file("EP2.mp4")
        )
        val result = VideoSortOrder.NAME_DESC.sort(input).map { it.name }
        assertEquals(listOf("ep10.mp4", "EP2.mp4", "ep1.mp4"), result)
    }

    @Test
    fun sortByDateDescAndAsc_handlesLongExtremesAndTieBreaker() {
        val input = listOf(
            file("b.mp4", lastModified = 2000L),
            file("a.mp4", lastModified = 2000L),
            file("oldest.mp4", lastModified = 0L),
            file("newest.mp4", lastModified = Long.MAX_VALUE)
        )
        assertEquals(
            listOf("newest.mp4", "a.mp4", "b.mp4", "oldest.mp4"),
            VideoSortOrder.DATE_DESC.sort(input).map { it.name }
        )
        assertEquals(
            listOf("oldest.mp4", "a.mp4", "b.mp4", "newest.mp4"),
            VideoSortOrder.DATE_ASC.sort(input).map { it.name }
        )
    }

    @Test
    fun sortBySizeDescAndAsc_handlesLongExtremesAndTieBreaker() {
        val input = listOf(
            file("ep10.mp4", size = 500L),
            file("ep2.mp4", size = 500L),
            file("tiny.mp4", size = 0L),
            file("huge.mp4", size = Long.MAX_VALUE)
        )
        assertEquals(
            listOf("huge.mp4", "ep2.mp4", "ep10.mp4", "tiny.mp4"),
            VideoSortOrder.SIZE_DESC.sort(input).map { it.name }
        )
        assertEquals(
            listOf("tiny.mp4", "ep2.mp4", "ep10.mp4", "huge.mp4"),
            VideoSortOrder.SIZE_ASC.sort(input).map { it.name }
        )
    }

    @Test
    fun sortEmptyAndSingleItemLists_doesNotFail() {
        for (order in VideoSortOrder.entries) {
            assertEquals(emptyList<VideoFile>(), order.sort(emptyList()))
            val single = listOf(file("only.mp4"))
            assertEquals(single, order.sort(single))
        }
    }

    @Test
    fun fromKey_fallsBackToNameAscForNullOrInvalidValues() {
        assertEquals(VideoSortOrder.NAME_ASC, VideoSortOrder.fromKey(null))
        assertEquals(VideoSortOrder.NAME_ASC, VideoSortOrder.fromKey(""))
        assertEquals(VideoSortOrder.NAME_ASC, VideoSortOrder.fromKey("UNKNOWN_ORDER"))
        assertEquals(VideoSortOrder.DATE_DESC, VideoSortOrder.fromKey("DATE_DESC"))
        assertEquals(VideoSortOrder.SIZE_ASC, VideoSortOrder.fromKey("SIZE_ASC"))
    }
}
