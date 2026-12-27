package com.akslabs.circletosearch.utils

import android.graphics.Bitmap
import android.graphics.Rect
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure-Kotlin embedded image/photo boundary detector for single-tap auto-crop.
 * Detects photographs, video thumbnails, and media cards (including inside Android Recents)
 * while rejecting flat UI chrome, empty backgrounds, wallpaper margins, and text-only cards.
 * Zero root, zero external native dependencies.
 */
object SmartImageDetector {

    private const val TARGET_WORK_WIDTH = 270
    private const val MIN_FULL_DIM_PX = 48

    fun detectImageAt(bitmap: Bitmap, tapX: Float, tapY: Float): Rect? {
        val fullW = bitmap.width
        val fullH = bitmap.height
        if (fullW < 64 || fullH < 64 || bitmap.isRecycled) return null

        val sw = min(TARGET_WORK_WIDTH, fullW)
        val scale = fullW.toFloat() / sw.toFloat()
        val sh = max(1, (fullH / scale).roundToInt())

        val scaled = Bitmap.createScaledBitmap(bitmap, sw, sh, true)
        val pixels = IntArray(sw * sh)
        try {
            scaled.getPixels(pixels, 0, sw, 0, 0, sw, sh)
        } finally {
            if (scaled !== bitmap) scaled.recycle()
        }

        val tx = (tapX / scale).roundToInt().coerceIn(1, sw - 2)
        val ty = (tapY / scale).roundToInt().coerceIn(1, sh - 2)

        val rArr = IntArray(sw * sh)
        val gArr = IntArray(sw * sh)
        val bArr = IntArray(sw * sh)
        for (i in pixels.indices) {
            val c = pixels[i]
            rArr[i] = (c ushr 16) and 0xFF
            gArr[i] = (c ushr 8) and 0xFF
            bArr[i] = c and 0xFF
        }

        val gx = IntArray(sw * sh)
        val gy = IntArray(sw * sh)
        for (y in 0 until sh) {
            val rowOff = y * sw
            for (x in 1 until sw - 1) {
                val idx = rowOff + x
                gx[idx] = abs(rArr[idx + 1] - rArr[idx - 1]) +
                    abs(gArr[idx + 1] - gArr[idx - 1]) +
                    abs(bArr[idx + 1] - bArr[idx - 1])
            }
        }
        for (y in 1 until sh - 1) {
            val rowOff = y * sw
            for (x in 0 until sw) {
                val idx = rowOff + x
                gy[idx] = abs(rArr[idx + sw] - rArr[idx - sw]) +
                    abs(gArr[idx + sw] - gArr[idx - sw]) +
                    abs(bArr[idx + sw] - bArr[idx - sw])
            }
        }

        val grid = WorkGrid(sw, sh, rArr, gArr, bArr, gx, gy, tx, ty)

        val r1 = runAlternating(grid, hFirst = true)
        val r2 = runAlternating(grid, hFirst = false)

        val s1 = scoreCandidate(grid, r1)
        val s2 = scoreCandidate(grid, r2)

        val best = listOfNotNull(s1, s2)
            .filter { it.isImage }
            .maxWithOrNull(compareBy<CandidateScore>({ it.edgeScore }, { it.richBins }))
            ?: return null

        var fx0 = (best.x0 * scale).roundToInt().coerceIn(0, fullW - 1)
        var fy0 = (best.y0 * scale).roundToInt().coerceIn(0, fullH - 1)
        var fx1 = ((best.x1 + 1) * scale).roundToInt().coerceIn(fx0 + 1, fullW)
        var fy1 = ((best.y1 + 1) * scale).roundToInt().coerceIn(fy0 + 1, fullH)

        // Full-resolution edge snap (+/- ceil(scale)+2 px) for pixel-accurate crop lines
        val pad = ceil(scale).toInt() + 2
        fy0 = snapHorizontalEdge(bitmap, fy0, fx0, fx1, pad)
        fy1 = snapHorizontalEdge(bitmap, fy1, fx0, fx1, pad)
        fx0 = snapVerticalEdge(bitmap, fx0, fy0, fy1, pad)
        fx1 = snapVerticalEdge(bitmap, fx1, fy0, fy1, pad)

        if (fx1 - fx0 < MIN_FULL_DIM_PX || fy1 - fy0 < MIN_FULL_DIM_PX) return null
        return Rect(fx0, fy0, fx1, fy1)
    }

