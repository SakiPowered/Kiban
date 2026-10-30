package gg.saki.kiban.util.bukkit;

import mkremins.fanciful.FancyMessage;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public abstract class PageBuilder<T> {

    private int resultsPerPage;

    public PageBuilder(int resultsPerPage) {
        this.resultsPerPage = resultsPerPage;
        if (this.resultsPerPage <= 0) {
            this.resultsPerPage = 10;
        }
    }

    public abstract FancyMessage getFormat(T t, int index);

    public abstract FancyMessage getHeader(int page, int maxPages);

    public abstract FancyMessage getFooter(int page, int maxPages);

    public abstract String getEmptyResultMessage();

    public void send(CommandSender sender, int page, Collection<T> results) {
        this.send(sender, page, new ArrayList<>(results));
    }

    public void send(CommandSender sender, int page, List<T> results) {

        if (results.isEmpty()) {
            sender.sendMessage(this.getEmptyResultMessage());
            return;
        }

        int maxPages = results.size() / this.resultsPerPage + 1;

        int currentPage = page <= 0 ? 1 : (page > maxPages ? maxPages : page);

        FancyMessage header = this.getHeader(currentPage, maxPages);
        if (header != null) {
            header.send(sender);
        }

        int i = this.resultsPerPage * (currentPage - 1);

        while (i < this.resultsPerPage * currentPage && i < results.size()) {
            this.getFormat(results.get(i), i).send(sender);
            ++i;
        }

        FancyMessage footer = this.getFooter(currentPage, maxPages);
        if (footer != null) {
            footer.send(sender);
        }
    }

}
