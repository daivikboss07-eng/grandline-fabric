package com.grandline;

import com.grandline.command.ModCommands;
import com.grandline.data.GrandLineSavedData;
import com.grandline.data.PlayerStats;
import com.grandline.effect.ModEffects;
import com.grandline.item.ModItems;
import com.grandline.network.ModNetworking;
import com.grandline.system.AbilityManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GrandLineMod implements ModInitializer {
    public static final String MOD_ID = "grandline";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModEffects.register();
        ModItems.register();
        ModNetworking.registerPayloads();
        ModNetworking.registerServerReceivers();
        ModCommands.register();

        // Sync stats on join
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            PlayerStats stats = GrandLineSavedData.get(server).getOrCreate(player.getUUID());
            ModNetworking.syncToClient(player, stats);
        });

        // Tick player energy, cooldowns, Haki drain, and Devil Fruit water weakness
        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);

        // Award Bounty and Belly for defeating hostile mobs or rival players
        ServerLivingEntityEvents.AFTER_DEATH.register((LivingEntity entity, net.minecraft.world.damagesource.DamageSource source) -> {
            if (source.getEntity() instanceof ServerPlayer killer) {
                MinecraftServer server = killer.level().getServer();
                if (server == null) return;
                PlayerStats stats = GrandLineSavedData.get(server).getOrCreate(killer.getUUID());
                if (entity instanceof ServerPlayer) {
                    stats.addBounty(25_000L);
                    stats.addBelly(5_000L);
                } else if (entity instanceof Enemy) {
                    stats.addBounty(1_500L);
                    stats.addBelly(350L);
                }
                GrandLineSavedData.get(server).setDirty();
                ModNetworking.syncToClient(killer, stats);
            }
        });

        LOGGER.info("GrandLine Adventures initialized for Fabric 1.21.11");
    }

    private void onServerTick(MinecraftServer server) {
        if (server.getTickCount() % 5 != 0) return;

        GrandLineSavedData savedData = GrandLineSavedData.get(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PlayerStats stats = savedData.getOrCreate(player.getUUID());
            stats.tick(5);

            // Devil Fruit users suffer Seastone Weakness while submerged in water
            if (stats.getDevilFruit() != com.grandline.system.DevilFruit.NONE && player.isInWater()) {
                player.addEffect(new MobEffectInstance(ModEffects.SEASTONE_WEAKNESS, 30, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 2, true, false));
                stats.consumeEnergy(3);
            }

            // Active Armament Haki maintenance
            if (stats.isArmamentActive()) {
                if (stats.getEnergy() >= 2) {
                    player.addEffect(new MobEffectInstance(ModEffects.ARMAMENT_HAKI, 30, 0, true, false));
                    if (server.getTickCount() % 20 == 0) {
                        stats.consumeEnergy(2);
                    }
                } else {
                    stats.setArmamentActive(false);
                }
            }

            // Passive Observation Haki glow cue for nearby threats
            if (stats.isObservationActive() && server.getTickCount() % 20 == 0) {
                if (stats.getEnergy() >= 3) {
                    stats.consumeEnergy(2);
                    AbilityManager.pulseObservation(player);
                } else {
                    stats.setObservationActive(false);
                }
            }

            ModNetworking.syncToClient(player, stats);
        }
        savedData.setDirty();
    }
}
