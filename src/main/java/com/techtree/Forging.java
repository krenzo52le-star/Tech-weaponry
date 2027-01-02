package com.techtree;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Anvil: a hot blank is forged around a stick (the mandrel) into a barrel. */
@Mod.EventBusSubscriber(modid = TechTree.ID)
public class Forging {
    @SubscribeEvent
    public static void anvil(AnvilUpdateEvent e) {
        if (e.getRight().getItem() != Items.STICK) return;
        Item result = null;
        if (e.getLeft().getItem() == TechTree.HOT_BARREL_BLANK) result = TechTree.BARREL;
        if (e.getLeft().getItem() == TechTree.HOT_SHORT_BARREL_BLANK) result = TechTree.SHORT_BARREL;
        if (result != null) {
            e.setOutput(new ItemStack(result));
            e.setCost(1);
            e.setMaterialCost(1);
        }
    }
}
