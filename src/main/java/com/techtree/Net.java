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
    private static volatile int researched;

    public static boolean has(int gun) {
        return (researched & 1 << gun) != 0;
    }

    public static void register() {
        CHANNEL.registerMessage(SyncHandler.class, Sync.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(RequestHandler.class, Request.class, 1, Side.SERVER);
    }

    public static class Sync implements IMessage {
        private int points, mask;

        public Sync() {
        }

        public Sync(int points, int mask) {
            this.points = points;
            this.mask = mask;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            points = buf.readInt();
            mask = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(points);
            buf.writeInt(mask);
        }
    }

    public static class SyncHandler implements IMessageHandler<Sync, IMessage> {
        @Override
        public IMessage onMessage(Sync message, MessageContext ctx) {
            Net.points = message.points;
            Net.researched = message.mask;
            return null;
        }
    }

    /** Client asks to research a gun; the server checks the points itself. */
    public static class Request implements IMessage {
        private int gun;

        public Request() {
        }

        public Request(int gun) {
            this.gun = gun;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            gun = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(gun);
        }
    }

    public static class RequestHandler implements IMessageHandler<Request, IMessage> {
        @Override
        public IMessage onMessage(Request message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> Research.research(player, message.gun));
            return null;
        }
    }
}
