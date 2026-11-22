# Dialogs

Uses the native dialog screen (1.21.6+).

A dialog has a title, an optional body, inputs, buttons, and optional exit and confirm buttons.
Return `null` from `getExitButton` to remove the default Close button.

**Buttons** apply as soon as they are clicked:

| Button | Does |
| --- | --- |
| `DialogActionButton` | Runs an action, optionally reading the input values from the `DialogResponse` |
| `DialogOpenButton` | Opens another `DialogMenu` (and lists its buttons in the tooltip) or inventory `Menu` |
| `DialogCloseButton` | Closes the dialog |
| `DialogToggleButton` | Flips a setting on/off and refreshes the dialog |
| `DialogCycleButton<T>` | Cycles a setting through a list of options and refreshes the dialog |

**Inputs** are read when the player clicks any button. The client does not tell the server when an input changes, so each input's `onChange` fires on the next button click, before that button's `onClick`.
Refreshing the dialog keeps what the player entered, while `open` starts from `getInitial` again.

| Input | Value | Options |
| --- | --- | --- |
| `DialogTextInput` | `String` | `getMaxLength`, `getMaxLines` |
| `DialogToggleInput` | `Boolean` | |
| `DialogSliderInput` | `Float` | `getMin`, `getMax`, `getStep`, `getFormat` |
| `DialogOptionsInput` | `String` (option id) | `getOptions` (id → label, use a `LinkedHashMap`) |

Every input also has `getLabel`, `getInitial`, `getWidth`, `onChange` and `isRefresh` (redraw the dialog when its value changes).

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
                new DialogActionButton("<yellow>Print values", (clicker, response) ->
                        clicker.sendMessage("Nickname: " + response.getText("nickname")
                                + ", messages: " + response.getBoolean("messages")
                                + ", view distance: " + response.getNumber("view_distance"))),
                new DialogOpenButton("<green>Profile", new ProfileDialog(), "<gray>View your profile."),
                new DialogOpenButton("<green>Cosmetics", new CosmeticsMenu())
        );
    }

    @Override
    public DialogButton getExitButton(Player player) {
        return new DialogCloseButton("<red>Done"); // or null for no exit button
    }

    @Override
    public int getColumns(Player player) {
        return 2;
    }
}
```

Ready-made dialogs:

```java
new ConfirmDialog("<red>Reset your stats?", Stats::reset)
        .withBody("<gray>This cannot be undone.")
        .withBack(new SettingsDialog()) // reopened after confirm or cancel, otherwise the dialog closes
        .open(player);

new TextInputDialog() {
    public String getTitle(Player player) { return "<gold>Rename"; }
    public String getLabel(Player player) { return "New name"; }
    public void onConfirm(Player player, String text) { Pets.rename(player, text); }
}.open(player);
```
