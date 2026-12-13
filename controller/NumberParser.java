package controller;

/** Parses numbers entered in forms, allowing commas only as thousands separators. */
final class NumberParser {
    private static final String PLAIN_NUMBER = "[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?";
    private static final String GROUPED_NUMBER = "[+-]?\\d{1,3}(?:,\\d{3})+(?:\\.\\d*)?(?:[eE][+-]?\\d+)?";

    private NumberParser() {}

    static int quantity(String text) {
        try {
            String value = normalize(text);
            if (!value.matches("[+-]?\\d+")) {
                throw new NumberFormatException();
            }
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number.", e);
        }
    }

    static double price(String text) {
        return number(text, "Price");
    }

    static double money(String text, String label) {
        return text == null || text.isBlank() ? 0 : number(text, label);
    }

    static double positiveNumber(String text, String label) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        double value = number(text, label);
        if (value <= 0) {
            throw new IllegalArgumentException(label + " must be greater than zero.");
        }
        return value;
    }

    private static double number(String text, String label) {
        try {
            String value = normalize(text);
            double parsed = Double.parseDouble(value);
            if (!Double.isFinite(parsed)) {
                throw new NumberFormatException();
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a valid number.", e);
        }
    }

    private static String normalize(String text) {
        String value = text == null ? "" : text.trim();
        if (!value.matches(PLAIN_NUMBER) && !value.matches(GROUPED_NUMBER)) {
            throw new NumberFormatException("Invalid number grouping");
        }
        return value.replace(",", "");
    }
}
