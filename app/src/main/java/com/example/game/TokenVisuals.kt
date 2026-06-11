package com.example.game

fun getHomePathCell(color: PlayerColor, index: Int): Cell {
    return when(color) {
        PlayerColor.RED -> Cell(index + 1, 7)
        PlayerColor.GREEN -> Cell(7, index + 1)
        PlayerColor.BLUE -> Cell(13 - index, 7)
        PlayerColor.YELLOW -> Cell(7, 13 - index)
    }
}

fun getBaseTokenCell(color: PlayerColor, tokenId: Int): Cell {
    val offsets = listOf(Cell(2, 2), Cell(3, 2), Cell(2, 3), Cell(3, 3))
    val baseAnchor = when(color) {
        PlayerColor.RED -> Cell(0, 0)
        PlayerColor.GREEN -> Cell(9, 0)
        PlayerColor.BLUE -> Cell(9, 9)
        PlayerColor.YELLOW -> Cell(0, 9)
    }
    return Cell(baseAnchor.x + offsets[tokenId].x, baseAnchor.y + offsets[tokenId].y)
}

fun calculateTokenVisuals(tokens: List<Token>): Map<String, Pair<Float, Float>> {
    val map = mutableMapOf<String, Pair<Float, Float>>()
    val cellCounts = mutableMapOf<Pair<Int, Int>, MutableList<Token>>()
    
    for (t in tokens) {
        if (t.state == TokenState.ON_PATH) {
            val cell = PATH_CELLS[t.position]
            cellCounts.getOrPut(cell.x to cell.y) { mutableListOf() }.add(t)
        } else if (t.state == TokenState.ON_HOME_PATH) {
            val cell = getHomePathCell(t.color, t.position)
            cellCounts.getOrPut(cell.x to cell.y) { mutableListOf() }.add(t)
        } else {
            val pair = when(t.state) {
                 TokenState.IN_BASE -> {
                     val c = getBaseTokenCell(t.color, t.id)
                     c.x.toFloat() to c.y.toFloat()
                 }
                 else -> {
                     when(t.color) {
                         PlayerColor.RED -> 6.5f to 7.0f
                         PlayerColor.GREEN -> 7.0f to 6.5f
                         PlayerColor.BLUE -> 7.5f to 7.0f
                         PlayerColor.YELLOW -> 7.0f to 7.5f
                     }
                 }
            }
            map[t.uniqueId()] = pair
        }
    }
    
    for ((cellPos, list) in cellCounts) {
        if (list.size == 1) {
            map[list[0].uniqueId()] = cellPos.first.toFloat() to cellPos.second.toFloat()
        } else {
            val d = 0.25f
            val offsets = listOf(
                -d to -d,
                d to d,
                -d to d,
                d to -d,
                0f to 0f, 
                -d to 0f,
                d to 0f,
                0f to -d
            )
            list.forEachIndexed { idx, t ->
                val off = offsets[idx % offsets.size]
                map[t.uniqueId()] = (cellPos.first.toFloat() + off.first) to (cellPos.second.toFloat() + off.second)
            }
        }
    }
    return map
}
