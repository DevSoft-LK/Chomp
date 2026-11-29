
package com.devsoft.chomp.game

class PacManMovement(
    private val maze: Maze
) {

    var position: GridPosition = maze.findTile('P')
        ?: error("Pac-Man starting position not found")
        private set

    var currentDirection = Direction.RIGHT
        private set

    private var requestedDirection = Direction.RIGHT

    fun changeDirection(direction: Direction) {
        requestedDirection = direction
    }

    fun update() {

        if (canMove(requestedDirection)) {
            move(requestedDirection)
            currentDirection = requestedDirection

        } else if (canMove(currentDirection)) {
            move(currentDirection)
        }
    }

    private fun canMove(direction: Direction): Boolean {
        val tunnelPosition = maze.tunnelDestination(position, direction)

        if (tunnelPosition != null) {
            return !maze.isWall(tunnelPosition.row, tunnelPosition.column)
        }

        val next = nextPosition(direction)

        return !maze.isWall(next.row, next.column)
    }

    private fun move(direction: Direction) {
        val tunnelPosition = maze.tunnelDestination(position, direction)

        position = tunnelPosition ?: nextPosition(direction)
    }

    private fun nextPosition(direction: Direction): GridPosition {
        return when (direction) {

            Direction.UP -> GridPosition(
                position.row - 1,
                position.column
            )

            Direction.DOWN -> GridPosition(
                position.row + 1,
                position.column
            )

            Direction.LEFT -> GridPosition(
                position.row,
                position.column - 1
            )

            Direction.RIGHT -> GridPosition(
                position.row,
                position.column + 1
            )
        }
    }
}
