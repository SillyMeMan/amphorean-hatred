package net.vinh.hatred.internal.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import net.minecraft.world.entity.EntityChangeListener;
import net.minecraft.world.event.GameEvent;
import net.vinh.hatred.AmphoreanHatred;
import net.vinh.hatred.api.builders.DamageContextBuilder;
import net.vinh.hatred.api.damage.DamageContext;
import net.vinh.hatred.api.damage.EradicationResult;
import net.vinh.hatred.mixin.accessor.EntityAccessor;
import net.vinh.hatred.mixin.accessor.LivingEntityAccessor;
import net.vinh.hatred.mixin.accessor.ServerEntityManagerAccessor;
import net.vinh.hatred.mixin.accessor.ServerWorldAccessor;
import net.vinh.hatred.util.Utils;

public final class EradicationLayers {
    static EradicationResult layerOne(ServerWorld world, LivingEntity target, Text deathMessage) {
        if(!(target.getEntityWorld() instanceof ServerWorld)) return EradicationResult.INVALID_SIDE;

        DamageContext context = getDamageContext(target.getEntityWorld(), deathMessage);

        for(int i = 0; i < 100 && !target.isDead(); i++) {
            target.damage(world, 999999f, context);
            target.timeUntilRegen = 0;
        }

        if(target.isDead()) {
            return EradicationResult.KILLED_WITH_NORMAL_DAMAGE;
        }

        return EradicationResult.FAILED;
    }

    static EradicationResult layerTwo(LivingEntity target, Text deathMessage) {
        if(!(target.getEntityWorld() instanceof ServerWorld)) return EradicationResult.INVALID_SIDE;

        target.setHealth(0);
        if(target.isDead()) {
            target.getDamageTracker().onDamage(new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)), 0f);

            target.onDeath(new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)));
            if(target.isDead()) {
                return EradicationResult.FORCED_DEATH;
            }
        }

        return EradicationResult.FAILED;
    }

    static EradicationResult layerThree(LivingEntity target, Text deathMessage) {
        if(!(target.getEntityWorld() instanceof ServerWorld)) return EradicationResult.INVALID_SIDE;

        target.getDataTracker().set(LivingEntityAccessor.hatred$accessHealth(), 0f);
        if(target.isDead()) {
            target.getDamageTracker().onDamage(new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)), 0f);

            if (!target.isRemoved() && !((LivingEntityAccessor) target).hatred$accessDead()) {
                Entity entity = new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)).getAttacker();
                LivingEntity livingEntity = target.getPrimeAdversary();
                if (livingEntity != null) {
                    livingEntity.updateKilledAdvancementCriterion(target, new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)));
                }

                if (target.isSleeping()) {
                    target.wakeUp();
                }

                if (!target.getEntityWorld().isClient() && target.hasCustomName()) {
                    AmphoreanHatred.LOGGER.info("Named entity {} died(?): {}", target, target.getDamageTracker().getDeathMessage().getString());
                }

                ((LivingEntityAccessor) target).hatred$setDead(true);
                target.getDamageTracker().update();
                World var5 = target.getEntityWorld();
                if (var5 instanceof ServerWorld serverWorld) {
                    if (entity == null || entity.onKilledOther(serverWorld, target, new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)))) {
                        target.emitGameEvent(GameEvent.ENTITY_DIE);
                        ((LivingEntityAccessor) target).hatred$invokeDrop(serverWorld, new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)));
                        ((LivingEntityAccessor) target).hatred$invokeOnKilledBy(livingEntity);
                    }

                    target.getEntityWorld().sendEntityStatus(target, (byte)3);
                }

                target.setPose(EntityPose.DYING);

                return EradicationResult.INVASIVELY_FORCED_DEATH;
            }
        }

        return EradicationResult.FAILED;
    }

    static EradicationResult layerFour(LivingEntity target, Text deathMessage) {
        if(!(target.getEntityWorld() instanceof ServerWorld)) return EradicationResult.INVALID_SIDE;

        target.setRemoved(Entity.RemovalReason.ERADICATED);

        if(target.isRemoved()) {
            target.getDamageTracker().onDamage(new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)), 0f);
            target.onDeath(new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)));
            return EradicationResult.REMOVED;
        }

        return EradicationResult.FAILED;
    }

    static EradicationResult finale(LivingEntity target, Text deathMessage) {
        if(!(target.getEntityWorld() instanceof ServerWorld)) return EradicationResult.INVALID_SIDE;

        EntityAccessor accessor = (EntityAccessor) target;
        @SuppressWarnings("resource") ServerEntityManagerAccessor managerAccessor = (ServerEntityManagerAccessor) ((ServerWorldAccessor) target).hatred$accessEntityManager();

        EntityChangeListener listener = accessor.hatred$accessChangeListener();

        if (listener == EntityChangeListener.NONE) {
            return EradicationResult.FAILED;
        }

        boolean registered = managerAccessor
                .hatred$accessEntityUuids()
                .contains(target.getUuid());

        if(registered) {
            if (accessor.hatred$accessRemovalReason() == null) {
                accessor.hatred$setRemovalReason(Entity.RemovalReason.ERADICATED);
            }

            target.stopRiding();
            target.getPassengerList().forEach(Entity::stopRiding);

            listener.remove(Entity.RemovalReason.ERADICATED);

            boolean removedFromManager = !managerAccessor
                    .hatred$accessEntityUuids()
                    .contains(target.getUuid());

            boolean listenerReset = accessor.hatred$accessChangeListener() == EntityChangeListener.NONE;

            if(removedFromManager && listenerReset) {
                target.getDamageTracker().onDamage(new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)), 0f);
                target.onDeath(new ContextAwareDamageSource(Utils.Conversion.getEntryFromKey(target.getEntityWorld(), DamageTypes.INDIRECT_MAGIC), getDamageContext(target.getEntityWorld(), deathMessage)));
                return EradicationResult.FINALITY;
            }
        }

        return EradicationResult.FAILED;
    }

    private static DamageContext getDamageContext(World world, Text deathMessage) {
        DamageContextBuilder builder = Utils.Builders.contextBuilder();

        builder.type(Utils.Conversion.getEntryFromKey(world, DamageTypes.INDIRECT_MAGIC));
        builder.deathMessage(deathMessage);
        builder.addKilledDisplayNameToMsg();

        builder.bypassesAbsorption();
        builder.bypassesShield();
        builder.bypassesResistance();
        builder.bypassesInvulnerability();
        builder.bypassesPureInvulnerability();
        builder.bypassesEnchantments();
        builder.bypassesCooldown();
        builder.bypassesArmor();

        builder.alwaysDamageEnderDragons();

        return builder.build();
    }
}
