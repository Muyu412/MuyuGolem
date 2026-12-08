package dev.muyu.golem.client.utils;

public class NumberUtils {
    /**
     * Converts a Roman numeral string into an integer.
     *
     * @param s the Roman numeral string (case-insensitive)
     * @return the integer value
     * @throws IllegalArgumentException if the input is null, empty, or contains invalid characters
     */
    public static int romanToInt(String s) {
        if (s == null || s.isEmpty()) {
            throw new IllegalArgumentException("Input string cannot be null or empty");
        }

        int total = 0;
        int n = s.length();

        for (int i = 0; i < n; i++) {
            int current = getRomanValue(s.charAt(i));

            if (i + 1 < n && current < getRomanValue(s.charAt(i + 1))) {
                total -= current;
            } else {
                total += current;
            }
        }

        return total;
    }

    private static int getRomanValue(char c) {
        switch (Character.toUpperCase(c)) {
            case 'I': return 1;
            case 'V': return 5;
            case 'X': return 10;
            case 'L': return 50;
            case 'C': return 100;
            case 'D': return 500;
            case 'M': return 1000;
            default:
                throw new IllegalArgumentException("Invalid Roman numeral character: " + c);
        }
    }

    public static Integer parseIntOrNull(String str) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public static Double parseDoubleOrNull(String str) {
        try {
            return Double.parseDouble(str);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}