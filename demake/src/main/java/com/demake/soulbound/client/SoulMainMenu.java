package com.demake.soulbound.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiWorldSelection;
import net.minecraft.client.renderer.GlStateManager;

/** Demake title screen: purple-to-orange logo bar over a dark starfield, Soulbound-style buttons. */
public class SoulMainMenu extends GuiScreen {

    private static final int ID_SINGLE = 1, ID_MULTI = 2, ID_OPTIONS = 3, ID_QUIT = 4;
    private static final int[] BAR = {0xFF6A1FCC, 0xFF9B2FD9, 0xFFFFD21F, 0xFFFF8A1F, 0xFFE8431F};

    @Override
    public void initGui() {
        this.buttonList.clear();
        int cx = this.width / 2;
        int y = this.height / 2 - 10;
        this.buttonList.add(new GuiButton(ID_SINGLE, cx - 100, y, 200, 20, "SINGLEPLAYER"));
        this.buttonList.add(new GuiButton(ID_MULTI, cx - 100, y + 24, 200, 20, "MULTIPLAYER"));
        this.buttonList.add(new GuiButton(ID_OPTIONS, cx - 100, y + 48, 200, 20, "OPTIONS"));
        this.buttonList.add(new GuiButton(ID_QUIT, cx - 100, y + 72, 200, 20, "QUIT"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        Minecraft mc = Minecraft.getMinecraft();
        switch (button.id) {
            case ID_SINGLE: mc.displayGuiScreen(new GuiWorldSelection(this)); break;
            case ID_MULTI: mc.displayGuiScreen(new GuiMultiplayer(this)); break;
            case ID_OPTIONS: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
            case ID_QUIT: mc.shutdown(); break;
            default: break;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Dark background with a few fixed "stars"
        this.drawGradientRect(0, 0, this.width, this.height, 0xFF05060F, 0xFF0B0E22);
        for (int i = 0; i < 60; i++) {
            int sx = (i * 977) % Math.max(1, this.width);
            int sy = (i * 571) % Math.max(1, this.height / 2);
            this.drawRect(sx, sy, sx + 1, sy + 1, 0xFF8F9BD6);
        }

        // Logo: five-band purple -> yellow -> orange bar with a blocky SOULBOUND label
        int logoW = 300;
        int logoX = this.width / 2 - logoW / 2;
        int logoY = this.height / 4 - 20;
        int bandH = 8;
        for (int i = 0; i < BAR.length; i++) {
            this.drawRect(logoX, logoY + i * bandH, logoX + logoW, logoY + (i + 1) * bandH, BAR[i]);
        }
        GlStateManager.pushMatrix();
        GlStateManager.scale(3.0F, 3.0F, 1.0F);
        this.drawCenteredString(this.fontRenderer, "SOULBOUND",
                (int) ((this.width / 2) / 3.0F), (int) ((logoY + 4) / 3.0F), 0xFFFFFFFF);
        GlStateManager.popMatrix();

        super.drawScreen(mouseX, mouseY, partialTicks);

        this.drawString(this.fontRenderer, "Minecraft 1.12.2 - Soulbound Demake 0.1.0", 2,
                this.height - 10, 0xFF888888);
    }
}
