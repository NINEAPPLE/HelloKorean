package xyz.nineapple.hellokorean.mixin;

import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.nineapple.hellokorean.client.ImeModeManager;

@Mixin(TextFieldWidget.class)
public abstract class TextFieldWidgetMixin {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void helloKorean$onKeyPressed(char character, int code, CallbackInfoReturnable<Boolean> cir) {
        TextFieldWidget self = (TextFieldWidget) (Object) this;

        if (ImeModeManager.INSTANCE.isToggleKey(code)) {
            cir.setReturnValue(true);
            return;
        }

        if (ImeModeManager.INSTANCE.onTextFieldKeyPressed(self, character, code)) {
            cir.setReturnValue(true);
        }
    }
}
