package gg.saki.kiban.menu.dialog.type;

import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.dialog.DialogButton;
import gg.saki.kiban.menu.dialog.DialogMenu;
import gg.saki.kiban.menu.dialog.button.DialogActionButton;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * @author ROH0N
 */
@RequiredArgsConstructor
public class ConfirmDialog extends DialogMenu {

    private final String title;
    private final Consumer<Player> onConfirm;

    private List<String> body = Collections.emptyList();
    private Consumer<Player> back = null;

    public ConfirmDialog withBody(String... lines) {
        this.body = Arrays.asList(lines);
        return this;
    }

    public ConfirmDialog withBack(DialogMenu menu) {
        this.back = menu::open;
        return this;
    }

    public ConfirmDialog withBack(Menu menu) {
        this.back = menu::open;
        return this;
    }

    @Override
    public String getTitle(Player player) {
        return this.title;
    }

    @Override
    public List<String> getBody(Player player) {
        return this.body;
    }

    @Override
    public List<DialogButton> getButtons(Player player) {
        return Collections.emptyList();
    }

    @Override
    public DialogButton getConfirmButton(Player player) {
        return new DialogActionButton("<green>Confirm", clicker -> {
            this.onConfirm.accept(clicker);

            if (this.isOpen(clicker)) {
                this.leave(clicker);
            }
        });
    }

    @Override
    public DialogButton getExitButton(Player player) {
        return new DialogActionButton("<red>Cancel", this::leave);
    }

    private void leave(Player player) {
        if (this.back != null) {
            this.back.accept(player);
        } else {
            this.close(player);
        }
    }
}
