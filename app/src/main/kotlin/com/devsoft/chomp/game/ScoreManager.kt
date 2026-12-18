package com.devsoft.chomp.game

class ScoreManager {

    var score: Int = 0
        private set

    fun addPoints(points: Int) {
        score += points
    }

    fun reset() {
        score = 0
    }
}