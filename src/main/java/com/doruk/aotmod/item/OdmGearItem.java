package com.doruk.aotmod.item;

import com.doruk.aotmod.titan.TitanManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class OdmGearItem extends Item {
    private static final double MAX_HOOK_DISTANCE = 65.0;
    private static final Map<UUID, Long> LAST_LEFT_HOOK = new HashMap<>();
    private static final Map<UUID, Long> LAST_RIGHT_HOOK = new HashMap<>();

    public OdmGearItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (activateHook(world, user, stack, true)) {
            return TypedActionResult.success(stack);
        }
        return TypedActionResult.pass(stack);
    }

    public static boolean activateHook(World world, PlayerEntity user, ItemStack stack, boolean isRightHook) {
        if (user instanceof ServerPlayerEntity sp && TitanManager.isTransformed(sp)) {
            sp.sendMessage(Text.literal("§cTitan formundayken ODM Gear kullanılamaz!"), true);
            return false;
        }
        if (stack.getDamage() >= stack.getMaxDamage() - 1) {
            return false;
        }

        // Sağ ve sol kalça çıkış noktalarını ve hafif açı ofsetini hesaplar
        Vec3d look = user.getRotationVec(1.0F);
        Vec3d up = new Vec3d(0, 1, 0);
        Vec3d rightVec = look.crossProduct(up).normalize();
        if (rightVec.lengthSquared() < 0.001) {
            rightVec = new Vec3d(1, 0, 0);
        }

        double sideSign = isRightHook ? 1.0 : -1.0;
        Vec3d hipStart = user.getPos().add(0, 1.05, 0).add(rightVec.multiply(sideSign * 0.45));
        Vec3d eyeStart = user.getEyePos();
        // Kanca nişan noktasına hafif sağ/sol açı ofseti vererek gerçekçi çift kanca hissi sağlar
        Vec3d aimedDir = look.add(rightVec.multiply(sideSign * 0.06)).normalize();
        Vec3d end = eyeStart.add(aimedDir.multiply(MAX_HOOK_DISTANCE));

        BlockHitResult hit = world.raycast(new RaycastContext(
                eyeStart, end,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                user
        ));

        if (hit.getType() == HitResult.Type.BLOCK) {
            long now = System.currentTimeMillis();
            if (isRightHook) {
                LAST_RIGHT_HOOK.put(user.getUuid(), now);
            } else {
                LAST_LEFT_HOOK.put(user.getUuid(), now);
            }

            // İki kanca da 450ms içinde arka arkaya atıldıysa Çift Kanca Süper Çekiş aktif olur!
            long otherHookTime = isRightHook
                    ? LAST_LEFT_HOOK.getOrDefault(user.getUuid(), 0L)
                    : LAST_RIGHT_HOOK.getOrDefault(user.getUuid(), 0L);
            boolean dualHookCombo = (now - otherHookTime) <= 450;

            Vec3d target = hit.getPos();
            Vec3d pullVector = target.subtract(user.getPos()).normalize();

            double baseSpeed = user.isSneaking() ? 2.3 : 1.7;
            double finalSpeed = dualHookCombo ? baseSpeed * 1.35 : baseSpeed;

            // Tek kanca atıldığında o tarafa hafif kavis (swing), çift kancada tam düz roket ivmesi
            Vec3d swingOffset = dualHookCombo ? Vec3d.ZERO : rightVec.multiply(sideSign * 0.22);
            Vec3d velocity = pullVector.multiply(finalSpeed).add(swingOffset).add(0, 0.35, 0);

            user.setVelocity(velocity);
            user.velocityModified = true;
            user.fallDistance = 0.0F;

            if (!world.isClient && world instanceof ServerWorld serverWorld) {
                spawnHookTrail(serverWorld, hipStart, target, dualHookCombo);
                serverWorld.spawnParticles(ParticleTypes.CLOUD,
                        user.getX(), user.getY() + 1.0, user.getZ(),
                        dualHookCombo ? 22 : 10, 0.25, 0.25, 0.25, 0.1);

                world.playSound(null, user.getBlockPos(),
                        SoundEvents.ENTITY_FISHING_BOBBER_THROW,
                        SoundCategory.PLAYERS, 1.0F, isRightHook ? 1.45F : 1.30F);
                world.playSound(null, user.getBlockPos(),
                        SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH,
                        SoundCategory.PLAYERS, dualHookCombo ? 0.9F : 0.55F, dualHookCombo ? 2.0F : 1.75F);

                if (!user.getAbilities().creativeMode) {
                    stack.setDamage(stack.getDamage() + 1);
                }
            }
            return true;
        }
        return false;
    }

    private static void spawnHookTrail(ServerWorld world, Vec3d start, Vec3d end, boolean dualBoost) {
        double distance = start.distanceTo(end);
        Vec3d step = end.subtract(start).normalize();
        for (double d = 0.8; d < distance; d += 0.7) {
            Vec3d pos = start.add(step.multiply(d));
            world.spawnParticles(dualBoost ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CRIT,
                    pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        }
    }
}
