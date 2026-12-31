package com.github.alexmodguy.alexscaves.server.potion;

import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;

public class StunnedEffect extends MobEffect {

    protected StunnedEffect() {
        super(MobEffectCategory.HARMFUL, 0XFFFBC5);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, Identifier.parse("alexscaves:stunned_speed"), (double) -1.0F, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity entity, int amplifier) {
        if (entity.getDeltaMovement().y > 0) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(1, 0.1D, 1));
        }
        if (entity.level().getRandom().nextFloat() < entity.getBbWidth() * 0.12F) {
            serverLevel.sendParticles(ACParticleRegistry.STUN_STAR.get(), false, false, entity.getX(), entity.getEyeY(), entity.getZ(), 0, 1.0D, 1.0D, 0.0D, (double) entity.getId(), (double) (serverLevel.getRandom().nextFloat() * 360), 0.0D, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
        }
        if (entity instanceof Mob mob) {
            entity.setXRot(30.0F);
            entity.xRotO = 30.0F;
            if (!mob.level().isClientSide()) {
                mob.goalSelector.setControlFlag(Goal.Flag.MOVE, false);
                mob.goalSelector.setControlFlag(Goal.Flag.JUMP, false);
                mob.goalSelector.setControlFlag(Goal.Flag.LOOK, false);
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration > 0;
    }

    public static void applyClientTick(LivingEntity entity) {
        if (entity.getDeltaMovement().y > 0) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(1, 0.1D, 1));
        }
    }
}
