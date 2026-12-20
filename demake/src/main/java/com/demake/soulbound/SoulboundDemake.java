package com.demake.soulbound;

import com.demake.soulbound.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.Mod.EventHandler;

@Mod(modid = SoulboundDemake.MODID, name = "Soulbound Demake", version = SoulboundDemake.VERSION,
        acceptedMinecraftVersions = "[1.12.2]")
public class SoulboundDemake {

    public static final String MODID = "soulbounddemake";
    public static final String VERSION = "0.1.0";

    @SidedProxy(clientSide = "com.demake.soulbound.proxy.ClientProxy",
            serverSide = "com.demake.soulbound.proxy.CommonProxy")
    public static CommonProxy proxy;

    @EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }
}
