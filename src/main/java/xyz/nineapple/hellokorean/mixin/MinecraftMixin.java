package xyz.nineapple.hellokorean.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.nineapple.hellokorean.client.ImeModeManager;

@Mixin(MinecraftClient.class)
public abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void helloKorean$onRunTick(CallbackInfo ci) {
        ImeModeManager.INSTANCE.onClientTick();
    }
}
