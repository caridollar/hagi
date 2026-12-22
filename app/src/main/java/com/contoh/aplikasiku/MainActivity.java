package com.contoh.aplikasiku;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvLevel, tvSkor, tvSoal, tvFeedback;
    private Button[] btnOpsi = new Button[4];
    private Button btnLanjut;

    // 10 Level: Level 1 (mudah) -> Level 10 (sangat menantang)
    private String[] soalList = {
        // Level 1
        "Alat musik petik bertali enam yang populer di berbagai genre adalah?",
        // Level 2
        "Pencipta lagu nasional 'Indonesia Raya' adalah?",
        // Level 3
        "Tanda diam penuh (whole rest) pada birama 4/4 bernilai berapa ketukan?",
        // Level 4
        "Interval dari nada C ke G dalam tangga nada mayor disebut?",
        // Level 5
        "Komposer klasik asal Jerman yang menulis 'Für Elise' dan Simfoni ke-9 adalah?",
        // Level 6
        "Dalam teori musik, tangga nada yang memiliki 5 tanda kres (#) adalah?",
        // Level 7
        "Istilah dinamika 'sforzando' (sfz) menandakan permainan yang?",
        // Level 8
        "Akord triad minor (contoh: A minor) tersusun atas interval apa dari root note?",
        // Level 9
        "Mode tangga nada diatonis yang memiliki setengah langkah (semitone) antara derajat ke-1 dan ke-2 adalah?",
        // Level 10
        "Poliritme 3:2 dalam notasi dan praktik musik sering disebut juga sebagai?"
    };

    private String[][] opsiList = {
        {"Biola", "Gitar", "Drum", "Saxophone"},
        {"Ismail Marzuki", "C. Simanjuntak", "W.R. Supratman", "Kusbini"},
        {"1 ketuk", "2 ketuk", "3 ketuk", "4 ketuk"},
        {"Major Third", "Perfect Fourth", "Perfect Fifth", "Minor Sixth"},
        {"Mozart", "Bach", "Beethoven", "Chopin"},
        {"B Mayor", "F# Mayor", "D Mayor", "Ab Mayor"},
        {"Sangat lembut perlahan", "Tiba-tiba ditekan kuat/aksen", "Melambat bertahap", "Dimainkan staccato pendek"},
        {"Root - Major 3rd - Perfect 5th", "Root - Minor 3rd - Perfect 5th", "Root - Minor 3rd - Diminished 5th", "Root - Major 3rd - Augmented 5th"},
        {"Dorian", "Mixolydian", "Phrygian", "Lydian"},
        {"Hemiola", "Syncopation", "Ostinato", "Rubato"}
    };

    private int[] jawabanBenar = {1, 2, 3, 2, 2, 0, 1, 1, 2, 0};

    private int levelSaatIni = 0; // 0 = Level 1, 9 = Level 10
    private int skor = 0;
    private boolean sudahMenjawab = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(Color.parseColor("#101216"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = dp(18);
        root.setPadding(pad, pad, pad, pad);
        scrollView.addView(root);

        TextView tvJudul = new TextView(this);
        tvJudul.setText("MUSIC QUIZ - 10 LEVELS");
        tvJudul.setTextColor(Color.parseColor("#22C55E"));
        tvJudul.setTextSize(22);
        tvJudul.setTypeface(Typeface.DEFAULT_BOLD);
        tvJudul.setGravity(Gravity.CENTER);
        root.addView(tvJudul);

        LinearLayout infoBar = new LinearLayout(this);
        infoBar.setOrientation(LinearLayout.HORIZONTAL);
        infoBar.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        infoParams.topMargin = dp(10);
        infoParams.bottomMargin = dp(16);
        root.addView(infoBar, infoParams);

        tvLevel = new  TextView(this);
        tvLevel.setTextColor(Color.parseColor("#FACC15"));
        tvLevel.setTextSize(15);
        tvLevel.setTypeface(Typeface.DEFAULT_BOLD);

        tvSkor = new TextView(this);
        tvSkor.setTextColor(Color.parseColor("#CBD5E1"));
        tvSkor.setTextSize(15);
        tvSkor.setTypeface(Typeface.DEFAULT_BOLD);

        LinearLayout.LayoutParams halfParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvLevel.setGravity(Gravity.START);
        tvSkor.setGravity(Gravity.END);
        infoBar.addView(tvLevel, halfParams);
        infoBar.addView(tvSkor, halfParams);

        tvSoal = new TextView(this);
        tvSoal.setTextColor(Color.WHITE);
        tvSoal.setTextSize(18);
        tvSoal.setTypeface(Typeface.DEFAULT_BOLD);
        tvSoal.setGravity(Gravity.CENTER);
        tvSoal.setBackgroundColor(Color.parseColor("#1E2430"));
        tvSoal.setPadding(dp(16), dp(22), dp(16), dp(22));
        LinearLayout.LayoutParams soalParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        soalParams.bottomMargin = dp(18);
        root.addView(tvSoal, soalParams);

        for (int i = 0; i < 4; i++) {
            final int pilihan = i;
            btnOpsi[i] = new Button(this);
            btnOpsi[i].setTextColor(Color.WHITE);
            btnOpsi[i].setTextSize(15);
            btnOpsi[i].setAllCaps(false);
            btnOpsi[i].setBackgroundColor(Color.parseColor("#273042"));
            btnOpsi[i].setPadding(dp(14), dp(14), dp(14), dp(14));

            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            btnParams.bottomMargin = dp(10);
            root.addView(btnOpsi[i], btnParams);

            btnOpsi[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cekJawaban(pilihan);
                }
            });
        }

        tvFeedback = new TextView(this);
        tvFeedback.setTextSize(14);
        tvFeedback.setTypeface(Typeface.DEFAULT_BOLD);
        tvFeedback.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fbParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        fbParams.topMargin = dp(8);
        fbParams.bottomMargin = dp(14);
        root.addView(tvFeedback, fbParams);

        btnLanjut = new Button(this);
        btnLanjut.setTextColor(Color.BLACK);
        btnLanjut.setTextSize(15);
        btnLanjut.setTypeface(Typeface.DEFAULT_BOLD);
        btnLanjut.setAllCaps(false);
        btnLanjut.setBackgroundColor(Color.parseColor("#22C55E"));
        btnLanjut.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams lanjutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        root.addView(btnLanjut, lanjutParams);

        pasangkanListenerLanjut();
        setContentView(scrollView);
        muatLevel();
    }

    private void muatLevel() {
        sudahMenjawab = false;
        tvFeedback.setText("");
        tvLevel.setText("Level " + (levelSaatIni + 1) + "/10");
        tvSkor.setText("Skor: " + skor);
        tvSoal.setText(soalList[levelSaatIni]);

        for (int i = 0; i < 4; i++) {
            btnOpsi[i].setVisibility(View.VISIBLE);
            btnOpsi[i].setEnabled(true);
            btnOpsi[i].setText(opsiList[levelSaatIni][i]);
            btnOpsi[i].setBackgroundColor(Color.parseColor("#273042"));
            btnOpsi[i].setTextColor(Color.WHITE);
        }

        btnLanjut.setVisibility(View.INVISIBLE);
        btnLanjut.setText(levelSaatIni == soalList.length - 1 ? "Lihat Hasil Akhir" : "Naik ke Level  Berikutnya");
    }

    private void cekJawaban(int pilihan) {
        if (sudahMenjawab) return;
        sudahMenjawab = true;

        int benar = jawabanBenar[levelSaatIni];
        // Poin makin besar seiring naiknya level: 10, 20, ..., 100
        int poinLevel = (levelSaatIni + 1) * 10;

        for (int i = 0; i < 4; i++) {
            btnOpsi[i].setEnabled(false);
        }

        if (pilihan == benar) {
            skor += poinLevel;
            btnOpsi[pilihan].setBackgroundColor(Color.parseColor("#22C55E"));
            btnOpsi[pilihan].setTextColor(Color.BLACK);
            tvFeedback.setText("Tepat! +" + poinLevel + " poin");
            tvFeedback.setTextColor(Color.parseColor("#22C55E"));
        } else {
            btnOpsi[pilihan].setBackgroundColor(Color.parseColor("#EF4444"));
            btnOpsi[benar].setBackgroundColor(Color.parseColor("#22C55E"));
             btnOpsi