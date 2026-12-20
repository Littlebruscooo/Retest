package com.demake.soulbound.proxy;

import com.demake.soulbound.client.BattleTrigger;
import com.demake.soulbound.client.MenuReplacer;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {
    @Override
    public void init() {
        MinecraftForge.EVENT_BUS.register(new MenuReplacer());
        MinecraftForge.EVENT_BUS.register(new BattleTrigger());
    }
}
