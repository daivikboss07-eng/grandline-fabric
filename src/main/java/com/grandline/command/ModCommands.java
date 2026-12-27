package com.grandline.command;

import com.grandline.data.GrandLineSavedData;
import com.grandline.data.PlayerStats;
import com.grandline.network.ModNetworking;
import com.grandline.system.DevilFruit;
import com.grandline.system.Faction;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ModCommands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("grandline")
                .then(Commands.literal("status").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    PlayerStats s = GrandLineSavedData.get(ctx.getSource().level().getServer()).getOrCreate(player.getUUID());
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "§6=== GrandLine Status ===\n"
                        + "§7Faction: §f" + s.getFaction().getDisplayName() + "\n"
                        + "§7Devil Fruit: §d" + s.getDevilFruit().getDisplayName() + "\n"
                        + "§7Bounty: §c" + s.getBounty() + "  §7Belly: §e" + s.getBelly() + "\n"
                        + "§7Energy: §b" + s.getEnergy() + "/" + PlayerStats.MAX_ENERGY
                    ), false);
                    return 1;
                }))
                .then(Commands.literal("faction")
                    .then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        Faction faction = Faction.byId(StringArgumentType.getString(ctx, "name"));
                        PlayerStats s = GrandLineSavedData.get(ctx.getSource().level().getServer()).getOrCreate(player.getUUID());
                        s.setFaction(faction);
                        GrandLineSavedData.get(ctx.getSource().level().getServer()).setDirty();
                        ModNetworking.syncToClient(player, s);
                        ctx.getSource().sendSuccess(() -> Component.literal("§aFaction set to " + faction.getDisplayName()), false);
                        return 1;
                    }))
                )
                .then(Commands.literal("fruit")
                    .requires(src -> src.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS)))
                    .then(Commands.argument("id", StringArgumentType.word()).executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        DevilFruit fruit = DevilFruit.byId(StringArgumentType.getString(ctx, "id"));
                        PlayerStats s = GrandLineSavedData.get(ctx.getSource().level().getServer()).getOrCreate(player.getUUID());
                        s.setDevilFruit(fruit);
                        GrandLineSavedData.get(ctx.getSource().level().getServer()).setDirty();
                        ModNetworking.syncToClient(player, s);
                        ctx.getSource().sendSuccess(() -> Component.literal("§dDevil Fruit set to " + fruit.getDisplayName()), false);
                        return 1;
                    }))
                )
                .then(Commands.literal("belly")
                    .requires(src -> src.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS)))
                    .then(Commands.literal("add")
                        .then(Commands.argument("amount", LongArgumentType.longArg(0)).executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            long amount = LongArgumentType.getLong(ctx, "amount");
                            PlayerStats s = GrandLineSavedData.get(ctx.getSource().level().getServer()).getOrCreate(player.getUUID());
                            s.addBelly(amount);
                            GrandLineSavedData.get(ctx.getSource().level().getServer()).setDirty();
                            ModNetworking.syncToClient(player, s);
                            ctx.getSource().sendSuccess(() -> Component.literal("§eAdded " + amount + " Belly"), false);
                            return 1;
                        }))
                    )
                )
                .then(Commands.literal("bounty")
                    .requires(src -> src.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS)))
                    .then(Commands.literal("add")
                        .then(Commands.argument("amount", LongArgumentType.longArg(0)).executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            long amount = LongArgumentType.getLong(ctx, "amount");
                            PlayerStats s = GrandLineSavedData.get(ctx.getSource().level().getServer()).getOrCreate(player.getUUID());
                            s.addBounty(amount);
                            GrandLineSavedData.get(ctx.getSource().level().getServer()).setDirty();
                            ModNetworking.syncToClient(player, s);
                            ctx.getSource().sendSuccess(() -> Component.literal("§cAdded " + amount + " Bounty"), false);
                            return 1;
                        }))
                    )
                )
            );
        });
    }
}
