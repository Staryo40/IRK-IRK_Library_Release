package irk.staryo.irkl_repository.ui.utilities.fragments.crypto.variations

import androidx.lifecycle.ViewModel
import irk.staryo.irkl_repository.enums.RsaFragmentEnum

class RsaViewModel : androidx.lifecycle.ViewModel() {

    private val _currentMode = androidx.lifecycle.MutableLiveData<RsaFragmentEnum>()
    val currentMode: androidx.lifecycle.LiveData<RsaFragmentEnum> = _currentMode

    fun setMode(mode: RsaFragmentEnum) {
        if (_currentMode.value != mode) {
            _currentMode.value = mode
        }
    }
}