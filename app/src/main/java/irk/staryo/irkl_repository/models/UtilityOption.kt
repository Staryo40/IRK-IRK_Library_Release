package irk.staryo.irkl_repository.models

import androidx.fragment.app.Fragment

data class UtilityOption(
    val label : String,
    val fragmentSupplier: () -> Fragment
) {
    override fun equals(other: Any?): Boolean {
        return other is UtilityOption && label == other.label
    }

    override fun hashCode(): Int {
        return label.hashCode()
    }
}