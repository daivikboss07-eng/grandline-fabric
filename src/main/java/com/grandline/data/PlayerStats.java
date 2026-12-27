package com.grandline.data;

import com.grandline.system.DevilFruit;
import com.grandline.system.Faction;
import net.minecraft.nbt.CompoundTag;

public class PlayerStats {
    public static final int MAX_ENERGY = 100;

    private Faction faction = Faction.PIRATE;
    private DevilFruit devilFruit = DevilFruit.NONE;
    private long bounty = 0L;
    private long belly = 1000L;
    private int energy = MAX_ENERGY;
    private int selectedTechnique = 0;
    private int techniqueCooldownTicks = 0;
    private int conquerorCooldownTicks = 0;
    private boolean armamentActive = false;
    private boolean observationActive = false;

    public void tick(int elapsedTicks) {
        if (techniqueCooldownTicks > 0) {
            techniqueCooldownTicks = Math.max(0, techniqueCooldownTicks - elapsedTicks);
        }
        if (conquerorCooldownTicks > 0) {
            conquerorCooldownTicks = Math.max(0, conquerorCooldownTicks - elapsedTicks);
        }
        if (!armamentActive && !observationActive && energy < MAX_ENERGY) {
            energy = Math.min(MAX_ENERGY, energy + 2);
        }
    }

    public Faction getFaction() { return faction; }
    public void setFaction(Faction faction) { this.faction = faction; }

    public DevilFruit getDevilFruit() { return devilFruit; }
    public void setDevilFruit(DevilFruit devilFruit) {
        this.devilFruit = devilFruit;
        this.selectedTechnique = 0;
    }

    public long getBounty() { return bounty; }
    public void setBounty(long bounty) { this.bounty = Math.max(0L, bounty); }
    public void addBounty(long delta) { this.bounty = Math.max(0L, this.bounty + delta); }

    public long getBelly() { return belly; }
    public void setBelly(long belly) { this.belly = Math.max(0L, belly); }
    public void addBelly(long delta) { this.belly = Math.max(0L, this.belly + delta); }

    public int getEnergy() { return energy; }
    public void setEnergy(int energy) { this.energy = Math.max(0, Math.min(MAX_ENERGY, energy)); }
    public boolean consumeEnergy(int amount) {
        if (energy < amount) return false;
        energy -= amount;
        return true;
    }

    public int getSelectedTechnique() { return selectedTechnique; }
    public void setSelectedTechnique(int index) {
        int count = Math.max(1, devilFruit.getTechniques().size());
        this.selectedTechnique = Math.floorMod(index, count);
    }
    public void cycleTechnique() {
        setSelectedTechnique(this.selectedTechnique + 1);
    }

    public int getTechniqueCooldownTicks() { return techniqueCooldownTicks; }
    public void setTechniqueCooldownTicks(int ticks) { this.techniqueCooldownTicks = Math.max(0, ticks); }

    public int getConquerorCooldownTicks() { return conquerorCooldownTicks; }
    public void setConquerorCooldownTicks(int ticks) { this.conquerorCooldownTicks = Math.max(0, ticks); }

    public boolean isArmamentActive() { return armamentActive; }
    public void setArmamentActive(boolean active) { this.armamentActive = active; }

    public boolean isObservationActive() { return observationActive; }
    public void setObservationActive(boolean active) { this.observationActive = active; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("faction", faction.getId());
        tag.putString("devilFruit", devilFruit.getId());
        tag.putLong("bounty", bounty);
        tag.putLong("belly", belly);
        tag.putInt("energy", energy);
        tag.putInt("selectedTechnique", selectedTechnique);
        tag.putInt("techniqueCooldownTicks", techniqueCooldownTicks);
        tag.putInt("conquerorCooldownTicks", conquerorCooldownTicks);
        tag.putBoolean("armamentActive", armamentActive);
        tag.putBoolean("observationActive", observationActive);
        return tag;
    }

    public static PlayerStats load(CompoundTag tag) {
        PlayerStats s = new PlayerStats();
        s.faction = Faction.byId(tag.getStringOr("faction", "pirate"));
        s.devilFruit = DevilFruit.byId(tag.getStringOr("devilFruit", "none"));
        s.bounty = tag.getLongOr("bounty", 0L);
        s.belly = tag.getLongOr("belly", 1000L);
        s.energy = tag.getIntOr("energy", MAX_ENERGY);
        s.selectedTechnique = tag.getIntOr("selectedTechnique", 0);
        s.techniqueCooldownTicks = tag.getIntOr("techniqueCooldownTicks", 0);
        s.conquerorCooldownTicks = tag.getIntOr("conquerorCooldownTicks", 0);
        s.armamentActive = tag.getBooleanOr("armamentActive", false);
        s.observationActive = tag.getBooleanOr("observationActive", false);
        return s;
    }
}
