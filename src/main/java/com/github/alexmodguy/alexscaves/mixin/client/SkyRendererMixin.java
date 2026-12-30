package com.github.alexmodguy.alexscaves.mixin.client;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {

    /**
     * 1.21 skipped the dark below-horizon sky through ClientLevelData#getHorizonHeight;
     * 26.4.1 renders it with the sky occluder driven by HAS_SKY_OCCLUDER instead.
     */
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void ac_extractRenderState(ClientLevel level, float partialTicks, Camera camera, SkyRenderState state, CallbackInfo ci) {
        if (AlexsCaves.CLIENT_CONFIG.biomeSkyOverrides.get()) {
            state.hasSkyOccluder = false;
        }
    }
}
