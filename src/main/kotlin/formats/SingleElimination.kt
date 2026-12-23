package formats

import tournament.Match
import users.Player

class SingleElimination : TournamentFormat
{
    private fun pairSymmetrically(players: List<Player>): List<Match>
    {
        require(players.size % 2 == 0) { "Number of players must be even"}

        val matches = mutableListOf<Match>()
        for (i in 0 until players.size / 2)
        {
            val player1 = players[i]
            val player2 = players[players.lastIndex - i]
            matches.add(Match(player1, player2))
        }
        return matches
    }

    override val formatName: String = "Single Elimination"
    override fun generateBracket(players: List<Player>): List<Match>
    {
        println("Format: ${formatName}, Number of players: ${players.size}")

        val sortedPlayers = players.sortedByDescending { it.elo }

        return pairSymmetrically(sortedPlayers)
    }
    override fun generateNextRound(previousRound: List<Match>): List<Match>
    {
        require(previousRound.isNotEmpty())
        require(previousRound.all { it.isFinished })

        val winners = previousRound.mapNotNull {it.winner}
        require(winners.size == previousRound.size)
        return if (winners.size == 1)
        {
            emptyList()
        }
        else
        {
            pairSymmetrically(winners)
        }
    }

}