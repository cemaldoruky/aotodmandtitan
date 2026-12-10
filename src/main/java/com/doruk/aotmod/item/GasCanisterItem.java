package com.doruk.aotmod.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class GasCanisterItem extends Item {
    public GasCanisterItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack canisterStack = user.getStackInHand(hand);

        for (int i = 0; i < user.getInventory().size(); i++) {
            ItemStack stack = user.getInventory().getStack(i);
            if (stack.isOf(ModItems.ODM_GEAR) && stack.isDamaged()) {
                if (!world.isClient) {
                    stack.setDamage(Math.max(0, stack.getDamage() - 250));
                    if (!user.getAbilities().creativeMode) {
                        canisterStack.decrement(1);
                    }
                    world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.PLAYERS, 0.8F, 1.5F);
                }
                return TypedActionResult.success(canisterStack);
            }
        }
        return TypedActionResult.pass(canisterStack);
    }
}
