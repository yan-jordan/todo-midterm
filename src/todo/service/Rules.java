package todo.service;

final class Rules {
    static String text(String raw, int max) {
        String s = raw.strip();
        if (s.isEmpty() || s.codePointCount(0, s.length()) > max)
            throw new IllegalArgumentException("طول متن باید بین ۱ و " + max + " باشد");
        return s;
    }

    static IllegalArgumentException missing() {
        return new IllegalArgumentException("مورد یافت نشد");
    }
}
