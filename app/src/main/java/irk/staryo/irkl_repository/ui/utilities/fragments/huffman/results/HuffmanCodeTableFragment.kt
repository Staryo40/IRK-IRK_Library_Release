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
import irk.staryo.irkl_repository.databinding.HuffmanCodeTableFragmentBinding
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.HuffmanViewModel

class HuffmanCodeTableFragment : Fragment() {
    private var _binding: HuffmanCodeTableFragmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HuffmanViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = HuffmanCodeTableFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.huffmanOutput.observe(viewLifecycleOwner) { result ->
            result?.let {
                populateCodeTable(it.codeMap)
            }
        }
    }

    private fun populateCodeTable(codeMap: MutableMap<String, String>) {
        binding.codeTable.removeAllViews()

        addHeaderRow()

        var counter = 1
        for ((character, encoding) in codeMap) {
            addTableRow(counter.toString(), character, encoding)
            counter++
        }
    }

    private fun addHeaderRow() {
        val headerRow = TableRow(requireContext())

        val noHeader = createTableCell("No", true)
        val charHeader = createTableCell("Character", true)
        val encodingHeader = createTableCell("Encoding", true)

        headerRow.addView(noHeader)
        headerRow.addView(charHeader)
        headerRow.addView(encodingHeader)

        binding.codeTable.addView(headerRow)
    }

    private fun addTableRow(no: String, character: String, encoding: String) {
        val row = TableRow(requireContext())

        val noCell = createTableCell(no, false)
        val charCell = createTableCell(character, false)
        val encodingCell = createTableCell(encoding, false)

        row.addView(noCell)
        row.addView(charCell)
        row.addView(encodingCell)

        binding.codeTable.addView(row)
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