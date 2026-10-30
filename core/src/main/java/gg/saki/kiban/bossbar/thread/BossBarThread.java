package gg.saki.kiban.bossbar.thread;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.bossbar.BossBarModule;

public final class BossBarThread extends Thread {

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
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            try {
                sleep(100L);
            } catch (InterruptedException ex) {
                return;
            }
        }
    }
}
