package gg.saki.kiban.command.data.parameter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author ROH0N
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface Parameter {

    String name();

    boolean wildcard() default false;

    String defaultValue() default "";

    String[] tabCompleteFlags() default {};
}
