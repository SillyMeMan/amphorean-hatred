package net.vinh.hatred.api.item;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface IConfigurableDamageSource {
    DamageSource createSource(PlayerEntity player);

    boolean trueDamage();
    boolean nonFatal();

    float armorEffectivenessMultiplier();
    boolean bypassArmor();
    boolean bypassAbsorption();
    boolean bypassShield();
    boolean bypassResistance();
    boolean bypassEnchantments();
    boolean bypassInvulnerability();
    boolean bypassTotems();
    boolean bypassCooldown();
    boolean alwaysDamageEnderDragons();
    @Nullable List<StatusEffectInstance> hitEffects();
    @Nullable Vec3d knockback();

    default boolean addKilledNameToMsg() {
        return false;
    }

    default Text deathMessage() {
        return null;
    }
}
