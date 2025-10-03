package irk.staryo.irkl_repository.ui.utilities.fragments.huffman.results

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Space
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.marginBottom
import androidx.core.view.marginEnd
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import irk.staryo.irkl_repository.R
import irk.staryo.irkl_repository.databinding.HuffmanTreeConstructionFragmentBinding
import irk.staryo.irkl_repository.models.Prioqueue
import irk.staryo.irkl_repository.models.huffman.HuffmanNode
import irk.staryo.irkl_repository.ui.utilities.fragments.huffman.HuffmanViewModel

class HuffmanTreeConstructionFragment : Fragment() {
    private var _binding: HuffmanTreeConstructionFragmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HuffmanViewModel by viewModels({ requireParentFragment() })
    private var currentStep = 0
    private var processList = listOf<Prioqueue<HuffmanNode>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = HuffmanTreeConstructionFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpButtons()
        observeViewModel()
    }

    private fun setUpButtons() {
        binding.nextButton.setOnClickListener {
            if (currentStep < processList.size - 1) {
                currentStep++
                updateDisplay()
            }
        }

        binding.backButton.setOnClickListener {
            if (currentStep > 0) {
                currentStep--
                updateDisplay()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.huffmanOutput.observe(viewLifecycleOwner) { result ->
            result?.let {
                processList = it.huffmanProcess.process
                currentStep = 0
                updateDisplay()
            }
        }
    }

    private fun updateDisplay() {
        if (processList.isEmpty()) return

        val currentQueue = processList[currentStep]
        binding.stepText.text = "Step ${currentStep + 1} of ${processList.size}"

        binding.backButton.isEnabled = currentStep > 0
        binding.nextButton.isEnabled = currentStep < processList.size - 1

        binding.queueContainer.removeAllViews()
        displayQueue(currentQueue)
    }

    private fun displayQueue(queue: Prioqueue<HuffmanNode>) {
        val queueSize = queue.size()

        if (queueSize == 0) return

        val horizontalLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        for (i in 0 until queueSize) {
            val node = queue.get(i)
            val nodeView = createNodeView(node)
            horizontalLayout.addView(nodeView)

            if (i < queueSize - 1) {
                val separator = View(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(8, LinearLayout.LayoutParams.MATCH_PARENT).apply {
                        setMargins(8, 0, 8, 0)
                    }
                    setBackgroundColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray))
                }
                horizontalLayout.addView(separator)
            }
        }

        binding.queueContainer.addView(horizontalLayout)
    }

    private fun createNodeView(node: HuffmanNode): View {
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(8, 8, 8, 8)
        }

        val nodeLayout = createSingleNodeLayout(node)
        container.addView(nodeLayout)

        if (node.left != null || node.right != null) {
            val spacer = Space(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(1, 30)
            }
            container.addView(spacer)

            val childrenContainer = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            node.left?.let { leftChild ->
                val leftView = createTreeNodeView(leftChild)
                childrenContainer.addView(leftView)
            }

            if (node.left != null && node.right != null) {
                val spacer = View(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(16, 1)
                }
                childrenContainer.addView(spacer)
            }

            node.right?.let { rightChild ->
                val rightView = createTreeNodeView(rightChild)
                childrenContainer.addView(rightView)
            }

            container.addView(childrenContainer)
        }

        return container
    }

    private fun createTreeNodeView(node: HuffmanNode): View {
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val nodeLayout = createSingleNodeLayout(node)
        container.addView(nodeLayout)

        if (node.left != null || node.right != null) {
            val spacer = Space(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(1, 30)
            }
            container.addView(spacer)

            val childrenContainer = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            node.left?.let { leftChild ->
                childrenContainer.addView(createTreeNodeView(leftChild))
            }

            if (node.left != null && node.right != null) {
                val spacer = View(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(8, 1)
                }
                childrenContainer.addView(spacer)
            }

            node.right?.let { rightChild ->
                childrenContainer.addView(createTreeNodeView(rightChild))
            }

            container.addView(childrenContainer)
        }

        return container
    }

    private fun createSingleNodeLayout(node: HuffmanNode): LinearLayout {
        val nodeContainer = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(8, 4, 8, 4)
        }

        val nodeLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setBackgroundResource(R.drawable.table_cell_border)
            setPadding(8, 4, 8, 4)
        }

        val textView = TextView(requireContext()).apply {
            text = node.text
            textSize = 20f
            setPadding(8, 4, 8, 4)
            minWidth = 40
        }

        val valueView = TextView(requireContext()).apply {
            text = node.value.toString()
            textSize = 20f
            setPadding(8, 4, 8, 4)
            setTextColor(ContextCompat.getColor(requireContext(), R.color.darkBlue))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val separator = View(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(4, LinearLayout.LayoutParams.MATCH_PARENT).apply {
                setMargins(8, 0, 8, 0)
            }
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.grayIcon))
        }

        nodeLayout.addView(textView)
        nodeLayout.addView(separator)
        nodeLayout.addView(valueView)

        nodeContainer.addView(nodeLayout)

        return nodeContainer
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}