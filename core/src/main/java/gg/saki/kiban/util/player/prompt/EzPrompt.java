package gg.saki.kiban.util.player.prompt;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.util.player.PlayerUtil;
import lombok.Data;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.StringPrompt;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;

@Data
public abstract class EzPrompt<T> extends StringPrompt {

    public static final String NAME_PROMPT = ChatColor.GREEN + "Please input a name. " + ChatColor.GRAY + "(Colors supported, limit of 48 characters)";
    public static final String IDENTIFIER_PROMPT = ChatColor.GREEN + "Please input a unique ID. " + ChatColor.GRAY + "(Limit of 16 characters)";
    public static final Pattern IDENTIFIER_REGEX = Pattern.compile("[a-zA-Z_\\-0-9]*");

    protected final Consumer<T> lambda;

    protected String text = ChatColor.GREEN + "Please input a value.";
    private int limit = -1;
    private Pattern regex = null;

    private Menu menu = null;
    private boolean restoreMenu = true;
    private boolean queueMenuUpdate = false;

    private Prompt next = null;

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

    public EzPrompt<T> withNextPrompt(Prompt prompt) {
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

    @Override
    public String getPromptText(ConversationContext context) {
        return this.text;
    }

    @Override
    public Prompt acceptInput(ConversationContext context, String input) {

        Player player = (Player) context.getForWhom();

        if (this.intercept != null && this.intercept.test(input)) {
            return Prompt.END_OF_CONVERSATION;
        }

        if (this.limit != -1 && input.length() > this.limit) {
            player.sendRawMessage(ChatColor.RED + "Input text is too long! (" + input.length() + " > " + this.limit + ")");
            if (this.failureLambda != null) {
                this.failureLambda.accept(input);
            }
            return Prompt.END_OF_CONVERSATION;
        }

        if (this.regex != null && !this.regex.matcher(input).matches()) {
            player.sendRawMessage(ChatColor.RED + "Input text does not match regex pattern " + this.regex.pattern() + ".");
            if (this.failureLambda != null) {
                this.failureLambda.accept(input);
            }
            return Prompt.END_OF_CONVERSATION;
        }

        T value = this.parse(player, input);

        if (value != null) {

            Runnable task = () -> {

                try {
                    this.lambda.accept(value);
                } catch (Exception ex) {
                    player.sendRawMessage(ChatColor.RED + "Failed to handle input: " + ChatColor.WHITE + input);
                    if (this.failureLambda != null) {
                        this.failureLambda.accept(input);
                    }
                    ex.printStackTrace();
                }

                if (this.menu != null && this.restoreMenu) {

                    if (this.queueMenuUpdate) {
                        this.menu.setRequiresUpdate(true);
                        this.menu.update(player);
                    }

                    this.menu.open(player);
                }

            };

            if (this.async) {
                Bukkit.getServer().getScheduler().runTaskAsynchronously(this.plugin != null ? this.plugin : Kiban.getInstance(), task);
            } else {
                task.run();
            }

        }

        return this.next != null ? this.next : Prompt.END_OF_CONVERSATION;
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

        PlayerUtil.startPrompt(player, this, this.timeout);
    }

}
