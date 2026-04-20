package com.example.myapplication;

import java.util.ArrayList;
import java.util.HashMap;

public class DataManager {
    private static DataManager instance;

    private HashMap<Integer, CrewMember> crewMap;
    private int nextId;
    private int completedMissions;

    // day system
    private int currentDay;

    // spaceship travel system
    private int travelDistance;
    private final int targetDistance;

    private int shipLevel;
    private int travelSpeed;

    // ship health system
    private int shipHealth;
    private int shipMaxHealth;

    // tech system
    private int techPoints;
    private final int targetTechPoints;

    // ore system
    private int ore;

    // current world event
    private String currentEventType;   // NONE, ALIEN_ATTACK, ALIEN_HELP, ORE_MISSION
    private String currentEventName;
    private int currentEventOreReward;
    private int currentEventTechReward;
    private int currentEventDaysLeft;

    // trader system
    private boolean traderActive;
    private int traderDaysLeft;
    private boolean shieldDeviceOwned;

    private DataManager() {
        crewMap = new HashMap<>();
        nextId = 1;
        completedMissions = 0;

        currentDay = 1;

        travelDistance = 0;
        targetDistance = 1000;

        shipLevel = 1;
        travelSpeed = 5;

        shipMaxHealth = 100;
        shipHealth = 100;

        techPoints = 0;
        targetTechPoints = 200;

        ore = 20;

        currentEventType = "NONE";
        currentEventName = "";
        currentEventOreReward = 0;
        currentEventTechReward = 0;
        currentEventDaysLeft = 0;

        traderActive = false;
        traderDaysLeft = 0;
        shieldDeviceOwned = false;
    }

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    public int getNextId() {
        return nextId++;
    }

    public void addCrewMember(CrewMember crewMember) {
        crewMap.put(crewMember.getId(), crewMember);
    }

    public void removeCrewMember(int id) {
        crewMap.remove(id);
    }

    public CrewMember getCrewMember(int id) {
        return crewMap.get(id);
    }

    public ArrayList<CrewMember> getAllCrewMembers() {
        return new ArrayList<>(crewMap.values());
    }

    public ArrayList<CrewMember> getCrewByLocation(String location) {
        ArrayList<CrewMember> list = new ArrayList<>();

        for (CrewMember member : crewMap.values()) {
            if (member.getLocation().equals(location)) {
                list.add(member);
            }
        }

        return list;
    }

    public int getCrewCountByLocation(String location) {
        int count = 0;

        for (CrewMember member : crewMap.values()) {
            if (member.getLocation().equals(location)) {
                count++;
            }
        }

        return count;
    }

    public void moveCrewMember(int id, String newLocation) {
        CrewMember member = crewMap.get(id);

        if (member != null) {
            member.setLocation(newLocation);
        }
    }

    public int getCompletedMissions() {
        return completedMissions;
    }

    public void increaseCompletedMissions() {
        completedMissions++;
    }

    // ===== day system =====
    public int getCurrentDay() {
        return currentDay;
    }

    public void passDays(int days) {
        currentDay += days;
    }

    public ArrayList<String> nextDay() {
        passDays(1);

        ArrayList<String> messages = new ArrayList<>();

        // daily healing in Quarters
        int crewHealed = healCrewInQuarters();
        int shipHealedByMedic = medicHealShipPerDay();

        if (crewHealed > 0) {
            messages.add("Quarters recovery restored " + crewHealed + " crew energy.");
        }

        if (shipHealedByMedic > 0) {
            messages.add("Medic support restored " + shipHealedByMedic + " ship HP.");
        }

        // trader countdown
        if (traderActive) {
            traderDaysLeft--;

            if (traderDaysLeft <= 0) {
                traderActive = false;
                traderDaysLeft = 0;
                messages.add("The Space Trader has left the sector.");
            }
        }

        // non-combat event countdown
        if (isAlienHelpActive() || isOreMissionActive()) {
            currentEventDaysLeft--;

            if (currentEventDaysLeft <= 0) {
                messages.add("Event expired: " + currentEventName + " is no longer available.");
                clearCurrentEvent();
            }
        }

        // spaceship travels automatically each day
        travelDistance += travelSpeed;
        if (travelDistance > targetDistance) {
            travelDistance = targetDistance;
        }

        // Scientist bonus: each Scientist gives +1 tech per day
        int scientistCount = 0;
        for (CrewMember member : crewMap.values()) {
            if ("Scientist".equals(member.getSpecialization())) {
                scientistCount++;
            }
        }

        techPoints += scientistCount;
        if (techPoints > targetTechPoints) {
            techPoints = targetTechPoints;
        }

        // training finishes automatically
        for (CrewMember member : crewMap.values()) {
            if (member.canFinishTraining(currentDay)) {
                messages.add(member.finishTraining());
            }
        }

        // random event every 5 days
        if (currentDay % 5 == 0) {
            if (isAlienAttackActive()) {
                damageShip(10);
                messages.add("WARNING: Alien threat not resolved! Ship takes 10 damage.");
            }

            String eventMessage = triggerRandomEvent();
            messages.add(eventMessage);
        }

        return messages;
    }

