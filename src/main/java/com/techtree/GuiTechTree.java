package com.techtree;

import java.io.IOException;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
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
    private static final String[] PAGES = {"Мушкет", "Ствол", "Патрон"};
    private int page;

    private int nation = 1;
    private boolean dragging;
    private int selected = 1; // 0 nothing, 1 musket, 2 pistol, 3 Baker rifle, 4 Minie rifle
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
                if (nation == 1 && c == 1 && r == 0) {
                    // side branch: a horizontal link from the musket to the pistol
                    drawRect(x - COL_W + NODE_W, y + 15, x, y + 17, 0xFF5F7F8A);
                    card(x, y, selected == 2, Net.has(1));
                    flag("fr", x, y);
                    icon("pistol_an13", x + 34, y + 3, 32, 16);
                    fontRenderer.drawString("An XIII", x + 50 - fontRenderer.getStringWidth("An XIII") / 2, y + 21,
                            Net.has(1) ? 0xFFFFFF : 0x8A9AA0);
                    arrow(x + NODE_W / 2, y + NODE_H, y + ROW);
                    continue;
                }
                if (nation == 1 && c == 0 && r == 1) {
                    card(x, y, selected == 3, Net.has(2));
                    flag("gb", x, y);
                    icon("baker_rifle", x + 18, y + 3, 64, 16);
                    fontRenderer.drawString("Бейкер 1800", x + 50 - fontRenderer.getStringWidth("Бейкер 1800") / 2, y + 21,
                            Net.has(2) ? 0xFFFFFF : 0x8A9AA0);
                    arrow(x + NODE_W / 2, y + NODE_H, y + ROW);
                    continue;
                }
                if (nation == 1 && c == 0 && r == 2) {
                    card(x, y, selected == 4, Net.has(3));
                    flag("gb", x, y);
                    icon("minie_rifle", x + 18, y + 3, 64, 16);
                    fontRenderer.drawString("Минье 1851", x + 50 - fontRenderer.getStringWidth("Минье 1851") / 2, y + 21,
                            Net.has(3) ? 0xFFFFFF : 0x8A9AA0);
                    arrow(x + NODE_W / 2, y + NODE_H, y + ROW);
                    continue;
                }
                if (r < ROWS - 1) arrow(x + NODE_W / 2, y + NODE_H, y + ROW);
                if (nation == 1 && c == 0 && r == 0) {
                    card(x, y, selected == 1, Net.has(0));
                    flag("fr", x, y);
                    icon("musket_1717", x + 18, y + 3, 64, 16);
                    fontRenderer.drawString("Шарлевиль 1717", x + 8, y + 21, Net.has(0) ? 0xFFFFFF : 0x8A9AA0);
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
        if (nation == 1 && selected > 0) {
            int gun = selected - 1;
            String[] titles = {"Шарлевиль 1717", "Пистолет An XIII", "Винтовка Бейкера", "Винтовка Минье"};
            fontRenderer.drawString(titles[gun], px + 6, y0 + 5, 0xE0A95A);
            for (int i = 0; i < PAGES.length; i++) {
                int x = px + 3 + i * 42;
                drawRect(x, y0 + 16, x + 40, y0 + 28, i == page ? 0xFF21433D : 0xFF101A1E);
                fontRenderer.drawString(PAGES[i], x + 20 - fontRenderer.getStringWidth(PAGES[i]) / 2, y0 + 18,
                        i == page ? 0x8FD6C0 : 0x8A9AA0);
            }
            RenderHelper.enableGUIStandardItemLighting();
            Row[] rows = rows(page, gun);
            for (int r = 0; r < rows.length; r++) {
                int y = y0 + 31 + r * 28;
                fontRenderer.drawString(rows[r].label, px + 6, y, 0x8A9AA0);
                int x = px + 6;
                for (ItemStack stack : rows[r].in) {
                    if (slot(stack, x, y + 9, mx, my)) hover = stack;
                    x += 18;
                }
                fontRenderer.drawString(">", x + 2, y + 14, 0x8FD6C0);
                if (slot(rows[r].out, x + 11, y + 9, mx, my)) hover = rows[r].out;
            }
            if (page == 1 && gun < 2) {
                // shaped recipe of the bench itself
                ItemStack i = new ItemStack(Items.IRON_INGOT), w = new ItemStack(Blocks.PLANKS);
                ItemStack[] grid = {i, i, i, w, new ItemStack(Blocks.CRAFTING_TABLE), w, w, ItemStack.EMPTY, w};
                int top = y0 + 31 + rows.length * 28;
                fontRenderer.drawString("Верстак", px + 6, top, 0x8A9AA0);
                for (int n = 0; n < 9; n++) {
                    if (slot(grid[n], px + 6 + n % 3 * 18, top + 9 + n / 3 * 18, mx, my)) hover = grid[n];
                }
                fontRenderer.drawString(">", px + 62, top + 32, 0x8FD6C0);
                ItemStack bench = new ItemStack(TechTree.GUN_BENCH);
                if (slot(bench, px + 71, top + 27, mx, my)) hover = bench;
            }
            RenderHelper.disableStandardItemLighting();
            int cost = Research.COSTS[gun];
            boolean done = Net.has(gun);
            int before = gun == 3 ? 2 : 0;
            boolean closed = gun > 0 && !Net.has(before);
            boolean enough = !closed && Net.points >= cost;
            String label = done ? "Исследовано" : closed ? (gun == 3 ? "Сначала Бейкер" : "Сначала Шарлевиль") : "Исследовать: " + cost;
            drawRect(px + 4, y1 - 15, width - 10, y1 - 3, done ? 0xFF21433D : enough ? 0xFF2E6B5C : 0xFF2A2F33);
            fontRenderer.drawString(label, px + 65 - fontRenderer.getStringWidth(label) / 2, y1 - 13,
                    done || enough ? 0x8FD6C0 : 0x6A777D);
        } else {
            fontRenderer.drawSplitString(nation == 1 ? "Выбери технологию" : "Пока пусто",
                    px + 6, y0 + 6, 118, 0x8A9AA0);
        }
        String points = "Очки: " + Net.points;
        fontRenderer.drawString(points, width - 8 - fontRenderer.getStringWidth(points), height - 12, 0xE0A95A);
        fontRenderer.drawString("Колесо: масштаб   ЛКМ: двигать", 8, height - 12, 0x8A9AA0);
        super.drawScreen(mx, my, pt);
        if (!hover.isEmpty()) renderToolTip(hover, mx, my);
    }

    private void card(int x, int y, boolean active, boolean researched) {
        drawRect(x, y, x + NODE_W, y + NODE_H, active ? 0xFF8FD6C0 : researched ? 0xFF3A5058 : 0xFF8A6A3A);
        drawRect(x + 1, y + 1, x + NODE_W - 1, y + NODE_H - 1, 0xFF21433D);
    }

    // small flag of the country the weapon comes from, in the top left corner of its card
    private void flag(String country, int x, int y) {
        drawRect(x + 2, y + 2, x + 19, y + 14, 0xFF0B1114);
        icon("flag_" + country, x + 3, y + 3, 15, 10);
    }

    // vertical link with an arrow head, from the bottom of one card to the top of the next
    private void arrow(int x, int top, int bottom) {
        drawRect(x - 1, top, x + 1, bottom - 3, 0xFF5F7F8A);
        drawRect(x - 3, bottom - 5, x + 3, bottom - 3, 0xFF5F7F8A);
        drawRect(x - 2, bottom - 3, x + 2, bottom - 2, 0xFF5F7F8A);
        drawRect(x - 1, bottom - 2, x + 1, bottom - 1, 0xFF5F7F8A);
    }

    private static final class Row {
        final String label;
        final ItemStack out;
        final ItemStack[] in;

        Row(String label, ItemStack out, ItemStack... in) {
            this.label = label;
            this.out = out;
            this.in = in;
        }
    }

    private static ItemStack one(Item item) {
        return new ItemStack(item);
    }

    private static Row[] rows(int page, int gun) {
        boolean pistol = gun == 1;
        if (gun == 2) return rifleRows(page);
        if (gun == 3) return minieRows(page);
        ItemStack iron = new ItemStack(Items.IRON_INGOT), nugget = new ItemStack(Items.IRON_NUGGET);
        ItemStack stick = new ItemStack(Items.STICK);
        if (page == 0 && pistol) {
            return new Row[] {
                new Row("Ствол: наковальня", one(TechTree.SHORT_BARREL), one(TechTree.HOT_SHORT_BARREL_BLANK), stick),
                new Row("Рукоять (наискось)", one(TechTree.PISTOL_GRIP), new ItemStack(Blocks.PLANKS, 2, 5)),
                new Row("Замок", one(TechTree.FLINTLOCK), new ItemStack(Items.FLINT), iron,
                        new ItemStack(Items.IRON_NUGGET, 2)),
                new Row("Фурнитура", one(TechTree.FURNITURE), new ItemStack(Items.IRON_NUGGET, 2),
                        new ItemStack(Items.STICK, 2)),
                new Row("Сборка на верстаке", one(TechTree.PISTOL), one(TechTree.SHORT_BARREL),
                        one(TechTree.PISTOL_GRIP), one(TechTree.FLINTLOCK), one(TechTree.FURNITURE))};
        }
        if (page == 1 && pistol) {
            return new Row[] {
                new Row("Заготовка", one(TechTree.SHORT_BARREL_BLANK), new ItemStack(Items.IRON_INGOT, 2)),
                new Row("Печь", one(TechTree.HOT_SHORT_BARREL_BLANK), one(TechTree.SHORT_BARREL_BLANK))};
        }
        if (page == 0) {
            return new Row[] {
                new Row("Ствол: наковальня", one(TechTree.BARREL), one(TechTree.HOT_BARREL_BLANK), stick),
                new Row("Ложа", one(TechTree.STOCK), new ItemStack(Blocks.PLANKS, 4, 5)),
                new Row("Замок", one(TechTree.FLINTLOCK), new ItemStack(Items.FLINT), iron,
                        new ItemStack(Items.IRON_NUGGET, 2)),
                new Row("Фурнитура", one(TechTree.FURNITURE), new ItemStack(Items.IRON_NUGGET, 2),
                        new ItemStack(Items.STICK, 2)),
                new Row("Сборка на верстаке", one(TechTree.MUSKET), one(TechTree.BARREL), one(TechTree.STOCK),
                        one(TechTree.FLINTLOCK), one(TechTree.FURNITURE))};
        }
        if (page == 1) {
            return new Row[] {
                new Row("Заготовка", one(TechTree.BARREL_BLANK), new ItemStack(Items.IRON_INGOT, 3)),
                new Row("Печь", one(TechTree.HOT_BARREL_BLANK), one(TechTree.BARREL_BLANK))};
        }
        return new Row[] {
            new Row("Печь", one(TechTree.LEAD_INGOT), new ItemStack(TechTree.LEAD_ORE)),
            new Row("Пули", new ItemStack(TechTree.LEAD_BALL, 6), one(TechTree.LEAD_INGOT)),
            new Row("Порох", new ItemStack(TechTree.BLACK_POWDER, 4), one(TechTree.SALTPETER), one(TechTree.SALTPETER),
                    one(TechTree.SULFUR), new ItemStack(Items.COAL, 1, 1)),
            new Row("Патрон", one(TechTree.CARTRIDGE), new ItemStack(Items.PAPER), one(TechTree.BLACK_POWDER),
                    one(TechTree.LEAD_BALL))};
    }

    private static Row[] rifleRows(int page) {
        ItemStack iron = new ItemStack(Items.IRON_INGOT), nugget = new ItemStack(Items.IRON_NUGGET);
        if (page == 0) {
            return new Row[] {
                new Row("Ствол: наковальня", one(TechTree.RIFLED_BARREL), one(TechTree.BARREL),
                        one(TechTree.RIFLING_TOOL)),
                new Row("Ложа", one(TechTree.RIFLE_STOCK), new ItemStack(Blocks.PLANKS, 4, 5),
                        new ItemStack(Items.LEATHER)),
                new Row("Замок", one(TechTree.FLINTLOCK), new ItemStack(Items.FLINT), iron,
                        new ItemStack(Items.IRON_NUGGET, 2)),
                new Row("Латунь", one(TechTree.BRASS_FURNITURE), new ItemStack(Items.GOLD_NUGGET, 2),
                        new ItemStack(Items.IRON_NUGGET, 2))};
        }
        if (page == 1) {
            return new Row[] {
                new Row("Нарезчик", one(TechTree.RIFLING_TOOL), iron, new ItemStack(Items.IRON_NUGGET, 2),
                        new ItemStack(Items.STICK)),
                new Row("Прицел", one(TechTree.RIFLE_SIGHT), nugget, nugget),
                new Row("Сборка на верстаке", one(TechTree.BAKER), one(TechTree.RIFLED_BARREL),
                        one(TechTree.RIFLE_STOCK), one(TechTree.FLINTLOCK), one(TechTree.BRASS_FURNITURE),
                        one(TechTree.RIFLE_SIGHT))};
        }
        return new Row[] {
            new Row("Пули", new ItemStack(TechTree.LEAD_BALL, 6), one(TechTree.LEAD_INGOT)),
            new Row("Порох", new ItemStack(TechTree.BLACK_POWDER, 4), one(TechTree.SALTPETER), one(TechTree.SALTPETER),
                    one(TechTree.SULFUR), new ItemStack(Items.COAL, 1, 1)),
            new Row("Патрон", one(TechTree.CARTRIDGE), new ItemStack(Items.PAPER), one(TechTree.BLACK_POWDER),
                    one(TechTree.LEAD_BALL)),
            new Row("Пластырь", new ItemStack(TechTree.LEATHER_PATCH, 8), new ItemStack(Items.LEATHER)),
            new Row("Винтовочный патрон", one(TechTree.RIFLE_CARTRIDGE), one(TechTree.CARTRIDGE),
                    one(TechTree.LEATHER_PATCH))};
    }

    private static Row[] minieRows(int page) {
        ItemStack iron = new ItemStack(Items.IRON_INGOT), nugget = new ItemStack(Items.IRON_NUGGET);
        if (page == 0) {
            return new Row[] {
                new Row("Ствол: наковальня", one(TechTree.RIFLED_BARREL), one(TechTree.BARREL),
                        one(TechTree.RIFLING_TOOL)),
                new Row("Ложа", one(TechTree.STOCK), new ItemStack(Blocks.PLANKS, 4, 5)),
                new Row("Капсюльный замок", one(TechTree.PERCUSSION_LOCK), one(TechTree.FLINTLOCK), iron),
                new Row("Фурнитура", one(TechTree.FURNITURE), new ItemStack(Items.IRON_NUGGET, 2),
                        new ItemStack(Items.STICK, 2))};
        }
        if (page == 1) {
            return new Row[] {
                new Row("Прицел", one(TechTree.RIFLE_SIGHT), nugget, nugget),
                new Row("Замок кремнёвый", one(TechTree.FLINTLOCK), new ItemStack(Items.FLINT), iron,
                        new ItemStack(Items.IRON_NUGGET, 2)),
                new Row("Сборка на верстаке", one(TechTree.MINIE), one(TechTree.RIFLED_BARREL), one(TechTree.STOCK),
                        one(TechTree.PERCUSSION_LOCK), one(TechTree.FURNITURE), one(TechTree.RIFLE_SIGHT))};
        }
        return new Row[] {
            new Row("Капсюли", new ItemStack(TechTree.PERCUSSION_CAP, 8), nugget, one(TechTree.BLACK_POWDER)),
            new Row("Пули Минье", new ItemStack(TechTree.MINIE_BALL, 6), one(TechTree.LEAD_INGOT),
                    one(TechTree.LEAD_INGOT)),
            new Row("Порох", new ItemStack(TechTree.BLACK_POWDER, 4), one(TechTree.SALTPETER), one(TechTree.SALTPETER),
                    one(TechTree.SULFUR), new ItemStack(Items.COAL, 1, 1)),
            new Row("Патрон Минье", one(TechTree.MINIE_CARTRIDGE), new ItemStack(Items.PAPER),
                    one(TechTree.BLACK_POWDER), one(TechTree.MINIE_BALL), one(TechTree.PERCUSSION_CAP))};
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
        int px = right() + 4;
        if (nation == 1 && selected > 0 && x >= px + 4 && x < width - 10 && y >= height - 33 && y < height - 21) {
            Net.CHANNEL.sendToServer(new Net.Request(selected - 1));
        }
        if (nation == 1 && selected > 0 && y >= 48 && y < 60 && x >= px + 3 && x < px + 129) {
            page = (x - px - 3) / 42;
        }
        int tw = (width - 12) / 3;
        if (y >= 6 && y < 28) {
            nation = MathHelper.clamp((x - 6) / tw, 0, 2);
            zoom = 1F; panX = panY = 0; selected = 0;
        } else if (inCanvas(x, y)) {
            dragging = true; lastX = x; lastY = y;
            float wx = (x - 6 - panX) / zoom, wy = (y - 32 - panY) / zoom;
            if (nation == 1 && wx >= NODE_X && wx < NODE_X + NODE_W && wy >= NODE_Y && wy < NODE_Y + NODE_H) selected = 1;
            if (nation == 1 && wx >= NODE_X + COL_W && wx < NODE_X + COL_W + NODE_W
                    && wy >= NODE_Y && wy < NODE_Y + NODE_H) selected = 2;
            if (nation == 1 && wx >= NODE_X && wx < NODE_X + NODE_W
                    && wy >= NODE_Y + ROW && wy < NODE_Y + ROW + NODE_H) selected = 3;
            if (nation == 1 && wx >= NODE_X && wx < NODE_X + NODE_W
                    && wy >= NODE_Y + 2 * ROW && wy < NODE_Y + 2 * ROW + NODE_H) selected = 4;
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
