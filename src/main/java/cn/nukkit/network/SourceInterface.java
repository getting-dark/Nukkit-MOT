package cn.nukkit.network;

import cn.nukkit.Player;
import cn.nukkit.network.protocol.DataPacket;
import cn.nukkit.network.session.InboundSession;
import cn.nukkit.network.session.NetworkPlayerSession;

import java.net.InetSocketAddress;
import java.util.Collection;


/**
 * @author MagicDroidX
 * Nukkit Project
 */
public interface SourceInterface {

    @Deprecated
    default Integer putPacket(Player player, DataPacket packet) {
        player.getNetworkSession().sendPacket(packet);
        return null;
    }

    @Deprecated
    default Integer putPacket(Player player, DataPacket packet, boolean needACK) {
        player.getNetworkSession().sendPacket(packet);
        return null;
    }

    @Deprecated
    default Integer putPacket(Player player, DataPacket packet, boolean needACK, boolean immediate) {
        player.getNetworkSession().sendPacket(packet);
        return null;
    }

    NetworkPlayerSession getSession(InetSocketAddress address);

    int getNetworkLatency(Player player);

    void close(Player player);

    void close(Player player, String reason);

    void setName(String name);

    boolean process();

    /**
     * Adds the sessions whose queued packets should be handled this tick. Network handles them
     * after every interface has run process(), ordered by receive time across all interfaces.
     *
     * @return whether this interface takes part, which grants it a share of the tick budget
     */
    default boolean collectInbound(Collection<InboundSession> sessions) {
        return false;
    }

    void shutdown();

    void emergencyShutdown();
}
