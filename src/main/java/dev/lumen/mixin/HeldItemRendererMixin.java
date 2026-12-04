package dev.lumen.mixin;

import dev.lumen.modules.visual.CustomHand;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void lumen$handStart(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress,
                                 ItemStack item, float equipProgress, MatrixStack matrices,
                                 VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        matrices.push();
        if (CustomHand.INSTANCE.isEnabled()) CustomHand.INSTANCE.apply(matrices, hand, swingProgress);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void lumen$handEnd(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress,
                               ItemStack item, float equipProgress, MatrixStack matrices,
                               VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        matrices.pop();
    }

    /** Третий float-аргумент — swingProgress. */
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private float lumen$swing(float swingProgress) {
        return CustomHand.INSTANCE.suppressVanillaSwing() ? 0f : swingProgress;
    }

    /** Четвёртый float-аргумент — equipProgress. */
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), ordinal = 3, argsOnly = true)
    private float lumen$equip(float equipProgress) {
        CustomHand h = CustomHand.INSTANCE;
        return h.isEnabled() && h.noEquip.on() ? 0f : equipProgress;
    }
}
