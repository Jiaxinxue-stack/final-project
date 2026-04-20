package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProgressActivity extends AppCompatActivity {

    private DataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dataManager = DataManager.getInstance();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#101820"));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 40, 40, 40);

        TextView title = new TextView(this);
        title.setText("Victory Progress");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);

        TextView generalInfo = new TextView(this);
        generalInfo.setTextSize(18);
        generalInfo.setTextColor(Color.WHITE);
        generalInfo.setPadding(0, 30, 0, 30);

        String threatText;
        if (dataManager.hasActiveMissionEvent()) {
            threatText = dataManager.getCurrentEventName();
        } else {
            threatText = "None";
        }

        String traderText;
        if (dataManager.isTraderActive()) {
            traderText = "Active (" + dataManager.getTraderDaysLeft() + " days left)";
        } else {
            traderText = "None";
        }

        String shieldText;
        if (dataManager.hasShieldDevice()) {
            shieldText = "Owned";
        } else {
            shieldText = "None";
        }

        generalInfo.setText(
                "Current Day: " + dataManager.getCurrentDay() +
                        "\nShip Level: " + dataManager.getShipLevel() +
                        "\nTravel Speed: " + dataManager.getTravelSpeed() + " per day" +
                        "\nShip HP: " + dataManager.getShipHealth() + " / " + dataManager.getShipMaxHealth() +
                        "\nOre: " + dataManager.getOre() +
                        "\nCurrent Event: " + threatText +
                        "\nTrader: " + traderText +
                        "\nShield Device: " + shieldText
        );

        TextView distanceTitle = new TextView(this);
        distanceTitle.setText("Escape Route Progress");
        distanceTitle.setTextSize(20);
        distanceTitle.setTextColor(Color.WHITE);

        TextView distanceInfo = new TextView(this);
        distanceInfo.setTextSize(16);
        distanceInfo.setTextColor(Color.WHITE);
        distanceInfo.setPadding(0, 20, 0, 30);
        distanceInfo.setText(
                "Distance travelled: " + dataManager.getTravelDistance() + " / " + dataManager.getTargetDistance() +
                        "\nRemaining distance: " + dataManager.getRemainingDistance() +
                        "\nEstimated days to escape: " + dataManager.getEstimatedDaysToEscape()
        );

        TextView techTitle = new TextView(this);
        techTitle.setText("Super Spaceship Research");
        techTitle.setTextSize(20);
        techTitle.setTextColor(Color.WHITE);

        String techDayText;
        if (dataManager.getEstimatedDaysToTechWin() == -1) {
            techDayText = "No scientist available";
        } else {
            techDayText = String.valueOf(dataManager.getEstimatedDaysToTechWin());
        }

        TextView techInfo = new TextView(this);
        techInfo.setTextSize(16);
        techInfo.setTextColor(Color.WHITE);
        techInfo.setPadding(0, 20, 0, 30);
        techInfo.setText(
                "Tech points: " + dataManager.getTechPoints() + " / " + dataManager.getTargetTechPoints() +
                        "\nRemaining tech points: " + dataManager.getRemainingTechPoints() +
                        "\nEstimated days to tech victory: " + techDayText
        );

        TextView upgradeInfo = new TextView(this);
        upgradeInfo.setTextSize(16);
        upgradeInfo.setTextColor(Color.WHITE);

        int nextUpgradeCost = dataManager.getUpgradeCostForNextLevel();
        if (nextUpgradeCost == -1) {
            upgradeInfo.setText("Ship upgrade status: MAX LEVEL REACHED");
        } else {
            upgradeInfo.setText("Next ship upgrade cost: " + nextUpgradeCost + " ore");
        }

        layout.addView(title);
        layout.addView(generalInfo);
        layout.addView(distanceTitle);
        layout.addView(distanceInfo);
        layout.addView(techTitle);
        layout.addView(techInfo);
        layout.addView(upgradeInfo);

        scrollView.addView(layout);
        setContentView(scrollView);
    }
}