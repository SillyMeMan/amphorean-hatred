package net.vinh.hatred.util;

import com.google.common.net.InetAddresses;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleType;
import net.minecraft.potion.Potion;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FeatureConfig;
import net.vinh.hatred.AmphoreanHatred;
import net.vinh.hatred.api.ability.Ability;
import net.vinh.hatred.api.builders.DamageContextBuilder;
import net.vinh.hatred.api.builders.WorldCopierBuilder;
import net.vinh.hatred.api.randomizer.DualRandomizer;
import net.vinh.hatred.api.randomizer.Randomizer;
import net.vinh.hatred.api.randomizer.EntityRandomizer;
import net.vinh.hatred.api.randomizer.RunnableRandomizer;
import net.vinh.hatred.api.randomizer.StatusEffectInstanceRandomizer;
import net.vinh.hatred.api.registry.HatredRegistries;
import net.vinh.hatred.exception.ForbiddenAccessException;
import net.vinh.hatred.internal.util.ServerCrashHandler;
import net.vinh.hatred.networking.packet.CrashS2CPacket;
import net.vinh.hatred.networking.packet.GlobalSoundS2CPacket;
import net.vinh.hatred.networking.packet.ShutdownS2CPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

public final class Utils {
    private Utils() {
        throw new AssertionError("Not supposed to be instantized!");
    }

    public static class RegistryHelper {
        private RegistryHelper() {
            throw new AssertionError("Not supposed to be instantized!");
        }

        public static <T extends Ability> T ability(Identifier id, T ability) {
            return Registry.register(HatredRegistries.ABILITY, id, ability);
        }

        public static <T extends EntityAttribute> T attribute(Identifier id, T attribute) {
            return Registry.register(Registries.ATTRIBUTE, id, attribute);
        }

        public static <T extends Item> T item(Identifier id, Function<Item.Settings, T> itemFactory, Item.Settings settings) {
            RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
            T item = itemFactory.apply(settings.registryKey(key));
            return Registry.register(Registries.ITEM, id, item);
        }

        public static <T extends Block> T blockWithItem(Identifier id, Function<AbstractBlock.Settings, T> factory, AbstractBlock.Settings blockSettings, @Nullable Item.Settings itemSettings) {
            T block = block(id, factory, blockSettings);

            RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);

            Registry.register(
                    Registries.ITEM,
                    id,
                    new BlockItem(block, (itemSettings != null ? itemSettings : new Item.Settings()).registryKey(itemKey))
            );

            return block;
        }

