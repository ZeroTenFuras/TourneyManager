package users

class Player(id: Int, name: String, var elo: Int = 1000) : User(id, name)
{
    override val roleName: String = "users.Player"
    override fun displayPanel() {
        println("Dzien dobry ${name}. Twoje ELO: ${elo}")
    }
}