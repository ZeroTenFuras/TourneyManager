package ui

import formats.League
import formats.SingleElimination
import formats.TournamentFormat
import rating.EloCalculator
import users.Player
import users.Referee
import tournament.Tournament
class ConsoleMenu(private val eloCalculator: EloCalculator, private val referee: Referee)
{
    private fun createPlayers(): List<Player> = listOf(
        Player(1, "Thomas", 1140),
        Player(2, "Andrew", 1111),
        Player(3, "Morgan", 1059),
        Player(4, "Logan", 1056),
        Player(5, "Kristina", 1011),
        Player(6, "Gabriela", 1009),
        Player(7, "Jessie", 997),
        Player(8, "Molly", 994)
    )

    private fun readIntInRange(prompt: String, range: IntRange): Int
    {
        while (true)
        {
            print(prompt)
            val value = readln().trim().toIntOrNull()
            if (value != null && value in range)
            {
                return value
            }
            println("Invalid input. Please enter a value within range ${range.first}..${range.last}")
        }
    }
    private fun readInt(prompt: String, min: Int = 0): Int
    {
        while (true)
        {
            print(prompt)
            val value = readln().trim().toIntOrNull()
            if (value != null && value >= min)
            {
                return value
            }
            println("Invalid input. Please enter a value greater than or equal to $min")
        }
    }
    private fun readNonBlank(prompt: String, default: String? = null): String
    {
        while (true)
        {
            print(prompt)
            val input = readln().trim()
            if (input.isNotEmpty())
            {
                return input
            }
            else if (default != null)
            {
                return default
            }
            println("Invalid input. Please enter a non-blank value")
        }
    }
    private fun selectFormat(): TournamentFormat
    {
        println()
        println("1. Single Elimination")
        println("2. League")
        return when (readIntInRange("Select Format: ", 1..2))
        {
            1 -> SingleElimination()
            else -> League()
        }
    }
    private fun readCustomPlayers(format: TournamentFormat): List<Player>
    {
        val count = readPlayerCount(format)
        val players = mutableListOf<Player>()

        for (id in 1..count)
        {
            println("\n--- Player $id / $count ---")
            val name = readNonBlank("Name: ")
            val elo = readInt("ELO: ", min = 0)
            players.add(Player(id, name, elo))
        }
        return players
    }
    private fun readPlayerCount(format: TournamentFormat): Int
    {
        while (true)
        {
            val count = readInt("Enter number of players: ", min = 2)
            val isValid = if (format is SingleElimination)
            {
                count in setOf(2, 4, 8, 16)

            }
            else
            {
                count % 2 == 0
            }
            if (isValid) return count

            val rule = if (format is SingleElimination) "2, 4, 8 or 16" else "an even number (>= 2)"
            println("Invalid player count for this format. Enter $rule.")
        }
    }
    private fun showLeagueStandings(league: League, players: List<Player>, tournament: Tournament)
    {
        val standings = league.calculateStandings(players, tournament.getMatches())
        val nameWidth = maxOf("Player".length, standings.maxOfOrNull { it.player.name.length } ?: 0)
        val scoreWidth = maxOf("Score".length, standings.maxOfOrNull { "${it.scored}:${it.conceded}".length } ?: 0)

        println()
        println("Pos | ${"Player".padEnd(nameWidth)} |  P |  W |  D |  L | ${"Score".padStart(scoreWidth)} | Diff | Pts")
        println("----+-" + "-".repeat(nameWidth) + "-+----+----+----+----+-" + "-".repeat(scoreWidth) + "-+------+----")
        standings.forEachIndexed {index, s ->
            val pos = (index + 1).toString().padStart(3)
            val name = s.player.name.padEnd(nameWidth)
            val played = s.played.toString().padStart(2)
            val wins = s.wins.toString().padStart(2)
            val draws = s.draws.toString().padStart(2)
            val losses = s.losses.toString().padStart(2)
            val score = "${s.scored}:${s.conceded}".padStart(scoreWidth)
            val diff = s.scoreDiff.toString().padStart(4)
            val pts = s.points.toString().padStart(3)
            println("$pos | $name | $played | $wins | $draws | $losses | $score | $diff | $pts")
        }
    }
    private fun showRanking(players: List<Player>)
    {
        val sorted = players.sortedByDescending { it.elo }
        sorted.forEachIndexed {index, player -> println("${index+1}. ${player.name} - ${player.elo} ELO")}
    }
    private fun manageTournament(tournament: Tournament, players: List<Player>)
    {
        while (true) {
            val format = tournament.format
            println()
            println("1. Show matches")
            println("2. Record match result")
            println("3. Show ELO ranking")
            println(if (format is League) "4. Show league standings" else "4. Advance to next round")
            println("0. Back to main menu")
            val choice = readIntInRange("Enter your choice: ", 0..4)
            when (choice) {
                0 -> return
                1 -> tournament.showMatches()
                2 -> recordMatchResult(tournament)
                3 -> showRanking(players)
                4 -> if (format is League) {
                    showLeagueStandings(format, players, tournament)
                } else {
                    try {
                        if (tournament.advanceToNextRound()) {
                            println("Next round generated!")
                            tournament.showMatches()
                        } else {
                            val champion = tournament.getCurrentRound().singleOrNull()?.winner
                            if (champion != null) {
                                println("Tournament finished! Champion: ${champion.name} (${champion.elo} ELO)")
                            } else {
                                println("No more rounds. Tournament finished.")
                            }
                        }
                    } catch (e: IllegalArgumentException) {
                        println("Error: ${e.message}")
                    }
                }
            }
        }
    }
    private fun startNewTournament(useDefaultPlayers: Boolean)
    {
        val format = selectFormat()
        val defaultName = if (format is SingleElimination) "Winter Cup" else "Winter League"
        val name = readNonBlank("Tournament name [$defaultName]: ", defaultName)
        val players = if (useDefaultPlayers) createPlayers() else readCustomPlayers(format)

        try
        {
            val tournament = Tournament.createTournament(name, players.size, format)
            tournament.start(players)
            tournament.showMatches()
            manageTournament(tournament, players)
        }
        catch (e: IllegalArgumentException)
        {
            println("Error: ${e.message}")
        }
    }
    private fun recordMatchResult(tournament: Tournament)
    {
        val pendingMatches = tournament.getCurrentRound().filter { !it.isFinished }
        if (pendingMatches.isEmpty())
        {
            println("All matches in the current round are finished.")
            return
        }

        pendingMatches.forEachIndexed { index, match -> println("${index+1}. ${match.player1.name} vs ${match.player2.name}") }
        println("0. Cancel")
        val choice = readIntInRange("Select match: ", 0..pendingMatches.size)
        val match = when(choice)
        {
            0 -> return
            else -> pendingMatches[choice-1]
        }
        val scorePlayer1 = readInt("Enter score for ${match.player1.name}: ")
        val scorePlayer2 = readInt("Enter score for ${match.player2.name}: ")
        try {
            tournament.recordMatchResult(match, referee, scorePlayer1, scorePlayer2)
            eloCalculator.updateRatings(match)
            println("Winner: ${match.winner?.name ?: "Draw"}")
            println("${match.player1.name}: ${match.player1.elo} ELO | ${match.player2.name}: ${match.player2.elo} ELO")
        }
        catch (e: IllegalArgumentException)
        {
            println("Error: ${e.message}")
        }
    }
    fun run()
    {
        while(true)
        {
            println()
            println("=== TourneyManager ===")
            println("1. New tournament (default players)")
            println("2. New tournament (custom players)")
            println("0. Exit")
            val choice = readIntInRange("Enter your choice: ", 0..2)
            when(choice)
            {
                0 -> return
                1 -> startNewTournament(true)
                2 -> startNewTournament(false)
            }
        }
    }
}