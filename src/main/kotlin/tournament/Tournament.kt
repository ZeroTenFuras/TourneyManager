package tournament

import formats.TournamentFormat
import users.Player
import users.Referee

class Tournament private constructor(val name: String, val maxPlayers: Int, val format: TournamentFormat)
{
    private val rounds: MutableList<List<Match>> = mutableListOf()

    fun start (players: List<Player>)
    {
        require(players.size == maxPlayers) { "The number of players must be equal to the maximum number of players"} // zrobić żeby można było mniej niż maksymalna też
        require(rounds.isEmpty()) { "Tournament already started" }
        rounds.add(format.generateBracket(players))
    }
    fun showMatches()
    {
        rounds.forEachIndexed { index, round ->
            println("--- Round ${index+1} ---")
            for (match in round)
            {
                val score = if (match.isFinished) "${match.player1Score} : ${match.player2Score}" else "- : -"
                println("${match.player1.name} vs ${match.player2.name} || $score")
            }
        }
    }
    fun getMatches(): List<Match>
    {
        return rounds.flatten()
    }
    fun advanceToNextRound(): Boolean
    {
        require(rounds.isNotEmpty()) { "Tournament hasn't started yet"}
        val nextRound = format.generateNextRound(rounds.last())
        return if (nextRound.isNotEmpty())
        {
            rounds.add(nextRound)
            true
        }
        else
        {
            false
        }
    }
    fun recordMatchResult(match: Match, referee: Referee, score1: Int, score2:Int)
    {
        require(rounds.isNotEmpty()) { "Tournament hasn't started yet"}
        require(match in rounds.last()) { "Match does not belong to the current round"}
        match.recordResult(referee, score1, score2, allowDraws = format.allowDraws)
    }

    fun getCurrentRound(): List<Match> = rounds.lastOrNull()?.toList() ?: emptyList()

    companion object
    {
        fun createTournament(name: String, maxPlayers: Int, format: TournamentFormat): Tournament
        {
            require(maxPlayers > 0 && maxPlayers % 2 == 0) { "Number of players must be even and positive"}
            require(name.isNotBlank()) { "The name of the tournament cannot be empty"}

            return Tournament(name, maxPlayers, format)
        }
    }
}