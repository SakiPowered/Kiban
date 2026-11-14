package gg.saki.kiban.command.processor.method;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.command.data.CommandMeta;
import gg.saki.kiban.command.data.ParameterMeta;
import gg.saki.kiban.command.data.command.Command;
import gg.saki.kiban.command.data.option.Option;
import gg.saki.kiban.command.data.option.OptionTypeMeta;
import gg.saki.kiban.command.data.parameter.Parameter;
import gg.saki.kiban.command.data.parameter.ParameterTypeMeta;
import gg.saki.kiban.command.processor.Processor;
import gg.saki.kiban.command.CommandModule;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author ROH0N
 */
public class MethodProcessor implements Processor<Method, Set<CommandMeta>> {

    @Override
    public Set<CommandMeta> process(Method type) {
        if (!type.isAnnotationPresent(Command.class)) {
            return new HashSet<>();
        }

        if (type.getParameterCount() < 1 || !CommandSender.class.isAssignableFrom(type.getParameterTypes()[0])) {
            return new HashSet<>();
        }

        List<String> options = new ArrayList<>();
        List<ParameterMeta> metadata = new ArrayList<>();

        if (type.getParameterCount() > 1) {
            for (int i = 1; i < type.getParameterCount(); i++) {
                java.lang.reflect.Parameter it = type.getParameters()[i];

                if (it.isAnnotationPresent(Parameter.class)) {
                    Parameter parameter = it.getAnnotation(Parameter.class);
                    Object adapter = Kiban.getInstance().getModule(CommandModule.class).getAdapterByClass(it.getType());

                    metadata.add(new ParameterTypeMeta(
                            parameter.name(),
                            parameter.defaultValue(),
                            it.getType(),
                            parameter.wildcard(),
                            i,
                            new HashSet<>(Arrays.asList(parameter.tabCompleteFlags())),
                            adapter != null ? adapter.getClass() : null
                    ));
                } else if (it.isAnnotationPresent(Option.class)) {
                    Option option = it.getAnnotation(Option.class);
                    OptionTypeMeta optionMetadata = new OptionTypeMeta(
                            Arrays.asList(option.value()),
                            option.description(),
                            option.defaultValue(),
                            option.permission(),
                            i
                    );

                    options.addAll(Arrays.asList(option.value()));
                    metadata.add(optionMetadata);
                }

            }

        }

        Set<CommandMeta> toReturn = new HashSet<>();

        Class<?> clazz = type.getDeclaringClass();
        Command command = type.getAnnotation(Command.class);

        for (String name : command.names()) {
            boolean change = true;
            boolean hadChild = false;
            String fixedName = name.toLowerCase().trim();
            String[] cmdNames;

            if (fixedName.contains(" ")) {
                cmdNames = fixedName.split(" ");
            } else {
                cmdNames = new String[]{fixedName};
            }

            String primary = cmdNames[0];
            CommandMeta workingNode = new CommandMeta(clazz);

            boolean consoleExecutable = !Player.class.isAssignableFrom(type.getParameters()[0].getType());

            if (Kiban.getInstance().getModule(CommandModule.class).getROOT_NODE().hasChild(primary)) {
                workingNode = Kiban.getInstance().getModule(CommandModule.class).getROOT_NODE().getChildByName(primary);
                change = false;
            }

            if (change) {
                workingNode.setName(cmdNames[0]);
            } else {
                workingNode.getAliases().add(cmdNames[0]);
            }

            workingNode.setConsoleExecutable(consoleExecutable);

            CommandMeta parentNode = new CommandMeta(clazz);

            if (workingNode.hasChild(cmdNames[0])) {
                parentNode = workingNode.getChildByName(cmdNames[0]);
            } else {
                parentNode.setName(cmdNames[0]);
                parentNode.setPermission("");
            }

            if (cmdNames.length > 1) {
                hadChild = true;

                workingNode.registerCommand(parentNode);

                CommandMeta childNode = new CommandMeta(clazz);

                for (int j = 1; j < cmdNames.length; j++) {
                    String subName = cmdNames[j];
                    childNode.setName(subName);

                    if (parentNode.hasChild(subName)) {
                        childNode = parentNode.getChildByName(subName);
                    }

                    parentNode.registerCommand(childNode);

                    if (j == cmdNames.length - 1) {
                        childNode.setMethod(type);
                        childNode.setAsync(command.async());
                        childNode.setHidden(command.hidden());
                        childNode.setDisabled(command.disabled());
                        childNode.setPermission(command.permission());
                        childNode.setDescription(command.description());
                        childNode.setOptions(options);
                        childNode.setParameters(metadata);
                        if (childNode.getMethod() == null) {
                            childNode.setConsoleExecutable(true);
                        } else {
                            childNode.setConsoleExecutable(!Player.class.isAssignableFrom(childNode.getMethod().getParameters()[0].getType()));
                        }
                    } else {
                        parentNode = childNode;
                        childNode = new CommandMeta(clazz);
                    }
                }
            }

            if (!hadChild) {
                parentNode.setMethod(type);
                parentNode.setAsync(command.async());
                parentNode.setHidden(command.hidden());
                parentNode.setDisabled(command.disabled());
                parentNode.setPermission(command.permission());
                parentNode.setDescription(command.description());
                parentNode.setOptions(options);
                parentNode.setParameters(metadata);
                parentNode.setConsoleExecutable(consoleExecutable);
                workingNode.registerCommand(parentNode);
            }

            Kiban.getInstance().getModule(CommandModule.class).getROOT_NODE().registerCommand(workingNode);
            toReturn.add(workingNode);
        }

        return toReturn;
    }

}
