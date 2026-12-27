package com.grandline.item;

import com.grandline.data.GrandLineSavedData;
import com.grandline.data.PlayerStats;
import com.grandline.network.ModNetworking;
import com.grandline.system.DevilFruit;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SeastoneElixirItem extends Item {
    public SeastoneElixirItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide() && entity instanceof ServerPlayer player && player.level().getServer() != null) {
            PlayerStats stats = GrandLineSavedData.get(player.level().getServer()).getOrCreate(player.getUUID());
            stats.setDevilFruit(DevilFruit.NONE);
            stats.setArmamentActive(false);
            stats.setObservationActive(false);
            GrandLineSavedData.get(player.level().getServer()).setDirty();
            ModNetworking.syncToClient(player, stats);
            player.sendSystemMessage(Component.literal("§bThe Sea-Prism Elixir washed away your Devil Fruit power."));
        }
        return result;
    }
}
