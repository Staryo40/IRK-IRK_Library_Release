package irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TableRow
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.HuffmanFrequencyTableFragmentBinding
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.HuffmanViewModel

class HuffmanFrequencyTableFragment : Fragment() {
    private var _binding: HuffmanFrequencyTableFragmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HuffmanViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = HuffmanFrequencyTableFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.huffmanOutput.observe(viewLifecycleOwner) { result ->
            result?.let {
                populateFrequencyTable(it.frequencyMap)
            }
        }
    }

    private fun populateFrequencyTable(frequencyMap: MutableMap<String, Int>) {
        binding.frequencyTable.removeAllViews()

        // Add header
        addHeaderRow()

        var counter = 1
        for ((character, frequency) in frequencyMap) {
            addTableRow(counter.toString(), character, frequency.toString())
            counter++
        }
    }

    private fun addHeaderRow() {
        val headerRow = TableRow(requireContext())

        val noHeader = createTableCell("No", true)
        val charHeader = createTableCell("Character", true)
        val frequencyHeader = createTableCell("Frequency", true)

        headerRow.addView(noHeader)
        headerRow.addView(charHeader)
        headerRow.addView(frequencyHeader)

        binding.frequencyTable.addView(headerRow)
    }

    private fun addTableRow(no: String, character: String, frequency: String) {
        val row = TableRow(requireContext())

        val noCell = createTableCell(no, false)
        val charCell = createTableCell(character, false)
        val frequencyCell = createTableCell(frequency, false)

        row.addView(noCell)
        row.addView(charCell)
        row.addView(frequencyCell)

        binding.frequencyTable.addView(row)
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}