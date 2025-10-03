package irk.staryo.irkl_repository.models.crypto

data class RSAPrimeEncryptionOutput(
    val p: Int,
    val q: Int,
    val m: Int,
    val mFormula: String,
    val n: Int,
    val nFormula: String,
    val e: Int,
    val d: Int,
    val encryptFormula: String,
    val decryptFormula: String,
    val encryptedText: String,
)