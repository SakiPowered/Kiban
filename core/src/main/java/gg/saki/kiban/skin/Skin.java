package gg.saki.kiban.skin;

import lombok.Data;
import lombok.RequiredArgsConstructor;

/**
 * @author ROH0N
 */
@Data
@RequiredArgsConstructor
public class Skin {

    private final String username;
    private final String skinTexture;
    private final String skinSignature;
    private String displayName = null;
}
