package gg.saki.kiban.scoreboard.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.score.ScoreFormat;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerScoreboardObjective;
import gg.saki.kiban.scoreboard.Scoreboard;

/**
 * @author ROH0N
 */
public class BlankScorePacketListener extends PacketListenerAbstract {

    public BlankScorePacketListener() {
        super(PacketListenerPriority.NORMAL);
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacketType() != PacketType.Play.Server.SCOREBOARD_OBJECTIVE) {
            return;
        }

        WrapperPlayServerScoreboardObjective packet = new WrapperPlayServerScoreboardObjective(event);

        if (packet.getMode() == WrapperPlayServerScoreboardObjective.ObjectiveMode.REMOVE || !Scoreboard.OBJECTIVE.equals(packet.getName())) {
            return;
        }

        packet.setScoreFormat(ScoreFormat.blankScore());
        event.markForReEncode(true);
    }
}
