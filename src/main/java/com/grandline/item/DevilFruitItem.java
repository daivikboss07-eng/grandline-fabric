package com.grandline.item;

import com.grandline.data.GrandLineSavedData;
import com.grandline.data.PlayerStats;
import com.grandline.network.ModNetworking;
import com.grandline.system.DevilFruit;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DevilFruitItem extends Item {
    private final DevilFruit fruit;

    public DevilFruitItem(DevilFruit fruit, Properties properties) {
        super(properties);
        this.fruit = fruit;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide() && entity instanceof ServerPlayer player && player.level().getServer() != null) {
            PlayerStats stats = GrandLineSavedData.get(player.level().getServer()).getOrCreate(player.getUUID());
            stats.setDevilFruit(fruit);
            stats.setEnergy(PlayerStats.MAX_ENERGY);
            GrandLineSavedData.get(player.level().getServer()).setDirty();
            ModNetworking.syncToClient(player, stats);

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.9f, 1.15f);
            player.sendSystemMessage(Component.literal(
                "§6You ate the " + fruit.getDisplayName() + "! §7Press §eZ§7 to use techniques and §eR§7 to cycle moves."
            ));
        }
        return result;
    }
}
