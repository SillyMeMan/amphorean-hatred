package net.vinh.hatred.client.renderer;

import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.vinh.hatred.api.ability.CasterProbe;

public class CasterProbeRenderer extends EntityRenderer<CasterProbe, CasterProbeRenderState> {
    public CasterProbeRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public CasterProbeRenderState createRenderState() {
        return new CasterProbeRenderState();
    }
}
