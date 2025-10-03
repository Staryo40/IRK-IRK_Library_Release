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
import androidx.lifecycle.lifecycleScope
import irk.staryo.irkl_repository.databinding.HuffmanEncodeFragmentBinding
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.HuffmanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HuffmanEncodeFragment : Fragment() {
    private var _binding: HuffmanEncodeFragmentBinding? = null
    private val binding get() = _binding!!

    private val mainViewModel: HuffmanViewModel by viewModels({ requireParentFragment() })
    private val viewModel: HuffmanEncodeViewModel by viewModels()
    private var isLoading = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = HuffmanEncodeFragmentBinding.inflate(inflater, container, false)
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

        viewModel.encodeOutput.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                binding.resultLayout.visibility = View.VISIBLE
                binding.encodedResult.text = viewModel.encodeOutput.value
            } else {
                binding.resultLayout.visibility = View.GONE
            }
        }
    }

    private fun setUiEnabled(enabled: Boolean){
        binding.encodeTextInput.isEnabled = enabled
        binding.encodeButton.isEnabled = enabled
    }

    private fun setupButtons() {
        binding.encodeButton.setOnClickListener {
            val inputText = binding.encodeTextInput.text.toString()
            viewModel.encodeText(inputText, mainViewModel.huffmanOutput.value?.huffmanSolver)
        }

        binding.copyEncodeBtn.setOnClickListener {
            copyToClipboard()
        }
    }

    private fun copyToClipboard() {
        val encodedText = binding.encodedResult.text.toString()
        if (encodedText.isNotEmpty()) {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Encoded Text", encodedText)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(requireContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}