package dev.justwin;

import java.util.List;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeColor;

/** Shared timed recipes drive the floating ingredients and the workshop's stock. */
public record Blueprint(Act act, int at, Item ingredient, String mask, Item result) {
    public static final List<Blueprint> JOBS = List.of(
        new Blueprint(Act.MINE, 0, Items.OAK_PLANKS, "### .|. .|.", Items.WOODEN_PICKAXE),
        new Blueprint(Act.MINE, 80, Items.COBBLESTONE, "### .|. .|.", Items.STONE_PICKAXE),
        new Blueprint(Act.PILLAR, 211, Items.IRON_INGOT, "### .|. .|.", Items.IRON_PICKAXE),
        new Blueprint(Act.SUIT, 0, Items.DIAMOND, "### #.# ...", Items.DIAMOND_HELMET),
        new Blueprint(Act.SUIT, 50, Items.DIAMOND, "#.# ### ###", Items.DIAMOND_CHESTPLATE),
        new Blueprint(Act.SUIT, 100, Items.DIAMOND, "### #.# #.#", Items.DIAMOND_LEGGINGS),
        new Blueprint(Act.SUIT, 150, Items.DIAMOND, "... #.# #.#", Items.DIAMOND_BOOTS),
        new Blueprint(Act.SUIT, 200, Items.DIAMOND, ".#. .#. .|.", Items.DIAMOND_SWORD),
        new Blueprint(Act.DEEP, 175, Items.DIAMOND, "### .|. .|.", Items.DIAMOND_PICKAXE)
    );
    public static final List<DyeColor> COLORS = List.of(DyeColor.RED, DyeColor.YELLOW, DyeColor.LIME,
        DyeColor.LIGHT_BLUE, DyeColor.PINK, DyeColor.ORANGE, DyeColor.PURPLE, DyeColor.WHITE);
    public static final List<Item> BEDS = List.of(Items.RED_BED, Items.YELLOW_BED, Items.LIME_BED,
        Items.LIGHT_BLUE_BED, Items.PINK_BED, Items.ORANGE_BED, Items.PURPLE_BED, Items.WHITE_BED);
    public static final List<Item> WOOL = List.of(Items.RED_WOOL, Items.YELLOW_WOOL, Items.LIME_WOOL,
        Items.LIGHT_BLUE_WOOL, Items.PINK_WOOL, Items.ORANGE_WOOL, Items.PURPLE_WOOL, Items.WHITE_WOOL);

    public Item slot(int i) {
        return switch (mask.charAt(i + i / 3)) {
            case '#' -> ingredient;
            case '|' -> Items.STICK;
            default -> Items.AIR;
        };
    }

    public void craft(Map<Item, Integer> stock) {
        for (int i = 0; i < 9; i++) {
            var item = slot(i);
            if (item != Items.AIR) spend(stock, item, 1);
        }
        stock.merge(result, 1, Integer::sum);
    }

    static void spend(Map<Item, Integer> stock, Item item, int n) {
        if (stock.getOrDefault(item, 0) < n) throw new IllegalStateException("Missing " + item);
        stock.put(item, stock.get(item) - n);
    }
}