    private class WorkGrid(
        val sw: Int,
        val sh: Int,
        val r: IntArray,
        val g: IntArray,
        val b: IntArray,
        val gx: IntArray,
        val gy: IntArray,
        val tx: Int,
        val ty: Int,
    )

    private data class LineStats(
        val uniformFrac: Float,
        val meanGrad: Float,
        val mr: Int,
        val mg: Int,
        val mb: Int,
    )

    private data class GridRect(val x0: Int, val y0: Int, val x1: Int, val y1: Int)

    private data class CandidateScore(
        val x0: Int,
        val y0: Int,
        val x1: Int,
        val y1: Int,
        val richBins: Int,
        val edgeScore: Float,
        val isImage: Boolean,
    )

    private fun median5(a: Int, b: Int, c: Int, d: Int, e: Int): Int {
        val arr = intArrayOf(a, b, c, d, e)
        arr.sort()
        return arr[2]
    }

    private fun rowStats(g: WorkGrid, y: Int, x0: Int, x1: Int): LineStats {
        val span = x1 - x0 + 1
        val trim = min(max(1, (span * 0.08f).toInt()), 10)
        val xa = if (span > 2 * trim + 4) x0 + trim else x0
        val xb = if (span > 2 * trim + 4) x1 - trim else x1
        val n = xb - xa + 1
        val off = y * g.sw
        val i0 = off + xa
        val i1 = off + xa + n / 4
        val i2 = off + xa + n / 2
        val i3 = off + xa + (3 * n) / 4
        val i4 = off + xb

        val mr = median5(g.r[i0], g.r[i1], g.r[i2], g.r[i3], g.r[i4])
        val mg = median5(g.g[i0], g.g[i1], g.g[i2], g.g[i3], g.g[i4])
        val mb = median5(g.b[i0], g.b[i1], g.b[i2], g.b[i3], g.b[i4])

        var uniform = 0
        var sumGx = 0L
        for (x in xa..xb) {
            val idx = off + x
            val dist = abs(g.r[idx] - mr) + abs(g.g[idx] - mg) + abs(g.b[idx] - mb)
            if (dist <= 24) uniform++
            sumGx += g.gx[idx]
        }
        return LineStats(uniform.toFloat() / n, sumGx.toFloat() / n, mr, mg, mb)
    }

    private fun colStats(g: WorkGrid, x: Int, y0: Int, y1: Int): LineStats {
        val span = y1 - y0 + 1
        val trim = min(max(1, (span * 0.08f).toInt()), 10)
        val ya = if (span > 2 * trim + 4) y0 + trim else y0
        val yb = if (span > 2 * trim + 4) y1 - trim else y1
        val n = yb - ya + 1
        val i0 = ya * g.sw + x
        val i1 = (ya + n / 4) * g.sw + x
        val i2 = (ya + n / 2) * g.sw + x
        val i3 = (ya + (3 * n) / 4) * g.sw + x
        val i4 = yb * g.sw + x

        val mr = median5(g.r[i0], g.r[i1], g.r[i2], g.r[i3], g.r[i4])
        val mg = median5(g.g[i0], g.g[i1], g.g[i2], g.g[i3], g.g[i4])
        val mb = median5(g.b[i0], g.b[i1], g.b[i2], g.b[i3], g.b[i4])

        var uniform = 0
        var sumGy = 0L
        for (y in ya..yb) {
            val idx = y * g.sw + x
            val dist = abs(g.r[idx] - mr) + abs(g.g[idx] - mg) + abs(g.b[idx] - mb)
            if (dist <= 24) uniform++
            sumGy += g.gy[idx]
        }
        return LineStats(uniform.toFloat() / n, sumGy.toFloat() / n, mr, mg, mb)
    }

