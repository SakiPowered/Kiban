package gg.saki.kiban.scoreboard.adapter.animation;

/**
 * @author ROH0N
 */
public interface ScoreboardAnimation {

    boolean isAsync();
    long getTickRate();

    void onTick();
    String getTitle();

}
