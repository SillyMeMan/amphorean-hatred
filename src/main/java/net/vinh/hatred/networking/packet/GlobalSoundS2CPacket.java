package net.vinh.hatred.networking.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.vinh.hatred.AmphoreanHatred;

public record GlobalSoundS2CPacket(SoundEvent event, float volume, float pitch, SoundCategory soundCategory, boolean stop) implements CustomPayload {
    public static final Identifier IDENTIFIER = AmphoreanHatred.id("global_sound_packet");
    public static final Id<GlobalSoundS2CPacket> ID = new Id<>(IDENTIFIER);
    public static final PacketCodec<RegistryByteBuf, GlobalSoundS2CPacket> CODEC = PacketCodec.tuple(
            SoundEvent.PACKET_CODEC, GlobalSoundS2CPacket::event,
            PacketCodecs.FLOAT, GlobalSoundS2CPacket::volume,
            PacketCodecs.FLOAT, GlobalSoundS2CPacket::pitch,
            PacketCodecs.indexed(
                    index -> SoundCategory.values()[index],
                    SoundCategory::ordinal
            ), GlobalSoundS2CPacket::soundCategory,
            PacketCodecs.BOOLEAN, GlobalSoundS2CPacket::stop,
            GlobalSoundS2CPacket::new
    );

    public static void handle(GlobalSoundS2CPacket packet, ClientPlayNetworking.Context context) {
        MinecraftClient client = context.client();

        SoundEvent soundEvent = packet.event();
        float volume = packet.volume();
        float pitch = packet.pitch();
        SoundCategory category = packet.soundCategory();

        boolean stop = packet.stop();

        if(stop) {
            client.execute(() -> client.getSoundManager().stopSounds(soundEvent.id(), category));
        } else {
            client.execute(() -> {
                PositionedSoundInstance instance = new PositionedSoundInstance(soundEvent.id(), category, volume, pitch, SoundInstance.createRandom(), false, 0, SoundInstance.AttenuationType.NONE, 0, 0, 0, true);
                client.getSoundManager().play(instance);
            });
        }
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
