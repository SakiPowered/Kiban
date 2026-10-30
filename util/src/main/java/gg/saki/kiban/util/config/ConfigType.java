package gg.saki.kiban.util.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ConfigType {

    JSON(".json"),
    YML(".yml");

    private String format;
}
