package gg.saki.kiban.nametag;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.nametag.adapter.NameTagAdapter;
import gg.saki.kiban.nametag.entry.NameTagEntry;
import gg.saki.kiban.nametag.entry.NameTagOption;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.bukkit.GameProfiles;
import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.module.nametag.Nametag;
import com.lunarclient.apollo.module.nametag.NametagModule;
import com.lunarclient.apollo.player.ApolloPlayer;
import gg.saki.kiban.util.UnicodeUtil;
import lombok.Data;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ObjectComponent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Data
public class NameTag {

    public static final int CHARACTER_LIMIT = 16;
    public static final String INVISIBILITY_TEAM_SUFFIX = "**";

    private final Scoreboard scoreboard;

    private final Set<UUID> updates = ConcurrentHashMap.newKeySet();

    private final Map<UUID, Team> teamsByPlayer = new ConcurrentHashMap<>();
    private final Map<UUID, List<String>> linesByPlayer = new ConcurrentHashMap<>();
    private final Map<String, Team> invisibilityTeams = new ConcurrentHashMap<>();

    private Objective healthObjective = null;

    private ApolloPlayer apolloPlayer = null;

    public NameTag(Player player) {
        if (player.getScoreboard() != Bukkit.getServer().getScoreboardManager().getMainScoreboard()) {
            this.scoreboard = player.getScoreboard();
        } else {
            this.scoreboard = Bukkit.getServer().getScoreboardManager().getNewScoreboard();
        }

        player.setScoreboard(this.scoreboard);
    }

    public void update(Player player) {
        NameTagAdapter adapter = Kiban.getInstance().getModule(NameTagModule.class).getAdapter();

        if (adapter == null) {
            return;
        }

        if (this.updates.isEmpty()) {
            this.reconcileHealthObjective(adapter, player);
            return;
        }

        Iterator<UUID> iterator = this.updates.iterator();

        while (iterator.hasNext()) {

            UUID uuid = iterator.next();
            Player target = Bukkit.getServer().getPlayer(uuid);

            if (target != null) {
                NameTagEntry entry = adapter.getEntry(player, target);

                Team team = this.scoreboard.getTeam(entry.getTeam());

                if (team == null) {
                    team = this.scoreboard.registerNewTeam(entry.getTeam());
                    this.applyStyling(team, entry);
                    team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
                }

                if (!entry.hasOption(NameTagOption.SHOW_INVISIBILITY) && target.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                    team = this.getOrCreateInvisibilityTeam(entry);
                }

                Team previous = this.teamsByPlayer.get(target.getUniqueId());

                if (previous != null && previous.getName().equals(team.getName())) {

                    if (this.apolloPlayer != null) {
                        List<String> lunarEntry = adapter.getLunarEntry(player, target);

                        this.refreshLunar(this.apolloPlayer, target, lunarEntry, entry);
                    }

                    iterator.remove();
                    continue;
                }

                if (previous != null && previous.hasEntry(target.getName())) {
                    previous.removeEntry(target.getName());
                }

                team.addEntry(target.getName());

                if (this.apolloPlayer != null) {
                    List<String> lunarEntry = adapter.getLunarEntry(player, target);

                    this.refreshLunar(this.apolloPlayer, target, lunarEntry, entry);
                }

                this.teamsByPlayer.put(uuid, team);
            } else {
                this.linesByPlayer.remove(uuid);
                this.teamsByPlayer.remove(uuid);
            }

            iterator.remove();
        }

        this.reconcileHealthObjective(adapter, player);
    }

