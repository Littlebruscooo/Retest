package com.demake.soulbound.net;

import com.demake.soulbound.client.ClientBattleOpener;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Server tells the client to open a battle against a specific mob. */
public class OpenBattleMessage implements IMessage {
    public int entityId;
    public String name;
    public String registryId;
    public int level;
    public int hp;

    public OpenBattleMessage() {
    }

    public OpenBattleMessage(int entityId, String name, String registryId, int level, int hp) {
        this.entityId = entityId;
        this.name = name;
        this.registryId = registryId;
        this.level = level;
        this.hp = hp;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        name = ByteBufUtils.readUTF8String(buf);
        registryId = ByteBufUtils.readUTF8String(buf);
        level = buf.readInt();
        hp = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        ByteBufUtils.writeUTF8String(buf, name);
        ByteBufUtils.writeUTF8String(buf, registryId);
        buf.writeInt(level);
        buf.writeInt(hp);
    }

    public static class Handler implements IMessageHandler<OpenBattleMessage, IMessage> {
        @Override
        public IMessage onMessage(OpenBattleMessage message, MessageContext ctx) {
            ClientBattleOpener.open(message);
            return null;
        }
    }
}
