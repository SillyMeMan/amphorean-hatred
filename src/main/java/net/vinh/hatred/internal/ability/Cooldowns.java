package net.vinh.hatred.internal.ability;

import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.vinh.hatred.api.ability.Ability;
import net.vinh.hatred.api.registry.HatredRegistries;
import net.vinh.hatred.cca.HatredEntityComponent;
import net.vinh.hatred.cca.ModComponents;

import java.util.Map;
import java.util.Objects;

public final class Cooldowns {
    public static void resetCooldown(Entity entity, Identifier ability, boolean includeCooldownGroup) {
        Map<Identifier, CooldownEntry> cooldowns =
                ModComponents.ENTITY.get(entity).getCooldowns();

        if (!includeCooldownGroup) {
            cooldowns.remove(ability);
        } else {
            Ability target = Objects.requireNonNull(
                    HatredRegistries.ABILITY.get(ability),
                    "Unknown ability: " + ability
            );

            Identifier group = target.cooldownGroup();

            if (group == null) {
                cooldowns.remove(ability);
            } else {
                for (Identifier id : HatredRegistries.ABILITY.getIds()) {
                    Ability candidate = HatredRegistries.ABILITY.get(id);

                    if (candidate != null
                            && group.equals(candidate.cooldownGroup())) {
                        cooldowns.remove(id);
                    }
                }
            }
        }

        ModComponents.ENTITY.sync(entity);
    }

    public static void resetAllCooldown(Entity entity) {
        ModComponents.ENTITY.get(entity)
                .getCooldowns()
                .clear();
        ModComponents.ENTITY.sync(entity);
    }

    public static boolean isReady(Entity entity, Identifier ability) {
        assert entity.getEntityWorld().getServer() != null;

        HatredEntityComponent component = ModComponents.ENTITY.get(entity);

        Map<Identifier, CooldownEntry> cooldowns = component.getCooldowns();

        if (component.isUsingAbility && !component.noStun) {
            return false;
        }

        CooldownEntry entry = cooldowns.get(ability);

        return entry == null || entry.readyTick <= entity.getEntityWorld().getServer().getTicks();
    }

    public static void setCooldown(Entity entity, Identifier ability, long cooldown) {
        assert entity.getEntityWorld().getServer() != null;

        Ability target = Objects.requireNonNull(
                HatredRegistries.ABILITY.get(ability),
                "Unknown ability: " + ability
        );

        Identifier group = target.cooldownGroup();

        Map<Identifier, CooldownEntry> cooldowns = ModComponents.ENTITY.get(entity).getCooldowns();

        long readyTick = entity.getEntityWorld().getServer().getTicks() + cooldown;

        if (group == null) {
            setCooldownEntry(cooldowns, ability, readyTick);
            ModComponents.ENTITY.sync(entity);
            return;
        }

        for (Identifier id : HatredRegistries.ABILITY.getIds()) {
            Ability candidate = HatredRegistries.ABILITY.get(id);

            if (candidate != null && group.equals(candidate.cooldownGroup())) {
                setCooldownEntry(cooldowns, id, readyTick);
            }
        }

        ModComponents.ENTITY.sync(entity);
    }

    private static void setCooldownEntry(
            Map<Identifier, CooldownEntry> cooldowns,
            Identifier ability,
            long readyTick
    ) {
        CooldownEntry entry = cooldowns.get(ability);

        if (entry == null) {
            cooldowns.put(ability, new CooldownEntry(readyTick));
        } else {
            entry.readyTick = readyTick;
        }
    }
}
