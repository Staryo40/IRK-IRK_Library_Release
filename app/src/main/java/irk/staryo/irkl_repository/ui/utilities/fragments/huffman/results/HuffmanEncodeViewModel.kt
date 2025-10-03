package irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import irk.staryo.irkl_repository.cs.huffman.HuffmanSolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HuffmanEncodeViewModel : ViewModel() {
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorToast = MutableLiveData<String?>()
    val errorToast: LiveData<String?> = _errorToast

    private val _encodeOutput = MutableLiveData<String?>()
    val encodeOutput: LiveData<String?> = _encodeOutput

    fun clearError() {
        _errorToast.value = null
    }

    fun encodeText(text: String, huffmanSolver: HuffmanSolver?) {
        _isLoading.value = true

        if (text.isEmpty()) {
            _errorToast.value = "Invalid text: empty text"
            _isLoading.value = false
            return
        }

        if (huffmanSolver == null) {
            _errorToast.value = "No Huffman tree available"
            _isLoading.value = false
            return
        }

        viewModelScope.launch(Dispatchers.Default) {
            try {
                val encodedText = huffmanSolver.encodeHuffman(text, huffmanSolver.getCodeTable())

                _encodeOutput.postValue(encodedText)
            } catch (e: Exception) {
                _errorToast.postValue("Failed to encode text: ${e.message}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}