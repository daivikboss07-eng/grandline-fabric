package com.grandline.client;

import com.grandline.network.ModNetworking;
import com.grandline.system.DevilFruit;
import com.grandline.system.Faction;

public class ClientPlayerState {
    public static Faction faction = Faction.PIRATE;
    public static DevilFruit devilFruit = DevilFruit.NONE;
    public static long bounty = 0L;
    public static long belly = 1000L;
    public static int energy = 100;
    public static int selectedTechnique = 0;
    public static int cooldownTicks = 0;
    public static boolean armamentActive = false;
    public static boolean observationActive = false;

    public static void applySync(ModNetworking.SyncPlayerStatsPayload p) {
        faction = Faction.byId(p.factionId());
        devilFruit = DevilFruit.byId(p.fruitId());
        bounty = p.bounty();
        belly = p.belly();
        energy = p.energy();
        selectedTechnique = p.selectedTechnique();
        cooldownTicks = p.cooldownTicks();
        armamentActive = p.armamentActive();
        observationActive = p.observationActive();
    }
}
