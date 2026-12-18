package com.devsoft.chomp.game

class FoodManager(private val maze: Maze) {

    private val foodPositions = mutableSetOf<GridPosition>()
    private val powerFoodPositions = mutableSetOf<GridPosition>()

    init {
        for (row in 0 until maze.rowCount) {
            for (column in 0 until maze.columnCount) {

                val position = GridPosition(row, column)

                when (maze.tileAt(row, column)) {
                    ' ' -> foodPositions.add(position)
                    '*' -> powerFoodPositions.add(position)
                }
            }
        }
    }

    fun collect(position: GridPosition): Boolean {
        return foodPositions.remove(position)
    }

    fun collectPowerFood(position: GridPosition): Boolean {
        return powerFoodPositions.remove(position)
    }

    fun hasFood(position: GridPosition): Boolean {
        return position in foodPositions
    }

    fun hasPowerFood(position: GridPosition): Boolean {
        return position in powerFoodPositions
    }

    fun remainingFood(): Int {
        return foodPositions.size
    }

    fun remainingPowerFood(): Int {
        return powerFoodPositions.size
    }
}
