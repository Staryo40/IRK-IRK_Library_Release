package irk.staryo.irkl_repository.models

class Prioqueue<T> {
    private val list = mutableListOf<PrioqueueElement<T>>()
    private var counter = 0

    fun get(index: Int): T {
        require(index in 0 until list.size) { "Index out of bounds" }
        return list[index].item
    }

    fun getAndRemove(index: Int): T {
        require(index in 0 until list.size) { "Index out of bounds" }
        return list.removeAt(index).item
    }

    fun copy(): Prioqueue<T> {
        val newQueue = Prioqueue<T>()
        newQueue.counter = this.counter
        for (element in this.list) {
            newQueue.list.add(element.copy())
        }
        return newQueue
    }

    fun add(item: T, priority: Int) {
        val element = PrioqueueElement(item, priority, counter++)
        val cmp = compareBy<PrioqueueElement<T>> { it.priority }.thenBy { it.order }
        var index = list.binarySearch(element, cmp)
        if (index < 0) {
            index = -(index + 1)
        } else {
            while (index < list.size && list[index].priority == priority) {
                index++
            }
        }
        list.add(index, element)
    }

    fun poll(): T? {
        return if (list.isEmpty()) null else list.removeAt(0).item
    }

    fun peek(): T? = list.firstOrNull()?.item

    fun isEmpty(): Boolean = list.isEmpty()

    fun size(): Int = list.size
}