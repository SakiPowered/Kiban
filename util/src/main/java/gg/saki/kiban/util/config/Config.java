package gg.saki.kiban.util.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.io.File;

/**
 * @author ROH0N
 */
@Data
@RequiredArgsConstructor
public class Config {

    private final ConfigType type;

    @JsonIgnore
    private transient File file = null;
}
