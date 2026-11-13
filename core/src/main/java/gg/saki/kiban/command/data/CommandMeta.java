package gg.saki.kiban.command.data;

import gg.saki.kiban.util.bukkit.SpigotSettings;
import gg.saki.kiban.command.data.option.OptionTypeMeta;
import gg.saki.kiban.command.data.parameter.ParameterTypeMeta;
import com.google.common.base.Strings;
import gg.saki.kiban.command.processor.argument.Argument;
import gg.saki.kiban.util.Pair;
import gg.saki.kiban.util.bukkit.ChatUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author ROH0N
 */
@Data
@ToString(exclude = {"parent", "children"})
@EqualsAndHashCode(exclude = {"parent", "children"})
public class CommandMeta {

    private static final String DIVIDER = "<blue><st>" + " ".repeat(53);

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

    public Component getUsage(String realLabel, CommandSender sender) {

        Component tooltip = Component.text(Strings.nullToEmpty(this.description), NamedTextColor.AQUA);

        TextComponent.Builder usage = Component.text()
                .append(this.part(realLabel == null ? "" : "Usage: /" + realLabel, NamedTextColor.RED, tooltip));

        List<OptionTypeMeta> flags = this.parameters.stream()
                .filter(it -> it instanceof OptionTypeMeta)
                .map(it -> (OptionTypeMeta) it)
                .filter(it -> sender != null && it.hasPermission(sender))
                .toList();

        List<ParameterTypeMeta> parameters = this.parameters.stream()
                .filter(it -> it instanceof ParameterTypeMeta)
                .map(it -> (ParameterTypeMeta) it)
                .toList();

        if (!flags.isEmpty()) {
            usage.append(this.part("(", NamedTextColor.RED, tooltip));
        }

        for (int i = 0; i < flags.size(); i++) {
            OptionTypeMeta flag = flags.get(i);

            if (i != 0) {
                usage.append(this.part(" | ", NamedTextColor.RED, tooltip));
            }

            usage.append(this.part("-" + flag.getNames().get(0), NamedTextColor.AQUA,
                    Component.text(Strings.nullToEmpty(flag.getDescription()), NamedTextColor.GRAY)));
        }

        if (!flags.isEmpty()) {
            usage.append(this.part(") ", NamedTextColor.RED, tooltip));
        }

        for (int i = 0; i < parameters.size(); i++) {

            ParameterTypeMeta parameter = parameters.get(i);
            String surroundingPrefix = parameter.getDefaultValue().equals("") ? "<" : "[";
            String surroundingSuffix = parameter.getDefaultValue().equals("") ? ">" : "]";

            usage.append(this.part(surroundingPrefix + parameter.getName() + (parameter.isWildcard() ? "..." : "") + surroundingSuffix + (i != parameters.size() - 1 ? " " : ""),
                    NamedTextColor.RED, tooltip));
        }

        return usage.build();
    }

    private Component part(String text, NamedTextColor color, Component tooltip) {
        return Component.text(text, color).hoverEvent(HoverEvent.showText(tooltip));
    }

    public boolean invoke(CommandSender sender, Argument arguments) throws CommandException {

        if (this.method == null) {
            this.getSubCommands(sender, true);
            return true;
        }

        if (!(sender instanceof Player) && !this.consoleExecutable) {
            ChatUtil.send(sender, "<red>This command can only be executed in-game.");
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
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new CommandException("An error occurred while executing the command", e);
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
            return "/" + this.getFullLabel() + " " + ChatUtil.plain(this.getUsage(null, null));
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

                if (hiddenCount == 0) {
                    sender.sendMessage(SpigotSettings.unknownCommandMessage());
                } else {
                    ChatUtil.send(sender, "<red>No permission.");
                }
            }

            return new ArrayList<>();
        }

        Component description = Strings.isNullOrEmpty(this.description)
                ? Component.empty()
                : Component.text(" - " + this.description, NamedTextColor.GRAY);

        ChatUtil.send(sender, DIVIDER);
        for (CommandMeta it : childrenList) {
            ChatUtil.send(sender, Component.text()
                    .append(Component.text((sender instanceof Player ? "/" : "") + it.getFullLabel() + " ", NamedTextColor.RED))
                    .append(this.getUsage(null, sender))
                    .append(description)
                    .build());
        }
        ChatUtil.send(sender, DIVIDER);

        return childrenList.stream().map(it -> {
            return (sender instanceof Player ? "/" : "") + this.getFullLabel() +
                    (!this.parameters.isEmpty() ? " " + ChatUtil.plain(this.getUsage(null, null)) : "") +
                    (!Strings.isNullOrEmpty(this.description) ? " - " + this.description : "");
        }).collect(Collectors.toCollection(ArrayList::new));
    }
}
