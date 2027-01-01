package com.github.ae2neichain.client;

import static org.junit.Assert.assertEquals;

import static org.junit.Assert.assertTrue;

import java.util.concurrent.CompletableFuture;

import org.junit.Test;

import com.github.ae2neichain.network.PacketChainCraftResult;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

public class ChainSessionTest {

    @Test
    public void ignoresLateRepliesWithoutNee() throws Exception {
        new OverlayHandlerInstaller().getClass().getDeclaredMethods();
        final ClientProxy proxy = new ClientProxy();
        final PacketChainCraftResult reply = new PacketChainCraftResult(1, 2, "", 3, 1);
        final CompletableFuture<PacketChainCraftResult> future = new CompletableFuture<>();
        ClientState.RESULTS.put(1, future);
        try {
            proxy.onCraftResult(reply);
            assertEquals(reply, future.getNow(null));
        } finally {
            ClientState.RESULTS.remove(1);
        }
        proxy.onCraftResult(reply);
        assertTrue(ClientState.RESULTS.isEmpty());
    }

    @Test
    public void readsDropCountAndLegacyReplies() {
        final ByteBuf buf = Unpooled.buffer();
        try {
            new PacketChainCraftResult(7, 2, "", 3, 1).toBytes(buf);
            final PacketChainCraftResult reply = new PacketChainCraftResult();
            reply.fromBytes(buf.slice(0, buf.readableBytes() - 4));
            assertEquals(0, reply.dropped);
            reply.fromBytes(buf);
            assertEquals(3, reply.toPlayer);
            assertEquals(1, reply.dropped);
        } finally {
            buf.release();
        }
    }

    @Test
    public void reportsActualDestinations() {
        assertEquals("中间产物 → 背包 3，地面 1", ChainSession.destination(false, 4, 3, 1));
        assertEquals("最终产物 → 背包 2，ME 5，地面 1", ChainSession.destination(true, 8, 2, 1));
    }

    @Test
    public void translatesErrors() {
        assertEquals("材料不足", ChainSession.describeError("missing ingredients"));
        assertEquals("单次请求已限制为 64 次", ChainSession.describeError("request capped at 64"));
        assertEquals("unknown", ChainSession.describeError("unknown"));
    }
}
