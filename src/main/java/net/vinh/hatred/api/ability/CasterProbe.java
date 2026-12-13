package net.vinh.hatred.api.ability;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import net.vinh.hatred.entity.HatredEntities;
import net.vinh.hatred.impl.HatredExamples;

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
    public void tick() {
        if (!this.getWorld().isClient) {
            if(ability != null) {
                this.castAbility(ability);
            }

            this.discard();
        }
    }

    @Override
    protected void initDataTracker() {

    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {

    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {

    }
}
