package users

abstract class User(val id: Int, val name: String)
{
    abstract val roleName: String
    abstract fun displayPanel()
}