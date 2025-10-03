package irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.databinding.HuffmanMainResultFragmentBinding
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.HuffmanViewModel

class HuffmanMainResultFragment : Fragment() {
    private var _binding: HuffmanMainResultFragmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HuffmanViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = HuffmanMainResultFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeViewModel()
        setupCopyButton()
    }

    private fun observeViewModel() {
        viewModel.huffmanOutput.observe(viewLifecycleOwner) { result ->
            result?.let {
                val originalSize = "${it.compression.originalSize} bits"
                val compresionSize = "${it.compression.compressionSize} bits"
                val rawRate = (1 - it.compression.compressionRate) * 100
                val rate = "%.2f%%".format(rawRate)
                binding.originalSizeText.text = originalSize
                binding.compressionSizeText.text = compresionSize
                binding.compressionRateText.text = rate
                binding.encodedTextField.text = it.encodedText
            }
        }
    }

    private fun setupCopyButton() {
        binding.copyResultBtn.setOnClickListener {
            val result = viewModel.huffmanOutput.value
            result?.let {
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Huffman Encoded Text", it.encodedText)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(requireContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}