package com.devdroggy.simplegrave;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.UUID;

public class ModCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("restore")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("death_id", StringArgumentType.string())
                                .then(Commands.literal("replace")
                                        .executes(ctx -> restoreInventory(ctx, true)))
                                .then(Commands.literal("add")
                                        .executes(ctx -> restoreInventory(ctx, false)))
                        )
                )
        );
    }

    private static int restoreInventory(CommandContext<CommandSourceStack> ctx, boolean replace) {
        try {
            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
            String deathIdStr = StringArgumentType.getString(ctx, "death_id");
            UUID deathId;

            try {
                deathId = UUID.fromString(deathIdStr);
            } catch (IllegalArgumentException e) {
                ctx.getSource().sendFailure(Component.literal("Invalid Death ID format!"));
                return 0;
            }

            DeathBackupData data = DeathBackupData.get(ctx.getSource().getLevel());
            CompoundTag backup = data.getBackup(deathId);

            if (backup == null) {
                ctx.getSource().sendFailure(Component.literal("No backup found for ID: " + deathIdStr));
                return 0;
            }

            Inventory targetInv = target.getInventory();

            // 1. ถ้าโหมด Replace: ล้างกระเป๋าเดิมทิ้งทั้งหมด
            if (replace) {
                targetInv.clearContent();
            }

            ListTag list = backup.getList("Items", Tag.TAG_COMPOUND);

            // 2. วนลูปคืนของทีละชิ้น
            for (Tag t : list) {
                CompoundTag itemTag = (CompoundTag) t;
                ItemStack stack = ItemStack.of(itemTag);

                // อ่านเลข Slot เดิมจากไฟล์ Backup
                int nbtSlot = itemTag.getByte("Slot") & 255;

                if (!stack.isEmpty()) {
                    int targetSlot = -1;

                    // --- [จุดสำคัญ] แปลงเลข Slot ---
                    // 0-35: ช่องเก็บของทั่วไป
                    if (nbtSlot >= 0 && nbtSlot < 36) {
                        // ถ้าโหมด Replace เราจะบังคับวางที่เดิมเป๊ะๆ เพื่อความเป็นระเบียบ
                        if (replace) targetSlot = nbtSlot;
                    }
                    // 100-103: ชุดเกราะ (ต้องแปลงเป็น 36-39)
                    else if (nbtSlot >= 100 && nbtSlot <= 103) {
                        targetSlot = nbtSlot - 100 + 36;
                    }
                    // 150: มือซ้าย (ต้องแปลงเป็น 40)
                    else if (nbtSlot == 150) {
                        targetSlot = 40;
                    }

                    boolean placed = false;

                    // พยายามใส่ลง Slot เป้าหมายก่อน (ถ้ามีเป้าหมาย และช่องนั้นว่างอยู่)
                    if (targetSlot != -1) {
                        if (targetInv.getItem(targetSlot).isEmpty()) {
                            targetInv.setItem(targetSlot, stack);
                            placed = true;
                        }
                    }

                    // ถ้าใส่ Slot เป้าหมายไม่ได้ (เช่น โหมด add แล้วช่องนั้นไม่ว่าง) ให้ยัดลงช่องไหนก็ได้ที่เหลือ
                    if (!placed) {
                        if (!targetInv.add(stack)) {
                            target.drop(stack, false); // ถ้าเต็มจริงๆ โยนลงพื้น
                        }
                    }
                }
            }

            // 3. ลบหลุมศพทิ้ง (ป้องกันของปั๊ม)
            if (backup.contains("GraveX") && backup.contains("GraveDim")) {
                int x = backup.getInt("GraveX");
                int y = backup.getInt("GraveY");
                int z = backup.getInt("GraveZ");
                String dimStr = backup.getString("GraveDim");

                ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(dimStr));
                ServerLevel graveLevel = ctx.getSource().getServer().getLevel(dimKey);

                if (graveLevel != null) {
                    BlockPos gravePos = new BlockPos(x, y, z);
                    if (graveLevel.getBlockState(gravePos).getBlock() == ModBlocks.GRAVE_BLOCK.get()) {
                        BlockEntity be = graveLevel.getBlockEntity(gravePos);
                        if (be instanceof GraveBlockEntity) {
                            graveLevel.setBlock(gravePos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                            ctx.getSource().sendSystemMessage(Component.literal("§7[System] Grave removed."));
                        }
                    }
                }
            }

            ctx.getSource().sendSuccess(() -> Component.literal("Successfully restored items for " + target.getName().getString()), true);
            return 1;

        } catch (Exception e) {
            e.printStackTrace();
            ctx.getSource().sendFailure(Component.literal("Error: " + e.getMessage()));
            return 0;
        }
    }
}