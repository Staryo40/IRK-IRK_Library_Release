package irk.staryo.irkl_repository.ui.utilities.fragments.crypto.variations

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.RsaAlgorithmLayoutBinding
import irk.staryo.irkl_repository.enums.RsaFragmentEnum

class RsaFragment : Fragment(R.layout.rsa_algorithm_layout) {

    private var _binding: RsaAlgorithmLayoutBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RsaViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = RsaAlgorithmLayoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.encryptBtn.setOnClickListener {
            viewModel.setMode(RsaFragmentEnum.ENCRYPT)
        }

        binding.decryptBtn.setOnClickListener {
            viewModel.setMode(RsaFragmentEnum.DECRYPT)
        }

        observeViewModel()

        if (savedInstanceState == null) {
            viewModel.setMode(RsaFragmentEnum.ENCRYPT)
        }
    }

    private fun observeViewModel() {
        viewModel.currentMode.observe(viewLifecycleOwner) { mode ->
            updateButtons(mode)
            showFragmentForMode(mode)
        }
    }

    private fun updateButtons(mode: RsaFragmentEnum) {
        when (mode) {
            RsaFragmentEnum.ENCRYPT -> {
                binding.encryptBtn.apply {
                    setBackgroundColor(resources.getColor(R.color.darkBlue, null))
                    setTextColor(Color.WHITE)
                }
                binding.decryptBtn.apply {
                    setBackgroundColor(Color.WHITE)
                    setTextColor(resources.getColor(R.color.grayIcon, null))
                }
            }
            RsaFragmentEnum.DECRYPT -> {
                binding.decryptBtn.apply {
                    setBackgroundColor(resources.getColor(R.color.darkBlue, null))
                    setTextColor(Color.WHITE)
                }
                binding.encryptBtn.apply {
                    setBackgroundColor(Color.WHITE)
                    setTextColor(resources.getColor(R.color.grayIcon, null))
                }
            }
        }
    }

    private fun showFragmentForMode(mode: RsaFragmentEnum) {
        val fragment = when (mode) {
            RsaFragmentEnum.ENCRYPT -> RsaEncryptFragment()
            RsaFragmentEnum .DECRYPT -> RsaDecryptFragment()
        }
        childFragmentManager.beginTransaction()
            .replace(R.id.rsaFragmentContainer, fragment)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
