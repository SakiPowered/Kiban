package gg.saki.kiban.menu.item;

import java.util.logging.Level;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.menu.item.button.ItemEditButton;
import gg.saki.kiban.menu.item.button.ItemToggleButton;
import gg.saki.kiban.menu.item.paginated.PaginatedItemEditorMenu;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author ROH0N
 */
@Data
@RequiredArgsConstructor
public abstract class ItemEditorMenu<T> extends Menu {

    private final Function<T, ItemEditorButton<T>> converter;
    private boolean editing = false;
    private boolean initialized = false;

    private final HashSet<UUID> viewers = new HashSet<>();

    private final long cooldown = 0L;
    private final HashMap<ItemStack, T> transferring = new HashMap<>();

    public abstract int getSize();

    public abstract String getTitle();

    public abstract Map<Integer, T> getItems();

    @Override
    public void open(Player player) {
        this.uuid = null;

        if (!this.initialized) {
            super.open(player);
            this.initialized = true;
        }

        this.viewers.add(player.getUniqueId());
        this.executeMethod(player);

        Kiban.getInstance().getModule(MenuModule.class).setMenu(player.getUniqueId(), this);
    }

    @Override
    public int getMaxSize() {
        return 999;
    }

    @Deprecated
    @Override
    public int getSize(Player player, Map<Integer, Button> buttons) {
        return this.getSize() + 9;
    }

    @Deprecated
    @Override
    public String getTitle(Player player) {
        return this.getTitle();
    }

    public Map<Integer, Button> getEditorButtons() {
        return new HashMap<>();
    }

    public Map<Integer, Button> getButtons() {

        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new ItemToggleButton(this));

        for (Map.Entry<Integer, Button> entry : this.getEditorButtons().entrySet()) {
            buttons.put(entry.getKey(), entry.getValue());
        }

        for (int i = 0; i < 9; i++) {

            if (buttons.containsKey(i)) {
                continue;
            }

            buttons.put(i, BLANK_BUTTON);
        }

        for (Map.Entry<Integer, T> entry : this.getItems().entrySet()) {
            int index = entry.getKey();
            T item = entry.getValue();

            ItemEditorButton<T> button = this.converter.apply(item);

            if (this.editing) {
                buttons.put(index + 9, new ItemEditButton(this, button));
            } else {
                buttons.put(index + 9, button);
            }

        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        return this.getButtons();
    }

