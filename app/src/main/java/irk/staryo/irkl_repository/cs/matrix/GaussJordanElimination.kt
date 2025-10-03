package irk.staryo.irkl_repository.cs.matrix

import irk.staryo.irkl_repository.models.matrix.GaussResult
import irk.staryo.irkl_repository.models.matrix.GaussStep
import irk.staryo.irkl_repository.models.matrix.LinearTerm
import irk.staryo.irkl_repository.models.matrix.Matrix

class GaussJordanElimination(val matrix: Matrix){
    val steps: MutableList<GaussStep> = mutableListOf()
    val solution: MutableList<GaussResult> = mutableListOf()

    fun generateSteps() {
        // beginning matrix
        steps.add(GaussStep(matrix, "Beginning matrix"))
        var matCop = matrix.copy()

        // Gauss Elimination
        val matRow = matCop.row
        val matCol = matCop.col
        var pivotRow = 0
        var pivotCol = 0

        while (pivotRow < matRow && pivotCol < matCol) {
            var curRow = pivotRow
            for (r in pivotRow + 1 until matRow) {
                if (kotlin.math.abs(matCop[r, pivotCol]) > kotlin.math.abs(matCop[curRow, pivotCol])) {
                    curRow = r
                }
            }

            if (kotlin.math.abs(matCop[curRow, pivotCol]) < 1e-12) {
                pivotCol++
                continue
            }

            if (curRow != pivotRow) {
                matCop = matCop.swapRows(pivotRow, curRow)
                steps.add(GaussStep(matCop.copy(), "Swapped row $pivotRow with row $curRow"))
            }

            if (matCop[pivotRow, pivotCol] != 1.0) {
                val factor = matCop[pivotRow, pivotCol]
                for (c in pivotCol until matCol) {
                    matCop[pivotRow, c] /= factor
                }
                val factorStr = "%.3f".format(factor)
                steps.add(GaussStep(matCop.copy(), "Divided row $pivotRow by $factorStr"))
            }

            for (r in 0 until matRow) {
                if (r == pivotRow) continue
                val factor = matCop[r, pivotCol]
                if (factor != 0.0) {
                    for (c in pivotCol until matCol) {
                        matCop[r, c] -= factor * matCop[pivotRow, c]
                    }
                    val factorStr = "%.3f".format(factor)
                    steps.add(GaussStep(matCop.copy(), "Subtracted R$r by $factorStr * R$pivotRow"))
                }
            }

            pivotRow++
            pivotCol++
        }

        for (r in pivotRow until matRow) {
            val allZero = (0 until matCol - 1).all { c -> kotlin.math.abs(matCop[r, c]) < 1e-12 }
            val nonZeroConst = kotlin.math.abs(matCop[r, matCol - 1]) > 1e-12
            if (allZero && nonZeroConst) {
                steps.add(GaussStep(matCop.copy(), "Failed: system inconsistent at row $r"))
                return
            }
        }

        steps.add(GaussStep(matCop.copy(), "Success: Gauss-Jordan elimination complete"))

        // Extract result
        val resMatrix = matCop.copy()
        for (i in 0 until resMatrix.row){
            var allZero = true
            for (j in 0 until resMatrix.col){
                if (resMatrix[i, j] != 0.0){
                    allZero = false
                    break
                }
            }

            if (allZero) continue

            val left : MutableList<LinearTerm> = mutableListOf()
            val right : MutableList<LinearTerm> = mutableListOf()
            for (j in 0 until resMatrix.col-1){
                if (resMatrix[i, j] != 0.0){
                    val term = LinearTerm(j + 1, resMatrix[i, j])
                    left.add(term)
                }
            }
            right.add(LinearTerm(-1, resMatrix[i, resMatrix.col-1]))

            val gaussRes = GaussResult(left, right)
            solution.add(gaussRes)
        }
    }
}