package net.vinh.hatred.internal;

import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.vinh.hatred.AmphoreanHatred;
import net.vinh.hatred.api.ability.Ability;

public class HatredRegistryKeys {
    public static final RegistryKey<Registry<Ability>> ABILITY = of("ability");

    private static <T> RegistryKey<Registry<T>> of(String id) {
        return RegistryKey.ofRegistry(AmphoreanHatred.id(id));
    }

    private HatredRegistryKeys() {}
}
