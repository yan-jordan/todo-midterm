package todo.model;

public enum Priority {
    LOW("کم"), MEDIUM("متوسط"), HIGH("زیاد");

    public final String label;
    Priority(String label) { this.label = label; }

    public static Priority parse(String input) {
        for (Priority p : values())
            if (p.label.equals(input) || p.name().equalsIgnoreCase(input)) return p;
        throw new IllegalArgumentException("اولویت نامعتبر است");
    }
}
