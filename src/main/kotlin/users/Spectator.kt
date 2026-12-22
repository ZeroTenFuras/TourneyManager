package users

class Spectator(id: Int, name: String) : User(id, name)
{
    override val roleName: String = "users.Spectator"
    override fun displayPanel() {
        println("Dzien dobry kibicu")
    }
}