package formats

import users.Player
import tournament.Match

class League : TournamentFormat
{
    override val formatName: String = "League"
    override val allowDraws: Boolean = true
    override fun generateBracket(players: List<Player>): List<Match>
    {
        println("Format: ${formatName}, Liczba graczy: ${players.size}")

        val leagueMatches = mutableListOf<Match>()

        for (i in players.indices) {
            for (j in i + 1 until players.size) {
                val mecz = Match(players[i], players[j])
                leagueMatches.add(mecz)
            }
        }
            return leagueMatches
    }
}