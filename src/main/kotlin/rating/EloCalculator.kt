package rating

import tournament.Match
import kotlin.math.pow
import kotlin.math.roundToInt

class EloCalculator(private val kFactor: Int = 32) {
    fun updateRatings(match: Match) {
        require(match.isFinished) { "Nie mozna przeliczyc ELO dla niezakonczonego meczu" }
        val player1 = match.player1
        val player2 = match.player2
        val player1WinProbability = 1.0 / (1.0 + 10.0.pow((player2.elo - player1.elo) / 400.0))
        val actualScore = when (match.winner) {
            player1 -> 1.0
            player2 -> 0.0
            else -> 0.5
        }
        val eloChange = (kFactor * (actualScore - player1WinProbability)).roundToInt()
        player1.elo = (player1.elo + eloChange).coerceAtLeast(0)
        player2.elo = (player2.elo - eloChange).coerceAtLeast(0)
    }

}