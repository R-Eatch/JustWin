package dev.justwin;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Only the travelling factory draws from this stock. The player's inventory is never debited. */
final class Workshop {
    final Map<Item, Integer> stock = new HashMap<>();

    private void deposit(Item item, int n) { stock.merge(item, n, Integer::sum); }
    void take(Item item, int n) { Blueprint.spend(stock, item, n); }

    Item run(Act act, int t) {
        switch (act) {
            case TREE -> {
                if (t == 136) deposit(Items.OAK_LOG, 10);
                if (t == 160) {
                    take(Items.OAK_LOG, 10);
                    deposit(Items.OAK_PLANKS, 40);
                }
                if (t == 203) {
                    take(Items.OAK_PLANKS, 10);
                    deposit(Items.CRAFTING_TABLE, 1);
                    deposit(Items.STICK, 12);
                }
            }
            case VILLAGE -> {
                if(t==150) deposit(Items.BREAD,16);
            }
            case MINE -> {
                if (t == 74) deposit(Items.COBBLESTONE, 6);
                if (t == 154) deposit(Items.COAL, 8);
            }
            case PILLAR -> { if(t==12 || t==27 || t==42) take(Items.COBBLESTONE,1); }
            case DEEP -> {
                if (t == 145) {
                    take(Items.COAL, 8);
                    deposit(Items.IRON_INGOT, 4);
                    deposit(Items.GOLD_INGOT, 12);
                    deposit(Items.LAPIS_LAZULI, 15);
                    deposit(Items.REDSTONE, 8);
                    deposit(Items.DIAMOND, 3);
                }
                if (t == 268) deposit(Items.OBSIDIAN, 4);
            }
            case SEAM -> { if(t==146) deposit(Items.DIAMOND,28); }
            case ENCHANT -> {
                if (t == 5) {
                    deposit(Items.BOOK, 1);
                }
                if (t == 27) {
                    take(Items.OBSIDIAN, 4);
                    take(Items.BOOK, 1);
                    take(Items.DIAMOND, 2);
                    deposit(Items.ENCHANTING_TABLE, 1);
                }
                if (t == 115) take(Items.LAPIS_LAZULI, 15);
            }
            case GATE -> {
                if (t>=38 && t<=142 && (t-38)%8==0) deposit(Items.OBSIDIAN,1);
                if (t==157) take(Items.OBSIDIAN,14);
            }
            case NETHER -> {
                if (t == 76) {
                    take(Items.GOLD_INGOT, 12);
                    deposit(Items.ENDER_PEARL, 12);
                    deposit(Items.SPLASH_POTION,2);
                }
                if(t==117 || t==149) take(Items.SPLASH_POTION,1);
                if((t>=205 && t<=325 && (t-205)%12==0) || t==369) deposit(Items.BLAZE_ROD,1);
                if (t == 391) {
                    take(Items.BLAZE_ROD, 6);
                    take(Items.ENDER_PEARL, 12);
                    deposit(Items.ENDER_EYE, 12);
                }
            }
            case WOOL -> {
                if (t == 40) {
                    take(Items.IRON_INGOT, 4);
                    take(Items.REDSTONE, 8);
                }
                if (t >= 90 && t < 170 && t % 10 == 0) {
                    int i = (t - 90) / 10;
                    deposit(Blueprint.WOOL.get(i), 3);
                    makeBed(i);
                }
            }
            case ROOM -> { if (t >= 30 && t < 114 && (t - 30) % 7 == 0) take(Items.ENDER_EYE, 1); }
            default -> {}
        }
        for (Blueprint job : Blueprint.JOBS) {
            if (job.act() == act && job.at() + 32 == t) job.craft(stock);
            if (act == Act.ENCHANT && job.act() == Act.SUIT && 156 + job.at()/5 == t) {
                take(job.result(), 1);
                return job.result();
            }
        }
        return null;
    }

    /** Pool three ingots for the pick. Supply any shortfall if a world disables mob loot. */
    int collectIron(int drops) {
        deposit(Items.IRON_INGOT,3);
        return Math.max(0,drops-3);
    }

    private void makeBed(int index) {
        take(Blueprint.WOOL.get(index), 3);
        take(Items.OAK_PLANKS, 3);
        deposit(Blueprint.BEDS.get(index), 1);
    }

    Item loadBed(int count) {
        int i = count % 8;
        if (count >= 8) {
            deposit(Items.OAK_PLANKS, 3);
            deposit(Blueprint.WOOL.get(i), 3);
            makeBed(i);
        }
        var item = Blueprint.BEDS.get(i);
        take(item, 1);
        return item;
    }
}
