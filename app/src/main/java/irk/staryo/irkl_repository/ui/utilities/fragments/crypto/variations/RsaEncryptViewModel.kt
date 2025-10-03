package irk.staryo.irkl_repository.ui.utilities.fragments.crypto.variations

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import irk.staryo.irkl_repository.cs.crypto.RSAProcessor
import irk.staryo.irkl_repository.enums.RsaEncryptMethodEnum
import irk.staryo.irkl_repository.models.crypto.RSAPrimeEncryptionOutput
import irk.staryo.irkl_repository.utils.NumberManipulator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RsaEncryptViewModel : ViewModel() {
    private val _method = MutableLiveData(RsaEncryptMethodEnum.PRIME)
    val method: LiveData<RsaEncryptMethodEnum> = _method

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorToast = MutableLiveData<String?>()
    val errorToast: LiveData<String?> = _errorToast

    private val _primeOutput = MutableLiveData<RSAPrimeEncryptionOutput?>()
    val primeOutput: LiveData<RSAPrimeEncryptionOutput?> = _primeOutput

    private val _publicOutput = MutableLiveData<String?>()
    val publicOutput: LiveData<String?> = _publicOutput

    fun clearError() {
        _errorToast.value = null
    }

    fun setMethod(method: RsaEncryptMethodEnum) {
        _method.value = method
        clearError()
        _primeOutput.value = null
        _publicOutput.value = null
    }

    fun executePrime(text: String, pStr: String, qStr: String) {
        _isLoading.value = true

        val p: Int? = if (pStr.isBlank()) 1 else pStr.toIntOrNull()
        val q: Int? = if (qStr.isBlank()) 1 else qStr.toIntOrNull()

        if (p == null || q == null) {
            _errorToast.value = "p and q must be numbers or left blank"
            _isLoading.value = false
            return
        }
        if (p > 31607 || q > 31607) {
            _errorToast.value = "p and q must not exceed 31607"
            _isLoading.value = false
            return
        }
        if (pStr.isNotBlank() && !NumberManipulator.isPrime(p) || qStr.isNotBlank() && !NumberManipulator.isPrime(q)) {
            _errorToast.value = "p and q must be prime numbers"
            _isLoading.value = false
            return
        }

        viewModelScope.launch(Dispatchers.Default) {
            val rsa = RSAProcessor()
            val rsaResult = rsa.encryptPrime(text, p.toBigInteger(), q.toBigInteger())
            val m = rsaResult.m.toInt()
            val n = rsaResult.n.toInt()
            val e = rsaResult.publicE.toInt()
            val d = rsaResult.privateD.toInt()

            val encrypted = rsaResult.encryptedText

            val nFormula = "= ${rsaResult.p.toInt()} * ${rsaResult.q.toInt()} = $n"
            val mFormula = "= (${rsaResult.p.toInt()} - 1) * (${rsaResult.q.toInt()} - 1) = $m"
            val encryptFormula = "= p^($e) (mod $n), p is text"
            val decryptFormula = "= c^($d) (mod $n), c is encrypted"

            val output = RSAPrimeEncryptionOutput(
                p = rsaResult.p.toInt(),
                q = rsaResult.q.toInt(),
                m = m,
                mFormula = mFormula,
                n = n,
                nFormula = nFormula,
                e = e,
                d = d,
                encryptFormula = encryptFormula,
                decryptFormula = decryptFormula,
                encryptedText = encrypted
            )

            _primeOutput.postValue(output)
            _isLoading.postValue(false)
        }
    }

    fun executePublicKey(text: String, eStr: String, nStr: String) {
        _isLoading.value = true

        val e = eStr.toIntOrNull()
        if (e == null) {
            _errorToast.value = "Public key e must be a number"
            _isLoading.value = false
            return
        }

        val n = nStr.toIntOrNull()
        if (n == null) {
            _errorToast.value = "N must be a number"
            _isLoading.value = false
            return
        }

        viewModelScope.launch(Dispatchers.Default) {
            val rsa = RSAProcessor()
            val rsaResult = rsa.encryptPublicKey(text, e.toBigInteger(), n.toBigInteger())
            val encrypted = rsaResult.encryptedText

            _publicOutput.postValue(encrypted)
            _isLoading.postValue(false)
        }
    }
}