    private fun rowStepFrac(g: WorkGrid, yOut: Int, yIn: Int, x0: Int, x1: Int): Float {
        val span = x1 - x0 + 1
        val trim = min(max(1, (span * 0.08f).toInt()), 10)
        val xa = if (span > 2 * trim + 4) x0 + trim else x0
        val xb = if (span > 2 * trim + 4) x1 - trim else x1
        val n = xb - xa + 1
        val oOut = yOut * g.sw
        val oIn = yIn * g.sw
        var steps = 0
        for (x in xa..xb) {
            val d = abs(g.r[oOut + x] - g.r[oIn + x]) +
                abs(g.g[oOut + x] - g.g[oIn + x]) +
                abs(g.b[oOut + x] - g.b[oIn + x])
            if (d >= 24) steps++
        }
        return steps.toFloat() / n
    }

    private fun colStepFrac(g: WorkGrid, xOut: Int, xIn: Int, y0: Int, y1: Int): Float {
        val span = y1 - y0 + 1
        val trim = min(max(1, (span * 0.08f).toInt()), 10)
        val ya = if (span > 2 * trim + 4) y0 + trim else y0
        val yb = if (span > 2 * trim + 4) y1 - trim else y1
        val n = yb - ya + 1
        var steps = 0
        for (y in ya..yb) {
            val rowOff = y * g.sw
            val d = abs(g.r[rowOff + xOut] - g.r[rowOff + xIn]) +
                abs(g.g[rowOff + xOut] - g.g[rowOff + xIn]) +
                abs(g.b[rowOff + xOut] - g.b[rowOff + xIn])
            if (d >= 24) steps++
        }
        return steps.toFloat() / n
    }

    private fun findVBounds(g: WorkGrid, x0: Int, x1: Int): Pair<Int, Int> {
        val anchorIdx = g.ty * g.sw + ((x0 + x1) / 2)
        val ar = g.r[anchorIdx]
        val ag = g.g[anchorIdx]
        val ab = g.b[anchorIdx]

        // Scan UP
        var top = 0
        var sawRich = false
        var flatRun = 0
        for (y in g.ty - 1 downTo 0) {
            val st = rowStats(g, y, x0, x1)
            val isFlat = st.uniformFrac >= 0.88f && st.meanGrad <= 12f
            val yIn = min(g.ty, y + 2)
            val sf = rowStepFrac(g, y, yIn, x0, x1)
            if (!isFlat) {
                sawRich = true
                flatRun = 0
                if (sf >= 0.70f && y >= 2) {
                    val ext = rowStats(g, y - 1, x0, x1)
                    if (ext.uniformFrac >= 0.80f && ext.meanGrad <= 16f) {
                        top = y + 1
                        break
                    }
                }
            } else {
                flatRun++
                val distAnchor = abs(st.mr - ar) + abs(st.mg - ag) + abs(st.mb - ab)
                if (sf >= 0.48f || (sawRich && flatRun >= 2) || (!sawRich && distAnchor >= 28 && sf >= 0.42f)) {
                    top = y + flatRun
                    break
                }
            }
        }

        // Scan DOWN
        var bottom = g.sh - 1
        sawRich = false
        flatRun = 0
        for (y in g.ty + 1 until g.sh) {
            val st = rowStats(g, y, x0, x1)
            val isFlat = st.uniformFrac >= 0.88f && st.meanGrad <= 12f
            val yIn = max(g.ty, y - 2)
            val sf = rowStepFrac(g, y, yIn, x0, x1)
            if (!isFlat) {
                sawRich = true
                flatRun = 0
                if (sf >= 0.70f && y <= g.sh - 3) {
                    val ext = rowStats(g, y + 1, x0, x1)
                    if (ext.uniformFrac >= 0.80f && ext.meanGrad <= 16f) {
                        bottom = y - 1
                        break
                    }
                }
            } else {
                flatRun++
                val distAnchor = abs(st.mr - ar) + abs(st.mg - ag) + abs(st.mb - ab)
                if (sf >= 0.48f || (sawRich && flatRun >= 2) || (!sawRich && distAnchor >= 28 && sf >= 0.42f)) {
                    bottom = y - flatRun
                    break
                }
            }
        }
        return top.coerceIn(0, g.ty) to bottom.coerceIn(g.ty, g.sh - 1)
    }

