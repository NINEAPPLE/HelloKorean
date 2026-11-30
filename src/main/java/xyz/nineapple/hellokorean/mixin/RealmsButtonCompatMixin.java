package xyz.nineapple.hellokorean.mixin;

import net.minecraft.realms.RealmsButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RealmsButton.class)
public abstract class RealmsButtonCompatMixin {
    @Shadow
    public abstract int getId();

    // Realms 1.7.59 code path can still invoke id() directly.
    public int id() {
        return this.getId();
    }
}