    // ===== healing system =====
    private int healCrewInQuarters() {
        int totalHealed = 0;

        boolean hasMedicInQuarters = false;

        for (CrewMember member : crewMap.values()) {
            if ("Quarters".equals(member.getLocation()) &&
                    "Medic".equals(member.getSpecialization())) {
                hasMedicInQuarters = true;
                break;
            }
        }

        for (CrewMember member : crewMap.values()) {
            if (!"Quarters".equals(member.getLocation())) {
                continue;
            }

            if (member.getEnergy() >= member.getMaxEnergy()) {
                continue;
            }

            int healAmount;

            // Soldier recovers more slowly
            if ("Soldier".equals(member.getSpecialization())) {
                healAmount = 2;
            } else {
                healAmount = 3;
            }

            // Medic in Quarters speeds up healing
            if (hasMedicInQuarters) {
                healAmount += 2;
            }

            int before = member.getEnergy();
            member.recoverEnergy(healAmount);
            totalHealed += (member.getEnergy() - before);
        }

        return totalHealed;
    }

    private int medicHealShipPerDay() {
        int healAmount = 0;

        for (CrewMember member : crewMap.values()) {
            if ("Quarters".equals(member.getLocation()) &&
                    "Medic".equals(member.getSpecialization())) {
                healAmount += 3;
            }
        }

        if (healAmount > 0) {
            shipHealth += healAmount;
            if (shipHealth > shipMaxHealth) {
                shipHealth = shipMaxHealth;
            }
        }

        return healAmount;
    }

    // ===== training system =====
    public int getCurrentTrainingCount() {
        int count = 0;

        for (CrewMember member : crewMap.values()) {
            if (member.isTraining()) {
                count++;
            }
        }

        return count;
    }

    public boolean canStartMoreTraining() {
        return getCurrentTrainingCount() < 2;
    }

    public boolean startShortTraining(CrewMember member) {
        if (member == null || member.isTraining() || !canStartMoreTraining()) {
            return false;
        }

        member.startTraining("Short Training", currentDay + 1, 1);
        return true;
    }

    public boolean startMediumTraining(CrewMember member) {
        if (member == null || member.isTraining() || !canStartMoreTraining()) {
            return false;
        }

        member.startTraining("Medium Training", currentDay + 2, 3);
        return true;
    }

    public boolean startLongTraining(CrewMember member) {
        if (member == null || member.isTraining() || !canStartMoreTraining()) {
            return false;
        }

        member.startTraining("Long Training", currentDay + 3, 5);
        return true;
    }

    // ===== travel system =====
    public int getTravelDistance() {
        return travelDistance;
    }

    public int getTargetDistance() {
        return targetDistance;
    }

    public int getRemainingDistance() {
        return Math.max(0, targetDistance - travelDistance);
    }

    public int getShipLevel() {
        return shipLevel;
    }

    public int getTravelSpeed() {
        return travelSpeed;
    }

    public boolean hasEscapedByDistance() {
        return travelDistance >= targetDistance;
    }

    public int getEstimatedDaysToEscape() {
        if (travelSpeed <= 0) {
            return -1;
        }

        int remaining = getRemainingDistance();
        if (remaining == 0) {
            return 0;
        }

        return (remaining + travelSpeed - 1) / travelSpeed;
    }

    // ===== ship health system =====
    public int getShipHealth() {
        return shipHealth;
    }

    public int getShipMaxHealth() {
        return shipMaxHealth;
    }

    public boolean hasLost() {
        return shipHealth <= 0;
    }

    public String getLoseReason() {
        if (shipHealth <= 0) {
            return "The spaceship was destroyed";
        }
        return "Unknown";
    }

    public void damageShip(int amount) {
        shipHealth -= amount;
        if (shipHealth < 0) {
            shipHealth = 0;
        }
    }



