package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

val RedBoard = Color(0xFFE53935)
val GreenBoard = Color(0xFF43A047)
val BlueBoard = Color(0xFF1E88E5)
val YellowBoard = Color(0xFFFFB300)

fun PlayerColor.toColor() = when(this) {
    PlayerColor.RED -> RedBoard
    PlayerColor.GREEN -> GreenBoard
    PlayerColor.BLUE -> BlueBoard
    PlayerColor.YELLOW -> YellowBoard
}

@Composable
fun LudoBoardBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.aspectRatio(1f)) {
        val cellSize = size.width / 15f
        
        fun drawBase(color: Color, startX: Float, startY: Float) {
            drawRect(color = color, topLeft = Offset(startX * cellSize, startY * cellSize), size = Size(6 * cellSize, 6 * cellSize))
            drawRect(color = Color.White, topLeft = Offset((startX + 1f) * cellSize, (startY + 1f) * cellSize), size = Size(4 * cellSize, 4 * cellSize))
            val offsets = listOf(Offset(2f, 2f), Offset(3f, 2f), Offset(2f, 3f), Offset(3f, 3f))
            for (off in offsets) {
                drawCircle(color = color, radius = cellSize * 0.4f, center = Offset((startX + off.x + 0.5f) * cellSize, (startY + off.y + 0.5f) * cellSize))
                drawCircle(color = Color.White, radius = cellSize * 0.3f, center = Offset((startX + off.x + 0.5f) * cellSize, (startY + off.y + 0.5f) * cellSize))
            }
        }
        
        drawBase(RedBoard, 0f, 0f)
        drawBase(GreenBoard, 9f, 0f)
        drawBase(BlueBoard, 9f, 9f)
        drawBase(YellowBoard, 0f, 9f)
        
        val centerPath = Path()
        centerPath.moveTo(6f * cellSize, 6f * cellSize)
        centerPath.lineTo(9f * cellSize, 6f * cellSize)
        centerPath.lineTo(7.5f * cellSize, 7.5f * cellSize)
        centerPath.close()
        drawPath(centerPath, GreenBoard)
        
        centerPath.reset()
        centerPath.moveTo(9f * cellSize, 6f * cellSize)
        centerPath.lineTo(9f * cellSize, 9f * cellSize)
        centerPath.lineTo(7.5f * cellSize, 7.5f * cellSize)
        centerPath.close()
        drawPath(centerPath, BlueBoard)
        
        centerPath.reset()
        centerPath.moveTo(9f * cellSize, 9f * cellSize)
        centerPath.lineTo(6f * cellSize, 9f * cellSize)
        centerPath.lineTo(7.5f * cellSize, 7.5f * cellSize)
        centerPath.close()
        drawPath(centerPath, YellowBoard)
        
        centerPath.reset()
        centerPath.moveTo(6f * cellSize, 9f * cellSize)
        centerPath.lineTo(6f * cellSize, 6f * cellSize)
        centerPath.lineTo(7.5f * cellSize, 7.5f * cellSize)
        centerPath.close()
        drawPath(centerPath, RedBoard)
        
        drawRect(color = Color.LightGray, style = Stroke(width = 2f)) // outline
        
        for (i in 1..5) {
            drawRect(color = RedBoard, topLeft = Offset(i * cellSize, 7 * cellSize), size = Size(cellSize, cellSize))
            drawRect(color = GreenBoard, topLeft = Offset(7 * cellSize, i * cellSize), size = Size(cellSize, cellSize))
            drawRect(color = BlueBoard, topLeft = Offset((14 - i) * cellSize, 7 * cellSize), size = Size(cellSize, cellSize))
            drawRect(color = YellowBoard, topLeft = Offset(7 * cellSize, (14 - i) * cellSize), size = Size(cellSize, cellSize))
        }
        
        drawRect(color = RedBoard, topLeft = Offset(1 * cellSize, 6 * cellSize), size = Size(cellSize, cellSize))
        drawRect(color = GreenBoard, topLeft = Offset(8 * cellSize, 1 * cellSize), size = Size(cellSize, cellSize))
        drawRect(color = BlueBoard, topLeft = Offset(13 * cellSize, 8 * cellSize), size = Size(cellSize, cellSize))
        drawRect(color = YellowBoard, topLeft = Offset(6 * cellSize, 13 * cellSize), size = Size(cellSize, cellSize))
        
        val safeCells = listOf(Cell(6,2), Cell(12,6), Cell(8,12), Cell(2,8))
        for (cell in safeCells) {
            drawRect(color = Color.LightGray, topLeft = Offset(cell.x * cellSize, cell.y * cellSize), size = Size(cellSize, cellSize))
            val path = Path()
            val startX = cell.x * cellSize
            val startY = cell.y * cellSize
            // simple safe marker
            drawCircle(color = Color.Gray.copy(alpha = 0.5f), radius = cellSize * 0.3f, center = Offset(startX + cellSize*0.5f, startY + cellSize*0.5f))
        }
        
        val stroke = Stroke(width = 2f)
        val linePaint = Color.Black
        
        for (i in 0..5) {
            for (j in 6..8) {
                drawRect(color = linePaint, topLeft = Offset(i * cellSize, j * cellSize), size = Size(cellSize, cellSize), style = stroke)
            }
        }
        for (i in 9..14) {
            for (j in 6..8) {
                drawRect(color = linePaint, topLeft = Offset(i * cellSize, j * cellSize), size = Size(cellSize, cellSize), style = stroke)
            }
        }
        for (i in 6..8) {
            for (j in 0..5) {
                drawRect(color = linePaint, topLeft = Offset(i * cellSize, j * cellSize), size = Size(cellSize, cellSize), style = stroke)
            }
        }
        for (i in 6..8) {
            for (j in 9..14) {
                drawRect(color = linePaint, topLeft = Offset(i * cellSize, j * cellSize), size = Size(cellSize, cellSize), style = stroke)
            }
        }
    }
}
