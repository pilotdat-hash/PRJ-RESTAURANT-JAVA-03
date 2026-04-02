package util;

public class InputValidator {
    public static boolean isEmpty(String... inputs) {
        for (String s : inputs) {
            if (s == null || s.trim().isEmpty()) return true;
        }
        return false;
    }
}