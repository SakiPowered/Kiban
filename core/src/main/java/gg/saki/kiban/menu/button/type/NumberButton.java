package gg.saki.kiban.menu.button.type;

import gg.saki.kiban.menu.button.Button;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;

public abstract class NumberButton extends Button {

    private final Number leftClick;
    private final Number rightClick;
    private final Number middleClick;
    private final Number shiftLeftClick;
    private final Number shiftRightClick;
    private final Number shiftMiddleClick;

    public NumberButton(
            Number leftClick,
            Number rightClick,
            Number middleClick,
            Number shiftLeftClick,
            Number shiftRightClick,
            Number shiftMiddleClick
    ) {
        this.leftClick = leftClick;
        this.rightClick = rightClick;
        this.middleClick = middleClick;
        this.shiftLeftClick = shiftLeftClick;
        this.shiftRightClick = shiftRightClick;
        this.shiftMiddleClick = shiftMiddleClick;
    }

    public NumberButton() {
        this(1, -1, 5, 10, -10, -5);
    }

    @Override
    public void onClick(Player player, InventoryClickEvent event) {

        Number amount;
        if (event.getClick() == ClickType.LEFT) {
            amount = this.leftClick;
        } else if (event.getClick() == ClickType.SHIFT_LEFT) {
            amount = this.shiftLeftClick;
        } else if (event.getClick() == ClickType.RIGHT) {
            amount = this.rightClick;
        } else if (event.getClick() == ClickType.SHIFT_RIGHT) {
            amount = this.shiftRightClick;
        } else if (event.getClick() == ClickType.MIDDLE) {
            amount = this.middleClick;
        } else {
            amount = 0;
        }

        this.onClick(player,event,amount);
    }

    public abstract void onClick(Player player, InventoryClickEvent event, Number amount);
}
