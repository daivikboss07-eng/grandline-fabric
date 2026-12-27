package com.grandline.client;

import com.grandline.GrandLineMod;
import com.grandline.network.ModNetworking;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class GrandLineClient implements ClientModInitializer {
    private static KeyMapping useTechKey;
    private static KeyMapping cycleTechKey;
    private static KeyMapping armamentKey;
    private static KeyMapping observationKey;
    private static KeyMapping conquerorKey;

    @Override
    public void onInitializeClient() {
        useTechKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.grandline.use_technique", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, KeyMapping.Category.GAMEPLAY
        ));
        cycleTechKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.grandline.cycle_technique", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, KeyMapping.Category.GAMEPLAY
        ));
        armamentKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.grandline.toggle_armament", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, KeyMapping.Category.GAMEPLAY
        ));
        observationKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.grandline.toggle_observation", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, KeyMapping.Category.GAMEPLAY
        ));
        conquerorKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.grandline.conqueror_haki", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, KeyMapping.Category.GAMEPLAY
        ));

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.SyncPlayerStatsPayload.ID, (payload, ctx) -> {
            ctx.client().execute(() -> ClientPlayerState.applySync(payload));
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (useTechKey.consumeClick()) {
                ClientPlayNetworking.send(new ModNetworking.UseTechniquePayload());
            }
            while (cycleTechKey.consumeClick()) {
                ClientPlayNetworking.send(new ModNetworking.CycleTechniquePayload());
            }
            while (armamentKey.consumeClick()) {
                ClientPlayNetworking.send(new ModNetworking.ToggleHakiPayload(ModNetworking.ToggleHakiPayload.ARMAMENT));
            }
            while (observationKey.consumeClick()) {
                ClientPlayNetworking.send(new ModNetworking.ToggleHakiPayload(ModNetworking.ToggleHakiPayload.OBSERVATION));
            }
            while (conquerorKey.consumeClick()) {
                ClientPlayNetworking.send(new ModNetworking.ToggleHakiPayload(ModNetworking.ToggleHakiPayload.CONQUEROR));
            }
        });

        HudElementRegistry.addLast(GrandLineMod.id("hud_overlay"), GrandLineHud::render);
    }
}
