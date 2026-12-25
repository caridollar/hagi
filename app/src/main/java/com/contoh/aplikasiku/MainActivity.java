package com.contoh.aplikasiku;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.util.Random;

public class MainActivity extends Activity {

    private static final int SAMPLE_RATE = 44100;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#141418"));
        setContentView(root);

        root.post(() -> setupDrumSet(root));
    }

    private void setupDrumSet(FrameLayout root) {
        int w = root.getWidth();
        int h = root.getHeight();

        // 10 instrumen: Crash 1, Crash 2, Ride, Tom 1, Tom 2, Hi-Hat Buka, Hi-Hat Tutup, Snare, Kick, Floor Tom
        addPad(root, "CRASH 1",     0.16f, 0.22f, h * 0.28f, "#EAB308", "crash1",   w, h);
        addPad(root, "CRASH 2",     0.50f, 0.17f, h * 0.24f, "#FACC15", "crash2",   w, h);
        addPad(root, "RIDE",        0.84f, 0.24f, h * 0.30f, "#D97706", "ride",     w, h);

        addPad(root, "TOM 1",       0.34f, 0.42f, h * 0.24f, "#3B82F6", "tom1",     w, h);
        addPad(root, "TOM 2",       0.56f, 0.42f, h * 0.26f, "#2563EB", "tom2",     w, h);

        addPad(root, "HI-HAT\nBUKA",  0.10f, 0.56f, h * 0.22f, "#CA8A04", "hh_open",  w, h);
        addPad(root, "HI-HAT\nTUTUP", 0.24f, 0.72f, h * 0.20f, "#A16207", "hh_close", w, h);

        addPad(root, "SNARE",       0.40f, 0.74f, h * 0.28f, "#EF4444", "snare",    w, h);
        addPad(root, "KICK",        0.59f, 0.77f, h * 0.32f, "#10B981", "kick",     w, h);
        addPad(root, "FLOOR\nTOM",  0.80f, 0.68f, h * 0.30f, "#1D4ED8", "floor",    w, h);
    }

    private void addPad(FrameLayout root, String label, float xPct, float yPct,
                        float size, String hexColor, final String soundType, int w, int h) {
        final TextView pad = new TextView(this);
        pad.setText(label);
        pad.setTextColor(Color.WHITE);
        pad.setTextSize(12);
        pad.setGravity(Gravity.CENTER);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor(hexColor));
        bg.setStroke(6, Color.WHITE);
        pad.setBackground(bg);

        int s = (int) size;
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(s, s);
        lp.leftMargin = (int) (w * xPct - s / 2f);
        lp.topMargin = (int) (h * yPct - s / 2f);
        pad.setLayoutParams(lp);

        pad.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                playSynthesizedDrum(soundType);
                v.animate().scaleX(0.90f).scaleY(0.90f).setDuration(35)
                        .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(75).start())
                        .start();
                return true;
            }
            return false;
        });

        root.addView(pad);
    }

    // Mesin audio sintesis real-time tanpa file MP3/WAV
    private void playSynthesizedDrum(final String type) {
        new Thread(() -> {
            float duration = 0.25f;
            switch (type) {
                case "kick":     duration = 0.32f; break;
                case "snare":    duration = 0.22f; break;
                case "hh_close": duration = 0.08f; break;
                case  "hh_open":  duration = 0.38f; break;
                case "crash1":
                case "crash2":   duration = 0.75f; break;
                case "ride":     duration = 0.55f; break;
                default:         duration = 0.30f; break;
            }

            int numSamples = (int) (duration * SAMPLE_RATE);
            short[] buffer = new short[numSamples];
            double prevNoise = 0.0;

            for (int i = 0; i < numSamples; i++) {
                double t = (double) i / SAMPLE_RATE;
                double whiteNoise = random.nextDouble() * 2.0 - 1.0;
                // High-pass sederhana untuk karakter simbal & hi-hat
                double highNoise = whiteNoise - 0.85 * prevNoise;
                prevNoise = whiteNoise;

                double sample = 0.0;
                switch (type) {
                    case "kick":
                        double pitchKick = 160.0 * Math.exp(-t * 28.0) + 46.0;
                        double clickKick = Math.sin(2.0 * Math.PI * 1200.0 * t) * Math.exp(-t * 90.0) * 0.35;
                        sample = Math.sin(2.0 * Math.PI * pitchKick * t) * Math.exp(-t * 9.5) + clickKick;
                        break;

                    case "snare":
                        double snareBody = Math.sin(2.0 * Math.PI * 185.0 * t) * Math.exp(-t * 22.0) * 0.45;
                        double snareWire = whiteNoise * Math.exp(-t * 16.0) * 0.75;
                        sample = snareBody + snareWire;
                        break;

                    case "tom1":
                        double fTom1 = 230.0 * Math.exp(-t * 8.5) + 115.0;
                        sample = Math.sin(2.0 * Math.PI * fTom1 * t) * Math.exp(-t * 9.0);
                        break;

                    case "tom2":
                        double fTom2 = 185.0 * Math.exp(-t * 8.5) + 92.0;
                        sample = Math.sin(2.0 * Math.PI * fTom2 * t) * Math.exp(-t * 9.0);
                        break;

                    case "floor":
                        double fFloor = 135.0 * Math.exp(-t * 7.5) + 62.0;
                        sample = Math.sin(2.0 * Math.PI * fFloor * t) * Math.exp(-t * 8.0);
                        break;

                    case "hh_close":
                        sample = highNoise * Math.exp(-t * 55.0) * 0.55;
                        break;

                    case "hh_open":
                        double metallicOpen = Math.sin(2.0 * Math.PI * 5400.0 * t) * 0.12;
                        sample = (highNoise * 0.55 + metallicOpen) * Math.exp(-t * 7.5);
                        break;

                    case "crash1":
                        double shimmer1 = Math.sin(2.0 * Math.PI * 2850.0 * t) * 0.14
                                + Math.sin(2.0 * Math.PI * 4120.0 * t) * 0.10;
                        sample = (highNoise * 0.55 + shimmer1) * Math.exp(-t * 3.4);
                        break;

                    case "crash2":
                        double shimmer2 = Math.sin(2.0 * Math.PI * 3350.0 * t) * 0.16
                                + Math.sin(2.0 * Math.PI * 4780.0 * t) * 0.12;
                        sample = (highNoise * 0.50 + shimmer2) * Math.exp(-t * 3.8);
                        break;

                    case "ride":
                        double bellPing = Math.sin(2.0 * Math.PI * 1580.0 * t) * 0.30
                                + Math.sin(2.0 * Math.PI * 3160.0 * t) * 0.12;
                        sample = (highNoise * 0.25 + bellPing) * Math.exp(-t * 5.2);
                        break;
                }

                sample = Math.max(-1.0, Math.min(1.0, sample));
                buffer[i] = (short) (sample * Short.MAX_VALUE);
            }

            AudioTrack track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                             .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setBufferSizeInBytes(buffer.length * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();

            track.write(buffer, 0, buffer.length);
            track.play();

            try {
                Thread.sleep((long) (duration * 1000) + 40);
            } catch (InterruptedException ignored) {}
            track.release();
        }).start();
     }
}