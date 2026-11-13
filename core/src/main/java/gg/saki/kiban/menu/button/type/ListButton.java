package gg.saki.kiban.menu.button.type;

import gg.saki.kiban.menu.type.ConfirmMenu;
import gg.saki.kiban.util.callback.Callback;
import gg.saki.kiban.util.item.ItemBuilder;
import gg.saki.kiban.menu.Menu;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import gg.saki.kiban.util.Pair;

/**
 * @author ROH0N
 */
@Data
public abstract class ListButton<T> extends LoadingButton {

    private final int length;
    private final int characterLimit;

    protected List<T> items = new ArrayList<>();

    protected int index = 0;
    protected T selectedItem = null;

    public ListButton(Menu menu, int length, int characterLimit) {
        super(menu, 20L);
        this.length = length;
        this.characterLimit = characterLimit;
    }

    public abstract List<T> getList();

    public abstract Runnable addItem(T item, Player player);
    public abstract Runnable removeItem(T item, Player player);

    public abstract boolean isModifiable();

    public abstract void startAddPrompt(Player player, Callback<T> callback);

    public abstract Pair<String, String> getTextFormat(T item);

    public abstract ItemStack getItemStack(Player player);
    public abstract List<String> getDescription(Player player);
    public abstract List<String> getEmptyDescription(Player player);

    public List<String> getExtraDescription(Player player) {
        return Collections.emptyList();
    }

    public List<Component> getExtraComponents(Player player) {
        return Collections.emptyList();
    }

    public Component dropKeybindLore(TextColor color, String suffix) {
        return Component.text("Drop (")
                .color(color)
                .append(Component.keybind("key.drop"))
                .append(Component.text(") " + suffix))
                .decoration(TextDecoration.ITALIC, false);
    }

    @Override
    public ItemStack getLoadedItem(Player player) {
        this.refreshState();

        List<String> lore = new ArrayList<>();

        lore.add(" ");
        lore.addAll(this.items.isEmpty() ? this.getEmptyDescription(player) : this.getDescription(player));

        if (!this.items.isEmpty()) {

            int startIndex = (this.index < (this.length / 2)) ? 0 : this.index - (this.length / 2);
            int endIndexLimit = this.index + (this.length / 2) + 1;

            List<IndexedValue<T>> looping = new ArrayList<>();
            List<IndexedValue<T>> leftover = new ArrayList<>();

            for (int i = 0; i < this.items.size(); i++) {
                IndexedValue<T> iv = new IndexedValue<>(i, this.items.get(i));
                if (i >= startIndex && i < endIndexLimit) {
                    looping.add(iv);
                } else {
                    leftover.add(iv);
                }
            }

            List<IndexedValue<T>> top = new ArrayList<>();
            List<IndexedValue<T>> bottom = new ArrayList<>();

            if (!looping.isEmpty()) {
                int firstLoopingIndex = looping.get(0).index;
                for (IndexedValue<T> iv : leftover) {
                    if (iv.index < firstLoopingIndex) {
                        top.add(iv);
                    } else {
                        bottom.add(iv);
                    }
                }
            }

            if (!top.isEmpty()) {
                lore.add("<gray>" + (looping.get(0).index - 1) + ". <white>" + top.size() + " more..");
            }

            for (IndexedValue<T> it : looping) {

                Pair<String, String> format = this.getTextFormat(it.value);
                String text = format.getFirst();
                boolean exceededLimit = text.length() > this.characterLimit;

                if (exceededLimit) {
                    text = text.substring(0, this.characterLimit);
                }

                lore.add((this.index == it.index ? "<green>" : "<gray>") + (it.index + 1) + ". <white>" + text + "<reset><white>" + (exceededLimit ? ".." : "") + " " + format.getSecond());
            }

            if (!bottom.isEmpty()) {
                lore.add("<gray>" + (looping.get(looping.size() - 1).index + 1) + ". <white>" + bottom.size() + " more..");
            }

        }

        lore.add(" ");

        if (this.isModifiable()) {
            lore.add("<green>Shift Left click to add a item");
            lore.add("<red>Shift Right click to delete a item");
        }

        lore.add("<yellow>Left and right click to scroll");
        lore.addAll(this.getExtraDescription(player));

        ItemBuilder builder = ItemBuilder.copyOf(this.getItemStack(player));

        List<Component> extraComponents = this.getExtraComponents(player);
        if (extraComponents.isEmpty()) {
            builder.lore(lore);
        } else {
            builder.loreWithComponents(lore, extraComponents);
        }

        return builder.build();
    }

    @Override
    public void onLoadedClick(Player player, InventoryClickEvent event) {
        this.refreshState();

        if (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT) {

            if (!this.isModifiable()) {
                return;
            }

            if (event.getClick() == ClickType.SHIFT_LEFT) {
                this.startAddPrompt(player, new Callback<T>() {
                    @Override
                    public void callback(T callback) {
                        ListButton.this.execute(player, ListButton.this.addItem(callback, player));
                    }
                });
                return;
            }

            new ConfirmMenu("Delete?", new Predicate<Boolean>() {
                @Override
                public boolean test(Boolean value) {
                    if (value) {
                        ListButton.this.execute(player, ListButton.this.removeItem(ListButton.this.items.get(ListButton.this.index), player));
                    }

                    ListButton.this.getMenu().open(player);
                    ListButton.this.getMenu().queueUpdate();
                    return value;
                }
            }, this.menu) {}.open(player);
            return;
        }

        if (event.getClick() == ClickType.LEFT) {

            if (this.index >= this.items.size() - 1) {
                this.setIndex(0);
            } else {
                this.setIndex(this.index + 1);
            }

        } else if (event.getClick() == ClickType.RIGHT) {
            this.setIndex(Math.max(this.index - 1, 0));
        }

        this.getMenu().queueUpdate();
    }

    @Override
    public void onLoadingClick(Player player, InventoryClickEvent event) {
    }

    @Override
    public boolean isRefresh(Player player) {
        return true;
    }

    @Override
    public boolean isRefreshDominant() {
        return true;
    }

    private void refreshState() {
        this.items = new ArrayList<>(this.getList());

        if (this.index > this.items.size() - 1) {
            this.index = this.items.size() - 1;
        }

        this.index = Math.max(0, this.index);

        this.selectedItem = this.items.isEmpty() ? null : this.items.get(this.index);
    }

    private void setIndex(int index) {
        this.index = index;
        this.selectedItem = this.items.isEmpty() ? null : (index > this.items.size() - 1 ? this.items.get(this.items.size() - 1) : this.items.get(this.index));
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ListButton<?>)) {
            return false;
        }

        ListButton<?> that = (ListButton<?>) other;
        return this.index == that.index && Objects.equals(this.selectedItem, that.selectedItem);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.index, this.selectedItem);
    }

    @AllArgsConstructor
    private static class IndexedValue<T> {
        final int index;
        final T value;
    }

}
