package gg.saki.kiban.scoreboard.adapter.animation;

public interface ScoreboardAnimation {

    boolean isAsync();
    long getTickRate();

    void onTick();
    String getTitle();

}
