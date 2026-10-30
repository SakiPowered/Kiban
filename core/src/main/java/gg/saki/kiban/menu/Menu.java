package gg.saki.kiban.menu;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.menu.button.type.LoadingButton;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.item.ItemBuilder;
import lombok.Data;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

@Data
public abstract class Menu {

    public UUID uuid = null;
    public boolean autoRefresh = false;
    public int autoRefreshTick = 20;

    private int size = 0;
    private boolean fill = false;
    private String title = "";

    boolean closed = false;
    boolean requiresUpdate = false;

    boolean reopening = false;

    private Map<Integer, Button> buttons = new HashMap<>();
    public Inventory inventory;

    public void onClose(Player player) {}

    public void open(Player player) {

        if (this.uuid != null) {
            this.executeMethod(player);
            this.update(player);

            Kiban.getInstance().getModule(MenuModule.class).setMenu(player.getUniqueId(), this);
            return;
        }

        Map<Integer, Button> buttons = this.getButtons(player);

        this.uuid = player.getUniqueId();
        this.size = this.getSize(player, buttons);
        this.title = this.getTitle(player);

        this.fill = this.isFill(player, buttons);
        this.autoRefresh = this.isRefresh(player, buttons);

        if (this.size > this.getMaxSize()) {
            this.size = this.getMaxSize();
        }

        if (this.title.length() > 32) {
            this.title = this.title.substring(0, 32);
        }

        this.buttons.putAll(buttons);

        this.inventory = this.createInventory(player, this.size, this.title);

        for (int i = 0; i < this.size; i++) {

            if (i > this.size) {
                break;
            }

            if (this.fill && !buttons.containsKey(i)) {

                if (this.isFillFiltered(i)) {
                    continue;
                }

                buttons.put(i, BLANK_BUTTON);
            }

            Button button = this.buttons.get(i);

            if (button == null) {

                if (this.fill && !this.isFillFiltered(i)) {
                    this.inventory.setItem(i, BLANK_BUTTON_ITEM);
                }

                continue;
            }

            this.inventory.setItem(i, button.getItem(player));
        }

        this.executeMethod(player);

        Kiban.getInstance().getModule(MenuModule.class).setMenu(player.getUniqueId(), this);
    }

    public Button getButton(int slot) {
        return this.buttons.get(slot);
    }

    public void update(Player player) {

        Map<Integer, Button> buttons = this.buttons;
        Map<Integer, Button> newButtons = this.getButtons(player);
        boolean itemUpdate = this.requiresUpdate;

        int limit = Math.max(this.size, this.getSize(player, newButtons));
        for (int i = 0; i <= limit; i++) {

            Button button = buttons.get(i);
            Button newButton = newButtons.get(i);

            if (button != null) {

                if (newButton == null) {
                    buttons.remove(i);
                } else {
                    button.onRefresh();

                    boolean isSameType = button.getClass() == newButton.getClass();
                    boolean isSameValue = Objects.equals(button, newButton);

                    if (isSameType && isSameValue) {
                        if (button.debug) {
                            System.out.println(button.getClass().getSimpleName() + " || ignore");
                        }
                        continue;
                    } else if (isSameType && !isSameValue) {
                        if (button.debug) {
                            System.out.println(button.getClass().getSimpleName() + " || new button");
                        }
                        newButtons.put(i, button);
                    } else {
                        if (button.debug) {
                            System.out.println(button.getClass().getSimpleName() + " || keep button");
                        }
                        newButtons.put(i, newButton);
                    }

                    itemUpdate = true;
                }
            }
        }

        int size = Math.min(this.getSize(player, buttons), this.getMaxSize());
        String title = this.getTitle(player);
        boolean fill = this.isFill(player, buttons);

        if (size > this.getMaxSize()) {
            size = this.getMaxSize();
        }

        if (title.length() > 32) {
            title = title.substring(0, 32);
        }

        boolean inventoryUpdate = false;

        if (!this.title.equals(title) || this.size != size) {
            inventoryUpdate = true;
            this.inventory = this.createInventory(player, size, title);
        }

        if (this.buttons.size() != buttons.size()) {
            itemUpdate = true;
        }

        if (itemUpdate) {
            ItemStack[] array = new ItemStack[size];

            for (int i = 0; i < size; i++) {
                if (newButtons.containsKey(i)) {
                    array[i] = newButtons.get(i).getItem(player);
                } else if (fill && !this.isFillFiltered(i)) {
                    array[i] = BLANK_BUTTON_ITEM;
                }
            }

            this.inventory.setContents(array);
        }

        if (inventoryUpdate || itemUpdate) {
            this.reopening = inventoryUpdate;
            try {
                Kiban.getAI().getNmsAI().rebindActiveInventory(
                        player,
                        this.inventory,
                        Arrays.asList(this.inventory.getContents())
                );
            } finally {
                this.reopening = false;
            }
        }

        this.size = size;
        this.fill = fill;
        this.title = title;
        this.buttons = newButtons;
        this.requiresUpdate = false;
    }

    public int getMaxSize() {
        return 6 * 9;
    }

    public Inventory createInventory(Player player, int size, String title) {
        return Bukkit.createInventory(player, size, ChatUtil.legacy(title));
    }

    public abstract String getTitle(Player player);
    public abstract Map<Integer, Button> getButtons(Player player);

    public boolean isFill(Player player, Map<Integer, Button> buttons) {
        return false;
    }

    public boolean isRefresh(Player player, Map<Integer, Button> map) {
        return false;
    }

    public boolean isAllowedToInsertItem(Player player, int slot, ItemStack item, boolean shift) {
        return false;
    }

    public boolean isInventoryMechanicAllowed(Player player) {
        return false;
    }

    public int getSize(Player player, Map<Integer, Button> buttons) {
        int maxSlot = 0;
        if (!buttons.isEmpty()) {
            maxSlot = buttons.keySet().stream().max(Integer::compareTo).orElse(0);
        }
        return (int) (Math.ceil(((maxSlot) + 1) / 9.0) * 9.0);
    }

    public boolean isFillFiltered(int slot) {
        return false;
    }

    public Map<Integer, Button> getPendingButtons() {
        return this.buttons.entrySet().stream()
                .filter(entry -> entry.getValue() instanceof LoadingButton && !((LoadingButton) entry.getValue()).isCompleted())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public void executeMethod(Player player) {
        try {
            Kiban.getAI().getNmsAI().openInventory(player, this.inventory, true);
        } catch (Exception ex) {
            Bukkit.getLogger().info("Failed to open menu for " + player.getName() + " " + ex.getCause());
            ex.printStackTrace();
        }
    }

    public void onUpdate() {}

    public void queueUpdate() {
        this.requiresUpdate = true;
    }

    public int getSlot(int x, int y) {
        return (9 * y) + x;
    }

    public int getOtherSize() {
        return this.size;
    }

    public static final String LINE = "<gray><st>" + StringUtils.repeat(" ", 27) + "</st></gray>";

    public static final Button BLANK_BUTTON = Button.fromItem(ItemBuilder.of(Material.AIR).stainedGlassPane(DyeColor.BLACK).name(" ").build());
    public static final ItemStack BLANK_BUTTON_ITEM = ItemBuilder.of(Material.AIR).stainedGlassPane(DyeColor.BLACK).name(" ").build();
}
