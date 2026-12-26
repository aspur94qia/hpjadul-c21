package id.asep.fmtransmitter;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.Locale;

/**
 * Universal FM transmitter companion UI.
 *
 * Android has no public cross-vendor FM-TX API. This screen intentionally
 * reports hardware TX as unverified; it never falsely claims to transmit.
 * A real TX backend requires a verified chip plus documented vendor API,
 * or a compatible external FM transmitter accessory.
 */
public class MainActivity extends Activity {
    private static final float MIN_FREQ = 87.5f;
    private static final float MAX_FREQ = 108.0f;
    private float frequency = MIN_FREQ;
    private TextView frequencyView;
    private TextView statusView;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(8, 14, 28));
        getWindow().setNavigationBarColor(Color.rgb(8, 14, 28));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(28, 36, 28, 24);
        root.setBackgroundColor(Color.rgb(8, 14, 28));

        root.addView(label("ASEP FM", 15, Color.rgb(92, 220, 255), true));
        root.addView(label("TRANSMITTER", 27, Color.WHITE, true));
        root.addView(label("UNIVERSAL ANDROID", 11, Color.LTGRAY, false));

        frequencyView = label(formatFrequency(), 48, Color.rgb(92, 220, 255), true);
        LinearLayout.LayoutParams freqParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(frequencyView, freqParams);

        SeekBar seek = new SeekBar(this);
        seek.setMax((int)((MAX_FREQ - MIN_FREQ) * 10));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean user) {
                frequency = MIN_FREQ + progress / 10f;
                frequencyView.setText(formatFrequency());
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        root.addView(seek, new LinearLayout.LayoutParams(-1, -2));
        root.addView(label("87.5 MHz                                      108.0 MHz",
            11, Color.LTGRAY, false));

        statusView = label("", 14, Color.WHITE, true);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = 30;
        statusParams.bottomMargin = 18;
        root.addView(statusView, statusParams);

        Button check = new Button(this);
        check.setText("PERIKSA KOMPATIBILITAS");
        check.setOnClickListener(v -> checkHardware());
        root.addView(check, new LinearLayout.LayoutParams(-1, -2));

        TextView note = label(
            "PENTING: Android tidak menyediakan API FM-TX universal. " +
            "Dukungan FM Radio (RX) tidak berarti HP dapat memancar (TX). " +
            "Aplikasi ini belum mengaktifkan pemancar.",
            12, Color.LTGRAY, false);
        note.setPadding(4, 22, 4, 0);
        root.addView(note);

        setContentView(root);
        checkHardware();
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private void checkHardware() {
        statusView.setText("STATUS: TX BELUM TERVERIFIKASI\n" +
            "Tidak ada antarmuka TX standar Android yang dapat dipastikan.");
    }

    private String formatFrequency() {
        return String.format(Locale.US, "%.1f MHz", frequency);
    }
}
