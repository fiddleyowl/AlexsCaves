package com.github.alexmodguy.alexscaves.mixin.client;


import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.UnderLiquidAmbientSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(UnderLiquidAmbientSoundInstance.class)
public abstract class UnderwaterAmbientSoundInstancesMixin extends AbstractTickableSoundInstance {

    @Shadow @Final private LocalPlayer player;

    @Shadow private int fade;

    protected UnderwaterAmbientSoundInstancesMixin(SoundEvent soundEvent, SoundSource soundSource, RandomSource randomSource) {
        super(soundEvent, soundSource, randomSource);
    }

    @Inject(method = "Lnet/minecraft/client/resources/sounds/UnderLiquidAmbientSoundInstance;tick()V",
            at = @At("HEAD"), cancellable = true)
    private void ac_tick(CallbackInfo ci) {
        if(getIdentifier().equals(SoundEvents.AMBIENT_UNDERWATER_LOOP.location()) && player.isUnderWater() && fade > 0 && player.level().getBiome(player.blockPosition()).is(ACTagRegistry.OVERRIDE_UNDERWATER_AMBIENCE_IN)){
            fade = Math.max(fade - 5, 0);
            if(fade <= 0){
                volume = 0;
                ci.cancel();
            }
        }
    }
}
