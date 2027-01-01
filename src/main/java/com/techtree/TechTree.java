package com.techtree;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;

@Mod(modid = TechTree.ID, name = "TechTree", version = "0.2")
@Mod.EventBusSubscriber(modid = TechTree.ID)
public class TechTree {
    public static final String ID = "techtree";
    public static final CreativeTabs TAB = new TechTreeTab();
    public static final Item SULFUR = new Item().setRegistryName(ID, "sulfur").setTranslationKey(ID + ".sulfur")
            .setCreativeTab(TAB);
    public static final Item MUSKET = new ItemMusket().setRegistryName(ID, "charleville_1717")
            .setTranslationKey(ID + ".charleville_1717").setMaxStackSize(1).setCreativeTab(TAB);
    public static final Block SULFUR_ORE = new BlockSulfurOre();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        GameRegistry.registerWorldGenerator(new SulfurGenerator(), 0);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        if (e.getSide().isClient()) TechTreeKeys.register();
    }

    @SubscribeEvent
    public static void blocks(RegistryEvent.Register<Block> e) {
        e.getRegistry().register(SULFUR_ORE);
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> e) {
        e.getRegistry().registerAll(SULFUR, MUSKET,
                new ItemBlock(SULFUR_ORE).setRegistryName(SULFUR_ORE.getRegistryName()));
        OreDictionary.registerOre("dustSulfur", SULFUR);
        OreDictionary.registerOre("oreSulfur", SULFUR_ORE);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void models(ModelRegistryEvent e) {
        model(SULFUR);
        model(MUSKET);
        model(Item.getItemFromBlock(SULFUR_ORE));
    }

    @SideOnly(Side.CLIENT)
    private static void model(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
