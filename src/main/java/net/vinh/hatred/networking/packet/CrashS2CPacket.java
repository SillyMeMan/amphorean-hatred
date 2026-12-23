package net.vinh.hatred.networking.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.util.GlfwUtil;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.vinh.hatred.AmphoreanHatred;
import net.vinh.hatred.internal.util.ClientCrashHandler;

public record CrashS2CPacket(boolean hardCrash, String reason) implements CustomPayload {
    public static final Identifier IDENTIFIER = AmphoreanHatred.id("crash");
    public static final Id<CrashS2CPacket> ID = new Id<>(IDENTIFIER);
    public static final PacketCodec<RegistryByteBuf, CrashS2CPacket> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOLEAN, CrashS2CPacket::hardCrash,
            PacketCodecs.STRING, CrashS2CPacket::reason,
            CrashS2CPacket::new
    );

    public static void handle(CrashS2CPacket packet, ClientPlayNetworking.Context context) {
        boolean hardCrash = packet.hardCrash();
        String crashReason = packet.reason();

        context.client().execute(() -> {
            if(hardCrash) {
                GlfwUtil.makeJvmCrash();
            }

            ClientCrashHandler.shouldCrash = true;
            ClientCrashHandler.reason = crashReason;
        });
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
