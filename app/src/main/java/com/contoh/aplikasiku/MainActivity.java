package com.contoh.aplikasiku;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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

    private static class Question {
        final String level;
        final String category;
        final String prompt;
        final String[] options;
        final int correctIndex;
        final String explanation;

        Question(String level, String category, String prompt, String[] options, int correctIndex, String explanation) {
            this.level = level;
            this.category = category;
            this.prompt = prompt;
            this.options = options;
            this.correctIndex = correctIndex;
            this.explanation = explanation;
        }
    }

    private final List<Question> questions = new ArrayList<>();
    private int currentIndex = 0;
    private int score = 0;
    private boolean answered = false;

    private TextView tvProgress;
    private TextView tvScore;
    private TextView tvBadge;
    private TextView tvQuestion;
    private TextView tvFeedback;
    private LinearLayout optionsContainer;
    private Button btnNext;
    private final List<Button> optionButtons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initQuestions();
        buildProgrammaticUI();
        renderQuestion();
    }

    private void initQuestions() {
        questions.clear();

        // --- LEVEL 1: GAMPANG ---
        questions.add(new Question(
                "GAMPANG", "Instrumen Dasar",
                "Alat musik manakah yang umumnya memiliki 6 senar dan dimainkan dengan cara dipetik atau digenjreng?",
                new String[]{"Biola", "Gitar Akustik", "Drum", "Flute"},
                1,
                "Gitar akustik standar memiliki 6 senar (E-A-D-G-B-E)."
        ));

        questions.add(new Question(
                "GAMPANG", "Notasi & Ritme",
                "Dalam birama 4/4, berapa ketukan yang dimiliki oleh satu not penuh (whole note)?",
                new String[]{"1 ketuk", "2 ketuk", "4 ketuk", "8 ketuk"},
                2,
                "Not penuh bernilai 4 ketukan dalam birama 4/4."
        ));

        questions.add(new Question(
                "GAMPANG", "Jenis Suara",
                "Istilah untuk suara nyanyian wanita yang paling tinggi jangkauannya adalah...",
                new String[]{"Alto", "Bass", "Tenor", "Sopran"},
                3,
                "Sopran adalah register suara tertinggi pada paduan suara klasik."
        ));

        // --- LEVEL 2: MENENGAH ---
        questions.add(new Question(
                "MENENGAH", "Tangga Nada",
                "Tangga nada C Mayor terdiri dari not apa saja?",
                new String[]{
                        "C - D - E - F - G - A - B - C",
                        "C - D - Eb - F - G - Ab - Bb - C",
                        "C - D - E - F# - G - A - B - C",
                        "C - Db - E - F - G - Ab - B - C"
                },
                0,
                "C Mayor tidak memiliki kres (#) maupun mol (b)."
        ));

        questions.add(new Question(
                "MENENGAH", "Interval",
                "Jarak interval dari not C ke G disebut...",
                new String[]{"Major Third", "Perfect Fifth", "Minor Sixth", "Octave"},
                1,
                "C ke G berjarak 7 semitone, yang merupakan interval Perfect Fifth."
        ));

        questions.add(new Question(
                 "MENENGAH", "Tempo & Dinamika",
                "Tanda dinamika 'piano (p)' dan 'forte (f)' secara berurutan berarti...",
                new String[]{"Cepat dan lambat", "Keras dan lembut", "Lembut dan keras", "Staccato dan legato"},
                2,
                "Piano (p) berarti lembut, sedangkan forte (f) berarti keras."
        ));

        // --- LEVEL 3: LUMAYAN RUMIT ---
        questions.add(new Question(
                "LUMAYAN RUMIT", "Akord & Harmoni",
                "Not penyusun akord G Mayor 7 (Gmaj7) adalah...",
                new String[]{
                        "G - B - D - F",
                        "G - Bb - D - F",
                        "G - B - D - F#",
                        "G - B - D# - F#"
                },
                2,
                "Gmaj7 terdiri dari root (G), major 3rd (B), perfect 5th (D), dan major 7th (F#)."
        ));

        questions.add(new Question(
                "LUMAYAN RUMIT", "Mode & Teori",
                "Mode 'Dorian' dari tangga nada C setara dengan memainkan tangga nada mayor dari not...",
                new String[]{"D Mayor", "Bb Mayor", "F Mayor", "G Mayor"},
                1,
                "C Dorian memiliki 2 mol (Bb dan Eb), yang identik dengan tanda mula Bb Mayor."
        ));

        questions.add(new Question(
                "LUMAYAN RUMIT", "Birama & Poliritme",
                "Birama 7/8 paling alami dikelompokkan ritmenya menjadi...",
                new String[]{
                        "2 + 2 + 3 atau 3 + 2 + 2",
                        "4 + 3 saja",
                        "3 + 3 + 1 selalu",
                        "2 + 2 + 2 + 1 selalu"
                },
                0,
                "Birama asimetris 7/8 umum dibagi menjadi grup ketukan pendek-panjang seperti 2+2+3 atau 3+2+2."
        ));
    }

    private void buildProgrammaticUI() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#0F172A"));
        scrollView.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 56, 48, 56);
        scrollView.addView(root);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("MUSIC THEORY & EAR QUIZ");
        tvTitle.setTextColor(Color.parseColor("#38BDF8"));
        tvTitle.setTextSize(22f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setGravity(Gravity.CENTER);
        root.addView(tvTitle);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams topBarParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        topBarParams.topMargin = 28;
        topBar.setLayoutParams(topBarParams);

        tvProgress = new TextView(this);
        tvProgress.setTextColor(Color.parseColor("#CBD5E1"));
        tvProgress.setTextSize(14f);
        tvProgress.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        tvScore = new TextView(this);
        tvScore.setTextColor(Color.parseColor("#4ADE80"));
        tvScore.setTextSize(15f);
        tvScore.setTypeface(Typeface.DEFAULT_BOLD);

        topBar.addView(tvProgress);
        topBar.addView(tvScore);
        root.addView(topBar);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(40, 40, 40, 40);
        card.setBackground(createRoundedBg("#1E293B", "#334155", 28, 2));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.topMargin = 24;
        card.setLayoutParams(cardParams);

        tvBadge = new  TextView(this);
        tvBadge.setTextSize(12f);
        tvBadge.setTypeface(Typeface.DEFAULT_BOLD);
        tvBadge.setPadding(24, 10, 24, 10);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tvBadge.setLayoutParams(badgeParams);
        card.addView(tvBadge);

        tvQuestion = new TextView(this);
        tvQuestion.setTextColor(Color.parseColor("#F8FAFC"));
        tvQuestion.setTextSize(18f);
        tvQuestion.setLineSpacing(8f, 1.15f);
        LinearLayout.LayoutParams qParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qParams.topMargin = 24;
        tvQuestion.setLayoutParams(qParams);
        card.addView(tvQuestion);

        root.addView(card);

        optionsContainer = new LinearLayout(this);
        optionsContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams optContainerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        optContainerParams.topMargin = 28;
        optionsContainer.setLayoutParams(optContainerParams);

        optionButtons.clear();
        for (int i = 0; i < 4; i++) {
            final int optionIdx = i;
            Button btn = new Button(this);
            btn.setAllCaps(false);
            btn.setTextSize(15f);
            btn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            btn.setPadding(36, 28, 36, 28);
            btn.setTextColor(Color.parseColor("#F1F5F9"));
            btn.setBackground(createRoundedBg("#1E293B", "#475569", 22, 2));

            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            btnParams.bottomMargin = 18;
            btn.setLayoutParams(btnParams);

            btn.setOnClickListener(v -> handleAnswer(optionIdx));
            optionButtons.add(btn);
            optionsContainer.addView(btn);
        }
        root.addView(optionsContainer);

        tvFeedback = new TextView(this);
        tvFeedback.setTextSize(14f);
        tvFeedback.setLineSpacing(6f, 1.1f);
        tvFeedback.setPadding(32, 24, 32, 24);
        tvFeedback.setVisibility(View.GONE);
        LinearLayout.LayoutParams fbParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fbParams.topMargin = 8;
        tvFeedback.setLayoutParams(fbParams);
        root.addView(tvFeedback);

        btnNext = new Button(this);
        btnNext.setAllCaps(false);
        btnNext.setText("Soal Berikutnya");
        btnNext.setTextSize(16f);
        btnNext.setTypeface(Typeface.DEFAULT_BOLD);
        btnNext.setTextColor(Color.parseColor("#0F172A"));
        btnNext.setBackground(createRoundedBg("#38BDF8", "#38BDF8", 24, 0));
        btnNext.setPadding(32, 30, 32, 30);
        btnNext.setVisibility(View.GONE);

        LinearLayout.LayoutParams nextParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nextParams.topMargin = 24;
        btnNext.setLayoutParams(nextParams);

        btnNext.setOnClickListener(v -> {
            if (currentIndex < questions.size() - 1) {
                currentIndex++;
                renderQuestion();
            } else {
                showFinalResult();
            }
        });
        root.addView(btnNext);

        setContentView(scrollView);
    }

    private void renderQuestion() {
        answered = false;
        Question q = questions.get(currentIndex);

        tvProgress.setText("Soal " + (currentIndex + 1) + " / " + questions.size());
        tvScore.setText("Skor: " + score);

        String badgeColor;
        switch (q.level) {
             case "GAMPANG":
                badgeColor = "#16A34A";
                break;
            case "MENENGAH":
                badgeColor = "#D97706";
                break;
            default:
                badgeColor = "#DC2626";
                break;
        }
        tvBadge.setText(q.level + " • " + q.category);
        tvBadge.setTextColor(Color.WHITE);
        tvBadge.setBackground(createRoundedBg(badgeColor, badgeColor, 16, 0));

        tvQuestion.setText(q.prompt);

        String[] labels = {"A", "B", "C", "D"};
        for (int i = 0; i < optionButtons.size(); i++) {
            Button btn = optionButtons.get(i);
            btn.setEnabled(true);
            btn.setText(labels[i] + ".  " + q.options[i]);
            btn.setTextColor(Color.parseColor("#F1F5F9"));
            btn.setBackground(createRoundedBg("#1E293B", "#475569", 22, 2));
        }

        tvFeedback.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);
    }

    private void handleAnswer(int selectedIndex) {
        if (answered) return;
        answered = true;

        Question q = questions.get(currentIndex);
        boolean isCorrect = (selectedIndex == q.correctIndex);

        if (isCorrect) {
            int points = "GAMPANG".equals(q.level) ? 10 : ("MENENGAH".equals(q.level) ? 20 : 30);
            score += points;
            tvScore.setText("Skor: " + score);
            Toast.makeText(this, "Benar! +" + points + " poin", Toast.LENGTH_SHORT).show();
        }

        for (int i = 0; i < optionButtons.size(); i++) {
            Button btn = optionButtons.get(i);
            btn.setEnabled(false);

            if (i == q.correctIndex) {
                btn.setBackground(createRoundedBg("#14532D", "#4ADE80", 22, 3));
                btn.setTextColor(Color.parseColor("#DCFCE7"));
            } else if (i == selectedIndex) {
                btn.setBackground(createRoundedBg("#7F1D1D", "#F87171", 22, 3));
                btn.setTextColor(Color.parseColor("#FEE2E2"));
            } else {
                btn.setTextColor(Color.parseColor("#64748B"));
            }
        }

        tvFeedback.setVisibility(View.VISIBLE);
        tvFeedback.setBackground(createRoundedBg("#0F172A", isCorrect ? "#22C55E" : "#EF4444", 18, 2));
        tvFeedback.setTextColor(Color.parseColor("#E2E8F0"));
        tvFeedback.setText((isCorrect ? "Tepat!\n" : "Kurang tepat.\n") + q.explanation);

        btnNext.setVisibility(View.VISIBLE);
        btnNext.setText(currentIndex == questions.size() - 1 ? "Lihat Hasil Akhir" : "Soal Berikutnya");
    }

    private void showFinalResult() {
        int maxScore = 10 * 3 + 20 * 3 + 30 * 3; // 180
        String rank;
        if (score >= 150) {
            rank = "Maestro Teori Musik";
        } else if (score >= 90) {
            rank = "Musisi Menengah";
        } else {
            rank = "Pemula Penuh Semangat";
        }

        tvProgress.setText("Selesai");
        tvBadge.setText("HASIL AKHIR");
        tvBadge.setBackground(createRoundedBg("#0284C7", "#0284C7", 16, 0));

        tvQuestion.setText("Skor Kamu: " + score + " / " + maxScore + "\nPredikat: " + rank);

        for (Button btn : optionButtons) {
            btn.setEnabled(false);
            btn.setText("");
            btn.setBackground(createRoundedBg("#1E293B", "#1E293B", 22, 0));
        }

        tvFeedback.setVisibility(View.VISIBLE);
        tvFeedback.setBackground(createRoundedBg("#0F172A", "#38BDF8", 18, 2));
        tvFeedback.setTextColor(Color.parseColor("#E2E8F0"));
        tvFeedback.setText("Kamu sudah menyelesaikan semua level mulai dari Gampang hingga Lumayan Rumit. Tekan tombol di bawah untuk mengacak ulang dan bermain lagi.");

        btnNext.setVisibility(View.VISIBLE);
        btnNext.setText("Main Lagi (Acak Soal)");
        btnNext.setOnClickListener(v -> {
            score = 0;
            currentIndex = 0;
            Collections.shuffle(questions);
             btnNext.setOnClickListener(nextView -> {
                if (currentIndex < questions.size() - 1) {
                    currentIndex++;
                    renderQuestion();
                } else {
                    showFinalResult();
                }
            });
            renderQuestion();
        });
    }

    private GradientDrawable createRoundedBg(String fillHex, String strokeHex, int radiusPx, int strokeWidthPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(Color.parseColor(fillHex));
        gd.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) {
            gd.setStroke(strokeWidthPx, Color.parseColor(strokeHex));
        }
        return gd;
     }
}