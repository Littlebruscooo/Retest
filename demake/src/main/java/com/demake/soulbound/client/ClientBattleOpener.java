package com.demake.soulbound.client;

import com.demake.soulbound.battle.BattleGui;
import com.demake.soulbound.net.OpenBattleMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Opens the battle screen when the server asks. Creates a matching mob only for its model. */
@SideOnly(Side.CLIENT)
public final class ClientBattleOpener {

    private ClientBattleOpener() {
    }

    public static void open(final OpenBattleMessage msg) {
        final Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            Entity e = EntityList.createEntityByIDFromName(new ResourceLocation(msg.registryId), mc.world);
            EntityLivingBase model = e instanceof EntityLivingBase ? (EntityLivingBase) e : new EntityZombie(mc.world);
            mc.displayGuiScreen(new BattleGui(msg.entityId, msg.name, msg.level, msg.hp, model));
        });
    }
}
