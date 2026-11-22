# Boss bars

```java
BossBarModule bossBars = Kiban.getInstance().getModule(BossBarModule.class);

bossBars.addAdapter(new BossBarAdapter() {
    @Override
    public String getTitle(Player player) {
        return "<aqua>Welcome, <white>" + player.getName();
    }
});

bossBars.addAdapter(player, new CountdownBossBarAdapter(30, TimeUnit.SECONDS) {
    @Override
    public String getTitle(Player player) {
        return "<red>Match starts in <white>" + this.getTimeLeft();
    }

    @Override
    public void onFinish() {
        Bukkit.broadcastMessage("The match has started!");
    }
});
```
