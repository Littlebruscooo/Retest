package com.demake.soulbound.proxy;

import com.demake.soulbound.server.ServerEvents;
import net.minecraftforge.common.MinecraftForge;

/** Shared setup: server-side battle triggers run on both sides. */
public class CommonProxy {
    public void init() {
        MinecraftForge.EVENT_BUS.register(new ServerEvents());
    }
}
