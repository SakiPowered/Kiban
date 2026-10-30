package gg.saki.kiban.command.processor;

public interface Processor<T, R> {

    R process(T type);
}
