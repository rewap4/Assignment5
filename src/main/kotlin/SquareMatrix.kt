// src/main/kotlin/org/example/SquareMatrix.kt
package org.example

/**
 * Square matrix
 * - size n
 * - getting and setting elements
 * - elementwise + and -
 * - split() into four n/2 x n/2 submatrices
 * - multiply()
 * - strassenMultiply()
 */
class SquareMatrix(val n: Int) {

    private val data: Array<DoubleArray> =
        Array(require(n > 0) { "n must be > 0, was $n" }.let { n }) { DoubleArray(n) }

    operator fun get(i: Int, j: Int): Double {
        checkIndex(i, j)
        return data[i][j]
    }

    operator fun set(i: Int, j: Int, value: Double) {
        checkIndex(i, j)
        data[i][j] = value
    }

    /** Element addition (sizes must be the same). */
    operator fun plus(other: SquareMatrix): SquareMatrix {
        require(this.n == other.n) { "size mismatch: ${this.n} vs ${other.n}" }
        val out = SquareMatrix(n)
        for (i in 0 until n) for (j in 0 until n) {
            out[i, j] = this[i, j] + other[i, j]
        }
        return out
    }

    /** Element subtraction (sizes must be the same). */
    operator fun minus(other: SquareMatrix): SquareMatrix {
        require(this.n == other.n) { "size mismatch: ${this.n} vs ${other.n}" }
        val out = SquareMatrix(n)
        for (i in 0 until n) for (j in 0 until n) {
            out[i, j] = this[i, j] - other[i, j]
        }
        return out
    }

    /** Splits the matrix into four n/2 x n/2 matrices. */
    fun split(): Quadrants {
        require(n % 2 == 0) { "split() requires even n, was $n" }
        val half = n / 2

        val topLeft = SquareMatrix(half)
        val topRight = SquareMatrix(half)
        val bottomLeft = SquareMatrix(half)
        val bottomRight = SquareMatrix(half)

        for (row in 0 until half) {
            for (col in 0 until half) {
                topLeft[row, col] = this[row, col]
                topRight[row, col] = this[row, col + half]
                bottomLeft[row, col] = this[row + half, col]
                bottomRight[row, col] = this[row + half, col + half]
            }
        }
        return Quadrants(topLeft, topRight, bottomLeft, bottomRight)
    }

    /** Naive O(n^3) multiplication. Returns null if sizes mismatch. */
    fun multiply(other: SquareMatrix): SquareMatrix? {
        if (this.n != other.n) return null
        val out = SquareMatrix(n)
        for (i in 0 until n) {
            for (k in 0 until n) {
                val aik = this[i, k]
                if (aik == 0.0) continue // small speedup on sparse matrices
                for (j in 0 until n) {
                    out[i, j] += aik * other[k, j]
                }
            }
        }
        return out
    }

    /**
     * Strassen's algorithm (no padding).
     * - Base: n == 1
     * - If n is odd: fall back to naive multiply()
     * Returns null on size mismatch.
     */
    fun strassenMultiply(other: SquareMatrix): SquareMatrix? {
        if (this.n != other.n) return null

        fun rec(a: SquareMatrix, b: SquareMatrix): SquareMatrix {
            val n = a.n
            if (n == 1) {
                val c = SquareMatrix(1)
                c[0, 0] = a[0, 0] * b[0, 0]
                return c
            }
            if (n % 2 != 0) {
                return a.multiply(b)!! // fallback for odd sizes
            }

            // Split inputs
            val (a11, a12, a21, a22) = a.split()
            val (b11, b12, b21, b22) = b.split()

            // Strassen's 7 products (matches Wikipedia)
            val m1 = rec(a11 + a22, b11 + b22)
            val m2 = rec(a21 + a22, b11)
            val m3 = rec(a11, b12 - b22)
            val m4 = rec(a22, b21 - b11)
            val m5 = rec(a11 + a12, b22)
            val m6 = rec(a21 - a11, b11 + b12)
            val m7 = rec(a12 - a22, b21 + b22)

            // Recombine result quadrants
            val c11 = m1 + m4 - m5 + m7
            val c12 = m3 + m5
            val c21 = m2 + m4
            val c22 = m1 - m2 + m3 + m6

            // Join without a separate helper
            val half = c11.n
            val out = SquareMatrix(half * 2)
            for (row in 0 until half) {
                for (col in 0 until half) {
                    out[row, col] = c11[row, col]
                    out[row, col + half] = c12[row, col]
                    out[row + half, col] = c21[row, col]
                    out[row + half, col + half] = c22[row, col]
                }
            }
            return out
        }

        return rec(this, other)
    }

    private fun checkIndex(i: Int, j: Int) {
        require(i in 0 until n && j in 0 until n) { "Index ($i,$j) out of bounds for n=$n" }
    }

    data class Quadrants(
        val a11: SquareMatrix,  // top-left
        val a12: SquareMatrix,  // top-right
        val a21: SquareMatrix,  // bottom-left
        val a22: SquareMatrix   // bottom-right
    )
}
