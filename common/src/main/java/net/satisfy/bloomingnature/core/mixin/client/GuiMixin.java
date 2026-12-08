package net.satisfy.bloomingnature.core.mixin.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.satisfy.bloomingnature.client.SinkOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "renderCameraOverlays", at = @At("TAIL"))
    private void bloomingnature$renderSinkOverlay(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        SinkOverlay.render(graphics, deltaTracker.getGameTimeDeltaPartialTick(false));
    }
}
