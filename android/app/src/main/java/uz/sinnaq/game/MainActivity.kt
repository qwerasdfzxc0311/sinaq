package uz.sinnaq.game
import android.app.Activity
import android.content.pm.ActivityInfo
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout

class MainActivity : Activity() {
    private lateinit var gameSurface: GameSurface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        hideSystemUi()
        GameSettings.load(applicationContext)
        val input=GameInput()
        gameSurface=GameSurface(this,input)
        val root=FrameLayout(this)
        root.addView(gameSurface,FrameLayout.LayoutParams(-1,-1))
        root.addView(HudOverlay(this,input),FrameLayout.LayoutParams(-1,-1))
        setContentView(root)
    }
    private fun hideSystemUi() {
        window.decorView.systemUiVisibility=(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
    }
    override fun onResume() { super.onResume(); if (::gameSurface.isInitialized) gameSurface.onResume(); hideSystemUi() }
    override fun onPause() { if (::gameSurface.isInitialized) { if(GameSettings.autoSaveEnabled) gameSurface.saveNow(); gameSurface.onPause() }; super.onPause() }
}
private class GameSurface(activity: Activity, private val input: GameInput) : GLSurfaceView(activity) {
    private val renderer=GameRenderer(activity.applicationContext,input)
    init { setEGLContextClientVersion(3); preserveEGLContextOnPause=true; setRenderer(renderer); renderMode=RENDERMODE_CONTINUOUSLY; isFocusable=true }
    fun saveNow() { queueEvent { renderer.saveNow() } }
    override fun onTouchEvent(event: android.view.MotionEvent): Boolean = input.onTouchEvent(event,width,height)
}
