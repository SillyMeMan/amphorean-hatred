package net.vinh.hatred.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.vinh.hatred.cca.ModComponents;
import net.vinh.hatred.exception.ManuallyTriggeredCrashException;
import net.vinh.hatred.client.camera.ScreenshakeController;
import net.vinh.hatred.internal.util.ClientCrashHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @WrapOperation(method = "handleInputEvents", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerInventory;setSelectedSlot(I)V"))
    private void hatred$freezeInventory(PlayerInventory instance, int originalValue, Operation<Void> original) {
        if(ModComponents.PLAYER.get(instance.player).inventoryFrozen) return;
        original.call(instance, originalValue);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void hatred$tick(CallbackInfo ci) {
        ScreenshakeController.tick();

        if(ClientCrashHandler.shouldCrash) {
            throw new ManuallyTriggeredCrashException(ClientCrashHandler.reason);
        }
    }
}
