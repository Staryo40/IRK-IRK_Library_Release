package irk.staryo.irkl_repository.ui.utilities.fragments.matrix

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MatrixViewModel : ViewModel() {
    private val _matrixOperationOptions = MutableLiveData<List<String>>()
    val matrixOperationOptions: LiveData<List<String>> = _matrixOperationOptions

    init {
        _matrixOperationOptions.value = listOf(
            "Determinant",
            "Inverse",
            "Gauss-Jordan Elimination",
            "Cramer's Rule"
        )
    }
}