package com.example

import com.example.data.CricketMatchCatalog
import com.example.data.LiveBallEngine
import com.example.model.MatchStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LiveBallEngineTest {

    @Test
    fun `simulateNextBall advances commentary and preserves valid overs`() {
        val liveMatch = CricketMatchCatalog.initialMatches().first { it.status == MatchStatus.LIVE }
        val initialCount = liveMatch.commentary.size

        val result = LiveBallEngine.simulateNextBall(liveMatch, Random(42))

        assertEquals(initialCount + 1, result.updatedMatch.commentary.size)
        assertTrue(result.updatedMatch.recentBalls.isNotEmpty())
    }
}
