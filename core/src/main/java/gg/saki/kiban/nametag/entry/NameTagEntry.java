package gg.saki.kiban.nametag.entry;

import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
public class NameTagEntry {

    private final String team;
    private final String prefix;
    private final String suffix;
    private final List<NameTagOption> options = new ArrayList<>();

    public NameTagEntry(String team, String prefix, String suffix) {
        this.team = team;
        this.prefix = prefix;
        this.suffix = suffix;
    }

    public NameTagEntry(String team, String prefix, String suffix, NameTagOption... options) {
        this(team, prefix, suffix);
        Collections.addAll(this.options, options);
    }

    public boolean hasOption(NameTagOption option) {
        return this.options.contains(option);
    }
}
