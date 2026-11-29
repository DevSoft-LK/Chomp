package com.devsoft.chomp.game

class Maze {

    // X = Wall
    // O = Empty path
    // P = Pac-Man starting position
    // b = Blue ghost
    // o = Orange ghost
    // p = Pink ghost
    // r = Red ghost
    // Space = Food

    private val tiles = listOf(
        "XXXXXXXXXXXXXXXXXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X                 X",
        "X XX X XXXXX X XX X",
        "X    X       X    X",
        "XXXX XXXX XXXX XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXrXX X XXXX",
        "O       bpo       O",
        "XXXX X XXXXX X XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXXXX X XXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X  X     P     X  X",
        "XX X X XXXXX X X XX",
        "X    X   X   X    X",
        "X XXXXXX X XXXXXX X",
        "X                 X",
        "XXXXXXXXXXXXXXXXXXX"
    )

    val rowCount: Int
        get() = tiles.size

    val columnCount: Int
        get() = tiles.first().length

    fun tileAt(row: Int, column: Int): Char {
        return tiles[row][column]
    }

    fun isWall(row: Int, column: Int): Boolean {
        // Treat positions outside the maze as walls.
        if (row !in 0 until rowCount ||
            column !in 0 until columnCount
        ) {
            return true
        }

        return tileAt(row, column) == 'X'
    }

    fun findTile(target: Char): GridPosition? {
        for (row in 0 until rowCount) {
            for (column in 0 until columnCount) {
                if (tileAt(row, column) == target) {
                    return GridPosition(row, column)
                }
            }
        }

        return null
    }

    fun tunnelDestination(
        position: GridPosition,
        direction: Direction
    ): GridPosition? {

        if (position.row != 9) return null

        return when {
            direction == Direction.LEFT && position.column == 0 ->
                GridPosition(9, columnCount - 1)

            direction == Direction.RIGHT && position.column == columnCount - 1 ->
                GridPosition(9, 0)

            else -> null
        }
    }

    init {
        require(tiles.all { it.length == columnCount }) {
            "All maze rows must have the same length."
        }
    }
}