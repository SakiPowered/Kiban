package gg.saki.kiban.util.player;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.bukkit.GameProfiles;
import gg.saki.kiban.util.bukkit.NMSUtil;
import gg.saki.kiban.util.player.prompt.EzPrompt;
import gg.saki.kiban.util.player.prompt.PromptHandler;
import lombok.experimental.UtilityClass;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BlockIterator;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * @author ROH0N
 */
@UtilityClass
public class PlayerUtil {

    public void startPrompt(Player player, EzPrompt<?> prompt) {
        startPrompt(player, prompt, 30, Kiban.getInstance());
    }

    public void startPrompt(Player player, EzPrompt<?> prompt, int timeout) {
        startPrompt(player, prompt, timeout, Kiban.getInstance());
    }

    public void startPrompt(Player player, EzPrompt<?> prompt, int timeout, Plugin plugin) {
        PromptHandler.start(player, prompt, timeout, plugin);
    }

    public boolean isPrompting(Player player) {
        return PromptHandler.isPrompting(player);
    }

    public void cancelPrompt(Player player) {
        PromptHandler.cancel(player);
    }

    public GameProfile createCloneProfile(Player player) {
        return createCloneProfile(NMSUtil.getGameProfile(player));
    }

    public GameProfile createCloneProfile(GameProfile profile) {

        GameProfile toReturn = GameProfiles.create(GameProfiles.id(profile), GameProfiles.name(profile));

        Collection<Property> textureProperties = GameProfiles.properties(profile).get("textures");
        Property textures = textureProperties.isEmpty() ? null : textureProperties.iterator().next();

        if (textures != null && GameProfiles.value(textures) != null && GameProfiles.hasSignature(textures)) {
            textures = new Property(GameProfiles.name(textures),
                    GameProfiles.value(textures), GameProfiles.signature(textures));
            GameProfiles.properties(toReturn).put("textures", textures);
        }

        return toReturn;
    }

    public BlockFace getCardinalDirection(Player player) {

        double rot = (player.getLocation().getYaw() - 90) % 360.0;

        if (rot < 0) {
            rot += 360.0;
        }

        return getDirection(rot);
    }

    public BlockFace getDirection(double rot) {

        if (0 <= rot && rot < 22.5) {
            return BlockFace.WEST;
        } else if (22.5 <= rot && rot < 67.5) {
            return BlockFace.NORTH_WEST;
        } else if (67.5 <= rot && rot < 112.5) {
            return BlockFace.NORTH;
        } else if (112.5 <= rot && rot < 157.5) {
            return BlockFace.NORTH_EAST;
        } else if (157.5 <= rot && rot < 202.5) {
            return BlockFace.EAST;
        } else if (202.5 <= rot && rot < 247.5) {
            return BlockFace.SOUTH_EAST;
        } else if (247.5 <= rot && rot < 292.5) {
            return BlockFace.SOUTH;
        } else if (292.5 <= rot && rot < 337.5) {
            return BlockFace.SOUTH_WEST;
        } else if (337.5 <= rot && rot < 360.0) {
            return BlockFace.WEST;
        } else {
            throw new IllegalStateException("???");
        }
    }

    public Block getTargetBlock(Player player, int range) {

        Block block = null;
        BlockIterator iterator = new BlockIterator(player, range);

        while (iterator.hasNext()) {
            Block next = iterator.next();

            if (next == null || next.getType().isAir()) {
                continue;
            }

            block = next;
            break;
        }

        return block;
    }

    public void success(@NotNull CommandSender sender, @NotNull String message, @NotNull Sound sound) {
        ChatUtil.send(sender, "<b><dark_green>❗</dark_green></b> <green>" + message + "</green>");

        if (sender instanceof Player player) {
            player.playSound(player, sound, 0.45f, 1.4f);
        }
    }

    public void error(@NotNull CommandSender sender, @NotNull String message, @NotNull Sound sound) {
        ChatUtil.send(sender, "<b><dark_red>❗</dark_red></b> <red>" + message + "</red>");

        if (sender instanceof Player player) {
            player.playSound(player, sound, 0.45f, 2f);
        }
    }

    public void success(@NotNull CommandSender sender, @NotNull String message) {
        success(sender, message, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
    }

    public void error(@NotNull CommandSender sender, @NotNull String message) {
        success(sender, message, Sound.BLOCK_REDSTONE_TORCH_BURNOUT);
    }
}
