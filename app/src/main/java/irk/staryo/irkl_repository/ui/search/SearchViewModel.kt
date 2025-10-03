package irk.staryo.irkl_repository.ui.search

import androidx.compose.ui.text.toLowerCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import irk.staryo.irkl_repository.models.mata_kuliah.MataKuliahIRK
import irk.staryo.irkl_repository.models.mata_kuliah.MataKuliahSearchItem
import irk.staryo.irkl_repository.utils.BoyerMooreMatching
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SearchViewModel : ViewModel() {

    private val _searchResults = MutableStateFlow<List<MataKuliahSearchItem>>(emptyList())
    val searchResults: StateFlow<List<MataKuliahSearchItem>> = _searchResults.asStateFlow()

    private var allData: List<MataKuliahIRK> = emptyList()

    private val _newestOnly = MutableStateFlow(true)
    val newestOnly: StateFlow<Boolean> = _newestOnly.asStateFlow()

    init {
        viewModelScope.launch {

        }
    }

    fun setNewestOnly(newest: Boolean) {
        _newestOnly.value = newest
    }

    fun setAllData(data: List<MataKuliahIRK>) {
        allData = data
        filterAndUpdate("")
    }

    suspend fun performSearch(searchTerm: String): List<MataKuliahSearchItem> =
        withContext(Dispatchers.Default) {
            val filtered = mutableListOf<MataKuliahSearchItem>()
            val newest = _newestOnly.value

            for (matkul in allData) {
                val yearsToCheck = if (newest && matkul.years.isNotEmpty())
                    listOf(matkul.years.first())
                else
                    matkul.years

                for (year in yearsToCheck) {
                    for (slide in year.slides) {
                        if (searchTerm.isEmpty() ||
                            BoyerMooreMatching.checkExist(
                                searchTerm.lowercase(),
                                slide.title.lowercase()
                            )
                        ) {
                            filtered.add(
                                MataKuliahSearchItem(
                                    mataKuliahTitle = matkul.title,
                                    yearTitle = year.title,
                                    slideTitle = slide.title,
                                    slideLink = slide.link
                                )
                            )
                        }
                    }
                }
            }
            filtered
        }

    fun filterAndUpdate(searchTerm: String) {
        viewModelScope.launch {
            val results = performSearch(searchTerm)
            _searchResults.value = results
        }
    }
}