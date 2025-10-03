package irk.staryo.irkl_repository.ui.utilities.fragments.crypto.variations

import android.app.ProgressDialog.show
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.RsaDecryptLayoutBinding
import irk.staryo.irkl_repository.databinding.RsaEncryptLayoutBinding

class RsaDecryptFragment : Fragment(R.layout.rsa_decrypt_layout) {
    private var _binding: RsaDecryptLayoutBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RsaDecryptViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = RsaDecryptLayoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupExecuteButton()
        setupCopyButton()
        observeViewModel()
    }

    private fun setupExecuteButton() {
        binding.executeBtn.setOnClickListener {
            viewModel.executeDecrypt(
                binding.textInput.text.toString(),
                binding.privateDInput.text.toString(),
                binding.nInput.text.toString()
            )
        }
    }

    private fun setupCopyButton() {
        binding.copyResultBtn.setOnClickListener {
            val text = binding.decryptResult.text.toString()
            if (text.isNotBlank()) copyToClipboard(text)
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("RSA Encryption Result", text))
        Toast.makeText(requireContext(), "Result copied to clipboard", Toast.LENGTH_SHORT).show()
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

        viewModel.decryptOutput.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                binding.outputLayout.visibility = View.VISIBLE
                binding.decryptResult.text = result

                val originalText = binding.textInput.text.toString()
                showCharMapping(originalText, result)
            } else {
                binding.outputLayout.visibility = View.GONE
                binding.decryptResult.text = ""
            }
        }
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

    private fun setUiEnabled(enabled: Boolean) {
        binding.textInput.isEnabled = enabled
        binding.privateDInput.isEnabled = enabled
        binding.nInput.isEnabled = enabled
        binding.executeBtn.isEnabled = enabled
    }
}