    private fun findHBounds(g: WorkGrid, y0: Int, y1: Int): Pair<Int, Int> {
        val anchorIdx = ((y0 + y1) / 2) * g.sw + g.tx
        val ar = g.r[anchorIdx]
        val ag = g.g[anchorIdx]
        val ab = g.b[anchorIdx]

        // Scan LEFT
        var left = 0
        var sawRich = false
        var flatRun = 0
        for (x in g.tx - 1 downTo 0) {
            val st = colStats(g, x, y0, y1)
            val isFlat = st.uniformFrac >= 0.88f && st.meanGrad <= 12f
            val xIn = min(g.tx, x + 2)
            val sf = colStepFrac(g, x, xIn, y0, y1)
            if (!isFlat) {
                sawRich = true
                flatRun = 0
                if (sf >= 0.70f && x >= 2) {
                    val ext = colStats(g, x - 1, y0, y1)
                    if (ext.uniformFrac >= 0.80f && ext.meanGrad <= 16f) {
                        left = x + 1
                        break
                    }
                }
            } else {
                flatRun++
                val distAnchor = abs(st.mr - ar) + abs(st.mg - ag) + abs(st.mb - ab)
                if (sf >= 0.48f || (sawRich && flatRun >= 2) || (!sawRich && distAnchor >= 28 && sf >= 0.42f)) {
                    left = x + flatRun
                    break
                }
            }
        }

        // Scan RIGHT
        var right = g.sw - 1
        sawRich = false
        flatRun = 0
        for (x in g.tx + 1 until g.sw) {
            val st = colStats(g, x, y0, y1)
            val isFlat = st.uniformFrac >= 0.88f && st.meanGrad <= 12f
            val xIn = max(g.tx, x - 2)
            val sf = colStepFrac(g, x, xIn, y0, y1)
            if (!isFlat) {
                sawRich = true
                flatRun = 0
                if (sf >= 0.70f && x <= g.sw - 3) {
                    val ext = colStats(g, x + 1, y0, y1)
                    if (ext.uniformFrac >= 0.80f && ext.meanGrad <= 16f) {
                        right = x - 1
                        break
                    }
                }
            } else {
                flatRun++
                val distAnchor = abs(st.mr - ar) + abs(st.mg - ag) + abs(st.mb - ab)
                if (sf >= 0.48f || (sawRich && flatRun >= 2) || (!sawRich && distAnchor >= 28 && sf >= 0.42f)) {
                    right = x - flatRun
                    break
                }
            }
        }
        return left.coerceIn(0, g.tx) to right.coerceIn(g.tx, g.sw - 1)
    }

    private fun runAlternating(g: WorkGrid, hFirst: Boolean): GridRect {
        var x0: Int
        var x1: Int
        var y0: Int
        var y1: Int
        if (hFirst) {
            y0 = max(0, g.ty - 14)
            y1 = min(g.sh - 1, g.ty + 14)
            val h = findHBounds(g, y0, y1)
            x0 = h.first; x1 = h.second
            repeat(3) {
                val v = findVBounds(g, x0, x1)
                y0 = v.first; y1 = v.second
                val h2 = findHBounds(g, y0, y1)
                x0 = h2.first; x1 = h2.second
            }
        } else {
            x0 = max(0, g.tx - 14)
            x1 = min(g.sw - 1, g.tx + 14)
            val v = findVBounds(g, x0, x1)
            y0 = v.first; y1 = v.second
            repeat(3) {
                val h = findHBounds(g, y0, y1)
                x0 = h.first; x1 = h.second
                val v2 = findVBounds(g, x0, x1)
                y0 = v2.first; y1 = v2.second
            }
        }
        return GridRect(x0, y0, x1, y1)
    }

