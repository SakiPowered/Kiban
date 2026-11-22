---
description: Native dialog screens with buttons, text fields, toggles, sliders and dropdowns.
icon: window-maximize
---

# Dialogs

Dialogs use Minecraft's native dialog screen (1.21.6+). Unlike a chest menu, a dialog can have
text fields, toggles, sliders and dropdowns, and it doesn't touch the player's inventory.

A dialog is made of:

| Part | Method | Required |
| --- | --- | --- |
| Title | `getTitle(player)` | yes |
| Body text | `getBody(player)` | no |
| [Inputs](#inputs) | `getInputs(player)` | no |
| [Buttons](#buttons) | `getButtons(player)` | yes (can be empty) |
| Exit button | `getExitButton(player)` | no. Defaults to a red **Close** |
| Confirm button | `getConfirmButton(player)` | no |

## Your first dialog

```java
public class WelcomeDialog extends DialogMenu {

    @Override
    public String getTitle(Player player) {
        return "<gold>Welcome to Saki!";
    }

    @Override
    public List<String> getBody(Player player) {
        return List.of(
                "<gray>Thanks for joining, <white>" + player.getName() + "<gray>.",
                "<gray>Pick a mode to get started."
        );
    }

    @Override
    public List<DialogButton> getButtons(Player player) {
        return List.of(
                new DialogActionButton("<green>Survival", clicker -> clicker.performCommand("server survival")),
                new DialogActionButton("<aqua>Skyblock", clicker -> clicker.performCommand("server skyblock"))
        );
    }
}
```

```java
new WelcomeDialog().open(player);
```

Opening a dialog closes any chest menu the player has open.

## Options

| Method | Default | What it does |
| --- | --- | --- |
| `getColumns(player)` | `2` | How many buttons per row |
| `isCloseWithEscape(player)` | `true` | Let Escape close the dialog |
| `getExitButton(player)` | **Close** | The button at the bottom. Return `null` for none |
| `getConfirmButton(player)` | none | An extra button at the end that closes the dialog after it runs |
| `onClose(player)` | nothing | Runs when the dialog closes or the player leaves |

## How clicks work

* **Buttons** from `getButtons` run their action and keep the dialog open. If the button refreshes, the dialog redraws.
* The **exit** and **confirm** buttons run their action and then close the dialog.
* If a button opens another dialog or menu, the old dialog is replaced.

Refreshing a dialog keeps whatever the player typed into its inputs. Calling `open` again starts
from the inputs' initial values.

## Buttons

| Button | Does |
| --- | --- |
| [`DialogActionButton`](#dialogactionbutton) | Runs an action |
| [`DialogOpenButton`](#dialogopenbutton) | Opens another dialog or chest menu |
| [`DialogCloseButton`](#dialogclosebutton) | Closes the dialog |
| [`DialogToggleButton`](#dialogtogglebutton) | Turns a setting on or off |
| [`DialogCycleButton`](#dialogcyclebutton) | Cycles a setting through a list of options |

Every button has a label, a tooltip (shown on hover) and a width from 1 to 1024 (default `200`).
To make your own, extend `DialogButton` and override `getLabel`, plus `onClick`, `getTooltip`,
`getWidth` or `isRefresh` as needed.

### DialogActionButton

Runs an action when clicked. Pass a label, the action and any tooltip lines:

```java
new DialogActionButton("<aqua>Claim reward", clicker -> Rewards.claim(clicker), "<gray>Claim today's reward.")
```

If the dialog has [inputs](#inputs), take the `DialogResponse` too to read what the player entered:

```java
new DialogActionButton("<green>Save", (clicker, response) -> {
    String nickname = response.getText("nickname");
    boolean messages = response.getBoolean("messages");
    float distance = response.getNumber("view_distance");

    Settings.save(clicker, nickname, messages, (int) distance);
})
```

### DialogOpenButton

Opens another `DialogMenu` or a chest `Menu`:

```java
new DialogOpenButton("<green>Profile", new ProfileDialog(), "<gray>View your profile.")
new DialogOpenButton("<green>Cosmetics", new CosmeticsMenu())
```

When it opens a dialog, the tooltip also lists that dialog's buttons as a preview, followed by
*Click to open.*

### DialogCloseButton

Closes the dialog. The default label is `<red>Close`:

```java
new DialogCloseButton()
new DialogCloseButton("<red>Done")
```

It's the default exit button, so you only need it to change the label or put a close button
among the others.

### DialogToggleButton

Turns a setting on or off and redraws the dialog. The label shows a green ✔ or red ✘ in front of
the name, and the tooltip shows the status.

| Method | What it does |
| --- | --- |
| `getName(player)` | The setting's name |
| `isEnabled(player)` | Whether it's on |
| `setEnabled(player, enabled)` | Save the new value |
| `getDescription(player)` | Optional tooltip lines above the status |

```java
new DialogToggleButton() {
    @Override
    public String getName(Player player) {
        return "Fly";
    }

    @Override
    public boolean isEnabled(Player player) {
        return player.getAllowFlight();
    }

    @Override
    public void setEnabled(Player player, boolean enabled) {
        player.setAllowFlight(enabled);
    }

    @Override
    public List<String> getDescription(Player player) {
        return List.of("<gray>Fly around the lobby.");
    }
}
```

### DialogCycleButton

Moves a setting to the next option on each click, wrapping back to the first, and redraws the
dialog. The label shows `⇄ Name: Selected`, and the tooltip lists every option with the selected
one in green.

| Method | What it does |
| --- | --- |
| `getName(player)` | The setting's name |
| `getOptions(player)` | Every option, in order |
| `getSelected(player)` | The current option |
| `setSelected(player, option)` | Save the new option |
| `getDisplay(option)` | How to show an option. Defaults to `toString()` |
| `getDescription(player)` | Optional tooltip lines above the list |

```java
new DialogCycleButton<Difficulty>() {
    @Override
    public String getName(Player player) {
        return "Difficulty";
    }

    @Override
    public List<Difficulty> getOptions(Player player) {
        return List.of(Difficulty.EASY, Difficulty.NORMAL, Difficulty.HARD);
    }

    @Override
    public Difficulty getSelected(Player player) {
        return Settings.getDifficulty(player);
    }

    @Override
    public void setSelected(Player player, Difficulty difficulty) {
        Settings.setDifficulty(player, difficulty);
    }

    @Override
    public String getDisplay(Difficulty difficulty) {
        return difficulty.name().charAt(0) + difficulty.name().substring(1).toLowerCase(); // "Easy"
    }
}
```

## Inputs

| Input | Value | Looks like |
| --- | --- | --- |
| [`DialogTextInput`](#dialogtextinput) | `String` | A text field |
| [`DialogToggleInput`](#dialogtoggleinput) | `Boolean` | A checkbox |
| [`DialogSliderInput`](#dialogsliderinput) | `Float` | A slider |
| [`DialogOptionsInput`](#dialogoptionsinput) | `String` (the option's id) | A button that cycles through options |

Every input takes a **key** in its constructor. Use letters, numbers and `_` only. You use the key
to read the value from a `DialogResponse`.

Every input has these methods:

| Method | Default | What it does |
| --- | --- | --- |
| `getLabel(player)` | required | The text shown with the input |
| `getInitial(player)` | depends on the input | The starting value |
| `getWidth(player)` | `200` | Width, from 1 to 1024 |
| `onChange(player, value)` | nothing | Runs when the value changes |
| `isRefresh(player)` | `false` | Redraw the dialog after the value changes |

{% hint style="info" %}
The client doesn't tell the server when an input changes. Kiban reads every input when the
player clicks **any** button, then runs `onChange` for each value that changed, **before** that
button's own action.
{% endhint %}

There are two ways to handle input values. Use whichever fits:

* **Save as you go**: put the saving code in each input's `onChange`. Any button click saves everything.
* **Save on one button**: leave `onChange` empty and read the values from the `DialogResponse` in a save button.

### DialogTextInput

A text field. Initial value: empty.

| Method | Default | What it does |
| --- | --- | --- |
| `getMaxLength(player)` | `32` | The most characters allowed |
| `getMaxLines(player)` | `1` | Above 1 makes a multi-line text box |

```java
new DialogTextInput("nickname") {
    @Override
    public String getLabel(Player player) {
        return "Nickname";
    }

    @Override
    public String getInitial(Player player) {
        return Settings.getNickname(player);
    }

    @Override
    public int getMaxLength(Player player) {
        return 16;
    }

    @Override
    public void onChange(Player player, String value) {
        Settings.setNickname(player, value);
    }
}
```

A multi-line box for a bio:

```java
new DialogTextInput("bio") {
    @Override
    public String getLabel(Player player) {
        return "About you";
    }

    @Override
    public int getMaxLength(Player player) {
        return 256;
    }

    @Override
    public int getMaxLines(Player player) {
        return 4;
    }

    @Override
    public int getWidth(Player player) {
        return 300;
    }
}
```

### DialogToggleInput

A checkbox. Initial value: `false`.

```java
new DialogToggleInput("messages") {
    @Override
    public String getLabel(Player player) {
        return "Allow private messages";
    }

    @Override
    public Boolean getInitial(Player player) {
        return Settings.isMessages(player);
    }

    @Override
    public void onChange(Player player, Boolean value) {
        Settings.setMessages(player, value);
    }
}
```

### DialogSliderInput

A slider between a minimum and a maximum. Initial value: the minimum.

| Method | Default | What it does |
| --- | --- | --- |
| `getMin(player)` | required | The lowest value |
| `getMax(player)` | required | The highest value |
| `getStep(player)` | `1` | How far one notch moves |
| `getFormat(player)` | `options.generic_value` | The translation key for the label, which shows *Label: value* |

```java
new DialogSliderInput("view_distance") {
    @Override
    public String getLabel(Player player) {
        return "View distance";
    }

    @Override
    public float getMin(Player player) {
        return 2;
    }

    @Override
    public float getMax(Player player) {
        return 16;
    }

    @Override
    public Float getInitial(Player player) {
        return (float) Settings.getViewDistance(player);
    }

    @Override
    public void onChange(Player player, Float value) {
        Settings.setViewDistance(player, value.intValue());
    }
}
```

### DialogOptionsInput

A button that cycles through a fixed set of options, like a dropdown. `getOptions` maps each
option's id to its label. Use a `LinkedHashMap` so the order stays the same. The value is the
selected id. Initial value: the first option.

```java
new DialogOptionsInput("language") {
    @Override
    public String getLabel(Player player) {
        return "Language";
    }

    @Override
    public Map<String, String> getOptions(Player player) {
        Map<String, String> options = new LinkedHashMap<>();
        options.put("en", "English");
        options.put("es", "Español");
        options.put("fr", "Français");
        return options;
    }

    @Override
    public String getInitial(Player player) {
        return Settings.getLanguage(player); // "en", "es" or "fr"
    }

    @Override
    public void onChange(Player player, String value) {
        Settings.setLanguage(player, value);
    }
}
```

### Reading values

`DialogResponse` has these methods:

| Method | Returns |
| --- | --- |
| `getText(key)` | The text, or `null` |
| `getBoolean(key)` | The toggle, or `false` |
| `getNumber(key)` | The slider value, or `0` |
| `has(key)` | Whether the response contains the key |

Use `getText` for both text fields and options inputs.

## Full example

A settings dialog that uses every input and button type:

```java
public class SettingsDialog extends DialogMenu {

    @Override
    public String getTitle(Player player) {
        return "<gold>Settings";
    }

    @Override
    public List<String> getBody(Player player) {
        return List.of("<gray>Change how the server behaves for you.");
    }

    @Override
    public List<DialogInput<?>> getInputs(Player player) {
        return List.of(
                new DialogTextInput("nickname") {
                    public String getLabel(Player player) { return "Nickname"; }
                    public String getInitial(Player player) { return Settings.getNickname(player); }
                    public int getMaxLength(Player player) { return 16; }
                    public void onChange(Player player, String value) { Settings.setNickname(player, value); }
                },
                new DialogToggleInput("messages") {
                    public String getLabel(Player player) { return "Private messages"; }
                    public Boolean getInitial(Player player) { return Settings.isMessages(player); }
                    public void onChange(Player player, Boolean value) { Settings.setMessages(player, value); }
                },
                new DialogSliderInput("view_distance") {
                    public String getLabel(Player player) { return "View distance"; }
                    public float getMin(Player player) { return 2; }
                    public float getMax(Player player) { return 16; }
                    public Float getInitial(Player player) { return (float) Settings.getViewDistance(player); }
                    public void onChange(Player player, Float value) { Settings.setViewDistance(player, value.intValue()); }
                },
                new DialogOptionsInput("language") {
                    public String getLabel(Player player) { return "Language"; }
                    public Map<String, String> getOptions(Player player) {
                        Map<String, String> options = new LinkedHashMap<>();
                        options.put("en", "English");
                        options.put("es", "Español");
                        return options;
                    }
                    public String getInitial(Player player) { return Settings.getLanguage(player); }
                    public void onChange(Player player, String value) { Settings.setLanguage(player, value); }
                }
        );
    }

    @Override
    public List<DialogButton> getButtons(Player player) {
        return List.of(
                new DialogToggleButton() {
                    public String getName(Player player) { return "Fly"; }
                    public boolean isEnabled(Player player) { return player.getAllowFlight(); }
                    public void setEnabled(Player player, boolean enabled) { player.setAllowFlight(enabled); }
                    public List<String> getDescription(Player player) { return List.of("<gray>Fly around the lobby."); }
                },
                new DialogCycleButton<GameMode>() {
                    public String getName(Player player) { return "Game mode"; }
                    public List<GameMode> getOptions(Player player) { return List.of(GameMode.SURVIVAL, GameMode.ADVENTURE); }
                    public GameMode getSelected(Player player) { return player.getGameMode(); }
                    public void setSelected(Player player, GameMode mode) { player.setGameMode(mode); }
                },
                new DialogActionButton("<aqua>Reset stats", (Player clicker) ->
                        new ConfirmDialog("<red>Reset your stats?", Stats::reset)
                                .withBody("<gray>This cannot be undone.")
                                .withBack(this)
                                .open(clicker),
                        "<gray>Wipe your kills and deaths."),
                new DialogOpenButton("<green>Profile", new ProfileDialog(), "<gray>View your profile."),
                new DialogOpenButton("<green>Cosmetics", new CosmeticsMenu())
        );
    }

    @Override
    public DialogButton getExitButton(Player player) {
        return new DialogCloseButton("<red>Done");
    }
}
```

## Ready-made dialogs

### ConfirmDialog

A yes/no dialog with **Confirm** and **Cancel**. The action only runs on confirm.

```java
new ConfirmDialog("<red>Reset your stats?", Stats::reset)
        .withBody("<gray>This cannot be undone.")
        .open(player);
```

`withBack` reopens a dialog or chest menu after either button. Without it, the dialog just closes.

```java
new ConfirmDialog("<red>Leave your party?", Party::leave)
        .withBack(new PartyMenu())
        .open(player);
```

### TextInputDialog

Asks for one line of text. It's a cleaner alternative to a [chat prompt](../../utilities/prompts.md).

| Method | Default | What it does |
| --- | --- | --- |
| `getTitle(player)` | required | The title |
| `getLabel(player)` | required | The text field's label |
| `onConfirm(player, text)` | required | Runs with the trimmed text on **Confirm** |
| `onCancel(player)` | nothing | Runs on **Cancel** |
| `getInitial(player)` | empty | Starting text |
| `getMaxLength(player)` | `32` | The most characters allowed |
| `getMaxLines(player)` | `1` | Lines in the text box |
| `getWidth(player)` | `300` | Width of the text field |

```java
new TextInputDialog() {
    @Override
    public String getTitle(Player player) {
        return "<gold>Rename your pet";
    }

    @Override
    public String getLabel(Player player) {
        return "New name";
    }

    @Override
    public String getInitial(Player player) {
        return Pets.getName(player);
    }

    @Override
    public void onConfirm(Player player, String text) {
        Pets.rename(player, text);
    }
}.open(player);
```

## Other methods

| Method | What it does |
| --- | --- |
| `open(player)` | Show the dialog from scratch |
| `update(player)` | Redraw it if it's open, keeping the player's input |
| `close(player)` | Close it |
| `isOpen(player)` | Whether this dialog is the one the player has open |
