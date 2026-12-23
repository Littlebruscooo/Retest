package com.demake.soulbound.server;

import com.demake.soulbound.SoulboundDemake;
import com.demake.soulbound.net.OpenBattleMessage;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.EntityList;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Server-side battle triggers. Hitting a hostile mob, or being hit by one, starts a battle
 * instead of doing normal damage. Runs on the server (including the integrated server), so the
 * mob's actual survival is decided here.
 */
public class ServerEvents {

    /** Players who are currently in a battle; attacks are blocked for them until it ends. */
    private static final Set<UUID> ACTIVE = new HashSet<UUID>();

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player.world.isRemote || !(player instanceof EntityPlayerMP)) {
            return;
        }
        if (!(event.getTarget() instanceof IMob) || !(event.getTarget() instanceof EntityLivingBase)) {
            return;
        }
        event.setCanceled(true);
        if (!ACTIVE.contains(player.getUniqueID())) {
            startBattle((EntityPlayerMP) player, (EntityLivingBase) event.getTarget());
        }
    }

    @SubscribeEvent
    public void onMobHitsPlayer(LivingAttackEvent event) {
        if (event.getEntityLiving().world.isRemote || !(event.getEntityLiving() instanceof EntityPlayerMP)) {
            return;
        }
        Entity source = event.getSource().getTrueSource();
        if (!(source instanceof IMob) || !(source instanceof EntityLivingBase)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();
        event.setCanceled(true);
        if (!ACTIVE.contains(player.getUniqueID())) {
            startBattle(player, (EntityLivingBase) source);
        }
    }

    private static void startBattle(EntityPlayerMP player, EntityLivingBase mob) {
        ACTIVE.add(player.getUniqueID());
        // Level and HP scale from the mob's max health so tougher mobs hit harder in battle
        int level = Math.max(1, (int) (mob.getMaxHealth() * 3.5));
        int hp = Math.max(10, (int) (mob.getMaxHealth() * 15));
        String registryId = EntityList.getKey(mob) == null ? "minecraft:zombie" : EntityList.getKey(mob).toString();
        SoulboundDemake.NET.sendTo(new OpenBattleMessage(mob.getEntityId(), mob.getName(), registryId, level, hp), player);
    }

    /** Called on the server when the client reports how the battle ended. */
    public static void finishBattle(EntityPlayerMP player, int entityId, String outcome) {
        ACTIVE.remove(player.getUniqueID());
        if ("VICTORY".equals(outcome) || "SPARED".equals(outcome)) {
            Entity mob = player.world.getEntityByID(entityId);
            if (mob != null) {
                mob.setDead();
            }
        }
    }
}
