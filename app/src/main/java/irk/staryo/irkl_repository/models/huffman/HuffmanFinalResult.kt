package irk.staryo.irkl_repository.models.huffman

import irk.staryo.irkl_repository.cs.huffman.HuffmanProcess
import irk.staryo.irkl_repository.cs.huffman.HuffmanSolver
import irk.staryo.irkl_repository.models.Prioqueue

data class HuffmanFinalResult(
    val encodedText : String,
    val compression : HuffmanCompressionNumbers,
    val finalTree : HuffmanNode,
    val frequencyMap : MutableMap<String, Int>,
    val codeMap : MutableMap<String, String>,
    val huffmanProcess : HuffmanProcess,
    val huffmanSolver: HuffmanSolver
)