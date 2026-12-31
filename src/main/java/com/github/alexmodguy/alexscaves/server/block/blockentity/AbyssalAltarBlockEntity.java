package com.github.alexmodguy.alexscaves.server.block.blockentity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.block.AbyssalAltarBlock;
import com.github.alexmodguy.alexscaves.server.entity.living.DeepOneBaseEntity;
import com.github.alexmodguy.alexscaves.server.message.WorldEventMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public class AbyssalAltarBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {

    private NonNullList<ItemStack> stacks = NonNullList.withSize(1, ItemStack.EMPTY);

    private ItemStack displayCopyStack = ItemStack.EMPTY;
    private float itemAngle = 0;
    private float slideProgress;
    private float prevSlideProgress;
    private int popDelay = 0;
    private static final int[] slotsTop = new int[]{0};
    private ItemStack popStack;
    private LivingEntity lastInteracter;
    private UUID popReceiver;
    private UUID placingPlayer = null;
    private long lastInteractionTime = 0;
    private boolean slideImpulse;

    public AbyssalAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntityRegistry.ABYSSAL_ALTAR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AbyssalAltarBlockEntity entity) {
        if (level.isClientSide()) {
            ItemStack itemStack = entity.getItem(0);
            if (!ItemStack.matches(itemStack, entity.displayCopyStack) || entity.slideImpulse) {
                if (entity.slideProgress > 0.0F) {
                    entity.prevSlideProgress = entity.slideProgress;
                    entity.slideProgress--;
                } else {
                    entity.prevSlideProgress = entity.slideProgress;
                    entity.slideImpulse = false;
                    entity.displayCopyStack = itemStack.copy();
                }
            }
        }
        if (entity.popStack != null && level instanceof ServerLevel serverLevel) {
            if (entity.popDelay++ > 6) {
                ItemStack drop = entity.popStack.copy();
                Vec3 angleAdd = new Vec3(0, 0, 1).yRot(entity.itemAngle * ((float) Math.PI / 180F));
                Vec3 vec3 = Vec3.atCenterOf(entity.worldPosition).add(0, 0.5F, 0).add(angleAdd);
                ItemEntity itemEntity = new ItemEntity(level, vec3.x, vec3.y, vec3.z, drop);
                LivingEntity receiver = entity.lastInteracter;
                if (receiver == null && entity.popReceiver != null && serverLevel.getEntity(entity.popReceiver) instanceof LivingEntity living) {
                    receiver = living;
                }
                if (receiver != null && receiver.isAlive() && receiver.level() == level) {
                    itemEntity.setThrower(receiver);
                    if (receiver instanceof Player player) {
                        giveToPlayer(player.getInventory(), drop);
                    } else if (receiver instanceof DeepOneBaseEntity deepOne && deepOne.getAnimation() != deepOne.getTradingAnimation()) {
                        deepOne.swapItemsForAnimation(drop.copy());
                        deepOne.setAnimation(deepOne.getTradingAnimation());
                        deepOne.setAnimationTick(0);
                        deepOne.playSound(deepOne.getAdmireSound());
                        if (entity.placingPlayer != null) {
                            deepOne.addReputation(entity.placingPlayer, 5);
                            entity.placingPlayer = null;
                        }
                        drop.setCount(0);
                    }
                    if (drop.isEmpty()) {
                        itemEntity.setItem(entity.popStack.copy());
                        receiver.onItemPickup(itemEntity);
                        receiver.take(itemEntity, entity.popStack.getCount());
                        itemEntity.discard();
                    }
                }
                if (!drop.isEmpty()) {
                    itemEntity.setDefaultPickUpDelay();
                    if (!level.addFreshEntity(itemEntity)) {
                        entity.popStack = drop;
                        entity.popDelay = 0;
                        entity.setChanged();
                        return;
                    }
                }
                entity.popStack = null;
                entity.lastInteracter = null;
                entity.popReceiver = null;
                entity.setChanged();
            }
        }
    }

    private static void giveToPlayer(Inventory inventory, ItemStack drop) {
        // Inventory.add discards overflow for creative players. Only offer what fits.
        while (!drop.isEmpty()) {
            int slot = inventory.getSlotWithRemainingSpace(drop);
            if (slot == -1) {
                slot = inventory.getFreeSlot();
            }
            if (slot == -1) {
                break;
            }
            int space = inventory.getMaxStackSize(drop) - inventory.getItem(slot).getCount();
            inventory.add(slot, drop.split(space));
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel && popStack != null) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), popStack);
            popStack = null;
        }
    }

    public void onEntityInteract(LivingEntity entity, boolean flip) {
        displayCopyStack = this.getItem(0).copy();
        if (flip) {
            if (this.getBlockState().getValue(AbyssalAltarBlock.ACTIVE)) {
                level.setBlockAndUpdate(this.worldPosition, this.getBlockState().setValue(AbyssalAltarBlock.ACTIVE, false));
            }
        } else {
            if (entity instanceof DeepOneBaseEntity) {
                level.setBlockAndUpdate(this.worldPosition, this.getBlockState().setValue(AbyssalAltarBlock.ACTIVE, true));
            }
        }
        Vec3 vec3 = entity.position().subtract(Vec3.atCenterOf(this.worldPosition));
        itemAngle = Mth.wrapDegrees((float) (Mth.atan2(vec3.x, vec3.z) * (double) (180F / (float) Math.PI)));
        if (flip) {
            lastInteracter = entity;
            popReceiver = entity.getUUID();
            popDelay = 0;
        }
        resetSlideAnimation();
        if(!level.isClientSide()){
            BlockPos blockPos = this.getBlockPos();
            AlexsCaves.sendMSGToAll(new WorldEventMessage(6, blockPos.getX(), blockPos.getY(), blockPos.getZ()));
        }
        if (entity instanceof Player) {
            placingPlayer = entity.getUUID();
        } else {
            lastInteractionTime = entity.level().getGameTime();
        }
    }

    public void resetSlideAnimation(){
        prevSlideProgress = 5.0F;
        slideProgress = 5.0F;
        slideImpulse = true;
    }

    public float getSlideProgress(float partialTick) {
        return (prevSlideProgress + (slideProgress - prevSlideProgress) * partialTick) * 0.2F;
    }

    public float getItemAngle() {
        return itemAngle;
    }

    public ItemStack getDisplayStack() {
        return displayCopyStack;
    }

    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), worldPosition.getX() + 1, worldPosition.getY() + 2, worldPosition.getZ() + 1);
    }

    @Override
    public int getContainerSize() {
        return this.stacks.size();
    }

    @Override
    public ItemStack getItem(int index) {
        return this.stacks.get(index);
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        if (!this.stacks.get(index).isEmpty()) {
            ItemStack itemstack;

            if (this.stacks.get(index).getCount() <= count) {
                itemstack = this.stacks.get(index);
                this.stacks.set(index, ItemStack.EMPTY);
                return itemstack;
            } else {
                itemstack = this.stacks.get(index).split(count);

                if (this.stacks.get(index).isEmpty()) {
                    this.stacks.set(index, ItemStack.EMPTY);
                }

                return itemstack;
            }
        } else {
            return ItemStack.EMPTY;
        }
    }

    public ItemStack getStackInSlotOnClosing(int index) {
        if (!this.stacks.get(index).isEmpty()) {
            ItemStack itemstack = this.stacks.get(index);
            this.stacks.set(index, itemstack);
            return itemstack;
        } else {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        boolean flag = !stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, this.stacks.get(index));
        this.stacks.set(index, stack);
        if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.markUpdated();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.stacks;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.stacks = items;
    }

    @Override
    protected void loadAdditional(ValueInput compound) {
        super.loadAdditional(compound);
        this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(compound, this.stacks);
        this.popStack = compound.read("PopStack", ItemStack.CODEC).orElse(null);
        this.lastInteracter = null;
        this.popReceiver = compound.read("PopReceiver", UUIDUtil.CODEC).orElse(null);
        this.popDelay = compound.getIntOr("PopDelay", 0);
        placingPlayer = compound.read("PlayerUUID", UUIDUtil.CODEC).orElse(null);
        slideProgress = compound.getFloatOr("SlideAmount", 0.0F);
        prevSlideProgress = compound.getFloatOr("PrevSlideAmount", 0.0F);

        itemAngle = compound.getFloatOr("Angle", 0.0F);
    }

    @Override
    protected void saveAdditional(ValueOutput compound) {
        super.saveAdditional(compound);
        ContainerHelper.saveAllItems(compound, this.stacks);
        if (this.popStack != null && !this.popStack.isEmpty()) {
            compound.store("PopStack", ItemStack.CODEC, this.popStack);
            compound.storeNullable("PopReceiver", UUIDUtil.CODEC, this.popReceiver);
            compound.putInt("PopDelay", this.popDelay);
        }
        if (this.placingPlayer != null) {
            compound.store("PlayerUUID", UUIDUtil.CODEC, this.placingPlayer);
        }
        compound.putFloat("Angle", itemAngle);
        compound.putFloat("SlideAmount", slideProgress);
        compound.putFloat("PrevSlideAmount", prevSlideProgress);
    }

    @Override
    public void startOpen(ContainerUser player) {
    }

    @Override
    public void stopOpen(ContainerUser player) {
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, Direction direction) {
        return popStack == null;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        this.stacks.clear();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return slotsTop;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return false;
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        return popStack == null;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ValueInput tag) {
        this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.stacks);
        this.itemAngle = tag.getFloatOr("Angle", 0.0F);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        ItemStack lvt_2_1_ = this.stacks.get(index);
        if (lvt_2_1_.isEmpty()) {
            return ItemStack.EMPTY;
        } else {
            this.stacks.set(index, ItemStack.EMPTY);
            return lvt_2_1_;
        }
    }

    @Override
    public Component getDisplayName() {
        return getDefaultName();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.alexscaves.abyssal_altar");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory player) {
        return null;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < this.getContainerSize(); i++) {
            if (!this.getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void markUpdated() {
        this.setChanged();
        this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    public boolean queueItemDrop(ItemStack copy) {
        if (popStack != null) {
            return false;
        }
        popStack = copy;
        return true;
    }

    public long getLastInteractionTime() {
        return lastInteractionTime;
    }
}
