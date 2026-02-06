package com.devdroggy.simplegrave;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DeathBackupData extends SavedData {
    // เก็บข้อมูล: DeathID -> Inventory Data
    private final Map<UUID, CompoundTag> deathBackups = new HashMap<>();

    // เมธอดสำหรับดึงข้อมูล (Singleton per World)
    public static DeathBackupData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                DeathBackupData::load,
                DeathBackupData::create,
                "simplegrave_backups"
        );
    }

    public static DeathBackupData create() {
        return new DeathBackupData();
    }

    // โหลดข้อมูลจากไฟล์
    public static DeathBackupData load(CompoundTag tag) {
        DeathBackupData data = new DeathBackupData();
        if (tag.contains("Backups")) {
            ListTag list = tag.getList("Backups", Tag.TAG_COMPOUND);
            for (Tag t : list) {
                CompoundTag entry = (CompoundTag) t;
                UUID id = entry.getUUID("ID");
                CompoundTag inv = entry.getCompound("Inv");
                data.deathBackups.put(id, inv);
            }
        }
        return data;
    }

    // บันทึกข้อมูลลงไฟล์
    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        deathBackups.forEach((id, inv) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("ID", id);
            entry.put("Inv", inv);
            list.add(entry);
        });
        tag.put("Backups", list);
        return tag;
    }

    // ฟังก์ชันเก็บ Backup
    public void saveBackup(UUID deathId, CompoundTag inventoryData) {
        deathBackups.put(deathId, inventoryData);
        setDirty(); // บอกเกมว่าข้อมูลเปลี่ยนแล้ว ให้เซฟลงไฟล์ด้วย
    }

    // ฟังก์ชันดึง Backup
    public CompoundTag getBackup(UUID deathId) {
        return deathBackups.get(deathId);
    }
}