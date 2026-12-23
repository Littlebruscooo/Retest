package com.demake.soulbound.client;

import com.demake.soulbound.stats.PlayerStats;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

/** The Soulbound menu opened from the pause screen. Only the STATS tab is working in this demake. */
public class SoulboundStatsGui extends GuiScreen {

    private static final String[] TABS = {"STATS", "SKILLS", "PARTY", "EQUIP", "ITEMS", "SETTINGS"};
    private final GuiScreen parent;

    public SoulboundStatsGui(GuiScreen parent) {
        this.parent = parent;
    }

    private void back() {
        Minecraft.getMinecraft().displayGuiScreen(parent);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_LSHIFT) {
            back();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        // Close button, top right
        if (mouseX >= width - 30 && mouseX <= width - 10 && mouseY >= 8 && mouseY <= 28) {
            back();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        drawRect(0, 0, width, height, 0xFF050610);

        // Header: title, area level and money
        drawString(mc.fontRenderer, "STATS", 12, 14, 0xFFFFFFFF);
        String area = "AREA LV " + PlayerStats.level;
        drawString(mc.fontRenderer, area, width - 190, 14, 0xFFFFFF00);
        drawString(mc.fontRenderer, "X", width - 24, 14, 0xFFFFFFFF);

        // Tabs
        int tabW = width / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            int tx = i * tabW;
            boolean selected = i == 0;
            int color = selected ? 0xFFFFFFFF : 0xFF777788;
            int tw = mc.fontRenderer.getStringWidth(TABS[i]);
            drawString(mc.fontRenderer, TABS[i], tx + tabW / 2 - tw / 2, 42, color);
            if (selected) {
                drawRect(tx, 56, tx + tabW, 58, 0xFFFFFFFF);
            }
        }

        // Main panel with the three columns from the Soulbound stats screen
        int px = 20, py = 70, pw = width - 40, ph = height - 110;
        drawRect(px - 2, py - 2, px + pw + 2, py + ph + 2, 0xFFFFFFFF);
        drawRect(px, py, px + pw, py + ph, 0xFF000000);

        int col1 = px + 16, col2 = px + pw / 3 + 10, col3 = px + pw * 2 / 3 + 10;
        int y = py + 14;
        drawString(mc.fontRenderer, mc.player.getName().toUpperCase(), col1, y, 0xFFFFFFFF);
        String lv = "LV " + PlayerStats.level;
        drawString(mc.fontRenderer, lv, col1 + pw / 3 - 40 - mc.fontRenderer.getStringWidth(lv), y, 0xFFFFFF00);

        y += 40;
        drawString(mc.fontRenderer, "HP", col1, y, 0xFFFFFFFF);
        String hp = PlayerStats.hp + " / " + PlayerStats.maxHp;
        drawString(mc.fontRenderer, hp, col1 + pw / 3 - 40 - mc.fontRenderer.getStringWidth(hp), y, 0xFFFFFFFF);
        drawBar(col1, y + 12, pw / 3 - 40, 4, PlayerStats.hp, PlayerStats.maxHp, 0xFFFFFFFF, 0xFF550000);

        y += 34;
        drawString(mc.fontRenderer, "EXP", col1, y, 0xFFFFFFFF);
        String exp = PlayerStats.exp + " / " + PlayerStats.expToNext();
        drawString(mc.fontRenderer, exp, col1 + pw / 3 - 40 - mc.fontRenderer.getStringWidth(exp), y, 0xFFFFFFFF);
        drawBar(col1, y + 12, pw / 3 - 40, 4, PlayerStats.exp, PlayerStats.expToNext(), 0xFFFFDD33, 0xFF332200);

        // Stats column
        int sy = py + 14;
        drawString(mc.fontRenderer, "STATS", col2 + 40, sy, 0xFF9AA3C7);
        sy += 22;
        String[] names = {"Offense", "Defense", "Magic", "Vitality", "IQ", "Luck"};
        int[] values = {PlayerStats.offense, PlayerStats.defense, PlayerStats.magic,
                PlayerStats.vitality, PlayerStats.iq, PlayerStats.luck};
        for (int i = 0; i < names.length; i++) {
            drawString(mc.fontRenderer, names[i], col2, sy, 0xFFFFFFFF);
            String v = String.valueOf(values[i]);
            drawString(mc.fontRenderer, v, col2 + 120 - mc.fontRenderer.getStringWidth(v), sy, 0xFFFFFF00);
            sy += 22;
        }

        // Skills column (placeholder)
        drawString(mc.fontRenderer, "TP", col3, py + 14, 0xFF9AA3C7);
        drawString(mc.fontRenderer, "SKILLS", col3 + 60, py + 14, 0xFF9AA3C7);
        drawString(mc.fontRenderer, "No skills equipped", col3, py + 40, 0xFF777788);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawBar(int x, int y, int w, int h, int value, int max, int fill, int back) {
        drawRect(x, y, x + w, y + h, back);
        int filled = max <= 0 ? 0 : w * Math.min(value, max) / max;
        drawRect(x, y, x + filled, y + h, fill);
    }
}
