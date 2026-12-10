package com.doruk.aotmod.titan;

import com.doruk.aotmod.item.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TitanManager {
    private static final Map<UUID, TitanType> ACTIVE_TITANS = new HashMap<>();
    private static final Map<UUID, Long> ABILITY_COOLDOWNS = new HashMap<>();

    private static final UUID HEALTH_MOD_ID = UUID.fromString("8a2b1c3d-4e5f-6789-abcd-ef0123456789");
    private static final UUID DAMAGE_MOD_ID = UUID.fromString("9b3c2d4e-5f6a-789b-bcde-f01234567890");
    private static final UUID ARMOR_MOD_ID = UUID.fromString("1c4d3e5f-6a7b-89cd-cdef-012345678901");

    public static TitanType getActiveTitan(ServerPlayerEntity player) {
        return ACTIVE_TITANS.getOrDefault(player.getUuid(), TitanType.NONE);
    }

    public static boolean isTransformed(ServerPlayerEntity player) {
        return getActiveTitan(player) != TitanType.NONE;
    }

    public static void toggleTransform(ServerPlayerEntity player, TitanType type) {
        if (isTransformed(player)) {
            revertToHuman(player);
        } else {
            transformIntoTitan(player, type);
        }
    }

    public static void transformIntoTitan(ServerPlayerEntity player, TitanType type) {
        if (type == TitanType.NONE) return;
        ServerWorld world = player.getServerWorld();

        LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
        if (lightning != null) {
            lightning.refreshPositionAfterTeleport(player.getX(), player.getY(), player.getZ());
            lightning.setCosmetic(true);
            world.spawnEntity(lightning);
        }

        if (type == TitanType.COLOSSAL) {
            world.createExplosion(player, player.getX(), player.getY(), player.getZ(), 6.0F, World.ExplosionSourceType.MOB);
        }

        ACTIVE_TITANS.put(player.getUuid(), type);
        applyAttributes(player, type);
        player.setHealth(player.getMaxHealth());

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, Integer.MAX_VALUE, 1, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, Integer.MAX_VALUE, type == TitanType.JAW ? 3 : 1, false, false));
        if (type == TitanType.JAW || type == TitanType.FEMALE || type == TitanType.CART) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, Integer.MAX_VALUE, type == TitanType.JAW ? 2 : 1, false, false));
        }
        if (type == TitanType.ARMORED) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, Integer.MAX_VALUE, 2, false, false));
        }

        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, player.getX(), player.getY() + 1, player.getZ(), 3, 1.0, 1.0, 1.0, 0.1);
        player.sendMessage(Text.literal("§6[AOT] §e" + type.displayName + " §aformuna dönüştün! (Yetenek: G | İptal: V)"), true);
    }

    public static void revertToHuman(ServerPlayerEntity player) {
        if (!isTransformed(player)) return;
        ServerWorld world = player.getServerWorld();

        ACTIVE_TITANS.remove(player.getUuid());
        removeAttributes(player);
        player.clearStatusEffects();
        player.setHealth(20.0F);

        world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1, player.getZ(), 40, 0.8, 1.2, 0.8, 0.05);
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 1.0F, 1.0F);
        player.sendMessage(Text.literal("§7[AOT] İnsan formuna geri döndün."), true);
    }

    public static void triggerTitanAbility(ServerPlayerEntity player) {
        TitanType type = getActiveTitan(player);
        if (type == TitanType.NONE) {
            player.sendMessage(Text.literal("§cYetenek kullanmak için önce bir Titan'a dönüşmelisin!"), true);
            return;
        }

        long now = System.currentTimeMillis();
        long lastUsed = ABILITY_COOLDOWNS.getOrDefault(player.getUuid(), 0L);
        if (now - lastUsed < 4000) {
            long rem = (4000 - (now - lastUsed)) / 1000 + 1;
            player.sendMessage(Text.literal("§eYetenek hazırlanıyor: " + rem + " sn"), true);
            return;
        }
        ABILITY_COOLDOWNS.put(player.getUuid(), now);

        ServerWorld world = player.getServerWorld();
        Vec3d look = player.getRotationVec(1.0F);

        switch (type) {
            case ATTACK -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 2));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 160, 2));
                world.spawnParticles(ParticleTypes.ENCHANTED_HIT, player.getX(), player.getY() + 1.5, player.getZ(), 35, 1.0, 1.0, 1.0, 0.3);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_IRON_GOLEM_HURT, SoundCategory.PLAYERS, 1.2F, 0.6F);
                player.sendMessage(Text.literal("§c[Saldırı Devi] §fSertleştirme aktif!"), true);
            }
            case COLOSSAL -> {
                Box area = player.getBoundingBox().expand(10.0);
                List<LivingEntity> targets = world.getEntitiesByClass(LivingEntity.class, area, e -> e != player);
                for (LivingEntity target : targets) {
                    target.setOnFireFor(6);
                    target.damage(player.getDamageSources().inFire(), 14.0F);
                    Vec3d push = target.getPos().subtract(player.getPos()).normalize().multiply(2.2).add(0, 0.6, 0);
                    target.setVelocity(push);
                    target.velocityModified = true;
                }
                world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 2, player.getZ(), 120, 4.0, 2.5, 4.0, 0.15);
                world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_LAVA_EXTINGUISH, SoundCategory.PLAYERS, 1.5F, 0.7F);
                player.sendMessage(Text.literal("§4[Devasa Dev] §fYakıcı Buhar salındı!"), true);
            }
            case ARMORED -> {
                player.setVelocity(look.x * 2.5, 0.3, look.z * 2.5);
                player.velocityModified = true;
                Box area = player.getBoundingBox().expand(4.0);
                for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area, e -> e != player)) {
                    target.damage(player.getDamageSources().playerAttack(player), 18.0F);
                    target.setVelocity(look.x * 2.0, 0.8, look.z * 2.0);
                }
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.PLAYERS, 1.2F, 0.8F);
                player.sendMessage(Text.literal("§6[Zırhlı Dev] §fZırhlı Hücum!"), true);
            }
            case FEMALE -> {
                Box area = player.getBoundingBox().expand(14.0);
                for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area, e -> e != player)) {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 140, 4));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 140, 2));
                }
                world.spawnParticles(ParticleTypes.SONIC_BOOM, player.getX(), player.getY() + 1.5, player.getZ(), 5, 2.0, 1.0, 2.0, 0.0);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 1.0F, 1.4F);
                player.sendMessage(Text.literal("§d[Dişi Dev] §fTitan Çığlığı!"), true);
            }
            case WAR_HAMMER -> {
                BlockHitResult hit = world.raycast(new RaycastContext(player.getEyePos(), player.getEyePos().add(look.multiply(25.0)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
                BlockPos center = hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : player.getBlockPos().add((int)(look.x * 6), 0, (int)(look.z * 6));
                for (int y = 0; y < 5; y++) {
                    BlockPos spikePos = center.up(y);
                    if (world.getBlockState(spikePos).isAir()) {
                        world.setBlockState(spikePos, Blocks.AMETHYST_BLOCK.getDefaultState());
                    }
                }
                for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, new Box(center).expand(4.0), e -> e != player)) {
                    target.damage(player.getDamageSources().magic(), 16.0F);
                    target.setVelocity(0, 1.2, 0);
                }
                if (!player.getInventory().contains(new ItemStack(ModItems.WAR_HAMMER_WEAPON))) {
                    player.giveItemStack(new ItemStack(ModItems.WAR_HAMMER_WEAPON));
                }
                world.playSound(null, center, SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK, SoundCategory.PLAYERS, 1.5F, 0.5F);
                player.sendMessage(Text.literal("§b[Savaş Çekici Devi] §fKristal dikenler yükseldi!"), true);
            }
            case BEAST -> {
                for (int i = 0; i < 5; i++) {
                    Vec3d spread = look.add((world.random.nextDouble() - 0.5) * 0.25, (world.random.nextDouble() - 0.5) * 0.15, (world.random.nextDouble() - 0.5) * 0.25);
                    SmallFireballEntity rock = new SmallFireballEntity(world, player, spread.x, spread.y, spread.z);
                    rock.setPosition(player.getEyePos().add(look.multiply(1.5)));
                    world.spawnEntity(rock);
                }
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WITHER_SHOOT, SoundCategory.PLAYERS, 1.2F, 0.6F);
                player.sendMessage(Text.literal("§2[Canavar Dev] §fKaya parçaları fırlatıldı!"), true);
            }
            case JAW -> {
                player.setVelocity(look.x * 2.8, 0.7, look.z * 2.8);
                player.velocityModified = true;
                for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(4.5), e -> e != player)) {
                    target.damage(player.getDamageSources().magic(), 20.0F);
                }
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PHANTOM_BITE, SoundCategory.PLAYERS, 1.5F, 0.7F);
                player.sendMessage(Text.literal("§e[Çene Devi] §fPençe Atılımı!"), true);
            }
            case CART -> {
                SmallFireballEntity shot = new SmallFireballEntity(world, player, look.x * 2.0, look.y * 2.0, look.z * 2.0);
                shot.setPosition(player.getEyePos().add(look.multiply(1.2)));
                world.spawnEntity(shot);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.PLAYERS, 1.2F, 1.2F);
                player.sendMessage(Text.literal("§7[Taşıyıcı Dev] §fTaret ateşi!"), true);
            }
            case FOUNDING -> {
                Box area = player.getBoundingBox().expand(18.0);
                for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area, e -> e != player)) {
                    LightningEntity strike = EntityType.LIGHTNING_BOLT.create(world);
                    if (strike != null) {
                        strike.refreshPositionAfterTeleport(target.getX(), target.getY(), target.getZ());
                        world.spawnEntity(strike);
                    }
                    if (target instanceof MobEntity mob) {
                        mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 10));
                    }
                }
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.PLAYERS, 1.5F, 0.6F);
                player.sendMessage(Text.literal("§5[Kurucu Dev] §fKoordinat Gücü kullanıldı!"), true);
            }
            default -> {}
        }
    }

    private static void applyAttributes(ServerPlayerEntity player, TitanType type) {
        removeAttributes(player);
        EntityAttributeInstance maxHealth = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.addTemporaryModifier(new EntityAttributeModifier(HEALTH_MOD_ID, "Titan Health", type.maxHealth - 20.0, EntityAttributeModifier.Operation.ADDITION));
        }
        EntityAttributeInstance attackDamage = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        if (attackDamage != null) {
            attackDamage.addTemporaryModifier(new EntityAttributeModifier(DAMAGE_MOD_ID, "Titan Damage", type.attackDamage, EntityAttributeModifier.Operation.ADDITION));
        }
        EntityAttributeInstance armor = player.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
        if (armor != null) {
            armor.addTemporaryModifier(new EntityAttributeModifier(ARMOR_MOD_ID, "Titan Armor", type.armor, EntityAttributeModifier.Operation.ADDITION));
        }
    }

    private static void removeAttributes(ServerPlayerEntity player) {
        EntityAttributeInstance maxHealth = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (maxHealth != null) maxHealth.removeModifier(HEALTH_MOD_ID);
        EntityAttributeInstance attackDamage = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        if (attackDamage != null) attackDamage.removeModifier(DAMAGE_MOD_ID);
        EntityAttributeInstance armor = player.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
        if (armor != null) armor.removeModifier(ARMOR_MOD_ID);
    }
}
