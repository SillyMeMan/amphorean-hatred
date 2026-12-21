package net.vinh.hatred.internal.ability;

import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.vinh.hatred.api.ability.AbilityTimeline;
import net.vinh.hatred.api.ability.CastContext;
import net.vinh.hatred.api.util.Args;

import java.util.function.BiPredicate;

public abstract class AbstractAbility {
    public abstract Args preCast(CastContext context);

    public abstract void cast(AbilityTimeline timeline, CastContext context, Args args);

    public abstract void tick(CastContext context, Args args);

    public abstract boolean interact(CastContext context, Args args, Entity entity, Object input);

    public BiPredicate<CastContext, Args> castCondition() {
        return (context, args) -> true;
    }

    /**
     * Can be used to specify a cooldown group.
     * <p>
     * Any ability in the same cooldown group goes on cooldown if
     * any one of the ability in the cooldown group gets put on cooldown
     * @return An identifier of the cooldown group (currently not implemented)
     */
    public Identifier cooldownGroup() {
        return null;
    }

    public void onCancelled(CastContext context, Args args) {

    }

    public void onFinished(CastContext context, Args args) {

    }

    public abstract int cooldown();
    public abstract int interruptCooldown();
    public abstract long duration();
}
