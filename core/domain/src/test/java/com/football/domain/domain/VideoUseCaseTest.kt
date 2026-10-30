package com.football.domain.domain

import com.football.domain.fake.FakeVideoRepository
import com.football.model.AdUnit
import com.football.model.YoutubeVideo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class VideoUseCaseTest {

    private lateinit var videoRepository: FakeVideoRepository
    private lateinit var videoUseCase: VideoUseCase

    @Before
    fun setup() {
        videoRepository = FakeVideoRepository()
        videoUseCase = VideoUseCase(videoRepository)
    }

    @Test
    fun `getVideos delegates to repository with given parameters`() = runTest {
        val testVideos = listOf(
            YoutubeVideo(
                videoId = "vid_1",
                title = "Highlights Match 1",
                thumbnailUrl = "https://thumb1",
                publishedAt = "2026-10-24",
                channelTitle = "Channel 1"
            ),
            YoutubeVideo(
                videoId = "vid_2",
                title = "Highlights Match 2",
                thumbnailUrl = "https://thumb2",
                publishedAt = "2026-10-24",
                channelTitle = "Channel 2"
            )
        )
        videoRepository.videos = testVideos

        val result = videoUseCase.getVideos(type = "match", id = "101", query = "Highlights").first()
        assertEquals(2, result.size)
        assertEquals("vid_1", result[0].videoId)
        assertEquals("Highlights Match 1", result[0].title)
    }

    @Test
    fun `getVideoHub returns categorized videos`() = runTest {
        val hubData = mapOf(
            "Trending" to listOf(
                YoutubeVideo(
                    videoId = "trend_1",
                    title = "Top Goals",
                    thumbnailUrl = "https://trend",
                    publishedAt = "2026-10-24",
                    channelTitle = "Trending Channel"
                )
            ),
            "Shorts" to listOf(
                YoutubeVideo(
                    videoId = "short_1",
                    title = "Skills",
                    thumbnailUrl = "https://short",
                    publishedAt = "2026-10-24",
                    channelTitle = "Skills Channel"
                )
            )
        )
        videoRepository.videoHub = hubData

        val result = videoUseCase.getVideoHub().first()
        assertEquals(2, result.size)
        assertEquals("Top Goals", result["Trending"]?.first()?.title)
        assertEquals("Skills", result["Shorts"]?.first()?.title)
    }

    @Test
    fun `getShortsAdUnit emits ad unit from repository`() = runTest {
        assertNull(videoUseCase.getShortsAdUnit().first())

        val ad = AdUnit(adUnit = "ca-app-pub-test/shorts", key = "shorts_ad")
        videoRepository.shortsAdUnit = ad

        val result = videoUseCase.getShortsAdUnit().first()
        assertNotNull(result)
        assertEquals("ca-app-pub-test/shorts", result?.adUnit)
        assertEquals("shorts_ad", result?.key)
    }
}