    // Engineer bonus: repairs are stronger
    public int repairShip() {
        int repairAmount = 0;

        for (CrewMember member : crewMap.values()) {
            if ("Engineer".equals(member.getSpecialization())) {
                if (member.getExperience() >= 3) {
                    repairAmount += 12;
                } else {
                    repairAmount += 8;
                }
            }
        }

        if (repairAmount == 0) {
            return 0;
        }

        shipHealth += repairAmount;
        if (shipHealth > shipMaxHealth) {
            shipHealth = shipMaxHealth;
        }

        return repairAmount;
    }

    // ===== tech system =====
    public int getTechPoints() {
        return techPoints;
    }

    public int getTargetTechPoints() {
        return targetTechPoints;
    }

    public int getRemainingTechPoints() {
        return Math.max(0, targetTechPoints - techPoints);
    }

    public void addTechPoints(int amount) {
        techPoints += amount;
        if (techPoints > targetTechPoints) {
            techPoints = targetTechPoints;
        }
    }

    public boolean hasWonByTech() {
        return techPoints >= targetTechPoints;
    }

    public int getEstimatedDaysToTechWin() {
        int scientistCount = 0;

        for (CrewMember member : crewMap.values()) {
            if ("Scientist".equals(member.getSpecialization())) {
                scientistCount++;
            }
        }

        if (scientistCount == 0) {
            return -1;
        }

        int remaining = getRemainingTechPoints();
        if (remaining == 0) {
            return 0;
        }

        return (remaining + scientistCount - 1) / scientistCount;
    }

    // ===== ore system =====
    public int getOre() {
        return ore;
    }

    public void addOre(int amount) {
        ore += amount;
        if (ore < 0) {
            ore = 0;
        }
    }

    public boolean useOre(int amount) {
        if (ore < amount) {
            return false;
        }

        ore -= amount;
        return true;
    }

    public int getRecruitCost(String specialization) {
        switch (specialization) {
            case "Pilot":
                return 3;
            case "Engineer":
                return 4;
            case "Medic":
                return 4;
            case "Scientist":
                return 5;
            case "Soldier":
                return 4;
            default:
                return 4;
        }
    }

    // ===== event getters =====
    public String getCurrentEventType() {
        return currentEventType;
    }

    public String getCurrentEventName() {
        return currentEventName;
    }

    public int getCurrentEventOreReward() {
        return currentEventOreReward;
    }

    public int getCurrentEventTechReward() {
        return currentEventTechReward;
    }

    public int getCurrentEventDaysLeft() {
        return currentEventDaysLeft;
    }

    public boolean isAlienAttackActive() {
        return "ALIEN_ATTACK".equals(currentEventType);
    }

    public boolean isAlienHelpActive() {
        return "ALIEN_HELP".equals(currentEventType);
    }

    public boolean isOreMissionActive() {
        return "ORE_MISSION".equals(currentEventType);
    }

    public boolean hasActiveMissionEvent() {
        return isAlienAttackActive() || isAlienHelpActive() || isOreMissionActive();
    }

    public void clearCurrentEvent() {
        currentEventType = "NONE";
        currentEventName = "";
        currentEventOreReward = 0;
        currentEventTechReward = 0;
        currentEventDaysLeft = 0;
    }

    public String resolveAlienHelpEvent() {
        if (!isAlienHelpActive()) {
            return "No alien help event available.";
        }

        addTechPoints(currentEventTechReward);
        String result = "Alien Help resolved! Tech +" + currentEventTechReward;
        clearCurrentEvent();
        return result;
    }

    public String resolveOreMissionEvent() {
        if (!isOreMissionActive()) {
            return "No ore mission available.";
        }

        addOre(currentEventOreReward);
        String result = "Ore Mission completed! Ore +" + currentEventOreReward;
        clearCurrentEvent();
        return result;
    }

    // ===== trader getters =====
    public boolean isTraderActive() {
        return traderActive;
    }

    public int getTraderDaysLeft() {
        return traderDaysLeft;
    }

    public boolean hasShieldDevice() {
        return shieldDeviceOwned;
    }

    // ===== trader purchase methods =====
    public String buyCheapCrewTicket() {
        if (!traderActive) {
            return "No trader available.";
        }

        if (!useOre(3)) {
            return "Not enough ore. Need 3 ore.";
        }

        int id = getNextId();
        int rand = (int)(Math.random() * 5);

        CrewMember newMember;
        String name = "TraderCrew" + id;

        switch (rand) {
            case 0:
                newMember = new Pilot(id, name);
                break;
            case 1:
                newMember = new Engineer(id, name);
                break;
            case 2:
                newMember = new Medic(id, name);
                break;
            case 3:
                newMember = new Scientist(id, name);
                break;
            default:
                newMember = new Soldier(id, name);
                break;
        }

        addCrewMember(newMember);
        traderActive = false;
        traderDaysLeft = 0;
        return "Trader deal complete: " + newMember.getSpecialization() + " recruited for 3 ore.";
    }

