package tournament

import users.Player
import users.Referee

class Match (val player1: Player, val player2: Player)
{
    var player1Score: Int = 0
        private set
    var player2Score: Int = 0
        private set
    var isFinished: Boolean = false
        private set

    val winner: Player?
            get() = when {
                !isFinished -> null
                player1Score > player2Score -> player1
                player2Score > player1Score -> player2
                else -> null
            }

    fun recordResult(referee: Referee, score1: Int, score2: Int, allowDraws: Boolean = true)
    {
        require(!isFinished) { "The result of this match was already registered"}
        require(score1 >= 0 && score2 >= 0) { "One of the match scores is negative"}
        require(allowDraws || score1 != score2) { "Draws are not allowed in this match"}
        this.player1Score = score1
        this.player2Score = score2
        isFinished = true
    }
}