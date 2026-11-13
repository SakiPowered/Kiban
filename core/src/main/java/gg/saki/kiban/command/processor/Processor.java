package gg.saki.kiban.command.processor;

/**
 * @author ROH0N
 */
public interface Processor<T, R> {

    R process(T type);
}
