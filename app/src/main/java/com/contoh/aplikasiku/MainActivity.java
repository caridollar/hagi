package com.contoh.aplikasiku;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    // Data Soal Kuis: {Pertanyaan, Pilihan A, Pilihan B, Pilihan C, Pilihan D, Jawaban Benar}
    private String[][] soalList = {
        {
            "Alat berbentuk spons lembut yang biasanya dipakai untuk meratakan foundation atau BB cream adalah...",
            "Pinset", "Beauty Blender", "Curling Iron", "Nail Buffer", "Beauty Blender"
        },
        {
            "Apa fungsi utama dari 'Eyelash Curler'?",
            "Menghapus kuteks", "Melentikkan bulu mata", "Merapikan alis", "Mengeringkan cat kuku", "Melentikkan bulu mata"
        },
        {
            "Alat untuk merapikan atau mencabut bulu alis yang berlebih disebut...",
            "Spoolie", "Pinset (Tweezers)", "Jade Roller", "Lip Brush", "Pinset (Tweezers)"
        },
        {
            "Sikat kecil berbentuk seperti sikat maskara yang dipakai untuk menyisir alis adalah...",
            "Spoolie", "Caboki", "Puff Bedak", "Fan Brush", "Spoolie"
        },
        {
            "Alat elektronik yang digunakan untuk meluruskan rambut adalah...",
            "Hair Dryer", "Curling Iron", "Catokan (Hair Straightener)", "Facial Steamer", "Catokan (Hair Straightener)"
        },
        {
            "Kapas khusus yang tidak mudah berserabut untuk membersihkan sisa makeup biasanya disebut...",
            "Tisu Basah", "Kapas Wajah", "Micellar Pad", "Sheet Mask", "Kapas Wajah"
        },
        {
            "Alat pijat wajah dari batu giok yang berfungsi melancarkan peredaran darah adalah...",
            "Gua Sha / Jade Roller", "Dermaroller", "Blackhead Extractor", "Pore Vacuum", "Gua Sha / Jade Roller"
        },
        {
            "Apa nama alat kecil untuk mengikir dan menghaluskan permukaan kuku?",
            "Gunting Kuku", "Cuticle Pusher", "Kikir Kuku (Nail File)", "Pusher", "Kikir Kuku (Nail File)"
        }
    };

    private int indexSoal = 0;
    private int skor = 0;
    private boolean sedangTransisi = false;

    private TextView tvInfoSkor, tvPertanyaan, tvNomor;
    private Button[] btnPilihan = new Button[4];
    private Button btnRestart;
    private LinearLayout layoutUtama, layoutGame, layoutSelesai;
    private TextView tvHasilAkhir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Wadah Scroll agar aman di semua ukuran layar
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(Color.parseColor("#FFF0F5")); // Warna pink pastel

        layoutUtama = new LinearLayout(this);
        layoutUtama.setOrientation(LinearLayout.VERTICAL);
        layoutUtama.setPadding(50, 80, 50, 50);
        layoutUtama.setGravity(Gravity.CENTER_HORIZONTAL);
        scrollView.addView(layoutUtama);

        // Judul Aplikasi
        TextView tvJudul = new TextView(this);
        tvJudul.setText("✨ Kuis Alat-Alat Cewek ✨");
        tvJudul.setTextSize(24);
        tvJudul.setTypeface(null, Typeface.BOLD);
        tvJudul.setTextColor(Color.parseColor("#C2185B"));
        tvJudul.setGravity(Gravity.CENTER);
        tvJudul.setPadding(0, 0, 0, 40);
        layoutUtama.addView(tvJudul);

        // --- LAYOUT GAME ---
        layoutGame = new LinearLayout(this);
        layoutGame.setOrientation(LinearLayout.VERTICAL);
        layoutGame.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

         // Baris Info (Nomor Soal & Skor)
        LinearLayout layoutInfo = new LinearLayout(this);
        layoutInfo.setOrientation(LinearLayout.HORIZONTAL);
        layoutInfo.setPadding(0, 0, 0, 30);

        tvNomor = new TextView(this);
        tvNomor.setTextSize(16);
        tvNomor.setTypeface(null, Typeface.BOLD);
        tvNomor.setTextColor(Color.parseColor("#880E4F"));
        tvNomor.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        tvInfoSkor = new TextView(this);
        tvInfoSkor.setTextSize(16);
        tvInfoSkor.setTypeface(null, Typeface.BOLD);
        tvInfoSkor.setTextColor(Color.parseColor("#880E4F"));
        tvInfoSkor.setGravity(Gravity.END);
        tvInfoSkor.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        layoutInfo.addView(tvNomor);
        layoutInfo.addView(tvInfoSkor);
        layoutGame.addView(layoutInfo);

        // Kartu Pertanyaan
        tvPertanyaan = new TextView(this);
        tvPertanyaan.setTextSize(19);
        tvPertanyaan.setTextColor(Color.parseColor("#333333"));
        tvPertanyaan.setGravity(Gravity.CENTER);
        tvPertanyaan.setPadding(40, 60, 40, 60);
        tvPertanyaan.setBackground(buatBackgroundBulat("#FFFFFF", "#F48FB1", 30));

        LinearLayout.LayoutParams paramsSoal = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        paramsSoal.setMargins(0, 0, 0, 50);
        tvPertanyaan.setLayoutParams(paramsSoal);
        layoutGame.addView(tvPertanyaan);

        // Membuat 4 Tombol Pilihan Ganda
        for (int i = 0; i < 4; i++) {
            final int indexBtn = i;
            btnPilihan[i] = new Button(this);
            btnPilihan[i].setTextSize(16);
            btnPilihan[i].setAllCaps(false);
            btnPilihan[i].setTextColor(Color.parseColor("#880E4F"));
            btnPilihan[i].setBackground(buatBackgroundBulat("#FCE4EC", "#EC407A", 25));
            btnPilihan[i].setPadding(20, 30, 20, 30);

            LinearLayout.LayoutParams paramsBtn = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            paramsBtn.setMargins(0, 0, 0, 25);
            btnPilihan[i].setLayoutParams(paramsBtn);

            btnPilihan[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cekJawaban(btnPilihan[indexBtn]);
                }
            });

            layoutGame.addView(btnPilihan[i]);
        }
        layoutUtama.addView(layoutGame);

        // --- LAYOUT SELESAI ---
        layoutSelesai = new LinearLayout(this);
        layoutSelesai.setOrientation(LinearLayout.VERTICAL);
        layoutSelesai.setGravity(Gravity.CENTER);
        layoutSelesai.setVisibility(View.GONE);
        layoutSelesai.setPadding(40, 80, 40, 40);
        layoutSelesai.setBackground(buatBackgroundBulat("#FFFFFF", "#F48FB1", 30));

        tvHasilAkhir = new TextView(this);
        tvHasilAkhir.setTextSize(22);
        tvHasilAkhir.setTypeface(null, Typeface.BOLD);
        tvHasilAkhir.setTextColor(Color.parseColor("#C2185B"));
        tvHasilAkhir.setGravity(Gravity.CENTER);
        tvHasilAkhir.setPadding(0, 0, 0, 50);
        layoutSelesai.addView(tvHasilAkhir);

        btnRestart = new Button(this);
        btnRestart.setText("Main Lagi");
        btnRestart.setTextSize(18);
        btnRestart.setAllCaps(false);
        btnRestart.setTextColor(Color.WHITE);
        btnRestart.setBackground(buatBackgroundBulat("#EC407A", "#C2185B", 30));
        btnRestart.setPadding(60, 25, 60, 25);
        btnRestart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mulaiUlang();
            }
        });
        layoutSelesai.addView(btnRestart);
         layoutUtama.addView(layoutSelesai);

        // Tampilkan layar menggunakan layout programatik
        setContentView(scrollView);

        // Mulai soal pertama
        tampilkanSoal();
    }

    private void tampilkanSoal() {
        if (indexSoal < soalList.length) {
            sedangTransisi = false;
            tvNomor.setText("Soal: " + (indexSoal + 1) + "/" + soalList.length);
            tvInfoSkor.setText("Skor: " + skor);
            tvPertanyaan.setText(soalList[indexSoal][0]);

            for (int i = 0; i < 4; i++) {
                btnPilihan[i].setText(soalList[indexSoal][i + 1]);
                btnPilihan[i].setBackground(buatBackgroundBulat("#FCE4EC", "#EC407A", 25));
                btnPilihan[i].setTextColor(Color.parseColor("#880E4F"));
            }
        } else {
            layoutGame.setVisibility(View.GONE);
            layoutSelesai.setVisibility(View.VISIBLE);
            int nilaiAkhir = (int) (((double) skor / soalList.length) * 100);
            tvHasilAkhir.setText("Kuis Selesai!\n\nSkor Benar: " + skor + " dari " + soalList.length + "\nNilai Kamu: " + nilaiAkhir);
        }
    }

    private void cekJawaban(Button tombolDipilih) {
        if (sedangTransisi) return;
        sedangTransisi = true;

        String jawabanUser = tombolDipilih.getText().toString();
        String jawabanBenar = soalList[indexSoal][5];

        if (jawabanUser.equals(jawabanBenar)) {
            skor++;
            tombolDipilih.setBackground(buatBackgroundBulat("#C8E6C9", "#4CAF50", 25));
            tombolDipilih.setTextColor(Color.parseColor("#1B5E20"));
            Toast.makeText(this, "Benar! ✨", Toast.LENGTH_SHORT).show();
        } else {
            tombolDipilih.setBackground(buatBackgroundBulat("#FFCDD2", "#F44336", 25));
            tombolDipilih.setTextColor(Color.parseColor("#B71C1C"));
            Toast.makeText(this, "Kurang tepat! Jawabannya: " + jawabanBenar, Toast.LENGTH_SHORT).show();

            // Sorot jawaban yang benar
            for (Button btn : btnPilihan) {
                if (btn.getText().toString().equals(jawabanBenar)) {
                    btn.setBackground(buatBackgroundBulat("#C8E6C9", "#4CAF50", 25));
                    btn.setTextColor(Color.parseColor("#1B5E20"));
                }
            }
        }

        // Jeda 1.2 detik sebelum pindah ke soal berikutnya
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                indexSoal++;
                tampilkanSoal();
            }
        }, 1200);
    }

    private void mulaiUlang() {
        indexSoal = 0;
        skor = 0;
        layoutSelesai.setVisibility(View.GONE);
        layoutGame.setVisibility(View.VISIBLE);
        tampilkanSoal();
    }

    // Helper untuk membuat sudut melengkung dan garis tepi tanpa file drawable XML
    private GradientDrawable buatBackgroundBulat(String warnaIsi, String warnaGaris, float radius) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(warnaIsi));
        gd.setCornerRadius(radius);
        gd.setStroke(4, Color.parseColor(warnaGaris));
        return gd;
     }
}