        public static <T extends Block> T block(Identifier id, Function<AbstractBlock.Settings, T> blockFactory, AbstractBlock.Settings settings) {
            RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, id);
            T block = blockFactory.apply(settings.registryKey(key));
            return Registry.register(Registries.BLOCK, id, block);
        }

        public static <T extends BlockEntity> BlockEntityType<T> blockEntity(Identifier id, FabricBlockEntityTypeBuilder<@NotNull T> factory) {
            return Registry.register(Registries.BLOCK_ENTITY_TYPE, id, factory.build());
        }

        public static <T extends Fluid> T fluid(Identifier id, T fluid) {
            return Registry.register(Registries.FLUID, id, fluid);
        }

        public static <T extends Entity> EntityType<T> entity(Identifier id, EntityType.Builder<T> builder) {
            RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id);
            return Registry.register(Registries.ENTITY_TYPE, id, builder.build(key));
        }

        public static <T extends StatusEffect> T statusEffect(Identifier id, T effect) {
            return Registry.register(Registries.STATUS_EFFECT, id, effect);
        }

        public static <T extends Potion> T potion(Identifier id, T potion) {
            return Registry.register(Registries.POTION, id, potion);
        }

        public static <T extends ParticleType<?>> T particle(Identifier id, T particle) {
            return Registry.register(Registries.PARTICLE_TYPE, id, particle);
        }

        public static <T extends RecipeSerializer<?>> T recipeSerializer(Identifier id, T serializer) {
            return Registry.register(Registries.RECIPE_SERIALIZER, id, serializer);
        }

        public static <T extends Recipe<?>> RecipeType<T> recipeType(Identifier id) {
            return Registry.register(Registries.RECIPE_TYPE, id, new RecipeType<>() {
                public String toString() { return id.toString(); }
            });
        }

        public static <T extends FeatureConfig> Feature<T> feature(Identifier id, Feature<T> feature) {
            return Registry.register(Registries.FEATURE, id, feature);
        }

        public static <T extends ScreenHandler> ScreenHandlerType<T> screenHandler(Identifier id, ScreenHandlerType.Factory<T> factory, FeatureSet requiredFeatures) {
            return Registry.register(Registries.SCREEN_HANDLER, id, new ScreenHandlerType<>(factory, requiredFeatures));
        }

        public static SoundEvent soundEvent(Identifier id) {
            return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
        }
    }

    public static class Randomizers {
        private Randomizers() {
            throw new AssertionError("Not supposed to be instantized!");
        }

        public static EntityRandomizer entity(Entity... entities) {
            return new EntityRandomizer(entities);
        }

        public static RunnableRandomizer runnable(Runnable... runnables) {
            return new RunnableRandomizer(runnables);
        }

        public static StatusEffectInstanceRandomizer statusEffectInstance(StatusEffectInstance... instances) {
            return new StatusEffectInstanceRandomizer(instances);
        }

        public static <T> Randomizer<T> unspecified(T[] objects) {
            return new Randomizer<>(objects);
        }

        public static <T, U> DualRandomizer<T, U> unspecifiedDual(T[] first, U[] second) {
            return new DualRandomizer<>(first, second);
        }
    }

    public static class Conversion {
        private Conversion() {
            throw new AssertionError("Not supposed to be instantized!");
        }

        public static <T> RegistryEntry<T> getEntryFromKey(World world, RegistryKey<Registry<T>> sourceKey, RegistryKey<T> key) {
            return world.getRegistryManager().getOrThrow(sourceKey).getOrThrow(key);
        }

        public static RegistryEntry<DamageType> getEntryFromKey(World world, RegistryKey<DamageType> key) {
            return getEntryFromKey(world, RegistryKeys.DAMAGE_TYPE, key);
        }
    }

    public static class Server {
        private Server() {
            throw new AssertionError("Not supposed to be instantized!");
        }

        public static void ban(@NotNull ServerPlayerEntity target, Date expiry, Text reason, String source) {
            assert target.getEntityWorld().getServer() != null;
            BannedPlayerList list = target.getEntityWorld().getServer().getPlayerManager().getUserBanList();

            if(!list.contains(target.getPlayerConfigEntry())) {
                BannedPlayerEntry entry = new BannedPlayerEntry(target.getPlayerConfigEntry(), new Date(), source, expiry, reason.getString());
                list.add(entry);
                target.networkHandler.disconnect(reason);
            } else {
                AmphoreanHatred.LOGGER.warn("The target player has already been banned");
            }
        }

        public static void banIp(MinecraftServer server, String target, Date expiry, Text reason, String source) {
            BannedIpList bannedIpList = server.getPlayerManager().getIpBanList();
            if(InetAddresses.isInetAddress(target)) {
                if (bannedIpList.isBanned(target)) {
                    AmphoreanHatred.LOGGER.warn("The target IP has already been banned");
                } else {
                    List<ServerPlayerEntity> list = server.getPlayerManager().getPlayersByIp(target);
                    BannedIpEntry bannedIpEntry = new BannedIpEntry(target, new Date(), source, expiry, reason.getString());
                    bannedIpList.add(bannedIpEntry);

                    for(ServerPlayerEntity serverPlayerEntity : list) {
                        serverPlayerEntity.networkHandler.disconnect(reason);
                    }
                }
            } else {
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(target);
                if(player != null) {
                    List<ServerPlayerEntity> list = server.getPlayerManager().getPlayersByIp(player.getIp());
                    BannedIpEntry bannedIpEntry = new BannedIpEntry(player.getIp(), new Date(), source, expiry, reason.getString());
                    bannedIpList.add(bannedIpEntry);

                    for(ServerPlayerEntity serverPlayerEntity : list) {
                        serverPlayerEntity.networkHandler.disconnect(reason);
                    }
                } else {
                    AmphoreanHatred.LOGGER.warn("The provided IP address is not a real IP address: {}", target);
                }
            }
        }
    }

    public static class Sound {
        private Sound() {
            throw new AssertionError("Not supposed to be instantized!");
        }

        public static void playGlobal(ServerPlayerEntity player, SoundEvent soundEvent, float volume, float pitch, SoundCategory category) {
            ServerPlayNetworking.send(player, new GlobalSoundS2CPacket(soundEvent, volume, pitch, category, false));
        }

        public static void playGlobal(Iterable<ServerPlayerEntity> players, SoundEvent soundEvent, float volume, float pitch, SoundCategory category) {
            for(ServerPlayerEntity player : players) {
                playGlobal(player, soundEvent, volume, pitch, category);
            }
        }

        public static void stopGlobal(ServerPlayerEntity player, SoundEvent soundEvent, SoundCategory category) {
            ServerPlayNetworking.send(player, new GlobalSoundS2CPacket(soundEvent, 0, 0, category, true));
        }

        public static void stopGlobal(Iterable<ServerPlayerEntity> players, SoundEvent soundEvent, SoundCategory category) {
            for(ServerPlayerEntity player : players) {
                stopGlobal(player, soundEvent, category);
            }
        }
    }

    /**
     * ⚠ DANGER ZONE ⚠
     * <p>
     * This class has methods that can brick the target server/client/computer.
     * <p>
     * Do not invoke any methods in this class unless:
     * <p>
     * - The user has explicitly consented.
     * <p>
     * - The behavior is clearly documented.
     * <p>
     * - You have tested it in a virtual machine.
     * <p>
     * This API exists primarily for debugging, testing,
     * April Fools events, and controlled environments.
     */
    public static class ForbiddenZone {
        private final AtomicBoolean used = new AtomicBoolean(false);

        protected ForbiddenZone(String secretPhrase, boolean first, boolean second, boolean third, boolean fourth, boolean fifth) {
            if(!Objects.equals(secretPhrase, "I assert that any damage done by this method will be my responsibility and I will pay for damages done to systems.") || !first || second || third || !fourth || !fifth) throw new ForbiddenAccessException();
        }

        public static KernelLayer1 attemptClassInstantization() {
            return new KernelLayer1();
        }

        public void endSomeone(ServerPlayerEntity target, boolean hardCrash, String reason) {
            consume();
            ServerPlayNetworking.send(target, new CrashS2CPacket(hardCrash, reason));
        }

        public void endServer(MinecraftServer server, boolean hardCrash, String reason) {
            consume();

            if (hardCrash) {
                System.exit(1);
            } else {
                server.execute(() -> {
                    ServerCrashHandler.shouldCrash = true;
                    ServerCrashHandler.reason = reason;
                });
            }
        }

        /**
         * This is the most dangerous, most forbidden method this library has to offer. All uses of this method
         * must be disclosed clearly to all users of your mods.
         * @param target The chosen target player
         */
        public void shutdownComputer(ServerPlayerEntity target) {
            consume();
            ServerPlayNetworking.send(target, new ShutdownS2CPacket());
        }

        private void consume() {
            if(!used.compareAndSet(false, true)) {
                throw new IllegalStateException("This instantiation has already been used");
            }
        }
    }

    public static class Builders {
        private Builders() {
            throw new AssertionError("Not supposed to be instantized!");
        }

        public static DamageContextBuilder contextBuilder() {
            return new DamageContextBuilder();
        }
        
        public static WorldCopierBuilder worldCopierBuilder() {
            return new WorldCopierBuilder();
        }
    }

    @java.lang.Deprecated
    public static class Deprecated {
        private Deprecated() {
            throw new AssertionError("Not supposed to be instantized!");
        }
    }
}