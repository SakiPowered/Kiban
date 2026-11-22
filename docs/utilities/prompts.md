---
description: Ask a player to type a value in chat, with validation, timeouts and chaining.
icon: keyboard
---

# Chat prompts

A prompt asks the player to type something in chat. Their next message is captured (it isn't sent
to chat), checked, and passed to your code.

```java
new InputPrompt(name -> Pets.rename(player, name))
        .withText("<green>Type a new name for your pet.")
        .withLimit(16)
        .start(player);
```

{% hint style="info" %}
For a cleaner screen, use a [`TextInputDialog`](../modules/menus/dialogs.md#textinputdialog)
instead. Prompts are best when you want the player to stay in the game, or on clients that don't
support dialogs.
{% endhint %}

## Prompt types

| Prompt | Gives you | Accepts |
| --- | --- | --- |
| `InputPrompt` | `String` | Any text |
| `NumberPrompt` | `Number` | Numbers like `5`, `-2.5` or `1,000` |
| `DurationPrompt` | `Long` (milliseconds) | Durations like `30s`, `5m` or `1h30m` |
| `DatePrompt` | `Date` | Dates in the format `dd-M-yyyy hh:mm:ss` |

```java
new NumberPrompt(amount -> Bank.deposit(player, amount.doubleValue()))
        .withText("<green>How much do you want to deposit?")
        .start(player);

new DurationPrompt(duration -> Mutes.mute(target, duration))
        .withText("<green>How long should the mute last? <gray>(e.g. 30m, 1d)")
        .start(player);
```

## Options

Every method returns the prompt, so you can chain them before `start`:

| Method | Default | What it does |
| --- | --- | --- |
| `withText(text)` | depends on the type | The message asking for input |
| `withLimit(chars)` | none | The most characters allowed |
| `withRegex(pattern)` | none | Only accept input that matches |
| `timeout(seconds)` | `300` | Give up after this many seconds |
| `onFailure(input -> ...)` | none | Runs when input is too long or doesn't match the regex |
| `intercept(input -> ...)` | none | Return `true` to swallow the input without using it |
| `withNextPrompt(prompt)` | none | Start another prompt after this one |
| `withRestoreMenu(false)` | `true` | Don't reopen the menu the player had open |
| `withMenuUpdate(true)` | `false` | Redraw that menu before reopening it |
| `async(plugin)` | off | Run your code off the main thread |

## Menus

If the player has a [menu](../modules/menus/README.md) open, starting a prompt closes it, and it
reopens after they answer. Turn that on with `withMenuUpdate(true)` so the menu shows the new value:

```java
@Override
public void onClick(Player player, InventoryClickEvent event) {
    new InputPrompt(name -> Shops.rename(player, name))
            .withText(EzPrompt.NAME_PROMPT)
            .withLimit(48)
            .withMenuUpdate(true)
            .start(player);
}
```

[`EditButton`](../modules/menus/buttons.md#editbutton) does this for you.

## Validation

```java
new InputPrompt(id -> Arenas.create(id))
        .withText(EzPrompt.IDENTIFIER_PROMPT)
        .withRegex(EzPrompt.IDENTIFIER_REGEX) // letters, numbers, _ and -
        .withLimit(16)
        .onFailure(input -> ChatUtil.send(player, "<gray>Try again with /arena create."))
        .start(player);
```

When input fails a check, the player gets an error message, `onFailure` runs, and the prompt ends.

### Cancelling

Use `intercept` to let players back out:

```java
new InputPrompt(reason -> Reports.create(player, target, reason))
        .withText("<green>Type a reason, or <red>cancel</red> to stop.")
        .intercept(input -> {
            if (input.equalsIgnoreCase("cancel")) {
                ChatUtil.send(player, "<red>Report cancelled.");
                return true;
            }

            return false;
        })
        .start(player);
```

## Chaining prompts

`withNextPrompt` asks several questions in a row:

```java
NewWarp warp = new NewWarp(player.getLocation());

new InputPrompt(warp::setName)
        .withText("<green>Step 1/2: <gray>Name the warp.")
        .withNextPrompt(new InputPrompt(warp::setPermission)
                .withText("<green>Step 2/2: <gray>Who can use it? <gray>(a permission)")
                .withNextPrompt(new InputPrompt(input -> Warps.save(warp)).withText("<gray>Type anything to save.")))
        .start(player);
```

## Constants

| Constant | Value |
| --- | --- |
| `EzPrompt.NAME_PROMPT` | "Please input a name. (Colors supported, limit of 48 characters)" |
| `EzPrompt.IDENTIFIER_PROMPT` | "Please input a unique ID. (Limit of 16 characters)" |
| `EzPrompt.IDENTIFIER_REGEX` | Letters, numbers, `_` and `-` |

## Custom prompts

Extend `EzPrompt` and implement `parse`. Return `null` for invalid input:

```java
public class PlayerPrompt extends EzPrompt<Player> {

    public PlayerPrompt(Consumer<Player> lambda) {
        super(lambda);
        this.setText("<green>Type a player's name.");
    }

    @Override
    public Player parse(Player player, String input) {
        Player target = Bukkit.getPlayerExact(input);

        if (target == null) {
            ChatUtil.send(player, "<red>That player isn't online.");
        }

        return target;
    }
}
```
