package net.vinh.hatred.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.Entity;

public class LivingEntityDamageEvents {
    public static final Event<TrueDamageTaken> TRUE_DAMAGE_TAKEN = EventFactory.createArrayBacked(TrueDamageTaken.class, callbacks -> (entity, damage) -> {
        for(TrueDamageTaken callback : callbacks) {
            callback.onTrueDamageTaken(entity, damage);
        }
    });

    public static final Event<NormalDamageTaken> NORMAL_DAMAGE_TAKEN = EventFactory.createArrayBacked(NormalDamageTaken.class, callbacks -> (entity, damage) -> {
        for(NormalDamageTaken callback : callbacks) {
            callback.onNormalDamageTaken(entity, damage);
        }
    });

    @FunctionalInterface
    public interface TrueDamageTaken {
        void onTrueDamageTaken(Entity entity, float damage);
    }

    @FunctionalInterface
    public interface NormalDamageTaken {
        void onNormalDamageTaken(Entity entity, float damage);
    }
}
