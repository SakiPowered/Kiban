# Nametags

```java
NameTagModule nameTags = Kiban.getInstance().getModule(NameTagModule.class);

nameTags.setAdapter(new NameTagAdapter() {
    @Override
    public NameTagEntry getEntry(Player player, Player target) {
        if (target.hasPermission("rank.admin")) {
            return new NameTagEntry("admin", "<red>[Admin] ", "");
        }

        return new NameTagEntry("default", "<gray>", "", NameTagOption.SHOW_HEALTH);
    }

    @Override
    public List<String> getLunarEntry(Player player, Player target) {
        return List.of("<red>[Lunar Client]");
    }
});
```

Call `nameTags.updateAll(player)` when a nametag changes, like after a rank change.
