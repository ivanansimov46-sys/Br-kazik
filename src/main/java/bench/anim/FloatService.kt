package bench.anim

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.*

class FloatService : Service() {
    private lateinit var windowManager: WindowManager
    private lateinit var floatView: View
    private var isWaitingForTimer = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showOverlay()
    }

    private fun showOverlay() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 100
        params.y = 200

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            
            val gradient = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF2C3E50.toInt(), 0xFF3498DB.toInt())
            )
            gradient.cornerRadius = 40f
            background = gradient
            elevation = 20f
        }

        val title = TextView(this).apply {
            text = "BENCH CONTROL"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 20)
        }

        val statusTv = TextView(this).apply {
            text = "Ожидание..."
            setTextColor(Color.LTGRAY)
            textSize = 14f
            setPadding(0, 0, 0, 20)
        }

        val btnStart = Button(this).apply {
            text = "СТАРТ"
            setBackgroundColor(0xFF27AE60.toInt())
            setTextColor(Color.WHITE)
            setOnClickListener {
                isWaitingForTimer = true
                statusTv.text = "Жду таймер игры..."
                AnimService.pendingSchedule = listOf(Schedule(1, 1))
            }
        }

        val btnStop = Button(this).apply {
            text = "СТОП"
            setBackgroundColor(0xFFE74C3C.toInt())
            setTextColor(Color.WHITE)
            setOnClickListener {
                isWaitingForTimer = false
                statusTv.text = "Остановлено"
                AnimService.pendingSchedule = emptyList()
            }
        }

        val btnHide = Button(this).apply {
            text = "СКРЫТЬ"
            setBackgroundColor(0xFF95A5A6.toInt())
            setTextColor(Color.WHITE)
            setOnClickListener { stopSelf() }
        }

        container.addView(title)
        container.addView(statusTv)
        container.addView(btnStart)
        container.addView(btnStop)
        container.addView(btnHide)
        
        floatView = container

        floatView.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(floatView, params)
                        return true
                    }
                }
                return false
            }
        })

        windowManager.addView(floatView, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::floatView.isInitialized) {
            windowManager.removeView(floatView)
        }
    }
}
