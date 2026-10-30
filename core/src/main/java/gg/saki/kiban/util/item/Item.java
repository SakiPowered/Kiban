package gg.saki.kiban.util.item;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
public class Item {

    private final Material material;
    private final short data;

    public Item(Material material, short data) {
        this.material = material;
        this.data = data;
    }

    public String getName() {
        return ItemUtil.getName(this.toItemStack());
    }

    public boolean matches(ItemStack item) {
        return ItemType.of(this.material, this.data).matches(item);
    }

    public ItemStack toItemStack() {
        return new ItemStack(this.material, 1, this.data);
    }
}
