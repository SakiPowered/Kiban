package gg.saki.kiban.command.processor.argument;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.List;
import java.util.ArrayList;

/**
 * @author ROH0N
 */
@Getter
@AllArgsConstructor
public class Argument {

    private final List<String> arguments;
    private final ArrayList<String> flags;

    public boolean hasFlag(String flag) {
        return this.flags.contains(flag.toLowerCase());
    }

    public String join(int from, int to, char delimiter) {
        int end = to;

        if (end > this.arguments.size() - 1 || end < 1) {
            end = this.arguments.size() - 1;
        }

        StringBuilder builder = new StringBuilder();

        for (int i = from; i <= end; i++) {
            builder.append(this.arguments.get(i));

            if (i != end) {
                builder.append(delimiter);
            }
        }

        return builder.toString();
    }

    public String join(int from, char delimiter) {
        return this.join(from, -1, delimiter);
    }

    public String join(int from) {
        return this.join(from, ' ');
    }

    public String join(char delimiter) {
        return this.join(0, delimiter);
    }

    public String join() {
        return this.join(' ');
    }
}
