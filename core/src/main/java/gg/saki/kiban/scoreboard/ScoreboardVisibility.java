package gg.saki.kiban.scoreboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author ROH0N
 */
@Getter
@AllArgsConstructor
public enum ScoreboardVisibility {

    ALWAYS("always", 0),
    NEVER("never", 1),
    HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
    HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

    private final String e;
    private final int f;
}
