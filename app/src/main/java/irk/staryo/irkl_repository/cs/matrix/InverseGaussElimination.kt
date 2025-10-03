package irk.staryo.irkl_repository.cs.matrix

import irk.staryo.irkl_repository.models.matrix.GaussStep
import irk.staryo.irkl_repository.models.matrix.Matrix

class InverseGaussElimination(val matrix: Matrix) {
    val steps: MutableList<GaussStep> = mutableListOf()
    var inverseMatrix: Matrix? = null  // will hold the inverse if successful

    fun generateSteps() {
        require(matrix.row == matrix.col) { "Matrix must be square for inversion" }

        val n = matrix.row
        // Create augmented matrix [A | I]
        var matCop = Matrix(n, 2 * n)
        for (i in 0 until n) {
            for (j in 0 until n) {
                matCop[i, j] = matrix[i, j]
            }
            for (j in n until 2 * n) {
                matCop[i, j] = if (j - n == i) 1.0 else 0.0
            }
        }

        steps.add(GaussStep(matCop, "Starting augmented matrix [A | I]"))

        var pivotRow = 0
        var pivotCol = 0

        while (pivotRow < n && pivotCol < n) {
            var maxRow = pivotRow
            for (r in pivotRow + 1 until n) {
                if (kotlin.math.abs(matCop[r, pivotCol]) > kotlin.math.abs(matCop[maxRow, pivotCol])) {
                    maxRow = r
                }
            }

            if (kotlin.math.abs(matCop[maxRow, pivotCol]) < 1e-12) {
                steps.add(GaussStep(matCop.copy(), "Failed: Matrix is singular"))
                inverseMatrix = null
                return
            }

            if (maxRow != pivotRow) {
                matCop = matCop.swapRows(pivotRow, maxRow)
                steps.add(GaussStep(matCop.copy(), "Swapped row $pivotRow with row $maxRow"))
            }


            if (matCop[pivotRow, pivotCol] != 1.0) {
                val pivotVal = matCop[pivotRow, pivotCol]
                for (c in 0 until 2 * n) {
                    matCop[pivotRow, c] /= pivotVal
                }
                val factorStr = "%.3f".format(pivotVal)
                steps.add(GaussStep(matCop.copy(), "Divided row $pivotRow by $factorStr"))
            }

            for (r in 0 until n) {
                if (r == pivotRow) continue
                val factor = matCop[r, pivotCol]
                if (factor != 0.0) {
                    for (c in 0 until 2 * n) {
                        matCop[r, c] -= factor * matCop[pivotRow, c]
                    }
                    val factorStr = "%.3f".format(factor)
                    steps.add(GaussStep(matCop.copy(), "Subtracted R$r by $factorStr * R$pivotRow"))
                }
            }

            pivotRow++
            pivotCol++
        }

        for (r in 0 until n) {
            val allZero = (0 until n).all { c -> kotlin.math.abs(matCop[r, c]) < 1e-12 }
            if (allZero) {
                steps.add(GaussStep(matCop.copy(), "Failed: Matrix is singular, no inverse exists"))
                inverseMatrix = null
                return
            }
        }

        val invMat = Matrix(n, n)
        for (i in 0 until n) {
            for (j in 0 until n) {
                invMat[i, j] = matCop[i, j + n]
            }
        }

        inverseMatrix = invMat
        steps.add(GaussStep(matCop.copy(), "Success: Inverse matrix computed"))
    }
}
