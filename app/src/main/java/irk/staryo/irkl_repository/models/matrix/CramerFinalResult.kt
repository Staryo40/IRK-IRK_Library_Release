package irk.staryo.irkl_repository.models.matrix

class CramerFinalResult (
    val d : Double,
    val variableDeterminants : MutableList<Double>,
    val variableSolutions : MutableList<Double>
)