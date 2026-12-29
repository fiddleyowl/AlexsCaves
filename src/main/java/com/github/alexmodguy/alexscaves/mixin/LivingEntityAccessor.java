package com.github.alexmodguy.alexscaves.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Invoker("readAdditionalSaveData")
    void alexscaves$readAdditionalSaveData(ValueInput input);
}
