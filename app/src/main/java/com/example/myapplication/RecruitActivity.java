package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RecruitActivity extends AppCompatActivity {

    private EditText editName;
    private Spinner spinnerSpecialization;
    private Button btnCreateCrew;
    private Button btnBack;
    private TextView textOreInfo;

    private DataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recruit);

        editName = findViewById(R.id.editName);
        spinnerSpecialization = findViewById(R.id.spinnerSpecialization);
        btnCreateCrew = findViewById(R.id.btnCreateCrew);
        btnBack = findViewById(R.id.btnBack);
        textOreInfo = findViewById(R.id.textOreInfo);

        dataManager = DataManager.getInstance();

        String[] specializations = {"Pilot", "Engineer", "Medic", "Scientist", "Soldier"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                specializations
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSpecialization.setAdapter(adapter);

        updateOreInfo();

        spinnerSpecialization.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateOreInfo();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        btnCreateCrew.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                createCrewMember();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateOreInfo();
    }

    private void createCrewMember() {
        String name = editName.getText().toString().trim();
        String specialization = spinnerSpecialization.getSelectedItem().toString();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter a name.", Toast.LENGTH_SHORT).show();
            return;
        }

        int cost = dataManager.getRecruitCost(specialization);

        if (!dataManager.useOre(cost)) {
            Toast.makeText(this, "Not enough ore. Need " + cost + " ore.", Toast.LENGTH_SHORT).show();
            updateOreInfo();
            return;
        }

        int id = dataManager.getNextId();
        CrewMember newMember = null;

        switch (specialization) {
            case "Pilot":
                newMember = new Pilot(id, name);
                break;
            case "Engineer":
                newMember = new Engineer(id, name);
                break;
            case "Medic":
                newMember = new Medic(id, name);
                break;
            case "Scientist":
                newMember = new Scientist(id, name);
                break;
            case "Soldier":
                newMember = new Soldier(id, name);
                break;
        }

        if (newMember != null) {
            dataManager.addCrewMember(newMember);
            Toast.makeText(this, specialization + " " + name + " created. Ore -" + cost, Toast.LENGTH_SHORT).show();
            editName.setText("");
            spinnerSpecialization.setSelection(0);
            updateOreInfo();
        }
    }

    private void updateOreInfo() {
        String specialization = spinnerSpecialization.getSelectedItem() == null
                ? "Pilot"
                : spinnerSpecialization.getSelectedItem().toString();

        int cost = dataManager.getRecruitCost(specialization);

        textOreInfo.setText(
                "Current Ore: " + dataManager.getOre() +
                        "\nRecruit Cost (" + specialization + "): " + cost
        );
    }
}