    public List<Player> getAllViewers() {
        return this.viewers.stream()
                .map(Bukkit.getServer()::getPlayer)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public void addViewer(Player player) {
        this.viewers.add(player.getUniqueId());
    }

    public void removeViewer(Player player) {
        this.viewers.remove(player.getUniqueId());

        if (!this.viewers.isEmpty()) {
            return;
        }

        this.editing = false;
        this.update(player);
    }

    public void setItem(int slot, Object value) {

        if (value == null) {
            this.addTransfer(slot);

            T item = this.getItems().remove(slot);
            if (item == null) {
                return;
            }

            this.onItemRemove(slot, item);
            return;
        }

        try {
            T item = (T) value;
            this.getItems().put(slot, item);
        } catch (ClassCastException e) {
            Kiban.getInstance().getLogger().log(Level.SEVERE, "Item in slot " + slot + " has the wrong type", e);
        }
    }

    public void addTransfer(int slot) {

        T item = this.getItems().get(slot);
        if (item == null) {
            return;
        }

        ItemEditorButton<T> button = this.converter.apply(item);

        this.transferring.put(button.getRaw(), item);
    }

    public T removeTransfer(ItemStack item) {

        ItemStack transferred = null;

        for (ItemStack transfer : this.transferring.keySet()) {

            if (item.equals(transfer)) {
                transferred = transfer;
                break;
            }

        }

        if (transferred == null) {
            return null;
        }

        return this.transferring.remove(transferred);
    }

    public boolean containsKey(int index) {
        return this.getItems().containsKey(index);
    }

    public void addItem(int slot, ItemStack item, InventoryEvent event) {

        T type = this.create(item, slot);

        if (type == null) {

            if (event instanceof Cancellable) {
                ((Cancellable) event).setCancelled(true);
            }

            return;
        }

        if (this.getItems().containsKey(slot - 9)) {
            this.setItemAmount(this.getItems().get(slot - 9), item.getAmount());
        } else {
            this.setItem(slot - 9, type);
            super.getButtons().put(slot, new ItemEditButton(this, this.converter.apply(type)));
            this.onItemAdd(slot - 9, type);
        }

    }

    public void handleItems(Player player, InventoryClickEvent event) {

        if (event.getClickedInventory() == this.inventory && event.getSlot() < 9) {
            return;
        }

        if (this.cooldown != 0L && ((System.currentTimeMillis() - this.cooldown < 1000L))) {
            event.setCancelled(true);
            return;
        }

        int slot = event.getSlot() - 9;
        int rawSlot = event.getSlot();

        if (this instanceof PaginatedItemEditorMenu) {

            PaginatedItemEditorMenu<T> paginatedMenu = (PaginatedItemEditorMenu<T>) this;
            int page = paginatedMenu.getPage(player);

            if (page > 1) {

                int increment = ((page - 1) * paginatedMenu.getAmount());

                slot += increment;
                rawSlot += increment;
            }

        }

        ItemStack cursor = (event.getCursor() != null && event.getCursor().getType() != Material.AIR) ? event.getCursor() : null;
        ItemStack current = (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR) ? event.getCurrentItem() : null;

        if (event.isShiftClick()) {

            if (current == null) {
                return;
            }

            if (event.getClickedInventory() == player.getInventory()) {
                event.setCancelled(true);

                return;
            }

            if (player.getInventory().firstEmpty() == -1) {
                return;
            }

            this.setItem(slot, null);
            super.getButtons().remove(rawSlot);
            return;
        }

        if (event.getClickedInventory() != this.inventory) {
            return;
        }

        if (cursor == null && current == null) {
            return;
        }

        if (cursor != null && current == null) {

            if (!this.isAllowed(cursor)) {
                event.setCancelled(true);
                return;
            }

            T type = this.removeTransfer(cursor);

            if (type != null) {

                if (event.getAction() == InventoryAction.PLACE_ONE) {
                    this.setItemAmount(type, 1);
                }

                this.onItemSlotChange(slot, type);
            } else {
                ItemStack cloned = cursor.clone();
                if (event.getAction() == InventoryAction.PLACE_ONE) {
                    cloned.setAmount(1);
                }
                type = this.create(cloned, slot);
            }

            this.setItem(slot, type);

            if (type == null) {
                return;
            }

            super.getButtons().put(rawSlot, new ItemEditButton(this, this.converter.apply(type)));
            this.onItemAdd(slot, type);
        } else if (cursor == null && current != null) {

            if (event.getClick() == ClickType.MIDDLE) {
                return;
            }

            this.setItem(slot, null);
            super.getButtons().remove(rawSlot);
        } else if (cursor != null && current != null) {

            if (!this.isAllowed(cursor)) {
                event.setCancelled(true);
                return;
            }

            if (cursor.isSimilar(current) && cursor.getAmount() < cursor.getMaxStackSize()) {
                T item = this.getItems().get(slot);
                if (item != null) {
                    if (event.isLeftClick()) {
                        this.addToItem(item, cursor.getAmount());
                    } else if (event.isRightClick()) {
                        this.addToItem(item, 1);
                    }
                }
                return;
            }

            T type = this.removeTransfer(cursor);

            if (type != null) {
                this.onItemSlotChange(slot, type);
            } else {
                type = this.create(cursor.clone(), slot);
            }

            this.setItem(slot, null);
            this.setItem(slot, type);
            if (type != null) {
                this.onItemAdd(slot, type);
                super.getButtons().put(rawSlot, new ItemEditButton(this, this.converter.apply(type)));
            }
        }

    }

    @Override
    public void update(Player player) {

        Map<Integer, Button> buttons = super.getButtons();
        Map<Integer, Button> newButtons = this.getButtons(player);

        ItemStack[] contents = new ItemStack[this.getSize() + 9];

        for (int i = 0; i <= this.getSize() + 9; i++) {

            Button button = buttons.get(i);
            Button newButton = newButtons.get(i);

            if (button != null) {

                if (newButton == null) {
                    buttons.remove(i);
                } else {

                    boolean isSameType = button.getClass() == newButton.getClass();
                    boolean isSameValue = button.equals(newButton);

                    if (isSameType && isSameValue) {
                        newButtons.put(i, button);
                    } else if (isSameType && !isSameValue) {
                        newButtons.put(i, button);
                    } else {
                        newButtons.put(i, newButton);
                    }

                    contents[i] = newButtons.get(i).getItem(player);
                }

            } else if (newButton != null) {
                contents[i] = newButton.getItem(player);
            }

        }

        super.getButtons().clear();
        super.getButtons().putAll(newButtons);
        this.inventory.setContents(contents);
        this.setRequiresUpdate(false);

        this.viewers.stream()
                .map(Bukkit.getServer()::getPlayer)
                .filter(Objects::nonNull)
                .forEach(it -> Kiban.getAI().getNmsAI().updateInventoryWithoutEvent(it, this.inventory));
    }

    public abstract T create(ItemStack item, int slot);

    public abstract void addToItem(T item, int amount);

    public abstract void setItemAmount(T item, int amount);

    public boolean isAllowed(ItemStack item) {
        return true;
    }

    public void onItemAdd(int slot, T item) {
    }

    public void onItemRemove(int slot, T item) {
    }

    public void onItemSlotChange(int slot, T item) {
    }
}
