package com.example.data

import com.example.model.*
import kotlin.random.Random

object LiveBallEngine {

    data class TickResult(
        val updatedMatch: CricketMatch,
        val alert: LiveAlertBanner? = null
    )

    fun simulateNextBall(match: CricketMatch, random: Random = Random.Default): TickResult {
        if (match.status != MatchStatus.LIVE) return TickResult(match)

        val battingInnings = when {
            match.inningsB != null && match.battingTeamCode == match.inningsB.teamCode -> match.inningsB
            match.inningsA != null -> match.inningsA
            else -> return TickResult(match)
        }

        // Determine legal ball outcome weighted by format
        val outcome = pickWeightedOutcome(match.format, random)
        val isLegalDelivery = outcome != BallOutcome.WIDE && outcome != BallOutcome.NO_BALL
        val runsFromBall = when (outcome) {
            BallOutcome.DOT, BallOutcome.WICKET -> 0
            BallOutcome.SINGLE, BallOutcome.WIDE, BallOutcome.NO_BALL -> 1
            BallOutcome.TWO -> 2
            BallOutcome.THREE -> 3
            BallOutcome.FOUR -> 4
            BallOutcome.SIX -> 6
        }

        val nextBallCount = if (isLegalDelivery) battingInnings.ballsInCurrentOver + 1 else battingInnings.ballsInCurrentOver
        val rolledOver = nextBallCount >= 6
        val newCompletedOvers = if (rolledOver) battingInnings.completedOvers + 1 else battingInnings.completedOvers
        val newBallsInOver = if (rolledOver) 0 else nextBallCount

        val newRuns = battingInnings.runs + runsFromBall
        val newWickets = if (outcome == BallOutcome.WICKET && battingInnings.wickets < 9) {
            battingInnings.wickets + 1
        } else {
            battingInnings.wickets
        }

        val totalBallsBowled = newCompletedOvers * 6 + newBallsInOver
        val newRunRate = if (totalBallsBowled == 0) 0.0 else (newRuns * 6.0) / totalBallsBowled

        val updatedInnings = battingInnings.copy(
            runs = newRuns,
            wickets = newWickets,
            completedOvers = newCompletedOvers,
            ballsInCurrentOver = newBallsInOver,
            runRate = newRunRate
        )

        val overLabel = "${battingInnings.completedOvers}.${battingInnings.ballsInCurrentOver + if (isLegalDelivery) 1 else 0}"

        val activeBatter = match.currentBatters.firstOrNull { it.onStrike } ?: match.currentBatters.firstOrNull()
        val activeBowler = match.currentBowler

        val updatedBatters = match.currentBatters.map { batter ->
            if (!batter.onStrike) {
                if (runsFromBall % 2 == 1) batter.copy(onStrike = true) else batter
            } else {
                if (outcome == BallOutcome.WICKET) {
                    LiveBatter("New Batter*", 0, 0, 0, 0, onStrike = true)
                } else {
                    val bRuns = if (outcome == BallOutcome.WIDE) batter.runs else batter.runs + runsFromBall
                    val bBalls = if (outcome == BallOutcome.WIDE) batter.balls else batter.balls + 1
                    val bFours = if (outcome == BallOutcome.FOUR) batter.fours + 1 else batter.fours
                    val bSixes = if (outcome == BallOutcome.SIX) batter.sixes + 1 else batter.sixes
                    val staysOnStrike = if (rolledOver) runsFromBall % 2 == 1 else runsFromBall % 2 == 0
                    batter.copy(
                        runs = bRuns,
                        balls = bBalls,
                        fours = bFours,
                        sixes = bSixes,
                        onStrike = staysOnStrike
                    )
                }
            }
        }

        val updatedBowler = activeBowler?.let { bw ->
            val bwNextBalls = if (isLegalDelivery) bw.ballsInOver + 1 else bw.ballsInOver
            val bwOverRoll = bwNextBalls >= 6
            bw.copy(
                completedOvers = if (bwOverRoll) bw.completedOvers + 1 else bw.completedOvers,
                ballsInOver = if (bwOverRoll) 0 else bwNextBalls,
                runsConceded = bw.runsConceded + runsFromBall,
                wickets = if (outcome == BallOutcome.WICKET) bw.wickets + 1 else bw.wickets
            )
        }

        val batterNameClean = activeBatter?.name?.replace("*", "") ?: "Batter"
        val bowlerName = activeBowler?.name ?: "Bowler"

        val milestoneReached = activeBatter != null &&
            outcome != BallOutcome.WICKET &&
            outcome != BallOutcome.WIDE &&
            ((activeBatter.runs < 50 && activeBatter.runs + runsFromBall >= 50) ||
                (activeBatter.runs < 100 && activeBatter.runs + runsFromBall >= 100))

        val milestoneLabel = when {
            activeBatter != null && activeBatter.runs < 100 && activeBatter.runs + runsFromBall >= 100 ->
                "CENTURY! $batterNameClean reaches 100!"
            activeBatter != null && activeBatter.runs < 50 && activeBatter.runs + runsFromBall >= 50 ->
                "FIFTY! $batterNameClean brings up a crisp half-century!"
            else -> null
        }

        val commentaryText = buildCommentaryLine(
            outcome = outcome,
            batter = batterNameClean,
            bowler = bowlerName,
            format = match.format,
            random = random
        )

        val newBall = CommentaryBall(
            id = "${match.id}_${overLabel}_${System.nanoTime()}",
            overLabel = overLabel,
            bowler = bowlerName,
            batter = batterNameClean,
            runs = runsFromBall,
            outcome = outcome,
            text = commentaryText,
            isMilestone = milestoneReached,
            milestoneNote = milestoneLabel
        )

        val updatedRecent = (listOf(outcome) + match.recentBalls).take(8)
        val updatedCommentary = (listOf(newBall) + match.commentary).take(40)

        val updatedWagon = if (runsFromBall > 0 && outcome != BallOutcome.WIDE) {
            val newShot = WagonWheelShot(
                angleDegrees = random.nextFloat() * 360f,
                distanceRatio = when (runsFromBall) {
                    6 -> 0.96f
                    4 -> 0.87f
                    else -> 0.35f + random.nextFloat() * 0.3f
                },
                runs = runsFromBall
            )
            (match.wagonWheel + newShot).takeLast(18)
        } else {
            match.wagonWheel
        }

        val updatedStatusBanner = if (match.targetRuns != null) {
            val needed = (match.targetRuns - newRuns).coerceAtLeast(1)
            val maxBalls = if (match.format == MatchFormat.T20) 120 else 300
            val ballsLeft = (maxBalls - totalBallsBowled).coerceAtLeast(1)
            "${match.battingTeamCode} need $needed runs in $ballsLeft balls"
        } else {
            "${match.battingTeamCode} ${updatedInnings.scoreFormatted} (${updatedInnings.oversFormatted} ov) • CRR ${"%.2f".format(newRunRate)}"
        }

        val updatedRrr = if (match.targetRuns != null) {
            val needed = (match.targetRuns - newRuns).coerceAtLeast(0)
            val maxBalls = if (match.format == MatchFormat.T20) 120 else 300
            val ballsLeft = (maxBalls - totalBallsBowled).coerceAtLeast(1)
            (needed * 6.0) / ballsLeft
        } else {
            match.requiredRunRate
        }

        val deltaProb = when (outcome) {
            BallOutcome.SIX -> 0.03f
            BallOutcome.FOUR -> 0.015f
            BallOutcome.WICKET -> -0.05f
            BallOutcome.DOT -> -0.005f
            else -> 0.004f
        }
        val sign = if (match.battingTeamCode == match.teamA.code) 1f else -1f
        val nextProbA = (match.winProbTeamA + deltaProb * sign).coerceIn(0.12f, 0.88f)

        val updatedMatch = match.copy(
            inningsA = if (match.inningsB == null || match.battingTeamCode == match.inningsA?.teamCode) updatedInnings else match.inningsA,
            inningsB = if (match.inningsB != null && match.battingTeamCode == match.inningsB.teamCode) updatedInnings else match.inningsB,
            statusBanner = updatedStatusBanner,
            requiredRunRate = updatedRrr,
            winProbTeamA = nextProbA,
            currentBatters = updatedBatters,
            currentBowler = updatedBowler,
            recentBalls = updatedRecent,
            commentary = updatedCommentary,
            wagonWheel = updatedWagon
        )

        val alert = when {
            outcome == BallOutcome.WICKET -> LiveAlertBanner(
                id = newBall.id,
                matchId = match.id,
                title = "WICKET! ${match.teamA.code} vs ${match.teamB.code}",
                message = "$batterNameClean out! $bowlerName strikes at $overLabel (${updatedInnings.scoreFormatted}).",
                category = AlertCategory.WICKET
            )
            milestoneReached && milestoneLabel != null -> LiveAlertBanner(
                id = newBall.id,
                matchId = match.id,
                title = "MILESTONE • ${match.teamA.code} vs ${match.teamB.code}",
                message = milestoneLabel,
                category = AlertCategory.MILESTONE
            )
            outcome == BallOutcome.SIX || outcome == BallOutcome.FOUR -> LiveAlertBanner(
                id = newBall.id,
                matchId = match.id,
                title = "${if (outcome == BallOutcome.SIX) "MAXIMUM SIX" else "FOUR"}! ${match.battingTeamCode} ${updatedInnings.scoreFormatted}",
                message = "$batterNameClean dispatches $bowlerName ($overLabel ov).",
                category = AlertCategory.BOUNDARY
            )
            else -> null
        }

        return TickResult(updatedMatch, alert)
    }

