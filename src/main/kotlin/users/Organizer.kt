package users

class Organizer(id: Int, name: String) : User(id, name)
{
    override val roleName: String = "users.Organizer"
    override fun displayPanel() {
        println("Dzien dobry organizatorze")
    }
}