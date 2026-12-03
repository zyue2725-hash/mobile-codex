package dev.mobilecodex.app.core;

import java.util.Map;

/** Translation is explicit at UI/error construction sites; never applied to file or model content. */
public final class Texts {
    private record Catalog(String language, Map<String, String> english,
                           Map<String, String> source, Map<String, String> chinese) {}
    private static volatile Catalog catalog = new Catalog("ko", Map.of(), Map.of(), Map.of());
    private Texts() {}

    /** Backwards-compatible entry point for callers that only select Korean or English. */
    public static void configure(boolean korean, Map<String, String> english) {
        configure(korean ? "ko" : "en", english, Map.of());
    }

    public static void configure(String language, Map<String, String> english,
                                 Map<String, String> chinese) {
        var reverse = new java.util.HashMap<String, String>();
        english.forEach((key, value) -> reverse.putIfAbsent(value, key));
        catalog = new Catalog(language, Map.copyOf(english), Map.copyOf(reverse), Map.copyOf(chinese));
    }

    public static String t(String text) {
        if (text == null) return null;
        Catalog c = catalog;
        return switch (c.language) {
            case "ko" -> c.source.getOrDefault(text, text);
            case "zh-Hans" -> c.chinese.getOrDefault(text, c.english.getOrDefault(text, text));
            default -> c.english.getOrDefault(text, text);
        };
    }
}
