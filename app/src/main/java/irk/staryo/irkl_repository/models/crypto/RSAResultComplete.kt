package irk.staryo.irkl_repository.models.crypto

import java.math.BigInteger

data class RSAResultComplete(
    val originalText: String,
    val encryptedText: String,
    val publicE: BigInteger,
    val privateD: BigInteger,
    val p: BigInteger,
    val q: BigInteger,
    val n: BigInteger,
    val m: BigInteger
)