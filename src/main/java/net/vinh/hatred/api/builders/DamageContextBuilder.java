package net.vinh.hatred.api.builders;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.vinh.hatred.api.damage.DamageContext;
import net.vinh.hatred.api.misc.AbstractBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DamageContextBuilder extends AbstractBuilder<DamageContext> {
    private RegistryEntry<DamageType> type;

    @Nullable private Text deathMessage = null;
    @Nullable private Entity attacker;
    @Nullable private Entity directSource;
    private float armorEffectivenessMultiplier = 1.0f;
    private boolean bypassesArmor = false;
    private boolean bypassesAbsorption = false;
    private boolean bypassesShield = false;
    private boolean bypassesResistance = false;
    private boolean bypassesEnchantments = false;
    private boolean bypassesInvulnerability = false;
    private boolean bypassesPureInvulnerability = false;
    private boolean bypassesDeathProtection = false;
    private boolean bypassesCooldown = false;
    private boolean bypassesScreenTilt = false;
    private boolean bypassesHurtSound = false;
    private boolean alwaysDamageEnderDragons = false;
    private boolean neverDamageEnderDragons = false;
    private boolean nonFatal = false;
    private boolean trueDamage = false;
    private boolean addKilledNameToMsg = false;
    @Nullable private List<StatusEffectInstance> hitEffects = null;
    @Nullable private Vec3d knockback = null;

    public DamageContextBuilder type(RegistryEntry<DamageType> type) {
        this.type = type;
        return this;
    }

    public DamageContextBuilder deathMessage(Text deathMessage) {
        this.deathMessage = deathMessage;
        return this;
    }

    public DamageContextBuilder attacker(@Nullable Entity attacker) {
        this.attacker = attacker;
        return this;
    }

    public DamageContextBuilder directSource(@Nullable Entity directSource) {
        this.directSource = directSource;
        return this;
    }

    /**
     * Returns the multiplier applied to the target's armor effectiveness.
     *
     * <p>A value of {@code 1.0} represents normal armor effectiveness.
     * Values below {@code 1.0} reduce armor effectiveness, while values
     * above {@code 1.0} increase it.
     *
     * <p>If {@link #bypassesArmor()} is enabled, this multiplier is ignored.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder armorEffectivenessMultiplier(float armorEffectivenessMultiplier) {
        this.armorEffectivenessMultiplier = armorEffectivenessMultiplier;
        return this;
    }

    /**
     * Causes this damage to completely bypass the target's armor.
     *
     * <p>This takes precedence over {@link #armorEffectivenessMultiplier(float)}.
     * When armor is bypassed, the armor effectiveness multiplier is ignored during damage calculation.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesArmor() {
        this.bypassesArmor = true;
        return this;
    }

    /**
     * Causes this damage to completely bypass the target's absorption.
     * <p>
     * When absorption is bypassed, this damage immediately goes to HP, completely ignoring absorption.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesAbsorption() {
        this.bypassesAbsorption = true;
        return this;
    }

    /**
     * Causes this damage to completely bypass the target's shield.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesShield() {
        this.bypassesShield = true;
        return this;
    }

    /**
     * Causes this damage to completely bypass the target's Resistance status effect.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesResistance() {
        this.bypassesResistance = true;
        return this;
    }

    /**
     * Causes this damage to completely bypass the target's enchantments. This mostly includes the Protection enchantment and their variants
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesEnchantments() {
        this.bypassesEnchantments = true;
        return this;
    }

    /**
     * Causes this damage to completely bypass invulnerability. This includes the invulnerability gained from Creative mode.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesInvulnerability() {
        this.bypassesInvulnerability = true;
        return this;
    }

    /**
     * Causes this damage to completely bypass pure invulnerability. This includes all normal Invulnerability and the Pure Invulnerability effect.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesPureInvulnerability() {
        this.bypassesPureInvulnerability = true;
        return this;
    }

    /**
     * Causes this damage to completely bypass the effects of Totems of Undying and any death protection items hooked into tryUseDeathProtector() through Mixins.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesDeathProtection() {
        this.bypassesDeathProtection = true;
        return this;
    }

    /**
     * Causes this damage to completely bypass the IFrames gained from taking damage.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesCooldown() {
        this.bypassesCooldown = true;
        return this;
    }

    /**
     * Causes this damage to not tilt the target's screen.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesScreenTilt() {
        this.bypassesScreenTilt = true;
        return this;
    }

    /**
     * Causes this damage to not play the hurt sound.
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder bypassesHurtSound() {
        this.bypassesHurtSound = true;
        return this;
    }

    /**
     * Causes this damage to always take effect on {@link net.minecraft.entity.boss.dragon.EnderDragonEntity}.
     * If both this and {@link #neverDamageEnderDragons()} is enabled, it will default to if the damage type has the {@link net.minecraft.registry.tag.DamageTypeTags#ALWAYS_HURTS_ENDER_DRAGONS} tag or not
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder alwaysDamageEnderDragons() {
        this.alwaysDamageEnderDragons = true;
        return this;
    }

    /**
     * Causes this damage to never take effect on {@link net.minecraft.entity.boss.dragon.EnderDragonEntity}.
     * If both this and {@link #alwaysDamageEnderDragons()} is enabled, it will default to if the damage type has the {@link net.minecraft.registry.tag.DamageTypeTags#ALWAYS_HURTS_ENDER_DRAGONS} tag or not
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder neverDamageEnderDragons() {
        this.neverDamageEnderDragons = true;
        return this;
    }

    /**
     * Causes this damage to be non-fatal. If under normal circumstances this damage is fatal and the target has no Totems of Undying or {@link #bypassesDeathProtection()} is in effect, the target will only take enough damage to have 1 health, any remaining damage is ignored
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder nonFatal() {
        this.nonFatal = true;
        return this;
    }

    /**
     * Causes this damage to bypass most of Minecraft's damage API and directly set
     * the target's health, using the same technique as the third layer of
     * {@linkplain net.minecraft.entity.LivingEntity#eradicate(ServerWorld) LivingEntity eradication}.
     * This damage will NOT count as an attack, even if an attacker is assigned.
     * Only works on targets that extends {@link LivingEntity}, will fall back to normal damage if the target is not a {@link LivingEntity}
     *
     * @return This builder instance for convenient method chaining.
     */
    public DamageContextBuilder trueDamage() {
        this.trueDamage = true;
        return this;
    }

    public DamageContextBuilder addKilledNameToMsg() {
        this.addKilledNameToMsg = true;
        return this;
    }

    public DamageContextBuilder hitEffects(List<StatusEffectInstance> effects) {
        this.hitEffects = effects;
        return this;
    }

    public DamageContextBuilder knockback(Vec3d knockback) {
        this.knockback = knockback;
        return this;
    }

    @Override
    public DamageContext build() {
        return new DamageContext(type, deathMessage, attacker, directSource, armorEffectivenessMultiplier, bypassesArmor, bypassesAbsorption, bypassesShield, bypassesResistance, bypassesEnchantments, bypassesInvulnerability, bypassesPureInvulnerability, bypassesDeathProtection, bypassesCooldown, bypassesScreenTilt, bypassesHurtSound, alwaysDamageEnderDragons, neverDamageEnderDragons, nonFatal, trueDamage, addKilledNameToMsg, hitEffects, knockback);
    }
}