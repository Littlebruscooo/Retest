package com.demake.soulbound.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Adds a "Soulbound" entry to the pause menu that opens the stats screen. */
public class PauseMenuHook {

    public static final int BUTTON_ID = 9310;

    @SubscribeEvent
    public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.getGui() instanceof GuiIngameMenu) {
            GuiScreen gui = event.getGui();
            event.getButtonList().add(new GuiButton(BUTTON_ID, gui.width / 2 - 100, 10, 200, 20, "Soulbound"));
        }
    }

    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (event.getGui() instanceof GuiIngameMenu && event.getButton().id == BUTTON_ID) {
            event.setCanceled(true);
            Minecraft.getMinecraft().displayGuiScreen(new SoulboundStatsGui(event.getGui()));
        }
    }
}
