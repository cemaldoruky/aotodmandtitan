package com.doruk.aotmod.item;

import com.doruk.aotmod.titan.TitanManager;
import com.doruk.aotmod.titan.TitanType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class TitanSerumItem extends Item {
    private final TitanType titanType;

    public TitanSerumItem(TitanType titanType, Settings settings) {
        super(settings);
        this.titanType = titanType;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
            TitanManager.toggleTransform(serverPlayer, titanType);
            return TypedActionResult.success(stack);
        }
        return TypedActionResult.pass(stack);
    }
}
