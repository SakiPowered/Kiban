# Visibility

```java
public class VanishVisibilityAdapter implements VisibilityAdapter {

    @Override
    public boolean isAbleToSee(Player player, Player target) {
        if (Vanish.isVanished(target)) {
            return player.hasPermission("staff.seevanished");
        }

        return true;
    }
}
```

```java
VisibilityModule visibility = Kiban.getInstance().getModule(VisibilityModule.class);

visibility.addAdapter(new VanishVisibilityAdapter());
visibility.updateAll(player);
```
