package com.contoh.aplikasiku;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static class Soal {
        final String pertanyaan;
        final String[] pilihan;
        final int jawabanBenar;

        Soal(String pertanyaan, String[] pilihan, int jawabanBenar) {
            this.pertanyaan = pertanyaan;
            this.pilihan = pilihan;
            this.jawabanBenar = jawabanBenar;
        }
    }

    private final Soal[] daftarSoal = {
        new Soal("Rukun Islam yang pertama adalah...",
            new String[]{"Shalat", "Syahadat", "Zakat", "Puasa"}, 1),
        new Soal("Kitab suci yang diturunkan kepada Nabi Muhammad SAW adalah...",
            new String[]{"Injil", "Taurat", "Zabur", "Al-Qur'an"}, 3),
        new Soal("Jumlah rakaat shalat wajib Subuh adalah...",
            new String[]{"2 rakaat", "3 rakaat", "4 rakaat", "1 rakaat"}, 0),
        new Soal("Puasa Ramadhan diwajibkan pada bulan...",
            new String[]{"Syawal", "Muharram", "Ramadhan", "Dzulhijjah"}, 2),
        new Soal("Nabi yang dikenal sebagai Ulul Azmi dan membangun Ka'bah bersama putranya Ismail adalah...",
            new String[]{"Nabi Musa AS", "Nabi Ibrahim AS", "Nabi Isa AS", "Nabi Nuh AS"}, 1)
    };

    private int indeksSoal = 0;
    private int skor = 0;
    private boolean sedangMenjawab = false;

    private TextView tvStatus;
    private TextView tvPertanyaan;
    private TextView tvFeedback;
    private Button[] btnPilihan = new Button[4];
    private Button btnUlang;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.parseColor("#0F2A24"));
        int pad = dp(20);
        rootLayout.setPadding(pad, pad, pad, pad);
        rootLayout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView tvJudul = new TextView(this);
        tvJudul.setText("KUIS ISLAMI");
        tvJudul.setTextColor(Color.parseColor("#F5C451"));
        tvJudul.setTextSize(24f);
        tvJudul.setTypeface(null, Typeface.BOLD);
        tvJudul.setGravity(Gravity.CENTER);
        rootLayout.addView(tvJudul);

        tvStatus = new TextView(this);
        tvStatus.setTextColor(Color.parseColor("#D8EAE5"));
        tvStatus.setTextSize(15f);
        tvStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = dp(8);
        statusParams.bottomMargin = dp(18);
        rootLayout.addView(tvStatus, statusParams);

        LinearLayout cardSoal = new LinearLayout(this);
        cardSoal.setOrientation(LinearLayout.VERTICAL);
        cardSoal.setBackground(buatBackground("#183E35", "#2B6456", 16f));
        cardSoal.setPadding(dp(18), dp(22), dp(18), dp(22));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(18);
        rootLayout.addView(cardSoal, cardParams);

        tvPertanyaan = new TextView(this);
        tvPertanyaan.setTextColor(Color.WHITE);
        tvPertanyaan.setTextSize(18f);
        tvPertanyaan.setTypeface(null, Typeface.BOLD);
        tvPertanyaan.setLineSpacing(dp(4), 1.1f);
         cardSoal.addView(tvPertanyaan);

        for (int i = 0; i < 4; i++) {
            final int posisi = i;
            Button btn = new Button(this);
            btn.setAllCaps(false);
            btn.setTextSize(15f);
            btn.setTextColor(Color.WHITE);
            btn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            btn.setPadding(dp(16), dp(14), dp(16), dp(14));
            btn.setBackground(buatBackground("#1D4A3F", "#387D6B", 12f));

            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            btnParams.bottomMargin = dp(10);

            btn.setOnClickListener(v -> periksaJawaban(posisi));
            btnPilihan[i] = btn;
            rootLayout.addView(btn, btnParams);
        }

        tvFeedback = new TextView(this);
        tvFeedback.setTextSize(15f);
        tvFeedback.setTypeface(null, Typeface.BOLD);
        tvFeedback.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fbParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        fbParams.topMargin = dp(8);
        fbParams.bottomMargin = dp(12);
        rootLayout.addView(tvFeedback, fbParams);

        btnUlang = new Button(this);
        btnUlang.setText("Main Lagi");
        btnUlang.setAllCaps(false);
        btnUlang.setTextSize(15f);
        btnUlang.setTypeface(null, Typeface.BOLD);
        btnUlang.setTextColor(Color.parseColor("#0F2A24"));
        btnUlang.setBackground(buatBackground("#F5C451", "#FFE082", 12f));
        btnUlang.setVisibility(View.GONE);
        btnUlang.setOnClickListener(v -> mulaiKuisBaru());
        rootLayout.addView(btnUlang, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(rootLayout);
        mulaiKuisBaru();
    }

    private void mulaiKuisBaru() {
        handler.removeCallbacksAndMessages(null);
        indeksSoal = 0;
        skor = 0;
        btnUlang.setVisibility(View.GONE);
        for (Button btn : btnPilihan) {
            btn.setVisibility(View.VISIBLE);
        }
        tampilkanSoal();
    }

    private void tampilkanSoal() {
        sedangMenjawab = false;
        Soal soalSaatIni = daftarSoal[indeksSoal];

        tvStatus.setText("Soal " + (indeksSoal + 1) + " / " + daftarSoal.length + "   |   Skor: " + skor);
        tvPertanyaan.setText(soalSaatIni.pertanyaan);
        tvFeedback.setText("");

        String[] huruf = {"A. ", "B. ", "C. ", "D. "};
        for (int i = 0; i < 4; i++) {
            btnPilihan[i].setEnabled(true);
            btnPilihan[i].setText(huruf[i] + soalSaatIni.pilihan[i]);
            btnPilihan[i].setBackground(buatBackground("#1D4A3F", "#387D6B", 12f));
        }
    }

    private void periksaJawaban(int pilihanUser) {
        if (sedangMenjawab) return;
        sedangMenjawab = true;

        for (Button btn : btnPilihan) {
            btn.setEnabled(false);
        }

        Soal soalSaatIni = daftarSoal[indeksSoal];
        if (pilihanUser == soalSaatIni.jawabanBenar) {
            skor += 20;
            btnPilihan[pilihanUser].setBackground(buatBackground("#1E7E48", "#2EA863", 12f));
            tvFeedback.setTextColor(Color.parseColor("#6EE7A0"));
            tvFeedback.setText("MasyaAllah, jawaban benar! (+20)");
        } else {
            btnPilihan[pilihanUser].setBackground(buatBackground("#9E2A2B", "#C93B3C", 12f));
            btnPilihan[soalSaatIni.jawabanBenar].setBackground(buatBackground("#1E7E48", "#2EA863", 12f));
            tvFeedback.setTextColor(Color.parseColor("#FCA5A5"));
            tvFeedback.setText("Kurang tepat. Jawaban: " + soalSaatIni.pilihan[soalSaatIni.jawabanBenar]);
        }

        tvStatus.setText("Soal " + (indeksSoal + 1) + " / " + daftarSoal.length + "   |   Skor: " + skor);

         handler.postDelayed(() -> {
            indeksSoal++;
            if (indeksSoal < daftarSoal.length) {
                tampilkanSoal();
            } else {
                tampilkanHasilAkhir();
            }
        }, 1400);
    }

    private void tampilkanHasilAkhir() {
        tvStatus.setText("Kuis Selesai   |   Skor Akhir: " + skor);
        tvPertanyaan.setText("Alhamdulillah, kamu telah menyelesaikan semua soal kuis Islami.");

        String pesan;
        if (skor >= 80) {
            pesan = "Luar biasa! Nilai kamu " + skor + " dari " + (daftarSoal.length * 20) + ".";
        } else if (skor >= 60) {
            pesan = "Bagus! Nilai kamu " + skor + " dari " + (daftarSoal.length * 20) + ". Terus tingkatkan!";
        } else {
            pesan = "Nilai kamu " + skor + " dari " + (daftarSoal.length * 20) + ". Yuk coba lagi!";
        }

        tvFeedback.setTextColor(Color.parseColor("#F5C451"));
        tvFeedback.setText(pesan);

        for (Button btn : btnPilihan) {
            btn.setVisibility(View.GONE);
        }
        btnUlang.setVisibility(View.VISIBLE);
    }

    private GradientDrawable buatBackground(String warnaIsi, String warnaBorder, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(warnaIsi));
        drawable.setStroke(dp(1), Color.parseColor(warnaBorder));
        drawable.setCornerRadius(dp((int) radiusDp));
        return drawable;
    }

    private int dp(int nilai) {
        return Math.round(nilai * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
     }
}