    private fun scoreCandidate(g: WorkGrid, rect: GridRect): CandidateScore? {
        val x0 = rect.x0
        val y0 = rect.y0
        val x1 = rect.x1
        val y1 = rect.y1
        val rw = x1 - x0 + 1
        val rh = y1 - y0 + 1
        if (rw < 28 || rh < 24) return null
        if (rh > g.sh * 0.92f) return null
        if (rw * rh > g.sw * g.sh * 0.90f) return null

        // Reject taps that landed on a smooth Recents wallpaper strip or empty exterior margin
        val tapR = 7
        val ty0 = max(y0, g.ty - tapR)
        val ty1 = min(y1, g.ty + tapR)
        val tx0 = max(x0, g.tx - tapR)
        val tx1 = min(x1, g.tx + tapR)
        var tapEdges = 0
        var tapCount = 0
        for (y in ty0..ty1) {
            val rowOff = y * g.sw
            for (x in tx0..tx1) {
                val idx = rowOff + x
                if (max(g.gx[idx], g.gy[idx]) >= 8) tapEdges++
                tapCount++
            }
        }
        if (tapCount > 0 && tapEdges.toFloat() / tapCount < 0.08f) {
            var colGxSum = 0L
            var colGySum = 0L
            for (y in y0..y1) {
                val idx = y * g.sw + g.tx
                colGxSum += g.gx[idx]
                colGySum += g.gy[idx]
            }
            var rowGxSum = 0L
            var rowGySum = 0L
            val rowOff = g.ty * g.sw
            for (x in x0..x1) {
                rowGxSum += g.gx[rowOff + x]
                rowGySum += g.gy[rowOff + x]
            }
            if ((colGxSum.toFloat() / rh <= 4.5f && colGySum.toFloat() / rh <= 4.5f) ||
                (rowGxSum.toFloat() / rw <= 4.5f && rowGySum.toFloat() / rw <= 4.5f)
            ) {
                return null
            }
        }

        // Compute 4-bit RGB histogram + natural smooth-gradient + chroma richness
        val counts = IntArray(4096)
        val nPix = rw * rh
        var smoothGrad = 0
        var nonFlat = 0
        var chromaPix = 0
        for (y in y0..y1) {
            val rowOff = y * g.sw
            for (x in x0..x1) {
                val idx = rowOff + x
                val rv = g.r[idx]
                val gv = g.g[idx]
                val bv = g.b[idx]
                val bin = ((rv ushr 4) shl 8) or ((gv ushr 4) shl 4) or (bv ushr 4)
                counts[bin]++
                val mag = max(g.gx[idx], g.gy[idx])
                if (mag >= 6) {
                    nonFlat++
                    if (mag <= 60) smoothGrad++
                }
                val cMax = max(rv, max(gv, bv))
                val cMin = min(rv, min(gv, bv))
                if (cMax - cMin >= 22) chromaPix++
            }
        }

        var topBin = 0
        var topCount = 0
        val minBinPx = max(4, (nPix * 0.0015f).toInt())
        var richBins = 0
        for (i in 0 until 4096) {
            val c = counts[i]
            if (c >= minBinPx) richBins++
            if (c > topCount) {
                topCount = c
                topBin = i
            }
        }

        val mr = (topBin ushr 8) * 16 + 8
        val mg = ((topBin ushr 4) and 15) * 16 + 8
        val mb = (topBin and 15) * 16 + 8
        var modeMatches = 0
        for (y in y0..y1) {
            val rowOff = y * g.sw
            for (x in x0..x1) {
                val idx = rowOff + x
                val dist = abs(g.r[idx] - mr) + abs(g.g[idx] - mg) + abs(g.b[idx] - mb)
                if (dist <= 24) modeMatches++
            }
        }

        val bgModeFrac = modeMatches.toFloat() / nPix
        val smoothGradFrac = smoothGrad.toFloat() / nPix
        val nonFlatFrac = nonFlat.toFloat() / nPix
        val chromaFrac = chromaPix.toFloat() / nPix

        val isImage = (richBins >= 50 && bgModeFrac < 0.45f && smoothGradFrac >= 0.10f) ||
            (richBins >= 22 && smoothGradFrac >= 0.16f && nonFlatFrac >= 0.24f &&
                (bgModeFrac < 0.60f || (bgModeFrac < 0.74f && richBins >= 35 && chromaFrac >= 0.15f)))

        var edgeScore = 0f
        edgeScore += if (y0 > 0) rowStats(g, y0 - 1, x0, x1).uniformFrac else 0.85f
        edgeScore += if (y1 < g.sh - 1) rowStats(g, y1 + 1, x0, x1).uniformFrac else 0.85f
        edgeScore += if (x0 > 0) colStats(g, x0 - 1, y0, y1).uniformFrac else 0.85f
        edgeScore += if (x1 < g.sw - 1) colStats(g, x1 + 1, y0, y1).uniformFrac else 0.85f

        return CandidateScore(x0, y0, x1, y1, richBins, edgeScore, isImage)
    }

