package ua.education.eventplatform.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun QrCodeMatrix(
    data: String,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    foregroundColor: Color = Color.Black,
    backgroundColor: Color = Color.White
) {
    val gridSize = 21
    val matrix = remember(data) { buildMatrix(data, gridSize) }

    Box(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val cellSize = this.size.width / gridSize
            for (row in 0 until gridSize) {
                for (col in 0 until gridSize) {
                    if (matrix[row][col]) {
                        drawRect(
                            color = foregroundColor,
                            topLeft = Offset(col * cellSize, row * cellSize),
                            size = Size(cellSize + 0.5f, cellSize + 0.5f)
                        )
                    }
                }
            }
        }
    }
}

private fun buildMatrix(data: String, n: Int): Array<BooleanArray> {
    val grid = Array(n) { BooleanArray(n) }
    val reserved = Array(n) { BooleanArray(n) }

    fun placeFinder(top: Int, left: Int) {
        for (r in -1..7) {
            for (c in -1..7) {
                val rr = top + r
                val cc = left + c
                if (rr !in 0 until n || cc !in 0 until n) continue
                reserved[rr][cc] = true
                val inOuter = r in 0..6 && c in 0..6
                val onOuterBorder = r == 0 || r == 6 || c == 0 || c == 6
                val inInner = r in 2..4 && c in 2..4
                grid[rr][cc] = inOuter && (onOuterBorder || inInner)
            }
        }
    }

    placeFinder(0, 0)
    placeFinder(0, n - 7)
    placeFinder(n - 7, 0)

    // Timing patterns
    for (i in 8 until n - 8) {
        reserved[6][i] = true
        grid[6][i] = i % 2 == 0
        reserved[i][6] = true
        grid[i][6] = i % 2 == 0
    }

    // Deterministic FNV-1a / xorshift bit stream from data
    var state = 0x811C9DC5uL
    val bytes = data.encodeToByteArray()
    for (b in bytes) {
        state = state xor (b.toUByte().toULong())
        state *= 0x01000193uL
    }
    if (state == 0uL) state = 0xCAFEBABEuL

    fun nextBit(): Boolean {
        state = state xor (state shl 13)
        state = state xor (state shr 7)
        state = state xor (state shl 17)
        return (state and 1uL) == 1uL
    }

    for (row in 0 until n) {
        for (col in 0 until n) {
            if (!reserved[row][col]) {
                grid[row][col] = nextBit()
            }
        }
    }
    return grid
}
