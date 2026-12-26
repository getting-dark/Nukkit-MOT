package cn.nukkit.network.session;

import cn.nukkit.network.protocol.DataPacket;

/** A session with packets waiting to be handled on the main thread. */
public interface InboundSession {

    /** The oldest queued packet, or null. Main thread only. */
    DataPacket peekInbound();

    /** Handles queued packets in order, within the given budget. Main thread only. */
    RakNetPlayerSession.InboundDrain serverTick(int packetBudget, long byteBudget);
}
