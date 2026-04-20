package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class CrewListActivity extends AppCompatActivity {

    private TextView textTitle;
    private TextView textSelected;
    private ListView listViewCrew;

    private Button btnShortTraining;
    private Button btnMediumTraining;
    private Button btnLongTraining;

    private DataManager dataManager;
    private ArrayList<CrewMember> crewList;
    private CrewMember selectedMember;
    private String location;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crew_list);

        textTitle = findViewById(R.id.textTitle);
        textSelected = findViewById(R.id.textSelected);
        listViewCrew = findViewById(R.id.listViewCrew);

        btnShortTraining = findViewById(R.id.btnShortTraining);
        btnMediumTraining = findViewById(R.id.btnMediumTraining);
        btnLongTraining = findViewById(R.id.btnLongTraining);

        dataManager = DataManager.getInstance();

        location = getIntent().getStringExtra("location");
        if (location == null) {
            location = "Quarters";
        }

        textTitle.setText(location + " Crew List");
        textSelected.setText("Selected: None");

        if (!location.equals("Simulator")) {
            btnShortTraining.setVisibility(View.GONE);
            btnMediumTraining.setVisibility(View.GONE);
            btnLongTraining.setVisibility(View.GONE);
            textSelected.setVisibility(View.GONE);
        }

        loadCrewList();

        listViewCrew.setOnItemClickListener((parent, view, position, id) -> {
            selectedMember = crewList.get(position);

            if (location.equals("Simulator")) {
                textSelected.setText("Selected: " + selectedMember.getName());
            }
        });

        listViewCrew.setOnItemLongClickListener((parent, view, position, id) -> {
            CrewMember member = crewList.get(position);

            if (location.equals("Quarters")) {
                int simulatorCount = dataManager.getCrewCountByLocation("Simulator");
                if (simulatorCount >= 2) {
                    Toast.makeText(this, "Simulator is full (max 2)", Toast.LENGTH_SHORT).show();
                    return true;
                }

                member.setLocation("Simulator");
                Toast.makeText(this, member.getName() + " moved to Simulator", Toast.LENGTH_SHORT).show();
                loadCrewList();
                return true;
            }

            if (location.equals("Simulator")) {
                int missionCount = dataManager.getCrewCountByLocation("MissionControl");
                if (missionCount >= 2) {
                    Toast.makeText(this, "Mission Control is full (max 2)", Toast.LENGTH_SHORT).show();
                    return true;
                }

                member.setLocation("MissionControl");
                Toast.makeText(this, member.getName() + " moved to Mission Control", Toast.LENGTH_SHORT).show();

                if (selectedMember == member) {
                    selectedMember = null;
                    textSelected.setText("Selected: None");
                }

                loadCrewList();
                return true;
            }

            if (location.equals("MissionControl")) {
                member.setLocation("Quarters");
                Toast.makeText(this, member.getName() + " returned to Quarters", Toast.LENGTH_SHORT).show();
                loadCrewList();
                return true;
            }

            return false;
        });

        btnShortTraining.setOnClickListener(v -> startTraining("short"));
        btnMediumTraining.setOnClickListener(v -> startTraining("medium"));
        btnLongTraining.setOnClickListener(v -> startTraining("long"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCrewList();
    }

    private void loadCrewList() {
        crewList = dataManager.getCrewByLocation(location);

        ArrayAdapter<CrewMember> adapter = new ArrayAdapter<CrewMember>(
                this,
                R.layout.item_crew_list,
                crewList
        ) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View view = getLayoutInflater().inflate(R.layout.item_crew_list, parent, false);

                ImageView imageCrew = view.findViewById(R.id.imageCrew);
                TextView textCrewInfo = view.findViewById(R.id.textCrewInfo);

                CrewMember member = crewList.get(position);
                textCrewInfo.setText(member.getInfo());

                String type = member.getSpecialization();
                if (type.equals("Pilot")) {
                    imageCrew.setImageResource(R.drawable.pilot);
                } else if (type.equals("Engineer")) {
                    imageCrew.setImageResource(R.drawable.engineer);
                } else if (type.equals("Medic")) {
                    imageCrew.setImageResource(R.drawable.medic);
                } else if (type.equals("Scientist")) {
                    imageCrew.setImageResource(R.drawable.scientist);
                } else if (type.equals("Soldier")) {
                    imageCrew.setImageResource(R.drawable.soldier);
                }

                return view;
            }
        };

        listViewCrew.setAdapter(adapter);
        textTitle.setText(location + " Crew List (" + crewList.size() + ")");
    }

    private void startTraining(String type) {
        if (!location.equals("Simulator")) {
            return;
        }

        if (selectedMember == null) {
            Toast.makeText(this, "Please select a crew member first", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedMember.isTraining()) {
            Toast.makeText(this, selectedMember.getName() + " is already training", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = false;

        if (type.equals("short")) {
            success = dataManager.startShortTraining(selectedMember);
        } else if (type.equals("medium")) {
            success = dataManager.startMediumTraining(selectedMember);
        } else if (type.equals("long")) {
            success = dataManager.startLongTraining(selectedMember);
        }

        if (success) {
            Toast.makeText(this, selectedMember.getName() + " started training", Toast.LENGTH_SHORT).show();
            loadCrewList();
        } else {
            Toast.makeText(this, "Cannot start training. Max 2 crew can train at once.", Toast.LENGTH_SHORT).show();
        }
    }
}