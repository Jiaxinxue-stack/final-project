package com.example.myapplication;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class IntroActivity extends AppCompatActivity {

    private Button btnStartGame;
    private TextView textIntroStory;
    private MediaPlayer introPlayer;

    private Handler handler = new Handler();

    private String fullText =
            "Earth's energy has run out.\n\n" +
                    "You pilot a spaceship into an unknown and dangerous universe in search of new resources.\n\n" +
                    "This region is filled with hostile aliens and deadly natural disasters.\n\n" +
                    "Build your crew, survive the threats, and lead your colony to escape.";

    private int index = 0;
    private boolean isTypingFinished = false;

    private final Runnable typingRunnable = new Runnable() {
        @Override
        public void run() {
            if (index < fullText.length()) {
                textIntroStory.append(String.valueOf(fullText.charAt(index)));
                index++;
                handler.postDelayed(this, 150);
            } else {
                isTypingFinished = true;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);

        btnStartGame = findViewById(R.id.btnStartGame);
        textIntroStory = findViewById(R.id.textIntroStory);

        textIntroStory.setText("");

        try {
            introPlayer = MediaPlayer.create(this, R.raw.intro_music);

            if (introPlayer != null) {
                introPlayer.setLooping(true);
                introPlayer.start();
            } else {
                Toast.makeText(this, "Failed to load intro music", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Music error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        startTypingEffect();

        textIntroStory.setOnClickListener(view -> {
            if (!isTypingFinished) {
                skipTypingEffect();
            }
        });

        btnStartGame.setOnClickListener(view -> {
            stopIntroMusic();

            Intent intent = new Intent(IntroActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void startTypingEffect() {
        handler.postDelayed(typingRunnable, 500);
    }

    private void skipTypingEffect() {
        handler.removeCallbacks(typingRunnable);
        textIntroStory.setText(fullText);
        index = fullText.length();
        isTypingFinished = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (introPlayer != null && introPlayer.isPlaying()) {
            introPlayer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (introPlayer != null) {
            introPlayer.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        stopIntroMusic();
    }

    private void stopIntroMusic() {
        if (introPlayer != null) {
            try {
                if (introPlayer.isPlaying()) {
                    introPlayer.stop();
                }
            } catch (Exception ignored) {
            }
            introPlayer.release();
            introPlayer = null;
        }
    }
}