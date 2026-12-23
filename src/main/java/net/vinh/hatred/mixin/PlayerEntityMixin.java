package net.vinh.hatred.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.vinh.hatred.cca.ModComponents;
import net.vinh.hatred.api.builders.DamageContextBuilder;
import net.vinh.hatred.api.item.IConfigurableDamageSource;
import net.vinh.hatred.internal.entity.PlayerEntityInjectionAccess;
import net.vinh.hatred.util.Utils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements PlayerEntityInjectionAccess {
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void hatred$freezeAttack(Entity target, CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity)(Object) this;

        if (ModComponents.LIVING_ENTITY.get(player).movementFrozen) {
            ci.cancel();
        }
    }

    @WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;sidedDamage(Lnet/minecraft/entity/damage/DamageSource;F)Z"))
    private boolean hatred$attack(Entity instance, DamageSource source, float amount, Operation<Boolean> original) {
        PlayerEntity player = (PlayerEntity)(Object)this;

        if(!(player.getEntityWorld() instanceof ServerWorld world)) return original.call(instance, source, amount);

        if (player.getMainHandStack().getItem() instanceof IConfigurableDamageSource iChangeableDamageSource) {
            DamageSource custom = iChangeableDamageSource.createSource(player);

            DamageContextBuilder contextBuilder = Utils.Builders.contextBuilder()
                    .type(custom.getTypeRegistryEntry())
                    .attacker(custom.getAttacker())
                    .directSource(custom.getSource());

            if(iChangeableDamageSource.deathMessage() != null) {
                contextBuilder.deathMessage(iChangeableDamageSource.deathMessage());
            }

            if(iChangeableDamageSource.nonFatal()) {
                contextBuilder.nonFatal();
            }

            if(iChangeableDamageSource.trueDamage()) {
                contextBuilder.trueDamage();
            }

            if(iChangeableDamageSource.armorEffectivenessMultiplier() != 1.0f) {
                contextBuilder.armorEffectivenessMultiplier(iChangeableDamageSource.armorEffectivenessMultiplier());
            }

            if(iChangeableDamageSource.bypassArmor()) {
                contextBuilder.bypassesArmor();
            }

            if(iChangeableDamageSource.bypassAbsorption()) {
                contextBuilder.bypassesAbsorption();
            }

            if(iChangeableDamageSource.bypassShield()) {
                contextBuilder.bypassesShield();
            }

            if(iChangeableDamageSource.bypassResistance()) {
                contextBuilder.bypassesResistance();
            }

            if(iChangeableDamageSource.bypassEnchantments()) {
                contextBuilder.bypassesEnchantments();
            }

            if(iChangeableDamageSource.bypassInvulnerability()) {
                contextBuilder.bypassesInvulnerability();
            }

            if(iChangeableDamageSource.bypassTotems()) {
                contextBuilder.bypassesDeathProtection();
            }

            if(iChangeableDamageSource.bypassCooldown()) {
                contextBuilder.bypassesCooldown();
            }

            if(iChangeableDamageSource.alwaysDamageEnderDragons()) {
                contextBuilder.alwaysDamageEnderDragons();
            }

            if(iChangeableDamageSource.addKilledDisplayNameToMsg()) {
                contextBuilder.addKilledDisplayNameToMsg();
            }

            if(iChangeableDamageSource.hitEffects() != null) {
                contextBuilder.hitEffects(iChangeableDamageSource.hitEffects());
            }

            if(iChangeableDamageSource.knockback() != null) {
                contextBuilder.knockback(iChangeableDamageSource.knockback());
            }

            return instance.damage(world, amount, contextBuilder.build());
        }

        return original.call(instance, source, amount);
    }
}
