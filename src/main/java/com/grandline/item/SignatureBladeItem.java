package com.grandline.item;

import com.grandline.data.GrandLineSavedData;
import com.grandline.data.PlayerStats;
import com.grandline.network.ModNetworking;
import com.grandline.system.AbilityManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class SignatureBladeItem extends Item {
    private final float slashDamage;
    private final double slashRange;
    private final int energyCost;

    public SignatureBladeItem(float slashDamage, double slashRange, int energyCost, Properties properties) {
        super(properties);
        this.slashDamage = slashDamage;
        this.slashRange = slashRange;
        this.energyCost = energyCost;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer sp && sp.level().getServer() != null) {
            PlayerStats stats = GrandLineSavedData.get(sp.level().getServer()).getOrCreate(sp.getUUID());
            if (stats.getTechniqueCooldownTicks() <= 0 && stats.consumeEnergy(energyCost)) {
                AbilityManager.performBladeSlash(sp, slashDamage, slashRange, stats.isArmamentActive());
                stats.setTechniqueCooldownTicks(35);
                GrandLineSavedData.get(sp.level().getServer()).setDirty();
                ModNetworking.syncToClient(sp, stats);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
