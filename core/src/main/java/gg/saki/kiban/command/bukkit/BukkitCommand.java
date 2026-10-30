package gg.saki.kiban.command.bukkit;

import gg.saki.kiban.util.bukkit.SpigotSettings;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.CommandModule;
import gg.saki.kiban.command.data.CommandMeta;
import gg.saki.kiban.command.data.option.Option;
import gg.saki.kiban.command.data.parameter.ParameterAdapter;
import gg.saki.kiban.command.data.parameter.ParameterTypeMeta;
import gg.saki.kiban.command.processor.argument.Argument;
import gg.saki.kiban.command.processor.argument.ArgumentProcessor;
import com.google.common.collect.ImmutableList;
import lombok.Data;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.stream.Collectors;

@Data
public class BukkitCommand extends Command implements PluginIdentifiableCommand {

    private final CommandMeta meta;
    private final JavaPlugin plugin;

    public BukkitCommand(CommandMeta meta, JavaPlugin plugin) {
        super(meta.getName(), "", "/", new ArrayList<>(meta.getRealAliases()));
        this.meta = meta;
        this.plugin = plugin;
    }

    @Override
    public Plugin getPlugin() {
        return this.plugin;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {

        if (this.meta.isDisabled() && !sender.isOp()) {
            sender.sendMessage(ChatColor.RED + "That command is currently disabled!");
            return true;
        }

        Argument arguments = new ArgumentProcessor().process(this.concat(label.replace(this.plugin.getName().toLowerCase() + ":", ""), args));

        CommandMeta command = this.meta.getChildByArgument(arguments);

        if (command.hasPermission(sender)) {
            this.execute(sender, arguments, command, this.getFullLabel(command));
            return true;
        }

        if (command.isHidden() && !sender.isOp() && command.getParent() != null) {

            if (command.getParent().isHidden() && !sender.isOp()) {
                sender.sendMessage(SpigotSettings.unknownCommandMessage());
                return true;
            }

            command.getParent().invoke(sender, arguments);
            return true;
        }

        sender.sendMessage(command.isHidden() ? SpigotSettings.unknownCommandMessage() : ChatColor.RED + "No permission.");
        return true;
    }

    private void execute(CommandSender commandSender, Argument arguments, CommandMeta executionMeta, String realLabel) {

        Runnable runnable = () -> {

            try {

                if (executionMeta.invoke(commandSender, arguments)) {
                    return;
                }

                executionMeta.getUsage(realLabel, commandSender).send(commandSender);
            } catch (CommandException ex) {
                ex.printStackTrace();
                commandSender.sendMessage(ChatColor.RED + "An error occurred while processing your command.");

                if (commandSender.isOp()) {
                    this.sendStackTrace(commandSender, ex);
                }

            }

        };

        if (executionMeta.isAsync()) {
            Bukkit.getServer().getScheduler().runTaskAsynchronously(this.plugin, runnable);
            return;
        }

        runnable.run();
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) throws IllegalArgumentException {
        String cmdLine = args.length == 0 ? alias : alias + " " + String.join(" ", args);
        return this.tabComplete(sender, cmdLine);
    }

    public List<String> tabComplete(CommandSender sender, String cmdLine) {
        if (!(sender instanceof Player)) {
            return ImmutableList.of();
        }
        String[] rawArgs = cmdLine.replace(this.plugin.getName().toLowerCase() + ":", "").split(" ");

        if (rawArgs.length == 0) {
            if (!this.meta.hasPermission(sender)) {
                return ImmutableList.of();
            } else {
                return ImmutableList.of();
            }
        }
        Argument arguments = new ArgumentProcessor().process(rawArgs);

        CommandMeta realNode = this.meta.getChildByArgument(arguments);

        if (!realNode.hasPermission(sender)) {
            return ImmutableList.of();
        }

        List<String> realArgs = arguments.getArguments();

        int currentIndex = realArgs.size() - 1;

        if (currentIndex < 0) {
            currentIndex = 0;
        }

        if (cmdLine.endsWith(" ") && realArgs.size() >= 1) {
            currentIndex++;
        }

        if (currentIndex < 0) {
            return ImmutableList.of();
        }

        List<String> completions = new ArrayList<>();

        if (realNode.hasCommands()) {
            String name = (realArgs.size() == 0) ? "" : realArgs.get(realArgs.size() - 1);

            for (CommandMeta child : realNode.getChildren()) {
                if (child.hasPermission(sender) && (StringUtils.startsWithIgnoreCase(child.getName(), name) || StringUtils.isEmpty(name))) {
                    if (child.getName() != null) {
                        completions.add(child.getName());
                    }
                }
            }
            if (completions.size() > 0) {
                return completions;
            }
        }
        if (rawArgs[rawArgs.length - 1].equalsIgnoreCase(realNode.getName()) && !cmdLine.endsWith(" ")) {
            return ImmutableList.of();
        }


        if (!realNode.getOptions().isEmpty()) {
            for (String flags : realNode.getOptions()) {
                String arg = rawArgs[rawArgs.length - 1];
                if (Option.FLAG_PATTERN.matcher(arg).matches() || arg.equals("-")) {
                    if (StringUtils.startsWithIgnoreCase(flags, arg.substring(1)) || arg.equals("-")) {
                        completions.add("-" + flags);
                    }
                }
            }
            if (completions.size() > 0) {
                return completions;
            }
        }

        try {
            ParameterAdapter<?> parameterType = null;
            ParameterTypeMeta data = null;

            if (!realNode.getParameters().isEmpty()) {
                List<ParameterTypeMeta> params = new ArrayList<>();
                for (Object param : realNode.getParameters()) {
                    if (param instanceof ParameterTypeMeta) {
                        params.add((ParameterTypeMeta) param);
                    }
                }

                int fixed = Math.max(0, currentIndex - 1);
                if (fixed < params.size()) {
                    data = params.get(fixed);
                    parameterType = Kiban.getInstance().getModule(CommandModule.class).getAdapterByClass(data.getType());
                }
            }


            if (parameterType != null) {
                if (currentIndex < realArgs.size() && realArgs.get(currentIndex).equalsIgnoreCase(realNode.getName())) {
                    realArgs.add("");
                    currentIndex++;
                }
                String argumentBeingCompleted = (currentIndex >= realArgs.size() || realArgs.isEmpty()) ? "" : realArgs.get(currentIndex);
                Set<String> tabFlags = (data != null && data.getTabCompleteFlags() != null) ? data.getTabCompleteFlags() : new HashSet<>();
                List<String> suggested = parameterType.tabComplete((Player) sender, tabFlags, argumentBeingCompleted);

                String finalArgumentBeingCompleted = argumentBeingCompleted;
                completions.addAll(suggested.stream().filter(s ->
                        StringUtils.startsWithIgnoreCase(s, finalArgumentBeingCompleted)
                ).collect(Collectors.toList()));
            }
        } catch (Exception ex) {
        }
        return completions;
    }

    private String[] concat(String label, String[] args) {
        List<String> list = new ArrayList<>();
        list.add(label);

        for (String arg : args) {
            if (arg != null) {
                list.add(arg);
            }
        }

        return list.toArray(new String[0]);
    }

    private String getFullLabel(CommandMeta meta) {

        List<String> toReturn = new ArrayList<>();

        CommandMeta workingNode = meta;

        while (workingNode != null) {

            String name = workingNode.getName();

            if (name != null) {
                toReturn.add(name);
            }

            workingNode = workingNode.getParent();
        }

        Collections.reverse(toReturn);
        if (!toReturn.isEmpty()) {
            toReturn.remove(0);
        }

        StringBuilder builder = new StringBuilder();

        toReturn.forEach(it -> builder.append(it).append(' '));

        return builder.toString();
    }

    private void sendStackTrace(CommandSender sender, Exception exception) {
        String rootCauseMessage = ExceptionUtils.getRootCauseMessage(exception);

        sender.sendMessage(ChatColor.RED + "Message: " + rootCauseMessage);

        String cause = ExceptionUtils.getStackTrace(exception);
        StringTokenizer tokenizer = new StringTokenizer(cause);
        String exceptionType = "";
        String details = "";
        boolean parsingNeeded = false;

        while (tokenizer.hasMoreTokens()) {

            String token = tokenizer.nextToken();

            if (token.equalsIgnoreCase("Caused")) {
                tokenizer.nextToken();

                parsingNeeded = true;
                exceptionType = tokenizer.nextToken();
            } else {

                if (token.equalsIgnoreCase("at") && parsingNeeded) {
                    details = tokenizer.nextToken();
                    break;
                }

                continue;
            }
        }

        sender.sendMessage(ChatColor.RED + "Exception: " + exceptionType.replace(":", ""));
        sender.sendMessage(ChatColor.RED + "Details:");
        sender.sendMessage(ChatColor.RED + details);
    }

}
