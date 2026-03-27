package util;

public class PinUtil {
    public static boolean valid(String pin) {
        return pin.matches("\\d{4}");
    }
}