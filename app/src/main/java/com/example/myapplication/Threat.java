package com.example.myapplication;

public class Threat {
    private String name;
    private int skill;
    private int resilience;
    private int maxEnergy;
    private int energy;

    public Threat(String name, int skill, int resilience, int maxEnergy) {
        this.name = name;
        this.skill = skill;
        this.resilience = resilience;
        this.maxEnergy = maxEnergy;
        this.energy = maxEnergy;
    }

    public int act() {
        return skill;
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

    public boolean isAlive() {
        return energy > 0;
    }

    public String getName() {
        return name;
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
}