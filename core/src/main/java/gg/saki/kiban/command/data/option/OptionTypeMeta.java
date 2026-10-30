package gg.saki.kiban.command.data.option;

import gg.saki.kiban.command.data.ParameterMeta;
import gg.saki.kiban.command.processor.argument.Argument;
import gg.saki.kiban.util.Pair;
import org.bukkit.command.CommandSender;
import java.util.List;
import java.util.Objects;

public class OptionTypeMeta implements ParameterMeta {

    private final List<String> names;
    private final String description;
    private final boolean defaultValue;
    private final String permission;
    private final int index;

    public OptionTypeMeta(
            List<String> names,
            String description,
            boolean defaultValue,
            String permission,
            int index
    ) {
        this.names = names;
        this.description = description;
        this.defaultValue = defaultValue;
        this.permission = permission;
        this.index = index;
    }

    @Override
    public Pair<Object, Boolean> process(int index, CommandSender sender, Argument argument) {
        if (!this.hasPermission(sender)) {
            return new Pair<>(this.defaultValue, true);
        }

        boolean result = this.names.stream().anyMatch(argument::hasFlag);
        return new Pair<>(result, true);
    }

    @Override
    public int getIndex() {
        return this.index;
    }

    @Override
    public boolean hasPermission(CommandSender sender) {
        return sender.hasPermission(this.permission);
    }

    public List<String> getNames() {
        return names;
    }

    public String getDescription() {
        return description;
    }

    public boolean isDefaultValue() {
        return defaultValue;
    }

    public String getPermission() {
        return permission;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OptionTypeMeta that = (OptionTypeMeta) o;
        return defaultValue == that.defaultValue &&
                index == that.index &&
                Objects.equals(names, that.names) &&
                Objects.equals(description, that.description) &&
                Objects.equals(permission, that.permission);
    }

    @Override
    public int hashCode() {
        return Objects.hash(names, description, defaultValue, permission, index);
    }

    @Override
    public String toString() {
        return "OptionTypeMeta(" +
                "names=" + names +
                ", description='" + description + '\'' +
                ", defaultValue=" + defaultValue +
                ", permission='" + permission + '\'' +
                ", index=" + index +
                ')';
    }
}
