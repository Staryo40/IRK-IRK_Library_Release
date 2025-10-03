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
import irk.staryo.irkl_repository.databinding.HuffmanDecodeFragmentBinding
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.HuffmanViewModel

class HuffmanDecodeFragment : Fragment() {
    private var _binding: HuffmanDecodeFragmentBinding? = null
    private val binding get() = _binding!!

    private val mainViewModel: HuffmanViewModel by viewModels({ requireParentFragment() })
    private val viewModel: HuffmanDecodeViewModel by viewModels()
    private var isLoading = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = HuffmanDecodeFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupButtons()
        observeViewModel()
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

        viewModel.decodeOutput.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                binding.resultLayout.visibility = View.VISIBLE
                binding.decodedResult.text = viewModel.decodeOutput.value
            } else {
                binding.resultLayout.visibility = View.GONE
            }
        }
    }

    private fun setUiEnabled(enabled: Boolean){
        binding.decodeTextInput.isEnabled = enabled
        binding.decodeButton.isEnabled = enabled
    }

    private fun setupButtons() {
        binding.decodeButton.setOnClickListener {
            val inputText = binding.decodeTextInput.text.toString()
            viewModel.decodeText(inputText, mainViewModel.huffmanOutput.value)
        }

        binding.copyDecodeBtn.setOnClickListener {
            copyToClipboard()
        }
    }

    private fun copyToClipboard() {
        val decodedText = binding.decodedResult.text.toString()
        if (decodedText.isNotEmpty()) {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Decoded Text", decodedText)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(requireContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}