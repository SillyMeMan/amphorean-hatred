package net.vinh.hatred.networking.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.vinh.hatred.AmphoreanHatred;
import net.vinh.hatred.client.camera.ScreenshakeController;

import java.util.Optional;

public record ScreenshakeS2CPacket(float intensity, int duration, Optional<Vec3d> origin, float radius) implements CustomPayload {
    public static final Identifier IDENTIFIER = AmphoreanHatred.id("screenshake_packet");
    public static final Id<ScreenshakeS2CPacket> ID = new Id<>(IDENTIFIER);
    public static final PacketCodec<RegistryByteBuf, ScreenshakeS2CPacket> CODEC = PacketCodec.tuple(
            PacketCodecs.FLOAT, ScreenshakeS2CPacket::intensity,
            PacketCodecs.INTEGER, ScreenshakeS2CPacket::duration,
            PacketCodecs.optional(Vec3d.PACKET_CODEC), ScreenshakeS2CPacket::origin,
            PacketCodecs.FLOAT, ScreenshakeS2CPacket::radius,
            ScreenshakeS2CPacket::new
    );

    public static void handle(ScreenshakeS2CPacket packet, ClientPlayNetworking.Context context) {
        MinecraftClient client = context.client();

        float intensity = packet.intensity();
        int duration = packet.duration();

        Optional<Vec3d> origin = packet.origin();

        float radius = packet.radius();

        client.execute(() -> {
            if (origin.isPresent() && client.player != null) {
                double dist = client.player.getEntityPos().distanceTo(origin.get());
                if (dist > radius) return;

                float falloff = 1f - (float)(dist / radius);
                ScreenshakeController.shake(intensity * falloff, duration);
            } else {
                ScreenshakeController.shake(intensity, duration);
            }
        });
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
