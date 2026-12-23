package net.vinh.hatred.internal.entity;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.vinh.hatred.api.damage.DamageContext;

public class ContextAwareDamageSource extends DamageSource {
    private final DamageContext context;

    public ContextAwareDamageSource(RegistryEntry<DamageType> type, DamageContext context) {
        super(type, context.directSource(), context.attacker());
        this.context = context;
    }

    public DamageContext context() {
        return context;
    }

    @Override
    public Text getDeathMessage(LivingEntity killed) {
        if(context.deathMessage() != null) {
            if(context.addKilledNameToMsg()) {
                return ((MutableText) killed.getName()).append(context.deathMessage());
            } else {
                return context.deathMessage();
            }
        }

        return super.getDeathMessage(killed);
    }

    @Override
    public boolean isIn(TagKey<DamageType> tag) {
        if(tag == DamageTypeTags.BYPASSES_INVULNERABILITY && (context.bypassesInvulnerability() || context.bypassesPureInvulnerability())) return true;
        if(tag == DamageTypeTags.BYPASSES_COOLDOWN && context.bypassesCooldown()) return true;
        if(tag == DamageTypeTags.BYPASSES_SHIELD && context.bypassesShield()) return true;

        if(context.neverDamageEnderDragons() && context.alwaysDamageEnderDragons()) {
            return super.isIn(tag);
        } else {
            if(tag == DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS && context.alwaysDamageEnderDragons()) return true;
            if(tag == DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS && context.neverDamageEnderDragons()) return false;
        }

        return super.isIn(tag);
    }
}
