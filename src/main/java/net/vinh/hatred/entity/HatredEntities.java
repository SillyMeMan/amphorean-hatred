package net.vinh.hatred.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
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
        CASTER_PROBE = Utils.RegistryHelper.entity(AmphoreanHatred.id("probe_of_eternal_casting"), FabricEntityTypeBuilder.<CasterProbe>create(SpawnGroup.MISC, CasterProbe::new).dimensions(EntityDimensions.fixed(1f, 1f)).fireImmune());
    }
}
