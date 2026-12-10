package com.doruk.aotmod;

import com.doruk.aotmod.network.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AotModClient implements ClientModInitializer {
    public static KeyBinding leftHookKey;
    public static KeyBinding rightHookKey;
    public static KeyBinding titanAbilityKey;
    public static KeyBinding revertHumanKey;

    @Override
    public void onInitializeClient() {
        leftHookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aotmod.left_hook",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_Q,
                "key.categories.aotmod"
        ));

        rightHookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aotmod.right_hook",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_E,
                "key.categories.aotmod"
        ));

        titanAbilityKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aotmod.titan_ability",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "key.categories.aotmod"
        ));

        revertHumanKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aotmod.revert_human",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "key.categories.aotmod"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (leftHookKey.wasPressed()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(ModNetworking.LEFT_HOOK_ID, PacketByteBufs.create());
                }
            }
            while (rightHookKey.wasPressed()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(ModNetworking.RIGHT_HOOK_ID, PacketByteBufs.create());
                }
            }
            while (titanAbilityKey.wasPressed()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(ModNetworking.TITAN_ABILITY_ID, PacketByteBufs.create());
                }
            }
            while (revertHumanKey.wasPressed()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(ModNetworking.REVERT_HUMAN_ID, PacketByteBufs.create());
                }
            }
        });
    }
}
