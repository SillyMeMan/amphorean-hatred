package net.vinh.hatred.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.WinNativeModuleUtil;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.vinh.hatred.cca.ModComponents;
import net.vinh.hatred.exception.ManuallyTriggeredCrashException;
import net.vinh.hatred.client.animation.AnimationManager;
import net.vinh.hatred.client.camera.ScreenshakeController;
import net.vinh.hatred.internal.util.ClientCrashHandler;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @WrapOperation(method = "handleInputEvents", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/PlayerInventory;selectedSlot:I", opcode = Opcodes.PUTFIELD))
    private void hatred$freezeInventory(PlayerInventory instance, int value, Operation<Void> original) {
        if(ModComponents.PLAYER.get(instance.player).inventoryFrozen) return;
        original.call(instance, value);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void hatred$tick(CallbackInfo ci) {
        AnimationManager.tick();
        ScreenshakeController.tick();

        if(ClientCrashHandler.shouldCrash) {
            CrashReport crashReport = new CrashReport(ClientCrashHandler.reason, new ManuallyTriggeredCrashException(ClientCrashHandler.reason));
            CrashReportSection crashReportSection = crashReport.addElement("Crash details");
            WinNativeModuleUtil.addDetailTo(crashReportSection);
            throw new CrashException(crashReport);
        }
    }
}
