package com.techtree;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;

public class GuiGunBench extends GuiContainer {
    private static final String[] LABELS = {"1", "2", "3", "4", "5"};

    public GuiGunBench(ContainerGunBench container) {
        super(container);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        GlStateManager.color(1F, 1F, 1F, 1F);
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xFF1A262C);
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + 2, 0xFF8FD6C0);
        for (net.minecraft.inventory.Slot slot : inventorySlots.inventorySlots) {
            int x = guiLeft + slot.xPos, y = guiTop + slot.yPos;
            drawRect(x - 1, y - 1, x + 17, y + 17, 0xFF3A5058);
            drawRect(x, y, x + 16, y + 16, 0xFF101A1E);
        }
        fontRenderer.drawString(">", guiLeft + 119, guiTop + 39, 0x8FD6C0);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mx, int my) {
        fontRenderer.drawString("Оружейный верстак", 8, 8, 0xE0A95A);
        for (int i = 0; i < 5; i++) {
            int w = fontRenderer.getStringWidth(LABELS[i]);
            fontRenderer.drawString(LABELS[i], 22 + i * 20 - w / 2, 24, 0x8A9AA0);
        }
        net.minecraft.item.Item barrel = inventorySlots.getSlot(0).getStack().getItem();
        boolean cap = inventorySlots.getSlot(2).getStack().getItem() == TechTree.PERCUSSION_LOCK;
        int gun = cap ? 3 : barrel == TechTree.RIFLED_BARREL ? 2 : barrel == TechTree.SHORT_BARREL ? 1 : 0;
        if (Net.has(gun) || mc.player.capabilities.isCreativeMode) {
            fontRenderer.drawString(gun >= 2 ? "Пятый слот: прицел" : "Ствол, дерево, замок, фурнитура", 8, 58, 0x8A9AA0);
        } else {
            fontRenderer.drawString("Не исследовано: открой древо (K)", 8, 58, 0xE06A5A);
        }
    }
}
