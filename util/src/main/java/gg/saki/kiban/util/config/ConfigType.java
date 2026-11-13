package gg.saki.kiban.util.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author ROH0N
 */
@AllArgsConstructor
@Getter
public enum ConfigType {

    JSON(".json"),
    YML(".yml");

    private final String format;
}