    public String buyShieldDevice() {
        if (!traderActive) {
            return "No trader available.";
        }

        if (!useOre(4)) {
            return "Not enough ore. Need 4 ore.";
        }

        shieldDeviceOwned = true;
        traderActive = false;
        traderDaysLeft = 0;
        return "Trader deal complete: Shield Device purchased for 4 ore.";
    }

    public String buyTechPack() {
        if (!traderActive) {
            return "No trader available.";
        }

        if (!useOre(5)) {
            return "Not enough ore. Need 5 ore.";
        }

        addTechPoints(3);
        traderActive = false;
        traderDaysLeft = 0;
        return "Trader deal complete: Tech Pack purchased. Tech +3.";
    }

    // ===== ship upgrade system =====
    public int getUpgradeCostForNextLevel() {
        if (shipLevel == 1) {
            return 6;
        } else if (shipLevel == 2) {
            return 10;
        } else {
            return -1;
        }
    }

    public boolean canUpgradeShip() {
        int cost = getUpgradeCostForNextLevel();
        return cost != -1 && ore >= cost;
    }

    public boolean upgradeShip() {
        int cost = getUpgradeCostForNextLevel();

        if (cost == -1 || ore < cost) {
            return false;
        }

        ore -= cost;
        shipLevel++;

        if (shipLevel == 2) {
            travelSpeed = 8;
        } else if (shipLevel == 3) {
            travelSpeed = 12;
        }

        return true;
    }

    // ===== random event system =====
    private String triggerRandomEvent() {
        int rand = (int)(Math.random() * 5);

        switch (rand) {
            case 0:
                return triggerAlienAttack();
            case 1:
                return triggerAlienHelp();
            case 2:
                return triggerNaturalDisaster();
            case 3:
                return triggerOreMission();
            case 4:
                return triggerTrader();
            default:
                return "Nothing happened.";
        }
    }

    private String triggerAlienAttack() {
        if (hasActiveMissionEvent()) {
            return "Event: Another mission event tried to appear, but one is already active.";
        }

        currentEventType = "ALIEN_ATTACK";
        currentEventName = "Alien Raiders";
        currentEventOreReward = 6;
        currentEventTechReward = 0;
        currentEventDaysLeft = 0;

        return "Event: Alien Raiders are attacking! Go to Mission Page to stop them.";
    }

    private String triggerAlienHelp() {
        if (hasActiveMissionEvent()) {
            return "Event: Another mission event tried to appear, but one is already active.";
        }

        currentEventType = "ALIEN_HELP";
        currentEventName = "Friendly Alien Envoy";
        currentEventOreReward = 0;
        currentEventTechReward = 2;
        currentEventDaysLeft = 2;

        return "Event: Friendly aliens want to help. Visit Mission Page within 2 days to receive support.";
    }

    // Engineer bonus:
    // strong engineer (EXP>=3) = fully resist
    // normal engineer = reduced damage
    private String triggerNaturalDisaster() {
        if (shieldDeviceOwned) {
            shieldDeviceOwned = false;
            return "Event: Meteor storm blocked by Shield Device. Device consumed.";
        }

        boolean hasStrongEngineer = false;
        boolean hasAnyEngineer = false;

        for (CrewMember member : crewMap.values()) {
            if ("Engineer".equals(member.getSpecialization())) {
                hasAnyEngineer = true;

                if (member.getExperience() >= 3) {
                    hasStrongEngineer = true;
                    break;
                }
            }
        }

        if (hasStrongEngineer) {
            return "Event: Meteor storm resisted by skilled Engineer. No damage.";
        } else if (hasAnyEngineer) {
            damageShip(4);
            return "Event: Meteor storm partially resisted by Engineer. Ship takes 4 damage.";
        } else {
            damageShip(8);
            return "Event: Meteor storm hit the ship! Ship takes 8 damage.";
        }
    }

    private String triggerOreMission() {
        if (hasActiveMissionEvent()) {
            return "Event: Another mission event tried to appear, but one is already active.";
        }

        currentEventType = "ORE_MISSION";
        currentEventName = "Asteroid Resource Field";
        currentEventOreReward = 5;
        currentEventTechReward = 0;
        currentEventDaysLeft = 2;

        return "Event: A rich asteroid field was found. Visit Mission Page within 2 days to collect ore.";
    }

    private String triggerTrader() {
        traderActive = true;
        traderDaysLeft = 3;
        return "Event: A Space Trader has arrived! Trader will stay for 3 days.";
    }
}