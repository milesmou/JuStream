package dev.margbug.mydouyin.tv.ui

import dev.margbug.mydouyin.tv.core.Detail
import dev.margbug.mydouyin.tv.core.Episode
import dev.margbug.mydouyin.tv.core.MediaCard
import dev.margbug.mydouyin.tv.core.Mode
import dev.margbug.mydouyin.tv.core.PlayRequest
import dev.margbug.mydouyin.tv.core.PlaySession
import dev.margbug.mydouyin.tv.core.Route
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HongguoPreloadTest {

    private fun hongguoSession(
        currentEpisodeIndex: Int = 0,
        skipOutroSec: Int = 0,
        source: Mode = Mode.HONGGUO,
        isLive: Boolean = false,
    ) = PlaySession(
        sessionId = "hg-ep-$currentEpisodeIndex",
        source = source,
        id = "series-1",
        title = "测试短剧",
        isLive = isLive,
        isVertical = true,
        streamUrl = "http://127.0.0.1/ep-$currentEpisodeIndex.mp4",
        episodes = listOf(
            Episode(index = 0, id = "ep-1", title = "第1集"),
            Episode(index = 1, id = "ep-2", title = "第2集"),
        ),
        currentEpisodeIndex = currentEpisodeIndex,
        skipOutroSec = skipOutroSec,
    )

    @Test
    fun triggersNextEpisodePreloadAtSixtyPercent() {
        val session = hongguoSession(currentEpisodeIndex = 0)
        val request = PlayRequest(source = Mode.HONGGUO, id = "series-1", episodeIndex = 0, episodeId = "ep-1", quality = "720p")

        // Below 60%: do not preload yet.
        assertNull(nextHongguoEpisodeRequest(session, request, positionMs = 59_999L, durationMs = 100_000L))

        // At 60%: returns next episode request preserving quality.
        val next = nextHongguoEpisodeRequest(session, request, positionMs = 60_000L, durationMs = 100_000L)
        assertEquals(request.copy(episodeIndex = 1, episodeId = "ep-2"), next)

        // Last episode has no next episode to preload.
        val lastSession = hongguoSession(currentEpisodeIndex = 1)
        assertNull(nextHongguoEpisodeRequest(lastSession, request.copy(episodeIndex = 1, episodeId = "ep-2"), positionMs = 80_000L, durationMs = 100_000L))

        // Non-Hongguo or live sessions do not trigger Hongguo preload.
        assertNull(nextHongguoEpisodeRequest(hongguoSession(source = Mode.BILI), request.copy(source = Mode.BILI), positionMs = 80_000L, durationMs = 100_000L))
        assertNull(nextHongguoEpisodeRequest(hongguoSession(isLive = true), request, positionMs = 80_000L, durationMs = 100_000L))
    }

    @Test
    fun seamlessAutoAdvanceRespectsSleepTimerAutoplayAndOutroSkip() {
        val session = hongguoSession()

        assertTrue(canSeamlessAutoAdvance(session, isShortFeed = true, autoplayNext = false, skipIntroOutro = true, sleepTimerState = SleepTimerState.Off))
        assertTrue(canSeamlessAutoAdvance(session, isShortFeed = false, autoplayNext = true, skipIntroOutro = false, sleepTimerState = SleepTimerState.Off))
        assertFalse(canSeamlessAutoAdvance(session, isShortFeed = false, autoplayNext = false, skipIntroOutro = false, sleepTimerState = SleepTimerState.Off))

        // "播完本集" or expired sleep timer must disable seamless auto-advance.
        assertFalse(canSeamlessAutoAdvance(session, isShortFeed = true, autoplayNext = true, skipIntroOutro = false, sleepTimerState = SleepTimerState.EndOfEpisode))
        assertFalse(canSeamlessAutoAdvance(session, isShortFeed = true, autoplayNext = true, skipIntroOutro = false, sleepTimerState = SleepTimerState.Expired))

        // Countdown timer still allows episode-to-episode seamless advance until it expires.
        assertTrue(
            canSeamlessAutoAdvance(
                session,
                isShortFeed = true,
                autoplayNext = true,
                skipIntroOutro = false,
                sleepTimerState = SleepTimerState.Countdown(SleepTimerPreset.MIN_15, 300),
            ),
        )

        // Outro-skip active with non-zero skipOutroSec defers to progress loop's fireEnded().
        val withOutro = hongguoSession(skipOutroSec = 10)
        assertFalse(canSeamlessAutoAdvance(withOutro, isShortFeed = true, autoplayNext = true, skipIntroOutro = true, sleepTimerState = SleepTimerState.Off))
        assertTrue(canSeamlessAutoAdvance(withOutro, isShortFeed = true, autoplayNext = true, skipIntroOutro = false, sleepTimerState = SleepTimerState.Off))
    }

    @Test
    fun detailPreloadTargetsResumeOrFirstEpisodeForHongguoOnly() {
        val card = MediaCard(source = Mode.HONGGUO, id = "series-1", title = "测试短剧")
        val route = Route(
            id = "route-0",
            name = "选集",
            episodes = listOf(
                Episode(index = 0, id = "ep-1", title = "第1集"),
                Episode(index = 1, id = "ep-2", title = "第2集"),
            ),
        )

        // Default to first episode when resumeEpisodeIndex is 0.
        val freshDetail = Detail(card = card, routes = listOf(route), resumeRouteId = "route-0", resumeEpisodeIndex = 0)
        assertEquals(
            PlayRequest(source = Mode.HONGGUO, id = "series-1", routeId = "route-0", episodeIndex = 0, episodeId = "ep-1"),
            hongguoDetailPreloadRequest(freshDetail, card),
        )

        // Match resume episode when history points to episode 2.
        val resumedDetail = freshDetail.copy(resumeEpisodeIndex = 1, resumePositionSec = 25)
        assertEquals(
            PlayRequest(source = Mode.HONGGUO, id = "series-1", routeId = "route-0", episodeIndex = 1, episodeId = "ep-2"),
            hongguoDetailPreloadRequest(resumedDetail, card),
        )

        // Skip upcoming reservation-only series and non-Hongguo modes.
        val upcomingCard = card.copy(extra = buildJsonObject { put("reservationOnly", true) })
        assertNull(hongguoDetailPreloadRequest(freshDetail.copy(card = upcomingCard), upcomingCard))

        val biliCard = MediaCard(source = Mode.BILI, id = "BV123")
        assertNull(hongguoDetailPreloadRequest(freshDetail.copy(card = biliCard), biliCard))
    }
}
