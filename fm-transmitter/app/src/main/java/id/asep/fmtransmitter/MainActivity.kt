package id.asep.fmtransmitter

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private var frequency = 995
    private lateinit var frequencyLabel: TextView
    private lateinit var statusLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            gravity = Gravity.TOP
        }
        fun text(value: String, size: Float, bold: Boolean = false): TextView =
            TextView(this).apply {
                text = value
                textSize = size
                if (bold) setTypeface(typeface, Typeface.BOLD)
                setPadding(0, 12, 0, 12)
            }

        root.addView(text("ASEP FM TRANSMITTER", 23f, true))
        root.addView(text("Pemilih frekuensi FM", 16f))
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

        root.addView(text("Rentang: 87.5–108.0 MHz", 14f))
        statusLabel = text(
            "STATUS HARDWARE\nBelum dapat dipastikan. Android tidak menyediakan API publik universal untuk mengaktifkan pemancar FM.",
            16f
        )
        root.addView(statusLabel)
        root.addView(text(
            "Catatan: mengubah frekuensi di aplikasi ini belum memancarkan sinyal radio. Pemancaran memerlukan chip FM TX dan driver/API khusus dari produsen HP.",
            14f
        ))
        setContentView(root)
    }

    private fun formatFrequency() = String.format(Locale.US, "%.1f MHz", frequency / 10.0)
}
