package com.example.myapplication;

public abstract class CrewMember {
    protected int id;
    protected String name;
    protected String specialization;
    protected int skill;
    protected int resilience;
    protected int maxEnergy;
    protected int energy;
    protected int experience;
    protected String location; // Quarters, Simulator, MissionControl

    // statistics
    protected int trainingCount;
    protected int missionCount;
    protected int winCount;

    // training system
    protected boolean isTraining;
    protected int trainingEndDay;
    protected int trainingExpReward;
    protected String trainingType;

    public CrewMember(int id, String name, String specialization,
                      int skill, int resilience, int maxEnergy) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.skill = skill;
        this.resilience = resilience;
        this.maxEnergy = maxEnergy;
        this.energy = maxEnergy;
        this.experience = 0;
        this.location = "Quarters";

        this.trainingCount = 0;
        this.missionCount = 0;
        this.winCount = 0;

        this.isTraining = false;
        this.trainingEndDay = 0;
        this.trainingExpReward = 0;
        this.trainingType = "";
    }

    public int act() {
        return skill + experience;
    }

    public void defend(int incomingDamage) {
        int damage = incomingDamage - resilience;
        if (damage < 0) {
            damage = 0;
        }

        energy -= damage;

        if (energy < 0) {
            energy = 0;
        }
    }

    public void gainExperience(int amount) {
        experience += amount;
    }

    public void train() {
        experience += 1;
        trainingCount += 1;
    }

    public void restoreEnergy() {
        energy = maxEnergy;
    }

    public void recoverEnergy(int amount) {
        energy += amount;
        if (energy > maxEnergy) {
            energy = maxEnergy;
        }
    }

    public boolean isAlive() {
        return energy > 0;
    }

    public void setLocation(String location) {
        this.location = location;

        if ("Quarters".equals(location)) {
            restoreEnergy();
        }
    }

    public void addMissionCount() {
        missionCount++;
    }

    public void addWinCount() {
        winCount++;
    }

    // ===== training system =====
    public void startTraining(String type, int endDay, int expReward) {
        this.isTraining = true;
        this.trainingType = type;
        this.trainingEndDay = endDay;
        this.trainingExpReward = expReward;
    }

    public boolean canFinishTraining(int currentDay) {
        return isTraining && currentDay >= trainingEndDay;
    }

    public String finishTraining() {
        if (!isTraining) {
            return name + " is not training.";
        }

        gainExperience(trainingExpReward);
        trainingCount++;

        String result = name + " finished " + trainingType +
                " and gained " + trainingExpReward + " EXP.";

        isTraining = false;
        trainingEndDay = 0;
        trainingExpReward = 0;
        trainingType = "";

        return result;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public int getSkill() {
        return skill;
    }

    public int getResilience() {
        return resilience;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getEnergy() {
        return energy;
    }

    public int getExperience() {
        return experience;
    }

    public String getLocation() {
        return location;
    }

    public int getTrainingCount() {
        return trainingCount;
    }

    public int getMissionCount() {
        return missionCount;
    }

    public int getWinCount() {
        return winCount;
    }

    public boolean isTraining() {
        return isTraining;
    }

    public int getTrainingEndDay() {
        return trainingEndDay;
    }

    public int getTrainingExpReward() {
        return trainingExpReward;
    }

    public String getTrainingType() {
        return trainingType;
    }

    public String getInfo() {
        String info = specialization + " - " + name
                + " | Energy: " + energy + "/" + maxEnergy
                + " | EXP: " + experience
                + " | Location: " + location
                + " | Trained: " + trainingCount
                + " | Missions: " + missionCount
                + " | Wins: " + winCount;

        if (isTraining) {
            info += " | TRAINING: " + trainingType + " until Day " + trainingEndDay;
        }

        return info;
    }
}