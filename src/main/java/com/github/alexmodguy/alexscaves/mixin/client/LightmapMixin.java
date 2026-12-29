package com.github.alexmodguy.alexscaves.mixin.client;


import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.server.entity.util.PossessesCamera;
import com.github.alexmodguy.alexscaves.server.misc.ACLoadedMods;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import com.github.alexmodguy.alexscaves.server.potion.DeepsightEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Lightmap.class, priority = -100)
public abstract class LightmapMixin {

    @Inject(method = "getBrightness", cancellable = true, at = @At("RETURN"))
    private static void ac_getBrightness(DimensionType dimensionType, int lightTextureIndex, CallbackInfoReturnable<Float> cir) {
        if (AlexsCaves.CLIENT_CONFIG.biomeAmbientLight.get() && Minecraft.getInstance().player != null) {
            cir.setReturnValue(Math.max(0.0F, cir.getReturnValue() + getAmbientLight()));
        }
    }

    @Unique
    private static float getAmbientLight() {
        float partialTicks = Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks();
        float f = ClientProxy.lastBiomeAmbientLightAmountPrev + (ClientProxy.lastBiomeAmbientLightAmount - ClientProxy.lastBiomeAmbientLightAmountPrev) * partialTicks;
        float primordialBossAmount = AlexsCaves.PROXY.getPrimordialBossActiveAmount(partialTicks);
        if (Minecraft.getInstance().getCameraEntity() instanceof PossessesCamera || Minecraft.getInstance().getCameraEntity() instanceof LivingEntity afflicted && afflicted.hasEffect(ACEffectRegistry.DARKNESS_INCARNATE)) {
            f = Math.max(f, 0.35F);
        }
        if (Minecraft.getInstance().player.hasEffect(ACEffectRegistry.DEEPSIGHT) && Minecraft.getInstance().player.isUnderWater()) {
            f = Math.min(1.0F, f + 0.05F * DeepsightEffect.getIntensity(Minecraft.getInstance().player, partialTicks));
        }
        return f - primordialBossAmount * 0.06F;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void ac_updateLightTexture(LightmapRenderState renderState, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!renderState.needsUpdate || minecraft.level == null || minecraft.player == null) {
            return;
        }
        if (AlexsCaves.CLIENT_CONFIG.biomeSkyOverrides.get()) {
            renderState.skyFactor = Math.max(renderState.skyFactor, ClientProxy.acSkyOverrideAmount);
        }
        // The lightmap shader now computes brightness for each pixel on the GPU.
        if (AlexsCaves.CLIENT_CONFIG.biomeAmbientLight.get()) {
            float light = getAmbientLight();
            if (light != 0.0F) {
                renderState.ambientColor = new Vector3f(renderState.ambientColor).add(light, light, light).max(new Vector3f());
            }
        }
        if (AlexsCaves.CLIENT_CONFIG.biomeAmbientLightColoring.get() && !ACLoadedMods.isDistantHorizonsLoaded()) {
            float partialTicks = minecraft.getDeltaTracker().getRealtimeDeltaTicks();
            if (minecraft.level.dimensionType().skybox() != DimensionType.Skybox.END) {
                Vec3 to = ClientProxy.lastBiomeLightColorPrev.add(ClientProxy.lastBiomeLightColor.subtract(ClientProxy.lastBiomeLightColorPrev).scale(partialTicks));
                Vector3f color = to.toVector3f();
                renderState.ambientColor = new Vector3f(renderState.ambientColor).mul(color);
                renderState.skyLightColor = new Vector3f(renderState.skyLightColor).mul(color);
                renderState.blockLightTint = new Vector3f(renderState.blockLightTint).mul(color);
            }
            float biomeAmbientLight = ClientProxy.lastBiomeAmbientLightAmountPrev + (ClientProxy.lastBiomeAmbientLightAmount - ClientProxy.lastBiomeAmbientLightAmountPrev) * partialTicks;
            if (biomeAmbientLight > 0.0F) {
                renderState.brightness = Math.clamp(renderState.brightness + biomeAmbientLight, 0.0F, 1.0F);
            }
        }
    }
}
