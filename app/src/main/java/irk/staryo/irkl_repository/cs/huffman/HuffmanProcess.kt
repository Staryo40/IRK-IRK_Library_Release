package irk.staryo.irkl_repository.cs.huffman

import irk.staryo.irkl_repository.models.Prioqueue
import irk.staryo.irkl_repository.models.PrioqueueElement
import irk.staryo.irkl_repository.models.huffman.HuffmanNode

class HuffmanProcess(val beginQueue : Prioqueue<HuffmanNode>){
    val process : MutableList<Prioqueue<HuffmanNode>> = mutableListOf()

    fun process(){
        process.add(beginQueue)

        var copyQueue = beginQueue.copy()
        while (copyQueue.size() > 1){
            val node1 = copyQueue.poll()
            val node2 = copyQueue.poll()

            if (node1 == null || node2 == null) continue

            val combined = HuffmanNode.combineNode(node1, node2)
            copyQueue.add(combined, combined.value)
            process.add(copyQueue.copy())
        }
    }
}