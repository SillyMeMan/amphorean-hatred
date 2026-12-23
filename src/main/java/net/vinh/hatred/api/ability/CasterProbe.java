package net.vinh.hatred.api.ability;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.world.World;
import net.vinh.hatred.entity.HatredEntities;

public class CasterProbe extends Entity {
    private final Ability ability;

    public CasterProbe(Ability ability, World world) {
        this(ability, HatredEntities.CASTER_PROBE, world);
    }

    public CasterProbe(Ability ability, EntityType<CasterProbe> type, World world) {
        super(type, world);
        this.ability = ability;
    }

    public CasterProbe(EntityType<CasterProbe> type, World world) {
        super(type, world);
        this.ability = null;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        
    }

    @Override
    public void tick() {
        if (!this.getEntityWorld().isClient()) {
            if(ability != null) {
                this.castAbility(ability);
            }

            this.discard();
        }
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readCustomData(ReadView view) {

    }

    @Override
    protected void writeCustomData(WriteView view) {

    }
}
