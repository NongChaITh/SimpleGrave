package com.devdroggy.simplegrave;

import net.minecraftforge.common.ForgeConfigSpec;
import java.util.List;

public class SimpleGraveConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    // Visuals
    public static final ForgeConfigSpec.ConfigValue<Integer> TEXT_COLOR;
    public static final ForgeConfigSpec.ConfigValue<Boolean> RENDER_SKULL;

    // Obituary
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_OBITUARY;
    public static final ForgeConfigSpec.ConfigValue<Boolean> REMOVE_OBITUARY_ON_BREAK;

    // Mechanics
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> REPLACEABLE_BLOCKS;
    public static final ForgeConfigSpec.ConfigValue<Boolean> OWNER_ONLY_BREAK;
    public static final ForgeConfigSpec.ConfigValue<Boolean> SNEAK_TO_COLLECT;
    public static final ForgeConfigSpec.ConfigValue<Boolean> RESTORE_TO_ORIGINAL_SLOTS;

    // Messages
    public static final ForgeConfigSpec.ConfigValue<Boolean> SEND_MESSAGE;
    public static final ForgeConfigSpec.ConfigValue<String> RESTORE_MESSAGE;

    static {
        BUILDER.push("Visuals");
        TEXT_COLOR = BUILDER.comment("Color of the text (Hex format, e.g., 0xFFFFFF).").define("textColor", 0xFFFFFF);
        RENDER_SKULL = BUILDER.comment("Render a skull on the grave?").define("renderSkull", true);
        BUILDER.pop();

        BUILDER.push("Obituary");
        ENABLE_OBITUARY = BUILDER.comment("Give obituary on death?").define("enableObituary", true);
        REMOVE_OBITUARY_ON_BREAK = BUILDER.comment("Remove obituary when grave is restored?").define("removeObituaryOnBreak", true);
        BUILDER.pop();

        BUILDER.push("Mechanics");
        REPLACEABLE_BLOCKS = BUILDER.comment("Blocks that can be replaced by a grave.")
                .defineList("replaceableBlocks", List.of("minecraft:tall_grass", "minecraft:grass", "minecraft:snow"), entry -> true);
        OWNER_ONLY_BREAK = BUILDER.comment("Only owner can break?").define("ownerOnlyBreak", true);
        SNEAK_TO_COLLECT = BUILDER.comment("Must sneak to collect?").define("sneakToCollect", true);
        RESTORE_TO_ORIGINAL_SLOTS = BUILDER.comment("Sort items back to original slots?").define("restoreToOriginalSlots", true);
        BUILDER.pop();

        BUILDER.push("Messages");
        SEND_MESSAGE = BUILDER.comment("Send message on restore?").define("sendMessage", true);
        RESTORE_MESSAGE = BUILDER.comment("Restore message.").define("restoreMessage", "Your items have been restored safely!");
        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}