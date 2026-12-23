package net.vinh.hatred.internal.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.vinh.hatred.AmphoreanHatred;
import net.vinh.hatred.api.damage.EradicationResult;
import net.vinh.hatred.api.builders.DamageContextBuilder;
import net.vinh.hatred.cca.ModComponents;
import net.vinh.hatred.api.damage.DamageContext;
import net.vinh.hatred.api.damage.DamageDistributors;
import net.vinh.hatred.internal.scheduler.EntityScheduler;
import net.vinh.hatred.internal.scheduler.ScheduledTask;

public interface LivingEntityInjectionAccess {
    /**
     * {@link LivingEntityInjectionAccess#eradicate(ServerWorld, Text)} with a default death message.
     *
     * @return An enum constant representing the layer at which the entity was eradicated.
     * @apiNote Due to various constraints, only layers 1–3 are used for players,
     * while layers 4–5 are reserved for non-player entities.
     *
     * @since Amphorean Hatred 2.0.1
     */
    default EradicationResult eradicate(ServerWorld world) {
        return eradicate(world, Text.literal(" was eradicated"));
    }

    /**
     * A five-layer method designed to completely snap an entity out of existence,
     * with each successive layer becoming more invasive than the last.
     *
     * @param deathMessage The death message to use when eradicating the entity.
     * @return An enum constant representing the layer at which the entity was eradicated.
     * @apiNote Due to various constraints, only layers 1–3 are used for players,
     * while layers 4–5 are reserved for non-player entities.
     *
     * @since Amphorean Hatred 2.0.1
     */
    default EradicationResult eradicate(ServerWorld world, Text deathMessage) {
        LivingEntity target = (LivingEntity) this;

        if(!(target.getEntityWorld() instanceof ServerWorld)) return EradicationResult.INVALID_SIDE;

        EradicationResult result = EradicationLayers.layerOne(world, target, deathMessage);
        if (result != EradicationResult.FAILED) return result;

        result = EradicationLayers.layerTwo(target, deathMessage);
        if (result != EradicationResult.FAILED) return result;

        result = EradicationLayers.layerThree(target, deathMessage);
        if (result != EradicationResult.FAILED) return result;

        if(!(target instanceof ServerPlayerEntity)) {
            result = EradicationLayers.layerFour(target, deathMessage);
            if (result != EradicationResult.FAILED) return result;

            result = EradicationLayers.finale(target, deathMessage);
        }

        return result;
    }

    /**
     * A more configurable version of the {@link Entity#kill(ServerWorld)} method.
     * @param builder Primarily used to specify a damage type and/or a custom death message. If the damage type is not specified, it will default to using {@link DamageTypes#GENERIC} and its death message if none is added.
     */
    default void kill(ServerWorld world, DamageContextBuilder builder) {
        LivingEntity target = (LivingEntity) this;

        builder.bypassesDeathProtection();
        builder.bypassesAbsorption();
        builder.bypassesShield();
        builder.bypassesResistance();
        builder.bypassesInvulnerability();
        builder.bypassesPureInvulnerability();
        builder.bypassesEnchantments();
        builder.bypassesCooldown();
        builder.bypassesArmor();

        builder.alwaysDamageEnderDragons();

        target.damage(world, Float.MAX_VALUE, builder.build());
    }

    default boolean damage(ServerWorld world, double percentage, DamageContext ctx) {
        LivingEntity target = (LivingEntity) this;

        if(percentage < 0 || percentage > 1) throw new IllegalArgumentException("Percentage must be smaller or equal to 1 and non-negative");

        return target.damage(world, (float) ((target.getMaxHealth() + target.getAbsorptionAmount()) * percentage), DamageDistributors.FULL_DAMAGE, ctx);
    }

    default void movementFreeze() {
        LivingEntity self = (LivingEntity) this;

        ModComponents.LIVING_ENTITY.get(self).movementFrozen = true;
        ModComponents.LIVING_ENTITY.sync(self);
    }

    default void movementUnfreeze() {
        LivingEntity self = (LivingEntity) this;

        ModComponents.LIVING_ENTITY.get(self).movementFrozen = false;
        ModComponents.LIVING_ENTITY.sync(self);
    }

    default void lockRotation() {
        LivingEntity self = (LivingEntity) this;

        ModComponents.LIVING_ENTITY.get(self).rotationLocked = true;
        ModComponents.LIVING_ENTITY.sync(self);
    }

    default void unlockRotation() {
        LivingEntity self = (LivingEntity) this;

        ModComponents.LIVING_ENTITY.get(self).rotationLocked = false;
        ModComponents.LIVING_ENTITY.sync(self);
    }

    default void setInvulnerability(boolean isInvulnerable) {
        LivingEntity self = (LivingEntity) this;

        if(isInvulnerable) {
            if(ModComponents.LIVING_ENTITY.get(self).isPureInvulnerable) {
                AmphoreanHatred.LOGGER.warn("{} already has Pure Invulnerability. Remove Pure Invulnerability before applying", self.getName());
                return;
            }

            ModComponents.LIVING_ENTITY.get(self).isInvulnerable = true;
            ModComponents.LIVING_ENTITY.sync(self);
        } else {
            ModComponents.LIVING_ENTITY.get(self).isInvulnerable = false;
            ModComponents.LIVING_ENTITY.sync(self);
        }
    }

    default void setPureInvulnerability(boolean isPureInvulnerable) {
        LivingEntity self = (LivingEntity) this;

        if(isPureInvulnerable) {
            ModComponents.LIVING_ENTITY.get(self).isInvulnerable = false;
            ModComponents.LIVING_ENTITY.get(self).isPureInvulnerable = true;
            ModComponents.LIVING_ENTITY.sync(self);
        } else {
            ModComponents.LIVING_ENTITY.get(self).isPureInvulnerable = false;
            ModComponents.LIVING_ENTITY.sync(self);
        }
    }

    default void completeFreeze() {
        LivingEntity self = (LivingEntity) this;

        self.movementFreeze();
        self.lockRotation();

        if(self instanceof PlayerEntity player) player.inventoryFreeze();
    }

    default void completeUnfreeze() {
        LivingEntity self = (LivingEntity) this;

        self.movementUnfreeze();
        self.unlockRotation();

        if(self instanceof PlayerEntity player) player.inventoryUnfreeze();
    }

    default ScheduledTask schedule(long delay, Runnable action) {
        LivingEntity self = (LivingEntity) this;
        return EntityScheduler.schedule(self, delay, action);
    }

    default ScheduledTask scheduleRepeating(long interval, Runnable action) {
        LivingEntity self = (LivingEntity) this;
        return EntityScheduler.scheduleRepeating(self, interval, action);
    }
}
