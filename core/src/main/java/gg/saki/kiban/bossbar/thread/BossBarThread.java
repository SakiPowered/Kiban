package gg.saki.kiban.bossbar.thread;

import java.util.logging.Level;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.bossbar.BossBarModule;

/**
 * @author ROH0N
 */
public class BossBarThread extends Thread {

    public BossBarThread() {
        super("Kiban - BossBar Thread");
        this.setDaemon(true);
    }

    @Override
    public void run() {

        while (true) {

            if (Kiban.getInstance().isAlive()) {
                try {
                    Kiban.getInstance().getModule(BossBarModule.class).tick();
                } catch (Exception e) {
                    Kiban.getInstance().getLogger().log(Level.SEVERE, "Failed to tick boss bars", e);
                }
            }

            try {
                sleep(100L);
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
