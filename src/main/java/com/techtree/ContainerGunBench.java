package com.techtree;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Four part slots and the assembled weapon. Like a crafting table it keeps nothing after closing. */
public class ContainerGunBench extends Container {
    private final World world;
    private final EntityPlayer owner;
    private final BlockPos pos;
    private final InventoryCraftResult result = new InventoryCraftResult();
    private final InventoryBasic parts = new InventoryBasic("gun_bench", false, 5) {
        @Override
        public void markDirty() {
            super.markDirty();
            update();
        }
    };

    private static boolean fits(int slot, Item item) {
        switch (slot) {
            case 0: return item == TechTree.BARREL || item == TechTree.SHORT_BARREL || item == TechTree.RIFLED_BARREL;
            case 1: return item == TechTree.STOCK || item == TechTree.PISTOL_GRIP || item == TechTree.RIFLE_STOCK;
            case 2: return item == TechTree.FLINTLOCK || item == TechTree.PERCUSSION_LOCK;
            case 3: return item == TechTree.FURNITURE || item == TechTree.BRASS_FURNITURE;
            default: return item == TechTree.RIFLE_SIGHT;
        }
    }

    /** Which gun the parts in the slots make: 0 musket, 1 pistol, 2 Baker rifle, -1 nothing. */
    static int gun(Item barrel, Item wood, Item lock, Item fittings, Item sight) {
        if (lock == TechTree.PERCUSSION_LOCK) {
            return barrel == TechTree.RIFLED_BARREL && wood == TechTree.STOCK && fittings == TechTree.FURNITURE
                    && sight == TechTree.RIFLE_SIGHT ? 3 : -1;
        }
        if (lock != TechTree.FLINTLOCK) return -1;
        if (barrel == TechTree.BARREL && wood == TechTree.STOCK && fittings == TechTree.FURNITURE
                && sight == Items.AIR) return 0;
        if (barrel == TechTree.SHORT_BARREL && wood == TechTree.PISTOL_GRIP && fittings == TechTree.FURNITURE
                && sight == Items.AIR) return 1;
        if (barrel == TechTree.RIFLED_BARREL && wood == TechTree.RIFLE_STOCK && fittings == TechTree.BRASS_FURNITURE
                && sight == TechTree.RIFLE_SIGHT) return 2;
        return -1;
    }

    public ContainerGunBench(InventoryPlayer inventory, World world, BlockPos pos) {
        this.world = world;
        this.owner = inventory.player;
        this.pos = pos;
        for (int i = 0; i < 5; i++) {
            final int index = i;
            addSlotToContainer(new Slot(parts, i, 14 + i * 20, 35) {
                @Override
                public boolean isItemValid(ItemStack stack) {
                    return fits(index, stack.getItem());
                }
            });
        }
        addSlotToContainer(new Slot(result, 0, 140, 35) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public ItemStack onTake(EntityPlayer player, ItemStack stack) {
                for (int i = 0; i < 5; i++) parts.decrStackSize(i, 1);
                return stack;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) addSlotToContainer(new Slot(inventory, col, 8 + col * 18, 142));
    }

    private void update() {
        if (world.isRemote) return; // the server decides and sends the result
        int gun = gun(parts.getStackInSlot(0).getItem(), parts.getStackInSlot(1).getItem(),
                parts.getStackInSlot(2).getItem(), parts.getStackInSlot(3).getItem(), parts.getStackInSlot(4).getItem());
        ItemStack out = ItemStack.EMPTY;
        if (gun >= 0 && (owner.capabilities.isCreativeMode || Research.has(owner, gun))) {
            Item[] guns = {TechTree.MUSKET, TechTree.PISTOL, TechTree.BAKER, TechTree.MINIE};
            out = new ItemStack(guns[gun]);
        }
        result.setInventorySlotContents(0, out);
        detectAndSendChanges();
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!world.isRemote) clearContainer(player, world, (IInventory) parts);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return world.getBlockState(pos).getBlock() == TechTree.GUN_BENCH
                && player.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return ItemStack.EMPTY;
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (index < 6) {
            if (!mergeItemStack(stack, 6, 42, index == 5)) return ItemStack.EMPTY;
        } else if (!mergeItemStack(stack, 0, 5, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }
}
