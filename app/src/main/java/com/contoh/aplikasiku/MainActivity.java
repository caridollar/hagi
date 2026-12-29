package com.contoh.aplikasiku;

import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final int SAMPLE_RATE = 22050;
    private static final long FRAME_MS = 16;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private boolean isAudioEnabled = true;
    private boolean isGameOver = false;
    private int score = 0;
    private int lives = 3;

    private TextView hudText;
    private Button audioToggleButton;
    private Button restartButton;
    private GameCanvasView canvasView;

    private float lanePos = 1.0f; // 0 = kiri, 1 = tengah, 2 = kanan
    private int targetLane = 1;
    private float roadScroll = 0f;
    private long tickCount = 0;

    private final List<Obstacle> obstacles = new ArrayList<>();
    private final List<Pickup> pickups = new ArrayList<>();

    private volatile boolean sirenRunning = false;
    private Thread sirenThread;

    private final Runnable gameLoop = new Runnable() {
        @Override
        public void run() {
            if (!isGameOver) {
                updateGame();
                canvasView.invalidate();
                handler.postDelayed(this, FRAME_MS);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(25, 28, 35));

        canvasView = new GameCanvasView(this);
        root.addView(canvasView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // Top HUD + Toggle Audio
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(24, 36, 24, 16);
        topBar.setBackgroundColor(Color.argb(170, 15, 18, 24));

        hudText = new TextView(this);
        hudText.setTextColor(Color.WHITE);
        hudText.setTextSize(17f);
        hudText.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        LinearLayout.LayoutParams hudParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        topBar.addView(hudText, hudParams);

        audioToggleButton = new Button(this);
        audioToggleButton.setText("AUDIO: ON");
        audioToggleButton.setTextColor(Color.WHITE);
        audioToggleButton.setBackgroundColor(Color.rgb(0, 135, 90));
        audioToggleButton.setOnClickListener(v -> toggleAudio());
        topBar.addView(audioToggleButton);

        root.addView(topBar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
        ));

        // Bottom Controls (Kiri / Kanan / Restart)
        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER);
        bottomBar.setPadding(24, 16, 24, 36);

        Button leftBtn = new Button(this);
        leftBtn.setText("◀ KIRI");
        leftBtn.setTextSize(18f);
        leftBtn.setOnClickListener(v -> moveLane(-1));
        LinearLayout.LayoutParams  btnParams = new LinearLayout.LayoutParams(
                0, 140, 1f
        );
        btnParams.setMargins(8, 0, 8, 0);
        bottomBar.addView(leftBtn, btnParams);

        Button rightBtn = new Button(this);
        rightBtn.setText("KANAN ▶");
        rightBtn.setTextSize(18f);
        rightBtn.setOnClickListener(v -> moveLane(1));
        bottomBar.addView(rightBtn, btnParams);

        restartButton = new Button(this);
        restartButton.setText("MAIN LAGI");
        restartButton.setTextSize(16f);
        restartButton.setBackgroundColor(Color.rgb(200, 60, 60));
        restartButton.setTextColor(Color.WHITE);
        restartButton.setVisibility(View.GONE);
        restartButton.setOnClickListener(v -> startNewGame());
        LinearLayout.LayoutParams restartParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, 140
        );
        restartParams.setMargins(8, 0, 8, 0);
        bottomBar.addView(restartButton, restartParams);

        root.addView(bottomBar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
        ));

        setContentView(root);
        startNewGame();
    }

    private void startNewGame() {
        score = 0;
        lives = 3;
        targetLane = 1;
        lanePos = 1.0f;
        isGameOver = false;
        obstacles.clear();
        pickups.clear();
        restartButton.setVisibility(View.GONE);
        updateHud();

        handler.removeCallbacks(gameLoop);
        handler.post(gameLoop);
        startSirenLoop();
    }

    private void moveLane(int delta) {
        if (isGameOver) return;
        targetLane = Math.max(0, Math.min(2, targetLane + delta));
        playTone(440.0, 60, 0.25);
    }

    private void toggleAudio() {
        isAudioEnabled = !isAudioEnabled;
        if (isAudioEnabled) {
            audioToggleButton.setText("AUDIO: ON");
            audioToggleButton.setBackgroundColor(Color.rgb(0, 135, 90));
            if (!isGameOver) {
                startSirenLoop();
            }
        } else {
            audioToggleButton.setText("AUDIO: OFF");
            audioToggleButton.setBackgroundColor(Color.rgb(110, 110, 120));
            stopSirenLoop();
        }
    }

    private void updateHud() {
        hudText.setText("SKOR: " + score + "  |  NYAWA: " + lives);
    }

    private void updateGame() {
        tickCount++;
        float speed = 9f + Math.min(12f, score / 150f);
        roadScroll = (roadScroll + speed) % 120f;
        lanePos += (targetLane - lanePos) * 0.25f;

        if (tickCount % 48 == 0) {
            int lane = random.nextInt(3);
            obstacles.add(new Obstacle(lane, -140f, speed + 2f));
        }

        if (tickCount % 110 == 0) {
            int lane = random.nextInt(3);
            pickups.add(new Pickup(lane, -120f, speed));
        }

        int playerLaneApprox = Math.round(lanePos);
        float playerY = canvasView.getHeight() - 320f;

        Iterator<Obstacle> obsIt = obstacles.iterator();
        while (obsIt.hasNext()) {
            Obstacle obs = obsIt.next();
            obs.y += obs.speed;

            if (obs.lane == playerLaneApprox && Math.abs(obs.y - playerY) < 110f) {
                obsIt.remove();
                lives--;
                playCrashSound();
                if (lives <= 0) {
                    lives = 0;
                    triggerGameOver();
                    return;
                }
                updateHud();
            } else if (obs.y > canvasView.getHeight() + 200f) {
                obsIt.remove();
                score += 10;
                updateHud();
            }
        }

        Iterator<Pickup> picIt = pickups.iterator();
        while (picIt.hasNext()) {
            Pickup pic = picIt.next();
            pic.y += pic.speed;

            if (pic.lane == playerLaneApprox && Math.abs(pic.y - playerY) < 110f) {
                 picIt.remove();
                score += 50;
                playPickupSound();
                updateHud();
            } else if (pic.y > canvasView.getHeight() + 200f) {
                picIt.remove();
            }
        }
    }

    private void triggerGameOver() {
        isGameOver = true;
        stopSirenLoop();
        updateHud();
        restartButton.setVisibility(View.VISIBLE);
        canvasView.invalidate();
    }

    // --- AUDIO SINTESIS (AudioTrack) ---

    private void startSirenLoop() {
        if (!isAudioEnabled || sirenRunning) return;
        sirenRunning = true;
        sirenThread = new Thread(() -> {
            int bufferSize = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
            );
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
                    .setBufferSizeInBytes(Math.max(bufferSize, SAMPLE_RATE))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build();

            track.play();
            double phase = 0.0;
            double lfoPhase = 0.0;
            short[] samples = new short[512];

            while (sirenRunning && isAudioEnabled && !isGameOver) {
                for (int i = 0; i < samples.length; i++) {
                    double lfo = 0.5 * (1.0 + Math.sin(lfoPhase));
                    double freq = 580.0 + lfo * 340.0; // Sweep 580 Hz - 920 Hz
                    phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;
                    lfoPhase += (2.0 * Math.PI * 2.2) / SAMPLE_RATE;
                    if (phase > 2.0 * Math.PI) phase -= 2.0 * Math.PI;
                    if (lfoPhase > 2.0 * Math.PI) lfoPhase -= 2.0 * Math.PI;
                    samples[i] = (short) (Math.sin(phase) * Short.MAX_VALUE * 0.16);
                }
                track.write(samples, 0, samples.length);
            }

            try {
                track.stop();
            } catch (IllegalStateException ignored) {
            }
            track.release();
        });
        sirenThread.start();
    }

    private void stopSirenLoop() {
        sirenRunning = false;
        if (sirenThread != null) {
            sirenThread.interrupt();
            sirenThread = null;
        }
    }

    private void playTone(double freq, int durationMs, double volume) {
        if (!isAudioEnabled) return;
        new Thread(() -> {
            int count = (SAMPLE_RATE * durationMs) / 1000;
            short[] pcm = new short[count];
            for (int i = 0; i < count; i++) {
                double env = 1.0 - ((double) i / count);
                double s = Math.sin(2.0 * Math.PI * freq * i / SAMPLE_RATE);
                pcm[i] = (short) (s * env * Short.MAX_VALUE * volume);
            }
            writePcmOnce(pcm);
        }).start();
    }

    private void playPickupSound() {
        if (!isAudioEnabled) return;
        new Thread(() -> {
            int count = (SAMPLE_RATE * 180) / 1000;
            short[] pcm = new short[count];
            for (int i = 0; i < count; i++) {
                double progress = (double) i / count;
                double freq = progress < 0.5 ? 660.0 : 990.0;
                double s = Math.sin(2.0 * Math.PI * freq * i / SAMPLE_RATE);
                pcm[i] = (short) (s * (1.0 - progress * 0.5) * Short.MAX_VALUE * 0.3);
            }
             writePcmOnce(pcm);
        }).start();
    }

    private void playCrashSound() {
        if (!isAudioEnabled) return;
        new Thread(() -> {
            int count = (SAMPLE_RATE * 260) / 1000;
            short[] pcm = new short[count];
            for (int i = 0; i < count; i++) {
                double env = Math.pow(1.0 - ((double) i / count), 1.5);
                double noise = (random.nextDouble() * 2.0) - 1.0;
                double low = Math.sin(2.0 * Math.PI * 110.0 * i / SAMPLE_RATE);
                pcm[i] = (short) ((noise * 0.7 + low * 0.3) * env * Short.MAX_VALUE * 0.45);
            }
            writePcmOnce(pcm);
        }).start();
    }

    private void writePcmOnce(short[] pcm) {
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
                .setBufferSizeInBytes(pcm.length * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build();
        track.write(pcm, 0, pcm.length);
        track.play();
        try {
            Thread.sleep((pcm.length * 1000L) / SAMPLE_RATE + 30L);
        } catch (InterruptedException ignored) {
        }
        try {
            track.stop();
        } catch (IllegalStateException ignored) {
        }
        track.release();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopSirenLoop();
        handler.removeCallbacks(gameLoop);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isGameOver) {
            handler.post(gameLoop);
            startSirenLoop();
        }
    }

    @Override
    protected void onDestroy() {
        stopSirenLoop();
        handler.removeCallbacks(gameLoop);
        super.onDestroy();
    }

    // --- KOMPONEN GRAFIS & ENTITAS ---

    private static class Obstacle {
        final int lane;
        float y;
        final float speed;

        Obstacle(int lane, float y, float speed) {
            this.lane = lane;
            this.y = y;
            this.speed = speed;
        }
    }

    private static class Pickup {
        final int lane;
        float y;
        final float speed;

        Pickup(int lane, float y, float speed) {
            this.lane = lane;
            this.y = y;
            this.speed = speed;
        }
    }

    private class GameCanvasView extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        GameCanvasView(android.content.Context context) {
            super(context);
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float roadLeft = w * 0.14f;
            float roadRight = w * 0.86f;
            float roadWidth = roadRight - roadLeft;
            float laneWidth = roadWidth / 3f;

            // Aspal jalan
            paint.setColor(Color.rgb(55, 60, 70));
            canvas.drawRect(roadLeft, 0, roadRight, h, paint);

            // Garis pembatas lajur
            paint.setColor(Color.argb(180, 255, 220, 100));
            paint.setStrokeWidth(6f);
            for (int i = 1; i <= 2; i++) {
                float x = roadLeft + i * laneWidth;
                for (float y = -120f + roadScroll; y < h; y += 120f) {
                    canvas.drawLine(x, y, x, y + 65f, paint);
                 }
            }

            // Rintangan (mobil penghalang)
            for (Obstacle obs : obstacles) {
                float cx = roadLeft + (obs.lane + 0.5f) * laneWidth;
                drawCar(canvas, cx - 45f, obs.y - 80f, cx + 45f, obs.y + 80f, Color.rgb(220, 75, 55), false);
            }

            // Bonus P3K (+)
            for (Pickup pic : pickups) {
                float cx = roadLeft + (pic.lane + 0.5f) * laneWidth;
                paint.setColor(Color.WHITE);
                canvas.drawCircle(cx, pic.y, 34f, paint);
                paint.setColor(Color.rgb(210, 30, 45));
                canvas.drawRect(cx - 8f, pic.y - 22f, cx + 8f, pic.y + 22f, paint);
                canvas.drawRect(cx - 22f, pic.y - 8f, cx + 22f, pic.y + 8f, paint);
            }

            // Ambulans pemain
            float playerCx = roadLeft + (lanePos + 0.5f) * laneWidth;
            float playerY = h - 320f;
            drawCar(canvas, playerCx - 50f, playerY - 90f, playerCx + 50f, playerY + 90f, Color.WHITE, true);

            if (isGameOver) {
                paint.setColor(Color.argb(185, 10, 12, 18));
                canvas.drawRect(0, 0, w, h, paint);

                paint.setColor(Color.WHITE);
                paint.setTextSize(68f);
                paint.setTextAlign(android.graphics.Paint.Align.CENTER);
                paint.setTypeface(Typeface.DEFAULT_BOLD);
                canvas.drawText("GAME OVER", w / 2f, h / 2f - 40f, paint);

                paint.setTextSize(42f);
                canvas.drawText("Skor Akhir: " + score, w / 2f, h / 2f + 35f, paint);
            }
        }

        private void drawCar(android.graphics.Canvas canvas, float l, float t, float r, float b, int bodyColor, boolean isAmbulance) {
            paint.setColor(bodyColor);
            canvas.drawRoundRect(l, t, r, b, 18f, 18f, paint);

            // Kaca depan
            paint.setColor(Color.rgb(40, 50, 65));
            canvas.drawRect(l + 10f, t + 22f, r - 10f, t + 56f, paint);

            if (isAmbulance) {
                float midX = (l + r) / 2f;
                float midY = (t + b) / 2f + 16f;
                paint.setColor(Color.rgb(220, 30, 45));
                canvas.drawRect(midX - 6f, midY - 18f, midX + 6f, midY + 18f, paint);
                canvas.drawRect(midX - 18f, midY - 6f, midX + 18f, midY + 6f, paint);

                // Lampu sirine berkedip
                boolean blink = (tickCount / 8) % 2 == 0;
                paint.setColor(blink ? Color.RED : Color.BLUE);
                canvas.drawCircle(midX, t + 72f, 12f, paint);
            }
        }
     }
}