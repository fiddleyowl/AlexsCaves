package com.github.alexmodguy.alexscaves.server.entity.item;

import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.util.AlexsCavesBoat;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class AlexsCavesChestBoatEntity extends ChestBoat implements AlexsCavesBoat {

    private static final EntityDataAccessor<Integer> DATA_ID_AC_BOAT_TYPE = SynchedEntityData.defineId(AlexsCavesChestBoatEntity.class, EntityDataSerializers.INT);
    private double lastYd;

    public AlexsCavesChestBoatEntity(EntityType type, Level level) {
        super(type, level, AlexsCavesBoat.Type.PEWEN.getChestDropSupplier());
        this.dropItem = () -> getACBoatType().getChestDropSupplier().get();
        this.blocksBuilding = true;
    }

    public AlexsCavesChestBoatEntity(Level level, double x, double y, double z) {
        this(ACEntityRegistry.CHEST_BOAT.get(), level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    public AlexsCavesChestBoatEntity(Level level, Vec3 location, AlexsCavesBoat.Type type) {
        this(level, location.x, location.y, location.z);
        this.setACBoatType(type);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ID_AC_BOAT_TYPE, 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putString("ACBoatType", getACBoatType().getName());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.getString("ACBoatType").isPresent()) {
            this.entityData.set(DATA_ID_AC_BOAT_TYPE, AlexsCavesBoat.Type.byName(nbt.getStringOr("ACBoatType", "")).ordinal());
        }
    }

    @Override
    protected void checkFallDamage(boolean onGroundIn, BlockState state, BlockPos pos) {
        this.lastYd = this.getDeltaMovement().y;
        if (!this.isPassenger()) {
            if (onGroundIn) {
                if (this.fallDistance > 3.0F) {
                    if (!this.onGround()) {
                        this.resetFallDistance();
                        return;
                    }

                    this.causeFallDamage(this.fallDistance, 1.0F, this.damageSources().fall());
                    if (this.level() instanceof ServerLevel serverLevel && !this.isRemoved()) {
                        this.kill(serverLevel);
                        if (serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)) {
                            for (int i = 0; i < 3; ++i) {
                                this.spawnAtLocation(serverLevel, this.getACBoatType().getPlankSupplier().get());
                            }

                            for (int j = 0; j < 2; ++j) {
                                this.spawnAtLocation(serverLevel, Items.STICK);
                            }
                        }
                    }
                }

                this.resetFallDistance();
            } else if (this.level().getFluidState(this.blockPosition().below()).is(FluidTags.WATER)) {
                this.resetFallDistance();
            }
        }
    }

    public void setACBoatType(AlexsCavesBoat.Type type) {
        this.entityData.set(DATA_ID_AC_BOAT_TYPE, type.ordinal());
    }

    public AlexsCavesBoat.Type getACBoatType() {
        return AlexsCavesBoat.Type.byId(this.entityData.get(DATA_ID_AC_BOAT_TYPE));
    }

}
