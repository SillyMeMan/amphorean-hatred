package net.vinh.hatred.networking.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.vinh.hatred.AmphoreanHatred;

import java.io.IOException;
import java.util.Locale;

public record ShutdownS2CPacket() implements CustomPayload {
    public static final Identifier IDENTIFIER = AmphoreanHatred.id("shutdown");
    public static final Id<ShutdownS2CPacket> ID = new Id<>(IDENTIFIER);

    public static void handle(ShutdownS2CPacket packet, ClientPlayNetworking.Context context) {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);

        try {
            if (os.contains("win")) {
                new ProcessBuilder("shutdown", "/s", "/t", "0").start();
            } else if (os.contains("linux")) {
                new ProcessBuilder("shutdown", "-h", "now").start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("shutdown", "-h", "now").start();
            } else {
                AmphoreanHatred.LOGGER.error("A shutdown command was attempted on an unsupported operating system");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
