package com.demake.soulbound.client;

import com.demake.soulbound.SoulboundDemake;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiWorldSelection;
import net.minecraft.util.ResourceLocation;

/** Title screen using the zip's SOULBOUND logo over the grid background. */
public class SoulMainMenu extends GuiScreen {

    private static final int ID_SINGLE = 1, ID_MULTI = 2, ID_OPTIONS = 3, ID_QUIT = 4;
    private static final ResourceLocation LOGO = new ResourceLocation(SoulboundDemake.MODID, "textures/gui/soulboundlogo_title.png");
    private static final ResourceLocation BG = new ResourceLocation(SoulboundDemake.MODID, "textures/battle/bg_grid.png");

    @Override
    public void initGui() {
        this.buttonList.clear();
        int cx = this.width / 2;
        int y = this.height / 2 + 10;
        this.buttonList.add(new GuiButton(ID_SINGLE, cx - 100, y, 200, 20, "Singleplayer"));
        this.buttonList.add(new GuiButton(ID_MULTI, cx - 100, y + 24, 200, 20, "Multiplayer"));
        this.buttonList.add(new GuiButton(ID_OPTIONS, cx - 100, y + 48, 200, 20, "Options"));
        this.buttonList.add(new GuiButton(ID_QUIT, cx - 100, y + 72, 200, 20, "Quit"));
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
        this.drawDefaultBackground();
        // Grid backdrop from the zip
        Minecraft.getMinecraft().getTextureManager().bindTexture(BG);
        Gui.drawScaledCustomSizeModalRect(0, 0, 0, 0, 640, 480, this.width, this.height, 640, 480);

        // Logo from the zip, 340px wide, aspect kept
        int logoW = 340;
        int logoH = logoW * 101 / 568;
        Minecraft.getMinecraft().getTextureManager().bindTexture(LOGO);
        Gui.drawScaledCustomSizeModalRect(this.width / 2 - logoW / 2, this.height / 4 - logoH / 2,
                0, 0, 568, 101, logoW, logoH, 568, 101);

        super.drawScreen(mouseX, mouseY, partialTicks);
        this.drawString(Minecraft.getMinecraft().fontRenderer, "Soulbound Demake 0.1.0", 2, this.height - 10, 0xFF888888);
    }
}
