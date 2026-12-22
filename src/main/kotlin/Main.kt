import formats.League
import formats.SingleElimination
import tournament.Tournament
import tournament.Match
import users.Referee
import rating.EloCalculator
import ui.ConsoleMenu

fun playMatch(match: Match, referee: Referee, score1: Int, score2: Int, eloCalculator: EloCalculator)
{
    match.recordResult(referee, score1, score2)
    eloCalculator.updateRatings(match)
    println("Winner: ${match.winner?.name ?: "None / Draw"}")
    match.player1.displayPanel()
    match.player2.displayPanel()
}

fun runCupDemo(eloCalculator: EloCalculator, referee: Referee)
{
    val players = createPlayers()
    val cupTournament = Tournament.createTournament("Puchar Zimy", 8, SingleElimination())
    cupTournament.start(players)
    cupTournament.showMatches()

    do
    {
        for (match in cupTournament.getCurrentRound())
        {
            playMatch(match, referee, 2, 1, eloCalculator)
        }
    } while (cupTournament.advanceToNextRound())
    cupTournament.showMatches()
    println("Tournament Winner: ${cupTournament.getCurrentRound().single().winner?.name}")
}

fun runLeagueDemo(eloCalculator: EloCalculator, referee: Referee)
{
    val players = createPlayers()
    val leagueTournament = Tournament.createTournament("Liga Zimy", 8, League())
    leagueTournament.start(players)
    leagueTournament.showMatches()
    val firstMatch = leagueTournament.getMatches().first()
    playMatch(firstMatch, referee, 1, 0, eloCalculator)
}

fun main()
{
    val eloCalculator = EloCalculator()
    val referee = Referee(1, "Sedzia_Kalosz")
    /*
    runCupDemo(eloCalculator, referee)
    println("=====================")
    runLeagueDemo(eloCalculator, referee)
    */
    ConsoleMenu(eloCalculator, referee).run()
}