package com.example.myapplication;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EndingActivity extends AppCompatActivity {

    private ImageView imageEndingBg;
    private TextView textEndingStory;
    private TextView textEndingResult;
    private Button btnRestart;

    private MediaPlayer bgPlayer;

    private Handler handler = new Handler(Looper.getMainLooper());
    private int charIndex = 0;
    private final int typingDelay = 150;

    private String fullStoryText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ending);

        imageEndingBg = findViewById(R.id.imageEndingBg);
        textEndingStory = findViewById(R.id.textEndingStory);
        textEndingResult = findViewById(R.id.textEndingResult);
        btnRestart = findViewById(R.id.btnRestart);

        Intent intent = getIntent();
        boolean isVictory = intent.getBooleanExtra("isVictory", false);
        String winType = intent.getStringExtra("winType");
        String loseReason = intent.getStringExtra("loseReason");
        int day = intent.getIntExtra("day", 1);

        if (isVictory) {
            imageEndingBg.setImageResource(R.drawable.intro_bg);

            fullStoryText =
                    "Congratulations. You have successfully escaped this dangerous universe. " +
                            "However, the challenge is not over, and the journey still continues.";

            String methodText;
            if ("distance".equals(winType)) {
                methodText = "Victory Type: Escape Victory";
            } else if ("tech".equals(winType)) {
                methodText = "Victory Type: Technology Victory";
            } else {
                methodText = "Victory Type: Unknown";
            }

            textEndingResult.setText(
                    "Victory achieved on Day " + day + "\n" + methodText
            );
        } else {
            imageEndingBg.setImageResource(R.drawable.disaster);

            fullStoryText =
                    "Unfortunately, you may never leave this universe. " +
                            "But the seeds of civilization have already been scattered, " +
                            "and the story will continue to be written.";

            String reasonText;
            if (loseReason == null || loseReason.isEmpty()) {
                reasonText = "Defeat Reason: Unknown";
            } else {
                reasonText = "Defeat Reason: " + loseReason;
            }

            textEndingResult.setText(
                    "Defeat on Day " + day + "\n" + reasonText
            );
        }

        startTypingEffect();

        bgPlayer = MediaPlayer.create(this, R.raw.intro_music);
        if (bgPlayer != null) {
            bgPlayer.setLooping(true);
            bgPlayer.start();
        }

        btnRestart.setOnClickListener(view -> {
            Intent restartIntent = new Intent(EndingActivity.this, IntroActivity.class);
            restartIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(restartIntent);
            finish();
        });
    }

    private void startTypingEffect() {
        textEndingStory.setText("");
        charIndex = 0;

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (charIndex < fullStoryText.length()) {
                    textEndingStory.append(String.valueOf(fullStoryText.charAt(charIndex)));
                    charIndex++;
                    handler.postDelayed(this, typingDelay);
                }
            }
        }, typingDelay);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (bgPlayer != null && bgPlayer.isPlaying()) {
            bgPlayer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bgPlayer != null && !bgPlayer.isPlaying()) {
            bgPlayer.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);

        if (bgPlayer != null) {
            bgPlayer.release();
            bgPlayer = null;
        }
    }
}