package irk.staryo.irkl_repository.ui.utilities.fragments.crypto

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.CryptographyFragmentBinding
import irk.staryo.irkl_repository.ui.utilities.fragments.crypto.variations.CaesarFragment
import irk.staryo.irkl_repository.ui.utilities.fragments.crypto.variations.RsaFragment

class CryptoFragment : Fragment(R.layout.cryptography_fragment) {

    private var _binding: CryptographyFragmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CryptoViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = CryptographyFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setCipherOption()
    }

    private fun setCipherOption() {
        viewModel.cipherOptions.observe(viewLifecycleOwner) { items ->
            val adapter = ArrayAdapter(requireContext(), R.layout.dropdown_menu_popup_item, items)
            binding.cipherSelector.setAdapter(adapter)

            binding.cipherSelector.setText(items[0], false)
            showCipherForIndex(0)

            binding.cipherSelector.setOnItemClickListener { _, _, position, _ ->
                showCipherForIndex(position)
            }
        }
    }

    private fun showCipherForIndex(index: Int) {
        when (index) {
            0 -> showFragment(CaesarFragment())
            1 -> showFragment(RsaFragment())
        }
    }


    private fun showFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(binding.cipherContentContainer.id, fragment)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
