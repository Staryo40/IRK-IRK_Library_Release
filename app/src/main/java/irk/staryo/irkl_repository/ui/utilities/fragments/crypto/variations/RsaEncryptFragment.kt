package irk.staryo.irkl_repository.ui.utilities.fragments.crypto.variations

import android.content.ClipData
import android.content.Context
import android.os.Bundle
import android.content.ClipboardManager
import android.graphics.Typeface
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
import irk.staryo.irkl_repository.enums.RsaEncryptMethodEnum
import irk.staryo.irkl_repository.databinding.RsaAlgorithmLayoutBinding
import irk.staryo.irkl_repository.databinding.RsaEncryptLayoutBinding

class RsaEncryptFragment : Fragment(R.layout.rsa_encrypt_layout) {

    private var _binding: RsaEncryptLayoutBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RsaEncryptViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = RsaEncryptLayoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupMethodSwitch()
        setupExecuteButtons()
        setupCopyButtons()
        observeViewModel()
    }

    private fun setupMethodSwitch() {
        binding.primeBtn.setOnClickListener {
            viewModel.setMethod(RsaEncryptMethodEnum.PRIME)
            updateMethodUi()
        }
        binding.publicKeyBtn.setOnClickListener {
            viewModel.setMethod(RsaEncryptMethodEnum.PUBLIC_KEY)
            updateMethodUi()
        }
        updateMethodUi()
    }

    private fun updateMethodUi() {
        val method = viewModel.method.value ?: RsaEncryptMethodEnum.PRIME
        if (method == RsaEncryptMethodEnum.PRIME) {
            binding.primeBtn.apply {
                backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.darkBlue)
                setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
            }
            binding.publicKeyBtn.apply {
                backgroundTintList = ContextCompat.getColorStateList(requireContext(), android.R.color.white)
                setTextColor(ContextCompat.getColor(requireContext(), R.color.grayIcon))
            }
            binding.primeLayout.visibility = View.VISIBLE
            binding.publicKeyLayout.visibility = View.GONE
        } else {
            binding.primeBtn.apply {
                backgroundTintList = ContextCompat.getColorStateList(requireContext(), android.R.color.white)
                setTextColor(ContextCompat.getColor(requireContext(), R.color.grayIcon))
            }
            binding.publicKeyBtn.apply {
                backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.darkBlue)
                setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
            }
            binding.primeLayout.visibility = View.GONE
            binding.publicKeyLayout.visibility = View.VISIBLE
        }
    }

    private fun setupExecuteButtons() {
        binding.executePrimeBtn.setOnClickListener {
            viewModel.executePrime(
                binding.textInputPrime.text.toString(),
                binding.pInput.text.toString(),
                binding.qInput.text.toString()
            )
        }

        binding.executePublicBtn.setOnClickListener {
            viewModel.executePublicKey(
                binding.textInputPublic.text.toString(),
                binding.publicKeyInputE.text.toString(),
                binding.nPublicKeyInput.text.toString()
            )
        }
    }

    private fun setupCopyButtons() {
        binding.copyResultBtn.setOnClickListener {
            val text = binding.encryptResult.text.toString()
            if (text.isNotBlank()) copyToClipboard(text)
        }
        binding.copyPublicResultBtn.setOnClickListener {
            val text = binding.publicResultText.text.toString()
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

        viewModel.primeOutput.observe(viewLifecycleOwner) { output ->
            if (output != null) {
                val pStr = "= " + output.p.toString()
                val qStr = "= " + output.q.toString()
                val eStr = "= " + output.e.toString()
                val dStr = "= " + output.d.toString()
                binding.primeOutputLayout.visibility = View.VISIBLE
                binding.outputP.text = pStr
                binding.outputQ.text = qStr
                binding.outputM.text = "= (p - 1) * (q - 1)"
                binding.outputMFormula.text = output.mFormula
                binding.outputN.text = "= p * q"
                binding.outputNFormula.text = output.nFormula
                binding.outputPublicKeyE.text = eStr
                binding.outputPrivateKeyD.text = dStr
                binding.encryptFormulaText.text = output.encryptFormula
                binding.decryptFormulaText.text = output.decryptFormula
                binding.encryptResult.text = output.encryptedText

                val originalText = binding.textInputPrime.text.toString()
                showCharMappingPrime(originalText, output.encryptedText)
            } else {
                binding.primeOutputLayout.visibility = View.GONE
                binding.encryptResult.text = ""
            }
        }

        viewModel.publicOutput.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                binding.publicKeyOutput.visibility = View.VISIBLE
                binding.publicResultText.text = result

                val originalText = binding.textInputPublic.text.toString()
                showCharMappingPublic(originalText, result)
            } else {
                binding.publicKeyOutput.visibility = View.GONE
                binding.publicResultText.text = ""
            }
        }

        viewModel.method.observe(viewLifecycleOwner) {
            updateMethodUi()
        }
    }

    private fun setUiEnabled(enabled: Boolean) {
        binding.textInputPrime.isEnabled = enabled
        binding.pInput.isEnabled = enabled
        binding.qInput.isEnabled = enabled
        binding.executePrimeBtn.isEnabled = enabled

        binding.textInputPublic.isEnabled = enabled
        binding.publicKeyInputE.isEnabled = enabled
        binding.executePublicBtn.isEnabled = enabled

        binding.primeBtn.isEnabled = enabled
        binding.publicKeyBtn.isEnabled = enabled
    }

    private fun showCharMappingPrime(original: String, result: String) {
        val container = binding.charMappingPrimeContainer
        container.removeAllViews()

        if (original.isEmpty() || original.length != result.length) {
            binding.charMappingPrimecroll.visibility = View.GONE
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

        binding.charMappingPrimecroll.visibility = View.VISIBLE
    }

    private fun showCharMappingPublic(original: String, result: String) {
        val container = binding.charMappingPublicContainer
        container.removeAllViews()

        if (original.isEmpty() || original.length != result.length) {
            binding.charMappingPublicScroll.visibility = View.GONE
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

        binding.charMappingPublicScroll.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}