package irk.staryo.irkl_repository.ui.utilities

import irk.staryo.irkl_repository.ui.utilities.fragments.crypto.CryptoFragment
import androidx.lifecycle.ViewModel
import irk.staryo.irkl_repository.models.UtilityOption
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.HuffmanFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.matrix.MatrixFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.test.TestFragment

class UtilitiesViewModel : ViewModel() {
    val utilityOptionList: MutableList<UtilityOption> = mutableListOf()
    val currentlyChosenOption: MutableList<UtilityOption> = mutableListOf()
    private val removedCache: MutableList<UtilityOption> = mutableListOf()

    init {
        utilityOptionList.add(UtilityOption("Matrix Operation") { MatrixFragment() })
        utilityOptionList.add(UtilityOption("Cryptography") { CryptoFragment() })
        utilityOptionList.add(UtilityOption("Huffman") { HuffmanFragment() })
        utilityOptionList.add(UtilityOption("Test") { TestFragment() })

        currentlyChosenOption.addAll(utilityOptionList.take(3))
    }

    fun addUtility(option: UtilityOption) {
        if (currentlyChosenOption.size >= 3) throw IllegalStateException("Maximum 3 utilities allowed")
        currentlyChosenOption.add(option)
        removedCache.remove(option)
    }

    fun removeUtility(option: UtilityOption) {
        currentlyChosenOption.remove(option)
        removedCache.add(option)
    }

    fun restoreIfLessThanThree() {
        while (currentlyChosenOption.size < 3 && removedCache.isNotEmpty()) {
            currentlyChosenOption.add(removedCache.removeAt(0))
        }
    }
}