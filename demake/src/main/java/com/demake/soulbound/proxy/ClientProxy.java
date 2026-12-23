package com.demake.soulbound.proxy;

import com.demake.soulbound.client.MenuReplacer;
import com.demake.soulbound.client.PauseMenuHook;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {
    @Override
    public void init() {
        super.init();
        MinecraftForge.EVENT_BUS.register(new MenuReplacer());
        MinecraftForge.EVENT_BUS.register(new PauseMenuHook());
    }
}
