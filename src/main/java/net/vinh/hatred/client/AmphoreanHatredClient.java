package net.vinh.hatred.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.render.entity.EntityRendererFactories;
import net.vinh.hatred.client.renderer.CasterProbeRenderer;
import net.vinh.hatred.entity.HatredEntities;
import net.vinh.hatred.internal.AutoRegistry;
import net.vinh.hatred.networking.packet.*;

public class AmphoreanHatredClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AutoRegistry.autoClientBootstrap();

        ClientPlayNetworking.registerGlobalReceiver(ScreenshakeS2CPacket.ID, ScreenshakeS2CPacket::handle);
        ClientPlayNetworking.registerGlobalReceiver(CrashS2CPacket.ID, CrashS2CPacket::handle);
        ClientPlayNetworking.registerGlobalReceiver(ShutdownS2CPacket.ID, ShutdownS2CPacket::handle);
        ClientPlayNetworking.registerGlobalReceiver(GlobalSoundS2CPacket.ID, GlobalSoundS2CPacket::handle);

        EntityRendererFactories.register(HatredEntities.CASTER_PROBE, CasterProbeRenderer::new);
    }
}
