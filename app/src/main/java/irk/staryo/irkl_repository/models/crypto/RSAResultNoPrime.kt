package irk.staryo.irkl_repository.models.crypto

import java.math.BigInteger

data class RSAResultNoPrime(
    val originalText: String,
    val encryptedText: String,
    val publicE: BigInteger,
    val n: BigInteger
)