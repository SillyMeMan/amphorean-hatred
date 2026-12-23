package net.vinh.hatred.internal.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.vinh.hatred.api.ability.Ability;
import net.vinh.hatred.api.ability.AbilityResult;
import net.vinh.hatred.api.ability.CastContext;
import net.vinh.hatred.api.ability.Properties;
import net.vinh.hatred.api.builders.DamageContextBuilder;
import net.vinh.hatred.api.damage.*;
import net.vinh.hatred.api.registry.HatredRegistries;
import net.vinh.hatred.api.util.Args;
import net.vinh.hatred.cca.ModComponents;
import net.vinh.hatred.internal.ability.AbilityExecution;
import net.vinh.hatred.internal.ability.AbilityManager;
import net.vinh.hatred.internal.ability.Cooldowns;
import net.vinh.hatred.util.Utils;
import org.jetbrains.annotations.ApiStatus;

import java.util.Optional;

public interface EntityInjectionAccess {
    default boolean damage(ServerWorld world, float totalDamage, DamageDistributor distributor, DamageContext ctx) {
        Entity target = (Entity) this;
        return DamageApi.damage(target, world, totalDamage, distributor, ctx);
    }

    default boolean damage(ServerWorld world, float damage, DamageContext ctx) {
        return damage(world, damage, DamageDistributors.FULL_DAMAGE, ctx);
    }

    default void resetAllCooldowns() {
        Entity entity = (Entity) this;
        Cooldowns.resetAllCooldown(entity);
    }

    default void resetCooldown(Ability ability, boolean includeCooldownGroup) {
        Entity entity = (Entity) this;
        Cooldowns.resetCooldown(entity, HatredRegistries.ABILITY.getId(ability), includeCooldownGroup);
    }

    default void setCooldown(Ability ability, long cooldown) {
        Entity entity = (Entity) this;
        Cooldowns.setCooldown(entity, HatredRegistries.ABILITY.getId(ability), cooldown);
    }

    default void cancelAbility(Ability ability, boolean triggerOnCancelled) {
        Entity entity = (Entity) this;

        Identifier id = HatredRegistries.ABILITY.getId(ability);
        MinecraftServer server = entity.getEntityWorld().getServer();

        if (server == null || id == null) {
            return;
        }

        AbilityManager manager = AbilityManager.get(server);
        manager.cancel(entity, id, triggerOnCancelled);

        ModComponents.ENTITY.get(entity).isUsingAbility = manager.hasActiveExecution(entity);
        ModComponents.ENTITY.sync(entity);
    }

    default void cancelAll(boolean triggerOnCancelled) {
        Entity entity = (Entity) this;
        MinecraftServer server = entity.getEntityWorld().getServer();

        if (server == null) {
            return;
        }

        AbilityManager manager = AbilityManager.get(server);
        manager.cancelAll(entity, triggerOnCancelled);

        ModComponents.ENTITY.get(entity).isUsingAbility = false;
        ModComponents.ENTITY.sync(entity);
    }

    default AbilityResult castAbility(Ability ability) {
        Entity entity = (Entity) this;

        Identifier id = HatredRegistries.ABILITY.getId(ability);

        if(id == null || !Cooldowns.isReady(entity, id)) {
            return AbilityResult.FAIL;
        }

        MinecraftServer server = entity.getEntityWorld().getServer();

        if(server == null) {
            return AbilityResult.FAIL;
        }

        CastContext context = new CastContext(
                (ServerWorld) entity.getEntityWorld(),
                entity.getRotationVector(),
                entity,
                entity.getEntityPos(),
                entity.getBlockPos());

        Args args = ability.preCast(context).toImmutable();

        if(!ability.castCondition().test(context, args)) return AbilityResult.FAIL;

        AbilityManager manager = AbilityManager.get(server);

        if (manager.hasActiveExecution(entity) && !ModComponents.ENTITY.get(entity).noStun) {
            if(manager.hasExecution(entity, id)) {
                return AbilityResult.FAIL;
            }
        }

        AbilityExecution execution = new AbilityExecution(
                context,
                ability,
                id,
                args
        );

        try {
            execution.initialize();
            manager.start(execution);

            dealSelfDamage(entity, ability.getProperties(), ability.getProperties().getStartingSelfDamage());
        } catch (RuntimeException exception) {
            execution.cancel(false);
            throw exception;
        }

        ModComponents.ENTITY.get(entity).isUsingAbility = true;
        ModComponents.ENTITY.sync(entity);

        return AbilityResult.SUCCESS;
    }

    default boolean interactWithAbility(Entity caster, Ability ability, Object input) {
        Entity entity = (Entity) this;
        Optional<AbilityExecution> execution = findExecution(caster, ability);
        return execution.map(abilityExecution -> abilityExecution.interact(entity, input)).orElse(false);
    }

    default boolean reverseAbilityTo(Ability ability, long tick) {
        Entity entity = (Entity) this;

        Optional<AbilityExecution> execution = findExecution(entity, ability);
        if(execution.isEmpty()) return false;

        execution.get().reverseTo(tick);

        return true;
    }

    default boolean skipAbilityTo(Ability ability, long tick) {
        Entity entity = (Entity) this;

        Optional<AbilityExecution> execution = findExecution(entity, ability);
        if(execution.isEmpty()) return false;

        execution.get().skipTo(tick);

        return true;
    }

    private Optional<AbilityExecution> findExecution(Entity entity, Ability ability) {
        if(entity.getEntityWorld().isClient()) return Optional.empty();

        MinecraftServer server = entity.getEntityWorld().getServer();
        if(server == null) return Optional.empty();

        Identifier id = HatredRegistries.ABILITY.getId(ability);

        return AbilityManager.get(server).getExecution(entity, id);
    }

    @ApiStatus.Internal
    static void dealSelfDamage(Entity entity, Properties properties, float damage) {
        if(!(entity.getEntityWorld() instanceof ServerWorld serverWorld)) return;

        if(damage == 0f || Float.isInfinite(damage) || Float.isNaN(damage)) return;

        if(damage < 0f) {
            if(entity instanceof LivingEntity livingEntity) {
                livingEntity.heal(Math.abs(damage));
            }
        }

        DamageContextBuilder builder = Utils.Builders.contextBuilder()
                .directSource(entity)
                .trueDamage()
                .alwaysDamageEnderDragons()
                .bypassesArmor()
                .bypassesCooldown()
                .bypassesShield()
                .bypassesResistance()
                .bypassesEnchantments()
                .type(Utils.Conversion.getEntryFromKey(entity.getEntityWorld(), properties.getSelfDamageType()));

        if(properties.nonFatalSelfDamage()) builder.nonFatal();

        entity.damage(serverWorld, damage, builder.build());
    }
}
