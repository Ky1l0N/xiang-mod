package com.dfzhb.xiang;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;

/**
 * The delayed "reward" of the chat command: a lightning bolt that exists only
 * for its visual/audio effect, followed by exactly 19 points of custom magic
 * damage.
 *
 * <p>The custom damage type is tagged into all of Minecraft's damage bypass
 * tags (armor, shield, enchantments, effects, resistance, invulnerability,
 * cooldown, and wolf armor), so armor, shields, potions, enchantments, the
 * post-hit invulnerability window, creative mode, and even a totem cannot
 * prevent or reduce it.</p>
 */
public final class RetributionLightning {
    public static final float DAMAGE = 19.0F;

    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(XiangMod.MOD_ID, "retribution_lightning"));

    private RetributionLightning() {
    }

    public static void strike(ServerPlayer player) {
        Level level = player.level();
        if (level.isClientSide()) {
            return;
        }

        // The vanilla lightning entity is spawned in full view/sound form.
        // visualOnly suppresses its built-in 5-damage thunderHit and fire, so
        // the only damage the player receives is our exact 19-point hit below.
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(player.getX(), player.getY(), player.getZ());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }

        DamageSource source = level.damageSources().source(DAMAGE_TYPE);
        player.hurt(source, DAMAGE);
    }
}
