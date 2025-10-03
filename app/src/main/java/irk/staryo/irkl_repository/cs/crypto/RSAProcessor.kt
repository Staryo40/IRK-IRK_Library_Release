package irk.staryo.irkl_repository.cs.crypto

import irk.staryo.irkl_repository.models.crypto.RSADecryptResult
import irk.staryo.irkl_repository.models.crypto.RSAResultNoPrime
import irk.staryo.irkl_repository.models.crypto.RSAResultComplete
import irk.staryo.irkl_repository.utils.NumberManipulator
import java.math.BigInteger

class RSAProcessor{
    fun encryptPrime(
        originalText : String,
        p : BigInteger = BigInteger.ONE,
        q : BigInteger = BigInteger.ONE,
        primeBitLength: Int = 12
    ) : RSAResultComplete {
        val (primeP, primeQ) = generateDistinctPrimes(p, q, primeBitLength)

        val n = primeP * primeQ
        val m = (primeP - BigInteger("1")) * (primeQ - BigInteger("1"))
        var e = BigInteger("65537")

        while (m.gcd(e) != BigInteger.ONE) {
            e = e.add(BigInteger("2"))
        }

        val d: BigInteger

        while (true) {
            if (m.gcd(e) == BigInteger.ONE) {
                val dCandidate = try {
                    e.modInverse(m)
                } catch (ex: ArithmeticException) {
                    null
                }

                if (dCandidate != null && dCandidate > BigInteger.ONE && dCandidate < m) {
                    d = dCandidate
                    break
                }
            }
            e = e.add(BigInteger("2"))
        }

        val units = unitsFor(n)
        val sb = StringBuilder(originalText.length * units)

        originalText.forEach { ch ->
            val ascii = ch.code.toBigInteger()
            val enc = ascii.modPow(e, n)
            sb.append(bigIntToChars(enc, units))
        }

        val encryptedText = sb.toString()

        return RSAResultComplete(
            originalText = originalText,
            encryptedText = encryptedText,
            publicE = e,
            privateD = d,
            p = primeP,
            q = primeQ,
            n = n,
            m = m
        )
    }

    fun generateDistinctPrimes(p: BigInteger, q: BigInteger, primeBitLength: Int): Pair<BigInteger, BigInteger> {
        var primeP = p
        var primeQ = q

        if (primeP == BigInteger.ONE) {
            primeP = NumberManipulator.generateBigRandomPrime(primeBitLength)
        }
        if (primeQ == BigInteger.ONE) {
            do {
                primeQ = NumberManipulator.generateBigRandomPrime(primeBitLength)
            } while (primeQ == primeP)
        }
        return primeP to primeQ
    }

    fun encryptPublicKey(
        originalText : String,
        e : BigInteger,
        n : BigInteger
    ) : RSAResultNoPrime {
        val units = unitsFor(n)
        val sb = StringBuilder(originalText.length * units)
        originalText.forEach { ch ->
            val ascii = ch.code.toBigInteger()
            val enc = ascii.modPow(e, n)
            sb.append(bigIntToChars(enc, units))
        }

        val encryptedText = sb.toString()
        return RSAResultNoPrime(
            originalText = originalText,
            encryptedText = encryptedText,
            publicE = e,
            n = n
        )
    }

    fun decrypt(encrypted : String, privateD : BigInteger, n : BigInteger) : RSADecryptResult {
        val units = unitsFor(n)
        val chars = encrypted.toCharArray()
        if (chars.size % units != 0) {
            return RSADecryptResult(
                inputText = encrypted,
                decryptedText = "",
                privateD = privateD,
                n = n
            )
        }

        val sb = StringBuilder(chars.size / units)
        var idx = 0
        while (idx < chars.size) {
            val encNum = charsToBigInt(chars, idx, units)
            val decAscii = encNum.modPow(privateD, n).toInt()
            sb.append(decAscii.toChar())
            idx += units
        }

        val decrypted = sb.toString()
        return RSADecryptResult(
            inputText = encrypted,
            decryptedText = decrypted,
            privateD = privateD,
            n = n
        )
    }

    private companion object {
        private const val CHUNK_BITS = 16
        private val MASK_16 = BigInteger.valueOf(0xFFFFL)
    }

    private fun unitsFor(n: BigInteger): Int {
        val bits = n.bitLength()
        return maxOf(1, (bits + CHUNK_BITS - 1) / CHUNK_BITS) // ceil(bits/16)
    }

    private fun bigIntToChars(value: BigInteger, units: Int): String {
        val parts = IntArray(units)
        var tmp = value
        for (i in units - 1 downTo 0) {
            val part = tmp.and(MASK_16).toInt()
            parts[i] = part
            tmp = tmp.shiftRight(CHUNK_BITS)
        }
        val sb = StringBuilder(units)
        for (p in parts) sb.append(p.toChar())
        return sb.toString()
    }

    private fun charsToBigInt(chars: CharArray, offset: Int, units: Int): BigInteger {
        var value = BigInteger.ZERO
        for (i in 0 until units) {
            val code = chars[offset + i].code.toLong()
            value = value.shiftLeft(CHUNK_BITS).add(BigInteger.valueOf(code))
        }
        return value
    }
}