package net.vinh.hatred.api.ability;

import net.minecraft.entity.Entity;

public interface AbilityTimeline {
    void atTick(long tick, Runnable action, KeyframePolicy policy);

    void reverseTo(long tick);
    void skipTo(long tick);

    boolean interact(Entity entity, Object input);

    default void atTick(long tick, Runnable action) {
        atTick(tick, action, KeyframePolicy.ONCE);
    }

    enum KeyframePolicy {
        ONCE,
        REPEATABLE
    }
}
