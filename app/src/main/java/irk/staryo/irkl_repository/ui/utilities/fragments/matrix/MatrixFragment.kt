package irk.staryo.irkl_repository.ui.utilities.fragments.matrix

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.MatrixOperationFragmentBinding
import irk.staryo.irkl_repository.ui.utilities.fragments.matrix.pages.MatrixCramerFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.matrix.pages.MatrixDeterminantFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.matrix.pages.MatrixGaussJordanFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.matrix.pages.MatrixInverseFragment

class MatrixFragment : Fragment(R.layout.matrix_operation_fragment){
    private var _binding: MatrixOperationFragmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MatrixViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = MatrixOperationFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setMatrixOption()
    }

    private fun setMatrixOption() {
        viewModel.matrixOperationOptions.observe(viewLifecycleOwner) { items ->
            val adapter = ArrayAdapter(requireContext(), R.layout.dropdown_menu_popup_item, items)
            binding.matrixOperationSelector.setAdapter(adapter)

            binding.matrixOperationSelector.setText(items[0], false)
            showFragmentForIndex(0)

            binding.matrixOperationSelector.setOnItemClickListener { _, _, position, _ ->
                showFragmentForIndex(position)
            }
        }
    }

    private fun showFragmentForIndex(index: Int) {
        when (index) {
            0 -> showFragment(MatrixDeterminantFragment())
            1 -> showFragment(MatrixInverseFragment())
            2 -> showFragment(MatrixGaussJordanFragment())
            3 -> showFragment(MatrixCramerFragment())
        }
    }

    private fun showFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(binding.matrixContentContainer.id, fragment)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}