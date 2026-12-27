package com.contoh.aplikasiku;

import android.graphics.Color;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private TextToSpeech tts;
    private EditText inputText;
    private Button speakButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inisialisasi TextToSpeech
        tts = new TextToSpeech(this, this);

        // Membuat UI secara programatik tanpa XML
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);
        layout.setBackgroundColor(Color.WHITE);

        TextView titleView = new TextView(this);
        titleView.setText("Text to Audio");
        titleView.setTextSize(24f);
        titleView.setTextColor(Color.BLACK);
        titleView.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        titleParams.setMargins(0, 0, 0, 32);
        layout.addView(titleView, titleParams);

        inputText = new EditText(this);
        inputText.setHint("Ketik teks yang ingin diubah jadi suara...");
        inputText.setTextColor(Color.BLACK);
        inputText.setHintTextColor(Color.GRAY);
        inputText.setMinLines(3);
        inputText.setGravity(Gravity.TOP | Gravity.START);
        inputText.setPadding(24, 24, 24, 24);

        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        inputParams.setMargins(0, 0, 0, 32);
        layout.addView(inputText, inputParams);

        speakButton = new Button(this);
        speakButton.setText("Putar Audio");
        speakButton.setEnabled(false); // Aktif setelah TTS siap

        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layout.addView(speakButton, buttonParams);

        setContentView(layout);

        speakButton.setOnClickListener(v -> {
            String text = inputText.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(this, "Masukkan teks terlebih dahulu", Toast.LENGTH_SHORT).show();
                return;
            }
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_utterance_id");
        });
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            // Coba gunakan Bahasa Indonesia, fallback ke default locale jika tidak tersedia
            Locale indo = new Locale("id", "ID");
            int langResult = tts.setLanguage(indo);
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.getDefault());
                Toast.makeText(this, "Bahasa Indonesia tidak tersedia, pakai bahasa default", Toast.LENGTH_SHORT).show();
            }
            speakButton.setEnabled(true);
        } else {
            Toast.makeText(this, "Gagal menginisialisasi TextToSpeech", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}