package gg.saki.kiban.menu.type.paginated.type;

import gg.saki.kiban.util.Pair;
import org.bukkit.entity.Player;
import java.util.Map;

import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.menu.type.paginated.PaginatedMenu;

/**
 * @author ROH0N
 */
public abstract class BoxMenu extends PaginatedMenu {

    @Override
    public boolean isFill(Player player, Map<Integer, Button> buttons) {
        return true;
    }

    @Override
    public int getSize(Player player, Map<Integer, Button> buttons) {
        return 5 * 9;
    }

    @Override
    public int getBackSlot() {
        return 40;
    }

    @Override
    public Pair<Integer, Integer> getPageSlots() {
        return new Pair<>(18, 26);
    }

    @Override
    public int[] getButtonSlots() {
        if (this.getOtherSize() == 9 * 3) {
            return new int[]{
                    10, 11, 12, 13, 14, 15, 16
            };
        }

        if (this.getOtherSize() == 9 * 4) {
            return new int[]{
                    10, 11, 12, 13, 14, 15, 16,
                    19, 20, 21, 22, 23, 24, 25
            };
        }

        return new int[]{
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34
        };
    }

    @Override
    public int getButtonsPerPage(Player player) {
        return this.getButtonSlots().length;
    }

    @Override
    public boolean isFillFiltered(int slot) {
        int[] slots = this.getButtonSlots();
        for (int s : slots) {
            if (s == slot) {
                return true;
            }
        }
        return false;
    }

    public static final int[] SLOTS = new int[]{
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };
}
