package irk.staryo.irkl_repository.ui.about

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.widget.TableRow
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import irk.staryo.irkl_repository.R
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.databinding.FragmentAboutBinding
import androidx.core.net.toUri

class AboutFragment : Fragment(R.layout.fragment_about){
    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AboutViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAboutBinding.bind(view)

        val descriptionText = resources.openRawResource(R.raw.app_description)
            .bufferedReader()
            .use { it.readText() }

        val assistantContentText = resources.openRawResource(R.raw.assistant_content)
            .bufferedReader()
            .use { it.readText() }

        binding.mainDescription.text = descriptionText
        binding.assistantContent.text = assistantContentText

        viewModel.featureList.observe(viewLifecycleOwner) { features ->
            val tableLayout = binding.featureList
            tableLayout.removeAllViews()
            features.forEach { feature ->
                val row = TableRow(requireContext())

                val bulletView = TextView(requireContext()).apply {
                    text = "●  "
                    textSize = 14f
                }
                val bulletParams = TableRow.LayoutParams(
                    TableRow.LayoutParams.WRAP_CONTENT,
                    TableRow.LayoutParams.WRAP_CONTENT
                )
                bulletView.layoutParams = bulletParams

                val featureTextView = TextView(requireContext()).apply {
                    text = feature
                    textSize = 16f
                }
                val textParams = TableRow.LayoutParams(
                    0,
                    TableRow.LayoutParams.WRAP_CONTENT,
                    1f
                )
                featureTextView.layoutParams = textParams

                row.addView(bulletView)
                row.addView(featureTextView)

                tableLayout.addView(row)
            }
        }

        val contacts = listOf(
            Triple("Email:", "arrrryow@gmail.com", "mailto:arrrryow@gmail.com"),
            Triple("GitHub:", "Staryo40", "https://github.com/Staryo40"),
            Triple("LinkedIn:  ", "Link", "www.linkedin.com/in/aryo-wisanggeni-5500b8283")
        )

        val tableLayout = binding.contactLinks
        tableLayout.removeAllViews()

        contacts.forEach { (label, value, link) ->
            val row = TableRow(requireContext())

            val labelView = TextView(requireContext()).apply {
                text = label
                textSize = 16f
                setTextColor(ContextCompat.getColor(context, R.color.black))
            }

            val linkView = TextView(requireContext()).apply {
                text = value
                textSize = 16f
                setTextColor(ContextCompat.getColor(context, R.color.darkBlue))
                paint.isUnderlineText = true
                setOnClickListener {
                    val intent = Intent(Intent.ACTION_VIEW, link.toUri())
                    context.startActivity(intent)
                }
            }

            row.addView(labelView)
            row.addView(linkView)

            tableLayout.addView(row)
        }


        val fullText = "Staryo40@2025. All rights reserved"
        val spannable = SpannableString(fullText)

        val targetText = "Staryo40@2025"
        val startIndex = fullText.indexOf(targetText)
        val endIndex = startIndex + targetText.length

        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.darkBlue)),
            startIndex,
            endIndex,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannable.setSpan(
            StyleSpan(Typeface.BOLD),
            startIndex,
            endIndex,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.copyRightLine.text = spannable
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}