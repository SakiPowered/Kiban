package gg.saki.kiban.util.conversation;

import gg.saki.kiban.util.bukkit.Packets;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.util.player.PlayerUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import java.util.*;
import java.util.function.Predicate;
import gg.saki.kiban.util.item.ItemType;

public class ConversationBuilder {

    private String[] text = new String[4];

    public Menu menu = null;
    public boolean async = false;
    public Predicate<String[]> predicate = null;

    public Location position;

    public ConversationBuilder withText(int slot, String text) {

        if (slot > 3) {
            return this;
        }

        this.text[slot] = text;
        return this;
    }

    public ConversationBuilder executeAsync() {
        this.async = true;
        return this;
    }

    public ConversationBuilder withFallBackMenu(Menu menu) {
        this.menu = menu;
        return this;
    }

    public ConversationBuilder onFinish(Predicate<String[]> predicate) {
        this.predicate = predicate;
        return this;
    }

    public void build(Player player) {

        if (this.predicate == null) {
            return;
        }

        if (this.menu != null) {
            player.closeInventory();
        }

        this.position = new Location(player.getWorld(), player.getLocation().getX(), 255.0, player.getLocation().getZ());

        Packets.blockChange(player, this.position,
                ItemType.firstOrThrow("OAK_SIGN", "SIGN_POST", "SIGN").material(), true);
        Packets.openSignEditor(player, this.position);

        cache.put(player.getUniqueId(), this);
        return;
    }

    public static final HashMap<UUID, ConversationBuilder> cache = new HashMap<>();
    public static final String NBT_FORMAT = "{\"text\":\"%s\"}";

}
