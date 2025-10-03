package irk.staryo.irkl_repository.models

data class PrioqueueElement<T> (
    val item : T,
    val priority : Int,
    val order : Int
)