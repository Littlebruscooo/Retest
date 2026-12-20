package com.demake.soulbound.client;

import com.demake.soulbound.battle.BattleGui;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Typing /soulbattle in chat starts a test encounter. */
public class BattleTrigger {
    @SubscribeEvent
    public void onChat(ClientChatEvent event) {
        if (event.getMessage().trim().equalsIgnoreCase("/soulbattle")) {
            event.setCanceled(true);
            Minecraft.getMinecraft().displayGuiScreen(new BattleGui("Zombie", 70, 300));
        }
    }
}
