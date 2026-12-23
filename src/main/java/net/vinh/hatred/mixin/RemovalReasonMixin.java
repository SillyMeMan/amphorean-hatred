package net.vinh.hatred.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@SuppressWarnings("all")
@Mixin(Entity.RemovalReason.class)
enum RemovalReasonMixin {
    ERADICATED(true,false);

    @Shadow
    RemovalReasonMixin(final boolean destroy, final boolean save) {}
}
