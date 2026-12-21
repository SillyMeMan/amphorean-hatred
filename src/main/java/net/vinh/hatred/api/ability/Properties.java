package net.vinh.hatred.api.ability;

import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.registry.RegistryKey;
import net.vinh.hatred.api.misc.AbstractBuilder;

public class Properties {
    private final int cooldown;
    private final int interruptCooldown;
    private final long duration;

    private final float startingSelfDamage;
    private final float interruptedSelfDamage;
    private final float endingSelfDamage;

    private final RegistryKey<DamageType> selfDamageType;

    private final boolean nonFatalSelfDamage;
    private final boolean uninterruptible;

    Properties(int cooldown, int interruptCooldown, long duration, float startingSelfDamage, float interruptedSelfDamage, float endingSelfDamage, RegistryKey<DamageType> selfDamageType, boolean nonFatalSelfDamage, boolean uninterruptible) {
        if(cooldown < 0 || interruptCooldown < 0 || duration < 0) throw new IllegalArgumentException("No ability constructor arguments can be negative");

        this.cooldown = cooldown;
        this.interruptCooldown = interruptCooldown;
        this.duration = duration;

        this.startingSelfDamage = startingSelfDamage;
        this.interruptedSelfDamage = interruptedSelfDamage;
        this.endingSelfDamage = endingSelfDamage;

        this.selfDamageType = selfDamageType;

        this.nonFatalSelfDamage = nonFatalSelfDamage;
        this.uninterruptible = uninterruptible;
    }

    public static Builder builder(int cooldown, int interruptCooldown, long duration) {
        return new Builder(cooldown, interruptCooldown, duration);
    }

    public int getCooldown() {
        return cooldown;
    }

    public int getInterruptCooldown() {
        return interruptCooldown;
    }

    public long getDuration() {
        return duration;
    }

    public float getStartingSelfDamage() {
        return startingSelfDamage;
    }

    public float getInterruptedSelfDamage() {
        return interruptedSelfDamage;
    }

    public float getEndingSelfDamage() {
        return endingSelfDamage;
    }

    public RegistryKey<DamageType> getSelfDamageType() {
        return selfDamageType;
    }

    public boolean nonFatalSelfDamage() {
        return nonFatalSelfDamage;
    }

    public boolean uninterruptible() {
        return uninterruptible;
    }

    public static class Builder extends AbstractBuilder<Properties> {
        private final int cooldown;
        private final int interruptCooldown;
        private final long duration;

        private float startingSelfDamage = 0f;
        private float interruptedSelfDamage = 0f;
        private float endingSelfDamage = 0f;

        private RegistryKey<DamageType> selfDamageType = DamageTypes.PLAYER_EXPLOSION;

        private boolean nonFatalSelfDamage = false;
        private boolean uninterruptible = true;

        Builder(int cooldown, int interruptCooldown, long duration) {
            if(cooldown < 0 || interruptCooldown < 0 || duration < 0) throw new IllegalArgumentException("No ability constructor arguments can be negative");

            this.cooldown = cooldown;
            this.interruptCooldown = interruptCooldown;
            this.duration = duration;
        }

        public Builder startingSelfDamage(float value) {
            this.startingSelfDamage = value;
            return this;
        }

        public Builder interruptedSelfDamage(float value) {
            this.interruptedSelfDamage = value;
            return this;
        }

        public Builder endingSelfDamage(float value) {
            this.endingSelfDamage = value;
            return this;
        }

        public Builder selfDamageType(RegistryKey<DamageType> value) {
            this.selfDamageType = value;
            return this;
        }

        public Builder uninterruptible() {
            this.uninterruptible = true;
            return this;
        }

        public Builder nonFatalSelfDamage() {
            this.nonFatalSelfDamage = true;
            return this;
        }

        @Override
        public Properties build() {
            return new Properties(cooldown, interruptCooldown, duration, startingSelfDamage, interruptedSelfDamage, endingSelfDamage, selfDamageType, nonFatalSelfDamage, uninterruptible);
        }
    }
}
