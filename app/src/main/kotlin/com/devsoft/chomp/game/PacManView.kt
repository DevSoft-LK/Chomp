package com.devsoft.chomp.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import com.devsoft.chomp.R
import kotlin.math.abs
import kotlin.math.min

class PacManView(context: Context) : View(context) {

    // --------------------------------------------------
    // Constants
    // --------------------------------------------------

    private companion object {
        const val MOVE_INTERVAL_MS = 180L
        const val SWIPE_THRESHOLD = 40f
    }

    // --------------------------------------------------
    // Game components
    // --------------------------------------------------

    private val maze = Maze()
    private val pacMan = PacManMovement(maze)
    private val foodManager = FoodManager(maze)
    private val scoreManager = ScoreManager()

    // --------------------------------------------------
    // Touch input
    // --------------------------------------------------

    private var touchStartX = 0f
    private var touchStartY = 0f

    // --------------------------------------------------
    // Drawing
    // --------------------------------------------------

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isFilterBitmap = true
    }

    // Pac-Man sprites
    private val pacmanUpBitmap = loadSprite(R.drawable.pacman_up)
    private val pacmanDownBitmap = loadSprite(R.drawable.pacman_down)
    private val pacmanLeftBitmap = loadSprite(R.drawable.pacman_left)
    private val pacmanRightBitmap = loadSprite(R.drawable.pacman_right)

    // Ghost sprites
    private val blueGhostBitmap = loadSprite(R.drawable.blue_ghost)
    private val orangeGhostBitmap = loadSprite(R.drawable.orange_ghost)
    private val pinkGhostBitmap = loadSprite(R.drawable.pink_ghost)
    private val redGhostBitmap = loadSprite(R.drawable.red_ghost)

    // Additional gameplay sprites
    private val scaredGhostBitmap = loadSprite(R.drawable.scared_ghost)
    private val powerFoodBitmap = loadSprite(R.drawable.power_food)
    private val cherryBitmap = loadSprite(R.drawable.cherry)
    private val cherry2Bitmap = loadSprite(R.drawable.cherry2)

    // --------------------------------------------------
    // Game loop
    // --------------------------------------------------

    private val gameLoop = object : Runnable {
        override fun run() {
            pacMan.update()

            val foodCollected = foodManager.collect(pacMan.position)

            if (foodCollected) {
                scoreManager.addPoints(10)
            }

            // Collect power food
            val powerFoodCollected = foodManager.collectPowerFood(pacMan.position)

            if (powerFoodCollected) {
                scoreManager.addPoints(50)
            }

            invalidate()
            postDelayed(this, MOVE_INTERVAL_MS)
        }
    }

    // --------------------------------------------------
    // Sprite helpers
    // --------------------------------------------------

    private fun loadSprite(resourceId: Int): Bitmap {
        return BitmapFactory.decodeResource(resources, resourceId)
    }

    private fun drawSprite(
        canvas: Canvas,
        bitmap: Bitmap,
        destination: RectF
    ) {
        canvas.drawBitmap(bitmap, null, destination, paint)
    }

    // --------------------------------------------------
    // Maze rendering
    // --------------------------------------------------

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(Color.BLACK)

        val tileSize = min(
            width.toFloat() / maze.columnCount,
            height.toFloat() / maze.rowCount
        )

        if (tileSize <= 0f) return

        val boardWidth = tileSize * maze.columnCount
        val boardHeight = tileSize * maze.rowCount

        val offsetX = (width - boardWidth) / 2f

        val scoreAreaHeight = 60f
        val offsetY = scoreAreaHeight +
                (height - scoreAreaHeight - boardHeight) / 2f

        paint.color = Color.WHITE
        paint.textSize = 40f
        paint.textAlign = Paint.Align.CENTER

        canvas.drawText(
            "SCORE: ${scoreManager.score}",
            width / 2f,
            offsetY - 15f,
            paint
        )

        // Draw maze tiles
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
                        val foodPosition = GridPosition(row, column)

                        if (foodManager.hasFood(foodPosition)) {
                            paint.color = Color.WHITE

                            canvas.drawCircle(
                                left + tileSize / 2f,
                                top + tileSize / 2f,
                                tileSize * 0.07f,
                                paint
                            )
                        }
                    }

                    'b' -> drawSprite(
                        canvas, blueGhostBitmap, destination
                    )

                    'o' -> drawSprite(
                        canvas, orangeGhostBitmap, destination
                    )

                    'p' -> drawSprite(
                        canvas, pinkGhostBitmap, destination
                    )

                    'r' -> drawSprite(
                        canvas, redGhostBitmap, destination
                    )

                    '*' -> {
                        val foodPosition = GridPosition(row, column)

                        if (foodManager.hasPowerFood(foodPosition)) {
                            val centerX = destination.centerX()
                            val centerY = destination.centerY()

                            val powerFoodSize = tileSize * 0.4f

                            val powerDestination = RectF(
                                centerX - powerFoodSize,
                                centerY - powerFoodSize,
                                centerX + powerFoodSize,
                                centerY + powerFoodSize
                            )

                            drawSprite(canvas, powerFoodBitmap, powerDestination)
                        }
                    }
                }
            }
        }

        // Draw Pac-Man
        val position = pacMan.position

        val pacmanLeft = offsetX + position.column * tileSize
        val pacmanTop = offsetY + position.row * tileSize

        val pacmanDestination = RectF(
            pacmanLeft,
            pacmanTop,
            pacmanLeft + tileSize,
            pacmanTop + tileSize
        )

        val pacmanBitmap = when (pacMan.currentDirection) {
            Direction.UP -> pacmanUpBitmap
            Direction.DOWN -> pacmanDownBitmap
            Direction.LEFT -> pacmanLeftBitmap
            Direction.RIGHT -> pacmanRightBitmap
        }

        drawSprite(canvas, pacmanBitmap, pacmanDestination)
    }

    // --------------------------------------------------
    // Swipe controls
    // --------------------------------------------------

    override fun onTouchEvent(event: MotionEvent): Boolean {

        when (event.action) {

            MotionEvent.ACTION_DOWN -> {
                touchStartX = event.x
                touchStartY = event.y
                return true
            }

            MotionEvent.ACTION_UP -> {

                val deltaX = event.x - touchStartX
                val deltaY = event.y - touchStartY

                if (abs(deltaX) > abs(deltaY)) {

                    // Horizontal swipe
                    if (abs(deltaX) > SWIPE_THRESHOLD) {

                        if (deltaX > 0) {
                            pacMan.changeDirection(Direction.RIGHT)
                        } else {
                            pacMan.changeDirection(Direction.LEFT)
                        }
                    }

                } else {

                    // Vertical swipe
                    if (abs(deltaY) > SWIPE_THRESHOLD) {

                        if (deltaY > 0) {
                            pacMan.changeDirection(Direction.DOWN)
                        } else {
                            pacMan.changeDirection(Direction.UP)
                        }
                    }
                }

                performClick()
                return true
            }
        }

        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    // --------------------------------------------------
    // View lifecycle
    // --------------------------------------------------

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        removeCallbacks(gameLoop)
        postDelayed(gameLoop, MOVE_INTERVAL_MS)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(gameLoop)
        super.onDetachedFromWindow()
    }
}
