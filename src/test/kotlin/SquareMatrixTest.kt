package org.example

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlin.random.Random

class SquareMatrixTest {

    @Test
    fun get() {
        val m = SquareMatrix(2)
        m[0, 0] = 1.5
        m[1, 1] = -2.0
        assertEquals(1.5, m[0, 0])
        assertEquals(0.0, m[0, 1])
        assertEquals(-2.0, m[1, 1])
    }

    @Test
    fun set() {
        val m = SquareMatrix(2)
        m[0, 1] = 7.0
        assertEquals(7.0, m[0, 1])
        m[0, 1] = -3.25
        assertEquals(-3.25, m[0, 1])
    }

    @Test
    fun plus() {
        val a = SquareMatrix(2).apply { this[0,0]=1.0; this[0,1]=2.0; this[1,0]=3.0; this[1,1]=4.0 }
        val b = SquareMatrix(2).apply { this[0,0]=5.0; this[0,1]=6.0; this[1,0]=7.0; this[1,1]=8.0 }
        val sum = a + b
        assertEquals(6.0, sum[0,0])
        assertEquals(8.0, sum[0,1])
        assertEquals(10.0, sum[1,0])
        assertEquals(12.0, sum[1,1])
    }

    @Test
    fun minus() {
        val a = SquareMatrix(2).apply { this[0,0]=5.0; this[0,1]=7.0; this[1,0]=9.0; this[1,1]=11.0 }
        val b = SquareMatrix(2).apply { this[0,0]=1.0; this[0,1]=2.0; this[1,0]=3.0; this[1,1]=4.0 }
        val diff = a - b
        assertEquals(4.0, diff[0,0])
        assertEquals(5.0, diff[0,1])
        assertEquals(6.0, diff[1,0])
        assertEquals(7.0, diff[1,1])
    }

    @Test
    fun split() {
        val m = SquareMatrix(4)
        var v = 1.0
        for (i in 0 until 4) for (j in 0 until 4) m[i,j] = v++ // 1..16
        val (a11, a12, a21, a22) = m.split()
        // spot-check a few cells
        assertEquals(1.0, a11[0,0])
        assertEquals(6.0, a11[1,1])
        assertEquals(3.0, a12[0,0])
        assertEquals(8.0, a12[1,1])
        assertEquals(9.0, a21[0,0])
        assertEquals(14.0, a21[1,1])
        assertEquals(11.0, a22[0,0])
        assertEquals(16.0, a22[1,1])
    }

    @Test
    fun multiply() {
        val a = SquareMatrix(2).apply { this[0,0]=1.0; this[0,1]=2.0; this[1,0]=3.0; this[1,1]=4.0 }
        val b = SquareMatrix(2).apply { this[0,0]=5.0; this[0,1]=6.0; this[1,0]=7.0; this[1,1]=8.0 }
        val c = a.multiply(b)!!
        assertEquals(19.0, c[0,0])
        assertEquals(22.0, c[0,1])
        assertEquals(43.0, c[1,0])
        assertEquals(50.0, c[1,1])

        // mismatch -> null
        assertNull(SquareMatrix(2).multiply(SquareMatrix(3)))
    }

    @Test
    fun strassenMultiply() {
        // even size: compare a few cells to naive result
        val a4 = SquareMatrix(4)
        val b4 = SquareMatrix(4)
        var t = 1.0
        for (i in 0 until 4) for (j in 0 until 4) { a4[i,j]=t; b4[i,j]=t; t+=1.0 }
        val naive4 = a4.multiply(b4)!!
        val s4 = a4.strassenMultiply(b4)!!
        assertEquals(naive4[0,0], s4[0,0])
        assertEquals(naive4[0,1], s4[0,1])
        assertEquals(naive4[1,0], s4[1,0])
        assertEquals(naive4[3,3], s4[3,3])


        val a3 = SquareMatrix(3).apply {
            this[0,0]=1.0; this[0,1]=2.0; this[0,2]=3.0
            this[1,0]=0.0; this[1,1]=1.0; this[1,2]=4.0
            this[2,0]=5.0; this[2,1]=6.0; this[2,2]=0.0
        }
        val b3 = SquareMatrix(3).apply {
            this[0,0]=-2.0; this[0,1]=1.0; this[0,2]=0.0
            this[1,0]=3.0;  this[1,1]=0.0; this[1,2]=1.0
            this[2,0]=4.0;  this[2,1]=-1.0; this[2,2]=2.0
        }
        val naive3 = a3.multiply(b3)!!
        val s3 = a3.strassenMultiply(b3)!!
        assertEquals(naive3[0,0], s3[0,0])
        assertEquals(naive3[0,2], s3[0,2])
        assertEquals(naive3[2,1], s3[2,1])

        assertNull(SquareMatrix(2).strassenMultiply(SquareMatrix(3)))
    }

