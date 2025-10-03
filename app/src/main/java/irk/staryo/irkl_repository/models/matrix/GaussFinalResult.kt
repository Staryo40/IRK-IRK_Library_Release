package irk.staryo.irkl_repository.models.matrix

data class GaussFinalResult (
    val gaussSolution: MutableList<GaussResult>,
    val gaussSteps: MutableList<GaussStep>
)