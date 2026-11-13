package gg.saki.kiban.command.data.command;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author ROH0N
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Command {
    String[] names();
    boolean async() default false;
    boolean hidden() default false;
    boolean disabled() default false;
    String permission() default "";
    String description() default "";
}
