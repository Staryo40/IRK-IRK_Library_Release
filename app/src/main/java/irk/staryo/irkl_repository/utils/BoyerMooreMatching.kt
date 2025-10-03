package irk.staryo.irkl_repository.utils

object BoyerMooreMatching {
    fun checkExist(searchTerm: String, text: String): Boolean {
        if (searchTerm.isEmpty() || text.isEmpty() || searchTerm.length > text.length) {
            return false
        }

        val charShift = mutableMapOf<Char, Int>()
        for (i in 0 until searchTerm.lastIndex) {
            charShift[searchTerm[i]] = searchTerm.lastIndex - i
        }

        var i = 0
        while (i <= text.length - searchTerm.length) {
            var j = searchTerm.lastIndex
            while (j >= 0 && searchTerm[j] == text[i + j]) {
                j--
            }
            if (j < 0) {
                return true
            }
            val shift = charShift[text[i + j]] ?: searchTerm.length
            i += maxOf(1, shift)
        }
        return false
    }
}