package com.custom.polishoffset

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.InputDevice
import android.view.MotionEvent
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.roundToInt
import kotlin.math.sqrt

class MainActivity : Activity() {
    private var x = -37
    private var z = -61
    private var offset = 239
    private var current = "x"

    private lateinit var xBox: LinearLayout
    private lateinit var zBox: LinearLayout
    private lateinit var offsetBox: LinearLayout

    private lateinit var xVal: TextView
    private lateinit var zVal: TextView
    private lateinit var offsetVal: TextView
    private lateinit var x1Val: TextView
    private lateinit var z1Val: TextView
    private lateinit var editingText: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var isHolding = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(36, 22, 36, 22)
            gravity = Gravity.CENTER_HORIZONTAL
            isFocusable = true
            isFocusableInTouchMode = true
        }

        val title = TextView(this).apply {
            text = "拋光補正"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#FF9C2F"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 8)
        }
        root.addView(title)

        val xzRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
        }

        xVal = createBigValueText("-37", Color.WHITE, 22f)
        xBox = createFieldCard("X", "#777777", xVal).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                rightMargin = 6
            }
            setOnClickListener { selectField("x") }
        }

        zVal = createBigValueText("-61", Color.WHITE, 22f)
        zBox = createFieldCard("Z", "#777777", zVal).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                leftMargin = 6
            }
            setOnClickListener { selectField("z") }
        }

        xzRow.addView(xBox)
        xzRow.addView(zBox)
        root.addView(xzRow)

        offsetVal = createBigValueText("239", Color.WHITE, 24f)
        offsetBox = createFieldCard("OFFSET", "#FF9C2F", offsetVal).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
            setOnClickListener { selectField("offset") }
        }
        root.addView(offsetBox)

        x1Val = createBigValueText("-161", Color.parseColor("#63FF63"), 22f)
        z1Val = createBigValueText("-265", Color.parseColor("#63FF63"), 22f)

        val resRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 10 }
        }
        resRow.addView(createResultMiniCard("X1", x1Val).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                rightMargin = 6
            }
        })
        resRow.addView(createResultMiniCard("Z1", z1Val).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                leftMargin = 6
            }
        })
        root.addView(resRow)

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val minusBtn = createActionBtn("−", -1).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                rightMargin = 8
            }
        }
        val plusBtn = createActionBtn("+", 1).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                leftMargin = 8
            }
        }
        btnRow.addView(minusBtn)
        btnRow.addView(plusBtn)
        root.addView(btnRow)

        editingText = TextView(this).apply {
            text = "編輯：X"
            textSize = 10f
            setTextColor(Color.parseColor("#1E90FF"))
            gravity = Gravity.CENTER
            setPadding(0, 6, 0, 0)
        }
        root.addView(editingText)

        setContentView(root)
        root.requestFocus()
        selectField("x")
        updateUI()
    }

    private fun createBigValueText(initText: String, color: Int, sizeSp: Float): TextView {
        return TextView(this).apply {
            text = initText
            textSize = sizeSp
            setTypeface(null, Typeface.BOLD)
            setTextColor(color)
            gravity = Gravity.CENTER
        }
    }

    private fun createFieldCard(labelStr: String, labelColor: String, valView: TextView): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(8, 6, 8, 6)
            val lbl = TextView(context).apply {
                text = labelStr
                textSize = 9f
                setTextColor(Color.parseColor(labelColor))
                gravity = Gravity.CENTER
            }
            addView(lbl)
            addView(valView)
        }
    }

    private fun createResultMiniCard(nameStr: String, valView: TextView): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(10, 6, 10, 6)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#101010"))
                cornerRadius = 24f
            }
            val lbl = TextView(context).apply {
                text = "$nameStr "
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#AAAAAA"))
            }
            addView(lbl)
            addView(valView)
        }
    }

    private fun createActionBtn(symbol: String, delta: Int): TextView {
        return TextView(this).apply {
            text = symbol
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#2B2B2B"))
                cornerRadius = 36f
            }

            val repeatRunnable = object : Runnable {
                override fun run() {
                    if (isHolding) {
                        addValue(delta * 10)
                        handler.postDelayed(this, 70)
                    }
                }
            }

            val holdRunnable = Runnable {
                isHolding = true
                handler.post(repeatRunnable)
            }

            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        isHolding = false
                        v.alpha = 0.7f
                        handler.postDelayed(holdRunnable, 450)
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.alpha = 1.0f
                        handler.removeCallbacks(holdRunnable)
                        handler.removeCallbacks(repeatRunnable)
                        if (!isHolding) {
                            addValue(delta)
                        }
                        isHolding = false
                        true
                    }
                    else -> false
                }
            }
        }
    }

    private fun makeCardBg(bgHex: String, active: Boolean): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(bgHex))
            cornerRadius = 28f
            if (active) {
                setStroke(4, Color.parseColor("#1E90FF"))
            }
        }
    }

    private fun selectField(name: String) {
        current = name
        xBox.background = makeCardBg("#141414", name == "x")
        zBox.background = makeCardBg("#141414", name == "z")
        offsetBox.background = makeCardBg("#1A1A1A", name == "offset")
        editingText.text = "編輯：${name.uppercase()}"
    }

    private fun addValue(v: Int) {
        when (current) {
            "x" -> x += v
            "z" -> z += v
            "offset" -> offset += v
        }
        updateUI()
    }

    private fun updateUI() {
        xVal.text = x.toString()
        zVal.text = z.toString()
        offsetVal.text = offset.toString()

        val r = sqrt((x * x + z * z).toDouble())
        if (r == 0.0) {
            x1Val.text = "0"
            z1Val.text = "0"
            return
        }
        val scale = (r + offset) / r
        x1Val.text = (x * scale).roundToInt().toString()
z1Val.text = (z * scale).roundToInt().toString()
}
override fun onGenericMotionEvent(event: MotionEvent): Boolean {
if (event.action == MotionEvent.ACTION_SCROLL &&
event.isFromSource(InputDevice.SOURCE_ROTARY_ENCODER)
) {
val delta = -event.getAxisValue(MotionEvent.AXIS_SCROLL)
val steps = delta.roundToInt()
if (steps != 0) {
addValue(steps)
}
return true
}
return super.onGenericMotionEvent(event)
}
}
