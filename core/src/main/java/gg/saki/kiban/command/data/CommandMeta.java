package gg.saki.kiban.command.data;

import gg.saki.kiban.util.bukkit.SpigotSettings;
import gg.saki.kiban.command.data.option.OptionTypeMeta;
import gg.saki.kiban.command.data.parameter.ParameterTypeMeta;
import com.google.common.base.Strings;
import gg.saki.kiban.command.processor.argument.Argument;
import gg.saki.kiban.util.Pair;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import mkremins.fanciful.FancyMessage;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

@Data
@ToString(exclude = {"parent", "children"})
@EqualsAndHashCode(exclude = {"parent", "children"})
public class CommandMeta {

    public String name;
    public String permission;
    public String description;

    public Class<?> clazz;
    public Method method;

    public boolean async = false;
    public boolean hidden = false;
    public boolean disabled = false;

    public CommandMeta parent;
    public final Set<String> aliases = new HashSet<>();
    public final Set<CommandMeta> children = new HashSet<>();

    public List<String> options = new ArrayList<>();
    public List<ParameterMeta> parameters = new ArrayList<>();

    public boolean consoleExecutable = true;

    public CommandMeta(String name, String permission, String description) {
        this.name = name;
        this.permission = permission;
        this.description = description;
    }

    public CommandMeta(Class<?> clazz) {
        this(null, null, "");
        this.clazz = clazz;
    }

    public void registerCommand(CommandMeta commandMeta) {
        if (commandMeta.name == null) {
            throw new IllegalArgumentException("Cannot register command without a name to root node");
        }

        commandMeta.parent = this;

        this.children.add(commandMeta);
    }

    public boolean hasChild(String name) {
        return this.children.stream().anyMatch(it -> it.name.equalsIgnoreCase(name));
    }

