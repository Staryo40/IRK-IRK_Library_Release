package irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results

import android.widget.Toast
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import irk.staryo.irkl_repository.cs.huffman.HuffmanSolver
import irk.staryo.irkl_repository.models.huffman.HuffmanFinalResult
import irk.staryo.irkl_repository.models.huffman.HuffmanNode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HuffmanDecodeViewModel : ViewModel() {
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorToast = MutableLiveData<String?>()
    val errorToast: LiveData<String?> = _errorToast

    private val _decodeOutput = MutableLiveData<String?>()
    val decodeOutput: LiveData<String?> = _decodeOutput

    fun clearError() {
        _errorToast.value = null
    }

    fun decodeText(text: String, huffmanFinalResult: HuffmanFinalResult?) {
        _isLoading.value = true

        if (text.isEmpty()) {
            _errorToast.value = "Invalid text: empty text"
            _isLoading.value = false
            return
        }

        if (!text.matches(Regex("[01]+"))) {
            _errorToast.value = "Invalid text: Input must contain only 0s and 1s"
            _isLoading.value = false
            return
        }

        val huffmanSolver = huffmanFinalResult?.huffmanSolver
        if (huffmanSolver == null) {
            _errorToast.value = "Huffman solver unavailable"
            _isLoading.value = false
            return
        }

        val finalTree = huffmanFinalResult.finalTree

        viewModelScope.launch(Dispatchers.Default) {
            try {
                val decodedText = huffmanSolver.decodeHuffman(text, finalTree)

                _decodeOutput.postValue(decodedText)
            } catch (e: Exception) {
                _errorToast.postValue("Failed to decode text: ${e.message}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}