package com.techtree;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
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
    private final InventoryBasic parts = new InventoryBasic("gun_bench", false, 4) {
        @Override
        public void markDirty() {
            super.markDirty();
            update();
        }
    };

    private static boolean fits(int slot, Item item) {
        switch (slot) {
            case 0: return item == TechTree.BARREL || item == TechTree.SHORT_BARREL;
            case 1: return item == TechTree.STOCK || item == TechTree.PISTOL_GRIP;
            case 2: return item == TechTree.FLINTLOCK;
            default: return item == TechTree.FURNITURE;
        }
    }

    public ContainerGunBench(InventoryPlayer inventory, World world, BlockPos pos) {
        this.world = world;
        this.owner = inventory.player;
        this.pos = pos;
        for (int i = 0; i < 4; i++) {
            final int index = i;
            addSlotToContainer(new Slot(parts, i, 17 + i * 24, 35) {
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
                for (int i = 0; i < 4; i++) parts.decrStackSize(i, 1);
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
        Item barrel = parts.getStackInSlot(0).getItem(), wood = parts.getStackInSlot(1).getItem();
        boolean rest = parts.getStackInSlot(2).getItem() == TechTree.FLINTLOCK
                && parts.getStackInSlot(3).getItem() == TechTree.FURNITURE;
        boolean creative = owner.capabilities.isCreativeMode;
        ItemStack out = ItemStack.EMPTY;
        if (rest && barrel == TechTree.BARREL && wood == TechTree.STOCK && (creative || Research.hasMusket(owner))) {
            out = new ItemStack(TechTree.MUSKET);
        }
        if (rest && barrel == TechTree.SHORT_BARREL && wood == TechTree.PISTOL_GRIP
                && (creative || Research.hasPistol(owner))) {
            out = new ItemStack(TechTree.PISTOL);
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
        if (index < 5) {
            if (!mergeItemStack(stack, 5, 41, index == 4)) return ItemStack.EMPTY;
        } else if (!mergeItemStack(stack, 0, 4, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }
}
