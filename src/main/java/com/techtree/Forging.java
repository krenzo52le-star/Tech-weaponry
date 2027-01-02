package com.techtree;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.entity.player.AnvilRepairEvent;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Anvil: a hot blank is forged around a stick (the mandrel) into a barrel. */
@Mod.EventBusSubscriber(modid = TechTree.ID)
public class Forging {
    @SubscribeEvent
    public static void anvil(AnvilUpdateEvent e) {
        if (e.getLeft().getItem() == TechTree.BARREL && e.getRight().getItem() == TechTree.RIFLING_TOOL) {
            e.setOutput(new ItemStack(TechTree.RIFLED_BARREL));
            e.setCost(1);
            e.setMaterialCost(1);
            return;
        }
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

    /** The anvil consumes its right slot, so the rifling tool is handed back with one use less. */
    @SubscribeEvent
    public static void keepTool(AnvilRepairEvent e) {
        if (e.getEntityPlayer().world.isRemote) return;
        // Forge builds differ in the order of these three stacks, so find the tool among them
        for (ItemStack stack : new ItemStack[] {e.getItemInput(), e.getIngredientInput(), e.getItemResult()}) {
            if (stack.getItem() != TechTree.RIFLING_TOOL) continue;
            ItemStack tool = stack.copy();
            tool.setItemDamage(tool.getItemDamage() + 1);
            if (tool.getItemDamage() < tool.getMaxDamage()) {
                ItemHandlerHelper.giveItemToPlayer(e.getEntityPlayer(), tool);
            }
            return;
        }
    }
}
