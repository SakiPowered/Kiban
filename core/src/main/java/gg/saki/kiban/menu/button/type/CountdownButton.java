package gg.saki.kiban.menu.button.type;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.util.item.ItemBuilder;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import gg.saki.kiban.util.item.ItemType;

public class CountdownButton extends Button {

    private final String text;
    private final int number;
    private int dots = 1;

    private static final String OAK_WOOD_1 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzFiYzJiY2ZiMmJkMzc1OWU2YjFlODZmYzdhNzk1ODVlMTEyN2RkMzU3ZmMyMDI4OTNmOWRlMjQxYmM5ZTUzMCJ9fX0=";
    private static final String OAK_WOOD_2 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNkOWVlZWU4ODM0Njg4ODFkODM4NDhhNDZiZjMwMTI0ODVjMjNmNzU3NTNiOGZiZTg0ODczNDE0MTk4NDcifX19";
    private static final String OAK_WOOD_3 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWQ0ZWFlMTM5MzM4NjBhNmRmNWU4ZTk1NTY5M2I5NWE4YzNiMTVjMzZiOGI1ODc1MzJhYzA5OTZiYzM3ZTUifX19";
    private static final String OAK_WOOD_DOT = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzQ1NjQ4NWFhMjM2MTQzNGNiM2JlNTMxYmMxMjE2NTlmNTU1YTRhYWYyNjFkMjFhMDZkN2FmZGU1YWE2MGIyIn19fQ==";

    public CountdownButton(String text, int number) {
        this.text = text;
        this.number = number;

        Bukkit.getServer().getScheduler().runTaskTimerAsynchronously(Kiban.getInstance(), () -> {
            if (this.dots++ >= 3) {
                this.dots = 0;
            }
        }, 12L, 12L);
    }

    @Override
    public ItemStack getItem(Player player) {

        String texture;
        switch (this.number) {
            case 1:
                texture = OAK_WOOD_1;
                break;
            case 2:
                texture = OAK_WOOD_2;
                break;
            case 3:
                texture = OAK_WOOD_3;
                break;
            default:
                texture = OAK_WOOD_DOT;
                break;
        }

        ItemBuilder builder = ItemBuilder.of(ItemType.firstOrThrow("PLAYER_HEAD", "SKULL_ITEM:3")).name(this.text + StringUtils.repeat(".", this.dots));
        return builder.build();
    }

}
