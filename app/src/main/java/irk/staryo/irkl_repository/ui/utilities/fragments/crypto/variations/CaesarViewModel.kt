package irk.staryo.irkl_repository.ui.utilities.fragments.crypto.variations

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import irk.staryo.irkl_repository.cs.crypto.CaesarCipher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CaesarViewModel : ViewModel() {

    private val _trueShift = MutableLiveData<Int>()
    private val _encryptFormula = MutableLiveData<String>()
    private val _decryptFormula = MutableLiveData<String>()
    private val _resultText = MutableLiveData<String>()
    private val _isLoading = MutableLiveData<Boolean>(false)
    private val _errorToast = MutableLiveData<String?>()

    val trueShift: LiveData<Int> = _trueShift
    val encryptFormula: LiveData<String> = _encryptFormula
    val decryptFormula: LiveData<String> = _decryptFormula
    val resultText: LiveData<String> = _resultText
    val isLoading: LiveData<Boolean> = _isLoading
    val errorToast: LiveData<String?> = _errorToast

    fun clearError() {
        _errorToast.value = null
    }

    fun executeCipher(text: String, shiftStr: String, onlyAlphabet: Boolean, encrypt: Boolean) {
        val shiftInt = shiftStr.toIntOrNull()
        if (shiftInt == null) {
            _errorToast.value = "Shift must be a valid integer"
            return
        }

        _isLoading.value = true

        viewModelScope.launch(Dispatchers.Default) {
            val cipher = CaesarCipher(text, shiftInt, onlyAlphabet)
            if (encrypt) cipher.encrypt() else cipher.decrypt()

            val trueShiftVal = cipher.trueShift
            val resultVal = cipher.resultCipher
            val encryptFormulaText = if (onlyAlphabet) {
                "E(p) = (p + $trueShiftVal) mod 26"
            } else {
                "E(p) = (p + $trueShiftVal) mod 128"
            }
            val decryptFormulaText = if (onlyAlphabet) {
                "D(c) = (c – $trueShiftVal) mod 26"
            } else {
                "D(c) = (c – $trueShiftVal) mod 128"
            }

            _trueShift.postValue(trueShiftVal)
            _encryptFormula.postValue(encryptFormulaText)
            _decryptFormula.postValue(decryptFormulaText)
            _resultText.postValue(resultVal)

            _isLoading.postValue(false)
        }
    }
}
