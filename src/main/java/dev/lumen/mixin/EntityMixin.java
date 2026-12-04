package dev.lumen.mixin;

import dev.lumen.modules.visual.Freelook;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {

    /** Во время Freelook мышь крутит камеру, а не персонажа. */
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void lumen$freelook(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        if (Freelook.INSTANCE.isActive() && (Object) this == MinecraftClient.getInstance().player) {
            Freelook.INSTANCE.look(cursorDeltaX, cursorDeltaY);
            ci.cancel();
        }
    }
}
