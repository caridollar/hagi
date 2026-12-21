package com.contoh.aplikasiku;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer bgMusicPlayer;
    private LinearLayout rootLayout;
    private TextView tvStatus, tvQuestion, tvScore;
    private Button[] optionButtons = new Button[4];
    private Button btnBackToMenu;

    private List<Question> activeQuestions = new ArrayList<>();
    private int currentIndex = 0;
    private int score = 0;
    private String currentLevelName = "";

    private static class Question {
        String level;
        String prompt;
        String[] options;
        int correctIndex;

        Question(String level, String prompt, String[] options, int correctIndex) {
            this.level = level;
            this.prompt = prompt;
            this.options = options;
            this.correctIndex = correctIndex;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        startBackgroundMusic();
        buildGameUI();
        showLevelMenu();
    }

    private void startBackgroundMusic() {
        try {
            int resId = getResources().getIdentifier("kuis", "raw", getPackageName());
            if (resId != 0) {
                bgMusicPlayer = MediaPlayer.create(this, resId);
                if (bgMusicPlayer != null) {
                    bgMusicPlayer.setLooping(true);
                    bgMusicPlayer.setVolume(0.45f, 0.45f);
                    bgMusicPlayer.start();
                }
            } else {
                Toast.makeText(this, "File res/raw/kuis.m4a belum ditemukan", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Gagal memutar kuis.m4a: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void buildGameUI() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        scrollView.setBackgroundColor(Color.parseColor("#121212"));

        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        rootLayout.setPadding(48, 64, 48, 64);
        rootLayout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("GAME KUIS MUSIK");
        tvTitle.setTextSize(26f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setTextColor(Color.parseColor("#BB86FC"));
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setPadding(0, 0, 0, 24);
        rootLayout.addView(tvTitle);

        tvStatus = new TextView(this);
        tvStatus.setTextSize(15f);
        tvStatus.setTextColor(Color.parseColor("#03DAC6"));
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(0, 0, 0, 8);
        rootLayout.addView(tvStatus);

        tvScore = new TextView(this);
        tvScore.setTextSize(16f);
        tvScore.setTypeface(Typeface.DEFAULT_BOLD);
        tvScore.setTextColor(Color.WHITE);
        tvScore.setGravity(Gravity.CENTER);
        tvScore.setPadding(0, 0, 0, 32);
        rootLayout.addView(tvScore);

         tvQuestion = new TextView(this);
        tvQuestion.setTextSize(19f);
        tvQuestion.setTypeface(Typeface.DEFAULT_BOLD);
        tvQuestion.setTextColor(Color.WHITE);
        tvQuestion.setGravity(Gravity.CENTER);
        tvQuestion.setPadding(24, 32, 24, 40);
        rootLayout.addView(tvQuestion);

        for (int i = 0; i < 4; i++) {
            final int optionIdx = i;
            Button btn = new Button(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 12, 0, 12);
            btn.setLayoutParams(params);
            btn.setPadding(32, 28, 32, 28);
            btn.setTextSize(15f);
            btn.setAllCaps(false);
            btn.setTextColor(Color.WHITE);
            btn.setBackground(createButtonBg("#262626", "#3700B3"));
            btn.setOnClickListener(v -> handleAnswer(optionIdx));
            optionButtons[i] = btn;
            rootLayout.addView(btn);
        }

        btnBackToMenu = new Button(this);
        LinearLayout.LayoutParams menuParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        menuParams.setMargins(0, 36, 0, 0);
        btnBackToMenu.setLayoutParams(menuParams);
        btnBackToMenu.setText("Pilih Level");
        btnBackToMenu.setAllCaps(false);
        btnBackToMenu.setTextColor(Color.parseColor("#121212"));
        btnBackToMenu.setTypeface(Typeface.DEFAULT_BOLD);
        btnBackToMenu.setBackground(createButtonBg("#03DAC6", "#018786"));
        btnBackToMenu.setOnClickListener(v -> showLevelMenu());
        rootLayout.addView(btnBackToMenu);

        scrollView.addView(rootLayout);
        setContentView(scrollView);
    }

    private GradientDrawable createButtonBg(String fillHex, String strokeHex) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(24f);
        drawable.setColor(Color.parseColor(fillHex));
        drawable.setStroke(3, Color.parseColor(strokeHex));
        return drawable;
    }

    private void showLevelMenu() {
        tvStatus.setText("Pilih Tingkat Kesulitan");
        tvScore.setText("Musik Latar: kuis.m4a (Loop)");
        tvQuestion.setText("Siap menguji pengetahuan musikmu?\nPilih salah satu level di bawah ini:");

        for (Button btn : optionButtons) {
            btn.setVisibility(View.GONE);
        }
        btnBackToMenu.setVisibility(View.GONE);

        // Gunakan tombol 0, 1, 2 sebagai pilihan level
        optionButtons[0].setVisibility(View.VISIBLE);
        optionButtons[0].setText("Level 1: Gampang");
        optionButtons[0].setBackground(createButtonBg("#1B5E20", "#4CAF50"));
        optionButtons[0].setOnClickListener(v -> startLevel("Gampang"));

        optionButtons[1].setVisibility(View.VISIBLE);
        optionButtons[1].setText("Level 2: Sedang");
        optionButtons[1].setBackground(createButtonBg("#E65100", "#FF9800"));
        optionButtons[1].setOnClickListener(v -> startLevel("Sedang"));

        optionButtons[2].setVisibility(View.VISIBLE);
        optionButtons[2].setText("Level 3: Lumayan Susah");
        optionButtons[2].setBackground(createButtonBg("#880E4F", "#E91E63"));
        optionButtons[2].setOnClickListener(v -> startLevel("Lumayan Susah"));
    }

    private void startLevel(String levelName) {
        currentLevelName = levelName;
        currentIndex = 0;
        score = 0;
        activeQuestions = getQuestionsByLevel(levelName);
        Collections.shuffle(activeQuestions);

        for (int i = 0; i < optionButtons.length; i++) {
            final int idx = i;
            optionButtons[i].setVisibility(View.VISIBLE);
            optionButtons[i].setBackground(createButtonBg("#262626", "#BB86FC"));
             optionButtons[i].setOnClickListener(v -> handleAnswer(idx));
        }
        btnBackToMenu.setVisibility(View.VISIBLE);

        displayCurrentQuestion();
    }

    private void displayCurrentQuestion() {
        if (currentIndex >= activeQuestions.size()) {
            showResult();
            return;
        }

        Question q = activeQuestions.get(currentIndex);
        tvStatus.setText("Level: " + currentLevelName + "  |  Soal " + (currentIndex + 1) + "/" + activeQuestions.size());
        tvScore.setText("Skor: " + score);
        tvQuestion.setText(q.prompt);

        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(q.options[i]);
            optionButtons[i].setEnabled(true);
            optionButtons[i].setBackground(createButtonBg("#262626", "#BB86FC"));
        }
    }

    private void handleAnswer(int chosenIndex) {
        Question q = activeQuestions.get(currentIndex);
        for (Button btn : optionButtons) {
            btn.setEnabled(false);
        }

        if (chosenIndex == q.correctIndex) {
            score += 10;
            optionButtons[chosenIndex].setBackground(createButtonBg("#1B5E20", "#66BB6A"));
            Toast.makeText(this, "Benar! +10", Toast.LENGTH_SHORT).show();
        } else {
            optionButtons[chosenIndex].setBackground(createButtonBg("#B71C1C", "#EF5350"));
            optionButtons[q.correctIndex].setBackground(createButtonBg("#1B5E20", "#66BB6A"));
            Toast.makeText(this, "Kurang tepat!", Toast.LENGTH_SHORT).show();
        }

        tvScore.setText("Skor: " + score);
        tvQuestion.postDelayed(() -> {
            currentIndex++;
            displayCurrentQuestion();
        }, 900);
    }

    private void showResult() {
        int maxScore = activeQuestions.size() * 10;
        tvStatus.setText("Selesai - Level " + currentLevelName);
        tvScore.setText("Skor Akhir: " + score + " / " + maxScore);
        tvQuestion.setText("Permainan selesai! Kamu meraih " + score + " poin di level " + currentLevelName + ".");

        for (Button btn : optionButtons) {
            btn.setVisibility(View.GONE);
        }
        btnBackToMenu.setVisibility(View.VISIBLE);
    }

    private List<Question> getQuestionsByLevel(String level) {
        List<Question> list = new ArrayList<>();

        if ("Gampang".equals(level)) {
            list.add(new Question("Gampang", "Alat musik yang dimainkan dengan cara dipetik adalah...",
                    new String[]{"Drum", "Gitar", "Terompet", "Biola"}, 1));
            list.add(new Question("Gampang", "Berapa jumlah nada dasar dalam tangga nada diatonis mayor (do-re-mi-fa-sol-la-si-do)?",
                    new String[]{"5 nada", "7 nada", "8 nada", "12 nada"}, 1));
            list.add(new Question("Gampang", "Alat musik tradisional Indonesia yang terbuat dari bambu dan digoyangkan adalah...",
                    new String[]{"Angklung", "Kendang", "Sasando", "Tifa"}, 0));
            list.add(new Question("Gampang", "Suara penyanyi wanita dengan wilayah nada tinggi disebut...",
                    new String[]{"Bass", "Bariton", "Sopran", "Tenor"}, 2));
        } else if ("Sedang".equals(level)) {
            list.add(new Question("Sedang", "Tanda birama 4/4 artinya dalam satu birama terdapat...",
                    new String[]{"4 ketukan, nilai 1/4 tiap ketuk", "3 ketukan, nilai 1/4 tiap ketuk", "4 ketukan, nilai 1/2 tiap ketuk", "2 ketukan, nilai 1/8 tiap ketuk"}, 0));
            list.add(new Question("Sedang", "Alat musik petik tradisional dari Nusa Tenggara Timur berbentuk seperti kipas adalah...",
                    new String[]{"Kolintang", "Sasando", "Gambus", "Rebab"}, 1));
            list.add(new Question("Sedang", "Istilah tempo musik yang berarti cepat dan hidup adalah...",
                    new String[]{"Largo", "Adagio", "Allegro", "Andante"}, 2));
            list.add(new Question("Sedang", "Not balok yang berbentuk bulat kosong tanpa tangkai bernilai...",
                     new String[]{"1 ketuk", "2 ketuk", "4 ketuk", "1/2 ketuk"}, 2));
        } else {
            list.add(new Question("Lumayan Susah", "Tangga nada C mayor memiliki berapa tanda kres (#) atau mol (b)?",
                    new String[]{"1 kres", "2 mol", "Tidak ada kres maupun mol", "1 mol"}, 2));
            list.add(new Question("Lumayan Susah", "Interval dari nada C ke G dalam tangga nada mayor disebut...",
                    new String[]{"Major Third", "Perfect Fourth", "Perfect Fifth", "Minor Sixth"}, 2));
            list.add(new Question("Lumayan Susah", "Tanda dinamika 'piano' (p) menandakan permainan musik dengan volume...",
                    new String[]{"Sangat keras", "Pelan / lembut", "Semakin keras", "Sedang"}, 1));
            list.add(new Question("Lumayan Susah", "Komposer klasik asal Jerman yang menulis 'Für Elise' dan Simfoni ke-9 adalah...",
                    new String[]{"Wolfgang Amadeus Mozart", "Johann Sebastian Bach", "Ludwig van Beethoven", "Frédéric Chopin"}, 2));
        }

        return list;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (bgMusicPlayer != null && bgMusicPlayer.isPlaying()) {
            bgMusicPlayer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bgMusicPlayer != null && !bgMusicPlayer.isPlaying()) {
            bgMusicPlayer.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bgMusicPlayer != null) {
            bgMusicPlayer.stop();
            bgMusicPlayer.release();
            bgMusicPlayer = null;
        }
     }
}