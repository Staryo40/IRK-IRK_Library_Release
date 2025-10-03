package irk.staryo.irkl_repository.ui.utilities.fragments.huffman

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import irk.staryo.irkl_repository.cs.huffman.HuffmanProcess
import irk.staryo.irkl_repository.cs.huffman.HuffmanSolver
import irk.staryo.irkl_repository.models.huffman.HuffmanCompressionNumbers
import irk.staryo.irkl_repository.models.huffman.HuffmanFinalResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HuffmanViewModel : ViewModel() {
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorToast = MutableLiveData<String?>()
    val errorToast: LiveData<String?> = _errorToast

    private val _huffmanOutput = MutableLiveData<HuffmanFinalResult?>()
    val huffmanOutput: LiveData<HuffmanFinalResult?> = _huffmanOutput

    private val _resultOptions = MutableLiveData<List<String>>()
    val resultOptions: LiveData<List<String>> = _resultOptions

    init {
        _resultOptions.value = listOf(
            "Main Result",
            "Code Table",
            "Frequency Table",
            "Tree Construction",
            "Encode",
            "Decode"
        )
    }

    fun clearError() {
        _errorToast.value = null
    }

    fun executeHuffmanEncoding(text: String) {
        _isLoading.value = true

        if (text.isEmpty()) {
            _errorToast.value = "Invalid text: empty text"
            _isLoading.value = false
            return
        }

        viewModelScope.launch(Dispatchers.Default) {
            try{
                val huffmanSolver = HuffmanSolver(text)
                val huffmanCompression = HuffmanCompressionNumbers(
                    huffmanSolver.numberOfBitFromCompression(),
                    huffmanSolver.numberOfBitFromOriginal(),
                    huffmanSolver.compressionRate()
                )
                val finalTree = huffmanSolver.getFinalTree()
                val huffmanProcess = HuffmanProcess(huffmanSolver.getBeginningQueue())
                huffmanProcess.process()

                if (finalTree == null) throw Exception("Error: unable to create final tree")

                val result = HuffmanFinalResult(
                    encodedText = huffmanSolver.encodeHuffman(text, huffmanSolver.getCodeTable()),
                    compression = huffmanCompression,
                    finalTree = finalTree,
                    frequencyMap = huffmanSolver.getFreqMap(),
                    codeMap = huffmanSolver.getCodeTable(),
                    huffmanProcess = huffmanProcess,
                    huffmanSolver = huffmanSolver
                    )

                _huffmanOutput.postValue(result)
            } catch (e: Exception){
                _errorToast.value = e.message
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}