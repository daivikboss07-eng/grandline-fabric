package com.grandline.network;

import com.grandline.GrandLineMod;
import com.grandline.data.GrandLineSavedData;
import com.grandline.data.PlayerStats;
import com.grandline.system.AbilityManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class ModNetworking {
    public record UseTechniquePayload() implements CustomPacketPayload {
        public static final Type<UseTechniquePayload> ID = new Type<>(GrandLineMod.id("use_technique"));
        public static final StreamCodec<RegistryFriendlyByteBuf, UseTechniquePayload> CODEC =
            StreamCodec.unit(new UseTechniquePayload());
        @Override public Type<? extends CustomPacketPayload> type() { return ID; }
    }

    public record CycleTechniquePayload() implements CustomPacketPayload {
        public static final Type<CycleTechniquePayload> ID = new Type<>(GrandLineMod.id("cycle_technique"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CycleTechniquePayload> CODEC =
            StreamCodec.unit(new CycleTechniquePayload());
        @Override public Type<? extends CustomPacketPayload> type() { return ID; }
    }

    public record ToggleHakiPayload(int hakiType) implements CustomPacketPayload {
        public static final int ARMAMENT = 0;
        public static final int OBSERVATION = 1;
        public static final int CONQUEROR = 2;

        public static final Type<ToggleHakiPayload> ID = new Type<>(GrandLineMod.id("toggle_haki"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ToggleHakiPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, ToggleHakiPayload::hakiType, ToggleHakiPayload::new);
        @Override public Type<? extends CustomPacketPayload> type() { return ID; }
    }

    public record SyncPlayerStatsPayload(
        String factionId,
        String fruitId,
        long bounty,
        long belly,
        int energy,
        int selectedTechnique,
        int cooldownTicks,
        boolean armamentActive,
        boolean observationActive
    ) implements CustomPacketPayload {
        public static final Type<SyncPlayerStatsPayload> ID = new Type<>(GrandLineMod.id("sync_stats"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncPlayerStatsPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUtf(p.factionId);
                buf.writeUtf(p.fruitId);
                buf.writeVarLong(p.bounty);
                buf.writeVarLong(p.belly);
                buf.writeVarInt(p.energy);
                buf.writeVarInt(p.selectedTechnique);
                buf.writeVarInt(p.cooldownTicks);
                buf.writeBoolean(p.armamentActive);
                buf.writeBoolean(p.observationActive);
            },
            buf -> new SyncPlayerStatsPayload(
                buf.readUtf(),
                buf.readUtf(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean()
            )
        );
        @Override public Type<? extends CustomPacketPayload> type() { return ID; }
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(UseTechniquePayload.ID, UseTechniquePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CycleTechniquePayload.ID, CycleTechniquePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ToggleHakiPayload.ID, ToggleHakiPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncPlayerStatsPayload.ID, SyncPlayerStatsPayload.CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(UseTechniquePayload.ID, (payload, ctx) -> {
            ServerPlayer player = ctx.player();
            if (player.level().getServer() == null) return;
            PlayerStats stats = GrandLineSavedData.get(player.level().getServer()).getOrCreate(player.getUUID());
            AbilityManager.executeSelectedTechnique(player, stats);
            syncToClient(player, stats);
        });

        ServerPlayNetworking.registerGlobalReceiver(CycleTechniquePayload.ID, (payload, ctx) -> {
            ServerPlayer player = ctx.player();
            if (player.level().getServer() == null) return;
            PlayerStats stats = GrandLineSavedData.get(player.level().getServer()).getOrCreate(player.getUUID());
            stats.cycleTechnique();
            GrandLineSavedData.get(player.level().getServer()).setDirty();
            syncToClient(player, stats);
        });

        ServerPlayNetworking.registerGlobalReceiver(ToggleHakiPayload.ID, (payload, ctx) -> {
            ServerPlayer player = ctx.player();
            if (player.level().getServer() == null) return;
            PlayerStats stats = GrandLineSavedData.get(player.level().getServer()).getOrCreate(player.getUUID());
            if (payload.hakiType() == ToggleHakiPayload.ARMAMENT) {
                stats.setArmamentActive(!stats.isArmamentActive());
            } else if (payload.hakiType() == ToggleHakiPayload.OBSERVATION) {
                stats.setObservationActive(!stats.isObservationActive());
            } else if (payload.hakiType() == ToggleHakiPayload.CONQUEROR) {
                AbilityManager.triggerConquerorHaki(player, stats);
            }
            GrandLineSavedData.get(player.level().getServer()).setDirty();
            syncToClient(player, stats);
        });
    }

    public static void syncToClient(ServerPlayer player, PlayerStats stats) {
        ServerPlayNetworking.send(player, new SyncPlayerStatsPayload(
            stats.getFaction().getId(),
            stats.getDevilFruit().getId(),
            stats.getBounty(),
            stats.getBelly(),
            stats.getEnergy(),
            stats.getSelectedTechnique(),
            stats.getTechniqueCooldownTicks(),
            stats.isArmamentActive(),
            stats.isObservationActive()
        ));
    }
}
