package com.doruk.aotmod.network;

import com.doruk.aotmod.AotMod;
import com.doruk.aotmod.item.ModItems;
import com.doruk.aotmod.item.OdmGearItem;
import com.doruk.aotmod.titan.TitanManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class ModNetworking {
    public static final Identifier LEFT_HOOK_ID = new Identifier(AotMod.MOD_ID, "left_hook");
    public static final Identifier RIGHT_HOOK_ID = new Identifier(AotMod.MOD_ID, "right_hook");
    public static final Identifier TITAN_ABILITY_ID = new Identifier(AotMod.MOD_ID, "titan_ability");
    public static final Identifier REVERT_HUMAN_ID = new Identifier(AotMod.MOD_ID, "revert_human");

    public static void registerC2SPackets() {
        ServerPlayNetworking.registerGlobalReceiver(LEFT_HOOK_ID, (server, player, handler, buf, responseSender) -> {
            server.execute(() -> {
                ItemStack odmStack = findOdmGear(player);
                if (!odmStack.isEmpty()) {
                    OdmGearItem.activateHook(player.getWorld(), player, odmStack, false);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(RIGHT_HOOK_ID, (server, player, handler, buf, responseSender) -> {
            server.execute(() -> {
                ItemStack odmStack = findOdmGear(player);
                if (!odmStack.isEmpty()) {
                    OdmGearItem.activateHook(player.getWorld(), player, odmStack, true);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(TITAN_ABILITY_ID, (server, player, handler, buf, responseSender) -> {
            server.execute(() -> TitanManager.triggerTitanAbility(player));
        });

        ServerPlayNetworking.registerGlobalReceiver(REVERT_HUMAN_ID, (server, player, handler, buf, responseSender) -> {
            server.execute(() -> TitanManager.revertToHuman(player));
        });
    }

    private static ItemStack findOdmGear(PlayerEntity player) {
        if (player.getMainHandStack().isOf(ModItems.ODM_GEAR)) return player.getMainHandStack();
        if (player.getOffHandStack().isOf(ModItems.ODM_GEAR)) return player.getOffHandStack();
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(ModItems.ODM_GEAR)) return stack;
        }
        return ItemStack.EMPTY;
    }
}
