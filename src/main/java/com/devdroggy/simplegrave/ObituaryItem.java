package com.devdroggy.simplegrave;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class ObituaryItem extends Item {
    public ObituaryItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack stack = pPlayer.getItemInHand(pHand);

        // --- ฟีเจอร์ Admin: Sneak + Right Click ---
        if (pPlayer.isShiftKeyDown() && pPlayer.hasPermissions(2)) { // ต้องเป็น Admin
            if (!pLevel.isClientSide) {
                CompoundTag tag = stack.getTag();
                if (tag != null && tag.hasUUID("DeathID")) {
                    UUID id = tag.getUUID("DeathID");
                    String command = "/restore " + pPlayer.getName().getString() + " " + id.toString() + " replace";

                    // ส่งข้อความให้ Admin คลิกเพื่อก๊อปปี้/รัน
                    Component msg = Component.literal("§6[SimpleGrave] §eClick here to run restore command: ")
                            .append(Component.literal("§b[RESTORE]")
                                    .withStyle(style -> style
                                            .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command))
                                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to paste command")))
                                    ));

                    pPlayer.sendSystemMessage(msg);
                } else {
                    pPlayer.sendSystemMessage(Component.literal("§cThis obituary has no Death ID."));
                }
            }
            return InteractionResultHolder.success(stack);
        }
        // -----------------------------------------

        if (pLevel.isClientSide) {
            Minecraft.getInstance().setScreen(new ObituaryScreen(stack));
        }
        return InteractionResultHolder.success(stack);
    }

    // --- เพิ่ม Tooltip (F3 + H) ---
    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        if (pIsAdvanced.isAdvanced()) { // เช็คว่าเปิด Advanced Tooltips (F3+H) อยู่ไหม
            CompoundTag tag = pStack.getTag();
            if (tag != null && tag.hasUUID("DeathID")) {
                String id = tag.getUUID("DeathID").toString();
                pTooltipComponents.add(Component.literal("§8Death ID: " + id));
            }
        }
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);
    }
}