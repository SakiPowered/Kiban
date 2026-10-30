package gg.saki.kiban.menu.dialog;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Getter
@RequiredArgsConstructor
public final class OpenDialog {

    private final DialogMenu menu;
    private final int session;
    private final List<DialogButton> buttons;
    private final DialogButton exitButton;
    private final DialogButton confirmButton;
}
