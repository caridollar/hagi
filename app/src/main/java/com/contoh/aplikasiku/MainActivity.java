package com.contoh.aplikasiku;

import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer audioQuiz;
    private TextView tvStatus, tvScore, tvQuestion;
    private Button[] optionButtons = new Button[4];
    private Button btnToggleAudio, btnRestart;

    private final String[] questions = {
        "1. Alat musik petik bertali enam yang sering dipakai mengiringi lagu akustik adalah?",
        "2. Tanda tempo yang menunjukkan kecepatan lagu sedang adalah?",
        "3. Tangga nada yang hanya terdiri dari lima nada pokok disebut?",
        "4. Instrumen perkusi bernada yang dimainkan dengan cara dipukul menggunakan stik adalah?"
    };

    private final String[][] options = {
        {"Biola", "Gitar", "Cello", "Harpa"},
        {"Allegro", "Largo", "Moderato", "Presto"},
        {"Diatonis", "Kromatis", "Pentatonis", "Mayor"},
        {"Simbal", "Triangle", "Marimba", "Tamborin"}
    };

    private final int[] correctAnswers = {1, 2, 2, 2};

    private int currentIndex = 0;
    private int score = 0;
    private boolean isMuted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.parseColor("#121212"));
        rootLayout.setPadding(48, 64, 48, 64);
        rootLayout.setGravity(Gravity.CENTER_HORIZONTAL);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams topBarParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        topBarParams.bottomMargin = 32;
        topBar.setLayoutParams(topBarParams);

        tvScore = new TextView(this);
        tvScore.setTextColor(Color.parseColor("#BB86FC"));
        tvScore.setTextSize(18f);
        tvScore.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams scoreParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        tvScore.setLayoutParams(scoreParams);

        btnToggleAudio = new Button(this);
        btnToggleAudio.setText("Audio: ON");
        btnToggleAudio.setTextColor(Color.WHITE);
        btnToggleAudio.setBackgroundColor(Color.parseColor("#2C2C2C"));
        btnToggleAudio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleAudio();
            }
        });

        topBar.addView(tvScore);
        topBar.addView(btnToggleAudio);
        rootLayout.addView(topBar);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("KUIS MUSIK");
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(26f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        titleParams.bottomMargin = 24;
        tvTitle.setLayoutParams(titleParams);
        rootLayout.addView(tvTitle);

        tvQuestion = new TextView(this);
        tvQuestion.setTextColor(Color.parseColor("#E0E0E0"));
        tvQuestion.setTextSize(18f);
        tvQuestion.setLineSpacing(8f, 1.2f);
        LinearLayout.LayoutParams questionParams = new  LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        questionParams.bottomMargin = 36;
        tvQuestion.setLayoutParams(questionParams);
        rootLayout.addView(tvQuestion);

        for (int i = 0; i < 4; i++) {
            final int optionIndex = i;
            Button btn = new Button(this);
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(16f);
            btn.setAllCaps(false);
            btn.setBackgroundColor(Color.parseColor("#1F1F1F"));
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            btnParams.bottomMargin = 20;
            btn.setLayoutParams(btnParams);
            btn.setPadding(24, 32, 24, 32);

            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    checkAnswer(optionIndex);
                }
            });

            optionButtons[i] = btn;
            rootLayout.addView(btn);
        }

        tvStatus = new TextView(this);
        tvStatus.setTextColor(Color.parseColor("#03DAC6"));
        tvStatus.setTextSize(16f);
        tvStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        statusParams.topMargin = 16;
        statusParams.bottomMargin = 24;
        tvStatus.setLayoutParams(statusParams);
        rootLayout.addView(tvStatus);

        btnRestart = new Button(this);
        btnRestart.setText("Main Lagi");
        btnRestart.setTextColor(Color.BLACK);
        btnRestart.setBackgroundColor(Color.parseColor("#03DAC6"));
        btnRestart.setVisibility(View.GONE);
        btnRestart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                restartGame();
            }
        });
        rootLayout.addView(btnRestart);

        setContentView(rootLayout);

        initAudioQuiz();
        loadQuestion();
    }

    private void initAudioQuiz() {
        audioQuiz = MediaPlayer.create(this, R.raw.audio_quiz);
        if (audioQuiz != null) {
            audioQuiz.setLooping(true);
            if (!isMuted) {
                audioQuiz.start();
            }
        }
    }

    private void toggleAudio() {
        isMuted = !isMuted;
        if (audioQuiz != null) {
            if (isMuted) {
                audioQuiz.pause();
                btnToggleAudio.setText("Audio: OFF");
            } else {
                audioQuiz.start();
                btnToggleAudio.setText("Audio: ON");
            }
        }
    }

    private void loadQuestion() {
        tvScore.setText("Skor: " + score);
        tvStatus.setText("");

        if (currentIndex < questions.length) {
            tvQuestion.setText(questions[currentIndex]);
            for (int i = 0; i < 4; i++) {
                optionButtons[i].setText(options[currentIndex][i]);
                optionButtons[i].setEnabled(true);
                optionButtons[i].setBackgroundColor(Color.parseColor("#1F1F1F"));
            }
        } else {
            showFinishScreen();
        }
    }

    private void checkAnswer(int selectedIndex) {
        for (Button btn : optionButtons) {
            btn.setEnabled(false);
        }

        if (selectedIndex == correctAnswers[currentIndex]) {
            score += 25;
            optionButtons[selectedIndex].setBackgroundColor(Color.parseColor("#1B5E20"));
            tvStatus.setText("Benar! +25 poin");
        } else {
            optionButtons[selectedIndex].setBackgroundColor(Color.parseColor("#B71C1C"));
             optionButtons[correctAnswers[currentIndex]].setBackgroundColor(Color.parseColor("#1B5E20"));
            tvStatus.setText("Kurang tepat! Jawaban benar: " + options[currentIndex][correctAnswers[currentIndex]]);
        }

        tvScore.setText("Skor: " + score);

        tvQuestion.postDelayed(new Runnable() {
            @Override
            public void run() {
                currentIndex++;
                loadQuestion();
            }
        }, 1200);
    }

    private void showFinishScreen() {
        tvQuestion.setText("Kuis Selesai! Total skor kamu: " + score + " dari " + (questions.length * 25));
        for (Button btn : optionButtons) {
            btn.setVisibility(View.GONE);
        }
        tvStatus.setText("Audio latar tetap diputar di latar belakang.");
        btnRestart.setVisibility(View.VISIBLE);
    }

    private void restartGame() {
        score = 0;
        currentIndex = 0;
        btnRestart.setVisibility(View.GONE);
        for (Button btn : optionButtons) {
            btn.setVisibility(View.VISIBLE);
        }
        loadQuestion();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (audioQuiz != null && audioQuiz.isPlaying()) {
            audioQuiz.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (audioQuiz != null && !isMuted && !audioQuiz.isPlaying()) {
            audioQuiz.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (audioQuiz != null) {
            audioQuiz.release();
            audioQuiz = null;
        }
     }
}