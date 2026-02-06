package com.devdroggy.simplegrave;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.network.chat.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = SimpleGrave.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {

    // --- 1. ลงทะเบียนคำสั่ง /restore ---
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ModCommands.register(event.getDispatcher());
    }

    // --- 2. เหตุการณ์ตอนตาย (สร้างหลุม + บันทึก Backup + เตรียม Obituary) ---
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Level level = player.level();
            BlockPos pos = player.blockPosition();

            // --- 1. จัดการกรณีตกโลก (Void) ---
            // ถ้าตายต่ำกว่าก้นโลก ให้เริ่มหาที่วางจากชั้นต่ำสุดที่วางบล็อกได้
            if (pos.getY() < level.getMinBuildHeight()) {
                pos = new BlockPos(pos.getX(), level.getMinBuildHeight() + 1, pos.getZ());
            }

            // --- 2. จัดการกรณีติดในบล็อก (Search Upwards) ---
            // วนลูปหาพื้นที่ว่างขึ้นไปเรื่อยๆ จนกว่าจะเจอ หรือจนกว่าจะชนเพดานโลก
            BlockPos gravePos = null;

            // วนลูปตั้งแต่พิกัดปัจจุบัน จนถึงความสูงสูงสุดของโลก
            for (BlockPos p = pos; p.getY() < level.getMaxBuildHeight(); p = p.above()) {
                // เช็คว่าบล็อกนั้นวางทับได้ไหม (เป็นอากาศ, หญ้า, หรือของเหลว)
                if (level.getBlockState(p).canBeReplaced()) {
                    gravePos = p; // เจอที่ว่างแล้ว!
                    break;        // หยุดหา
                }
            }

            // --- 3. ตัดสินใจว่าจะสร้างหลุมหรือไม่ ---

            // กรณี: หาที่วางไม่ได้เลย (gravePos == null)
            // เช่น ติดอยู่ใน Bedrock จนถึงท้องฟ้า หรือพื้นที่เต็มทุกช่อง
            if (gravePos == null) {
                // -> ปล่อยผ่าน (return) ไม่ทำอะไรเลย
                // -> ผลลัพธ์: ของจะตกกระจายตามธรรมชาติของเกม (Vanilla Drop) เพราะเรายังไม่ได้เคลียร์ Inventory
                SimpleGrave.LOGGER.warn("No valid space found for grave (Player: {}). Items will drop normally.", player.getName().getString());
                return;
            }

            // กรณี: เจอที่วาง (gravePos != null) -> เริ่มกระบวนการสร้างหลุม
            UUID deathId = UUID.randomUUID();

            // วางบล็อก
            boolean gravePlaced = false;
            if (level.setBlock(gravePos, ModBlocks.GRAVE_BLOCK.get().defaultBlockState(), 3)) {
                BlockEntity be = level.getBlockEntity(gravePos);
                if (be instanceof GraveBlockEntity grave) {
                    grave.setGraveData(player);
                    gravePlaced = true;
                }
            }

            // Log
            if (gravePlaced) {
                SimpleGrave.LOGGER.info("Grave placed for {} at {} (Death ID: {})", player.getName().getString(), gravePos, deathId);
            } else {
                // ถ้าวางไม่สำเร็จ (เช่น ติด Claim หรือ Event อื่น) -> ปล่อยของตก
                return;
            }

            // --- เตรียมข้อมูล Backup & Obituary ---
            CompoundTag deathData = new CompoundTag();
            deathData.putString("PlayerName", player.getName().getString());
            deathData.putString("Dimension", level.dimension().location().toString());

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
            deathData.putString("Date", LocalDateTime.now().format(dtf));

            // ใช้ gravePos (พิกัดจริงที่วาง) แทน pos (พิกัดตาย)
            deathData.putString("Coords", "X: " + gravePos.getX() + " Y: " + gravePos.getY() + " Z: " + gravePos.getZ());

            // ข้อมูลสำหรับ /restore (ต้องใช้พิกัดจริงที่วางหลุม)
            deathData.putInt("GraveX", gravePos.getX());
            deathData.putInt("GraveY", gravePos.getY());
            deathData.putInt("GraveZ", gravePos.getZ());
            deathData.putString("GraveDim", level.dimension().location().toString());

            deathData.putUUID("DeathID", deathId);

            ListTag inventoryList = new ListTag();
            player.getInventory().save(inventoryList);
            deathData.put("Items", inventoryList);

            // Save Backup
            DeathBackupData.get(player.serverLevel()).saveBackup(deathId, deathData);

            // Save for Obituary
            if (SimpleGraveConfig.ENABLE_OBITUARY.get()) {
                player.getPersistentData().put("LastDeathInfo", deathData);
            }

            // --- สำคัญมาก: เคลียร์ของเฉพาะเมื่อสร้างหลุมสำเร็จเท่านั้น ---
            player.getInventory().clearContent();
        }
    }

    // --- 3. ย้ายข้อมูลข้ามภพ (จากร่างเก่า -> ร่างใหม่) ---
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            CompoundTag oldData = event.getOriginal().getPersistentData();
            CompoundTag newData = event.getEntity().getPersistentData();

            // ก๊อปปี้ข้อมูล LastDeathInfo ตามมาด้วย
            if (oldData.contains("LastDeathInfo")) {
                newData.put("LastDeathInfo", oldData.get("LastDeathInfo"));
            }
        }
    }

    // --- 4. ตอนเกิดใหม่ (สร้างใบ Obituary ยัดใส่มือ) ---
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !event.isEndConquered()) {
            if (SimpleGraveConfig.ENABLE_OBITUARY.get()) {
                CompoundTag playerData = player.getPersistentData();

                if (playerData.contains("LastDeathInfo")) {
                    CompoundTag deathInfo = playerData.getCompound("LastDeathInfo");

                    // สร้างไอเทม
                    ItemStack obituary = new ItemStack(ModItems.OBITUARY.get());
                    obituary.setTag(deathInfo.copy()); // ใส่ข้อมูลลงไอเทม
                    obituary.setHoverName(Component.translatable("item.simplegrave.obituary_of", player.getName().getString()));

                    // --- บังคับใส่ Slot 0 (Hotbar ช่องแรก) ---
                    Inventory inv = player.getInventory();
                    ItemStack itemInSlot0 = inv.getItem(0);

                    if (!itemInSlot0.isEmpty()) {
                        // ถ้ามีของขวางอยู่ ให้ย้ายของชิ้นนั้นไปที่อื่น
                        if (!inv.add(itemInSlot0)) {
                            player.drop(itemInSlot0, false); // ถ้าเต็มให้โยน
                        }
                    }
                    // วาง Obituary อย่างเด็ดขาด
                    inv.setItem(0, obituary);
                    // ------------------------------------

                    // ลบข้อมูลชั่วคราวทิ้ง (ป้องกันการได้ซ้ำ)
                    playerData.remove("LastDeathInfo");
                }
            }
        }
    }
}