package com.example.myapplication;

import java.util.Random;

public class MissionManager {
    private DataManager dataManager;
    private Random random;

    public MissionManager() {
        dataManager = DataManager.getInstance();
        random = new Random();
    }

    public Threat generateThreat() {
        if (dataManager.isAlienAttackActive()) {
            return new Threat(dataManager.getCurrentEventName(), 7, 2, 28);
        }

        int missionNumber = dataManager.getCompletedMissions();
        int skill = 4 + missionNumber;
        int resilience = 2;
        int energy = 25 + missionNumber * 3;

        String[] names = {
                "Asteroid Storm",
                "Alien Attack",
                "Solar Flare",
                "Fuel Leakage",
                "Fire in the Kitchen"
        };

        String name = names[random.nextInt(names.length)];
        return new Threat(name, skill, resilience, energy);
    }

    private int getCombatAttack(CrewMember member) {
        int attack = member.act() + random.nextInt(4);

        // Soldier bonus: stronger in combat
        if ("Soldier".equals(member.getSpecialization())) {
            attack += 2;
        }

        return attack;
    }

    private boolean teamHasMedic(CrewMember a, CrewMember b) {
        return ("Medic".equals(a.getSpecialization()) && a.isAlive()) ||
                ("Medic".equals(b.getSpecialization()) && b.isAlive());
    }

    private void applyMedicRecovery(CrewMember a, CrewMember b, StringBuilder log) {
        if (teamHasMedic(a, b)) {
            if (a.isAlive()) {
                a.recoverEnergy(4);
            }
            if (b.isAlive()) {
                b.recoverEnergy(4);
            }
            log.append("Medic support activated: surviving crew recover 4 energy.\n");
        }
    }

    public String startMission(CrewMember a, CrewMember b) {
        if (a == null || b == null) {
            return "Mission failed: two crew members are required.";
        }

        if (!"MissionControl".equals(a.getLocation()) || !"MissionControl".equals(b.getLocation())) {
            return "Mission failed: both crew members must be in Mission Control.";
        }

        boolean eventMission = dataManager.isAlienAttackActive();

        Threat threat = generateThreat();
        StringBuilder log = new StringBuilder();

        a.addMissionCount();
        b.addMissionCount();

        log.append("=== MISSION START ===\n");
        log.append("Threat: ").append(threat.getName())
                .append(" | Skill: ").append(threat.getSkill())
                .append(" | Resilience: ").append(threat.getResilience())
                .append(" | Energy: ").append(threat.getEnergy())
                .append("/").append(threat.getMaxEnergy()).append("\n\n");

        int round = 1;
        boolean medicSupport = teamHasMedic(a, b);

        while (threat.isAlive() && (a.isAlive() || b.isAlive())) {
            log.append("--- Round ").append(round).append(" ---\n");

            if (a.isAlive()) {
                int attackA = getCombatAttack(a);
                int threatBefore = threat.getEnergy();
                threat.defend(attackA);
                int dealt = threatBefore - threat.getEnergy();

                log.append(a.getSpecialization()).append("(").append(a.getName())
                        .append(") attacks ").append(threat.getName())
                        .append(" and deals ").append(dealt).append(" damage.\n");

                if (threat.isAlive()) {
                    int crewBefore = a.getEnergy();
                    int incoming = threat.act() + random.nextInt(3);

                    // Medic bonus: team takes slightly less damage
                    if (medicSupport) {
                        incoming -= 2;
                        if (incoming < 0) {
                            incoming = 0;
                        }
                    }

                    a.defend(incoming);
                    int taken = crewBefore - a.getEnergy();

                    log.append(threat.getName()).append(" retaliates against ")
                            .append(a.getName()).append(" and deals ")
                            .append(taken).append(" damage.\n");

                    if (!a.isAlive()) {
                        log.append(a.getName()).append(" has died.\n");
                        dataManager.removeCrewMember(a.getId());
                    }
                }
            }

            if (threat.isAlive() && b.isAlive()) {
                int attackB = getCombatAttack(b);
                int threatBefore = threat.getEnergy();
                threat.defend(attackB);
                int dealt = threatBefore - threat.getEnergy();

                log.append(b.getSpecialization()).append("(").append(b.getName())
                        .append(") attacks ").append(threat.getName())
                        .append(" and deals ").append(dealt).append(" damage.\n");

                if (threat.isAlive()) {
                    int crewBefore = b.getEnergy();
                    int incoming = threat.act() + random.nextInt(3);

                    if (medicSupport) {
                        incoming -= 2;
                        if (incoming < 0) {
                            incoming = 0;
                        }
                    }

                    b.defend(incoming);
                    int taken = crewBefore - b.getEnergy();

                    log.append(threat.getName()).append(" retaliates against ")
                            .append(b.getName()).append(" and deals ")
                            .append(taken).append(" damage.\n");

                    if (!b.isAlive()) {
                        log.append(b.getName()).append(" has died.\n");
                        dataManager.removeCrewMember(b.getId());
                    }
                }
            }

            log.append("\n");
            round++;
        }

        if (!threat.isAlive()) {
            log.append("=== MISSION COMPLETE ===\n");

            if (a.isAlive()) {
                a.gainExperience(1);
                a.addWinCount();
                log.append(a.getName()).append(" gains 1 EXP.\n");
            }

            if (b.isAlive()) {
                b.gainExperience(1);
                b.addWinCount();
                log.append(b.getName()).append(" gains 1 EXP.\n");
            }

            applyMedicRecovery(a, b, log);

            if (eventMission) {
                int oreReward = dataManager.getCurrentEventOreReward();
                dataManager.addOre(oreReward);
                log.append("Alien threat neutralized! Ore +").append(oreReward).append("\n");
                dataManager.clearCurrentEvent();
            } else {
                int normalOreReward = 2 + random.nextInt(3);
                dataManager.addOre(normalOreReward);
                log.append("Mission reward: Ore +").append(normalOreReward).append("\n");
            }

            dataManager.increaseCompletedMissions();
        } else {
            log.append("=== MISSION FAILED ===\n");
            log.append("All crew members were lost.\n");

            dataManager.damageShip(5);
            log.append("Ship takes 5 damage due to mission failure.\n");
        }

        return log.toString();
    }

