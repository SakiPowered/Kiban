package gg.saki.kiban.menu.button.type;

import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.util.conversation.ConversationBuilder;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import java.util.function.BiPredicate;

public abstract class EditButton<T> extends Button {

    private final T t;
    private final String trait;
    private final ItemStack itemStack;
    private final BiPredicate<T,ClickType> predicate;

    public ConversationBuilder conversation = null;

    public EditButton(T t, String trait, ItemStack itemStack, BiPredicate<T,ClickType> predicate) {
        this.t = t;
        this.trait = trait;
        this.itemStack = itemStack;
        this.predicate = predicate;
    }

    public EditButton(T t,String trait,ItemStack itemStack,BiPredicate<T, ClickType> predicate,ConversationBuilder conversation) {
        this(t,trait,itemStack,predicate);
        this.conversation = conversation;
    }

    @Override
    public ItemStack getItem(Player player) {
        return itemStack;
    }

    @Override
    public void onClick(Player player,InventoryClickEvent event) {

        if(!this.predicate.test(t,event.getClick())) {

            if (this.conversation != null) {
                this.conversation.build(player);
            }

            return;
        }

    }

}
