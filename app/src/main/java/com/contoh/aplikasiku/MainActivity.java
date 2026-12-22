package com.contoh.aplikasiku;

// Sesuaikan dengan nama package project Anda

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    // Data Soal Kuis Islam
    private String[] questions = {
        "1. Siapakah nabi pertama yang diutus oleh Allah SWT?",
        "2. Berapakah jumlah rakaat sholat wajib dalam sehari semalam?",
        "3. Kitab suci Al-Qur'an diturunkan kepada Nabi Muhammad SAW melalui malaikat?",
        "4. Kota manakah tempat kelahiran Nabi Muhammad SAW?",
        "5. Rukun Islam yang ke-3 adalah?"
    };

    private String[][] options = {
        {"Nabi Adam AS", "Nabi Ibrahim AS", "Nabi Musa AS", "Nabi Nuh AS"},
        {"15 Rakaat", "17 Rakaat", "20 Rakaat", "12 Rakaat"},
        {"Malaikat Mikail", "Malaikat Israfil", "Malaikat Jibril", "Malaikat Izrail"},
        {"Madinah", "Makkah", "Yerusalem", "Mesir"},
        {"Syahadat", "Sholat", "Zakat", "Puasa"}
    };

    private int[] correctAnswers = {0, 1, 2, 1, 2}; // Indeks jawaban benar (0-3)

    private int currentQuestion = 0;
    private int score = 0;

    // Komponen UI
    private LinearLayout mainLayout;
    private TextView tvScore, tvQuestion;
    private Button[] btnOptions = new Button[4];
    private Button btnRestart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Membuat Layout Utama (Vertikal) secara programatik
        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER_HORIZONTAL);
        mainLayout.setPadding(50, 80, 50, 80);
        mainLayout.setBackgroundColor(Color.parseColor("#E8F5E9")); // Hijau lembut islami

        // Judul Aplikasi
        TextView tvTitle = new TextView(this);
        tvTitle.setText("KUIS ISLAM");
        tvTitle.setTextSize(26);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(Color.parseColor("#1B5E20"));
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setPadding(0, 0, 0, 30);
        mainLayout.addView(tvTitle);

        // Teks Skor
        tvScore = new TextView(this);
        tvScore.setText("Skor: 0");
        tvScore.setTextSize(18);
        tvScore.setTextColor(Color.parseColor("#2E7D32"));
        tvScore.setPadding(0, 0, 0, 40);
        mainLayout.addView(tvScore);

        // Teks Pertanyaan
        tvQuestion = new TextView(this);
        tvQuestion.setTextSize(20);
        tvQuestion.setTypeface(null, Typeface.BOLD);
        tvQuestion.setTextColor(Color.parseColor("#212121"));
        tvQuestion.setGravity(Gravity.CENTER);
        tvQuestion.setPadding(20, 20, 20, 60);
        mainLayout.addView(tvQuestion);

        // Membuat 4 Tombol Pilihan Jawaban
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnParams.setMargins(0, 15, 0, 15);

        for (int i = 0; i < 4; i++) {
            btnOptions[i] = new Button(this);
            btnOptions[i].setLayoutParams(btnParams);
            btnOptions[i].setTextSize(16);
            btnOptions[i].setTextColor(Color.WHITE);
            btnOptions[i].setBackgroundColor(Color.parseColor("#388E3C"));
            btnOptions[i].setPadding(20, 30, 20, 30);

            final int selectedIndex = i;
            btnOptions[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    checkAnswer(selectedIndex);
                }
            });
            mainLayout.addView(btnOptions[i]);
        }

        // Tombol  Ulangi Kuis (Disembunyikan di awal)
        btnRestart = new Button(this);
        btnRestart.setText("Ulangi Kuis");
        btnRestart.setLayoutParams(btnParams);
        btnRestart.setTextSize(18);
        btnRestart.setTextColor(Color.WHITE);
        btnRestart.setBackgroundColor(Color.parseColor("#0288D1"));
        btnRestart.setVisibility(View.GONE);
        btnRestart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                restartQuiz();
            }
        });
        mainLayout.addView(btnRestart);

        // Menampilkan layout ke layar
        setContentView(mainLayout);

        // Memuat soal pertama
        loadQuestion();
    }

    private void loadQuestion() {
        if (currentQuestion < questions.length) {
            tvQuestion.setText(questions[currentQuestion]);
            for (int i = 0; i < 4; i++) {
                btnOptions[i].setText(options[currentQuestion][i]);
                btnOptions[i].setVisibility(View.VISIBLE);
            }
            btnRestart.setVisibility(View.GONE);
        } else {
            showResult();
        }
    }

    private void checkAnswer(int selectedIndex) {
        if (selectedIndex == correctAnswers[currentQuestion]) {
            score += 20;
            Toast.makeText(this, "Benar!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Kurang tepat!", Toast.LENGTH_SHORT).show();
        }
        tvScore.setText("Skor: " + score);
        currentQuestion++;
        loadQuestion();
    }

    private void showResult() {
        tvQuestion.setText("Kuis Selesai!\nSkor Akhir Anda: " + score + " / " + (questions.length * 20));
        for (int i = 0; i < 4; i++) {
            btnOptions[i].setVisibility(View.GONE);
        }
        btnRestart.setVisibility(View.VISIBLE);
    }

    private void restartQuiz() {
        currentQuestion = 0;
        score = 0;
        tvScore.setText("Skor: 0");
        loadQuestion();
     }
}