package com.grandline.item;

import com.grandline.data.GrandLineSavedData;
import com.grandline.data.PlayerStats;
import com.grandline.network.ModNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BellyCoinItem extends Item {
    private static final long COIN_VALUE = 1000L;

    public BellyCoinItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp && sp.level().getServer() != null) {
            PlayerStats stats = GrandLineSavedData.get(sp.level().getServer()).getOrCreate(sp.getUUID());
            int count = player.isShiftKeyDown() ? stack.getCount() : 1;
            long gain = count * COIN_VALUE;
            stats.addBelly(gain);
            if (!player.getAbilities().instabuild) {
                stack.shrink(count);
            }
            GrandLineSavedData.get(sp.level().getServer()).setDirty();
            ModNetworking.syncToClient(sp, stats);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7f, 1.3f);
            sp.displayClientMessage(Component.literal("§e+" + gain + " Belly"), true);
        }
        return InteractionResult.SUCCESS;
    }
}
