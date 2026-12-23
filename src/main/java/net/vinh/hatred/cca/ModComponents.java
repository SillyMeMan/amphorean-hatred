package net.vinh.hatred.cca;

import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;
import org.ladysnake.cca.api.v3.world.WorldComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.world.WorldComponentInitializer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.vinh.hatred.AmphoreanHatred;

public class ModComponents implements WorldComponentInitializer, EntityComponentInitializer {
    public static final ComponentKey<HatredEntityComponent> ENTITY = ComponentRegistry.getOrCreate(AmphoreanHatred.id("entity_component"), HatredEntityComponent.class);
    public static final ComponentKey<HatredLivingEntityComponent> LIVING_ENTITY = ComponentRegistry.getOrCreate(AmphoreanHatred.id("living_component"), HatredLivingEntityComponent.class);
    public static final ComponentKey<HatredWorldComponent> WORLD = ComponentRegistry.getOrCreate(AmphoreanHatred.id("world_component"), HatredWorldComponent.class);
    public static final ComponentKey<HatredPlayerComponent> PLAYER = ComponentRegistry.getOrCreate(AmphoreanHatred.id("player_component"), HatredPlayerComponent.class);

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry entityComponentFactoryRegistry) {
        entityComponentFactoryRegistry.beginRegistration(Entity.class, ENTITY).respawnStrategy(RespawnCopyStrategy.NEVER_COPY).end(HatredEntityComponent::new);
        entityComponentFactoryRegistry.beginRegistration(LivingEntity.class, LIVING_ENTITY).respawnStrategy(RespawnCopyStrategy.NEVER_COPY).end(HatredLivingEntityComponent::new);
        entityComponentFactoryRegistry.registerForPlayers(PLAYER, HatredPlayerComponent::new, RespawnCopyStrategy.NEVER_COPY);
    }

    @Override
    public void registerWorldComponentFactories(WorldComponentFactoryRegistry worldComponentFactoryRegistry) {
        worldComponentFactoryRegistry.register(WORLD, HatredWorldComponent::new);
    }
}