    private fun snapHorizontalEdge(bmp: Bitmap, edgeY: Int, fx0: Int, fx1: Int, pad: Int): Int {
        val h = bmp.height
        if (edgeY <= 1 || edgeY >= h - 2) return edgeY
        val trim = max(4, ((fx1 - fx0) * 0.10f).toInt())
        val xa = fx0 + trim
        val xb = fx1 - trim
        if (xb - xa < 12) return edgeY

        val samples = min(64, xb - xa + 1)
        val lo = max(1, edgeY - pad)
        val hi = min(h - 2, edgeY + pad)
        var bestY = edgeY
        var bestG = -1f
        for (yy in lo..hi) {
            var sum = 0L
            for (s in 0 until samples) {
                val x = xa + ((xb - xa) * s) / max(1, samples - 1)
                val c1 = bmp.getPixel(x, yy)
                val c0 = bmp.getPixel(x, yy - 1)
                sum += abs(((c1 ushr 16) and 0xFF) - ((c0 ushr 16) and 0xFF)) +
                    abs(((c1 ushr 8) and 0xFF) - ((c0 ushr 8) and 0xFF)) +
                    abs((c1 and 0xFF) - (c0 and 0xFF))
            }
            val mean = sum.toFloat() / samples
            if (mean > bestG) {
                bestG = mean
                bestY = yy
            }
        }
        return if (bestG >= 18f) bestY else edgeY
    }

    private fun snapVerticalEdge(bmp: Bitmap, edgeX: Int, fy0: Int, fy1: Int, pad: Int): Int {
        val w = bmp.width
        if (edgeX <= 1 || edgeX >= w - 2) return edgeX
        val trim = max(4, ((fy1 - fy0) * 0.10f).toInt())
        val ya = fy0 + trim
        val yb = fy1 - trim
        if (yb - ya < 12) return edgeX

        val samples = min(64, yb - ya + 1)
        val lo = max(1, edgeX - pad)
        val hi = min(w - 2, edgeX + pad)
        var bestX = edgeX
        var bestG = -1f
        for (xx in lo..hi) {
            var sum = 0L
            for (s in 0 until samples) {
                val y = ya + ((yb - ya) * s) / max(1, samples - 1)
                val c1 = bmp.getPixel(xx, y)
                val c0 = bmp.getPixel(xx - 1, y)
                sum += abs(((c1 ushr 16) and 0xFF) - ((c0 ushr 16) and 0xFF)) +
                    abs(((c1 ushr 8) and 0xFF) - ((c0 ushr 8) and 0xFF)) +
                    abs((c1 and 0xFF) - (c0 and 0xFF))
            }
            val mean = sum.toFloat() / samples
            if (mean > bestG) {
                bestG = mean
                bestX = xx
            }
        }
        return if (bestG >= 18f) bestX else edgeX
    }
}
