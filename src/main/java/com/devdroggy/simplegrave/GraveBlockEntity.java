package com.devdroggy.simplegrave;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public class GraveBlockEntity extends BlockEntity {
    private final ListTag inventoryData = new ListTag();
    private String ownerName = "";
    private UUID ownerUUID;

    public GraveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.GRAVE_BE.get(), pos, state);
    }

    public void setGraveData(Player player) {
        this.ownerName = player.getName().getString();
        this.ownerUUID = player.getUUID();
        player.getInventory().save(this.inventoryData);
        setChanged();
    }

    // Helper สำหรับเช็คว่าเป็นเจ้าของไหม
    public boolean isOwner(Player player) {
        return this.ownerUUID != null && this.ownerUUID.equals(player.getUUID());
    }

    public void restoreItems(Player player, boolean shouldDestroy) {
        Inventory playerInv = player.getInventory();
        boolean restoreSlots = SimpleGraveConfig.RESTORE_TO_ORIGINAL_SLOTS.get();

        for (Tag tag : this.inventoryData) {
            if (tag instanceof CompoundTag itemTag) {
                ItemStack stack = ItemStack.of(itemTag);
                int nbtSlot = itemTag.getByte("Slot") & 255; // เลข Slot จากไฟล์เซฟ (0-35, 100-103, 150)

                if (!stack.isEmpty()) {
                    int targetSlot = -1;

                    // --- [จุดสำคัญ] แปลงเลข Slot ให้ตรงกับระบบ Inventory ---
                    if (nbtSlot >= 0 && nbtSlot < 36) {
                        targetSlot = nbtSlot; // ช่องเก็บของทั่วไป (ใช้เลขเดิมได้เลย)
                    }
                    else if (nbtSlot >= 100 && nbtSlot <= 103) {
                        targetSlot = nbtSlot - 100 + 36; // แปลงช่องเกราะ (100->36, 101->37, ...)
                    }
                    else if (nbtSlot == 150) {
                        targetSlot = 40; // แปลงช่องมือซ้าย (150->40)
                    }

                    boolean placed = false;

                    // 1. ลองใส่คืนที่เดิม (ถ้า Config เปิด และแปลงเลข Slot สำเร็จ)
                    if (restoreSlots && targetSlot != -1) {
                        // เช็คว่าช่องเป้าหมายว่างไหม
                        if (playerInv.getItem(targetSlot).isEmpty()) {
                            playerInv.setItem(targetSlot, stack);
                            placed = true;
                        }
                    }

                    // 2. ถ้าใส่ที่เดิมไม่ได้ (หรือ Config ปิด) ให้ยัดลงกระเป๋าทั่วไป
                    if (!placed) {
                        if (!playerInv.add(stack)) {
                            player.drop(stack, false); // ถ้าเต็มจริงๆ ให้โยนลงพื้น
                        }
                    }
                }
            }
        }

        // --- ลบ Obituary (ถ้ามี) ---
        if (SimpleGraveConfig.REMOVE_OBITUARY_ON_BREAK.get()) {
            for (int i = 0; i < playerInv.getContainerSize(); i++) {
                if (playerInv.getItem(i).getItem() == ModItems.OBITUARY.get()) {
                    playerInv.removeItem(i, 1);
                    break;
                }
            }
        }

        // --- ส่งข้อความ ---
        if (SimpleGraveConfig.SEND_MESSAGE.get()) {
            player.sendSystemMessage(Component.literal(SimpleGraveConfig.RESTORE_MESSAGE.get()));
        }

        // --- เล่นเสียงและทำลายบล็อก ---
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.TOTEM_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
            // ตรวจสอบก่อนทำลายบล็อก (เผื่อกรณีทุบด้วยมือซ้าย จะได้ไม่ลบซ้ำ)
            if (shouldDestroy) {
                if (level.getBlockEntity(worldPosition) != null) {
                    level.destroyBlock(this.worldPosition, false);
                }
            }
        }
    }

    public String getOwnerName() { return ownerName; }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.inventoryData.clear();
        this.inventoryData.addAll(tag.getList("GraveInv", Tag.TAG_COMPOUND));
        this.ownerName = tag.getString("OwnerName");
        if (tag.hasUUID("OwnerUUID")) this.ownerUUID = tag.getUUID("OwnerUUID");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("GraveInv", this.inventoryData);
        tag.putString("OwnerName", this.ownerName);
        if (this.ownerUUID != null) tag.putUUID("OwnerUUID", this.ownerUUID);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}