package com.contoh.aplikasiku;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static class SoalKuis {
        final String pertanyaan;
        final String[] pilihan;
        final int jawabanBenar; // indeks 0..3

        SoalKuis(String pertanyaan, String[] pilihan, int jawabanBenar) {
            this.pertanyaan = pertanyaan;
            this.pilihan = pilihan;
            this.jawabanBenar = jawabanBenar;
        }
    }

    private final SoalKuis[] daftarSoal = new SoalKuis[]{
        new SoalKuis(
            "Berapa jumlah senar pada gitar akustik standar?",
            new String[]{"4 senar", "5 senar", "6 senar", "7 senar"},
            2
        ),
        new SoalKuis(
            "Tanda birama 4/4 sering juga disebut sebagai?",
            new String[]{"Birama waltz", "Common time", "Compound meter", "Cut time"},
            1
        ),
        new SoalKuis(
            "Alat musik manakah yang termasuk keluarga idiophone?",
            new String[]{"Biola", "Saxophone", "Gamelan gong", "Cello"},
            2
        ),
        new SoalKuis(
            "Not balok seperempat (quarter note) bernilai berapa ketukan pada birama 4/4?",
            new String[]{"1 ketuk", "2 ketuk", "4 ketuk", "Setengah ketuk"},
            0
        ),
        new SoalKuis(
            "Tangga nada C mayor terdiri dari not apa saja tanpa kres (#) maupun mol (b)?",
            new String[]{"C - D - E - F - G - A - B", "C - D - Eb - F - G - Ab - Bb", "G - A - B - C - D - E - F#", "F - G - A - Bb - C - D - E"},
            0
        )
    };

    private int indeksSoal = 0;
    private int skor = 0;
    private boolean sudahMenjawab = false;

    private TextView tvInfo;
    private TextView tvPertanyaan;
    private TextView tvStatus;
    private Button[] btnPilihan = new Button[4];
    private Button btnBerikutnya;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#121212"));
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);

        tvInfo = new TextView(this);
        tvInfo.setTextColor(Color.parseColor("#BB86FC"));
        tvInfo.setTextSize(16f);
        root.addView(tvInfo, params(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, 0, 0, dp(12)));

        tvPertanyaan = new TextView(this);
        tvPertanyaan.setTextColor(Color.WHITE);
        tvPertanyaan.setTextSize(20f);
        tvPertanyaan.setMinHeight(dp(90));
        root.addView(tvPertanyaan, params(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, 0, 0, dp(20)));

        for (int i = 0; i < 4; i++) {
            final int posisi = i;
            Button btn = new Button(this);
            btn.setAllCaps(false);
            btn.setTextSize(15f);
            btn.setTextColor(Color.WHITE);
            btn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            btn.setPadding(dp(16), dp(14), dp(16), dp(14));
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cekJawaban(posisi);
                }
            });
            btnPilihan[i] = btn;
            root.addView(btn, params(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, 0, 0, dp(10)));
        }

        tvStatus = new TextView(this);
        tvStatus.setTextColor(Color.parseColor("#E0E0E0"));
        tvStatus.setTextSize(15f);
        tvStatus.setMinHeight(dp(48));
         root.addView(tvStatus, params(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, dp(12), 0, dp(12)));

        btnBerikutnya = new Button(this);
        btnBerikutnya.setAllCaps(false);
        btnBerikutnya.setTextSize(16f);
        btnBerikutnya.setTextColor(Color.BLACK);
        btnBerikutnya.setBackgroundColor(Color.parseColor("#03DAC5"));
        btnBerikutnya.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (indeksSoal >= daftarSoal.length) {
                    mulaiUlang();
                } else {
                    tampilkanSoal();
                }
            }
        });
        root.addView(btnBerikutnya, params(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, 0, 0, 0));

        setContentView(root);
        tampilkanSoal();
    }

    private void tampilkanSoal() {
        sudahMenjawab = false;
        SoalKuis soal = daftarSoal[indeksSoal];

        tvInfo.setText("Soal " + (indeksSoal + 1) + " / " + daftarSoal.length + "   |   Skor: " + skor);
        tvPertanyaan.setText(soal.pertanyaan);
        tvStatus.setText("");

        for (int i = 0; i < 4; i++) {
            btnPilihan[i].setText(soal.pilihan[i]);
            btnPilihan[i].setEnabled(true);
            btnPilihan[i].setBackgroundColor(Color.parseColor("#2A2A2A"));
            btnPilihan[i].setTextColor(Color.WHITE);
        }

        btnBerikutnya.setText("Soal Berikutnya");
        btnBerikutnya.setEnabled(false);
    }

    private void cekJawaban(int pilihanUser) {
        if (sudahMenjawab) return;
        sudahMenjawab = true;

        SoalKuis soal = daftarSoal[indeksSoal];
        for (Button btn : btnPilihan) {
            btn.setEnabled(false);
        }

        btnPilihan[soal.jawabanBenar].setBackgroundColor(Color.parseColor("#2E7D32"));

        if (pilihanUser == soal.jawabanBenar) {
            skor += 20;
            tvStatus.setText("Benar! (+20 poin)");
            tvStatus.setTextColor(Color.parseColor("#81C784"));
        } else {
            btnPilihan[pilihanUser].setBackgroundColor(Color.parseColor("#C62828"));
            tvStatus.setText("Kurang tepat. Jawaban benar: " + soal.pilihan[soal.jawabanBenar]);
            tvStatus.setTextColor(Color.parseColor("#EF9A9A"));
        }

        indeksSoal++;
        btnBerikutnya.setEnabled(true);
        if (indeksSoal >= daftarSoal.length) {
            btnBerikutnya.setText("Lihat Hasil Akhir");
        } else if (indeksSoal == daftarSoal.length - 1) {
            btnBerikutnya.setText("Soal Terakhir");
        }
    }

    private void mulaiUlang() {
        tvInfo.setText("Kuis Selesai");
        tvPertanyaan.setText("Skor Akhir Kamu: " + skor + " dari " + (daftarSoal.length * 20));
        tvStatus.setText("Tekan tombol di bawah untuk bermain lagi.");
        tvStatus.setTextColor(Color.parseColor("#03DAC5"));

        for (Button btn : btnPilihan) {
            btn.setVisibility(View.GONE);
        }

        for (Button btn : btnPilihan) {
            btn.setVisibility(View.VISIBLE);
        }
        // Sembunyikan tombol pilihan saat layar hasil akhir
        for (Button btn : btnPilihan) {
            btn.setVisibility(View.GONE);
        }

        btnBerikutnya.setText("Main Lagi");
        btnBerikutnya.setEnabled(true);
        indeksSoal = 0;
        skor = 0;
    }

    private int dp(int nilai) {
        return Math.round(nilai * getResources().getDisplayMetrics().density);
    }

    private LinearLayout.LayoutParams params(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
        lp.setMargins(l, t, r, b);
        return lp;
     }
}