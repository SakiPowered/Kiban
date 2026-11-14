package gg.saki.kiban.util.bukkit;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ROH0N
 */
public abstract class PageBuilder<T> {

    private final int resultsPerPage;

    public PageBuilder(int resultsPerPage) {
        this.resultsPerPage = resultsPerPage <= 0 ? 10 : resultsPerPage;
    }

    public abstract Component getFormat(T t, int index);

    public abstract Component getHeader(int page, int maxPages);

    public abstract Component getFooter(int page, int maxPages);

    public abstract String getEmptyResultMessage();

    public void send(CommandSender sender, int page, Collection<T> results) {
        this.send(sender, page, new ArrayList<>(results));
    }

    public void send(CommandSender sender, int page, List<T> results) {
        if (results.isEmpty()) {
            ChatUtil.send(sender, this.getEmptyResultMessage());
            return;
        }

        int maxPages = (results.size() + this.resultsPerPage - 1) / this.resultsPerPage;
        int currentPage = Math.max(1, Math.min(page, maxPages));

        Component header = this.getHeader(currentPage, maxPages);

        if (header != null) {
            ChatUtil.send(sender, header);
        }

        int start = this.resultsPerPage * (currentPage - 1);
        int end = Math.min(start + this.resultsPerPage, results.size());

        for (int i = start; i < end; i++) {
            ChatUtil.send(sender, this.getFormat(results.get(i), i));
        }

        Component footer = this.getFooter(currentPage, maxPages);
        if (footer != null) {
            ChatUtil.send(sender, footer);
        }
    }
}
