package irk.staryo.irkl_repository.ui.utilities.fragments.crypto.variations

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import irk.staryo.irkl_repository.cs.crypto.RSAProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RsaDecryptViewModel : ViewModel() {

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorToast = MutableLiveData<String?>()
    val errorToast: LiveData<String?> = _errorToast

    private val _decryptOutput = MutableLiveData<String?>()
    val decryptOutput: LiveData<String?> = _decryptOutput

    fun clearError() {
        _errorToast.value = null
    }

    fun executeDecrypt(text: String, dStr: String, nStr: String) {
        _isLoading.value = true

        val d = dStr.toIntOrNull()
        if (d == null) {
            _errorToast.value = "Private key d must be a number"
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
            val rsaResult = rsa.decrypt(text, d.toBigInteger(), n.toBigInteger())
            val decrypted = rsaResult.decryptedText

            _decryptOutput.postValue(decrypted)
            _isLoading.postValue(false)
        }
    }
}