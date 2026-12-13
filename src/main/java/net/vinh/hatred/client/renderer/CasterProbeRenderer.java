package net.vinh.hatred.client.renderer;

import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import net.vinh.hatred.api.ability.CasterProbe;

public class CasterProbeRenderer extends EntityRenderer<CasterProbe> {
    public CasterProbeRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(CasterProbe entity) {
        return Identifier.of("minecraft", "textures/misc/unknown_server.png");
    }
}
