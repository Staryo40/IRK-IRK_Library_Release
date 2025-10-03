package irk.staryo.irkl_repository.ui.utilities

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import irk.staryo.irkl_repository.models.UtilityOption

class UtilitiesPagerAdapter(
    fragment: Fragment,
    private var utilities: List<UtilityOption>
) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = utilities.size

    override fun createFragment(position: Int): Fragment = utilities[position].fragmentSupplier()

    fun updateData(newUtilities: List<UtilityOption>) {
        utilities = newUtilities
        notifyDataSetChanged()
    }
}
