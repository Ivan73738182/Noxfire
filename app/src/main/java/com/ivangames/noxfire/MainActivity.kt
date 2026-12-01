package com.ivangames.noxfire

import android.app.Activity
import android.os.Bundle
import android.view.View

/** Одна активность: экраны переключаются через setContentView. */
class MainActivity : Activity() {
    private var mode: Mode? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showMenu()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideBars()
    }

    private fun hideBars() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }

    private fun showMenu() {
        setContentView(
            MenuScreen(
                this,
                mode,
                { showModes() },
                { setContentView(ShopScreen(this) { showMenu() }) },
                { setContentView(SettingsScreen(this) { showMenu() }) },
                { m -> startLoading(m) }
            )
        )
    }

    private fun showModes() {
        setContentView(ModeScreen(this, mode, { showMenu() }) { m ->
            mode = m
            showMenu()
        })
    }

    private fun startLoading(m: Mode) {
        setContentView(LoadingScreen(this, m) { map ->
            setContentView(GameScreen(this, m, map) { showMenu() })
        })
    }
}
