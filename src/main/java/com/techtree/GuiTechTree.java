package com.techtree;

import java.io.IOException;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiTechTree extends GuiScreen {
    private static final String[] NAMES = {"СССР", "Европа", "Америка"};
    private static final String[] CODES = {"su", "eu", "us"};
    private static final int COLS = 3, ROWS = 6, COL_W = 120, ROW = 50;
    private static final int NODE_X = 20, NODE_Y = 10, NODE_W = 100, NODE_H = 32;
    private static final String[] STEPS = {"Печь", "Пули", "Порох", "Патрон"};

    private int nation = 1;
    private boolean selected = true, dragging;
    private float zoom = 1F, panX = 0, panY = 0;
    private int lastX, lastY;

    private int right() { return width - 136; }

    @Override
    public boolean doesGuiPauseGame() { return false; }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawRect(0, 0, width, height, 0xF0101A1E);
        int tw = (width - 12) / 3;
        for (int i = 0; i < 3; i++) {
            int x = 6 + i * tw;
            drawRect(x, 6, x + tw - 2, 28, i == nation ? 0xFF21433D : 0xFF1A262C);
            if (i == nation) drawRect(x, 26, x + tw - 2, 28, 0xFF8FD6C0);
            int total = 24 + 6 + fontRenderer.getStringWidth(NAMES[i]);
            int sx = x + (tw - total) / 2;
            icon("flag_" + CODES[i], sx, 9, 24, 16);
            fontRenderer.drawString(NAMES[i], sx + 30, 13, i == nation ? 0x8FD6C0 : 0xC8D0D4);
        }

        int x0 = 6, y0 = 32, x1 = right(), y1 = height - 18;
        drawRect(x0, y0, x1, y1, 0xFF162127);
        int s = new ScaledResolution(mc).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x0 * s, mc.displayHeight - y1 * s, (x1 - x0) * s, (y1 - y0) * s);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x0 + panX, y0 + panY, 0);
        GlStateManager.scale(zoom, zoom, 1);
        for (int c = 0; c < COLS; c++) {
            int x = NODE_X + c * COL_W;
            for (int r = 0; r < ROWS; r++) {
                int y = NODE_Y + r * ROW;
                if (r < ROWS - 1) arrow(x + NODE_W / 2, y + NODE_H, y + ROW);
                if (nation == 1 && c == 0 && r == 0) {
                    drawRect(x, y, x + NODE_W, y + NODE_H, selected ? 0xFF8FD6C0 : 0xFF3A5058);
                    drawRect(x + 1, y + 1, x + NODE_W - 1, y + NODE_H - 1, 0xFF21433D);
                    icon("musket_1717", x + 18, y + 3, 64, 16);
                    fontRenderer.drawString("Шарлевиль 1717", x + 8, y + 21, 0xFFFFFF);
                } else {
                    drawRect(x, y, x + NODE_W, y + NODE_H, 0xFF2C3D45);
                    drawRect(x + 1, y + 1, x + NODE_W - 1, y + NODE_H - 1, 0xFF1A262C);
                    fontRenderer.drawString("???", x + (NODE_W - fontRenderer.getStringWidth("???")) / 2, y + 12, 0x5A6C74);
                }
            }
        }
        GlStateManager.popMatrix();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        int px = right() + 4;
        drawRect(px, y0, width - 6, y1, 0xFF1A262C);
        ItemStack hover = ItemStack.EMPTY;
        if (nation == 1 && selected) {
            fontRenderer.drawSplitString("Мушкет Шарлевиль 1717", px + 6, y0 + 5, 118, 0xE0A95A);
            RenderHelper.enableGUIStandardItemLighting();
            for (int r = 0; r < 4; r++) {
                int y = y0 + 28 + r * 28;
                fontRenderer.drawString(STEPS[r], px + 6, y, 0x8A9AA0);
                ItemStack[] in = inputs(r);
                int x = px + 6;
                for (ItemStack stack : in) {
                    if (slot(stack, x, y + 9, mx, my)) hover = stack;
                    x += 18;
                }
                fontRenderer.drawString(">", x + 2, y + 14, 0x8FD6C0);
                ItemStack out = output(r);
                if (slot(out, x + 11, y + 9, mx, my)) hover = out;
            }
            RenderHelper.disableStandardItemLighting();
        } else {
            fontRenderer.drawSplitString(nation == 1 ? "Выбери технологию" : "Пока пусто",
                    px + 6, y0 + 6, 118, 0x8A9AA0);
        }
        fontRenderer.drawString("Колесо: масштаб   ЛКМ: двигать   Esc: закрыть", 8, height - 12, 0x8A9AA0);
        super.drawScreen(mx, my, pt);
        if (!hover.isEmpty()) renderToolTip(hover, mx, my);
    }

    // vertical link with an arrow head, from the bottom of one card to the top of the next
    private void arrow(int x, int top, int bottom) {
        drawRect(x - 1, top, x + 1, bottom - 3, 0xFF5F7F8A);
        drawRect(x - 3, bottom - 5, x + 3, bottom - 3, 0xFF5F7F8A);
        drawRect(x - 2, bottom - 3, x + 2, bottom - 2, 0xFF5F7F8A);
        drawRect(x - 1, bottom - 2, x + 1, bottom - 1, 0xFF5F7F8A);
    }

    private static ItemStack[] inputs(int step) {
        ItemStack charcoal = new ItemStack(Items.COAL, 1, 1);
        switch (step) {
            case 0: return new ItemStack[] {new ItemStack(TechTree.LEAD_ORE)};
            case 1: return new ItemStack[] {new ItemStack(TechTree.LEAD_INGOT)};
            case 2: return new ItemStack[] {new ItemStack(TechTree.SALTPETER), new ItemStack(TechTree.SALTPETER),
                    new ItemStack(TechTree.SULFUR), charcoal};
            default: return new ItemStack[] {new ItemStack(Items.PAPER), new ItemStack(TechTree.BLACK_POWDER),
                    new ItemStack(TechTree.LEAD_BALL)};
        }
    }

    private static ItemStack output(int step) {
        switch (step) {
            case 0: return new ItemStack(TechTree.LEAD_INGOT);
            case 1: return new ItemStack(TechTree.LEAD_BALL, 6);
            case 2: return new ItemStack(TechTree.BLACK_POWDER, 4);
            default: return new ItemStack(TechTree.CARTRIDGE);
        }
    }

    /** Draws an item slot and tells whether the mouse is over it. */
    private boolean slot(ItemStack stack, int x, int y, int mx, int my) {
        drawRect(x, y, x + 17, y + 17, 0xFF101A1E);
        itemRender.renderItemAndEffectIntoGUI(stack, x, y);
        itemRender.renderItemOverlays(fontRenderer, stack, x, y);
        return mx >= x && mx < x + 17 && my >= y && my < y + 17;
    }

    private void icon(String name, int x, int y, int w, int h) {
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.enableBlend();
        mc.getTextureManager().bindTexture(new ResourceLocation(TechTree.ID, "textures/gui/" + name + ".png"));
        drawModalRectWithCustomSizedTexture(x, y, 0, 0, w, h, w, h);
    }

    private boolean inCanvas(int x, int y) {
        return x >= 6 && x < right() && y >= 32 && y < height - 18;
    }

    @Override
    protected void mouseClicked(int x, int y, int button) throws IOException {
        super.mouseClicked(x, y, button);
        if (button != 0) return;
        int tw = (width - 12) / 3;
        if (y >= 6 && y < 28) {
            nation = MathHelper.clamp((x - 6) / tw, 0, 2);
            zoom = 1F; panX = panY = 0; selected = false;
        } else if (inCanvas(x, y)) {
            dragging = true; lastX = x; lastY = y;
            float wx = (x - 6 - panX) / zoom, wy = (y - 32 - panY) / zoom;
            if (nation == 1 && wx >= NODE_X && wx < NODE_X + NODE_W && wy >= NODE_Y && wy < NODE_Y + NODE_H) selected = true;
        }
    }

    @Override
    protected void mouseClickMove(int x, int y, int button, long time) {
        if (!dragging) return;
        panX += x - lastX; panY += y - lastY;
        lastX = x; lastY = y;
        limitPan();
    }

    @Override
    protected void mouseReleased(int x, int y, int state) {
        super.mouseReleased(x, y, state);
        dragging = false;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int x = Mouse.getEventX() * width / mc.displayWidth;
        int y = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        if (!inCanvas(x, y)) return;
        float old = zoom;
        zoom = MathHelper.clamp(zoom * (wheel > 0 ? 1.15F : 1 / 1.15F), 0.5F, 2.5F);
        // keep the point under the cursor in place
        panX = (x - 6) - (x - 6 - panX) * zoom / old;
        panY = (y - 32) - (y - 32 - panY) * zoom / old;
        limitPan();
    }

    private void limitPan() {
        panX = MathHelper.clamp(panX, -400 * zoom, 100);
        panY = MathHelper.clamp(panY, -(ROWS - 1) * ROW * zoom, 60);
    }
}
