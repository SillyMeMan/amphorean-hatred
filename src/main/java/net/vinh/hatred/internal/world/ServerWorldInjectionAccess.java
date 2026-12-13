package net.vinh.hatred.internal.world;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.vinh.hatred.api.ability.Ability;
import net.vinh.hatred.api.ability.CasterProbe;
import net.vinh.hatred.internal.scheduler.ScheduledTask;
import net.vinh.hatred.internal.scheduler.Schedulers;

/**
 * Injected into {@link ServerWorld} via Loom's Interface Injection.
 */
public interface ServerWorldInjectionAccess {
    default boolean castAbilityFromProbe(Ability ability, BlockPos probePos) {
        return castAbilityFromProbe(ability, probePos.toCenterPos());
    }

    default boolean castAbilityFromProbe(Ability ability, Vec3d probePos) {
        return castAbilityFromProbe(ability, probePos.x, probePos.y, probePos.z);
    }

    default boolean castAbilityFromProbe(Ability ability, double probeX, double probeY, double probeZ) {
        ServerWorld self = (ServerWorld) this;

        CasterProbe probe = new CasterProbe(ability, self);
        probe.refreshPositionAndAngles(probeX, probeY, probeZ, 0f, 0f);
        probe.setVelocity(Vec3d.ZERO);

        return self.spawnEntity(probe);
    }

    default ScheduledTask schedule(long delay, Runnable action) {
        ServerWorld self = (ServerWorld) this;
        return Schedulers.world(self).schedule(delay, action);
    }

    default ScheduledTask scheduleRepeating(long interval, Runnable action) {
        ServerWorld self = (ServerWorld) this;
        return Schedulers.world(self).scheduleRepeating(interval, action);
    }
}
