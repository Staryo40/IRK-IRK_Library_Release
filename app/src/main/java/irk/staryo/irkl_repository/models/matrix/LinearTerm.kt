package irk.staryo.irkl_repository.models.matrix

data class LinearTerm(
    val index : Int, // -1 means its constant
    val value : Double
)