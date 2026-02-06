package com.devdroggy.simplegrave;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ObituaryScreen extends Screen {
    private final ItemStack obituaryItem;
    private int currentPage = 0;
    private int totalPages = 1;
    private static final int ITEMS_PER_PAGE = 6;

    private Button nextButton;
    private Button backButton;
    private final List<ItemStack> deathItems = new ArrayList<>();

    public ObituaryScreen(ItemStack itemStack) {
        // เปลี่ยน Title เป็น translatable
        super(Component.translatable("gui.simplegrave.obituary.title"));
        this.obituaryItem = itemStack;
        loadItems();
        if (!deathItems.isEmpty()) {
            int itemPages = (int) Math.ceil((double) deathItems.size() / ITEMS_PER_PAGE);
            this.totalPages = 1 + itemPages;
        }
    }

    // ... (ฟังก์ชัน loadItems เหมือนเดิม) ...
    private void loadItems() {
        CompoundTag tag = obituaryItem.getTag();
        if (tag != null && tag.contains("Items")) {
            ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
            for (Tag t : list) {
                ItemStack stack = ItemStack.of((CompoundTag) t);
                if (!stack.isEmpty()) {
                    deathItems.add(stack);
                }
            }
        }
    }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 248) / 2;
        int y = (this.height - 166) / 2;

        // ปุ่ม Next / Back ใช้ translatable
        this.nextButton = Button.builder(Component.translatable("gui.simplegrave.button.next"), button -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                updateButtons();
            }
        }).bounds(x + 180, y + 140, 60, 20).build();

        this.backButton = Button.builder(Component.translatable("gui.simplegrave.button.back"), button -> {
            if (currentPage > 0) {
                currentPage--;
                updateButtons();
            }
        }).bounds(x + 10, y + 140, 60, 20).build();

        addRenderableWidget(nextButton);
        addRenderableWidget(backButton);
        updateButtons();
    }

    // ... (updateButtons และ render เหมือนเดิม) ...
    private void updateButtons() {
        backButton.visible = (currentPage > 0);
        nextButton.visible = (currentPage < totalPages - 1);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        int x = (this.width - 248) / 2;
        int y = (this.height - 166) / 2;

        guiGraphics.fill(x, y, x + 248, y + 166, 0xFFF2F0D5);
        guiGraphics.renderOutline(x, y, 248, 166, 0xFF5e503e);

        if (currentPage == 0) {
            renderInfoPage(guiGraphics, x, y, mouseX, mouseY);
        } else {
            renderItemsPage(guiGraphics, x, y, mouseX, mouseY, currentPage - 1);
        }
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void renderInfoPage(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        CompoundTag tag = obituaryItem.getTag();
        if (tag != null) {
            String name = tag.getString("PlayerName");
            String dimension = tag.getString("Dimension");
            String date = tag.getString("Date");
            String coords = tag.getString("Coords");

            if (dimension.contains(":")) dimension = dimension.split(":")[1];

            // หัวข้อหลัก
            guiGraphics.drawCenteredString(this.font, Component.translatable("gui.simplegrave.obituary.title"), this.width / 2, y + 10, 0x000000);

            int textX = x + 15;
            int textY = y + 30;

            // ใช้ Component.translatable โดยใส่ตัวแปร %s
            guiGraphics.drawString(this.font, Component.translatable("gui.simplegrave.label.name", name), textX, textY, 0x000000, false);
            guiGraphics.drawString(this.font, Component.translatable("gui.simplegrave.label.dimension", dimension), textX, textY + 15, 0x000000, false);
            guiGraphics.drawString(this.font, Component.translatable("gui.simplegrave.label.date", date), textX, textY + 30, 0x000000, false);
            guiGraphics.drawString(this.font, Component.translatable("gui.simplegrave.label.location", coords), textX, textY + 45, 0x000000, false);

            if (this.minecraft != null && this.minecraft.player != null) {
                InventoryScreen.renderEntityInInventoryFollowsMouse(
                        guiGraphics, x + 180, y + 130, 50,
                        (float)(x + 180) - mouseX, (float)(y + 130 - 50) - mouseY,
                        this.minecraft.player);
            }
        }
    }

    private void renderItemsPage(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY, int itemPageIndex) {
        // หัวข้อหน้าไอเทม (Death Items 1/2)
        Component title = Component.translatable("gui.simplegrave.title.items", (itemPageIndex + 1), (totalPages - 1));
        guiGraphics.drawCenteredString(this.font, title, this.width / 2, y + 10, 0x000000);

        int startX = x + 15;
        int startY = y + 30;
        int itemY = startY;

        int startIndex = itemPageIndex * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, deathItems.size());

        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = deathItems.get(i);
            guiGraphics.renderItem(stack, startX, itemY);
            guiGraphics.renderItemDecorations(this.font, stack, startX, itemY);

            String displayName = stack.getHoverName().getString();
            int count = stack.getCount();
            guiGraphics.drawString(this.font, count + " x " + displayName, startX + 20, itemY + 4, 0x000000, false);

            if (mouseX >= startX && mouseX <= startX + 200 && mouseY >= itemY && mouseY <= itemY + 16) {
                guiGraphics.renderTooltip(this.font, stack, mouseX, mouseY);
            }
            itemY += 18;
        }

        // ข้อความ "... and X more items" (ถ้ามี)
        // กรณีนี้เราใช้ Pagination แล้ว ข้อความนี้อาจไม่จำเป็น แต่ถ้าอยากใส่ก็ translatable ได้
    }

    @Override
    public boolean isPauseScreen() { return false; }
}