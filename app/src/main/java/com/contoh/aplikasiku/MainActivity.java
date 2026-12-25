package com.contoh.aplikasiku;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final int SAMPLE_RATE = 44100;
    private final ExecutorService audioExecutor = Executors.newCachedThreadPool();
    private final Random random = new Random();
    private int hitCount = 0;
    private TextView statusText;

    private enum DrumType {
        CRASH("CRASH", -0.75f, "#E53935"),
        RIDE("RIDE", 0.75f, "#FB8C00"),
        HIHAT("HI-HAT", -0.55f, "#FDD835"),
        SNARE("SNARE", -0.15f, "#1E88E5"),
        TOM1("TOM 1", -0.35f, "#43A047"),
        TOM2("TOM 2", 0.35f, "#00ACC1"),
        FLOOR_TOM("FLOOR TOM", 0.55f, "#8E24AA");

        final String label;
        final float pan; // -1.0 = kiri penuh, 0.0 = tengah, +1.0 = kanan penuh
        final String hexColor;

        DrumType(String label, float pan, String hexColor) {
            this.label = label;
            this.pan = pan;
            this.hexColor = hexColor;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#121212"));
        root.setPadding(24, 32, 24, 24);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        TextView titleText = new TextView(this);
        titleText.setText("SYNTH DRUM SET");
        titleText.setTextColor(Color.WHITE);
        titleText.setTextSize(24f);
        titleText.setGravity(Gravity.CENTER);
        titleText.setPadding(0, 0, 0, 8);
        root.addView(titleText);

        statusText = new TextView(this);
        statusText.setText("Ketuk pad drum/simbal • Hits: 0");
        statusText.setTextColor(Color.parseColor("#B0BEC5"));
        statusText.setTextSize(14f);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 0, 0, 20);
        root.addView(statusText);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        grid.setRowCount(4);
        LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        );
        grid.setLayoutParams(gridParams);

        DrumType[] pads = {
                DrumType.CRASH,
                DrumType.RIDE,
                DrumType.HIHAT,
                DrumType.SNARE,
                DrumType.TOM1,
                DrumType.TOM2,
                DrumType.FLOOR_TOM
        };

        for (int i = 0; i < pads.length; i++) {
            DrumType drum = pads[i];
            Button padButton = createPadButton(drum);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.setMargins(12, 12, 12, 12);

            if (i == pads.length - 1 && pads.length % 2 == 1) {
                params.columnSpec = GridLayout.spec(0, 2, 1f);
            } else {
                int col = i % 2;
                int row = i / 2;
                params.columnSpec = GridLayout.spec(col, 1, 1f);
                params.rowSpec = GridLayout.spec(row, 1, 1f);
             }

            padButton.setLayoutParams(params);
            grid.addView(padButton);
        }

        root.addView(grid);
        setContentView(root);
    }

    private Button createPadButton(final DrumType drum) {
        final Button btn = new Button(this);
        String panDesc = drum.pan < 0 ? "L " + Math.round(Math.abs(drum.pan) * 100) + "%"
                : drum.pan > 0 ? "R " + Math.round(drum.pan * 100) + "%" : "CENTER";
        btn.setText(drum.label + "\n[" + panDesc + "]");
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(16f);
        btn.setAllCaps(false);

        final int baseColor = Color.parseColor(drum.hexColor);
        final int pressedColor = Color.WHITE;

        btn.setBackground(makeRoundedDrawable(baseColor, false));

        btn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    btn.setBackground(makeRoundedDrawable(pressedColor, true));
                    btn.setTextColor(Color.BLACK);
                    hitCount++;
                    statusText.setText("Last: " + drum.label + " • Hits: " + hitCount);
                    triggerSynthDrum(drum);
                    return true;
                } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    btn.setBackground(makeRoundedDrawable(baseColor, false));
                    btn.setTextColor(Color.WHITE);
                    return true;
                }
                return false;
            }
        });

        return btn;
    }

    private GradientDrawable makeRoundedDrawable(int color, boolean pressed) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(28f);
        gd.setStroke(pressed ? 8 : 3, Color.parseColor("#33FFFFFF"));
        return gd;
    }

    private void triggerSynthDrum(final DrumType drum) {
        audioExecutor.execute(new Runnable() {
            @Override
            public void run() {
                float[] monoSamples = synthesize(drum);
                short[] stereoPcm = applyPanAndToPcm16(monoSamples, drum.pan);
                playStereoPcm(stereoPcm);
            }
        });
    }

    private float[] synthesize(DrumType drum) {
        switch (drum) {
            case SNARE:
                return synthSnare();
            case TOM1:
                return synthTom(155f, 68f, 0.34f);
            case TOM2:
                return synthTom(115f, 52f, 0.40f);
            case FLOOR_TOM:
                return synthTom(85f, 38f, 0.52f);
            case HIHAT:
                return synthHiHat();
            case CRASH:
                return synthCymbal(1.45f, 0.55f, true);
            case RIDE:
                return synthCymbal(1.10f, 0.35f, false);
            default:
                return new float[1];
        }
    }

    // Snare: Pitch-swept sine body + filtered white noise wire buzz
    private float[] synthSnare() {
        float duration = 0.28f;
        int length = (int) (SAMPLE_RATE * duration);
        float[] out = new float[length];
        double phase = 0.0;
        float lpNoise = 0f;

        for (int i = 0; i < length; i++) {
            float t = i / (float) SAMPLE_RATE;
            float freq = 190f * (float) Math.exp(-t * 24f) + 95f;
            phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;

            float bodyEnv = (float) Math.exp(-t * 22f);
            float body = (float) Math.sin(phase) * bodyEnv * 0.65f;

            float white = random.nextFloat() * 2f - 1f;
            // High-pass-ish feel by subtracting gentle lowpass
            lpNoise = lpNoise + 0.18f * (white - lpNoise);
            float highNoise = white - lpNoise;
            float noiseEnv = (float) Math.exp(-t * 14f);
            float snareWire = highNoise * noiseEnv * 0.75f;

             out[i] = clamp(body + snareWire);
        }
        return out;
    }

    // Tom 1 / Tom 2 / Floor Tom: Pitch drop sine + subtle harmonic punch
    private float[] synthTom(float startFreq, float endFreq, float duration) {
        int length = (int) (SAMPLE_RATE * duration);
        float[] out = new float[length];
        double phase = 0.0;
        double overtonePhase = 0.0;

        for (int i = 0; i < length; i++) {
            float t = i / (float) SAMPLE_RATE;
            float progress = t / duration;
            float freq = endFreq + (startFreq - endFreq) * (float) Math.pow(1.0 - progress, 2.4);

            phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;
            overtonePhase += (2.0 * Math.PI * freq * 1.5) / SAMPLE_RATE;

            float env = (float) Math.exp(-t * (6.5f / duration));
            float clickEnv = (float) Math.exp(-t * 85f);

            float fundamental = (float) Math.sin(phase) * env * 0.85f;
            float overtone = (float) Math.sin(overtonePhase) * env * 0.15f;
            float attackClick = (random.nextFloat() * 2f - 1f) * clickEnv * 0.25f;

            out[i] = clamp(fundamental + overtone + attackClick);
        }
        return out;
    }

    // Hi-Hat: Crisp metallic noise + high-frequency ring
    private float[] synthHiHat() {
        float duration = 0.11f;
        int length = (int) (SAMPLE_RATE * duration);
        float[] out = new float[length];
        float prevNoise = 0f;
        double ringPhase1 = 0.0;
        double ringPhase2 = 0.0;

        for (int i = 0; i < length; i++) {
            float t = i / (float) SAMPLE_RATE;
            float env = (float) Math.exp(-t * 36f);

            float white = random.nextFloat() * 2f - 1f;
            float hpNoise = white - prevNoise;
            prevNoise = white;

            ringPhase1 += (2.0 * Math.PI * 6400.0) / SAMPLE_RATE;
            ringPhase2 += (2.0 * Math.PI * 9150.0) / SAMPLE_RATE;
            float metallic = (float) (Math.sin(ringPhase1) * 0.5 + Math.sin(ringPhase2) * 0.5) * 0.22f;

            out[i] = clamp((hpNoise * 0.65f + metallic) * env);
        }
        return out;
    }

    // Crash & Ride Cymbal: Inharmonic metallic partials + shimmering noise wash
    private float[] synthCymbal(float duration, float decayRate, boolean isCrash) {
        int length = (int) (SAMPLE_RATE * duration);
        float[] out = new float[length];

        float[] ratios = isCrash
                ? new float[]{1.0f, 1.34f, 1.71f, 2.29f, 3.17f, 4.43f}
                : new float[]{1.0f, 1.48f, 2.04f, 2.86f, 3.92f};
        float baseFreq = isCrash ? 520f : 740f;
        double[] phases = new double[ratios.length];

        float lp = 0f;
        for (int i = 0; i < length; i++) {
            float t = i / (float) SAMPLE_RATE;
            float env = (float) Math.exp(-t * decayRate);
            float attack = Math.min(1f, t / 0.004f);

            float metalSum = 0f;
            for (int r = 0; r < ratios.length; r++) {
                phases[r] += (2.0 * Math.PI * baseFreq * ratios[r]) / SAMPLE_RATE;
                metalSum += (float) Math.sin(phases[r]);
            }
            metalSum /= ratios.length;

            float white = random.nextFloat() * 2f - 1f;
            lp = lp + 0.12f * (white - lp);
            float shimmer = white - lp;

            float mix = isCrash
                    ? (metalSum * 0.45f + shimmer * 0.65f)
                    : (metalSum * 0.65f + shimmer * 0.30f);

            out[i] = clamp(mix * env * attack * 0.75f);
        }
        return out;
    }

    // Constant-power stereo panning (-1.0 kiri .. +1.0 kanan) -> interleaved L, R PCM 16-bit
    private short[] applyPanAndToPcm16(float[] mono, float pan) {
        float clampedPan = Math.max(-1f, Math.min(1f, pan));
        double angle = (clampedPan + 1.0) * (Math.PI / 4.0);
        float leftGain = (float) Math.cos(angle);
        float rightGain = (float) Math.sin(angle);

        short[] stereo = new  short[mono.length * 2];
        for (int i = 0; i < mono.length; i++) {
            float s = mono[i];
            short lSample = (short) (clamp(s * leftGain) * Short.MAX_VALUE);
            short rSample = (short) (clamp(s * rightGain) * Short.MAX_VALUE);
            stereo[i * 2] = lSample;
            stereo[i * 2 + 1] = rSample;
        }
        return stereo;
    }

    private void playStereoPcm(final short[] stereoPcm) {
        int byteSize = stereoPcm.length * 2;
        AudioTrack track = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build())
                .setBufferSizeInBytes(Math.max(byteSize, AudioTrack.getMinBufferSize(
                        SAMPLE_RATE,
                        AudioFormat.CHANNEL_OUT_STEREO,
                        AudioFormat.ENCODING_PCM_16BIT
                )))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build();

        track.write(stereoPcm, 0, stereoPcm.length);
        track.play();

        long durationMs = (stereoPcm.length / 2L) * 1000L / SAMPLE_RATE + 60L;
        try {
            Thread.sleep(durationMs);
        } catch (InterruptedException ignored) {
        }
        track.stop();
        track.release();
    }

    private float clamp(float val) {
        return Math.max(-1f, Math.min(1f, val));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        audioExecutor.shutdownNow();
     }
}