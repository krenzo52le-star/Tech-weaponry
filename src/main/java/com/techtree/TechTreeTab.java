package com.techtree;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class TechTreeTab extends CreativeTabs {
    public TechTreeTab() {
        super(TechTree.ID);
    }

    @Override
    public ItemStack createIcon() {
        return new ItemStack(TechTree.MUSKET);
    }
}
