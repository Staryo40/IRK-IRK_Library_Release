package irk.staryo.irkl_repository.ui.utilities.fragments.matrix.pages

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import irk.staryo.irkl_repository.cs.matrix.GaussJordanElimination
import irk.staryo.irkl_repository.enums.MatrixAlgorithmEnum
import irk.staryo.irkl_repository.models.matrix.GaussFinalResult
import irk.staryo.irkl_repository.models.matrix.Matrix
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MatrixGaussJordanViewModel : ViewModel() {
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorToast = MutableLiveData<String?>()
    val errorToast: LiveData<String?> = _errorToast

    private val _gaussJordanOutput = MutableLiveData<GaussFinalResult?>()
    val gaussJordanOutput: LiveData<GaussFinalResult?> = _gaussJordanOutput

    fun clearError() {
        _errorToast.value = null
    }

    fun calculateGaussJordan(mInput : Matrix){
        _isLoading.value = true

        viewModelScope.launch(Dispatchers.Default) {
            try{
                if (mInput.row < 2 || mInput.row > 6) {
                    throw IllegalArgumentException("Matrix rows must be between 2 and 6")
                }

                if (mInput.col < 3 || mInput.col > 7) {
                    throw IllegalArgumentException("Matrix columns must be between 3 and 7")
                }

                if (mInput.col <= mInput.row) {
                    throw IllegalArgumentException("Invalid augmented matrix: need at least ${mInput.row + 1} columns for ${mInput.row} equations")
                }

                val gj = GaussJordanElimination(mInput)
                gj.generateSteps()

                val result = GaussFinalResult(gj.solution, gj.steps)
                _gaussJordanOutput.postValue(result)
            } catch (e: Exception){
                _errorToast.postValue("Gauss Jordan error: ${e.message}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}