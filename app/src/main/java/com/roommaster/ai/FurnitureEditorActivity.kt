package com.roommaster.ai

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

class FurnitureEditorActivity : Activity() {
    private lateinit var canvasView: FurnitureCanvasView
    private lateinit var imageFile: File
    private lateinit var saveFile: File
    private lateinit var hint: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val path = intent.getStringExtra("image_path")
        if (path.isNullOrBlank()) { finish(); return }
        imageFile = File(path)
        if (!imageFile.exists()) { Toast.makeText(this, "Լուսանկարը չի գտնվել։", Toast.LENGTH_LONG).show(); finish(); return }
        saveFile = File(filesDir, "furniture-layouts/${imageFile.name.hashCode()}.json")
        val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
        if (bitmap == null) { Toast.makeText(this, "Չհաջողվեց բացել լուսանկարը։", Toast.LENGTH_LONG).show(); finish(); return }

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12, 12, 12, 12) }
        root.addView(TextView(this).apply {
            text = "ԿԱՀՈՒՅՔԻ ԽՄԲԱԳՐԻՉ\nՆշեք առարկան և տեղափոխեք այն լուսանկարի վրա։ Բնօրինակ լուսանկարը չի փոփոխվում։"
            textSize = 16f
        })
        canvasView = FurnitureCanvasView(bitmap)
        root.addView(canvasView, LinearLayout.LayoutParams(-1, 0, 1f))
        hint = TextView(this).apply { text = "Ընտրված առարկա չկա"; textSize = 13f }
        root.addView(hint)
        val row1 = LinearLayout(this)
        addButton(row1, "＋ Ավելացնել") { chooseFurniture() }
        addButton(row1, "− Հեռացնել") { canvasView.removeSelected(); updateHint() }
        root.addView(row1)
        val row2 = LinearLayout(this)
        addButton(row2, "Փոքրացնել") { canvasView.resizeSelected(0.9f); updateHint() }
        addButton(row2, "Մեծացնել") { canvasView.resizeSelected(1.1f); updateHint() }
        root.addView(row2)
        val row3 = LinearLayout(this)
        addButton(row3, "Գույն") { chooseColor() }
        addButton(row3, "Պահպանել") { saveLayout() }
        root.addView(row3)
        val row4 = LinearLayout(this)
        addButton(row4, "Փակել") { finish() }
        root.addView(row4)
        setContentView(root)
        loadLayout()
    }

    private fun addButton(parent: LinearLayout, title: String, action: () -> Unit) {
        parent.addView(Button(this).apply { text = title; setOnClickListener { action() } },
            LinearLayout.LayoutParams(0, -2, 1f))
    }

    private fun chooseFurniture() {
        val names = arrayOf("Բազմոց", "Մահճակալ", "Սեղան", "Պահարան", "Աթոռ", "Գորգ")
        AlertDialog.Builder(this).setTitle("Ավելացնել կահույք")
            .setItems(names) { _, which -> canvasView.addFurniture(names[which]); updateHint() }.show()
    }

    private fun chooseColor() {
        val colors = arrayOf("Բեժ", "Շագանակագույն", "Մոխրագույն", "Կապույտ", "Կանաչ", "Սպիտակ")
        val values = intArrayOf(0xFFD9C6A5.toInt(), 0xFF98704F.toInt(), 0xFF9AA3AD.toInt(), 0xFF5C83B5.toInt(), 0xFF789B79.toInt(), 0xFFECECEC.toInt())
        AlertDialog.Builder(this).setTitle("Կահույքի գույնը").setItems(colors) { _, which ->
            canvasView.setSelectedColor(values[which]); updateHint()
        }.show()
    }

    private fun updateHint() { hint.text = canvasView.selectionDescription() }

    private fun saveLayout() {
        try {
            saveFile.parentFile?.mkdirs()
            saveFile.writeText(canvasView.toJson().toString(2))
            Toast.makeText(this, "Կահույքի դասավորությունը պահպանվեց։", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Չհաջողվեց պահպանել դասավորությունը։", Toast.LENGTH_LONG).show()
        }
    }

    private fun loadLayout() {
        if (!saveFile.exists()) return
        runCatching { canvasView.loadJson(JSONObject(saveFile.readText())) }
            .onFailure { Toast.makeText(this, "Նախորդ դասավորությունը չհաջողվեց բացել։", Toast.LENGTH_SHORT).show() }
    }

    private data class Item(var name: String, var x: Float, var y: Float, var w: Float, var h: Float, var color: Int)

    private inner class FurnitureCanvasView(private val bitmap: Bitmap) : View(this@FurnitureEditorActivity) {
        private val items = mutableListOf<Item>()
        private var selected = -1
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val imageRect = RectF()
        private var downX = 0f
        private var downY = 0f
        private var moving = false

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawColor(0xFFE8EDF2.toInt())
            val scale = min(width.toFloat() / bitmap.width, height.toFloat() / bitmap.height)
            val w = bitmap.width * scale
            val h = bitmap.height * scale
            imageRect.set((width-w)/2f, (height-h)/2f, (width+w)/2f, (height+h)/2f)
            canvas.drawBitmap(bitmap, null, imageRect, paint)
            items.forEachIndexed { index, item ->
                val rect = RectF(imageRect.left + item.x * imageRect.width(), imageRect.top + item.y * imageRect.height(),
                    imageRect.left + (item.x+item.w) * imageRect.width(), imageRect.top + (item.y+item.h) * imageRect.height())
                paint.color = item.color
                paint.alpha = 205
                canvas.drawRoundRect(rect, 14f, 14f, paint)
                paint.alpha = 255
                paint.color = 0xFF182536.toInt()
                paint.textSize = max(12f, rect.width() * 0.12f)
                canvas.drawText(item.name, rect.left + 5f, rect.centerY(), paint)
                if (index == selected) {
                    paint.style = Paint.Style.STROKE; paint.strokeWidth = 4f; paint.color = 0xFF1478E8.toInt()
                    canvas.drawRoundRect(rect, 14f, 14f, paint); paint.style = Paint.Style.FILL
                }
            }
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.x; downY = event.y; moving = false
                    selected = hitTest(event.x, event.y)
                    invalidate(); return true
                }
                MotionEvent.ACTION_MOVE -> if (selected >= 0) {
                    val item = items[selected]
                    val dx = (event.x-downX) / imageRect.width()
                    val dy = (event.y-downY) / imageRect.height()
                    item.x = (item.x+dx).coerceIn(0f, 1f-item.w)
                    item.y = (item.y+dy).coerceIn(0f, 1f-item.h)
                    downX = event.x; downY = event.y; moving = true; invalidate(); return true
                }
                MotionEvent.ACTION_UP -> { performClick(); return true }
            }
            return true
        }

        override fun performClick(): Boolean { super.performClick(); return true }

        private fun hitTest(x: Float, y: Float): Int {
            for (i in items.indices.reversed()) {
                val a = items[i]
                val r = RectF(imageRect.left+a.x*imageRect.width(), imageRect.top+a.y*imageRect.height(),
                    imageRect.left+(a.x+a.w)*imageRect.width(), imageRect.top+(a.y+a.h)*imageRect.height())
                if (r.contains(x,y)) return i
            }
            return -1
        }

        fun addFurniture(name: String) {
            items.add(Item(name, 0.35f, 0.35f, 0.28f, 0.18f, 0xFFD9C6A5.toInt()))
            selected = items.lastIndex; invalidate()
        }
        fun removeSelected() { if (selected >= 0) { items.removeAt(selected); selected = -1; invalidate() } }
        fun resizeSelected(factor: Float) {
            if (selected < 0) return
            val a=items[selected]; a.w=(a.w*factor).coerceIn(0.08f,0.8f); a.h=(a.h*factor).coerceIn(0.06f,0.7f)
            a.x=a.x.coerceIn(0f,1f-a.w); a.y=a.y.coerceIn(0f,1f-a.h); invalidate()
        }
        fun setSelectedColor(color: Int) { if(selected>=0){items[selected].color=color;invalidate()} }
        fun selectionDescription() = if(selected<0) "Ընտրված առարկա չկա" else "Ընտրված է՝ ${items[selected].name}"
        fun toJson() = JSONObject().put("items", JSONArray().apply { items.forEach { a ->
            put(JSONObject().put("name",a.name).put("x",a.x).put("y",a.y).put("w",a.w).put("h",a.h).put("color",a.color))
        } })
        fun loadJson(json: JSONObject) {
            items.clear(); val array=json.optJSONArray("items") ?: JSONArray()
            for(i in 0 until array.length()) { val a=array.getJSONObject(i)
                items.add(Item(a.optString("name"),a.optDouble("x").toFloat(),a.optDouble("y").toFloat(),
                    a.optDouble("w",0.25).toFloat(),a.optDouble("h",0.18).toFloat(),a.optInt("color",0xFFD9C6A5.toInt())))
            }
            selected=-1; invalidate()
        }
    }
}
