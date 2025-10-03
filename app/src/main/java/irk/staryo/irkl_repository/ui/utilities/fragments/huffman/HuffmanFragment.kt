package irk.staryo.irkl_repository.ui.utilities.fragments.huffman

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.HuffmanFragmentBinding
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results.HuffmanCodeTableFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results.HuffmanDecodeFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results.HuffmanEncodeFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results.HuffmanFrequencyTableFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results.HuffmanMainResultFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results.HuffmanTreeConstructionFragment

class HuffmanFragment : Fragment(R.layout.huffman_fragment){
    private var _binding: HuffmanFragmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HuffmanViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = HuffmanFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupExecuteButton()
        setResultOption()
        observeViewModel()
    }

    private fun setupExecuteButton() {
        binding.huffmanEncodeButton.setOnClickListener {
            viewModel.executeHuffmanEncoding(
                binding.textInput.text.toString()
            )
        }
    }

    private fun setResultOption() {
        viewModel.resultOptions.observe(viewLifecycleOwner) { items ->
            val adapter = ArrayAdapter(requireContext(), R.layout.dropdown_menu_popup_item, items)
            binding.huffmanResultSelector.setAdapter(adapter)

            binding.huffmanResultSelector.setText(items[0], false)
            showFragmentForIndex(0)

            binding.huffmanResultSelector.setOnItemClickListener { _, _, position, _ ->
                showFragmentForIndex(position)
            }
        }
    }

    private fun showFragmentForIndex(index: Int) {
        when (index) {
            0 -> showFragment(HuffmanMainResultFragment())
            1 -> showFragment(HuffmanCodeTableFragment())
            2 -> showFragment(HuffmanFrequencyTableFragment())
            3 -> showFragment(HuffmanTreeConstructionFragment())
            4 -> showFragment(HuffmanEncodeFragment())
            5 -> showFragment(HuffmanDecodeFragment())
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

        viewModel.huffmanOutput.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                binding.outputLayout.visibility = View.VISIBLE
                // Show Main Result at default
            } else {
                binding.outputLayout.visibility = View.GONE
            }
        }
    }

    private fun setUiEnabled(enabled: Boolean) {
        binding.textInput.isEnabled = enabled
        binding.huffmanEncodeButton.isEnabled = enabled
    }

    private fun showFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(binding.huffmanResultContainer.id, fragment)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}