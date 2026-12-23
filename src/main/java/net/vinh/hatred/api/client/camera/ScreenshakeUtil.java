package net.vinh.hatred.api.client.camera;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.vinh.hatred.networking.packet.ScreenshakeS2CPacket;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public final class ScreenshakeUtil {
    private ScreenshakeUtil() {
        throw new AssertionError("Not supposed to be instantized!");
    }

    public static void shake(ServerPlayerEntity player, float radius, float intensity, int duration) {
        shake(List.of(player), null, radius, intensity, duration);
    }

    public static void shake(ServerPlayerEntity player, @Nullable Vec3d origin, float radius, float intensity, int duration) {
        shake(List.of(player), origin, radius, intensity, duration);
    }

    public static void shake(Iterable<ServerPlayerEntity> players, @Nullable Vec3d origin, float radius, float intensity, int duration) {
        ScreenshakeS2CPacket packet = new ScreenshakeS2CPacket(intensity, duration, Optional.ofNullable(origin), radius);
        players.forEach(player -> ServerPlayNetworking.send(player, packet));
    }
}
