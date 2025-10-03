package irk.staryo.irkl_repository.ui.utilities.fragments.matrix.pages

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import irk.staryo.irkl_repository.cs.matrix.CramerRule
import irk.staryo.irkl_repository.enums.MatrixAlgorithmEnum
import irk.staryo.irkl_repository.models.matrix.CramerFinalResult
import irk.staryo.irkl_repository.models.matrix.Matrix
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MatrixCramerViewModel : ViewModel() {
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorToast = MutableLiveData<String?>()
    val errorToast: LiveData<String?> = _errorToast

    private val _cramerOutput = MutableLiveData<CramerFinalResult?>()
    val cramerOutput: LiveData<CramerFinalResult?> = _cramerOutput

    private val _determinantDescription = MutableLiveData<String?>()
    val determinantDescription: LiveData<String?> = _determinantDescription

    private val _currentMode = MutableLiveData<MatrixAlgorithmEnum>()
    val currentMode: LiveData<MatrixAlgorithmEnum> = _currentMode

    fun clearError() {
        _errorToast.value = null
    }

    fun setMode(mode: MatrixAlgorithmEnum) {
        if (_currentMode.value != mode) {
            _currentMode.value = mode
        }

        _determinantDescription.value = when(_currentMode.value){
            MatrixAlgorithmEnum.BRUTE_FORCE -> "*Determinant is calculated using Cofactor Expansion"
            MatrixAlgorithmEnum.DIVIDE_AND_CONQUER -> "*Determinant is calculated using Schur Complement where the matrix gets divided into four parts (A, B, C, D) and the determinant is calculated via: \ndet(M) = det(A) - det(D - C * Inv(A) * B)"
        }
    }

    fun calculateCramer(mInput : Matrix){
        _isLoading.value = true

        viewModelScope.launch(Dispatchers.Default) {
            try{
                val processor = CramerRule(mInput)
                if (_currentMode.value == MatrixAlgorithmEnum.BRUTE_FORCE) {
                    processor.solveBruteForce()
                } else {
                    processor.solveDnC()
                }

                val result = CramerFinalResult(
                    d = processor.d,
                    variableDeterminants = processor.variableDeterminants,
                    variableSolutions = processor.variableSolutions
                )

                _cramerOutput.postValue(result)
            } catch (e: Exception){
                _errorToast.postValue("Cramer error: ${e.message}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}