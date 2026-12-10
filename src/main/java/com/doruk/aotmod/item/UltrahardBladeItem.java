package com.doruk.aotmod.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class UltrahardBladeItem extends SwordItem {
    public UltrahardBladeItem(Settings settings) {
        super(ToolMaterials.IRON, 4, -1.8F, settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        double speed = attacker.getVelocity().length();

        if (speed > 0.65 && attacker instanceof PlayerEntity player) {
            float momentumBonus = (float) (speed * 14.0);
            target.damage(attacker.getDamageSources().playerAttack(player), momentumBonus);

            attacker.getWorld().playSound(null, target.getBlockPos(),
                    SoundEvents.ENTITY_PLAYER_ATTACK_CRIT,
                    SoundCategory.PLAYERS, 1.2F, 0.8F);
        }

        return super.postHit(stack, target, attacker);
    }
}
