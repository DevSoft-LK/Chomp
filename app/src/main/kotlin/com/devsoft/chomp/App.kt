package com.devsoft.chomp

import android.app.Activity
import android.os.Bundle
import com.devsoft.chomp.game.PacManView

class App : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(PacManView(this))
    }
}
