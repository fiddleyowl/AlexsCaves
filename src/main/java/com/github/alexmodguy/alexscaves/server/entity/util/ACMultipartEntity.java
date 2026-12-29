package com.github.alexmodguy.alexscaves.server.entity.util;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

public abstract class ACMultipartEntity<T extends Entity> extends PartEntity<T> {

    public ACMultipartEntity(T parent) {
        super(parent);
        this.blocksBuilding = true;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        Entity parent = this.getParent();
        if (parent == null) {
            return InteractionResult.PASS;
        } else {
            return parent.interact(player, hand, location.add(this.position()).subtract(parent.position()));
        }
    }

    @Override
    public boolean save(ValueOutput tag) {
        return false;
    }


    @Override
    public boolean canBeCollidedWith(Entity other) {
        Entity parent = this.getParent();
        return parent != null && parent.canBeCollidedWith(other);
    }


    @Override
    public boolean isPickable() {
        Entity parent = this.getParent();
        return parent != null && parent.isPickable();
    }


    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Entity parent = this.getParent();
        if (parent != null && !this.isInvulnerableToBase(source)) {
            return parent.hurtServer(level, source, amount);
        }
        return false;
    }

    public Entity getGraphRoot() {
        return this.getParent().getGraphRoot();
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    protected void readAdditionalSaveData(ValueInput compound) {

    }

    @Override
    protected void addAdditionalSaveData(ValueOutput compound) {

    }

    public boolean shouldBeSaved() {
        return false;
    }
}