    private void reconcileHealthObjective(NameTagAdapter adapter, Player player) {
        boolean shouldShow = adapter.showHealth(player);

        if (this.healthObjective != null) {
            if (shouldShow) {
                return;
            }
            this.healthObjective.unregister();
            this.healthObjective = null;
            return;
        }

        if (!shouldShow) {
            return;
        }

        Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> {
            this.healthObjective = this.scoreboard.registerNewObjective("Health", "health");
            this.healthObjective.setDisplaySlot(DisplaySlot.BELOW_NAME);
            this.healthObjective.setDisplayName(ChatColor.DARK_RED + UnicodeUtil.HEART);
        });
    }

    private Team getOrCreateInvisibilityTeam(NameTagEntry entry) {
        Team invisibilityTeam = this.invisibilityTeams.get(entry.getTeam());

        if (invisibilityTeam == null || this.scoreboard.getTeam(invisibilityTeam.getName()) == null) {
            String name = entry.getTeam();
            int length = name.length() + INVISIBILITY_TEAM_SUFFIX.length();

            if (length > CHARACTER_LIMIT) {
                name = name.substring(0, name.length() - (length - CHARACTER_LIMIT));
            }

            String invisName = name + INVISIBILITY_TEAM_SUFFIX;
            invisibilityTeam = this.scoreboard.getTeam(invisName);

            if (invisibilityTeam == null) {
                invisibilityTeam = this.scoreboard.registerNewTeam(invisName);
            }

            invisibilityTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.FOR_OWN_TEAM);
            this.invisibilityTeams.put(entry.getTeam(), invisibilityTeam);
        }

        this.applyStyling(invisibilityTeam, entry);

        return invisibilityTeam;
    }

    private void applyStyling(Team team, NameTagEntry entry) {
        Kiban.getAI().getNmsAI().applyTeamStyling(
                team,
                legacy(entry.getPrefix()),
                legacy(entry.getSuffix())
        );

        Component prefix = component(entry.getPrefix());
        Component suffix = component(entry.getSuffix());

        if (hasIcon(prefix) || hasIcon(suffix)) {
            setComponent(team, "prefix", prefix);
            setComponent(team, "suffix", suffix);
        }
    }

    private static final LegacyComponentSerializer SECTION = LegacyComponentSerializer.legacySection();

    private static boolean isLegacy(String text) {
        return text != null && text.indexOf(ChatColor.COLOR_CHAR) >= 0;
    }

    private static String legacy(String text) {
        return isLegacy(text) ? text : ChatUtil.legacy(text);
    }

    private static Component component(String text) {
        return isLegacy(text) ? SECTION.deserialize(text) : ChatUtil.translate(text);
    }

    private static boolean hasIcon(Component component) {
        return component instanceof ObjectComponent
                || component.children().stream().anyMatch(NameTag::hasIcon);
    }

    private static void setComponent(Team team, String method, Component value) {
        try {
            Team.class.getMethod(method, Component.class).invoke(team, value);
        } catch (Throwable ignored) {
        }
    }

    public void addUpdates(UUID uuid) {
        this.updates.add(uuid);
    }

    public void removeUpdate(UUID uuid) {
        this.updates.remove(uuid);
    }

    public Team getTeamByPlayer(Player player) {
        return this.teamsByPlayer.get(player.getUniqueId());
    }

    public void destroy() {}

    public boolean isLunar() {
        return this.apolloPlayer != null;
    }

    private void refreshLunar(ApolloPlayer player, Player target, List<String> lines, NameTagEntry entry) {
        NametagModule module = Apollo.getModuleManager().getModule(NametagModule.class);

        if (lines == null) {

            if (this.linesByPlayer.remove(target.getUniqueId()) == null) {
                return;
            }

            module.resetNametag(player, target.getUniqueId());
            return;
        }

        List<String> tag = new ArrayList<>(lines);
        tag.add(entry.getPrefix() + target.getName() + entry.getSuffix());

        if (this.linesByPlayer.containsKey(target.getUniqueId()) && tag.equals(this.linesByPlayer.get(target.getUniqueId()))) {
            return;
        }

        this.linesByPlayer.put(target.getUniqueId(), tag);

        Bukkit.getServer().getScheduler().runTaskLater(Kiban.getInstance(), () -> {

            List<String> reversedTag = new ArrayList<>(tag);
            Collections.reverse(reversedTag);
            List<net.kyori.adventure.text.Component> components = reversedTag.stream()
                    .map(NameTag::component)
                    .collect(Collectors.toList());

            module.overrideNametag(player, target.getUniqueId(), Nametag.builder()
                    .lines(components)
                    .build()
            );

        }, 5L);
    }


    public void removePlayer(Player player) {
        Team removed = this.teamsByPlayer.remove(player.getUniqueId());
        if (removed != null) {
            removed.removeEntry(player.getName());
        }
        this.linesByPlayer.remove(player.getUniqueId());
    }

    public boolean containsPlayer(Player player) {
        return this.teamsByPlayer.containsKey(player.getUniqueId());
    }
}
