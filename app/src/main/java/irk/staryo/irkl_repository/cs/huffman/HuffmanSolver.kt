package irk.staryo.irkl_repository.cs.huffman

import irk.staryo.irkl_repository.models.Prioqueue
import irk.staryo.irkl_repository.models.huffman.HuffmanNode

class HuffmanSolver(val text : String){
    fun getBeginningQueue() : Prioqueue<HuffmanNode> {
        val freqMap = getFreqMap()

        val queue = Prioqueue<HuffmanNode>()
        for ((charStr, freq) in freqMap) {
            val node = HuffmanNode(text = charStr, value = freq)
            queue.add(node, freq)
        }
        return queue
    }

    fun getFreqMap() : MutableMap<String, Int> {
        val freqMap = mutableMapOf<String, Int>()
        for (c in text) {
            val curCar = if (c == ' ') "\" \"" else c.toString()
            freqMap[curCar] = freqMap.getOrDefault(curCar, 0) + 1
        }
        return freqMap
    }

    fun getFinalTree() : HuffmanNode? {
        val beginQueue = getBeginningQueue()

        while (beginQueue.size() > 1){
            val node1 = beginQueue.poll()
            val node2 = beginQueue.poll()

            if (node1 == null || node2 == null) continue

            val combined = HuffmanNode.combineNode(node1, node2)
            beginQueue.add(combined, combined.value)
        }

        return beginQueue.peek()
    }

    fun getCodeTable() : MutableMap<String, String> {
        val freqMap = getFreqMap()
        val finalTree = getFinalTree() ?: return mutableMapOf()

        val result : MutableMap<String, String> = mutableMapOf()

        for ((charStr, freq) in freqMap) {
            val code = getCodeFromTree(finalTree, charStr)
            result[charStr] = code
        }

        return result
    }

    fun numberOfBitFromCompression() : Int {
        val codeMap = getCodeTable()
        var bits = 0

        for (c in text){
            val curCar = if (c == ' ') "\" \"" else c.toString()
            val code = codeMap[curCar]

            bits += code?.length ?: 0
        }

        return bits
    }

    fun numberOfBitFromOriginal() : Int {
        return text.length * 8
    }

    fun compressionRate() : Double {
        val compressedBits = numberOfBitFromCompression()
        val originalSize = numberOfBitFromOriginal()

        return compressedBits.toDouble() / originalSize.toDouble()
    }

    fun getCodeFromTree(tree : HuffmanNode, searched : String, currentCode : String ="") : String {
        if (tree.right == null && tree.left == null){
            if (tree.text.equals(searched)){
                return currentCode
            } else {
                return ""
            }
        }

        if (tree.left != null) {
            val leftResult = getCodeFromTree(tree.left, searched, currentCode + "0")
            if (leftResult.isNotEmpty()) return leftResult
        }

        if (tree.right != null) {
            val rightResult = getCodeFromTree(tree.right, searched, currentCode + "1")
            if (rightResult.isNotEmpty()) return rightResult
        }

        return ""
    }

    fun encodeHuffman(text: String, codeTable : MutableMap<String, String>) : String {
        val sb = StringBuilder()

        for (it in text){
            val char = if (it == ' ')  "\" \"" else it.toString()
            val code = codeTable[char] ?: error("Invalid character: character doesn't exist in Huffman Code")

            sb.append(code)
        }

        return sb.toString()
    }

    fun decodeHuffman(encodedText: String, finalTree: HuffmanNode): String {
        val sb = StringBuilder()
        var currentNode = finalTree

        for (bit in encodedText) {
            currentNode = when (bit) {
                '0' -> currentNode.left ?: error("Invalid encoding: no left child")
                '1' -> currentNode.right ?: error("Invalid encoding: no right child")
                else -> error("Invalid character in encoded text: $bit")
            }

            if (currentNode.left == null && currentNode.right == null) {
                val charText = if (currentNode.text.equals("\" \"")) " " else currentNode.text
                sb.append(charText)
                currentNode = finalTree
            }
        }

        return sb.toString()
    }
}