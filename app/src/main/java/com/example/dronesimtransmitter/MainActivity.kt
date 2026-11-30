package com.example.dronesimtransmitter

import android.content.res.ColorStateList
import android.graphics.*
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.objdetect.Objdetect
import java.security.MessageDigest
import java.util.Locale
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var ivDroneFeed: ImageView
    private lateinit var tvCoords: TextView
    private lateinit var tvHash: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val layoutParams = window.attributes
        layoutParams.screenBrightness = 1.0f
        window.attributes = layoutParams

        OpenCVLoader.initDebug()
        setupUI()
        generateNewEvent()
    }

    private fun setupUI() {
        val rootFrame = FrameLayout(this).apply {
            setBackgroundColor(Color.WHITE)
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        // כותרת מעוצבת בראש המסך
        val tvHeader = TextView(this).apply {
            text = "מדמה ישל\"ט"
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(27, 48, 34))
            gravity = Gravity.CENTER
            setPadding(16, 28, 16, 28)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        ivDroneFeed = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            ).apply {
                setMargins(16, 16, 16, 8)
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        tvCoords = TextView(this).apply {
            textSize = 24f
            typeface = Typeface.MONOSPACE
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.BLACK)
            setPadding(0, 8, 0, 4)
        }

        tvHash = TextView(this).apply {
            textSize = 22f
            typeface = Typeface.MONOSPACE
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.BLACK)
            setPadding(0, 4, 0, 32)
        }

        contentLayout.addView(tvHeader)
        contentLayout.addView(ivDroneFeed)
        contentLayout.addView(tvCoords)
        contentLayout.addView(tvHash)

        // כפתור קטן בצד ימין למטה עם אייקון REDO
        val fabRedo = FloatingActionButton(this).apply {
            size = FloatingActionButton.SIZE_MINI
            setImageResource(android.R.drawable.ic_menu_rotate)
            imageTintList = ColorStateList.valueOf(Color.WHITE)
            backgroundTintList = ColorStateList.valueOf(Color.rgb(27, 48, 34))
            contentDescription = "REDO"
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.RIGHT
            ).apply {
                setMargins(32, 32, 32, 32)
            }
            setOnClickListener { generateNewEvent() }
        }

        rootFrame.addView(contentLayout)
        rootFrame.addView(fabRedo)
        setContentView(rootFrame)
    }

    private fun generateNewEvent() {
        val lat = Random.nextDouble(31.35000, 31.56000)
        val lon = Random.nextDouble(34.30000, 34.54000)
        val coordsValue = String.format(Locale.US, "%.5f,%.5f", lat, lon)
        val hashValue = computeShortHash(coordsValue)

        tvCoords.text = "נ.צ $coordsValue"
        tvHash.text = "HASH:$hashValue"

        val compositeImage = renderTacticalDroneFrame(coordsValue)
        ivDroneFeed.setImageBitmap(compositeImage)
    }

    private fun computeShortHash(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02X".format(it) }.take(8)
    }

    private fun generateArucoBitmap(id: Int, sizePx: Int): Bitmap {
        val dict = Objdetect.getPredefinedDictionary(Objdetect.DICT_4X4_50)
        val markerMat = Mat()
        Objdetect.generateImageMarker(dict, id, sizePx, markerMat, 1)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(markerMat, bmp)
        markerMat.release()
        return bmp
    }

    private fun renderTacticalDroneFrame(coordsText: String): Bitmap {
        val totalSize = 1000
        val markerSize = 130
        val margin = 20

        val bitmap = Bitmap.createBitmap(totalSize, totalSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val innerLeft = (margin + markerSize).toFloat()
        val innerTop = (margin + markerSize).toFloat()
        val innerRight = (totalSize - margin - markerSize).toFloat()
        val innerBottom = (totalSize - margin - markerSize).toFloat()

        val rng = Random(System.nanoTime())
        val baseR = rng.nextInt(165, 188)
        val baseG = rng.nextInt(155, 178)
        val baseB = rng.nextInt(135, 158)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.rgb(baseR, baseG, baseB)
        canvas.drawRect(innerLeft, innerTop, innerRight, innerBottom, paint)

        // צירי תנועה
        paint.color = Color.rgb(105, 105, 105)
        paint.strokeWidth = 22f
        val roadY1 = innerTop + rng.nextFloat() * 450f + 100f
        val roadY2 = innerTop + rng.nextFloat() * 450f + 100f
        val roadX1 = innerLeft + rng.nextFloat() * 450f + 100f
        val roadX2 = innerLeft + rng.nextFloat() * 450f + 100f
        canvas.drawLine(innerLeft, roadY1, innerRight, roadY2, paint)
        canvas.drawLine(roadX1, innerTop, roadX2, innerBottom, paint)

        // מבנים צפופים (מבט על)
        val buildingCount = rng.nextInt(32, 50)
        for (i in 0 until buildingCount) {
            val bx = rng.nextFloat() * (innerRight - innerLeft - 95f) + innerLeft + 10f
            val by = rng.nextFloat() * (innerBottom - innerTop - 95f) + innerTop + 10f
            val bw = rng.nextFloat() * 60f + 28f
            val bh = rng.nextFloat() * 60f + 28f

            paint.color = Color.argb(115, 35, 35, 35)
            canvas.drawRect(bx + 8f, by + 8f, bx + bw + 8f, by + bh + 8f, paint)

            val shade = rng.nextInt(185, 230)
            paint.color = Color.rgb(shade, shade - 4, shade - 10)
            canvas.drawRect(bx, by, bx + bw, by + bh, paint)
        }

        // שכבת כוונת וטלמטריית רחפן
        val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0, 255, 102)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val cx = (innerLeft + innerRight) / 2f
        val cy = (innerTop + innerBottom) / 2f

        canvas.drawLine(cx - 50f, cy, cx - 15f, cy, hudPaint)
        canvas.drawLine(cx + 15f, cy, cx + 50f, cy, hudPaint)
        canvas.drawLine(cx, cy - 50f, cx, cy - 15f, hudPaint)
        canvas.drawLine(cx, cy + 15f, cx, cy + 50f, hudPaint)
        canvas.drawRect(cx - 90f, cy - 90f, cx + 90f, cy + 90f, hudPaint)

        val textHudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0, 255, 102)
            textSize = 22f
            typeface = Typeface.MONOSPACE
            setShadowLayer(4f, 1f, 1f, Color.BLACK)
        }
        val alt = rng.nextInt(110, 220)
        val hdg = rng.nextInt(0, 359)
        canvas.drawText("SECTOR: GAZA-N | UAV-OBS-04", innerLeft + 16f, innerTop + 32f, textHudPaint)
        canvas.drawText("ALT: ${alt}M  HDG: ${hdg}°  EO-ZOOM 4X", innerLeft + 16f, innerBottom - 16f, textHudPaint)
        canvas.drawText("TGT LOCK [$coordsText]", cx - 150f, cy + 120f, textHudPaint)

        // 4 סמני ArUco בפינות
        canvas.drawBitmap(generateArucoBitmap(0, markerSize), margin.toFloat(), margin.toFloat(), null)
        canvas.drawBitmap(generateArucoBitmap(1, markerSize), (totalSize - margin - markerSize).toFloat(), margin.toFloat(), null)
        canvas.drawBitmap(generateArucoBitmap(2, markerSize), (totalSize - margin - markerSize).toFloat(), (totalSize - margin - markerSize).toFloat(), null)
        canvas.drawBitmap(generateArucoBitmap(3, markerSize), margin.toFloat(), (totalSize - margin - markerSize).toFloat(), null)

        return bitmap
    }
}
