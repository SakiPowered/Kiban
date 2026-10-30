package gg.saki.kiban.command.data.parameter;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.CommandModule;
import gg.saki.kiban.command.data.ParameterMeta;
import gg.saki.kiban.command.data.filter.Filter;
import gg.saki.kiban.command.processor.argument.Argument;
import gg.saki.kiban.util.Pair;
import lombok.Data;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.Set;

@Data
public class ParameterTypeMeta implements ParameterMeta {

    private final String name;
    private final String defaultValue;
    private final Class<?> type;
    private final boolean wildcard;
    private final int methodIndex;
    private final Set<String> tabCompleteFlags;
    private final Class<?> parameterType;

    public ParameterTypeMeta(
            String name,
            String defaultValue,
            Class<?> type,
            boolean wildcard,
            int methodIndex,
            Set<String> tabCompleteFlags,
            Class<?> parameterType
    ) {
        this.name = name;
        this.defaultValue = defaultValue;
        this.type = type;
        this.wildcard = wildcard;
        this.methodIndex = methodIndex;
        this.tabCompleteFlags = tabCompleteFlags;
        this.parameterType = parameterType;
    }

    @Override
    public int getIndex() {
        return this.methodIndex;
    }

    @Override
    public boolean hasPermission(CommandSender sender) {
        return true;
    }

    @Override
    public Pair<Object, Boolean> process(int index, CommandSender sender, Argument argument) {

        String arg;
        if (index < argument.getArguments().size()) {
            arg = argument.getArguments().get(index);
        } else if (this.defaultValue.isEmpty()) {
            return new Pair<>(null, false);
        } else {
            arg = this.defaultValue;
        }

        if (this.wildcard && (arg.isEmpty() || !arg.equals(this.defaultValue))) {
            arg = argument.join(index);
        }

        ParameterAdapter<?> adapter = Kiban.getInstance().getModule(CommandModule.class).getAdapterByClass(this.type);

        if (adapter == null) {
            Class<?> displayType = (this.parameterType != null) ? this.parameterType : this.type;
            sender.sendMessage(ChatColor.RED + "No parameter adapter found for: " + displayType.getSimpleName());
            return new Pair<>(null, true);
        }

        if (Bukkit.isPrimaryThread() && adapter.ensureAsync()) {
            throw new IllegalStateException("This command should be ran async! (Parameter: " + adapter.getClass().getSimpleName() + ")");
        }

        for (Filter filter : Kiban.getInstance().getModule(CommandModule.class).getAllFilters()) {

            if (filter.filters(sender, arg)) {
                return new Pair<>(null, true);
            }

        }

        if (adapter.intercept(sender, arg)) {
            return new Pair<>(null, false);
        }

        return new Pair<>(adapter.transform(sender, arg), true);
    }
}