    private fun pickWeightedOutcome(format: MatchFormat, random: Random): BallOutcome {
        val roll = random.nextInt(100)
        return when (format) {
            MatchFormat.T20 -> when {
                roll < 28 -> BallOutcome.DOT
                roll < 62 -> BallOutcome.SINGLE
                roll < 72 -> BallOutcome.TWO
                roll < 86 -> BallOutcome.FOUR
                roll < 94 -> BallOutcome.SIX
                roll < 98 -> BallOutcome.WICKET
                else -> BallOutcome.WIDE
            }
            MatchFormat.ODI -> when {
                roll < 40 -> BallOutcome.DOT
                roll < 74 -> BallOutcome.SINGLE
                roll < 83 -> BallOutcome.TWO
                roll < 93 -> BallOutcome.FOUR
                roll < 96 -> BallOutcome.SIX
                roll < 99 -> BallOutcome.WICKET
                else -> BallOutcome.WIDE
            }
            MatchFormat.TEST -> when {
                roll < 64 -> BallOutcome.DOT
                roll < 82 -> BallOutcome.SINGLE
                roll < 88 -> BallOutcome.TWO
                roll < 95 -> BallOutcome.FOUR
                roll < 97 -> BallOutcome.THREE
                else -> BallOutcome.WICKET
            }
        }
    }

