package irk.staryo.irkl_repository.ui.utilities.fragments.matrix.pages

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.MatrixCramerFragmentBinding
import irk.staryo.irkl_repository.databinding.MatrixDeterminantFragmentBinding
import irk.staryo.irkl_repository.databinding.MatrixOperationFragmentBinding
import irk.staryo.irkl_repository.enums.MatrixAlgorithmEnum
import irk.staryo.irkl_repository.models.matrix.Matrix
import irk.staryo.irkl_repository.ui.utilities.fragments.matrix.MatrixViewModel

class MatrixCramerFragment : Fragment() {
    private var _binding: MatrixCramerFragmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MatrixCramerViewModel by viewModels()

    private var currentMatrixInputs = arrayOf<Array<EditText>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = MatrixCramerFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        observeViewModel()
        createMatrixInput(3, 4)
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
        binding.variableNumberSelector.setAdapter(rowAdapter)
        binding.variableNumberSelector.setText("3", false)

        binding.variableNumberSelector.setOnItemClickListener { _, _, position, _ ->
            val rows = position + 2
            val cols = rows + 1
            createMatrixInput(rows, cols)
        }
    }

    private fun setupButtons() {
        binding.cramerRuleExecutionBtn.setOnClickListener {
            executeCramer()
        }

        binding.bruteForceBtn.setOnClickListener{
            viewModel.setMode(MatrixAlgorithmEnum.BRUTE_FORCE)
        }

        binding.divideNConquerBtn.setOnClickListener{
            viewModel.setMode(MatrixAlgorithmEnum.DIVIDE_AND_CONQUER)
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

        viewModel.cramerOutput.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                val output = "%.3f".format(result.d)
                binding.outputLayout.visibility = View.VISIBLE
                binding.determinantResult.text = output
                binding.determinantDescription.text = viewModel.determinantDescription.value.toString()

                populateSolutionTable(result.variableSolutions)
                populateDeterminantTable(result.variableDeterminants)
            } else {
                binding.outputLayout.visibility = View.GONE
            }
        }

        viewModel.currentMode.observe(viewLifecycleOwner) { mode ->
            updateSwitchButtons(mode)
        }
    }

    private fun executeCramer() {
        val matrix = getMatrixFromInput()
        if (matrix != null) {
            viewModel.calculateCramer(matrix)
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

    private fun populateDeterminantTable(determinantList: MutableList<Double>) {
        binding.variableDeterminantTable.removeAllViews()

        // Add Header
        val headerRow = TableRow(requireContext())

        val noHeader = createTableCell("No", true)
        val charHeader = createTableCell("Variable", true)
        val encodingHeader = createTableCell("Determinant", true)

        headerRow.addView(noHeader)
        headerRow.addView(charHeader)
        headerRow.addView(encodingHeader)

        binding.variableDeterminantTable.addView(headerRow)

        // Add Rows
        var counter = 1
        for (det in determinantList) {
            val row = TableRow(requireContext())
            val roundedDet = "%.3f".format(det)

            val noCell = createTableCell(counter.toString(), false)
            val charCell = createTableCell("X${counter}", false)
            val encodingCell = createTableCell(roundedDet, false)

            row.addView(noCell)
            row.addView(charCell)
            row.addView(encodingCell)

            binding.variableDeterminantTable.addView(row)

            counter++
        }
    }

    private fun populateSolutionTable(solutionList: MutableList<Double>) {
        binding.variableSolutionTable.removeAllViews()

        // Add Header
        val headerRow = TableRow(requireContext())

        val noHeader = createTableCell("No", true)
        val charHeader = createTableCell("Variable", true)
        val encodingHeader = createTableCell("Solution", true)

        headerRow.addView(noHeader)
        headerRow.addView(charHeader)
        headerRow.addView(encodingHeader)

        binding.variableSolutionTable.addView(headerRow)

        // Add Rows
        var counter = 1
        for (sol in solutionList) {
            val row = TableRow(requireContext())
            val roundedSol = "%.3f".format(sol)

            val noCell = createTableCell(counter.toString(), false)
            val charCell = createTableCell("X${counter}", false)
            val encodingCell = createTableCell(roundedSol, false)

            row.addView(noCell)
            row.addView(charCell)
            row.addView(encodingCell)

            binding.variableSolutionTable.addView(row)

            counter++
        }
    }

    private fun createTableCell(text: String, isHeader: Boolean): TextView {
        val textView = TextView(requireContext())
        textView.text = text
        textView.setPadding(16, 12, 16, 12)
        textView.setBackgroundResource(R.drawable.table_cell_border)

        if (isHeader) {
            textView.textSize = 18f
            textView.setTypeface(null, android.graphics.Typeface.BOLD)
            textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.darkBlue))
        } else {
            textView.textSize = 16f
        }

        return textView
    }

    private fun setUiEnabled(enabled: Boolean) {
        binding.bruteForceBtn.isEnabled = enabled
        binding.divideNConquerBtn.isEnabled = enabled
        binding.cramerRuleExecutionBtn.isEnabled = enabled
        binding.variableNumberSelector.isEnabled = enabled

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