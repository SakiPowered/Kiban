package gg.saki.kiban.command.bukkit;

import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandSender;
import org.bukkit.command.SimpleCommandMap;
import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.util.*;

public class BukkitCommandMap extends SimpleCommandMap {

    private static final Unsafe UNSAFE;

    static {
        try {
            Field f = Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            UNSAFE = (Unsafe) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    public BukkitCommandMap(Server server) {
        super(server, new HashMap<>());
    }

    public static BukkitCommandMap create(Server server) {
        try {
            return new BukkitCommandMap(server);
        } catch (Throwable t) {
            try {
                BukkitCommandMap map = (BukkitCommandMap) UNSAFE.allocateInstance(BukkitCommandMap.class);
                setFieldIfPresent(map, SimpleCommandMap.class, "server", server);
                ensureKnownCommandsInitialized(map);
                return map;
            } catch (Exception ex) {
                throw new RuntimeException("Could not allocate BukkitCommandMap on this server version", ex);
            }
        }
    }

    private static void setFieldIfPresent(Object target, Class<?> declaring, String name, Object value) {
        try {
            Field field = declaring.getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
        }
    }

    private static void ensureKnownCommandsInitialized(Object target) {
        try {
            Field field = SimpleCommandMap.class.getDeclaredField("knownCommands");
            field.setAccessible(true);
            if (field.get(target) == null) {
                field.set(target, new HashMap<>());
            }
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String label) {

        int spaceIndex = label.indexOf(' ');

        if (spaceIndex == -1) {
            return super.tabComplete(sender,label);
        }

        String command = label.substring(0,spaceIndex);
        Command target = this.getCommand(command);
        if (target == null) {
            return null;
        }

        if (!target.testPermissionSilent(sender)) {
            return null;
        }

        if (target instanceof BukkitCommand && !((BukkitCommand) target).getMeta().isAbleToSee(sender)) {
            return null;
        }

        String arg = label.substring(spaceIndex + 1,label.length());
        String[] args = arg.split(" ", -1);

        try {
            List<String> completions;
            if (target instanceof BukkitCommand) {
                completions = ((BukkitCommand) target).tabComplete(sender, label);
            } else {
                completions = target.tabComplete(sender,command,args);
            }

            List<String> result = new ArrayList<>(completions);
            result.sort(String.CASE_INSENSITIVE_ORDER);
            return result;
        } catch (CommandException ex) {
            throw ex;
        } catch (NullPointerException ex) {
            return Collections.emptyList();
        } catch (Throwable ex) {
            throw new CommandException("Unhandled exception executing tab-completer for '" + label + "' in " + target,ex);
        }
    }

}
