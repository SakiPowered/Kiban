package gg.saki.kiban.menu.item.paginated;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.menu.item.ItemEditorButton;
import gg.saki.kiban.menu.item.ItemEditorMenu;
import gg.saki.kiban.menu.item.button.ItemEditButton;
import gg.saki.kiban.menu.item.button.ItemToggleButton;
import gg.saki.kiban.util.bukkit.ChatUtil;
import lombok.Data;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.lang.NullPointerException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Data
public abstract class PaginatedItemEditorMenu<T> extends ItemEditorMenu<T> {

    public int amount = 18;

    private final HashMap<Integer, ItemEditorMenu<T>> pages = new HashMap<>();
    private final HashMap<UUID, Integer> pagesByViewers = new HashMap<>();

    public PaginatedItemEditorMenu(Function<T, ItemEditorButton<T>> converter) {
        super(converter);
        this.pages.put(1, this);
        this.pages.put(2, new PagedItemEditorMenu(2));
    }

    public int getPage(Player player) {
        Integer page = this.pagesByViewers.get(player.getUniqueId());
        return page != null ? page : 1;
    }

    public void setPage(int page, Player player) {
        this.pagesByViewers.put(player.getUniqueId(), page);
        this.loadOrCreatePage(page);
        this.update(player);
    }

    @Override
    public void addViewer(Player player) {
        this.pagesByViewers.put(player.getUniqueId(), 1);
        super.addViewer(player);
    }

    @Override
    public void removeViewer(Player player) {
        super.removeViewer(player);
        this.pagesByViewers.remove(player.getUniqueId());
    }

    @Deprecated
    @Override
    public Map<Integer, Button> getButtons() {
        return this.getButtons(1);
    }

    @Override
    public Map<Integer, Button> getEditorButtons() {
        Map<Integer, Button> buttons = new HashMap<>();
        buttons.put(8, new PaginatedItemEditorButton(1, 1, this));
        return buttons;
    }

    public int[] getButtonSlots() {
        return new int[0];
    }

    public Map<Integer, Button> getButtons(int page) {
        ItemEditorMenu<T> menu;
        if (page == 1) {
            menu = this;
        } else {
            menu = this.pages.get(page);
            if (menu == null) throw new NullPointerException();
        }

        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new ItemToggleButton(this));

        this.amount = this.getSize();

        for (Map.Entry<Integer, Button> entry : menu.getEditorButtons().entrySet()) {
            buttons.put(entry.getKey(), entry.getValue());
        }

        for (int i = 0; i < 9; i++) {
            if (buttons.containsKey(i)) {
                continue;
            }
            buttons.put(i, BLANK_BUTTON);
        }

        int[] slots = this.getButtonSlots();
        int range = (int) ((page - 1) * (double) this.amount);
        int maxRange = (int) (page * (double) this.amount);

        final int[] indexWrapper = {0};

        this.getItems().keySet().stream()
                .filter(it -> it >= range && it < maxRange)
                .forEach(it -> {
                    T item = this.getItems().get(it);
                    if (item == null) throw new NullPointerException();

                    ItemEditorButton<T> converted = this.getConverter().apply(item);
                    Button button;

                    if (this.isEditing()) {
                        button = new ItemEditButton(this, converted);
                    } else {
                        button = converted;
                    }

                    if (slots.length == 0) {
                        buttons.put((9 + it) - range, button);
                    } else {
                        if (indexWrapper[0] > (slots.length - 1)) {
                            indexWrapper[0] = 0;
                        }
                        buttons.put(slots[indexWrapper[0]++], button);
                    }
                });

