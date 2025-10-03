package irk.staryo.irkl_repository.utils

import java.math.BigInteger
import java.security.SecureRandom
import kotlin.random.Random

object NumberManipulator {
    fun isPrime(number: Int): Boolean {
        if (number <= 1) return false
        for (i in 2 until number) {
            if (number % i == 0) {
                return false
            }
        }
        return true
    }

    fun generateRandomPrime(limit: Int = 100_000): Int {
        val random = Random.Default
        while (true) {
            val candidate = random.nextInt(2, limit)
            if (isPrime(candidate)) return candidate
        }
    }

    fun generateBigRandomPrime(maxBitLength: Int = 12): BigInteger {
        val secureRandom = SecureRandom()
        val chosenBitLength = 2 + secureRandom.nextInt(maxBitLength - 1)
        return BigInteger.probablePrime(chosenBitLength, secureRandom)
    }
}