package gg.saki.kiban.scoreboard.thread;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.scoreboard.Scoreboard;
import gg.saki.kiban.scoreboard.ScoreboardModule;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ScoreboardThread extends Thread {

    private long interval = 100L;

    public ScoreboardThread() {
        super("Kiban - Scoreboard Thread");
        this.setDaemon(true);
    }

    @Override
    public void run() {

        while (true) {

            if (Kiban.getInstance().getModule(ScoreboardModule.class).getAdapter() != null && Kiban.getInstance().isAlive()) {

                if (this.interval != Kiban.getInstance().getModule(ScoreboardModule.class).getAdapter().getUpdateInterval()) {
                    this.interval = Kiban.getInstance().getModule(ScoreboardModule.class).getAdapter().getUpdateInterval();
                }

                for (Player player : Bukkit.getServer().getOnlinePlayers()) {

                    Scoreboard scoreboard = Kiban.getInstance().getModule(ScoreboardModule.class).getScoreboardById(player.getUniqueId());

                    if (scoreboard == null) {
                        continue;
                    }

                    try {
                        scoreboard.update(player);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        Kiban.getInstance().getModule(ScoreboardModule.class).destroy(player);
                    }

                }

            }

            try {
                sleep(this.interval);
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }

        }

    }

}
