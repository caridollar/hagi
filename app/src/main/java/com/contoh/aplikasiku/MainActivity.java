package com.contoh.aplikasiku;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private TextView tvStatus;

    // Daftar resource audio di folder res/raw/ (audio1.mp3 s.d. audio6.mp3)
    private final int[] audioResIds = {
        R.raw.audio1,
        R.raw.audio2,
        R.raw.audio3,
        R.raw.audio4,
        R.raw.audio5,
        R.raw.audio6
    };

    // Label aksi game penjual ayam penyet untuk tiap audio
    private final String[] audioLabels = {
        "Audio 1: Sambut Pembeli",
        "Audio 2: Ulek Sambal Pedas",
        "Audio 3: Goreng Ayam Penyet",
        "Audio 4: Penyet Ayam & Lalapan",
        "Audio 5: Pesanan Siap Disajikan",
        "Audio 6: Terima Kasih & Bayar"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#FFF8E7"));

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setPadding(40, 50, 40, 50);
        rootLayout.setGravity(Gravity.CENTER_HORIZONTAL);
        scrollView.addView(rootLayout);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("GAME PENJUAL AYAM PENYET");
        tvTitle.setTextSize(22f);
        tvTitle.setTextColor(Color.parseColor("#7A1C1C"));
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setPadding(0, 0, 0, 16);
        rootLayout.addView(tvTitle);

        tvStatus = new TextView(this);
        tvStatus.setText("Status: Siap memutar audio (1 - 6)");
        tvStatus.setTextSize(15f);
        tvStatus.setTextColor(Color.parseColor("#4A3525"));
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(16, 12, 16, 28);
        rootLayout.addView(tvStatus);

        // Buat tombol untuk memanggil audio1 sampai audio6
        for (int i = 0; i < audioResIds.length; i++) {
            final int index = i;
            Button btnAudio = new Button(this);
            btnAudio.setText(audioLabels[i]);
            btnAudio.setTextColor(Color.WHITE);
            btnAudio.setTextSize(15f);
            btnAudio.setAllCaps(false);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor("#C62828"));
            bg.setCornerRadius(24f);
            btnAudio.setBackground(bg);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 20);
            btnAudio.setLayoutParams(params);
            btnAudio.setPadding(24, 32, 24, 32);

            btnAudio.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    playAudio(index);
                }
            });

            rootLayout.addView(btnAudio);
        }

        // Tombol hentikan audio
        Button btnStop = new Button(this);
        btnStop.setText("Stop Audio");
        btnStop.setTextColor(Color.WHITE);
        btnStop.setAllCaps(false);

        GradientDrawable stopBg = new GradientDrawable();
        stopBg.setColor(Color.parseColor("#424242"));
        stopBg.setCornerRadius(24f);
        btnStop.setBackground(stopBg);
        btnStop.setPadding(24, 24, 24, 24);
        btnStop.setOnClickListener(new View.OnClickListener() {
             @Override
            public void onClick(View v) {
                stopAudio();
                tvStatus.setText("Status: Audio dihentikan");
            }
        });
        rootLayout.addView(btnStop);

        setContentView(scrollView);
    }

    // Method publik agar bisa dipanggil langsung dari bagian lain di class ini
    public void playAudio(int index) {
        if (index < 0 || index >= audioResIds.length) {
            return;
        }
        stopAudio();

        int resId = audioResIds[index];
        mediaPlayer = MediaPlayer.create(this, resId);

        if (mediaPlayer == null) {
            String msg = "File res/raw/audio" + (index + 1) + " belum ditemukan";
            tvStatus.setText("Status: " + msg);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            return;
        }

        tvStatus.setText("Memutar: " + audioLabels[index]);
        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                tvStatus.setText("Status: Selesai diputar");
                stopAudio();
            }
        });
        mediaPlayer.start();
    }

    public void stopAudio() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
            } catch (IllegalStateException ignored) {
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        stopAudio();
        super.onDestroy();
     }
}