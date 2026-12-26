package cn.nukkit.network.session;

import cn.nukkit.network.protocol.DataPacket;
import cn.nukkit.network.protocol.TextPacket;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InboundDrainerTest {

    private final List<Long> handled = new ArrayList<>();

    @Test
    void handlesPacketsInReceiveOrderAcrossSessions() {
        InboundDrainer.drain(List.of(session(1, 4, 5), session(2, 3, 6)), 100, 1000L, 10L);
        assertEquals(List.of(1L, 2L, 3L, 4L, 5L, 6L), handled);
    }

    @Test
    void leavesPacketsAfterTheCutoff() {
        InboundDrainer.drain(List.of(session(1, 8), session(2)), 100, 1000L, 5L);
        assertEquals(List.of(1L, 2L), handled);
    }

    @Test
    void stopsAtTheSharedBudgetOldestFirst() {
        InboundDrainer.drain(List.of(session(3, 4), session(1, 2)), 3, 1000L, 10L);
        assertEquals(List.of(1L, 2L, 3L), handled);
    }

    @Test
    void capsEachSession() {
        long[] flood = new long[RakNetPlayerSession.MAX_INBOUND_PACKETS_PER_SERVER_TICK + 1];
        for (int i = 0; i < flood.length; i++) flood[i] = i;
        InboundDrainer.drain(List.of(session(flood), session(500)), 1000, 10000L, 1000L);
        assertEquals(RakNetPlayerSession.MAX_INBOUND_PACKETS_PER_SERVER_TICK + 1, handled.size());
        assertEquals(500L, handled.get(handled.size() - 1));
    }

    private InboundSession session(long... times) {
        ArrayDeque<DataPacket> queue = new ArrayDeque<>();
        for (long time : times) {
            DataPacket packet = new TextPacket();
            packet.receivedNanos = time;
            queue.add(packet);
        }
        return new InboundSession() {
            @Override
            public DataPacket peekInbound() {
                return queue.peek();
            }

            @Override
            public RakNetPlayerSession.InboundDrain serverTick(int packetBudget, long byteBudget) {
                handled.add(queue.poll().receivedNanos);
                return new RakNetPlayerSession.InboundDrain(1, 1L);
            }
        };
    }
}