    public String startMiningMission(CrewMember a, CrewMember b) {
        if (a == null || b == null) {
            return "Mining mission failed: two crew members are required.";
        }

        if (!"MissionControl".equals(a.getLocation()) || !"MissionControl".equals(b.getLocation())) {
            return "Mining mission failed: both crew members must be in Mission Control.";
        }

        StringBuilder log = new StringBuilder();

        a.addMissionCount();
        b.addMissionCount();

        log.append("=== STANDARD MINING MISSION ===\n");
        log.append("Team: ").append(a.getName()).append(" + ").append(b.getName()).append("\n\n");

        int miningScore = a.act() + b.act() + random.nextInt(4);

        int pilotBonus = 0;
        if ("Pilot".equals(a.getSpecialization())) {
            pilotBonus += 3;
        }
        if ("Pilot".equals(b.getSpecialization())) {
            pilotBonus += 3;
        }

        miningScore += pilotBonus;

        if (pilotBonus > 0) {
            log.append("Pilot bonus applied: +").append(pilotBonus).append(" mining efficiency.\n");
        }

        if (miningScore >= 12) {
            int oreReward = 2;

            // extra ore if a Pilot joins the mining mission
            if ("Pilot".equals(a.getSpecialization())) {
                oreReward += 1;
            }
            if ("Pilot".equals(b.getSpecialization())) {
                oreReward += 1;
            }

            dataManager.addOre(oreReward);

            if (a.isAlive()) {
                a.gainExperience(1);
                a.addWinCount();
            }

            if (b.isAlive()) {
                b.gainExperience(1);
                b.addWinCount();
            }

            applyMedicRecovery(a, b, log);

            log.append("Mining mission successful!\n");
            log.append("Ore +").append(oreReward).append("\n");
            log.append(a.getName()).append(" gains 1 EXP.\n");
            log.append(b.getName()).append(" gains 1 EXP.\n");
        } else {
            log.append("Mining mission failed.\n");
            log.append("No ore collected.\n");
        }

        return log.toString();
    }
}