package com.github.alexmodguy.alexscaves.server.block.fluid;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.SoundAction;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import org.jetbrains.annotations.Nullable;


public class PurpleSodaFluidType extends BaseFlowingFluid {

    public static final Identifier FLUID_STILL = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "block/purple_soda_still");
    public static final Identifier FLUID_FLOWING = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "block/purple_soda_flowing");
    public static final Identifier OVERLAY = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/misc/under_purple_soda.png");

    public PurpleSodaFluidType(Properties properties) {
        super(properties, () -> (LiquidBlock) ACBlockRegistry.PURPLE_SODA.get());
    }

    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.of(ACSoundRegistry.PURPLE_SODA_SUBMERGE.get());
    }

    @Override
    public SoundEvent getSound(SoundAction action) {
        return action == SoundActions.BUCKET_EMPTY ? ACSoundRegistry.PURPLE_SODA_UNSUBMERGE.get() : super.getSound(action);
    }

    @Override
    public boolean isVaporizedOnPlacement(Level level, BlockPos pos, FluidStack stack) {
        return level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos);
    }

    @Override
    public void onVaporize(@Nullable LivingEntity player, Level level, BlockPos pos, FluidStack stack) {
        SoundEvent sound = this.getSound(SoundActions.FLUID_VAPORIZE);
        level.playSound(player, pos, sound != null ? sound : SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F);
        for (int l = 0; l < 8; ++l) {
            level.addAlwaysVisibleParticle(ACParticleRegistry.PURPLE_SODA_FIZZ.get(), (double) pos.getX() + Math.random(), (double) pos.getY() + Math.random(), (double) pos.getZ() + Math.random(), (Math.random() - 0.5F) * 0.25F, Math.random() * 0.25F, (Math.random() - 0.5F) * 0.25F);
        }
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }
}
