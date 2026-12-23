import users.Referee
import rating.EloCalculator
import ui.ConsoleMenu

fun main()
{
    val eloCalculator = EloCalculator()
    val referee = Referee(1, "Sedzia_Kalosz")
    ConsoleMenu(eloCalculator, referee).run()
}