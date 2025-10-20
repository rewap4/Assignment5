package org.example

/**
 * Smith–Waterman (local alignment)
 * Returns (alignedQuery, alignedTarget, score).
 */
fun smithWaterman(
    query: String,
    target: String,
    match: Int = 2,
    mismatch: Int = -1,
    gap: Int = 2
): Triple<String, String, Int> {
    val m = query.length
    val n = target.length
    if (m == 0 || n == 0) return Triple("", "", 0)

    fun s(a: Char, b: Char) = if (a == b) match else mismatch

    val H = Array(m + 1) { IntArray(n + 1) }
    val ptr = Array(m + 1) { CharArray(n + 1) { '0' } } // 'D' diag, 'U' up, 'L' left, '0' stop

    var maxScore = 0
    var maxI = 0
    var maxJ = 0

    for (i in 1..m) {
        for (j in 1..n) {
            val diag = H[i - 1][j - 1] + s(query[i - 1], target[j - 1])
            val up = H[i - 1][j] - gap
            val left = H[i][j - 1] - gap
            var best = 0
            var p = '0'
            if (diag >= best) { best = diag; p = 'D' }
            if (up > best)    { best = up;   p = 'U' }
            if (left > best)  { best = left; p = 'L' }
            if (best <= 0) { best = 0; p = '0' }
            H[i][j] = best
            ptr[i][j] = p
            if (best > maxScore) { maxScore = best; maxI = i; maxJ = j }
        }
    }

    // Backtrack from max cell until '0' is hit
    val aq = StringBuilder()
    val at = StringBuilder()
    var i = maxI
    var j = maxJ
    while (i > 0 && j > 0 && ptr[i][j] != '0' && H[i][j] > 0) {
        when (ptr[i][j]) {
            'D' -> { aq.append(query[i - 1]); at.append(target[j - 1]); i--; j-- }
            'U' -> { aq.append(query[i - 1]); at.append('-'); i-- }
            'L' -> { aq.append('-'); at.append(target[j - 1]); j-- }
        }
    }

    return Triple(aq.reverse().toString(), at.reverse().toString(), maxScore)
}

/** Best-matching subsequence from target (gaps removed) and its score. */
fun bestMatchingSubsequence(query: String, target: String): Pair<String, Int> {
    val (_, alignedTarget, score) = smithWaterman(query, target)
    return alignedTarget.replace("-", "") to score
}
