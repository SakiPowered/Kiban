package gg.saki.kiban.menu.type.paginated;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.menu.button.type.BackButton;
import gg.saki.kiban.menu.type.paginated.button.PaginatedButton;
import gg.saki.kiban.util.Pair;
import lombok.Data;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

@Data
public abstract class PaginatedMenu extends Menu {

    private int pages = 1;
    private int amount = 18;
    private int current = 1;

    private Menu backMenu = null;

    public int getPage() {
        return this.current;
    }

    public void setPage(int page, Player player) {
        this.current = Math.max(1, page);
        this.update(player);
    }

    public int getPages() {
        return this.pages;
    }

    public PaginatedMenu withBackMenu(Menu menu) {
        this.backMenu = menu;
        return this;
    }

    public int getBackSlot() {
        return 4;
    }

    public Pair<Integer, Integer> getPageSlots() {
        return new Pair<>(0, 8);
    }

    public int[] getButtonSlots() {
        return new int[0];
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {

        Map<Integer, Button> toReturn = new HashMap<>();

        int[] slots = this.getButtonSlots();
        Map<Integer, Button> buttons = this.getPagedButtons(player);

        this.amount = this.getButtonsPerPage(player);
        this.pages = this.calculatePages(
                buttons,
                this.amount);

        if (this.current > this.pages) {
            this.current = this.pages;
        }

        Pair<Integer, Integer> pageSlots = this.getPageSlots();
        if (pageSlots != null) {
            toReturn.put(pageSlots.getFirst(), new PaginatedButton(-1, this));
            toReturn.put(pageSlots.getSecond(), new PaginatedButton(1, this));
        }

        if (this.backMenu != null) {
            toReturn.put(this.getBackSlot(), new BackButton(this.backMenu));
        }

        int range = (int) ((this.current - 1) * (double) this.amount);
        int maxRange = (int) (this.current * (double) this.amount);

        int index = 0;

        for (Integer it : buttons.keySet()) {
            if (it >= range && it < maxRange) {
                if (slots.length == 0) {
                    toReturn.put((9 + it) - range, buttons.get(it));
                } else {
                    if (index > (slots.length - 1)) {
                        index = 0;
                    }

                    toReturn.put(slots[index++], buttons.get(it));
                }
            }
        }

        toReturn.putAll(this.getStaticButtons(player));

        return toReturn;
    }

    private int calculatePages(Map<Integer, Button> buttons, int amount) {

        int toReturn = buttons.size() / amount;

        if (buttons.size() - (amount * toReturn) > 0) {
            toReturn++;
        }

        return Math.max(1, toReturn);
    }

    public abstract Map<Integer, Button> getPagedButtons(Player player);
    public abstract int getButtonsPerPage(Player player);

    public Map<Integer, Button> getStaticButtons(Player player) {
        return new HashMap<>();
    }

    public void open(Player player, int page) {

        if (page == 1) {
            super.open(player);
            return;
        }

        this.setPage(page, player);
        Kiban.getInstance().getModule(MenuModule.class).setMenu(player.getUniqueId(), this);
    }

}
