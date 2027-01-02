package com.techtree;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.event.entity.player.AnvilRepairEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

/** Personal research points. Kept in the persisted player data, so death does not reset them. */
@Mod.EventBusSubscriber(modid = TechTree.ID)
public class Research {
    public static final int[] COSTS = {50, 40, 150, 250};
    public static final String[] KEYS = {"musket", "pistol", "baker", "minie"};
    private static final int FIRST_TIME_BONUS = 10;

    private static NBTTagCompound data(EntityPlayer player) {
        NBTTagCompound root = player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        root.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
        NBTTagCompound data = persisted.getCompoundTag(TechTree.ID);
        persisted.setTag(TechTree.ID, data);
        return data;
    }

    public static boolean has(EntityPlayer player, int gun) {
        return data(player).getBoolean(KEYS[gun]);
    }

    public static void sync(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            NBTTagCompound data = data(player);
            int mask = 0;
            for (int i = 0; i < KEYS.length; i++) if (data.getBoolean(KEYS[i])) mask |= 1 << i;
            Net.CHANNEL.sendTo(new Net.Sync(data.getInteger("points"), mask), (EntityPlayerMP) player);
        }
    }

    public static void add(EntityPlayer player, int points) {
        if (player.world.isRemote) return;
        NBTTagCompound data = data(player);
        data.setInteger("points", data.getInteger("points") + points);
        player.sendStatusMessage(new TextComponentTranslation("msg.techtree.points", points,
                data.getInteger("points")), true);
        sync(player);
    }

    /** Called on the server when the player presses the button in the tech tree. */
    public static void research(EntityPlayer player, int gun) {
        if (gun < 0 || gun >= KEYS.length) return;
        NBTTagCompound data = data(player);
        // pistol and Baker grow out of the musket, the Minie out of the Baker
        boolean open = gun == 0 || data.getBoolean(KEYS[gun == 3 ? 2 : 0]);
        if (open && !data.getBoolean(KEYS[gun]) && data.getInteger("points") >= COSTS[gun]) {
            data.setInteger("points", data.getInteger("points") - COSTS[gun]);
            data.setBoolean(KEYS[gun], true);
        }
        sync(player);
    }

    private static int value(Item item) {
        if (item == TechTree.RIFLED_BARREL) return 8;
        if (item == TechTree.PERCUSSION_LOCK) return 5;
        if (item == TechTree.MINIE_BALL || item == TechTree.MINIE_CARTRIDGE) return 3;
        if (item == TechTree.PERCUSSION_CAP) return 1;
        if (item == TechTree.NEEDLE_BOLT) return 5;
        if (item == TechTree.NEEDLE) return 2;
        if (item == TechTree.NEEDLE_CARTRIDGE) return 3;
        if (item == TechTree.RIFLE_STOCK || item == TechTree.BRASS_FURNITURE) return 4;
        if (item == TechTree.RIFLING_TOOL || item == TechTree.RIFLE_SIGHT || item == TechTree.RIFLE_CARTRIDGE) return 2;
        if (item == TechTree.LEATHER_PATCH) return 1;
        if (item == TechTree.BARREL) return 5;
        if (item == TechTree.SHORT_BARREL) return 4;
        if (item == TechTree.SHORT_BARREL_BLANK || item == TechTree.PISTOL_GRIP) return 2;
        if (item == TechTree.HOT_SHORT_BARREL_BLANK) return 1;
        if (item == TechTree.BLACK_POWDER || item == TechTree.LEAD_BALL || item == TechTree.FLINTLOCK) return 3;
        if (item == TechTree.CARTRIDGE || item == TechTree.BARREL_BLANK || item == TechTree.STOCK
                || item == TechTree.FURNITURE) return 2;
        if (item == TechTree.LEAD_INGOT || item == TechTree.HOT_BARREL_BLANK) return 1;
        return 0;
    }

    private static void made(EntityPlayer player, ItemStack stack) {
        if (player.world.isRemote || stack.isEmpty()) return;
        int points = value(stack.getItem());
        if (points == 0) return;
        String first = "made_" + stack.getItem().getRegistryName().getPath();
        if (!data(player).getBoolean(first)) {
            data(player).setBoolean(first, true);
            points += FIRST_TIME_BONUS;
        }
        add(player, points);
    }

    private static boolean isBarrel(ItemStack stack) {
        return stack.getItem() == TechTree.BARREL || stack.getItem() == TechTree.SHORT_BARREL
                || stack.getItem() == TechTree.RIFLED_BARREL;
    }

    @SubscribeEvent
    public static void crafted(PlayerEvent.ItemCraftedEvent e) {
        made(e.player, e.crafting);
    }

    @SubscribeEvent
    public static void smelted(PlayerEvent.ItemSmeltedEvent e) {
        made(e.player, e.smelting);
    }

    @SubscribeEvent
    public static void forged(AnvilRepairEvent e) {
        // some Forge builds pass the anvil stacks in a different order, so look at both
        if (isBarrel(e.getItemResult())) made(e.getEntityPlayer(), e.getItemResult());
        else if (isBarrel(e.getItemInput())) made(e.getEntityPlayer(), e.getItemInput());
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        sync(e.player);
    }
}
