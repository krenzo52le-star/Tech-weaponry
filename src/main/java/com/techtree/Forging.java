package com.techtree;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Anvil: a hot blank is forged around a stick (the mandrel) into a barrel. */
@Mod.EventBusSubscriber(modid = TechTree.ID)
public class Forging {
    @SubscribeEvent
    public static void anvil(AnvilUpdateEvent e) {
        if (e.getLeft().getItem() == TechTree.HOT_BARREL_BLANK && e.getRight().getItem() == Items.STICK) {
            e.setOutput(new ItemStack(TechTree.BARREL));
            e.setCost(1);
            e.setMaterialCost(1);
        }
    }
}
