package com.devsoft.chomp.game

class FoodManager(private val maze: Maze) {

    private val foodPositions = mutableSetOf<GridPosition>()

    init {
        for (row in 0 until maze.rowCount) {
            for (column in 0 until maze.columnCount) {

                if (maze.tileAt(row, column) == ' ') {
                    foodPositions.add(GridPosition(row, column))
                }
            }
        }
    }

    fun collect(position: GridPosition): Boolean {
        return foodPositions.remove(position)
    }

    fun hasFood(position: GridPosition): Boolean {
        return position in foodPositions
    }

    fun remainingFood(): Int {
        return foodPositions.size
    }
}
