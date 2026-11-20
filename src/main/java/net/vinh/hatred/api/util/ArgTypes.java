package net.vinh.hatred.api.util;

public final class ArgTypes {
    public static final ArgType<Byte> BYTE = ofClass(Byte.class);
    public static final ArgType<Short> SHORT = ofClass(Short.class);
    public static final ArgType<Integer> INTEGER = ofClass(Integer.class);
    public static final ArgType<Long> LONG = ofClass(Long.class);
    public static final ArgType<Float> FLOAT = ofClass(Float.class);
    public static final ArgType<Double> DOUBLE = ofClass(Double.class);
    public static final ArgType<Boolean> BOOLEAN = ofClass(Boolean.class);
    public static final ArgType<Character> CHAR = ofClass(Character.class);
    public static final ArgType<String> STRING = ofClass(String.class);

    public static <T> ArgType<T> ofClass(Class<T> type) {
        return new ClassArgType<>(type);
    }

    public static <T> ListArgType<T> ofList(Class<T> elementType) {
        return new ListArgType<>(ofClass(elementType));
    }
}
