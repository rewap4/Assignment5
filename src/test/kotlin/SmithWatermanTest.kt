package org.example

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class SmithWatermanTest {

    @Test
    fun smallExample() {
        val (aq, at, score) = smithWaterman("ACACACTA", "AGCACACA")
        assertTrue(score > 0)
        assertEquals(aq.length, at.length)
        assertTrue(aq.isNotEmpty())
    }

    @Test
    fun providedSequences() {
        // smithWaterman basics (local alignment)
        val (aq1, at1, score1) = smithWaterman(testAgainst, targetGenome)
        assertTrue(score1 > 0)
        assertEquals(aq1.length, at1.length)

        val (aq2, at2, score2) = smithWaterman(genomeSnippet, targetGenome)
        assertTrue(score2 > 0)
        assertEquals(aq2.length, at2.length)
    }

    @Test
    fun bestMatchingSubsequence_isReturned_andConsistent() {
        // Best match for testAgainst inside targetGenome
        val (best1, bestScore1) = bestMatchingSubsequence(testAgainst, targetGenome)
        val (_, at1, swScore1) = smithWaterman(testAgainst, targetGenome)
        assertEquals(swScore1, bestScore1)
        assertEquals(best1, at1.replace("-", ""))
        assertTrue(best1.isNotEmpty())

        println("Best match to testAgainst: len=${best1.length}, score=$bestScore1")
        println(best1)

        // Best match for genomeSnippet inside targetGenome
        val (best2, bestScore2) = bestMatchingSubsequence(genomeSnippet, targetGenome)
        val (_, at2, swScore2) = smithWaterman(genomeSnippet, targetGenome)
        assertEquals(swScore2, bestScore2)
        assertEquals(best2, at2.replace("-", ""))
        assertTrue(best2.isNotEmpty())

        println("Best match to genomeSnippet: len=${best2.length}, score=$bestScore2")
        println(best2)
    }
}
// result of running the test
// Best match to testAgainst: len=368, score=367
//TGGCGACAACCGTAGCGGAATATTTTCGCGACCAGGGAAAACGGGTCGTGCTTTTTATCGATTCCATGACCCGTTATGCGCGTGCTTTGCGAGACGTGGCACTGGCGTCGGGAGAGCGTCCGGCTCGTCGAGGTTATCCCGCCTCCGTATTCGATAATTTGCCCCGCTTGCTGGAACGCCCAGGGGCGACCAGCGAGGGAAGCATTACTGCCTTTTATACGGTACTGCTGGAAAGCGAGGAAGAGGCGGACCCGATGGCGGATGAAATTCGCTCTATCCTTGACGGTCACCTGTATCTGAGCAGAAAGCTGGCCGGGCAGGGACATTACCCGGCAATCGATGTACTGAAAAGCGTAAGCCGCGTTTTT
//Best match to genomeSnippet: len=368, score=736
//TGGCGACAACCGTAGCGGAATATTTTCGCGACCAGGGAAAACGGGTCGTGCTTTTTATCGATTCCATGACCCGTTATGCGCGTGCTTTGCGAGACGTGGCACTGGCGTCGGGAGAGCGTCCGGCTCGTCGAGGTTATCCCGCCTCCGTATTCGATAATTTGCCCCGCTTGCTGGAACGCCCAGGGGCGACCAGCGAGGGAAGCATTACTGCCTTTTATACGGTACTGCTGGAAAGCGAGGAAGAGGCGGACCCGATGGCGGATGAAATTCGCTCTATCCTTGACGGTCACCTGTATCTGAGCAGAAAGCTGGCCGGGCAGGGACATTACCCGGCAATCGATGTACTGAAAAGCGTAAGCCGCGTTTTT