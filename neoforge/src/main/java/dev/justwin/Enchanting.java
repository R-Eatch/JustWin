package dev.justwin;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static net.minecraft.world.item.enchantment.Enchantments.*;

public final class Enchanting {
    private Enchanting() {}

    public static ItemStack finish(Item item, RegistryAccess lookup) {
        var enchants = lookup.registryOrThrow(Registries.ENCHANTMENT);
        var stack = new ItemStack(item);
        stack.enchant(enchants.getHolderOrThrow(UNBREAKING),3);
        stack.enchant(enchants.getHolderOrThrow(MENDING),1);
        if (item==Items.DIAMOND_SWORD) {
            stack.enchant(enchants.getHolderOrThrow(SHARPNESS),5);
            stack.enchant(enchants.getHolderOrThrow(LOOTING),3);
            stack.enchant(enchants.getHolderOrThrow(FIRE_ASPECT),2);
        } else {
            stack.enchant(enchants.getHolderOrThrow(PROTECTION),4);
            if (item==Items.DIAMOND_HELMET) stack.enchant(enchants.getHolderOrThrow(RESPIRATION),3);
            if (item==Items.DIAMOND_LEGGINGS) stack.enchant(enchants.getHolderOrThrow(SWIFT_SNEAK),3);
            if (item==Items.DIAMOND_BOOTS) {
                stack.enchant(enchants.getHolderOrThrow(FEATHER_FALLING),4);
                stack.enchant(enchants.getHolderOrThrow(DEPTH_STRIDER),3);
            }
        }
        return stack;
    }
}