    public CommandMeta getChildByName(String name) {
        return this.children.stream()
                .filter(it -> it.name.equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public CommandMeta getChildByArgument(Argument arguments) {

        if (arguments.getArguments().isEmpty()) {
            return this;
        }

        CommandMeta child = this.getChildByName(arguments.getArguments().get(0));
        if (child == null) {
            return this;
        }

        arguments.getArguments().remove(0);

        return child.getChildByArgument(arguments);
    }

    public boolean hasCommands() {
        return this.children.size() > 0;
    }

    public boolean isAbleToSee(CommandSender sender) {

        if (!(sender instanceof Player)) {
            return true;
        }

        return this.hasPermission(sender);
    }

    public boolean hasPermission(CommandSender sender) {

        if (this.permission == null || this.permission.equals("")) {

            if (this.hidden && !sender.isOp()) {
                return false;
            }

            return true;
        }

        if (this.hidden && !sender.hasPermission(this.permission)) {
            return false;
        }

        return sender.hasPermission(this.permission);
    }

    public FancyMessage getUsage(String realLabel, CommandSender sender) {

        FancyMessage usage = new FancyMessage(realLabel == null ? "" : "Usage: /" + realLabel)
                .color(ChatColor.RED)
                .tooltip(ChatColor.AQUA + this.description);

        List<OptionTypeMeta> flags = this.parameters.stream()
                .filter(it -> it instanceof OptionTypeMeta)
                .map(it -> (OptionTypeMeta) it)
                .filter(it -> {
                    if (sender == null) {
                        return false;
                    }
                    return it.hasPermission(sender);
                })
                .collect(Collectors.toList());

        List<ParameterTypeMeta> parameters = this.parameters.stream()
                .filter(it -> it instanceof ParameterTypeMeta)
                .map(it -> (ParameterTypeMeta) it)
                .collect(Collectors.toList());

        if (!flags.isEmpty()) {
            usage.then("(").color(ChatColor.RED);
            usage.tooltip(ChatColor.AQUA + description);
        }

        for (int i = 0; i < flags.size(); i++) {
            OptionTypeMeta flag = flags.get(i);

            if (i != 0) {
                usage.then(" | ").color(ChatColor.RED);
                usage.tooltip(ChatColor.AQUA + description);
            }

            usage.then("-" + flag.getNames().get(0)).color(ChatColor.AQUA);
            usage.tooltip(ChatColor.GRAY + flag.getDescription());
        }

        if (!flags.isEmpty()) {
            usage.then(") ").color(ChatColor.RED);
            usage.tooltip(ChatColor.AQUA + description);
        }

        for (int i = 0; i < parameters.size(); i++) {

            ParameterTypeMeta parameter = parameters.get(i);
            String surroundingPrefix = parameter.getDefaultValue().equals("") ? "<" : "[";
            String surroundingSuffix = parameter.getDefaultValue().equals("") ? ">" : "]";

            usage.then(surroundingPrefix + parameter.getName() + (parameter.isWildcard() ? "..." : "") + surroundingSuffix + (i != parameters.size() - 1 ? " " : ""))
                    .color(ChatColor.RED);
            usage.tooltip(ChatColor.AQUA + this.description);
        }

        return usage;
    }

    public boolean invoke(CommandSender sender, Argument arguments) throws CommandException {

        if (this.method == null) {
            this.getSubCommands(sender, true);
            return true;
        }

        if (!(sender instanceof Player) && !this.consoleExecutable) {
            sender.sendMessage(ChatColor.RED + "This command can only be executed in-game.");
            return true;
        }

        Object[] objects = new Object[this.method.getParameterCount()];

        objects[0] = sender;

        int index = 0;

        List<ParameterMeta> sortedParameters = new ArrayList<>(this.parameters);
        sortedParameters.sort((a, b) -> {
            int aVal = (a instanceof OptionTypeMeta) ? 1 : 0;
            int bVal = (b instanceof OptionTypeMeta) ? 1 : 0;
            return Integer.compare(bVal, aVal);
        });

        for (ParameterMeta data : sortedParameters) {

            Pair<?, Boolean> processed = (Pair<?, Boolean>) data.process(index, sender, arguments);

            if (processed.getFirst() == null) {
                return processed.getSecond();
            }

            if (!(data instanceof OptionTypeMeta)) {
                index++;
            }

            objects[data.getIndex()] = processed.getFirst();
        }

        try {
            Object instance = null;
            try {
                Field instanceField = this.method.getDeclaringClass().getDeclaredField("INSTANCE");
                instance = instanceField.get(null);
            } catch (NoSuchFieldException | IllegalAccessException ignored) {
            }

            this.method.invoke(instance, objects);
            return true;
        } catch (IllegalAccessException | InvocationTargetException ex) {
            throw new CommandException("An error occurred while executing the command", ex);
        }
    }

    public Set<String> getRealAliases() {

        this.aliases.remove(this.name);

        return this.aliases;
    }

    private String getFullLabel() {

        List<String> labels = new ArrayList<>();
        CommandMeta meta = this;

        while (meta != null) {

            String name = meta.name;

            if (name != null) {
                labels.add(name);
            }

            meta = meta.parent;
        }

        Collections.reverse(labels);
        if (!labels.isEmpty()) {
            labels.remove(0);
        }

        StringBuilder builder = new StringBuilder();

        for (String s : labels) {
            builder.append(s).append(' ');
        }

        return builder.toString().trim();
    }

    public String getUsageForHelpTopic() {

        if (this.method != null) {
            return "/" + this.getFullLabel() + " " + ChatColor.stripColor(this.getUsage(null, null).toOldMessageFormat());
        }

        return "";
    }

    public List<String> getSubCommands(CommandSender sender, boolean print) {

        if (this.children.isEmpty()) {

            if (print) {
                sender.sendMessage(SpigotSettings.unknownCommandMessage());
            }

            return new ArrayList<>();
        }

        List<CommandMeta> childrenList = this.children.stream()
                .filter(it -> it.hasPermission(sender))
                .collect(Collectors.toCollection(ArrayList::new));

        if (childrenList.isEmpty()) {

            if (print) {
                long hiddenCount = this.children.stream()
                        .filter(it -> it.hidden && !sender.isOp())
                        .count();

                sender.sendMessage(hiddenCount == 0 ? SpigotSettings.unknownCommandMessage() : ChatColor.RED + "No permission.");
            }

            return new ArrayList<>();
        }

        sender.sendMessage(ChatColor.BLUE.toString() + ChatColor.STRIKETHROUGH + StringUtils.repeat(" ", 53));
        for (CommandMeta it : childrenList) {
            sender.sendMessage(ChatColor.RED + (sender instanceof Player ? "/" : "") + it.getFullLabel() + " " + this.getUsage(null, sender).toOldMessageFormat() + (Strings.isNullOrEmpty(this.description) ? "" : ChatColor.GRAY + " - " + this.description));
        }
        sender.sendMessage(ChatColor.BLUE.toString() + ChatColor.STRIKETHROUGH + StringUtils.repeat(" ", 53));

        return childrenList.stream().map(it -> {
            return (sender instanceof Player ? "/" : "") + getFullLabel() +
                    (!this.parameters.isEmpty() ? " " + this.getUsage(null, null).toOldMessageFormat() : "") +
                    (!Strings.isNullOrEmpty(description) ? ChatColor.GRAY.toString() + " - " + this.description : "");
        }).collect(Collectors.toCollection(ArrayList::new));
    }
}
