package net.vinh.hatred.api.damage;

import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.event.GameEvent;
import net.vinh.hatred.api.event.LivingEntityDamageEvents;
import net.vinh.hatred.internal.entity.ContextAwareDamageSource;
import net.vinh.hatred.mixin.accessor.LivingEntityAccessor;

/**
 * The main implementation of the damage system. Injected into {@link Entity} via Loom's Interface Injection. Mixin injections should target the methods in this class.
 */
public final class DamageApi {
    private DamageApi() {}

    public static boolean damage(Entity target, ServerWorld world, float totalDamage, DamageDistributor distributor, DamageContext ctx) {
        RegistryEntry<DamageType> finalType = ctx.type() != null ? ctx.type() : target.getDamageSources().generic().getTypeRegistryEntry();

        ContextAwareDamageSource source = new ContextAwareDamageSource(finalType, ctx);

        float distributedDamage = distributor.distribute(totalDamage);

        boolean damageApplied = ctx.trueDamage() && target instanceof LivingEntity living ? applyTrueDamage(living, world, distributedDamage, ctx, source) : target.damage(world, source, distributedDamage);

        if(damageApplied) {
            LivingEntityDamageEvents.NORMAL_DAMAGE_TAKEN.invoker().onNormalDamageTaken(target, distributedDamage);

            if(ctx.hitEffects() != null && target instanceof LivingEntity living) ctx.hitEffects().forEach(statusEffectInstance -> living.addStatusEffect(statusEffectInstance, ctx.attacker()));

            if(ctx.knockback() != null) {
                target.setVelocity(ctx.knockback());
            } else {
                target.setVelocity(Vec3d.ZERO);
            }
        }

        return damageApplied;
    }

    private static boolean applyTrueDamage(
            LivingEntity target,
            ServerWorld world,
            float damage,
            DamageContext ctx,
            ContextAwareDamageSource source
    ) {
        if (target.isDead() || damage <= 0.0F) {
            return false;
        }

        if (target.isInvulnerableTo(world, source)) {
            return false;
        }

        if (source.isIn(DamageTypeTags.IS_FIRE) && target.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
            return false;
        }

        if (target.isSleeping()) {
            target.wakeUp();
        }

        target.setDespawnCounter(0);

        LivingEntityAccessor accessor = (LivingEntityAccessor) target;

        boolean inCooldown = !ctx.bypassesCooldown()
                && target.timeUntilRegen > 10;

        float effectiveDamage = damage;

        if (inCooldown) {
            float lastDamage = accessor.hatred$accessLastDamageTaken();

            if (damage <= lastDamage) {
                return false;
            }

            effectiveDamage = damage - lastDamage;
        } else {
            target.timeUntilRegen = 20;
            target.maxHurtTime = 10;
            target.hurtTime = target.maxHurtTime;
        }

        accessor.hatred$setLastDamageTaken(damage);

        float healthDamage = effectiveDamage;

        if (!ctx.bypassesAbsorption()) {
            float absorption = target.getAbsorptionAmount();
            float absorbedDamage = Math.min(absorption, healthDamage);

            target.setAbsorptionAmount(absorption - absorbedDamage);
            healthDamage -= absorbedDamage;
        }

        float oldHealth = target.getHealth();
        float newHealth = ctx.nonFatal()
                ? Math.max(1.0F, oldHealth - healthDamage)
                : Math.max(0.0F, oldHealth - healthDamage);

        if (healthDamage > 0.0F) {
            target.getDamageTracker().onDamage(source, healthDamage);
            target.getDataTracker().set(LivingEntityAccessor.hatred$accessHealth(), newHealth);
            target.emitGameEvent(GameEvent.ENTITY_DAMAGE);

            if(!ctx.bypassesScreenTilt()) target.tiltScreen(0.0, 0.0);

            LivingEntityDamageEvents.TRUE_DAMAGE_TAKEN.invoker().onTrueDamageTaken(target, effectiveDamage);
        }

        if (newHealth <= 0.0F && oldHealth > 0.0F) {
            if(!accessor.hatred$invokeTryUseDeathProtector(source)) {
                target.onDeath(source);
            }
        } else if (!inCooldown && !ctx.bypassesHurtSound()) {
            accessor.hatred$invokePlayHurtSound(source);
        }

        accessor.hatred$setLastDamageSource(source);
        accessor.hatred$setLastDamageTime(world.getTime());

        Entity attacker = source.getAttacker();

        if (target instanceof ServerPlayerEntity player) {
            Criteria.ENTITY_HURT_PLAYER.trigger(
                    player,
                    source,
                    damage,
                    healthDamage,
                    false
            );
        }

        if (attacker instanceof ServerPlayerEntity player) {
            Criteria.PLAYER_HURT_ENTITY.trigger(
                    player,
                    target,
                    source,
                    damage,
                    healthDamage,
                    false
            );
        }

        return true;
    }
}
