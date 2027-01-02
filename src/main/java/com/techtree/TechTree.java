package com.techtree;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;

@Mod(modid = TechTree.ID, name = "TechTree", version = "0.13")
@Mod.EventBusSubscriber(modid = TechTree.ID)
public class TechTree {
    public static final String ID = "techtree";
    public static final CreativeTabs TAB = new TechTreeTab();
    public static final Item SULFUR = new Item().setRegistryName(ID, "sulfur").setTranslationKey(ID + ".sulfur")
            .setCreativeTab(TAB);
    public static final Item MUSKET = new ItemMusket(14F, 0.012, 210, 18, new int[] {28, 54, 68, 108, 150, 163, 196}).setRegistryName(ID, "charleville_1717")
            .setTranslationKey(ID + ".charleville_1717").setMaxStackSize(1).setCreativeTab(TAB);
    public static final Item SALTPETER = item("saltpeter");
    public static final Item BLACK_POWDER = item("black_powder");
    public static final Item LEAD_INGOT = item("lead_ingot");
    public static final Item LEAD_BALL = item("lead_ball");
    public static final Item CARTRIDGE = item("cartridge");
    public static final Item BARREL_BLANK = item("barrel_blank");
    public static final Item HOT_BARREL_BLANK = item("hot_barrel_blank").setMaxStackSize(1);
    public static final Item BARREL = item("barrel");
    public static final Item STOCK = item("stock");
    public static final Item FLINTLOCK = item("flintlock");
    public static final Item FURNITURE = item("furniture");
    public static final Item SHORT_BARREL_BLANK = item("short_barrel_blank");
    public static final Item HOT_SHORT_BARREL_BLANK = item("hot_short_barrel_blank").setMaxStackSize(1);
    public static final Item SHORT_BARREL = item("short_barrel");
    public static final Item PISTOL_GRIP = item("pistol_grip");
    public static final Item RIFLING_TOOL = item("rifling_tool").setMaxStackSize(1).setMaxDamage(8).setFull3D();
    public static final Item RIFLED_BARREL = item("rifled_barrel");
    public static final Item RIFLE_STOCK = item("rifle_stock");
    public static final Item BRASS_FURNITURE = item("brass_furniture");
    public static final Item RIFLE_SIGHT = item("rifle_sight");
    public static final Item LEATHER_PATCH = item("leather_patch");
    public static final Item RIFLE_CARTRIDGE = item("rifle_cartridge");
    public static final Item PERCUSSION_CAP = item("percussion_cap");
    public static final Item PERCUSSION_LOCK = item("percussion_lock");
    public static final Item MINIE_BALL = item("minie_ball");
    public static final Item MINIE_CARTRIDGE = item("minie_cartridge");
    public static final Item NEEDLE_BOLT = item("needle_bolt");
    // the needle burns out with use
    public static final Item NEEDLE = item("needle").setMaxStackSize(1).setMaxDamage(24);
    public static final Item NEEDLE_CARTRIDGE = item("needle_cartridge");
    public static final Block GUN_BENCH = new BlockGunBench();

    @Mod.Instance(ID)
    public static TechTree instance;

    public static final Item PISTOL = new ItemMusket(9F, 0.035, 130, 14, new int[] {18, 34, 42, 62, 89, 99, 120})
            .setRegistryName(ID, "pistol_an13").setTranslationKey(ID + ".pistol_an13").setMaxStackSize(1)
            .setCreativeTab(TAB);
    public static final Item BAKER = new ItemMusket(16F, 0.012, 260, 18, new int[] {28, 54, 70, 114, 190, 224, 249})
            .asRifle(120, 0.0015).setRegistryName(ID, "baker_rifle").setTranslationKey(ID + ".baker_rifle")
            .setMaxStackSize(1).setCreativeTab(TAB);
    public static final Item MINIE = new ItemMusket(18F, 0.01, 180, 16, new int[] {20, 40, 54, 78, 114, 128, 174})
            .asRifle(130, 0.0012).asPercussion().setRegistryName(ID, "minie_rifle")
            .setTranslationKey(ID + ".minie_rifle").setMaxStackSize(1).setCreativeTab(TAB);
    public static final Block SULFUR_ORE = new BlockModOre("sulfur_ore", SULFUR);
    public static final Block SALTPETER_ORE = new BlockModOre("saltpeter_ore", SALTPETER);
    public static final Block LEAD_ORE = new BlockModOre("lead_ore", null);

    private static Item item(String name) {
        return new Item().setRegistryName(ID, name).setTranslationKey(ID + "." + name).setCreativeTab(TAB);
    }

    private static Block[] ores() {
        return new Block[] {SULFUR_ORE, SALTPETER_ORE, LEAD_ORE, GUN_BENCH};
    }

    private static Item[] plainItems() {
        return new Item[] {SULFUR, SALTPETER, BLACK_POWDER, LEAD_INGOT, LEAD_BALL, CARTRIDGE, BARREL_BLANK, HOT_BARREL_BLANK,
                BARREL, STOCK, FLINTLOCK, FURNITURE, SHORT_BARREL_BLANK,
                HOT_SHORT_BARREL_BLANK, SHORT_BARREL, PISTOL_GRIP, MUSKET, PISTOL, BAKER, MINIE, RIFLING_TOOL, RIFLED_BARREL,
                RIFLE_STOCK, BRASS_FURNITURE, RIFLE_SIGHT, LEATHER_PATCH, RIFLE_CARTRIDGE,
                PERCUSSION_CAP, PERCUSSION_LOCK, MINIE_BALL, MINIE_CARTRIDGE,
                NEEDLE_BOLT, NEEDLE, NEEDLE_CARTRIDGE};
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        GameRegistry.registerWorldGenerator(new OreGenerator(), 0);
        Net.register();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        if (e.getSide().isClient()) TechTreeKeys.register();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
        GameRegistry.addSmelting(BARREL_BLANK, new ItemStack(HOT_BARREL_BLANK), 0.5F);
        GameRegistry.addSmelting(SHORT_BARREL_BLANK, new ItemStack(HOT_SHORT_BARREL_BLANK), 0.4F);
        GameRegistry.addSmelting(LEAD_ORE, new ItemStack(LEAD_INGOT), 0.7F);
    }

    @SubscribeEvent
    public static void blocks(RegistryEvent.Register<Block> e) {
        e.getRegistry().registerAll(ores());
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> e) {
        e.getRegistry().registerAll(plainItems());
        for (Block ore : ores()) {
            e.getRegistry().register(new ItemBlock(ore).setRegistryName(ore.getRegistryName()));
        }
        OreDictionary.registerOre("dustSulfur", SULFUR);
        OreDictionary.registerOre("oreSulfur", SULFUR_ORE);
        OreDictionary.registerOre("dustSaltpeter", SALTPETER);
        OreDictionary.registerOre("oreSaltpeter", SALTPETER_ORE);
        OreDictionary.registerOre("ingotLead", LEAD_INGOT);
        OreDictionary.registerOre("oreLead", LEAD_ORE);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void models(ModelRegistryEvent e) {
        for (Item item : plainItems()) model(item);
        for (Block ore : ores()) model(Item.getItemFromBlock(ore));
    }

    @SideOnly(Side.CLIENT)
    private static void model(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
