package com.techtree;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class Net {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(TechTree.ID);

    /** What the client knows about its own research; only used for drawing. */
    public static volatile int points;
    public static volatile boolean musket;
    public static volatile boolean pistol;

    public static void register() {
        CHANNEL.registerMessage(SyncHandler.class, Sync.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(RequestHandler.class, Request.class, 1, Side.SERVER);
    }

    public static class Sync implements IMessage {
        private int points;
        private boolean musket, pistol;

        public Sync() {
        }

        public Sync(int points, boolean musket, boolean pistol) {
            this.points = points;
            this.musket = musket;
            this.pistol = pistol;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            points = buf.readInt();
            musket = buf.readBoolean();
            pistol = buf.readBoolean();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(points);
            buf.writeBoolean(musket);
            buf.writeBoolean(pistol);
        }
    }

    public static class SyncHandler implements IMessageHandler<Sync, IMessage> {
        @Override
        public IMessage onMessage(Sync message, MessageContext ctx) {
            Net.points = message.points;
            Net.musket = message.musket;
            Net.pistol = message.pistol;
            return null;
        }
    }

    /** Client asks to research a gun; the server checks the points itself. */
    public static class Request implements IMessage {
        private boolean pistol;

        public Request() {
        }

        public Request(boolean pistol) {
            this.pistol = pistol;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            pistol = buf.readBoolean();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeBoolean(pistol);
        }
    }

    public static class RequestHandler implements IMessageHandler<Request, IMessage> {
        @Override
        public IMessage onMessage(Request message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> Research.research(player, message.pistol));
            return null;
        }
    }
}
