package irk.staryo.irkl_repository.models.huffman

data class HuffmanNode(
    val text : String,
    val value : Int,
    var parent : HuffmanNode? = null,
    val left : HuffmanNode? = null,
    val right : HuffmanNode? = null
) {
    companion object {
        fun combineNode(node1 : HuffmanNode, node2 : HuffmanNode) : HuffmanNode {
            val combinedString = when {
                node1.text[0].code < node2.text[0].code -> node1.text + node2.text
                else -> node2.text + node1.text
            }
            val newVal = node1.value + node2.value
            val newParent = HuffmanNode(
                combinedString,
                newVal,
                left = node1,
                right = node2
            )
            node1.parent = newParent
            node2.parent = newParent

            return newParent
        }
    }
}