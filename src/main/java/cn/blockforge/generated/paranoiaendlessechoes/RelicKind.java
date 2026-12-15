package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public enum RelicKind {
    HARM("first_harm", 0xf35d9c, Blocks.RED_CONCRETE, Blocks.REDSTONE_BLOCK, Items.REDSTONE, Items.FLINT),
    REFORM("second_reform", 0xef9b61, Blocks.ORANGE_CONCRETE, Blocks.COPPER_BLOCK, Items.COPPER_INGOT, Items.REPEATER),
    LOVE("third_love", 0xba80ed, Blocks.MAGENTA_CONCRETE, Blocks.AMETHYST_BLOCK, Items.AMETHYST_SHARD, Items.HONEY_BOTTLE),
    SIN("fourth_sin", 0xffca62, Blocks.YELLOW_CONCRETE, Blocks.GOLD_BLOCK, Items.GOLD_INGOT, Items.BLAZE_POWDER),
    VOID("fifth_void", 0x8c6ad0, Blocks.BLACK_CONCRETE, Blocks.OBSIDIAN, Items.OBSIDIAN, Items.ENDER_PEARL),
    BETRAYAL("sixth_betrayal", 0xa6c7ea, Blocks.LIGHT_GRAY_CONCRETE, Blocks.IRON_BLOCK, Items.IRON_INGOT, Items.CHAIN),
    MALADY("seventh_malady", 0x9fd369, Blocks.LIME_CONCRETE, Blocks.MOSS_BLOCK, Items.BROWN_MUSHROOM, Items.FERMENTED_SPIDER_EYE),
    FALSE_RETURN("false_return", 0xf991b9, Blocks.PINK_CONCRETE, Blocks.TINTED_GLASS, Items.GLASS, Items.ECHO_SHARD),
    RETURN("true_return", 0x46dbdf, Blocks.CYAN_CONCRETE, Blocks.PRISMARINE, Items.PRISMARINE_SHARD, Items.HEART_OF_THE_SEA);

    final String id;
    final int color;
    final Block accent;
    final Block focus;
    final Item offering;
    final Item catalyst;
    final ResourceKey<Level> dimension;

    RelicKind(String id, int color, Block accent, Block focus, Item offering, Item catalyst) {
        this.id = id;
        this.color = color;
        this.accent = accent;
        this.focus = focus;
        this.offering = offering;
        this.catalyst = catalyst;
        this.dimension = ResourceKey.create(Registries.DIMENSION, GeneratedMod.id(id));
    }

    static RelicKind byId(String id) {
        for (RelicKind kind : values()) if (kind.id.equals(id)) return kind;
        return null;
    }

    Item item() { return GeneratedMod.RELICS.get(this).get(); }

    Component goetyStructure() {
        return RelicMechanics.text(switch (this) {
            case REFORM, BETRAYAL -> "goety_forge";
            case MALADY -> "goety_overgrown";
            default -> "goety_magic";
        });
    }

    Component text(String part) {
        return Component.translatable("relic." + GeneratedMod.MOD_ID + "." + id + "." + part);
    }
}
