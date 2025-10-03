package irk.staryo.irkl_repository.ui.utilities.fragments.matrix.pages

import android.os.Bundle
import android.view.Gravity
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
import irk.staryo.irkl_repository.databinding.MatrixGaussJordanFragmentBinding
import irk.staryo.irkl_repository.models.matrix.GaussResult
import irk.staryo.irkl_repository.models.matrix.GaussStep
import irk.staryo.irkl_repository.models.matrix.Matrix

class MatrixGaussJordanFragment : Fragment() {
    private var _binding: MatrixGaussJordanFragmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MatrixGaussJordanViewModel by viewModels()

    private var currentMatrixInputs = arrayOf<Array<EditText>>()
    private var currentStep = 0
    private var stepsList = listOf<GaussStep>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = MatrixGaussJordanFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        observeViewModel()
        createMatrixInput(4, 5)
    }

    private fun setupUI() {
        setupDropdowns()
        setupButtons()
    }

    private fun setupDropdowns() {
        // Row dropdown (2-6)
        val rowItems = (2..6).map { it.toString() }.toTypedArray()
        val rowAdapter = ArrayAdapter(requireContext(), R.layout.dropdown_menu_popup_item, rowItems)
        binding.matrixRowSelector.setAdapter(rowAdapter)
        binding.matrixRowSelector.setText("4", false)

        val colItems = (3..7).map { it.toString() }.toTypedArray()
        val colAdapter = ArrayAdapter(requireContext(), R.layout.dropdown_menu_popup_item, colItems)
        binding.matrixColumnSelector.setAdapter(colAdapter)
        binding.matrixColumnSelector.setText("5", false)

        binding.matrixRowSelector.setOnItemClickListener { _, _, position, _ ->
            val rows = position + 2
            val cols = binding.matrixColumnSelector.text.toString().toIntOrNull() ?: 5
            createMatrixInput(rows, cols)
        }

        binding.matrixColumnSelector.setOnItemClickListener { _, _, position, _ ->
            val cols = position + 3
            val rows = binding.matrixRowSelector.text.toString().toIntOrNull() ?: 4
            createMatrixInput(rows, cols)
        }
    }

    private fun setupButtons() {
        binding.gaussJordanExecutButton.setOnClickListener {
            executeGaussJordan()
        }

        binding.backStepButton.setOnClickListener {
            if (currentStep > 0) {
                currentStep--
                updateStepDisplay()
            }
        }

        binding.nextStepButton.setOnClickListener {
            if (currentStep < stepsList.size - 1) {
                currentStep++
                updateStepDisplay()
            }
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

        viewModel.gaussJordanOutput.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                binding.outputLayout.visibility = View.VISIBLE
                stepsList = result.gaussSteps
                currentStep = stepsList.size - 1 // Start with final result

                displayResultMatrix(stepsList.lastOrNull()?.matrix)
                displaySolution(result.gaussSolution)
                updateStepDisplay()
            } else {
                binding.outputLayout.visibility = View.GONE
            }
        }
    }

    private fun executeGaussJordan() {
        val matrix = getMatrixFromInput()
        if (matrix != null) {
            viewModel.calculateGaussJordan(matrix)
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
                    gravity = Gravity.CENTER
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

    private fun displayResultMatrix(matrix: Matrix?) {
        binding.resultMatrixContainer.removeAllViews()

        matrix?.let {
            val matrixView = createMatrixDisplay(it)
            binding.resultMatrixContainer.addView(matrixView)
        }
    }

    private fun displaySolution(solutions: List<GaussResult>) {
        binding.solutionContainer.removeAllViews()

        if (solutions.isEmpty()) {
            val noSolutionText = TextView(requireContext()).apply {
                text = "No solution found"
                textSize = 18f
                setTextColor(ContextCompat.getColor(requireContext(), R.color.darkBlue))
            }
            binding.solutionContainer.addView(noSolutionText)
            return
        }

        solutions.forEachIndexed { index, result ->
            val equationText = buildEquationString(result)
            val textView = TextView(requireContext()).apply {
                text = equationText
                textSize = 18f
                setPadding(0, 4, 0, 4)
            }
            binding.solutionContainer.addView(textView)
        }
    }

    private fun buildEquationString(result: GaussResult): String {
        val leftSide = result.leftSide.joinToString(" + ") { term ->
            if (term.index == -1) {
                "%.3f".format(term.value)
            } else {
                when {
                    term.value == 1.0 -> "X${term.index}"
                    term.value == -1.0 -> "-X${term.index}"
                    else -> "${"%.3f".format(term.value)}X${term.index}"
                }
            }
        }

        val rightSide = result.rightSide.joinToString(" + ") { term ->
            if (term.index == -1) {
                "%.3f".format(term.value)
            } else {
                when {
                    term.value == 1.0 -> "X${term.index}"
                    term.value == -1.0 -> "-X${term.index}"
                    else -> "${"%.3f".format(term.value)}X${term.index}"
                }
            }
        }

        return "$leftSide = $rightSide"
    }

    private fun updateStepDisplay() {
        if (stepsList.isEmpty()) return

        binding.stepText.text = "Step ${currentStep + 1} of ${stepsList.size}"
        binding.backStepButton.isEnabled = currentStep > 0
        binding.nextStepButton.isEnabled = currentStep < stepsList.size - 1

        binding.processMatrixContainer.removeAllViews()

        val currentStepData = stepsList[currentStep]
        val matrixView = createMatrixDisplay(currentStepData.matrix)
        binding.processMatrixContainer.addView(matrixView)

        val messageView = TextView(requireContext()).apply {
            text = currentStepData.message
            textSize = 20f
            isSingleLine = false
            setLineSpacing(0f, 1.1f)
            setPadding(0, 8, 0, 8)
            setTextColor(ContextCompat.getColor(requireContext(), R.color.darkBlue))
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }
        binding.processMatrixContainer.addView(messageView)
    }

    private fun createMatrixDisplay(matrix: Matrix): View {
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(8, 8, 8, 8)
        }

        val tableLayout = TableLayout(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            isStretchAllColumns = true
        }

        for (i in 0 until matrix.row) {
            val tableRow = TableRow(requireContext())

            for (j in 0 until matrix.col) {
                val textView = TextView(requireContext()).apply {
                    text = String.format("%.2f", matrix.data[i][j])
                    textSize = 18f
                    setPadding(12, 8, 12, 8)
                    setBackgroundResource(R.drawable.table_cell_border)
                    gravity = android.view.Gravity.CENTER
                    minWidth = 60
                }
                tableRow.addView(textView)
            }

            tableLayout.addView(tableRow)
        }

        container.addView(tableLayout)
        return container
    }

    private fun setUiEnabled(enabled: Boolean) {
        binding.gaussJordanExecutButton.isEnabled = enabled
        binding.matrixRowSelector.isEnabled = enabled
        binding.matrixColumnSelector.isEnabled = enabled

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