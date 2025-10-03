package irk.staryo.irkl_repository.cs.matrix

import android.util.Log
import irk.staryo.irkl_repository.models.matrix.Matrix

class CramerRule (val matrix: Matrix){ // matrix is of size n * n+1 with n being the number of variables
    var d : Double = 0.0
    val variableDeterminants : MutableList<Double> = mutableListOf()
    val variableSolutions : MutableList<Double> = mutableListOf()

    fun solveBruteForce(){
        require(matrix.col == matrix.row + 1 && matrix.row > 1){ "Brute force: Matrix col has to be row + 1 and row must be bigger than 1"}
        variableSolutions.clear()
        variableDeterminants.clear()

        val varMatrix = matrix.subMatrix(0, matrix.row, 0, matrix.col-1)
        d = varMatrix.determinantCoExpansion()

        if (kotlin.math.abs(d) < 1e-9){
//            Log.d("Cramer", "In Bruteforce, $d")
            d = 0.0;
            return
        }

        val constantsColumn = DoubleArray(matrix.row) { r -> matrix[r, matrix.col - 1] }

        for (i in 0 .. matrix.col-2){
            val replacedMatrix = varMatrix.replaceColumn(i, constantsColumn)
            val detI = replacedMatrix.determinantCoExpansion()
            variableDeterminants.add(detI)

            val solution = detI / d
            variableSolutions.add(solution)
        }
    }

    fun solveDnC(){
        require(matrix.col == matrix.row + 1 && matrix.row > 1){ "DnC: Matrix col has to be row + 1 and row must be bigger than 1"}
        variableSolutions.clear()
        variableDeterminants.clear()

        val varMatrix = matrix.subMatrix(0, matrix.row, 0, matrix.col-1)
        d = varMatrix.determinantDnC()

        if (kotlin.math.abs(d) < 1e-9){
//            Log.d("Cramer", "In Divide and Conquer, $d")
            d = 0.0;
            return
        }

        val constantsColumn = DoubleArray(matrix.row) { r -> matrix[r, matrix.col - 1] }

        for (i in 0 .. matrix.col-2){
            val replacedMatrix = varMatrix.replaceColumn(i, constantsColumn)
            val detI = replacedMatrix.determinantDnC()
            variableDeterminants.add(detI)

            val solution = detI / d
            variableSolutions.add(solution)
        }
    }
}