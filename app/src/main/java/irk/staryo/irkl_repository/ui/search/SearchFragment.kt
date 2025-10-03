package irk.staryo.irkl_repository.ui.search

import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.*
import android.graphics.Typeface
import android.text.Spanned
import android.view.LayoutInflater
import android.view.View
import android.widget.TableRow
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.text.HtmlCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.FragmentSearchBinding
import irk.staryo.irkl_repository.models.mata_kuliah.MataKuliahSearchItem
import irk.staryo.irkl_repository.utils.MataKuliahHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchFragment : Fragment(R.layout.fragment_search) {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private var searchJob: Job? = null
    private val pageSize = 20
    private var currentResults: List<MataKuliahSearchItem> = emptyList()
    private var currentPage = 1

    private val viewModel: SearchViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSearchBinding.bind(view)

        // REFERENCE
        val title = getString(R.string.reference_link_title)
        val url = getString(R.string.reference_link)

        val htmlText = HtmlCompat.fromHtml("<a href=\"$url\">$title</a>", HtmlCompat.FROM_HTML_MODE_LEGACY)
        val spannable = SpannableString(htmlText)

        htmlText.getSpans(0, htmlText.length, URLSpan::class.java).forEach { span ->
            val start = htmlText.getSpanStart(span)
            val end = htmlText.getSpanEnd(span)
            spannable.removeSpan(span)

            val customSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    widget.context.startActivity(Intent(Intent.ACTION_VIEW, span.url.toUri()))
                }
                override fun updateDrawState(ds: TextPaint) {
                    ds.isUnderlineText = false
                    ds.color = ContextCompat.getColor(requireContext(), R.color.darkBlue)
                }
            }

            spannable.setSpan(customSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        binding.referenceLink.text = spannable
        binding.referenceLink.movementMethod = LinkMovementMethod.getInstance()

        // SEARCH
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.CREATED) {
                val data = MataKuliahHandler.loadFromRawResource(requireContext())
                viewModel.setAllData(data)
            }
        }

        binding.newestSwitch.isChecked = true
        binding.newestSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.newestSwitch.trackTintList = ContextCompat.getColorStateList(requireContext(), R.color.lighterBlue)
                binding.newestSwitch.thumbTintList = ContextCompat.getColorStateList(requireContext(), R.color.darkBlue)
            } else {
                binding.newestSwitch.trackTintList = ContextCompat.getColorStateList(requireContext(), R.color.gray)
                binding.newestSwitch.thumbTintList = ContextCompat.getColorStateList(requireContext(), R.color.grayIcon)
            }

            viewModel.setNewestOnly(isChecked)
            triggerSearch(binding.searchInput.text.toString())
        }

        binding.searchInput.addTextChangedListener { editable ->
            val searchTerm = editable.toString()

            searchJob?.cancel()
            searchJob = viewLifecycleOwner.lifecycleScope.launch {
                delay(500) // debounce delay
                triggerSearch(searchTerm)
            }
        }

        // Observe and update UI
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.searchResults.collect { results ->
                    currentResults = results
                    currentPage = 1
                    showPage(currentPage)
                }
            }
        }

        binding.scrollView.setOnScrollChangeListener { v: View, _, scrollY, _, oldScrollY ->
            if (v.canScrollVertically(1).not() && scrollY > oldScrollY) {
                loadNextPage()
            }
        }
    }

    private fun triggerSearch(term: String) {
        viewModel.filterAndUpdate(term)
    }

    private fun showPage(page: Int) {
        val fromIndex = 0
        val toIndex = minOf(page * pageSize, currentResults.size)
        updateSearchResults(currentResults.subList(fromIndex, toIndex))
    }

    private fun loadNextPage() {
        if ((currentPage * pageSize) < currentResults.size) {
            currentPage++
            showPage(currentPage)
        }
    }

    private fun updateSearchResults(results: List<MataKuliahSearchItem>) {
        binding.searchContentArea.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())

        for (item in results) {
            val card = inflater.inflate(R.layout.mata_kuliah_search_card, binding.searchContentArea, false)

            val tvMatkul = card.findViewById<TextView>(R.id.tvMataKuliah)
            val tvYear = card.findViewById<TextView>(R.id.tvYear)
            val tvSlide = card.findViewById<TextView>(R.id.tvSlide)

            tvMatkul.text = item.mataKuliahTitle
            tvYear.text = item.yearTitle
            tvSlide.text = item.slideTitle

            card.setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, item.slideLink.toUri()))
            }

            binding.searchContentArea.addView(card)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}