        return buttons;
    }

    public void open(Player player, int page) {
        if (page == 1) {
            super.open(player);
            return;
        }

        this.setPage(page, player);
        Kiban.getInstance().getModule(MenuModule.class).setMenu(player.getUniqueId(), this);
    }

    @Override
    public void update(Player player) {
        Integer pageObj = this.pagesByViewers.get(player.getUniqueId());
        int page = pageObj != null ? pageObj : 1;

        ItemEditorMenu<T> menu;
        if (page == 1) {
            menu = this;
        } else {
            menu = this.pages.get(page);
            if (menu == null) throw new NullPointerException();
        }

        Map<Integer, Button> buttons = menu.getButtons();
        Map<Integer, Button> newButtons = this.getButtons(page);

        ItemStack[] contents = new ItemStack[this.getSize() + 9];

        for (int i = 0; i <= this.getSize() + 9; i++) {
            Button button = buttons.get(i);
            Button newButton = newButtons.get(i);

            if (button != null) {
                if (newButton == null) {
                    buttons.remove(i);
                } else {
                    boolean isSameType = button.getClass().equals(newButton.getClass());
                    boolean isSameValue = button.equals(newButton);

                    if (isSameType && isSameValue) {
                        newButtons.put(i, button);
                    } else if (isSameType && !isSameValue) {
                        newButtons.put(i, button);
                    } else {
                        newButtons.put(i, newButton);
                    }

                    Button finalButton = newButtons.get(i);
                    if (finalButton != null) {
                        contents[i] = finalButton.getItem(player);
                    }
                }
            }
        }

        boolean initialized = true;

        if (menu instanceof PaginatedItemEditorMenu.PagedItemEditorMenu) {
            PagedItemEditorMenu pagedMenu = (PagedItemEditorMenu) menu;
            if (!pagedMenu.initialized) {
                pagedMenu.setInventory(Bukkit.createInventory(null, contents.length, ChatUtil.legacy(this.getTitle())));
                pagedMenu.initialized = true;
                initialized = false;
            }
        }

        menu.getButtons().clear();
        menu.getButtons().putAll(newButtons);
        menu.getInventory().setContents(contents);
        menu.setRequiresUpdate(false);

        if (!initialized) {
            Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> {
                System.out.println("init " + page);
                this.executeMethod(player);
            });
        } else {
            this.pagesByViewers.entrySet().stream()
                    .filter(entry -> entry.getValue() == page)
                    .map(entry -> Bukkit.getServer().getPlayer(entry.getKey()))
                    .filter(p -> p != null)
                    .forEach(it -> {
                        System.out.println("update " + page);
                        Kiban.getAI().getNmsAI().updateInventoryWithoutEvent(it, menu.getInventory());
                    });
        }
    }

    private void loadOrCreatePage(int page) {
        if (this.pages.containsKey(page)) {
            return;
        }

        PagedItemEditorMenu menu = new PagedItemEditorMenu(page);
        this.pages.put(page, menu);
    }

    public class PagedItemEditorMenu extends ItemEditorMenu<T> {

        private final int page;
        private final PaginatedItemEditorMenu<T> parent;
        public boolean initialized = false;

        public PagedItemEditorMenu(int page) {
            super(PaginatedItemEditorMenu.this.getConverter());
            this.page = page;
            this.parent = PaginatedItemEditorMenu.this;
        }

        public PagedItemEditorMenu(int page, PaginatedItemEditorMenu<T> parent) {
            super(parent.getConverter());
            this.page = page;
            this.parent = parent;
        }

        @Override
        public int getSize() {
            return PaginatedItemEditorMenu.this.getSize();
        }

        @Override
        public String getTitle() {
            return PaginatedItemEditorMenu.this.getTitle();
        }

        @Override
        public Map<Integer, T> getItems() {
            return PaginatedItemEditorMenu.this.getItems();
        }

        @Override
        public T create(ItemStack item, int slot) {
            return PaginatedItemEditorMenu.this.create(item, slot);
        }

        @Override
        public void setItemAmount(T item, int amount) {
            PaginatedItemEditorMenu.this.setItemAmount(item, amount);
        }

        @Override
        public void addToItem(T item, int amount) {
            PaginatedItemEditorMenu.this.addToItem(item, amount);
        }

        @Override
        public Map<Integer, Button> getEditorButtons() {
            Map<Integer, Button> buttons = new HashMap<>();
            buttons.put(0, new PaginatedItemEditorButton(this.page, -1, this.parent));
            buttons.put(8, new PaginatedItemEditorButton(this.page, 1, this.parent));
            return buttons;
        }

        @Override
        public Map<Integer, Button> getButtons() {
            return this.parent.getButtons(this.page);
        }
    }
}
