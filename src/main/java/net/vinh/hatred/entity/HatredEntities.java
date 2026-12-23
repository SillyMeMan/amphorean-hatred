package net.vinh.hatred.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.vinh.hatred.AmphoreanHatred;
import net.vinh.hatred.api.ability.CasterProbe;
import net.vinh.hatred.api.registry.AutoInitializer;
import net.vinh.hatred.util.Utils;

@AutoInitializer
public class HatredEntities {
    public static final EntityType<CasterProbe> CASTER_PROBE;

    static {
        CASTER_PROBE = Utils.RegistryHelper.entity(AmphoreanHatred.id("probe_of_eternal_casting"), EntityType.Builder.<CasterProbe>create(CasterProbe::new, SpawnGroup.MISC).dimensions(1f, 1f).dropsNothing().makeFireImmune().spawnableFarFromPlayer());
    }
}
