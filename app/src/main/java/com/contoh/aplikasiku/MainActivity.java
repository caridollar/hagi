package com.contoh.aplikasiku;

// Sesuaikan dengan package proyek Anda

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class MainActivity extends Activity {

    private OjolGameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Membuat tampilan langsung dari View kustom tanpa XML
        gameView = new OjolGameView(this);
        setContentView(gameView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (gameView != null) gameView.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (gameView != null) gameView.pause();
    }

    // View Utama Game
    class OjolGameView extends View {
        private Paint paint = new Paint();
        private Random random = new Random();
        private Handler handler = new Handler(Looper.getMainLooper());
        private boolean isRunning = false;

        // Dimensi & Posisi
        private int screenW, screenH;
        private int laneCount = 3;
        private int currentLane = 1; // 0: Kiri, 1: Tengah, 2: Kanan
        private float playerY;

        // Status Game
        private int score = 0;
        private int lives = 3;
        private boolean isGameOver = false;
        private long lastSpawnTime = 0;
        private float gameSpeed = 12f;

        // Daftar Rintangan & Orderan
        private ArrayList<GameObject> objects = new ArrayList<>();

        // Audio Sintesis
        private SynthAudio synth;

        // Aksesibilitas / TalkBack
        private AccessibilityManager accessibilityManager;

        public OjolGameView(Context context) {
            super(context);
            synth = new SynthAudio();
            accessibilityManager = (AccessibilityManager) context.getSystemService(Context.ACCESSIBILITY_SERVICE);
            
            // Agar TalkBack fokus pada area game ini
            setFocusable(true);
            setContentDescription("Game Ojol. Ketuk sisi kiri untuk pindah ke kiri, ketuk sisi kanan untuk pindah ke kanan. Hindari lubang dan ambil orderan.");
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            screenW = w;
            screenH = h;
            playerY = h - 250f;
            announce("Game Ojol dimulai. Anda di jalur tengah.");
        }

        private Runnable gameLoop = new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    update();
                    invalidate(); // Gambar ulang layar
                    handler.postDelayed(this, 16); // ~60 FPS
                }
            }
        };

        public void resume() {
            isRunning = true;
            handler.post(gameLoop);
        }

        public void pause() {
            isRunning = false;
            handler.removeCallbacks(gameLoop);
        }

        private void resetGame() {
            score = 0;
            lives = 3;
            currentLane = 1;
            isGameOver = false;
            gameSpeed = 12f;
            objects.clear();
            synth.playTone(440, 150, 0.5f); // Nada mulai
            announce("Game dimulai ulang. Anda di jalur tengah. Skor nol.");
        }

        private void update() {
            if (isGameOver) return;

            long now = System.currentTimeMillis();
             if (now - lastSpawnTime > 1200) { // Munculkan objek setiap 1.2 detik
                lastSpawnTime = now;
                int lane = random.nextInt(laneCount);
                // 60% kemungkinan Orderan (Hijau), 40% Rintangan/Lubang (Merah)
                boolean isOrder = random.nextFloat() < 0.6f;
                objects.add(new GameObject(lane, -100, isOrder));
                
                // Beri tahu pemain TalkBack jika ada rintangan di jalur yang sama
                if (!isOrder && lane == currentLane) {
                    announce("Awas lubang di depan!");
                }
            }

            float laneWidth = (float) screenW / laneCount;
            RectF playerRect = new RectF(
                    currentLane * laneWidth + 40,
                    playerY,
                    (currentLane + 1) * laneWidth - 40,
                    playerY + 120
            );

            Iterator<GameObject> it = objects.iterator();
            while (it.hasNext()) {
                GameObject obj = it.next();
                obj.y += gameSpeed;

                RectF objRect = new RectF(
                        obj.lane * laneWidth + 50,
                        obj.y,
                        (obj.lane + 1) * laneWidth - 50,
                        obj.y + 80
                );

                // Cek Tabrakan
                if (RectF.intersects(playerRect, objRect)) {
                    if (obj.isOrder) {
                        score += 10;
                        gameSpeed += 0.2f; // Semakin cepat
                        synth.playOrderSound();
                        announce("Orderan masuk! Skor " + score);
                    } else {
                        lives--;
                        synth.playCrashSound();
                        if (lives <= 0) {
                            isGameOver = true;
                            announce("Game Over! Skor akhir Anda " + score + ". Ketuk layar untuk main lagi.");
                        } else {
                            announce("Aduh! Nabrak lubang. Sisa nyawa " + lives);
                        }
                    }
                    it.remove();
                    continue;
                }

                // Hapus jika keluar layar
                if (obj.y > screenH) {
                    it.remove();
                }
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (screenW == 0) return;

            // Background Aspal
            canvas.drawColor(Color.parseColor("#333333"));

            // Gambar Garis Jalur
            paint.setColor(Color.WHITE);
            paint.setStrokeWidth(8f);
            float laneWidth = (float) screenW / laneCount;
            for (int i = 1; i < laneCount; i++) {
                float x = i * laneWidth;
                canvas.drawLine(x, 0, x, screenH, paint);
            }

            // Gambar Objek (Orderan / Rintangan)
            for (GameObject obj : objects) {
                if (obj.isOrder) {
                    paint.setColor(Color.parseColor("#00AA13")); // Hijau Ojol
                } else {
                    paint.setColor(Color.parseColor("#E53935")); // Merah Rintangan
                }
                RectF r = new RectF(
                        obj.lane * laneWidth + 50,
                        obj.y,
                        (obj.lane + 1) * laneWidth - 50,
                        obj.y + 80
                );
                canvas.drawRoundRect(r, 20, 20, paint);
            }

            // Gambar Motor Ojol (Pemain)
            paint.setColor(Color.parseColor("#00E676"));
            RectF playerRect = new RectF(
                    currentLane * laneWidth + 40,
                    playerY,
                    (currentLane + 1) * laneWidth - 40,
                    playerY + 120
            );
            canvas.drawRoundRect(playerRect, 30, 30, paint);

            // Gambar Helm  (Detail kecil)
            paint.setColor(Color.BLACK);
            canvas.drawCircle(playerRect.centerX(), playerRect.centerY() - 10, 25, paint);

            // Gambar Teks Skor & Nyawa
            paint.setColor(Color.WHITE);
            paint.setTextSize(55f);
            paint.setFakeBoldText(true);
            canvas.drawText("Skor: " + score, 40, 90, paint);
            canvas.drawText("Nyawa: " + lives, screenW - 280, 90, paint);

            // Tampilan Game Over
            if (isGameOver) {
                paint.setColor(Color.argb(180, 0, 0, 0));
                canvas.drawRect(0, 0, screenW, screenH, paint);

                paint.setColor(Color.WHITE);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(80f);
                canvas.drawText("GAME OVER", screenW / 2f, screenH / 2f - 40, paint);
                paint.setTextSize(45f);
                canvas.drawText("Skor: " + score, screenW / 2f, screenH / 2f + 40, paint);
                canvas.drawText("Ketuk untuk ulang", screenW / 2f, screenH / 2f + 120, paint);
                paint.setTextAlign(Paint.Align.LEFT);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                if (isGameOver) {
                    resetGame();
                    return true;
                }

                // Cek ketukan kiri atau kanan layar
                if (event.getX() < screenW / 2f) {
                    if (currentLane > 0) {
                        currentLane--;
                        synth.playTone(300, 50, 0.3f); // Suara geser kiri
                        announce(getLaneName(currentLane));
                    }
                } else {
                    if (currentLane < laneCount - 1) {
                        currentLane++;
                        synth.playTone(380, 50, 0.3f); // Suara geser kanan
                        announce(getLaneName(currentLane));
                    }
                }
                return true;
            }
            return super.onTouchEvent(event);
        }

        private String getLaneName(int lane) {
            if (lane == 0) return "Jalur kiri";
            if (lane == 1) return "Jalur tengah";
            return "Jalur kanan";
        }

        // Mengirim pesan suara ke TalkBack
        private void announce(String text) {
            if (accessibilityManager != null && accessibilityManager.isEnabled()) {
                announceForAccessibility(text);
            }
        }
    }

    // Class Objek Game
    static class GameObject {
        int lane;
        float y;
        boolean isOrder;

        GameObject(int lane, float y, boolean isOrder) {
            this.lane = lane;
            this.y = y;
            this.isOrder = isOrder;
        }
    }

    // Class Audio Sintesis menggunakan AudioTrack (Tanpa File MP3/WAV)
    static class SynthAudio {
        private final int sampleRate = 44100;

        public void playTone(final double freqHz, final int durationMs, final float volume) {
            new Thread(() -> {
                int numSamples = (durationMs * sampleRate) / 1000;
                short[] buffer = new short[numSamples];
                for (int i = 0; i < numSamples; i++) {
                    double angle = 2.0 * Math.PI * i / (sampleRate / freqHz);
                    buffer[i] = (short) (Math.sin(angle) * Short.MAX_VALUE * volume);
                }

                AudioTrack track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                 .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(buffer.length * 2)
                        .build();

                track.write(buffer, 0, buffer.length);
                track.play();
                try {
                    Thread.sleep(durationMs + 50);
                } catch (InterruptedException ignored) {}
                track.release();
            }).start();
        }

        // Suara Orderan (Nada ceria naik)
        public void playOrderSound() {
            new Thread(() -> {
                playTone(587.33, 80, 0.4f); // D5
                try { Thread.sleep(80); } catch (InterruptedException ignored) {}
                playTone(880.00, 150, 0.5f); // A5
            }).start();
        }

        // Suara Nabrak (Nada rendah turun/kasar)
        public void playCrashSound() {
            new Thread(() -> {
                playTone(150.0, 200, 0.7f);
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
                playTone(90.0, 250, 0.7f);
            }).start();
        }
     }
}