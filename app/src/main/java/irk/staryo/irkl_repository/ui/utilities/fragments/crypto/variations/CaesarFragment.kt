package irk.staryo.irkl_repository.ui.utilities.fragments.crypto.variations

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.CaesarCipherLayoutBinding

class CaesarFragment : Fragment() {

    private var _binding: CaesarCipherLayoutBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CaesarViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = CaesarCipherLayoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateSwitchColors(binding.alphabetShiftSwitch.isChecked)

        binding.alphabetShiftSwitch.setOnCheckedChangeListener { _, isChecked ->
            updateSwitchColors(isChecked)
        }

        binding.encryptBtn.setOnClickListener {
            viewModel.executeCipher(
                binding.textInput.text.toString(),
                binding.shiftInput.text.toString(),
                binding.alphabetShiftSwitch.isChecked,
                encrypt = true
            )
        }

        binding.decryptBtn.setOnClickListener {
            viewModel.executeCipher(
                binding.textInput.text.toString(),
                binding.shiftInput.text.toString(),
                binding.alphabetShiftSwitch.isChecked,
                encrypt = false
            )
        }

        binding.copyResultBtn.setOnClickListener {
            val result = binding.resultText.text.toString()
            if (result.isNotEmpty()) {
                val clipboard =
                    requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Caesar cipher result", result)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(requireContext(), "Result copied to clipboard", Toast.LENGTH_SHORT)
                    .show()
            }
        }

        observeViewModel()
    }

    private fun updateSwitchColors(isChecked: Boolean) {
        binding.alphabetShiftSwitch.trackTintList =
            if (isChecked)
                ContextCompat.getColorStateList(requireContext(), R.color.lighterBlue)
            else
                ContextCompat.getColorStateList(requireContext(), R.color.gray)

        binding.alphabetShiftSwitch.thumbTintList =
            if (isChecked)
                ContextCompat.getColorStateList(requireContext(), R.color.darkBlue)
            else
                ContextCompat.getColorStateList(requireContext(), R.color.grayIcon)
    }

    private fun observeViewModel() {
        viewModel.trueShift.observe(viewLifecycleOwner) {
            binding.trueShiftText.text = it.toString()
        }
        viewModel.encryptFormula.observe(viewLifecycleOwner) {
            binding.encryptFormulaText.text = it
        }
        viewModel.decryptFormula.observe(viewLifecycleOwner) {
            binding.decryptFormulaText.text = it
        }
        viewModel.resultText.observe(viewLifecycleOwner) {
            binding.resultText.text = it
            val visible = it.isNotEmpty()
            binding.outputTable.visibility = if (visible) View.VISIBLE else View.GONE
            binding.copyResultBtn.visibility = if (visible) View.VISIBLE else View.GONE
            binding.charMappingTitle.visibility = if (visible) View.VISIBLE else View.GONE

            val originalText = binding.textInput.text.toString()
            if (visible) {
                showCharMapping(originalText, it)
            } else {
                binding.charMappingScroll.visibility = View.GONE
            }
        }
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            setUiEnabled(!loading)
            binding.progressSpinner.visibility = if (loading) View.VISIBLE else View.GONE
        }
        viewModel.errorToast.observe(viewLifecycleOwner) { errorMsg ->
            errorMsg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    private fun setUiEnabled(enabled: Boolean) {
        binding.textInput.isEnabled = enabled
        binding.shiftInput.isEnabled = enabled
        binding.encryptBtn.isEnabled = enabled
        binding.decryptBtn.isEnabled = enabled
        binding.copyResultBtn.isEnabled = enabled
        binding.alphabetShiftSwitch.isEnabled = enabled
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun showCharMapping(original: String, result: String) {
        val container = binding.charMappingContainer
        container.removeAllViews()

        if (original.isEmpty() || original.length != result.length) {
            binding.charMappingScroll.visibility = View.GONE
            return
        }

        for (i in original.indices) {
            val origChar = original[i]
            val resChar = result[i]
            val origAscii = origChar.code
            val resAscii = resChar.code

            val columnLayout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 16, 16, 16)
                background = ContextCompat.getDrawable(requireContext(), R.drawable.box_background)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(8, 0, 8, 0)
                }
                gravity = Gravity.CENTER_HORIZONTAL
            }

            val originalCharText = TextView(requireContext()).apply {
                text = origChar.toString()
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
            }

            val originalAsciiText = TextView(requireContext()).apply {
                text = origAscii.toString()
                textSize = 14f
                gravity = Gravity.CENTER
            }

            val arrowText = TextView(requireContext()).apply {
                text = "↓"
                textSize = 16f
                gravity = Gravity.CENTER
            }

            val resultAsciiText = TextView(requireContext()).apply {
                text = resAscii.toString()
                textSize = 14f
                gravity = Gravity.CENTER
            }

            val resultCharText = TextView(requireContext()).apply {
                text = resChar.toString()
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
            }

            columnLayout.addView(originalCharText)
            columnLayout.addView(originalAsciiText)
            columnLayout.addView(arrowText)
            columnLayout.addView(resultAsciiText)
            columnLayout.addView(resultCharText)

            container.addView(columnLayout)
        }

        binding.charMappingScroll.visibility = View.VISIBLE
    }
}
