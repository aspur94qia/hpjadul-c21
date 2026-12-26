package id.asep.fmtransmitter

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private var frequency = 995
    private lateinit var frequencyLabel: TextView
    private lateinit var statusLabel: TextView
    private lateinit var detailsLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 30, 28, 24)
            gravity = Gravity.TOP
        }
        fun text(value: String, size: Float, bold: Boolean = false): TextView =
            TextView(this).apply {
                text = value
                textSize = size
                if (bold) setTypeface(typeface, Typeface.BOLD)
                setPadding(0, 9, 0, 9)
            }

        root.addView(text("ASEP FM TRANSMITTER", 23f, true))
        root.addView(text("Frekuensi pemancar", 16f))
        frequencyLabel = text(formatFrequency(), 36f, true)
        root.addView(frequencyLabel)

        val slider = SeekBar(this).apply {
            max = 205
            progress = frequency - 875
        }
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                frequency = 875 + progress
                frequencyLabel.text = formatFrequency()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        root.addView(slider)
        root.addView(text("Rentang 87.5–108.0 MHz", 14f))

        statusLabel = text("", 17f, true)
        root.addView(statusLabel)
        detailsLabel = text("", 13f)
        root.addView(detailsLabel)

        root.addView(Button(this).apply {
            text = "PERIKSA HARDWARE TX"
            setOnClickListener { runDiagnostics() }
        })
        root.addView(text(
            "TX hanya akan diaktifkan jika HP menyediakan chip pemancar dan driver/API vendor yang benar-benar mendukung TX. Deteksi nama chip atau FM receiver saja bukan bukti kemampuan memancar. Aplikasi tidak akan menampilkan ON palsu.",
            14f
        ))
        setContentView(root)
        runDiagnostics()
    }

    private fun runDiagnostics() {
        val candidates = listOf(
            "com.android.fmradio.FmTransmitter",
            "com.android.fmradio.FmTransmitterService",
            "com.android.fmradio.FmReceiver",
            "com.caf.fmradio.FmTransmitter",
            "com.qualcomm.fmradio.FmTransmitter",
            "com.mediatek.fmradio.FmTransmitter"
        )
        val found = candidates.filter { name ->
            try { Class.forName(name, false, classLoader); true } catch (_: Throwable) { false }
        }
        val platform = listOf(Build.MANUFACTURER, Build.MODEL, Build.DEVICE, Build.HARDWARE)
            .joinToString(" / ")
        statusLabel.text = if (found.any { it.contains("Transmitter") }) {
            "STATUS: KOMPONEN TX TERDETEKSI — BELUM DIAKTIFKAN"
        } else {
            "STATUS: DRIVER/API TX TIDAK TERDETEKSI"
        }
        detailsLabel.text = "Perangkat: $platform\nAndroid: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\nKelas vendor ditemukan: ${if (found.isEmpty()) "tidak ada" else found.joinToString()}\nFrekuensi pilihan: ${formatFrequency()}\n\nCatatan: keberadaan kelas belum membuktikan fungsi TX. Aktivasi memerlukan API vendor dan dukungan RF fisik yang spesifik untuk model HP."
    }

    private fun formatFrequency() = String.format(Locale.US, "%.1f MHz", frequency / 10.0)
}
