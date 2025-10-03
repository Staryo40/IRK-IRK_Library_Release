package irk.staryo.irkl_repository.ui.utilities

import android.graphics.PorterDuff
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.chip.Chip
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.FragmentUtilitiesBinding
import irk.staryo.irkl_repository.models.UtilityOption

class UtilitiesFragment : Fragment(R.layout.fragment_utilities) {

    private lateinit var binding: FragmentUtilitiesBinding
    private val viewModel: UtilitiesViewModel by viewModels()
    private var isEditMode = false
    private lateinit var pagerAdapter: UtilitiesPagerAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding = FragmentUtilitiesBinding.bind(view)

        setupTabs()
        setupEditButton()
        setupSearchAndChips()
    }

    private fun setupTabs() {
        pagerAdapter = UtilitiesPagerAdapter(this, viewModel.currentlyChosenOption)
        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.offscreenPageLimit = 1

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = viewModel.currentlyChosenOption[position].label
        }.attach()

        binding.tabLayout.post {
            val tabCount = binding.tabLayout.tabCount
            val totalWidth = binding.tabLayout.width
            if (tabCount == 0 || totalWidth == 0) return@post

            val tabWidth = totalWidth / tabCount

            var needsScrollable = false
            for (i in 0 until tabCount) {
                val tab = binding.tabLayout.getTabAt(i) ?: continue
                val tabView = (binding.tabLayout.getChildAt(0) as? ViewGroup)?.getChildAt(i)
                if (tabView == null) {
                    needsScrollable = true
                    break
                }
                val textView = findTabTextView(tabView)
                if (textView == null) {
                    needsScrollable = true
                    break
                }

                textView.measure(0, 0)
                val textWidth = textView.measuredWidth

                if (textWidth > tabWidth) {
                    needsScrollable = true
                    break
                }
            }

            binding.tabLayout.tabMode = if (needsScrollable) {
                TabLayout.MODE_SCROLLABLE
            } else {
                TabLayout.MODE_FIXED
            }

            if (binding.tabLayout.tabMode == TabLayout.MODE_FIXED){
                distributeTabWidthsEqually(binding.tabLayout)
            }
        }
    }

    private fun findTabTextView(tabView: View): TextView? {
        if (tabView is ViewGroup) {
            for (i in 0 until tabView.childCount) {
                val child = tabView.getChildAt(i)
                if (child is TextView) return child
            }
        } else if (tabView is TextView) {
            return tabView
        }
        return null
    }

    private fun distributeTabWidthsEqually(tabLayout: TabLayout) {
        val tabCount = tabLayout.tabCount
        if (tabCount == 0) return
        val totalWidth = tabLayout.width
        val tabWidth = totalWidth / tabCount

        val tabStrip = tabLayout.getChildAt(0) as? ViewGroup ?: return
        for (i in 0 until tabStrip.childCount) {
            val tabView = tabStrip.getChildAt(i)
            val params = tabView.layoutParams
            params.width = tabWidth
            tabView.layoutParams = params
        }
    }

    private fun setupEditButton() {
        binding.btnEditTabs.setOnClickListener {
            isEditMode = !isEditMode

            val (color, pagerVisibility, dropdownVisibility) = if (isEditMode) {
                Triple(
                    ContextCompat.getColor(binding.root.context, R.color.darkBlue),
                    View.GONE,
                    View.VISIBLE
                )
            } else {
                Triple(
                    ContextCompat.getColor(binding.root.context, R.color.grayIcon),
                    View.VISIBLE,
                    View.GONE
                )
            }

            binding.btnEditTabs.setColorFilter(color, PorterDuff.Mode.SRC_IN)
            binding.viewPager.visibility = pagerVisibility
            binding.editDropdown.visibility = dropdownVisibility

            if (!isEditMode) {
                viewModel.restoreIfLessThanThree()
                binding.viewPager.adapter = pagerAdapter
                pagerAdapter.updateData(viewModel.currentlyChosenOption)
                refreshChipGroup(viewModel.utilityOptionList)
            } else {
                binding.viewPager.adapter = null
            }
        }
    }

    private fun setupSearchAndChips() {
        refreshChipGroup(viewModel.utilityOptionList)
    }

    private fun refreshChipGroup(options: List<UtilityOption>) {
        val sortedOptions = options.sortedWith(compareBy(
            { if (viewModel.currentlyChosenOption.contains(it)) 0 else 1 }, // selected first
            { viewModel.currentlyChosenOption.indexOf(it).takeIf { idx -> idx >= 0 } ?: Int.MAX_VALUE } // preserve chosen order
        ))

        binding.chipGroupUtilities.removeAllViews()
        sortedOptions.forEach { option ->
            val chip = Chip(requireContext()).apply {
                text = option.label
                isCheckable = true
                isChecked = viewModel.currentlyChosenOption.contains(option)

                chipBackgroundColor = ContextCompat.getColorStateList(
                    requireContext(),
                    R.color.chip_state_color
                )
                setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))

                setOnCheckedChangeListener { buttonView, isChecked ->
                    try {
                        if (isChecked) {
//                            Log.d("UtilitiesDebug", "Adding utility: ${option.label}")
                            viewModel.addUtility(option)
                        } else {
//                            Log.d("UtilitiesDebug", "Removing utility: ${option.label}")
                            viewModel.removeUtility(option)
                        }

                        pagerAdapter.updateData(viewModel.currentlyChosenOption)
                        refreshChipGroup(viewModel.utilityOptionList) // refresh after change

//                        Log.d("UtilitiesDebug", "Current chosen options: ${viewModel.currentlyChosenOption.map { it.label }}")
                    } catch (e: IllegalStateException) {
                        (buttonView as Chip).isChecked = false
                        Toast.makeText(requireContext(), e.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }

            val params = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.topMargin = 0
            params.bottomMargin = 0

            binding.chipGroupUtilities.addView(chip)
        }
    }

}

