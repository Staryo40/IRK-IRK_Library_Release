package irk.staryo.irkl_repository.ui.utilities.fragments.matrix.pages

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import irk.staryo.irkl_repository.cs.matrix.InverseGaussElimination
import irk.staryo.irkl_repository.enums.MatrixAlgorithmEnum
import irk.staryo.irkl_repository.models.matrix.InverseFinalResult
import irk.staryo.irkl_repository.models.matrix.Matrix
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MatrixInverseViewModel : ViewModel() {
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorToast = MutableLiveData<String?>()
    val errorToast: LiveData<String?> = _errorToast

    private val _inverseOutput = MutableLiveData<InverseFinalResult?>()
    val inverseOutput: LiveData<InverseFinalResult?> = _inverseOutput

    fun clearError() {
        _errorToast.value = null
    }

    fun calculateMatrixInverse(mInput : Matrix){
        _isLoading.value = true

        viewModelScope.launch(Dispatchers.Default) {
            try{
                val processor = InverseGaussElimination(mInput)
                processor.generateSteps()

                val result = InverseFinalResult(processor.steps, processor.inverseMatrix)
                _inverseOutput.postValue(result)
            } catch (e: Exception){
                _errorToast.postValue("Inverse error: ${e.message}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}