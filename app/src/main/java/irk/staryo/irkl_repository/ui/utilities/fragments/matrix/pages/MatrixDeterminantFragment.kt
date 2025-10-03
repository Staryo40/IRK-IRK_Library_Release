package irk.staryo.irkl_repository.ui.utilities.fragments.matrix.pages

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.MatrixDeterminantFragmentBinding
import irk.staryo.irkl_repository.databinding.MatrixGaussJordanFragmentBinding
import irk.staryo.irkl_repository.enums.MatrixAlgorithmEnum
import irk.staryo.irkl_repository.enums.RsaFragmentEnum
import irk.staryo.irkl_repository.models.matrix.Matrix

class MatrixDeterminantFragment : Fragment() {
    private var _binding: MatrixDeterminantFragmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MatrixDeterminantViewModel by viewModels()

    private var currentMatrixInputs = arrayOf<Array<EditText>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = MatrixDeterminantFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        observeViewModel()
        createMatrixInput(3, 3)
        viewModel.setMode(MatrixAlgorithmEnum.BRUTE_FORCE)
    }

    private fun setupUI() {
        setupDropdowns()
        setupButtons()
    }

    private fun setupDropdowns() {
        // Dimension dropdown (2-6)
        val rowItems = (2..6).map { it.toString() }.toTypedArray()
        val rowAdapter = ArrayAdapter(requireContext(), R.layout.dropdown_menu_popup_item, rowItems)
        binding.matrixDimensionSelector.setAdapter(rowAdapter)
        binding.matrixDimensionSelector.setText("3", false)

        binding.matrixDimensionSelector.setOnItemClickListener { _, _, position, _ ->
            val rows = position + 2
            val cols = binding.matrixDimensionSelector.text.toString().toIntOrNull() ?: 2
            createMatrixInput(rows, cols)
        }
    }

    private fun setupButtons() {
        binding.matrixDeterminantBtn.setOnClickListener {
            executeDeterminant()
        }

        binding.bruteForceBtn.setOnClickListener{
            viewModel.setMode(MatrixAlgorithmEnum.BRUTE_FORCE)
//            Log.d("Determinant", "Bruteforce pressed")
        }

        binding.divideNConquerBtn.setOnClickListener{
            viewModel.setMode(MatrixAlgorithmEnum.DIVIDE_AND_CONQUER)
//            Log.d("Determinant", "Divide and conquer pressed")
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressSpinner.visibility = if (loading) View.VISIBLE else View.GONE
            setUiEnabled(!loading)
        }

        viewModel.errorToast.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        viewModel.determinantOutput.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                val output = "%.3f".format(result)
                binding.outputLayout.visibility = View.VISIBLE
                binding.determinantResult.text = output
                binding.determinantDescription.text = viewModel.determinantDescription.value.toString()
            } else {
                binding.outputLayout.visibility = View.GONE
            }
        }

        viewModel.currentMode.observe(viewLifecycleOwner) { mode ->
            updateSwitchButtons(mode)
        }
    }

    private fun executeDeterminant() {
        val matrix = getMatrixFromInput()
        if (matrix != null) {
            viewModel.calculateMatrixDeterminant(matrix)
        }
    }

    private fun createMatrixInput(rows: Int, cols: Int) {
        binding.matrixInputContainer.removeAllViews()

        val tableLayout = TableLayout(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            isStretchAllColumns = true
        }

        currentMatrixInputs = Array(rows) { Array(cols) { EditText(requireContext()) } }

        for (i in 0 until rows) {
            val tableRow = TableRow(requireContext())

            for (j in 0 until cols) {
                val editText = EditText(requireContext()).apply {
                    hint = "0"
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                            android.text.InputType.TYPE_NUMBER_FLAG_SIGNED or
                            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                    setPadding(8, 8, 8, 8)
                    textSize = 18f
                    setBackgroundResource(R.drawable.table_cell_border)
                    gravity = android.view.Gravity.CENTER
                }

                currentMatrixInputs[i][j] = editText
                tableRow.addView(editText)
            }

            tableLayout.addView(tableRow)
        }

        binding.matrixInputContainer.addView(tableLayout)
    }

    private fun getMatrixFromInput(): Matrix? {
        val rows = currentMatrixInputs.size
        val cols = currentMatrixInputs[0].size

        try {
            val matrix = Matrix(rows, cols)

            for (i in 0 until rows) {
                for (j in 0 until cols) {
                    val text = currentMatrixInputs[i][j].text.toString()
                    if (text.isEmpty()) {
                        Toast.makeText(requireContext(), "Please fill all matrix cells", Toast.LENGTH_SHORT).show()
                        return null
                    }

                    val value = text.toDoubleOrNull()
                    if (value == null) {
                        Toast.makeText(requireContext(), "Invalid number in row ${i+1}, column ${j+1}", Toast.LENGTH_SHORT).show()
                        return null
                    }

                    matrix.data[i][j] = value
                }
            }

            return matrix
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error reading matrix: ${e.message}", Toast.LENGTH_SHORT).show()
            return null
        }
    }

    private fun updateSwitchButtons(mode: MatrixAlgorithmEnum) {
        when (mode) {
            MatrixAlgorithmEnum.BRUTE_FORCE -> {
                binding.bruteForceBtn.apply {
                    setBackgroundColor(resources.getColor(R.color.darkBlue, null))
                    setTextColor(Color.WHITE)
                }
                binding.divideNConquerBtn.apply {
                    setBackgroundColor(Color.WHITE)
                    setTextColor(resources.getColor(R.color.grayIcon, null))
                }
            }

            MatrixAlgorithmEnum.DIVIDE_AND_CONQUER -> {
                binding.divideNConquerBtn.apply {
                    setBackgroundColor(resources.getColor(R.color.darkBlue, null))
                    setTextColor(Color.WHITE)
                }
                binding.bruteForceBtn.apply {
                    setBackgroundColor(Color.WHITE)
                    setTextColor(resources.getColor(R.color.grayIcon, null))
                }
            }
        }
    }

    private fun setUiEnabled(enabled: Boolean) {
        binding.bruteForceBtn.isEnabled = enabled
        binding.divideNConquerBtn.isEnabled = enabled
        binding.matrixDeterminantBtn.isEnabled = enabled
        binding.matrixDimensionSelector.isEnabled = enabled

        for (row in currentMatrixInputs) {
            for (cell in row) {
                cell.isEnabled = enabled
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}