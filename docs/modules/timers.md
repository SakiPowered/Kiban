# Timers

Durations are in milliseconds.

```java
public class CombatTimer extends PlayerTimerType {

    @Override
    public String getId() {
        return "combat";
    }

    @Override
    public Material getIcon() {
        return Material.IRON_SWORD;
    }

    @Override
    public long getDuration() {
        return TimeUnit.SECONDS.toMillis(15);
    }

    @Override
    public String getScoreboardText() {
        return "<red>Combat";
    }

    @Override
    public int getScoreboardPriority() {
        return 1;
    }

    @Override
    public void onTimerAdd(Player player, long duration) {
        ChatUtil.send(player, "<red>You are now in combat.");
    }

    @Override
    public void onTimerRemove(Player player) {
    }

    @Override
    public void onTimerExpire(Player player) {
        ChatUtil.send(player, "<green>You are no longer in combat.");
    }
}
```

```java
TimerModule timers = Kiban.getInstance().getModule(TimerModule.class);
CombatTimer combat = new CombatTimer();

timers.register(combat, this);

timers.addTimer(player, combat);
timers.hasTimer(player, combat);
timers.getRemaining(player, combat);
timers.removeTimer(player, combat);
```
