package daamky.ua.api.module.impl.misc.basefinder;



public final class BaseFinderChat {
    private static String last = "";
    private static long lastAt;

    private BaseFinderChat() {
    }

    public static void push(String text) {
        if (text == null) {
            return;
        }
        last = text;
        lastAt = System.currentTimeMillis();
    }

    public static boolean hit(String phrase, long windowMs) {
        if (phrase == null || phrase.isBlank()) {
            return false;
        }
        if (System.currentTimeMillis() - lastAt > windowMs) {
            return false;
        }
        return last.toLowerCase().contains(phrase.trim().toLowerCase());
    }
}

