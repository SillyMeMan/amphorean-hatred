package net.vinh.hatred.internal.ability;

import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.vinh.hatred.api.ability.Ability;
import net.vinh.hatred.api.ability.AbilityTimeline;
import net.vinh.hatred.api.ability.CastContext;
import net.vinh.hatred.api.util.Args;
import net.vinh.hatred.internal.entity.EntityInjectionAccess;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class AbilityExecution implements AbilityTimeline {
    private final CastContext context;
    private final Ability ability;
    private final Identifier abilityId;
    private final Args args;

    private final List<Keyframe> keyframes = new ArrayList<>();

    private boolean finalized;

    private long elapsedTicks;
    private boolean cancelled;
    private boolean finished;
    private boolean cancellationCallbackRun;

    public AbilityExecution(
            CastContext context,
            Ability ability,
            Identifier abilityId,
            Args args
    ) {
        this.context = context;
        this.ability = ability;
        this.abilityId = abilityId;
        this.args = args.toImmutable();
    }

    public void initialize() {
        ability.cast(this, context, args);
        keyframes.sort(Comparator.comparingLong(Keyframe::tick));
    }

    @Override
    public void atTick(long tick, Runnable action, KeyframePolicy policy) {
        if (tick < 0) {
            throw new IllegalArgumentException("Keyframe tick cannot be negative");
        }

        if(tick > ability.duration()) {
            throw new IllegalArgumentException("Keyframe tick cannot be higher than the ability duration");
        }

        if (action == null) {
            throw new IllegalArgumentException("Keyframe action cannot be null");
        }

        keyframes.add(new Keyframe(tick, action, policy));
    }

    @Override
    public void reverseTo(long tick) {
        if(tick >= elapsedTicks || tick < 0) throw new IllegalArgumentException("Parameter \"tick\" must be non-negative and earlier than elapsedTicks");

        for (Keyframe keyframe : keyframes) {
            if (keyframe.tick() >= tick) {
                if(keyframe.policy == KeyframePolicy.REPEATABLE) {
                    keyframe.executed = false;
                }
            }
        }

        this.elapsedTicks = tick;
    }

    @Override
    public void skipTo(long tick) {
        if(tick <= elapsedTicks || tick > ability.duration()) throw new IllegalArgumentException("Parameter \"tick\" must be later than elapsedTicks and no greater than the ability duration");

        for (Keyframe keyframe : keyframes) {
            if (keyframe.tick() > elapsedTicks && keyframe.tick() < tick) {
                keyframe.executed = true;
            }
        }

        this.elapsedTicks = tick;
    }

    @Override
    public boolean interact(Entity entity, Object input) {
        if (cancelled || finished) {
            return false;
        }

        return ability.interact(context, args, entity, input);
    }

    void tick() {
        if (cancelled || finished) {
            return;
        }

        ability.tick(context, args);

        for (Keyframe keyframe : keyframes) {
            if (cancelled || finished) {
                return;
            }

            if (!keyframe.executed() && keyframe.tick() <= elapsedTicks) {
                keyframe.run();
            }
        }

        if (cancelled || finished) {
            return;
        }

        if (elapsedTicks >= ability.duration()) {
            finished = true;
            EntityInjectionAccess.dealSelfDamage(context.caster(), ability.getProperties(), ability.getProperties().getEndingSelfDamage());
            return;
        }

        elapsedTicks++;
    }

    public void cancel(boolean triggerCallback) {
        if (cancelled || finished) {
            return;
        }

        cancelled = true;

        EntityInjectionAccess.dealSelfDamage(context.caster(), ability.getProperties(), ability.getProperties().getInterruptedSelfDamage());

        if (triggerCallback && !cancellationCallbackRun) {
            cancellationCallbackRun = true;
            ability.onCancelled(context, this.args);
        }
    }

    public CastContext context() {
        return context;
    }

    public Ability ability() {
        return ability;
    }

    public Identifier abilityId() {
        return abilityId;
    }

    public Args args() {
        return args;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean markFinalized() {
        if (finalized) {
            return false;
        }

        finalized = true;
        return true;
    }

    private static final class Keyframe {
        private final long tick;
        private final Runnable action;
        private final KeyframePolicy policy;
        private boolean executed;

        private Keyframe(long tick, Runnable action, KeyframePolicy policy) {
            this.tick = tick;
            this.action = action;
            this.policy = policy;
        }

        public long tick() {
            return tick;
        }

        public boolean executed() {
            return executed;
        }

        public void run() {
            executed = true;
            action.run();
        }
    }
}