    private fun buildCommentaryLine(
        outcome: BallOutcome,
        batter: String,
        bowler: String,
        format: MatchFormat,
        random: Random
    ): String {
        return when (outcome) {
            BallOutcome.SIX -> listOf(
                "MASSIVE HIT! $batter clears the front leg and launches $bowler high over long-on!",
                "SAILED INTO THE STANDS! $batter picks the slower delivery and deposits it over deep midwicket."
            ).random(random)
            BallOutcome.FOUR -> listOf(
                "CRACKING BOUNDARY! $batter leans into a crisp drive through extra cover off $bowler.",
                "RACED TO THE FENCE! Short and wide from $bowler, $batter cuts fiercely behind point."
            ).random(random)
            BallOutcome.WICKET -> listOf(
                "OUT! BIG BREAKTHROUGH! $bowler gets sharp seam movement and finds the outside edge of $batter!",
                "TIMBER! $bowler bowls a razor-sharp yorker right under $batter's bat!"
            ).random(random)
            BallOutcome.TWO -> "Worked firmly into the deep pocket, $batter sprints back comfortably for two."
            BallOutcome.THREE -> "Timed beautifully past mid-on, the outfielder chases it down just inside the rope—three runs."
            BallOutcome.SINGLE -> "Soft hands from $batter, nudged into the gap for a brisk single."
            BallOutcome.WIDE -> "Drifts down the leg side under pressure, signaled wide by the umpire."
            BallOutcome.NO_BALL -> "Overstepped! $bowler concedes a no-ball and a free hit is coming up."
            BallOutcome.DOT -> if (format == MatchFormat.TEST) {
                "Good channel outside off from $bowler, $batter watches the seam closely and leaves."
            } else {
                "Tight yorker on off-stump by $bowler, $batter can only jam it back down the pitch."
            }
        }
    }
}
