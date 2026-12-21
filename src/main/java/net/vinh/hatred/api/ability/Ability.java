package net.vinh.hatred.api.ability;

import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.vinh.hatred.api.util.Args;
import net.vinh.hatred.api.registry.HatredRegistries;
import net.vinh.hatred.internal.ability.AbstractAbility;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

public class Ability extends AbstractAbility {
    private final Properties properties;

    private @Nullable String translationKey;

    public Ability(Properties properties) {
        this.properties = properties;
    }

    @Override
    public Args preCast(CastContext context) {
        return Args.ofImmutable();
    }

    @Override
    public void cast(AbilityTimeline timeline, CastContext context, Args args) {

    }

    @Override
    public void tick(CastContext context, Args args) {

    }

    @Override
    public boolean interact(CastContext context, Args args, Entity entity, Object input) {
        return false;
    }

    @Override
    public final int cooldown() {
        return properties.getCooldown();
    }

    @Override
    public final int interruptCooldown() {
        return properties.getInterruptCooldown();
    }

    @Override
    public final long duration() {
        return properties.getDuration();
    }

    public Properties getProperties() {
        return properties;
    }

    public Text getName() {
        return Text.translatable(this.getTranslationKey());
    }

    @Override
    public String toString() {
        return "Ability (" + this.getName() + ")";
    }

    protected String getOrCreateTranslationKey() {
        if(this.translationKey == null) {
            this.translationKey = Util.createTranslationKey("ability", HatredRegistries.ABILITY.getId(this));
        }

        return this.translationKey;
    }

    public String getTranslationKey() {
        return this.getOrCreateTranslationKey();
    }
}
