package net.vinh.hatred.mixin.accessor;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.TrackedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Invoker("drop")
    void hatred$invokeDrop(DamageSource source);

    @Invoker("onKilledBy")
    void hatred$invokeOnKilledBy(LivingEntity living);

    @Accessor("dead")
    boolean hatred$accessDead();

    @Accessor("dead")
    void hatred$setDead(boolean dead);

    @Accessor("scoreAmount")
    int hatred$accessScoreAmount();

    @Invoker("playHurtSound")
    void hatred$invokePlayHurtSound(DamageSource source);

    @Invoker("tryUseTotem")
    boolean hatred$invokeTryUseTotem(DamageSource source);

    @Accessor("HEALTH")
    static TrackedData<Float> hatred$accessHealth() {
        throw new AssertionError();
    }

    @Accessor("lastDamageTaken")
    float hatred$accessLastDamageTaken();

    @Accessor("lastDamageTaken")
    void hatred$setLastDamageTaken(float lastDamageTaken);

    @Accessor("lastDamageSource")
    void hatred$setLastDamageSource(DamageSource source);

    @Accessor("lastDamageTime")
    void hatred$setLastDamageTime(long lastDamageTime);
}
