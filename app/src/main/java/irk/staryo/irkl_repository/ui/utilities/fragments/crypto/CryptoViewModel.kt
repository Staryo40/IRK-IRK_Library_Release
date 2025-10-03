package irk.staryo.irkl_repository.ui.utilities.fragments.crypto

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CryptoViewModel : ViewModel() {
    private val _cipherOptions = MutableLiveData<List<String>>()
    val cipherOptions: LiveData<List<String>> = _cipherOptions

    init {
        _cipherOptions.value = listOf(
            "Caesar Cipher",
            "RSA Algorithm"
        )
    }
}