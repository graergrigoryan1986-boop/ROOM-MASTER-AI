package com.roommaster.ai

import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.FileInputStream
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private lateinit var preview: ImageView
    private lateinit var roomSpinner: Spinner
    private lateinit var styleSpinner: Spinner
    private lateinit var paletteSpinner: Spinner
    private lateinit var notesInput: EditText
    private lateinit var preserveFurniture: CheckBox
    private lateinit var status: TextView
    private lateinit var analysisText: TextView
    private lateinit var projectsContainer: LinearLayout
    private val repository by lazy { RoomProjectRepository(this) }
    private var selectedImage: File? = null
    private var photoWidth = 0
    private var photoHeight = 0

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) handleSelectedPhoto(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        refreshProjects()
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
            setPadding(dp(20), dp(22), dp(20), dp(30))
        }
        content.addView(label("ROOM MASTER AI", 26f, navy).apply {
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        content.addView(label("Ձեր տան ինտերիերի խելացի նախագծումը", 15f, 0xFF536477.toInt()).apply {
            setPadding(0, dp(6), 0, dp(18))
        })

        content.addView(sectionTitle("1. Ընտրեք սենյակի լուսանկարը"))
        content.addView(actionButton("ԸՆՏՐԵԼ ԼՈՒՍԱՆԿԱՐ") {
            imagePicker.launch("image/*")
        })
        preview = ImageView(this).apply {
            visibility = View.GONE
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
            setBackgroundColor(0xFFE1E8F0.toInt())
        }
        content.addView(preview, LinearLayout.LayoutParams(-1, dp(230)).apply {
            topMargin = dp(10)
        })
        analysisText = label("Լուսանկարը ընտրելուց հետո կցուցադրվեն դրա տեխնիկական տվյալները։", 13f, 0xFF536477.toInt())
        analysisText.setPadding(0, dp(8), 0, 0)
        content.addView(analysisText)

        content.addView(sectionTitle("2. Սենյակի տվյալները"))
        roomSpinner = addSpinner(content, listOf(
            "Հյուրասենյակ", "Ննջասենյակ", "Խոհանոց", "Լոգասենյակ",
            "Մանկական սենյակ", "Միջանցք", "Աշխատասենյակ", "Այլ տարածք"
        ))
        content.addView(label("Դիզայնի ոճ", 14f, navy).apply { setPadding(0, dp(12), 0, dp(4)) })
        styleSpinner = addSpinner(content, listOf(
            "Ժամանակակից", "Մինիմալիզմ", "Սկանդինավյան", "Դասական",
            "Լոֆթ", "Նեոկլասիկ", "Ջերմ և հարմարավետ"
        ))
        content.addView(label("Գունային ուղղություն", 14f, navy).apply { setPadding(0, dp(12), 0, dp(4)) })
        paletteSpinner = addSpinner(content, listOf(
            "Բաց և բնական", "Տաք երանգներ", "Սառը երանգներ", "Մուգ և շքեղ",
            "Չեզոք գույներ", "Առկա գույները պահպանել"
        ))
        content.addView(label("Ձեր լրացուցիչ ցանկությունները", 14f, navy).apply {
            setPadding(0, dp(12), 0, dp(4))
        })
        notesInput = EditText(this).apply {
            hint = "Օրինակ՝ ավելի շատ լույս, ազատ տարածք, հարմարավետություն..."
            minLines = 3
            setTextSize(14f)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        content.addView(notesInput, matchWrap())

        preserveFurniture = CheckBox(this).apply {
            text = "ՊԱՀՊԱՆԵԼ ԱՄԲՈՂՋ ԱՌԿԱ ԿԱՀՈՒՅՔԸ"
            isChecked = true
            isEnabled = false
            textSize = 14f
            setTextColor(navy)
        }
        content.addView(preserveFurniture)
        content.addView(label(
            "Կահույքը, դռները և պատուհանները պետք է պաշտպանված լինեն փոփոխություններից։ AI փուլում դրանց պահպանումը պետք է ստուգվի դիմակներով, ոչ միայն տեքստային հրահանգով։",
            12f, 0xFF68788A.toInt()
        ))

        content.addView(sectionTitle("3. Պահպանել նախագիծը"))
        content.addView(actionButton("ՊԱՀՊԱՆԵԼ ՆԱԽԱԳԻԾԸ") { saveProject() })
        content.addView(actionButton("ԲԱՑԵԼ ԿԱՀՈՒՅՔԻ ԽՄԲԱԳՐԻՉԸ") { openFurnitureEditor() })
        status = label("Ընտրեք լուսանկարը՝ նոր նախագիծ սկսելու համար։", 14f, 0xFF536477.toInt())
        status.setPadding(0, dp(10), 0, dp(10))
        content.addView(status)

        content.addView(sectionTitle("4. Երկու ապագա դիզայնի տարբերակ"))
        content.addView(infoCard("ՏԱՐԲԵՐԱԿ 1", "Նույն սենյակը՝ ընտրված ոճով և գունային ուղղությամբ։ Առկա կահույքը պետք է մնա իր տեղում։"))
        content.addView(infoCard("ՏԱՐԲԵՐԱԿ 2", "Երկրորդ այլընտրանք՝ նույն լուսանկարի և կահույքի պահպանման պահանջի հիման վրա։"))
        content.addView(label(
            "Այս տարբերակում աշխատում են լուսանկարի ընտրությունը, տեղային տեխնիկական վերլուծությունը և նախագծերի պահպանումը։ Իրական AI վերափոխված պատկերների ստեղծումը դեռ միացված չէ։",
            12f, 0xFF68788A.toInt()
        ).apply { setPadding(0, dp(12), 0, dp(18)) })

        content.addView(sectionTitle("5. Իմ պահպանված նախագծերը"))
        projectsContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(projectsContainer)
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }


    private fun openFurnitureEditor() {
        val photo = selectedImage
        if (photo == null || !photo.exists()) {
            Toast.makeText(this, "Նախ ընտրեք կամ բացեք սենյակի նախագիծը։", Toast.LENGTH_SHORT).show()
            return
        }
        startActivity(android.content.Intent(this, FurnitureEditorActivity::class.java).putExtra("image_path", photo.absolutePath))
    }

    private fun handleSelectedPhoto(uri: Uri) {
        var imported: File? = null
        try {
            imported = importPhotoToPrivateFile(uri)
            val analysis = RoomPhotoAnalyzer.analyze(imported)
            val bitmap = decodePreview(imported)
                ?: throw IllegalArgumentException("Image decoder returned empty bitmap")
            selectedImage?.delete()
            selectedImage = imported
            photoWidth = analysis.width
            photoHeight = analysis.height
            preview.setImageBitmap(bitmap)
            preview.visibility = View.VISIBLE
            analysisText.text = "Տեղային վերլուծություն՝ ${analysis.width} × ${analysis.height} px • ${"%.1f".format(Locale.US, analysis.megapixels)} MP • հարաբերակցություն ${"%.2f".format(Locale.US, analysis.aspectRatio)}"
            status.text = "Լուսանկարը պատրաստ է։ Ընտրեք ոճը և պահպանեք նախագիծը։"
        } catch (error: Exception) {
            imported?.delete()
            selectedImage = null
            preview.setImageDrawable(null)
            preview.visibility = View.GONE
            status.text = "Չհաջողվեց կարդալ ընտրված լուսանկարը։ Փորձեք ընտրել նկարը հեռախոսի Պատկերասրահից։"
            Toast.makeText(this, "Լուսանկարի սխալ․ ${error.javaClass.simpleName}: ${error.localizedMessage ?: "անհայտ սխալ"}", Toast.LENGTH_LONG).show()
        } catch (_: OutOfMemoryError) {
            imported?.delete()
            selectedImage = null
            preview.setImageDrawable(null)
            preview.visibility = View.GONE
            status.text = "Լուսանկարը չափազանց մեծ է։ Ընտրեք ավելի փոքր պատկեր։"
            Toast.makeText(this, "Լուսանկարը չափազանց մեծ է։", Toast.LENGTH_LONG).show()
        }
    }

    private fun importPhotoToPrivateFile(uri: Uri): File {
        val target = File(cacheDir, "room-photo-${System.currentTimeMillis()}.img")
        val input = contentResolver.openInputStream(uri)
            ?: contentResolver.openAssetFileDescriptor(uri, "r")?.let {
                FileInputStream(it.fileDescriptor).also { stream -> it.close() }
            }
            ?: throw IllegalStateException("Provider returned no readable stream for $uri")
        input.use { source -> FileOutputStream(target).use { output -> source.copyTo(output) } }
        if (!target.exists() || target.length() == 0L) {
            target.delete()
            throw IllegalStateException("Selected image is empty")
        }
        return target
    }

    private fun saveProject() {
        val photoFile = selectedImage
        if (photoFile == null) {
            Toast.makeText(this, "Նախ ընտրեք սենյակի լուսանկարը։", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val project = repository.save(
                sourceFile = photoFile,
                roomType = roomSpinner.selectedItem.toString(),
                style = styleSpinner.selectedItem.toString(),
                palette = paletteSpinner.selectedItem.toString(),
                notes = notesInput.text.toString().trim(),
                imageWidth = photoWidth,
                imageHeight = photoHeight
            )
            status.text = "Նախագիծը պահպանվեց։ Կահույքի պահպանման պահանջը և երկու տարբերակները գրանցված են։"
            refreshProjects()
            Toast.makeText(this, "Նախագիծը պահպանվեց։", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            status.text = "Չհաջողվեց պահպանել նախագիծը։ Փորձեք կրկին։"
            Toast.makeText(this, "Պահպանման սխալ։", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshProjects() {
        if (!::projectsContainer.isInitialized) return
        projectsContainer.removeAllViews()
        val projects = repository.list()
        if (projects.isEmpty()) {
            projectsContainer.addView(label("Դեռ պահպանված նախագծեր չկան։", 13f, 0xFF68788A.toInt()))
            return
        }
        projects.forEach { project ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                setBackgroundColor(0xFFFFFFFF.toInt())
            }
            val date = SimpleDateFormat("dd.MM.yyyy  HH:mm", Locale.getDefault()).format(Date(project.createdAt))
            card.addView(label("${project.roomType} • $date", 15f, 0xFF14243A.toInt()).apply {
                setTypeface(null, android.graphics.Typeface.BOLD)
            })
            card.addView(label("${project.style} • ${project.palette}", 13f, 0xFF536477.toInt()).apply {
                setPadding(0, dp(5), 0, dp(8))
            })
            card.addView(actionButton("ԲԱՑԵԼ ՆԱԽԱԳԻԾԸ") { openProject(project) })
            val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
            projectsContainer.addView(card, params)
        }
    }

    private fun openProject(project: RoomProject) {
        val file = repository.imageFor(project)
        if (!file.exists()) {
            Toast.makeText(this, "Նախագծի լուսանկարը չի գտնվել։", Toast.LENGTH_SHORT).show()
            return
        }
        selectedImage = file
        val bitmap = decodePreview(file)
        if (bitmap == null) {
            Toast.makeText(this, "Չհաջողվեց բացել պահպանված լուսանկարը։", Toast.LENGTH_SHORT).show()
            return
        }
        preview.setImageBitmap(bitmap)
        preview.visibility = View.VISIBLE
        analysisText.text = "Պահպանված լուսանկար՝ ${project.imageWidth} × ${project.imageHeight} px"
        status.text = "Բացված է նախագիծը։ ${project.roomType} • ${project.style} • կահույքը պահպանել։"
        val roomIndex = (0 until roomSpinner.count).firstOrNull { roomSpinner.getItemAtPosition(it).toString() == project.roomType } ?: 0
        val styleIndex = (0 until styleSpinner.count).firstOrNull { styleSpinner.getItemAtPosition(it).toString() == project.style } ?: 0
        val paletteIndex = (0 until paletteSpinner.count).firstOrNull { paletteSpinner.getItemAtPosition(it).toString() == project.palette } ?: 0
        roomSpinner.setSelection(roomIndex)
        styleSpinner.setSelection(styleIndex)
        paletteSpinner.setSelection(paletteIndex)
        notesInput.setText(project.notes)
    }


    private fun decodePreview(file: java.io.File): android.graphics.Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, 1200, 1200)
            inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
        }
        return BitmapFactory.decodeFile(file.absolutePath, options)
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var sample = 1
        while (width / (sample * 2) >= reqWidth && height / (sample * 2) >= reqHeight) sample *= 2
        return sample
    }

    private fun addSpinner(parent: LinearLayout, values: List<String>): Spinner {
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, values)
        parent.addView(spinner, matchWrap())
        return spinner
    }

    private fun actionButton(title: String, action: () -> Unit) = Button(this).apply {
        text = title
        setOnClickListener { action() }
    }

    private fun sectionTitle(value: String) = label(value, 17f, 0xFF14243A.toInt()).apply {
        setTypeface(null, android.graphics.Typeface.BOLD)
        setPadding(0, dp(20), 0, dp(8))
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
            it.layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
        }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2).apply {
        bottomMargin = dp(8)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