    @Test
    fun benchmark() {
        val sizes = intArrayOf(2, 3, 4, 8, 16, 32, 64, 128) // edit as needed
        val trials = 3
        val rnd = Random(123)

        println("n, naive_ms, strassen_ms, speedup")

        for (n in sizes) {
            val a = SquareMatrix(n)
            val b = SquareMatrix(n)

            val r1 = Random(rnd.nextInt())
            val r2 = Random(rnd.nextInt())
            for (i in 0 until n) for (j in 0 until n) {
                a[i, j] = r1.nextDouble(-1.0, 1.0)
                b[i, j] = r2.nextDouble(-1.0, 1.0)
            }

            // warm-up once
            a.multiply(b)
            a.strassenMultiply(b)

            var naiveBest = Double.POSITIVE_INFINITY
            var strassenBest = Double.POSITIVE_INFINITY

            repeat(trials) {
                val t0 = System.nanoTime()
                a.multiply(b)
                val t1 = System.nanoTime()
                val naiveMs = (t1 - t0) / 1e6
                if (naiveMs < naiveBest) naiveBest = naiveMs

                val s0 = System.nanoTime()
                a.strassenMultiply(b)
                val s1 = System.nanoTime()
                val strassenMs = (s1 - s0) / 1e6
                if (strassenMs < strassenBest) strassenBest = strassenMs
            }

            val speedup = naiveBest / strassenBest
            println("$n, ${"%.3f".format(naiveBest)}, ${"%.3f".format(strassenBest)}, ${"%.3f".format(speedup)}")
        }
    }

    @Test
    fun hybridCutoff() { //Suggested cutoff: 128 (lowest total hybrid time)
        val sizes = intArrayOf(16, 32, 64, 96, 128)
        val cutoffs = intArrayOf(8, 16, 32, 64, 96, 128)
        val trials = 2
        val rnd = kotlin.random.Random(42)

        println("cutoff,size,naive_ms,strassen_ms,hybrid_ms,speedup_vs_naive")

        var bestCut = -1
        var bestTotal = Double.POSITIVE_INFINITY

        for (cut in cutoffs) {
            var totalHybrid = 0.0
            for (n in sizes) {
                val a = SquareMatrix(n)
                val b = SquareMatrix(n)
                val r1 = kotlin.random.Random(rnd.nextInt())
                val r2 = kotlin.random.Random(rnd.nextInt())
                for (i in 0 until n) for (j in 0 until n) {
                    a[i, j] = r1.nextDouble(-1.0, 1.0)
                    b[i, j] = r2.nextDouble(-1.0, 1.0)
                }

                // warm-up
                a.multiply(b); a.strassenMultiply(b)

                var naiveBest = Double.POSITIVE_INFINITY
                var strasBest = Double.POSITIVE_INFINITY
                var hybridBest = Double.POSITIVE_INFINITY

                repeat(trials) {
                    val t0 = System.nanoTime(); a.multiply(b); val t1 = System.nanoTime()
                    naiveBest = minOf(naiveBest, (t1 - t0) / 1e6)

                    val s0 = System.nanoTime(); a.strassenMultiply(b); val s1 = System.nanoTime()
                    strasBest = minOf(strasBest, (s1 - s0) / 1e6)

                    val h0 = System.nanoTime()
                    if (n <= cut || n % 2 != 0) a.multiply(b) else a.strassenMultiply(b)
                    val h1 = System.nanoTime()
                    hybridBest = minOf(hybridBest, (h1 - h0) / 1e6)
                }

                totalHybrid += hybridBest
                println("$cut,$n,${"%.3f".format(naiveBest)},${"%.3f".format(strasBest)},${"%.3f".format(hybridBest)},${"%.3f".format(naiveBest / hybridBest)}")
            }
            if (totalHybrid < bestTotal) { bestTotal = totalHybrid; bestCut = cut }
        }
        println(">>> Suggested cutoff: $bestCut (lowest total hybrid time)")
    }

}