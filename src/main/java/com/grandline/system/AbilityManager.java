package com.grandline.system;

import com.grandline.data.GrandLineSavedData;
import com.grandline.data.PlayerStats;
import com.grandline.effect.ModEffects;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class AbilityManager {
    public static void executeSelectedTechnique(ServerPlayer player, PlayerStats stats) {
        if (stats.getTechniqueCooldownTicks() > 0) {
            player.displayClientMessage(Component.literal("§cTechnique on cooldown!"), true);
            return;
        }
        int cost = 20;
        if (!stats.consumeEnergy(cost)) {
            player.displayClientMessage(Component.literal("§cNot enough energy!"), true);
            return;
        }

        DevilFruit fruit = stats.getDevilFruit();
        int idx = stats.getSelectedTechnique();
        boolean haki = stats.isArmamentActive();
        float hakiBonus = haki ? 4.0f : 0.0f;

        switch (fruit) {
            case FLAME -> useFlame(player, idx, hakiBonus);
            case RUBBER -> useRubber(player, idx, hakiBonus);
            case QUAKE -> useQuake(player, idx, hakiBonus);
            case ICE -> useIce(player, idx, hakiBonus);
            case NONE -> useBasicCombat(player, idx, hakiBonus);
        }

        stats.setTechniqueCooldownTicks(40);
        if (player.getServer() != null) {
            GrandLineSavedData.get(player.getServer()).setDirty();
        }
    }

    public static void performBladeSlash(ServerPlayer player, float damage, double range, boolean haki) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 start = player.getEyePosition();
        float finalDmg = damage + (haki ? 4.0f : 0.0f);

        for (double d = 1.5; d <= range; d += 0.9) {
            Vec3 p = start.add(look.scale(d));
            level.sendParticles(haki ? ParticleTypes.SQUID_INK : ParticleTypes.SWEEP_ATTACK,
                p.x, p.y - 0.3, p.z, 2, 0.25, 0.2, 0.25, 0.01);
            damageNearby(level, player, p, 1.8, finalDmg, 0.5, false);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 0.85f);
    }

    public static void triggerConquerorHaki(ServerPlayer player, PlayerStats stats) {
        if (stats.getConquerorCooldownTicks() > 0) {
            player.displayClientMessage(Component.literal("§cSupreme King Haki recharging!"), true);
            return;
        }
        if (!stats.consumeEnergy(45)) {
            player.displayClientMessage(Component.literal("§cNeed 45 energy for Supreme King Haki!"), true);
            return;
        }

        ServerLevel level = player.serverLevel();
        AABB box = player.getBoundingBox().inflate(12.0);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player);
        for (LivingEntity target : targets) {
            target.hurtServer(level, player.damageSources().playerAttack(player), 6.0f);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 4));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 2));
            Vec3 push = target.position().subtract(player.position()).normalize().scale(1.4);
            target.push(push.x, 0.45, push.z);
        }
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, player.getX(), player.getY() + 1.0, player.getZ(), 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0, player.getZ(), 60, 4.5, 1.2, 4.5, 0.2);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.WARDEN_ROAR, SoundSource.PLAYERS, 1.0f, 0.7f);
        player.displayClientMessage(Component.literal("§5§lSUPREME KING HAKI!"), true);
        stats.setConquerorCooldownTicks(240);
    }

    public static void pulseObservation(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        AABB box = player.getBoundingBox().inflate(18.0);
        List<LivingEntity> enemies = level.getEntitiesOfClass(LivingEntity.class, box, e -> e instanceof Enemy);
        for (LivingEntity enemy : enemies) {
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 35, 0, true, false));
        }
        player.addEffect(new MobEffectInstance(ModEffects.OBSERVATION_HAKI, 35, 0, true, false));
    }

    private static void useFlame(ServerPlayer player, int idx, float bonus) {
        ServerLevel level = player.serverLevel();
        if (idx == 0) {
            fireBeam(level, player, ParticleTypes.FLAME, 9.0, 10.0f + bonus, 0.7, true);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0f, 0.9f);
        } else if (idx == 1) {
            aoeBurst(level, player, ParticleTypes.LAVA, 5.5, 12.0f + bonus, true);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8f, 1.1f);
        } else {
            dashForward(player, 1.9);
            aoeBurst(level, player, ParticleTypes.FLAME, 3.0, 7.0f + bonus, true);
        }
    }

    private static void useRubber(ServerPlayer player, int idx, float bonus) {
        ServerLevel level = player.serverLevel();
        if (idx == 0) {
            fireBeam(level, player, ParticleTypes.CLOUD, 10.0, 9.0f + bonus, 1.2, false);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.0f, 0.95f);
        } else if (idx == 1) {
            dashForward(player, 2.3);
            level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(), 20, 0.4, 0.3, 0.4, 0.1);
        } else {
            fireBeam(level, player, ParticleTypes.CRIT, 6.5, 13.0f + bonus, 0.5, false);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0f, 1.35f);
        }
    }

    private static void useQuake(ServerPlayer player, int idx, float bonus) {
        ServerLevel level = player.serverLevel();
        if (idx == 0) {
            fireBeam(level, player, ParticleTypes.EXPLOSION, 7.5, 12.5f + bonus, 1.5, false);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0f, 0.65f);
        } else if (idx == 1) {
            aoeBurst(level, player, ParticleTypes.CAMPFIRE_COSY_SMOKE, 8.0, 14.0f + bonus, false);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.8f, 0.6f);
        } else {
            aoeBurst(level, player, ParticleTypes.SONIC_BOOM, 5.0, 10.0f + bonus, false);
        }
    }

    private static void useIce(ServerPlayer player, int idx, float bonus) {
        ServerLevel level = player.serverLevel();
        if (idx == 0) {
            performBladeSlash(player, 9.5f + bonus, 7.0, false);
            level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1, player.getZ(), 24, 1.2, 0.6, 1.2, 0.05);
        } else if (idx == 1) {
            dashForward(player, 1.7);
            aoeBurst(level, player, ParticleTypes.SNOWFLAKE, 4.5, 7.0f + bonus, false);
        } else {
            aoeBurst(level, player, ParticleTypes.ITEM_SNOWBALL, 6.5, 10.5f + bonus, false);
            AABB box = player.getBoundingBox().inflate(6.5);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, target -> target != player)) {
                e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 3));
            }
        }
    }

    private static void useBasicCombat(ServerPlayer player, int idx, float bonus) {
        ServerLevel level = player.serverLevel();
        if (idx == 0) {
            fireBeam(level, player, ParticleTypes.CRIT, 4.0, 6.0f + bonus, 0.6, false);
        } else {
            fireBeam(level, player, ParticleTypes.CLOUD, 4.5, 8.0f + bonus, 1.1, false);
        }
    }

    private static void fireBeam(ServerLevel level, ServerPlayer player, ParticleOptions particle,
                                 double range, float damage, double knockback, boolean ignite) {
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        for (double d = 1.2; d <= range; d += 0.8) {
            Vec3 pos = start.add(look.scale(d));
            level.sendParticles(particle, pos.x, pos.y - 0.2, pos.z, 5, 0.25, 0.25, 0.25, 0.03);
            damageNearby(level, player, pos, 1.8, damage, knockback, ignite);
        }
    }

    private static void aoeBurst(ServerLevel level, ServerPlayer player, ParticleOptions particle,
                                 double radius, float damage, boolean ignite) {
        level.sendParticles(particle, player.getX(), player.getY() + 0.8, player.getZ(),
            40, radius * 0.45, 0.7, radius * 0.45, 0.08);
        damageNearby(level, player, player.position(), radius, damage, 0.9, ignite);
    }

    private static void damageNearby(ServerLevel level, ServerPlayer player, Vec3 center,
                                     double radius, float damage, double knockback, boolean ignite) {
        AABB box = new AABB(center, center).inflate(radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player)) {
            target.hurtServer(level, player.damageSources().playerAttack(player), damage);
            if (ignite) target.igniteForSeconds(4);
            Vec3 push = target.position().subtract(center).normalize().scale(knockback);
            target.push(push.x, 0.3, push.z);
        }
    }

    private static void dashForward(ServerPlayer player, double strength) {
        Vec3 look = player.getLookAngle().normalize();
        player.setDeltaMovement(look.x * strength, Math.max(0.35, look.y * 0.8), look.z * strength);
        player.hurtMarked = true;
    }
}
