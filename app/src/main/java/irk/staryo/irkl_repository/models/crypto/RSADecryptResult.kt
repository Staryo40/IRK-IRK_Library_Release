package irk.staryo.irkl_repository.models.crypto

import java.math.BigInteger

class RSADecryptResult (
    val inputText: String,
    val decryptedText: String,
    val privateD: BigInteger,
    val n: BigInteger
)