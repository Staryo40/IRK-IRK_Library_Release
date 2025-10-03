package irk.staryo.irkl_repository.ui.about

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import irk.staryo.irkl_repository.R

class AboutViewModel : ViewModel() {
    private val _featureList = MutableLiveData<List<String>>()
    val featureList: LiveData<List<String>> = _featureList
    init {
        _featureList.value = listOf(
            "Reference search: search for materials from Dr. Rinaldi Munir's homepage",
            "Matrix operations: determinant, inverse, Gauss-Jordan elimination, cramer's rule",
            "Cryptography: Caesar cipher, RSA",
            "Huffman encoding and decoding"
        )
    }
}
