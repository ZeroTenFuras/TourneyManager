package formats

import tournament.Match
import users.Player

interface TournamentFormat
{
    fun generateNextRound(previousRound: List<Match>): List<Match> = emptyList()
    val formatName: String
    fun generateBracket(players: List<Player>) : List<Match>
}