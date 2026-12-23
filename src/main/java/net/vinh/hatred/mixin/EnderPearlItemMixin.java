package net.vinh.hatred.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.vinh.hatred.cca.ModComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderPearlItem.class)
public abstract class EnderPearlItemMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void hatred$blockEnderPearlUsage(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if(ModComponents.LIVING_ENTITY.get(user).movementFrozen) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }
}
