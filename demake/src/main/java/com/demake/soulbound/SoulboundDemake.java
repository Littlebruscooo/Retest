package com.demake.soulbound;

import com.demake.soulbound.net.BattleResultMessage;
import com.demake.soulbound.net.OpenBattleMessage;
import com.demake.soulbound.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = SoulboundDemake.MODID, name = "Soulbound Demake", version = SoulboundDemake.VERSION,
        acceptedMinecraftVersions = "[1.12.2]")
public class SoulboundDemake {

    public static final String MODID = "soulbounddemake";
    public static final String VERSION = "0.1.0";

    /** Channel used for battle start (server to client) and battle result (client to server). */
    public static SimpleNetworkWrapper NET;

    @SidedProxy(clientSide = "com.demake.soulbound.proxy.ClientProxy",
            serverSide = "com.demake.soulbound.proxy.CommonProxy")
    public static CommonProxy proxy;

    @EventHandler
    public void init(FMLInitializationEvent event) {
        NET = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        NET.registerMessage(OpenBattleMessage.Handler.class, OpenBattleMessage.class, 0, Side.CLIENT);
        NET.registerMessage(BattleResultMessage.Handler.class, BattleResultMessage.class, 1, Side.SERVER);
        proxy.init();
    }
}
