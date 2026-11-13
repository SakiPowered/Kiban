package gg.saki.kiban.util.player.prompt;

import java.util.logging.Level;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.util.player.PlayerUtil;
import lombok.Data;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * @author ROH0N
 */
@Data
public abstract class EzPrompt<T> {

    public static final String NAME_PROMPT = "<green>Please input a name.</green> <gray>(Colors supported, limit of 48 characters)";
    public static final String IDENTIFIER_PROMPT = "<green>Please input a unique ID.</green> <gray>(Limit of 16 characters)";
    public static final String TIMEOUT_MESSAGE = "<red>You took too long to respond.";
    public static final Pattern IDENTIFIER_REGEX = Pattern.compile("[a-zA-Z_\\-0-9]*");

    protected final Consumer<T> lambda;

    protected String text = "<green>Please input a value.";
    private int limit = -1;
    private Pattern regex = null;

    private Menu menu = null;
    private boolean restoreMenu = true;
    private boolean queueMenuUpdate = false;

    private EzPrompt<?> next = null;

    private Consumer<String> failureLambda = null;
    private Predicate<String> intercept = null;

    private boolean async = false;
    private JavaPlugin plugin = null;

    private int timeout = 300;

    protected EzPrompt(Consumer<T> lambda) {
        this.lambda = lambda;
    }

    public EzPrompt<T> withText(String text) {
        this.text = text;
        return this;
    }

    public EzPrompt<T> withNextPrompt(EzPrompt<?> prompt) {
        this.next = prompt;
        return this;
    }

    public EzPrompt<T> withRegex(Pattern regex) {
        this.regex = regex;
        return this;
    }

    public EzPrompt<T> withLimit(int limit) {
        this.limit = limit;
        return this;
    }

    public EzPrompt<T> intercept(Predicate<String> intercept) {
        this.intercept = intercept;
        return this;
    }

    public EzPrompt<T> withRestoreMenu(boolean value) {
        this.restoreMenu = value;
        return this;
    }

    public EzPrompt<T> withMenuUpdate(boolean value) {
        this.queueMenuUpdate = value;
        return this;
    }

    public EzPrompt<T> onFailure(Consumer<String> use) {
        this.failureLambda = use;
        return this;
    }

    public EzPrompt<T> timeout(int timeout) {
        this.timeout = timeout;
        return this;
    }

    public EzPrompt<T> async(JavaPlugin plugin) {
        this.async = true;
        this.plugin = plugin;
        return this;
    }

    public abstract T parse(Player player, String input);

    public void start(Player player) {

        if (this.restoreMenu) {
            Menu foundMenu = Kiban.getInstance().getModule(MenuModule.class).getMenuById(player.getUniqueId());
            if (foundMenu != null) {
                this.menu = foundMenu;
                player.closeInventory();
            }
        }

        PlayerUtil.startPrompt(player, this, this.timeout, this.owner());
    }

    void sendPromptText(Player player) {
        ChatUtil.send(player, this.text);
    }

    void expire(Player player) {
        ChatUtil.send(player, TIMEOUT_MESSAGE);
    }

    void accept(Player player, String input) {

        if (this.intercept != null && this.intercept.test(input)) {
            return;
        }

        if (this.limit != -1 && input.length() > this.limit) {
            this.fail(player, input, "<red>Input text is too long! (" + input.length() + " > " + this.limit + ")");
            return;
        }

        if (this.regex != null && !this.regex.matcher(input).matches()) {
            this.fail(player, input, "<red>Input text does not match regex pattern " + ChatUtil.escape(this.regex.pattern()) + ".");
            return;
        }

        T value = this.parse(player, input);

        if (value != null) {
            if (this.async) {
                Bukkit.getServer().getScheduler().runTaskAsynchronously(this.owner(), () -> {
                    this.consume(player, input, value);
                    Bukkit.getServer().getScheduler().runTask(this.owner(), () -> this.finish(player));
                });
            } else {
                this.consume(player, input, value);
                this.finish(player);
            }
            return;
        }

        if (this.next != null) {
            this.next.start(player);
        }
    }

    private void consume(Player player, String input, T value) {
        try {
            this.lambda.accept(value);
        } catch (Exception e) {
            this.fail(player, input, "<red>Failed to handle input: <white>" + ChatUtil.escape(input));
            Kiban.getInstance().getLogger().log(Level.SEVERE, "Failed to handle prompt input from " + player.getName(), e);
        }
    }

    private void finish(Player player) {

        if (!player.isOnline()) {
            return;
        }

        if (this.menu != null && this.restoreMenu) {

            if (this.queueMenuUpdate) {
                this.menu.setRequiresUpdate(true);
                this.menu.update(player);
            }

            this.menu.open(player);
        }

        if (this.next != null) {
            this.next.start(player);
        }
    }

    private void fail(Player player, String input, String message) {
        ChatUtil.send(player, message);

        if (this.failureLambda != null) {
            this.failureLambda.accept(input);
        }
    }

    private Plugin owner() {
        return this.plugin != null ? this.plugin : Kiban.getInstance();
    }
}
