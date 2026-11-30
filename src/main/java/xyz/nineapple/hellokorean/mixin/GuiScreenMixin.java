package xyz.nineapple.hellokorean.mixin;

import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.nineapple.hellokorean.client.ImeModeManager;

@Mixin(Screen.class)
public abstract class GuiScreenMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void helloKorean$onDrawScreen(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        ImeModeManager.INSTANCE.onGuiDraw(self);
    }
}
