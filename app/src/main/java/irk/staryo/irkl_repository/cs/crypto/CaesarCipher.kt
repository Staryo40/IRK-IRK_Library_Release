package irk.staryo.irkl_repository.cs.crypto

class CaesarCipher(
    val originalText: String,
    var originalShift: Int,
    var onlyAlphabetShift: Boolean = true
) {
    lateinit var resultCipher: String
    var trueShift: Int = originalShift

    fun encrypt() {
        if (originalShift == 0) {
            resultCipher = originalText
            trueShift = originalShift
            return
        }

        if (onlyAlphabetShift) {
            trueShift = originalShift % 26
            val sb = StringBuilder()
            for (c in originalText) {
                if (c in 'a'..'z') {
                    var rawCode = ((c.code - 'a'.code) + trueShift) % 26
                    if (rawCode < 0) rawCode += 26
                    sb.append((rawCode + 'a'.code).toChar())
                } else if (c in 'A'..'Z') {
                    var rawCode = ((c.code - 'A'.code) + trueShift) % 26
                    if (rawCode < 0) rawCode += 26
                    sb.append((rawCode + 'A'.code).toChar())
                } else {
                    sb.append(c)
                }
            }
            resultCipher = sb.toString()
        } else {
            // Full ASCII shift mod 128
            trueShift = originalShift % 128
            val sb = StringBuilder()
            for (c in originalText) {
                val rawCode = (c.code + trueShift) % 128
                sb.append(rawCode.toChar())
            }
            resultCipher = sb.toString()
        }
    }

    fun decrypt() {
        originalShift = -originalShift
        encrypt()
        originalShift = -originalShift
    }
}
