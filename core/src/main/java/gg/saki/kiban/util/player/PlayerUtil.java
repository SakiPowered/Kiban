package gg.saki.kiban.util.player;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.util.bukkit.GameProfiles;
import gg.saki.kiban.util.bukkit.NMSUtil;
import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.conversations.ConversationFactory;
import org.bukkit.conversations.Prompt;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BlockIterator;

import java.util.Collection;

@UtilityClass
public final class PlayerUtil {

    public void startPrompt(Player player, Prompt prompt) {
        startPrompt(player, prompt, 30, Kiban.getInstance());
    }

    public void startPrompt(Player player, Prompt prompt, int timeout) {
        startPrompt(player, prompt, timeout, Kiban.getInstance());
    }

    public void startPrompt(Player player, Prompt prompt, int timeout, Plugin plugin) {
        player.beginConversation(new ConversationFactory(plugin)
                .withFirstPrompt(prompt)
                .withModality(false)
                .withLocalEcho(false)
                .withTimeout(timeout)
                .buildConversation(player)
        );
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

            if (next == null || next.getType() == Material.AIR) {
                continue;
            }

            block = next;
            break;
        }

        return block;
    }
}
