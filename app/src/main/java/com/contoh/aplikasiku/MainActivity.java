package com.contoh.aplikasiku;

import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.lang.reflect.Field;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer bgmPlayer;
    private MediaPlayer sfxPlayer;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 36, 36, 36);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        scrollView.addView(root);

        TextView title = new TextView(this);
        title.setText("Audio Game Penjual Ayam Penyet");
        title.setTextSize(20f);
        title.setTextColor(Color.BLACK);
        title.setPadding(0, 0, 0, 16);
        root.addView(title);

        tvStatus = new TextView(this);
        tvStatus.setText("Status: Siap");
        tvStatus.setTextSize(15f);
        tvStatus.setTextColor(Color.DKGRAY);
        tvStatus.setPadding(0, 0, 0, 24);
        root.addView(tvStatus);

        // audio 1: musik latar (loop)
        root.addView(createButton("audio 1 - Musik Latar (Play)", v -> playAudio1Music()));
        root.addView(createButton("audio 1 - Stop Musik Latar", v -> stopMusic()));

        // audio 2: memasak
        root.addView(createButton("audio 2 - Memasak", v -> playAudio2Memasak()));

        // audio 3: nyalakan kompor
        root.addView(createButton("audio 3 - Nyalakan Kompor", v -> playAudio3NyalakanKompor()));

        // audio 4: matikan kompor
        root.addView(createButton("audio 4 - Matikan Kompor", v -> playAudio4MatikanKompor()));

        // audio 5: menerima koin
        root.addView(createButton("audio 5 - Menerima Koin", v -> playAudio5TerimaKoin()));

        // audio 6: berikan makanan
        root.addView(createButton("audio 6 - Berikan Makanan", v -> playAudio6BerikanMakanan()));

        setContentView(scrollView);
    }

    private Button createButton(String label, View.OnClickListener listener) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setAllCaps(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 16);
        btn.setLayoutParams(params);
        btn.setOnClickListener(listener);
        return btn;
    }

    // Pemanggilan audio sesuai urutan
    public void playAudio1Music() {
        stopMusic();
        int resId = getRawResId("audio_1");
        if (resId == 0) {
            notifyMissing("audio_1");
            return;
        }
        bgmPlayer = MediaPlayer.create(this, resId);
        if (bgmPlayer != null) {
            bgmPlayer.setLooping(true);
            bgmPlayer.start();
            updateStatus("Memutar audio 1: Musik latar");
        } else {
            notifyMissing("audio_1");
        }
    }

    public void stopMusic() {
        if (bgmPlayer != null) {
            try {
                if (bgmPlayer.isPlaying()) {
                    bgmPlayer.stop();
                }
            } catch (Exception ignored) {
            }
            bgmPlayer.release();
            bgmPlayer = null;
            updateStatus("Musik latar dihentikan");
        }
    }

    public void playAudio2Memasak() {
        playSfx("audio_2", "audio 2: Memasak");
    }

    public void playAudio3NyalakanKompor() {
        playSfx("audio_3", "audio 3: Nyalakan kompor");
    }

    public void  playAudio4MatikanKompor() {
        playSfx("audio_4", "audio 4: Matikan kompor");
    }

    public void playAudio5TerimaKoin() {
        playSfx("audio_5", "audio 5: Menerima koin");
    }

    public void playAudio6BerikanMakanan() {
        playSfx("audio_6", "audio 6: Berikan makanan");
    }

    private void playSfx(String rawName, String label) {
        releaseSfx();
        int resId = getRawResId(rawName);
        if (resId == 0) {
            notifyMissing(rawName);
            return;
        }
        sfxPlayer = MediaPlayer.create(this, resId);
        if (sfxPlayer != null) {
            sfxPlayer.setOnCompletionListener(mp -> releaseSfx());
            sfxPlayer.start();
            updateStatus("Memutar " + label);
        } else {
            notifyMissing(rawName);
        }
    }

    private int getRawResId(String name) {
        try {
            Field field = R.raw.class.getField(name);
            return field.getInt(null);
        } catch (Exception e) {
            return 0;
        }
    }

    private void releaseSfx() {
        if (sfxPlayer != null) {
            try {
                if (sfxPlayer.isPlaying()) {
                    sfxPlayer.stop();
                }
            } catch (Exception ignored) {
            }
            sfxPlayer.release();
            sfxPlayer = null;
        }
    }

    private void updateStatus(String text) {
        if (tvStatus != null) {
            tvStatus.setText("Status: " + text);
        }
    }

    private void notifyMissing(String rawName) {
        String msg = "File res/raw/" + rawName + " belum ada";
        updateStatus(msg);
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (bgmPlayer != null) {
            try {
                if (bgmPlayer.isPlaying()) {
                    bgmPlayer.pause();
                }
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bgmPlayer != null) {
            try {
                bgmPlayer.start();
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopMusic();
        releaseSfx();
     }
}