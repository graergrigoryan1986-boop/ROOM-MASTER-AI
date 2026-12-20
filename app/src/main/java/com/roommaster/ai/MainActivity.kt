package com.roommaster.ai

import android.app.Activity
import android.content.ContentValues
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    private lateinit var preview: ImageView
    private lateinit var roomSpinner: Spinner
    private lateinit var status: TextView
    private var selectedImage: Uri? = null
    private var savedImage: File? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImage = uri
            try {
                contentResolver.openInputStream(uri)?.use { input ->
                    val bitmap = BitmapFactory.decodeStream(input)
                    preview.setImageBitmap(bitmap)
                    preview.visibility = View.VISIBLE
                    status.text = "Լուսանկարը ընտրված է։ Ընտրեք սենյակը և պահպանեք նախագիծը։"
                }
            } catch (_: Exception) {
                status.text = "Չհաջողվեց բացել լուսանկարը։ Փորձեք մեկ այլ նկար։"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val navy = 0xFF14243A.toInt()
        val blue = 0xFF2878D0.toInt()
        val background = 0xFFF3F6FA.toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(background)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(28))
        }
        val header = TextView(this).apply {
            text = "ROOM MASTER AI"
            textSize = 25f
            setTextColor(navy)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        content.addView(header)
        content.addView(label("Խելացի պլանավորում և ինտերիերի գաղափարներ", 15f, 0xFF536477.toInt()).also {
            it.setPadding(0, dp(6), 0, dp(20))
        })
        content.addView(sectionTitle("1. Լուսանկարեք կամ ընտրեք սենյակը"))
        val choose = Button(this).apply {
            text = "ԸՆՏՐԵԼ ԼՈՒՍԱՆԿԱՐ"
            setOnClickListener { imagePicker.launch("image/*") }
        }
        content.addView(choose, matchWrap())
        preview = ImageView(this).apply {
            visibility = View.GONE
            scaleType = ImageView.ScaleType.CENTER_CROP
            adjustViewBounds = true
            setBackgroundColor(0xFFE1E8F0.toInt())
        }
        content.addView(preview, LinearLayout.LayoutParams(-1, dp(220)).apply {
            topMargin = dp(12)
        })
        content.addView(sectionTitle("2. Ընտրեք սենյակի տեսակը"))
        roomSpinner = Spinner(this)
        val rooms = listOf("Հյուրասենյակ", "Ննջասենյակ", "Խոհանոց", "Լոգասենյակ", "Մանկական սենյակ", "Միջանցք", "Աշխատասենյակ", "Այլ տարածք")
        roomSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, rooms)
        content.addView(roomSpinner, matchWrap())
        content.addView(sectionTitle("3. Պահպանեք նախագիծը"))
        val save = Button(this).apply {
            text = "ՊԱՀՊԱՆԵԼ ՆԱԽԱԳԻԾԸ"
            setOnClickListener { saveProject() }
        }
        content.addView(save, matchWrap())
        status = label("Նախագիծ սկսելու համար ընտրեք սենյակի լուսանկարը։", 14f, 0xFF536477.toInt())
        status.setPadding(0, dp(10), 0, dp(12))
        content.addView(status)
        content.addView(sectionTitle("4. Դիզայնի երկու տարբերակ"))
        content.addView(infoCard("ՏԱՐԲԵՐԱԿ 1", "Կպահպանվի ամբողջ առկա կահույքը։ Առաջարկները կկառուցվեն ձեր սենյակի լուսանկարի հիման վրա։"))
        content.addView(infoCard("ՏԱՐԲԵՐԱԿ 2", "Երկրորդ այլընտրանքային լուծում՝ նույն կահույքը պահպանելու պայմանով։"))
        content.addView(label("Նշում․ այս առաջին տարբերակում լուսանկարի ընտրությունն ու նախագծի տեղային պահպանումն աշխատում են։ AI վիզուալիզացիայի առցանց ծառայությունը դեռ պետք է միացնել, ուստի պատրաստի վերափոխված նկարներ դեռ չեն ստեղծվում։", 12f, 0xFF68788A.toInt()).apply {
            setPadding(0, dp(18), 0, 0)
        })
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun saveProject() {
        val uri = selectedImage
        if (uri == null) {
            Toast.makeText(this, "Նախ ընտրեք սենյակի լուսանկարը։", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val folder = File(filesDir, "room-projects").apply { mkdirs() }
            val imageFile = File(folder, "room-${System.currentTimeMillis()}.jpg")
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(imageFile).use { output -> input.copyTo(output) }
            } ?: throw IllegalStateException("Image stream unavailable")
            savedImage = imageFile
            val room = roomSpinner.selectedItem?.toString() ?: "Այլ տարածք"
            val metadata = File(folder, "latest-project.txt")
            metadata.writeText("ROOM MASTER AI\nRoom: $room\nImage: ${imageFile.name}\nFurniture rule: preserve all existing furniture\nAlternatives: 2\n")
            status.text = "Նախագիծը պահպանված է այս սարքում։ Սենյակ՝ $room։ Կահույքը պահպանելու պահանջը գրանցված է։"
            Toast.makeText(this, "Նախագիծը պահպանվեց։", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            status.text = "Չհաջողվեց պահպանել նախագիծը։ Փորձեք կրկին։"
            Toast.makeText(this, "Պահպանման սխալ։", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sectionTitle(value: String) = label(value, 17f, 0xFF14243A.toInt()).apply {
        setTypeface(null, android.graphics.Typeface.BOLD)
        setPadding(0, dp(22), 0, dp(8))
    }

    private fun label(value: String, size: Float, color: Int) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
    }

    private fun infoCard(title: String, description: String): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        card.addView(label(title, 15f, 0xFF2878D0.toInt()).apply {
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        card.addView(label(description, 14f, 0xFF536477.toInt()).apply {
            setPadding(0, dp(6), 0, 0)
        })
        return card.also {
            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(10)
            it.layoutParams = params
        }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2).apply {
        bottomMargin = dp(8)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
