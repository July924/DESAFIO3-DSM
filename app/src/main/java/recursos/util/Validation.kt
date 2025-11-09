package recursos.util


object Validation {
    private val PASSWORD_REGEX = Regex("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[!@#\\\$%\\^&\\*]).{8,}\$")

    fun isPasswordValid(password: String): Boolean {
        return PASSWORD_REGEX.matches(password)
    }
}
