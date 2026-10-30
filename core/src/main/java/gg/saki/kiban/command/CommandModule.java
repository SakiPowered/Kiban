package gg.saki.kiban.command;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.module.KibanModule;
import gg.saki.kiban.command.bukkit.BukkitCommand;
import gg.saki.kiban.command.bukkit.BukkitCommandMap;
import gg.saki.kiban.command.bukkit.BukkitCommandTopic;
import gg.saki.kiban.command.data.CommandMeta;
import gg.saki.kiban.command.data.filter.Filter;
import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import gg.saki.kiban.command.data.parameter.impl.*;
import gg.saki.kiban.command.processor.method.MethodProcessor;
import com.google.common.collect.ImmutableSet;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class CommandModule extends KibanModule<Kiban> {

    @Getter private final CommandMeta ROOT_NODE = new CommandMeta(null, null, null);

    private final Set<Filter> filters = new HashSet<>();
    private final Map<String, BukkitCommand> commands = new HashMap<>();
    private final Map<Class<?>, ParameterAdapter<?>> adapters = new HashMap<>();

    private CommandMap commandMap;
    private Map<String, Command> knownCommands;

    @Override
    public void onEnable(Kiban kiban) {
        try {
            this.commandMap = (CommandMap) Bukkit.getServer().getClass().getMethod("getCommandMap").invoke(Bukkit.getServer());

            try {
                Field knownCommandsField = this.commandMap.getClass().getDeclaredField("knownCommands");
                knownCommandsField.setAccessible(true);
                this.knownCommands = (Map<String, Command>) knownCommandsField.get(this.commandMap);
            } catch (NoSuchFieldException ex) {
                this.knownCommands = (Map<String, Command>) this.commandMap.getClass().getMethod("getKnownCommands").invoke(this.commandMap);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.registerAdapter(int.class, new IntegerParameterAdapter());
        this.registerAdapter(long.class, new LongParameterAdapter());
        this.registerAdapter(float.class, new FloatParameterAdapter());
        this.registerAdapter(double.class, new DoubleParameterAdapter());
        this.registerAdapter(String.class, new StringParameterAdapter());
        this.registerAdapter(Integer.class, new IntegerParameterAdapter());
        this.registerAdapter(boolean.class, new BooleanParameterAdapter());

        this.registerAdapter(World.class, new WorldParameterAdapter());
        this.registerAdapter(Sound.class, new SoundParameterAdapter());
        this.registerAdapter(Player.class, new PlayerParameterAdapter());
        this.registerAdapter(GameMode.class, new GameModeParameterAdapter());
        this.registerAdapter(ItemStack.class, new ItemStackParameterAdapter());
        this.registerAdapter(EntityType.class, new EntityTypeParameterAdapter());
        this.registerAdapter(Enchantment.class, new EnchantmentParameterAdapter());
        this.registerAdapter(PotionEffectType.class, new PotionEffectTypeParameterAdapter());

        Bukkit.getServer().getScheduler().runTaskLater(Kiban.getInstance(), () -> {
            try {
                this.swapCommandMap();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 5L);
    }

    public ParameterAdapter<?> getAdapterByClass(Class<?> clazz) {
        return this.adapters.get(clazz);
    }

    public void registerClass(Class<?> clazz) {
        for (Method method : clazz.getMethods()) {
            this.registerMethod(method);
        }
    }

    public void registerAdapter(Class<?> clazz, ParameterAdapter<?> parameterProvider) {
        this.adapters.put(clazz, parameterProvider);
    }

    private void registerMethod(Method method) {
        method.setAccessible(true);
        new MethodProcessor().process(method).forEach(it -> {
            this.register(new BukkitCommand(it, JavaPlugin.getProvidingPlugin(method.getDeclaringClass())));
            it.getChildren().forEach(child -> this.registerHelpTopic(child, it.getAliases()));
        });
    }

    private void register(BukkitCommand command) {
        this.knownCommands.entrySet().stream()
                .filter(entry -> entry.getValue().getName().equalsIgnoreCase(command.getName()))
                .forEach(entry -> entry.getValue().unregister(this.commandMap));

        this.knownCommands.put(command.getName(), command);

        for (String alias : command.getAliases()) {
            Command cmd = this.knownCommands.get(alias);
            if (cmd != null) {
                cmd.getAliases().add(alias);
            }
        }

        command.register(this.commandMap);

        this.commands.put(command.getName(), command);
    }

    public void registerAll(JavaPlugin plugin) {
        this.registerPackage(plugin, plugin.getClass().getPackage().getName());
    }

    public void registerPackage(JavaPlugin plugin, String packageName) {
        this.getClassesInPackage(plugin, packageName).forEach(this::registerClass);
    }

    private void registerHelpTopic(CommandMeta meta, Set<String> aliases) {
        if (meta.getMethod() != null) {
            Bukkit.getServer().getHelpMap().addTopic(new BukkitCommandTopic(meta, aliases));
        }

        for (CommandMeta child : meta.getChildren()) {
            this.registerHelpTopic(child, null);
        }
    }

    private void swapCommandMap() throws Exception {
        Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
        commandMapField.setAccessible(true);

        Object oldCommandMap = commandMapField.get(Bukkit.getServer());

        if (!commandMapField.getType().isAssignableFrom(BukkitCommandMap.class)) {
            Kiban.getInstance().getLogger().info(
                    "Skipping command map swap on " + commandMapField.getType().getSimpleName()
                    + " — server (likely Paper 1.21+) handles tab-complete permissions natively.");
            return;
        }

        BukkitCommandMap newCommandMap = BukkitCommandMap.create(Bukkit.getServer());

        Field knownCommandsField = SimpleCommandMap.class.getDeclaredField("knownCommands");
        knownCommandsField.setAccessible(true);
        knownCommandsField.set(newCommandMap, knownCommandsField.get(oldCommandMap));

        commandMapField.set(Bukkit.getServer(), newCommandMap);
    }

    private Collection<Class<?>> getClassesInPackage(Plugin plugin, String packageName) {
        List<Class<?>> classes = new ArrayList<>();

        URL resource = plugin.getClass().getProtectionDomain().getCodeSource().getLocation();
        String relPath = packageName.replace('.', '/');
        String jarPath = resource.getPath().replace("%20", " ").replaceFirst("[.]jar[!].*", ".jar").replaceFirst("file:", "");

        JarFile jarFile;
        try {
            jarFile = new JarFile(jarPath);
        } catch (IOException e) {
            throw new RuntimeException("Unexpected IOException reading JAR File '" + jarPath + "'", e);
        }

        Enumeration<JarEntry> entries = jarFile.entries();

        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String entryName = entry.getName();
            String className = null;

            if (entryName.endsWith(".class") && entryName.startsWith(relPath) && entryName.length() > relPath.length() + "/".length()) {
                className = entryName.replace('/', '.').replace('\\', '.').replace(".class", "");
            }

            if (className != null) {
                try {
                    Class<?> clazz = Class.forName(className);
                    classes.add(clazz);
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
            }
        }

        try {
            jarFile.close();
        } catch (IOException ex) {
            ex.printStackTrace();
        }

        return ImmutableSet.copyOf(classes);
    }

    public BukkitCommand getCommand(String label) {
        return this.commands.get(label);
    }

    public void registerFilter(Filter filter) {
        this.filters.add(filter);
    }

    public Set<Filter> getAllFilters() {
        return this.filters;
    }

    @Override
    public void onDisable(Kiban kiban) {}

    @Override
    public List<Listener> getListeners() {
        return Collections.emptyList();
    }
}
