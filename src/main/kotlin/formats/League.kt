package formats

import users.Player
import tournament.Match

data class LeagueStanding(
    val player: Player,
    val played: Int = 0,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val scored: Int = 0,
    val conceded: Int = 0
)
{
    val points: Int
        get() = wins * 3 + draws
    val scoreDiff: Int
        get() = scored - conceded
}

class League : TournamentFormat
{
    override val formatName: String = "League"
    override val allowDraws: Boolean = true

    private fun updateStanding(
        table: MutableMap<Player, LeagueStanding>,
        player: Player,
        ownScore: Int,
        opponentScore: Int
    )
    {
        val current = table[player] ?: return
        table[player] = current.copy(
            played = current.played + 1,
            wins = current.wins + if (ownScore > opponentScore) 1 else 0,
            draws = current.draws + if (ownScore == opponentScore) 1 else 0,
            losses = current.losses + if (ownScore < opponentScore) 1 else 0,
            scored = current.scored + ownScore,
            conceded = current.conceded + opponentScore
        )
    }

    fun calculateStandings(players: List<Player>, matches: List<Match>): List<LeagueStanding>
    {
        val table = mutableMapOf<Player, LeagueStanding>()
        for (player in players)
        {
            table[player] = LeagueStanding(player)
        }
        for (match in matches)
        {
            if (!match.isFinished) continue

            updateStanding(table, match.player1, match.player1Score, match.player2Score)
            updateStanding(table, match.player2, match.player2Score, match.player1Score)
        }
        return table.values.sortedWith(
            compareByDescending<LeagueStanding> { it.points }
                .thenByDescending { it.scoreDiff }
                .thenByDescending { it.scored }
                .thenByDescending { it.player.elo }
                .thenBy { it.player.name }
        )
    }

    override fun generateBracket(players: List<Player>): List<Match>
    {
        println("Format: ${formatName}, Number of players: ${players.size}")

        val leagueMatches = mutableListOf<Match>()

        for (i in players.indices) {
            for (j in i + 1..< players.size) {
                val match = Match(players[i], players[j])
                leagueMatches.add(match)
            }
        }
            return leagueMatches
    }
}