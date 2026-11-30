package xyz.nineapple.hellokorean.mixin;

import net.minecraft.client.gui.DrawableHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(DrawableHelper.class)
public interface ScreenGradientInvoker {
    @Invoker("fillGradient")
    void helloKorean$fillGradient(int left, int top, int right, int bottom, int startColor, int endColor);
}
