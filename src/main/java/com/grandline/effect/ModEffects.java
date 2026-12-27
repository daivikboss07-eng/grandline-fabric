package com.grandline.effect;

import com.grandline.GrandLineMod;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class ModEffects {
    public static Holder<MobEffect> ARMAMENT_HAKI;
    public static Holder<MobEffect> OBSERVATION_HAKI;
    public static Holder<MobEffect> SEASTONE_WEAKNESS;

    public static void register() {
        ARMAMENT_HAKI = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT,
            GrandLineMod.id("armament_haki"),
            new SimpleGrandLineEffect(MobEffectCategory.BENEFICIAL, 0x222638)
                .addAttributeModifier(
                    Attributes.ATTACK_DAMAGE,
                    GrandLineMod.id("armament_damage"),
                    4.0,
                    AttributeModifier.Operation.ADD_VALUE
                )
                .addAttributeModifier(
                    Attributes.ARMOR_TOUGHNESS,
                    GrandLineMod.id("armament_toughness"),
                    4.0,
                    AttributeModifier.Operation.ADD_VALUE
                )
        );

        OBSERVATION_HAKI = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT,
            GrandLineMod.id("observation_haki"),
            new SimpleGrandLineEffect(MobEffectCategory.BENEFICIAL, 0x45D9F5)
                .addAttributeModifier(
                    Attributes.MOVEMENT_SPEED,
                    GrandLineMod.id("observation_speed"),
                    0.12,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                )
        );

        SEASTONE_WEAKNESS = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT,
            GrandLineMod.id("seastone_weakness"),
            new SimpleGrandLineEffect(MobEffectCategory.HARMFUL, 0x3D6C7A)
                .addAttributeModifier(
                    Attributes.ATTACK_DAMAGE,
                    GrandLineMod.id("seastone_drain"),
                    -0.35,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                )
        );
    }

    private static class SimpleGrandLineEffect extends MobEffect {
        public SimpleGrandLineEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }
}
