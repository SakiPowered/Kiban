package gg.saki.kiban.tab.impl;

import com.mojang.authlib.GameProfile;
import gg.saki.kiban.tab.Tab;
import gg.saki.kiban.tab.TabEntry;
import gg.saki.kiban.util.bukkit.GameProfiles;
import org.bukkit.ChatColor;
import java.util.*;

public class TabEntry17 implements TabEntry {

    private int x;
    private int y;
    private String text;
    private int ping;

    private final String name;
    private final GameProfile profile;

    public TabEntry17(
            int x,
            int y,
            String text,
            int ping
    ) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.ping = ping;
        this.name = buffers.get((this.x * Tab.LENGTH) + this.y);
        this.profile = GameProfiles.create(UUID.randomUUID(), this.name);
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public void setX(int x) {
        this.x = x;
    }

    @Override
    public int getY() {
        return y;
    }

    @Override
    public void setY(int y) {
        this.y = y;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public void setText(String text) {
        this.text = text;
    }

    @Override
    public int getPing() {
        return ping;
    }

    @Override
    public void setPing(int ping) {
        this.ping = ping;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public GameProfile getProfile() {
        return profile;
    }

    public void reset() {
        this.text = "";
        this.ping = 0;
    }

    private static final List<String> buffers = new ArrayList<>();

    static {
        for (int i = 1; i <= 15; i++) {

            String entry = ChatColor.values()[i].toString();

            buffers.add(ChatColor.RED.toString() + entry);
            buffers.add(ChatColor.BLUE.toString() + entry);
            buffers.add(ChatColor.GREEN.toString() + entry);
            buffers.add(ChatColor.DARK_RED.toString() + entry);
            buffers.add(ChatColor.DARK_BLUE.toString() + entry);
            buffers.add(ChatColor.DARK_GREEN.toString() + entry);
        }
    }
}
