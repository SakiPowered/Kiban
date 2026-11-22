# Tablist

The tablist is a 4 × 20 grid, with columns (`x`) 0–3 and rows (`y`) 0–19.

```java
TabModule tab = Kiban.getInstance().getModule(TabModule.class);

tab.setAdapter(new TabAdapter() {
    @Override
    public Table<Integer, Integer, TabSlot> getSlots(Player player) {
        Table<Integer, Integer, TabSlot> slots = HashBasedTable.create();

        slots.put(1, 0, new TabSlot("<gold><b>SAKI").skin(TabSkins.YELLOW));
        slots.put(0, 2, new TabSlot(player.getName()).skin(player).ping(player.getPing()));

        return slots;
    }

    @Override
    public List<String> getHeader(Player player) {
        return List.of("<gold><b>Saki Network");
    }

    @Override
    public List<String> getFooter(Player player) {
        return List.of("<gray>saki.gg");
    }
});
```
