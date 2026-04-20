package com.example.myapplication;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private TextView textSummary;

    private Button btnRecruit;
    private Button btnQuarters;
    private Button btnSimulator;
    private Button btnMissionControl;
    private Button btnMission;
    private Button btnProgress;
    private Button btnNextDay;
    private Button btnUpgradeShip;
    private Button btnRepairShip;

    private Button btnBuyCrew;
    private Button btnBuyShield;
    private Button btnBuyTech;

    private DataManager dataManager;
    private MediaPlayer bgPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textSummary = findViewById(R.id.textSummary);

        btnRecruit = findViewById(R.id.btnRecruit);
        btnQuarters = findViewById(R.id.btnQuarters);
        btnSimulator = findViewById(R.id.btnSimulator);
        btnMissionControl = findViewById(R.id.btnMissionControl);
        btnMission = findViewById(R.id.btnMission);
        btnProgress = findViewById(R.id.btnProgress);
        btnNextDay = findViewById(R.id.btnNextDay);
        btnUpgradeShip = findViewById(R.id.btnUpgradeShip);
        btnRepairShip = findViewById(R.id.btnRepairShip);

        btnBuyCrew = findViewById(R.id.btnBuyCrew);
        btnBuyShield = findViewById(R.id.btnBuyShield);
        btnBuyTech = findViewById(R.id.btnBuyTech);

        dataManager = DataManager.getInstance();

        bgPlayer = MediaPlayer.create(this, R.raw.bg_music);
        if (bgPlayer != null) {
            bgPlayer.setLooping(true);
            bgPlayer.start();
        }

        btnRecruit.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, RecruitActivity.class);
            startActivity(intent);
        });

        btnQuarters.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, CrewListActivity.class);
            intent.putExtra("location", "Quarters");
            startActivity(intent);
        });

        btnSimulator.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, CrewListActivity.class);
            intent.putExtra("location", "Simulator");
            startActivity(intent);
        });

        btnMissionControl.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, CrewListActivity.class);
            intent.putExtra("location", "MissionControl");
            startActivity(intent);
        });

        btnMission.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, MissionActivity.class);
            startActivity(intent);
        });

        btnProgress.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, ProgressActivity.class);
            startActivity(intent);
        });

        btnNextDay.setOnClickListener(view -> {
            int oldTech = dataManager.getTechPoints();

            ArrayList<String> finishedMessages = dataManager.nextDay();

            int gainedTech = dataManager.getTechPoints() - oldTech;

            StringBuilder builder = new StringBuilder();
            builder.append("Day ").append(dataManager.getCurrentDay())
                    .append("\nShip travelled ")
                    .append(dataManager.getTravelSpeed())
                    .append(" distance today.")
                    .append("\nTech gained today: ")
                    .append(gainedTech);

            if (!finishedMessages.isEmpty()) {
                builder.append("\n");
                for (String msg : finishedMessages) {
                    builder.append("\n").append(msg);
                }
            }

            if (dataManager.hasEscapedByDistance()) {
                builder.append("\n\nYou escaped the dangerous universe!");
            }

            if (dataManager.hasWonByTech()) {
                builder.append("\n\nYou developed the super spaceship and won!");
            }

            if (dataManager.hasLost()) {
                builder.append("\n\nThe spaceship has been destroyed.");
            }

            Toast.makeText(this, builder.toString(), Toast.LENGTH_LONG).show();

            updateSummary();
            checkGameEnding();
        });

        btnUpgradeShip.setOnClickListener(view -> {
            int cost = dataManager.getUpgradeCostForNextLevel();

            if (cost == -1) {
                Toast.makeText(this, "Ship is already at max level", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dataManager.upgradeShip();

            if (success) {
                Toast.makeText(this,
                        "Ship upgraded to Level " + dataManager.getShipLevel() +
                                "! Speed is now " + dataManager.getTravelSpeed(),
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,
                        "Not enough ore. Need " + cost + " ore.",
                        Toast.LENGTH_SHORT).show();
            }

            updateSummary();
            checkGameEnding();
        });

        btnRepairShip.setOnClickListener(view -> {
            int repaired = dataManager.repairShip();

            if (repaired == 0) {
                Toast.makeText(this, "No Engineer available to repair!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Ship repaired +" + repaired + " HP", Toast.LENGTH_SHORT).show();
            }

            updateSummary();
            checkGameEnding();
        });

        btnBuyCrew.setOnClickListener(view -> {
            String result = dataManager.buyCheapCrewTicket();
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();
            updateSummary();
            checkGameEnding();
        });

        btnBuyShield.setOnClickListener(view -> {
            String result = dataManager.buyShieldDevice();
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();
            updateSummary();
            checkGameEnding();
        });

        btnBuyTech.setOnClickListener(view -> {
            String result = dataManager.buyTechPack();
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();
            updateSummary();
            checkGameEnding();
        });

        updateSummary();
        checkGameEnding();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateSummary();
        checkGameEnding();

        if (bgPlayer != null && !bgPlayer.isPlaying()) {
            bgPlayer.start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (bgPlayer != null && bgPlayer.isPlaying()) {
            bgPlayer.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bgPlayer != null) {
            bgPlayer.release();
            bgPlayer = null;
        }
    }

    private void checkGameEnding() {
        if (dataManager.hasEscapedByDistance()) {
            Intent intent = new Intent(MainActivity.this, EndingActivity.class);
            intent.putExtra("isVictory", true);
            intent.putExtra("winType", "distance");
            intent.putExtra("day", dataManager.getCurrentDay());
            startActivity(intent);
            finish();
            return;
        }

        if (dataManager.hasWonByTech()) {
            Intent intent = new Intent(MainActivity.this, EndingActivity.class);
            intent.putExtra("isVictory", true);
            intent.putExtra("winType", "tech");
            intent.putExtra("day", dataManager.getCurrentDay());
            startActivity(intent);
            finish();
            return;
        }

        if (dataManager.hasLost()) {
            Intent intent = new Intent(MainActivity.this, EndingActivity.class);
            intent.putExtra("isVictory", false);
            intent.putExtra("loseReason", dataManager.getLoseReason());
            intent.putExtra("day", dataManager.getCurrentDay());
            startActivity(intent);
            finish();
        }
    }

    private void updateSummary() {
        int nextUpgradeCost = dataManager.getUpgradeCostForNextLevel();
        String upgradeText;

        if (nextUpgradeCost == -1) {
            upgradeText = "MAX LEVEL";
        } else {
            upgradeText = String.valueOf(nextUpgradeCost);
        }

        String threatText;
        if (dataManager.hasActiveMissionEvent()) {
            threatText = "Current Event: " + dataManager.getCurrentEventName() +
                    " (" + dataManager.getCurrentEventType() + ")";
        } else {
            threatText = "Current Event: None";
        }

        String traderText;
        if (dataManager.isTraderActive()) {
            traderText = "Trader: Active (" + dataManager.getTraderDaysLeft() + " days left)";
        } else {
            traderText = "Trader: None";
        }

        String summary =
                "Space Colony\n\n" +
                        "Day: " + dataManager.getCurrentDay() + "\n" +
                        "Ship Level: " + dataManager.getShipLevel() + "\n" +
                        "Travel Speed: " + dataManager.getTravelSpeed() + " per day\n" +
                        "Ship HP: " + dataManager.getShipHealth() + " / " + dataManager.getShipMaxHealth() + "\n" +
                        "Ore: " + dataManager.getOre() + "\n" +
                        threatText + "\n" +
                        traderText + "\n\n" +

                        "Quarters: " + dataManager.getCrewCountByLocation("Quarters") + "\n" +
                        "Simulator: " + dataManager.getCrewCountByLocation("Simulator") + "\n" +
                        "Mission Control: " + dataManager.getCrewCountByLocation("MissionControl") + "\n" +
                        "Currently Training: " + dataManager.getCurrentTrainingCount() + " / 2\n" +
                        "Completed Missions: " + dataManager.getCompletedMissions() + "\n\n" +

                        "Distance: " + dataManager.getTravelDistance() + " / " + dataManager.getTargetDistance() + "\n" +
                        "Tech Points: " + dataManager.getTechPoints() + " / " + dataManager.getTargetTechPoints() + "\n" +
                        "Next Upgrade Cost: " + upgradeText + " ore";

        textSummary.setText(summary);

        if (dataManager.isTraderActive()) {
            btnBuyCrew.setVisibility(View.VISIBLE);
            btnBuyShield.setVisibility(View.VISIBLE);
            btnBuyTech.setVisibility(View.VISIBLE);
        } else {
            btnBuyCrew.setVisibility(View.GONE);
            btnBuyShield.setVisibility(View.GONE);
            btnBuyTech.setVisibility(View.GONE);
        }
    }
}