package cn.nukkit.network.session;

import cn.nukkit.network.protocol.DataPacket;

import java.util.Collection;
import java.util.PriorityQueue;

/** Handles the queued packets of all sessions, oldest receive time first. */
public final class InboundDrainer {

    private InboundDrainer() {
    }

    public static void drain(Collection<? extends InboundSession> sessions, int packetBudget, long byteBudget) {
        drain(sessions, packetBudget, byteBudget, System.nanoTime());
    }

    /** Packets received after the cutoff wait for the next tick. */
    static void drain(Collection<? extends InboundSession> sessions, int packetBudget, long byteBudget,
                      long cutoffNanos) {
        // nanoTime values are compared by difference so that overflow cannot reorder them.
        PriorityQueue<Head> heads = new PriorityQueue<>(
                (a, b) -> Long.signum(a.receivedNanos - b.receivedNanos));
        for (InboundSession session : sessions) {
            offer(heads, new Head(session), cutoffNanos);
        }

        Head head;
        while (packetBudget > 0 && byteBudget > 0L && (head = heads.poll()) != null) {
            long sessionBytes = RakNetPlayerSession.MAX_INBOUND_BYTES_PER_SERVER_TICK - head.bytes;
            RakNetPlayerSession.InboundDrain drained =
                    head.session.serverTick(1, Math.min(byteBudget, sessionBytes));
            if (drained.packets() == 0) {
                // The next packet does not fit, so the rest of this session waits.
                continue;
            }
            packetBudget -= drained.packets();
            byteBudget -= drained.bytes();
            head.packets += drained.packets();
            head.bytes += drained.bytes();
            if (head.packets < RakNetPlayerSession.MAX_INBOUND_PACKETS_PER_SERVER_TICK) {
                offer(heads, head, cutoffNanos);
            }
        }
    }

    private static void offer(PriorityQueue<Head> heads, Head head, long cutoffNanos) {
        DataPacket next = head.session.peekInbound();
        if (next != null && next.receivedNanos - cutoffNanos <= 0) {
            head.receivedNanos = next.receivedNanos;
            heads.add(head);
        }
    }

    private static final class Head {
        private final InboundSession session;
        private long receivedNanos;
        private int packets;
        private long bytes;

        private Head(InboundSession session) {
            this.session = session;
        }
    }
}
