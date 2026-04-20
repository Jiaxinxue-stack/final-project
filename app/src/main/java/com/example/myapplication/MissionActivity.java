package com.example.myapplication;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MissionActivity extends AppCompatActivity {

    private TextView textMissionInfo;
    private TextView textMissionLog;
    private RecyclerView recyclerMissionCrew;
    private Button btnStartMission;
    private Button btnResolveEvent;
    private Button btnMiningMission;

    private ImageView imageCrew1;
    private ImageView imageCrew2;
    private ImageView imageThreat;
    private TextView textCrew1Name;
    private TextView textCrew2Name;
    private TextView textThreatName;
    private TextView textCrew1Hp;
    private TextView textCrew2Hp;
    private TextView textShipHp;
    private TextView textThreatHp;
    private ProgressBar barCrew1;
    private ProgressBar barCrew2;
    private ProgressBar barShipHp;
    private ProgressBar barThreatHp;

    private DataManager dataManager;
    private MissionManager missionManager;

    private ArrayList<CrewMember> missionControlList;
    private ArrayList<CrewMember> selectedList;
    private MissionSelectAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mission);

        textMissionInfo = findViewById(R.id.textMissionInfo);
        textMissionLog = findViewById(R.id.textMissionLog);
        recyclerMissionCrew = findViewById(R.id.recyclerMissionCrew);
        btnStartMission = findViewById(R.id.btnStartMission);
        btnResolveEvent = findViewById(R.id.btnResolveEvent);
        btnMiningMission = findViewById(R.id.btnMiningMission);

        imageCrew1 = findViewById(R.id.imageCrew1);
        imageCrew2 = findViewById(R.id.imageCrew2);
        imageThreat = findViewById(R.id.imageThreat);
        textCrew1Name = findViewById(R.id.textCrew1Name);
        textCrew2Name = findViewById(R.id.textCrew2Name);
        textThreatName = findViewById(R.id.textThreatName);
        textCrew1Hp = findViewById(R.id.textCrew1Hp);
        textCrew2Hp = findViewById(R.id.textCrew2Hp);
        textShipHp = findViewById(R.id.textShipHp);
        textThreatHp = findViewById(R.id.textThreatHp);
        barCrew1 = findViewById(R.id.barCrew1);
        barCrew2 = findViewById(R.id.barCrew2);
        barShipHp = findViewById(R.id.barShipHp);
        barThreatHp = findViewById(R.id.barThreatHp);

        dataManager = DataManager.getInstance();
        missionManager = new MissionManager();

        selectedList = new ArrayList<>();

        recyclerMissionCrew.setLayoutManager(new LinearLayoutManager(this));

        loadMissionCrew();
        updateVisualPanel();

        btnResolveEvent.setOnClickListener(view -> {
            String result;

            if (dataManager.isAlienHelpActive()) {
                result = dataManager.resolveAlienHelpEvent();
                animateThreatBarTo(0, getCurrentThreatMaxHp());
            } else if (dataManager.isOreMissionActive()) {
                result = dataManager.resolveOreMissionEvent();
                animateThreatBarTo(0, getCurrentThreatMaxHp());
            } else {
                result = "No direct event to resolve here.";
            }

            textMissionLog.setText(result);
            loadMissionCrew();
            updateVisualPanel();
        });

        btnStartMission.setOnClickListener(view -> {
            if (selectedList.size() != 2) {
                Toast.makeText(MissionActivity.this, "Please select exactly 2 crew members.", Toast.LENGTH_SHORT).show();
                return;
            }

            int oldShipHp = dataManager.getShipHealth();

            CrewMember a = selectedList.get(0);
            CrewMember b = selectedList.get(1);

            String log = missionManager.startMission(a, b);
            textMissionLog.setText(log);

            boolean missionSuccess = log.contains("=== MISSION COMPLETE ===");
            if (missionSuccess) {
                animateThreatBarTo(0, getCurrentThreatMaxHp());
            } else {
                animateThreatBarTo(8, getCurrentThreatMaxHp());
            }

            selectedList.clear();
            loadMissionCrew();
            updateVisualPanel();

            if (dataManager.getShipHealth() != oldShipHp) {
                updateShipHpBar();
            }
        });

        btnMiningMission.setOnClickListener(view -> {
            if (selectedList.size() != 2) {
                Toast.makeText(MissionActivity.this, "Please select exactly 2 crew members.", Toast.LENGTH_SHORT).show();
                return;
            }

            CrewMember a = selectedList.get(0);
            CrewMember b = selectedList.get(1);

            String log = missionManager.startMiningMission(a, b);
            textMissionLog.setText(log);

            animateThreatBarTo(0, getCurrentThreatMaxHp());

            selectedList.clear();
            loadMissionCrew();
            updateVisualPanel();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMissionCrew();
        updateVisualPanel();
    }

    private void loadMissionCrew() {
        missionControlList = dataManager.getCrewByLocation("MissionControl");

        adapter = new MissionSelectAdapter(missionControlList, selectedList, this::updateVisualPanel);
        recyclerMissionCrew.setAdapter(adapter);

        String info = "Crew in Mission Control: " + missionControlList.size() + " | Select 2 crew members.";

        if (dataManager.hasActiveMissionEvent()) {
            info += "\nCurrent Event: " + dataManager.getCurrentEventName()
                    + " (" + dataManager.getCurrentEventType() + ")";

            if (dataManager.getCurrentEventDaysLeft() > 0) {
                info += "\nEvent expires in: " + dataManager.getCurrentEventDaysLeft() + " day(s)";
            }
        } else {
            info += "\nNo special event mission active.";
        }

        info += "\nStandard Mining Mission reward: Ore +2";

        textMissionInfo.setText(info);

        if (dataManager.isAlienAttackActive()) {
            btnResolveEvent.setVisibility(android.view.View.GONE);
            btnStartMission.setVisibility(android.view.View.VISIBLE);
            btnMiningMission.setVisibility(android.view.View.GONE);
        } else if (dataManager.isAlienHelpActive() || dataManager.isOreMissionActive()) {
            btnResolveEvent.setVisibility(android.view.View.VISIBLE);
            btnStartMission.setVisibility(android.view.View.GONE);
            btnMiningMission.setVisibility(android.view.View.GONE);
        } else {
            btnResolveEvent.setVisibility(android.view.View.GONE);
            btnStartMission.setVisibility(android.view.View.VISIBLE);
            btnMiningMission.setVisibility(android.view.View.VISIBLE);
        }
    }

    private void updateVisualPanel() {
        updateCrewPreview(0, imageCrew1, textCrew1Name, textCrew1Hp, barCrew1);
        updateCrewPreview(1, imageCrew2, textCrew2Name, textCrew2Hp, barCrew2);
        updateShipHpBar();

        int threatMaxHp = getCurrentThreatMaxHp();
        barThreatHp.setMax(threatMaxHp);
        barThreatHp.setProgress(threatMaxHp);
        textThreatHp.setText("Enemy HP: " + threatMaxHp + " / " + threatMaxHp);

        if (dataManager.isAlienAttackActive()) {
            imageThreat.setImageResource(R.drawable.alien);
            textThreatName.setText(dataManager.getCurrentEventName());

        } else if (dataManager.isAlienHelpActive()) {
            imageThreat.setImageResource(R.drawable.alien);
            textThreatName.setText(dataManager.getCurrentEventName());

        } else if (dataManager.isOreMissionActive()) {
            imageThreat.setImageResource(android.R.drawable.ic_menu_compass);
            textThreatName.setText(dataManager.getCurrentEventName());

        } else if (dataManager.isTraderActive()) {
            imageThreat.setImageResource(R.drawable.trader);
            textThreatName.setText("Space Trader");

        } else {
            imageThreat.setImageResource(R.drawable.disaster);
            textThreatName.setText("Standard Mission Target");
        }
    }

    private void updateShipHpBar() {
        barShipHp.setMax(dataManager.getShipMaxHealth());
        barShipHp.setProgress(dataManager.getShipHealth());
        textShipHp.setText("Ship HP: " + dataManager.getShipHealth() + " / " + dataManager.getShipMaxHealth());
    }

    private int getCurrentThreatMaxHp() {
        if (dataManager.isAlienAttackActive()) {
            return 28;
        } else if (dataManager.isAlienHelpActive()) {
            return 12;
        } else if (dataManager.isOreMissionActive()) {
            return 15;
        } else if (dataManager.isTraderActive()) {
            return 18;
        } else {
            return 20;
        }
    }

    private void animateThreatBarTo(int targetValue, int maxValue) {
        int start = barThreatHp.getProgress();

        ValueAnimator animator = ValueAnimator.ofInt(start, targetValue);
        animator.setDuration(700);
        animator.addUpdateListener(animation -> {
            int value = (int) animation.getAnimatedValue();
            barThreatHp.setMax(maxValue);
            barThreatHp.setProgress(value);
            textThreatHp.setText("Enemy HP: " + value + " / " + maxValue);
        });
        animator.start();
    }

    private void updateCrewPreview(int index,
                                   ImageView imageView,
                                   TextView nameView,
                                   TextView hpView,
                                   ProgressBar bar) {
        if (selectedList.size() > index) {
            CrewMember member = selectedList.get(index);

            imageView.setImageResource(getCrewImage(member));
            nameView.setText(member.getName() + " (" + member.getSpecialization() + ")");
            bar.setMax(member.getMaxEnergy());
            bar.setProgress(member.getEnergy());
            hpView.setText(member.getEnergy() + " / " + member.getMaxEnergy());
        } else {
            imageView.setImageResource(R.drawable.pilot);
            nameView.setText(index == 0 ? "Crew 1" : "Crew 2");
            bar.setMax(100);
            bar.setProgress(0);
            hpView.setText("0 / 0");
        }
    }

    private int getCrewImage(CrewMember member) {
        String type = member.getSpecialization();

        if ("Pilot".equals(type)) return R.drawable.pilot;
        if ("Engineer".equals(type)) return R.drawable.engineer;
        if ("Medic".equals(type)) return R.drawable.medic;
        if ("Scientist".equals(type)) return R.drawable.scientist;
        if ("Soldier".equals(type)) return R.drawable.soldier;

        return R.drawable.pilot;
    }
}