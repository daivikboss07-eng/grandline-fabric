package com.grandline.data;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GrandLineSavedData extends SavedData {
    private static final String DATA_NAME = "grandline_player_data";

    private static final Codec<GrandLineSavedData> CODEC = CompoundTag.CODEC.xmap(
        GrandLineSavedData::fromTag,
        GrandLineSavedData::toTag
    );

    public static final SavedDataType<GrandLineSavedData> TYPE = new SavedDataType<>(
        DATA_NAME,
        GrandLineSavedData::new,
        CODEC,
        null
    );

    private final Map<UUID, PlayerStats> players = new HashMap<>();

    public PlayerStats getOrCreate(UUID uuid) {
        return players.computeIfAbsent(uuid, ignored -> new PlayerStats());
    }

    private CompoundTag toTag() {
        CompoundTag root = new CompoundTag();
        for (Map.Entry<UUID, PlayerStats> entry : players.entrySet()) {
            root.put(entry.getKey().toString(), entry.getValue().save());
        }
        return root;
    }

    private static GrandLineSavedData fromTag(CompoundTag root) {
        GrandLineSavedData data = new GrandLineSavedData();
        for (String key : root.keySet()) {
            try {
                UUID uuid = UUID.fromString(key);
                CompoundTag playerTag = root.getCompoundOrEmpty(key);
                data.players.put(uuid, PlayerStats.load(playerTag));
            } catch (IllegalArgumentException ignored) {
                // Skip malformed keys
            }
        }
        return data;
    }

    public static GrandLineSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }
}
