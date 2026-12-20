package com.demake.soulbound.client;

import com.demake.soulbound.battle.BattleGui;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.monster.IMob;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Starts a battle from /soulbattle, or when the player attacks a hostile mob. */
public class BattleTrigger {

    @SubscribeEvent
    public void onChat(ClientChatEvent event) {
        if (event.getMessage().trim().equalsIgnoreCase("/soulbattle")) {
            event.setCanceled(true);
            openBattle("Zombie", 70, 300);
        }
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.getEntityPlayer() != mc.player) {
            return;
        }
        if (event.getTarget() instanceof IMob) {
            event.setCanceled(true);
            String name = event.getTarget().getName();
            openBattle(name, 70, 300);
        }
    }

    private static void openBattle(String name, int level, int hp) {
        final Minecraft mc = Minecraft.getMinecraft();
        // Chat and attack input can close or replace the current screen, so open on the next tick.
        mc.addScheduledTask(() -> mc.displayGuiScreen(new BattleGui(name, level, hp)));
    }
}
