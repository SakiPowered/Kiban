package gg.saki.kiban.command.processor.argument;

import gg.saki.kiban.command.data.option.Option;
import gg.saki.kiban.command.processor.Processor;
import java.util.ArrayList;
import java.util.regex.Matcher;

/**
 * @author ROH0N
 */
public class ArgumentProcessor implements Processor<String[], Argument> {

    @Override
    public Argument process(String[] type) {
        ArrayList<String> flags = new ArrayList<>();
        ArrayList<String> arguments = new ArrayList<>();

        for (String it : type) {
            if (it.isEmpty()) {
                continue;
            }

            if (it.charAt(0) == '-' && !it.equals("-") && this.matches(it)) {
                String flag = this.getFlagName(it);

                if (flag != null) {
                    flags.add(flag);
                }

            } else {
                arguments.add(it);
            }

        }

        return new Argument(arguments, flags);
    }

    private String getFlagName(String flag) {
        Matcher matcher = Option.FLAG_PATTERN.matcher(flag);

        if (matcher.matches()) {
            String name = matcher.replaceAll("$2$3");

            return name.length() == 1 ? name : name.toLowerCase();
        }

        return null;
    }

    private boolean matches(String flag) {
        return Option.FLAG_PATTERN.matcher(flag).matches();
    }

}
