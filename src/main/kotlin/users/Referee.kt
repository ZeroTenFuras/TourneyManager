package users

class Referee(id: Int, name:String) : User(id, name)
{
    override val roleName: String = "Referee"
    override fun displayPanel() {
        println("Dzien dobry sedzio")
    }
}