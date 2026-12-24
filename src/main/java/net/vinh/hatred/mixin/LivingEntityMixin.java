package net.vinh.hatred.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.vinh.hatred.cca.ModComponents;
import net.vinh.hatred.internal.entity.ContextAwareDamageSource;
import net.vinh.hatred.internal.entity.LivingEntityInjectionAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements LivingEntityInjectionAccess {
    @Shadow public abstract int getArmor();

    @Shadow public abstract void damageArmor(DamageSource source, float amount);

    @Shadow public abstract double getAttributeValue(RegistryEntry<EntityAttribute> attribute);

    @Inject(method = "tryUseDeathProtector", at = @At("HEAD"), cancellable = true)
    private void hatred$bypassesTotems(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (source instanceof ContextAwareDamageSource ctx && ctx.context().bypassesDeathProtection()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "applyArmorToDamage", at = @At("HEAD"), cancellable = true)
    private void hatred$applyArmorRelatedOptions(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        if(source instanceof ContextAwareDamageSource ctx) {
            if(ctx.context().bypassesArmor()) {
                cir.setReturnValue(amount);
                return;
            }

            damageArmor(source, amount);

            float multiplier = ctx.context().armorEffectivenessMultiplier();

            float totalArmor = getArmor() * multiplier;
            float armorToughness = (float) getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);

            cir.setReturnValue(DamageUtil.getDamageLeft(self, amount, source, totalArmor, armorToughness));
        }
    }

    @WrapOperation(method = "modifyAppliedDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;hasStatusEffect(Lnet/minecraft/registry/entry/RegistryEntry;)Z"))
    private boolean hatred$bypassesResistance(LivingEntity instance, RegistryEntry<StatusEffect> effect, Operation<Boolean> original, DamageSource source, float amount) {
        if (effect == StatusEffects.RESISTANCE && source instanceof ContextAwareDamageSource ctx && ctx.context().bypassesResistance()) {
            return false;
        }

        return original.call(instance, effect);
    }

    @WrapOperation(method = "modifyAppliedDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/EnchantmentHelper;getProtectionAmount(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/entity/damage/DamageSource;)F"))
    private float hatred$bypassesEnchantments(ServerWorld world, LivingEntity user, DamageSource damageSource, Operation<Float> original) {
        if (damageSource instanceof ContextAwareDamageSource ctx && ctx.context().bypassesEnchantments()) {
            return 0f;
        }

        return original.call(world, user, damageSource);
    }

    @Inject(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;onDeath(Lnet/minecraft/entity/damage/DamageSource;)V"), cancellable = true)
    private void hatred$nonFatal(ServerWorld world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity)(Object)this;

        if(source instanceof ContextAwareDamageSource ctx && ctx.context().nonFatal()) {
            self.setHealth(1f);
            cir.setReturnValue(true);
        }
    }

    @ModifyExpressionValue(method = "applyDamage", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"))
    private float hatred$bypassesAbsorption(float original, ServerWorld world, DamageSource source, float amount) {
        if(source instanceof ContextAwareDamageSource ctx && ctx.context().bypassesAbsorption()) {
            return amount;
        }

        return original;
    }

    @WrapOperation(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;tiltScreen(DD)V"))
    private void hatred$bypassesScreenTilt(LivingEntity instance, double deltaX, double deltaZ, Operation<Void> original, ServerWorld world, DamageSource source, float amount) {
        if(source instanceof ContextAwareDamageSource ctx && ctx.context().bypassesScreenTilt()) {
            return;
        }

        original.call(instance, deltaX, deltaZ);
    }

    @WrapOperation(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;playHurtSound(Lnet/minecraft/entity/damage/DamageSource;)V"))
    private void hatred$bypassesHurtSound(LivingEntity instance, DamageSource damageSource, Operation<Void> original) {
        if(damageSource instanceof ContextAwareDamageSource ctx && ctx.context().bypassesHurtSound()) {
            return;
        }

        original.call(instance, damageSource);
    }

    @Inject(method = "isUsingItem", at = @At("HEAD"), cancellable = true)
    private void hatred$freezeItemUse(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (ModComponents.LIVING_ENTITY.get(self).movementFrozen) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void hatred$frozen(Vec3d movementInput, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        if(ModComponents.LIVING_ENTITY.get(self).movementFrozen) {
            self.setVelocity(Vec3d.ZERO);
            ci.cancel();
        }
    }
}
