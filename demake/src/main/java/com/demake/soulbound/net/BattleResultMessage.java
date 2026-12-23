package com.demake.soulbound.net;

import com.demake.soulbound.server.ServerEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Client tells the server how a battle ended: VICTORY, SPARED, or DEFEAT. */
public class BattleResultMessage implements IMessage {
    public int entityId;
    public String outcome;

    public BattleResultMessage() {
    }

    public BattleResultMessage(int entityId, String outcome) {
        this.entityId = entityId;
        this.outcome = outcome;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        outcome = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        ByteBufUtils.writeUTF8String(buf, outcome);
    }

    public static class Handler implements IMessageHandler<BattleResultMessage, IMessage> {
        @Override
        public IMessage onMessage(final BattleResultMessage message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServer().addScheduledTask(() -> ServerEvents.finishBattle(player, message.entityId, message.outcome));
            return null;
        }
    }
}
