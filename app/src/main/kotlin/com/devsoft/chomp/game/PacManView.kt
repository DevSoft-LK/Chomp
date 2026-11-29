package com.devsoft.chomp.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.min

import com.devsoft.chomp.R

class PacManView(context: Context) : View(context) {

    private val maze = Maze()

    private var pacmanPosition = maze.findTile('P')
        ?: error("Pac-Man starting position not found")

    private var currentDirection = Direction.RIGHT
    private var requestedDirection = Direction.RIGHT

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isFilterBitmap = true
    }

    // Load game sprites from drawable-nodpi.
    private val pacmanUpBitmap = loadSprite(R.drawable.pacman_up)
    private val pacmanDownBitmap = loadSprite(R.drawable.pacman_down)
    private val pacmanLeftBitmap = loadSprite(R.drawable.pacman_left)
    private val pacmanRightBitmap = loadSprite(R.drawable.pacman_right)

    private val pacmanBitmap: Bitmap
        get() = when (currentDirection) {
            Direction.UP -> pacmanUpBitmap
            Direction.DOWN -> pacmanDownBitmap
            Direction.LEFT -> pacmanLeftBitmap
            Direction.RIGHT -> pacmanRightBitmap
        }

    private val blueGhostBitmap = loadSprite(R.drawable.blue_ghost)
    private val orangeGhostBitmap = loadSprite(R.drawable.orange_ghost)
    private val pinkGhostBitmap = loadSprite(R.drawable.pink_ghost)
    private val redGhostBitmap = loadSprite(R.drawable.red_ghost)

    // Load additional sprites for later gameplay.
    private val scaredGhostBitmap = loadSprite(R.drawable.scared_ghost)
    private val powerFoodBitmap = loadSprite(R.drawable.power_food)
    private val cherryBitmap = loadSprite(R.drawable.cherry)
    private val cherry2Bitmap = loadSprite(R.drawable.cherry2)

    private fun loadSprite(resourceId: Int): Bitmap {
        return BitmapFactory.decodeResource(resources, resourceId)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(Color.BLACK)

        // Calculate the size of each tile.
        val tileSize = min(
            width.toFloat() / maze.columnCount,
            height.toFloat() / maze.rowCount
        )

        if (tileSize <= 0f) return

        // Center the maze inside the screen.
        val boardWidth = tileSize * maze.columnCount
        val boardHeight = tileSize * maze.rowCount

        val offsetX = (width - boardWidth) / 2f
        val offsetY = (height - boardHeight) / 2f

        // Draw every tile.
        for (row in 0 until maze.rowCount) {
            for (column in 0 until maze.columnCount) {

                val tile = maze.tileAt(row, column)

                val left = offsetX + column * tileSize
                val top = offsetY + row * tileSize

                val destination = RectF(
                    left,
                    top,
                    left + tileSize,
                    top + tileSize
                )

                when (tile) {

                    'X' -> {
                        paint.color = Color.rgb(35, 75, 230)

                        val inset = tileSize * 0.07f

                        canvas.drawRoundRect(
                            RectF(
                                left + inset,
                                top + inset,
                                left + tileSize - inset,
                                top + tileSize - inset
                            ),
                            tileSize * 0.18f,
                            tileSize * 0.18f,
                            paint
                        )
                    }

                    ' ' -> {
                        paint.color = Color.WHITE

                        canvas.drawCircle(
                            left + tileSize / 2f,
                            top + tileSize / 2f,
                            tileSize * 0.07f,
                            paint
                        )
                    }

                    'b' -> {
                        drawSprite(canvas, blueGhostBitmap, destination)
                    }

                    'o' -> {
                        drawSprite(canvas, orangeGhostBitmap, destination)
                    }

                    'p' -> {
                        drawSprite(canvas, pinkGhostBitmap, destination)
                    }

                    'r' -> {
                        drawSprite(canvas, redGhostBitmap, destination)
                    }
                }
            }
        }

        val pacmanLeft = offsetX + pacmanPosition.column * tileSize
        val pacmanTop = offsetY + pacmanPosition.row * tileSize

        val pacmanDestination = RectF(
            pacmanLeft,
            pacmanTop,
            pacmanLeft + tileSize,
            pacmanTop + tileSize
        )

        drawSprite(canvas, pacmanBitmap, pacmanDestination)
    }

    private fun movePacMan(direction: Direction) {
        val nextPosition = when (direction) {
            Direction.UP -> GridPosition(
                pacmanPosition.row - 1,
                pacmanPosition.column
            )

            Direction.DOWN -> GridPosition(
                pacmanPosition.row + 1,
                pacmanPosition.column
            )

            Direction.LEFT -> GridPosition(
                pacmanPosition.row,
                pacmanPosition.column - 1
            )

            Direction.RIGHT -> GridPosition(
                pacmanPosition.row,
                pacmanPosition.column + 1
            )
        }

        if (!maze.isWall(nextPosition.row, nextPosition.column)) {
            pacmanPosition = nextPosition
            currentDirection = direction
            invalidate()
        }
    }

    fun changeDirection(direction: Direction) {
        requestedDirection = direction
        movePacMan(direction)
    }

    private fun drawSprite(
        canvas: Canvas,
        bitmap: Bitmap,
        destination: RectF
    ) {
        canvas.drawBitmap(
            bitmap,
            null,
            destination,
            paint
        )
    }
}
