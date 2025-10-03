package irk.staryo.irkl_repository.models.matrix

class Matrix(val row: Int, val col: Int, defaultValue: Double = 0.0) {
    val data: Array<Array<Double>> = Array(row) { Array(col) { defaultValue } }

    operator fun get(r: Int, c: Int) = data[r][c]
    operator fun set(r: Int, c: Int, value: Double) { data[r][c] = value }

    fun transpose() : Matrix {
        val result = Matrix(col, row)
        for (i in 1..row){
            for (j in 1..col){
                result[j, i] = this[i, j]
            }
        }

        return result
    }

    fun determinantCoExpansion() : Double {
        require(this.col == this.row){ "Square matrix required for determinant co expansion" }

        if (this.row == 1) return this[0, 0]
        if (this.row == 2){
            return this[0, 0] * this[1, 1] - this[1, 0] * this[0, 1]
        }

        var result = 0.0;
        for (i in 0 until col){
            val detMatrix = this.minor(0, i)
            val local = this[0, i]  * detMatrix.determinantCoExpansion()

            if (i % 2 == 0){
                result += local
            } else {
                result -= local
            }
        }

        return result
    }

    fun determinantDnC(): Double {
        require(row == col) { "Square matrix required for determinant Divide and Conquer" }
        val n = row
        if (n == 1) return this[0, 0]
        if (n == 2) return this[0, 0] * this[1, 1] - this[0, 1] * this[1, 0]

        val mid = n / 2
        val A = subMatrix(0, mid, 0, mid)
        val B = subMatrix(0, mid, mid, n)
        val C = subMatrix(mid, n, 0, mid)
        val D = subMatrix(mid, n, mid, n)

        val detA = A.determinantDnC()
        if (detA == 0.0) return 0.0

        val Ainv = A.inverseGaussElimination()
        val Schur = D - (C * (Ainv * B))
        return detA * Schur.determinantDnC()
    }

    fun inverseGaussElimination(): Matrix {
        require(row == col) { "Inverse only defined for square matrices" }
        val n = row
        // augment identity
        val augmented = Array(n) { DoubleArray(2 * n) }
        for (i in 0 until n) {
            for (j in 0 until n) {
                augmented[i][j] = this[i, j]
            }
            augmented[i][n + i] = 1.0
        }

        for (i in 0 until n) {
            var pivot = i
            for (r in i + 1 until n) {
                if (kotlin.math.abs(augmented[r][i]) > kotlin.math.abs(augmented[pivot][i])) {
                    pivot = r
                }
            }
            if (kotlin.math.abs(augmented[pivot][i]) < 1e-12) {
                throw IllegalArgumentException("Singular matrix cannot be inverted")
            }
            // swap
            if (pivot != i) {
                val temp = augmented[i]
                augmented[i] = augmented[pivot]
                augmented[pivot] = temp
            }

            // normalize
            val pivotVal = augmented[i][i]
            for (j in 0 until 2 * n) {
                augmented[i][j] /= pivotVal
            }

            // eliminate
            for (r in 0 until n) {
                if (r != i) {
                    val factor = augmented[r][i]
                    for (j in 0 until 2 * n) {
                        augmented[r][j] -= factor * augmented[i][j]
                    }
                }
            }
        }

        // inverse from augmented
        val inv = Matrix(n, n)
        for (i in 0 until n) {
            for (j in 0 until n) {
                inv[i, j] = augmented[i][n + j]
            }
        }

        return inv
    }

    fun subMatrix(rowStart: Int, rowEnd: Int, colStart: Int, colEnd: Int): Matrix {
        val r = rowEnd - rowStart
        val c = colEnd - colStart
        val m = Matrix(r, c)
        for (i in 0 until r)
            for (j in 0 until c)
                m[i, j] = this[rowStart + i, colStart + j]
        return m
    }

    fun minor(excludeRow: Int, excludeCol: Int): Matrix {
        val result = Matrix(this.row - 1, this.col - 1)
        var r = 0
        for (i in 0 until this.row) {
            if (i == excludeRow) continue
            var c = 0
            for (j in 0 until this.col) {
                if (j == excludeCol) continue
                result[r, c] = this[i, j]
                c++
            }
            r++
        }
        return result
    }

    fun copy(): Matrix {
        val newMatrix = Matrix(row, col)
        for (r in 0 until row) {
            for (c in 0 until col) {
                newMatrix[r, c] = this[r, c]
            }
        }
        return newMatrix
    }

    fun swapRows(r1: Int, r2: Int): Matrix {
        require(r1 in 0 until row && r2 in 0 until row) { "Row indices out of bounds" }
        val newMatrix = this.copy()
        val temp = newMatrix.data[r1]
        newMatrix.data[r1] = newMatrix.data[r2]
        newMatrix.data[r2] = temp
        return newMatrix
    }

    fun replaceColumn(colIndex: Int, newColumn: DoubleArray): Matrix {
        require(newColumn.size == this.row)
        val newMatrix = this.copy()
        for (r in 0 until this.row) {
            newMatrix[r, colIndex] = newColumn[r]
        }
        return newMatrix
    }

    operator fun plus(other: Matrix): Matrix {
        require(this.row == other.row && this.col == other.col) {
            "Matrices must have the same dimensions for addition"
        }
        val result = Matrix(row, col)
        for (i in 0 until row) {
            for (j in 0 until col) {
                result[i, j] = this[i, j] + other[i, j]
            }
        }
        return result
    }

    operator fun minus(other: Matrix): Matrix {
        require(this.row == other.row && this.col == other.col) {
            "Matrices must have the same dimensions for subtraction"
        }
        val result = Matrix(row, col)
        for (i in 0 until row) {
            for (j in 0 until col) {
                result[i, j] = this[i, j] - other[i, j]
            }
        }
        return result
    }

    operator fun times(other: Matrix): Matrix {
        require(this.col == other.row) {
            "Matrix multiplication not possible: ${this.col} != ${other.row}"
        }

        val result = Matrix(this.row, other.col)
        for (i in 0 until this.row) {
            for (j in 0 until other.col) {
                var sum = 0.0
                for (k in 0 until this.col) {
                    sum += this[i, k] * other[k, j]
                }
                result[i, j] = sum
            }
        }
        return result
    }

    override fun toString(): String {
        return data.joinToString("\n") { row ->
            row.joinToString("\t") { it.toString() }
        }
    }

    companion object {
        fun identityMatrix(size: Int): Matrix {
            val result = Matrix(size, size)
            for (i in 0 until size) {
                result[i, i] = 1.0
            }
            return result
        }
    }
}