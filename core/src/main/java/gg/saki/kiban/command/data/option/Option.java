package gg.saki.kiban.command.data.option;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.regex.Pattern;

/**
 * @author ROH0N
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface Option {

    String[] value();

    boolean defaultValue() default false;

    String description() default "";

    String permission() default "";

    Pattern FLAG_PATTERN = Pattern.compile("(-)([a-zA-Z])([\\w]*)?");
}
