package relieflink.util;

/**
 * Supporting utility class for validating numerical and household parameters.
 */
public final class ValidationUtil {

    private ValidationUtil() {}

    /**
     * Checks if an integer is strictly positive.
     */
    public static boolean isPositive(int value) {
        return value > 0;
    }

    /**
     * Validates that household member count is within a reasonable range (1 to 50).
     */
    public static boolean isMemberCountValid(int value) {
        return value >= 1 && value <= 50;
    }

    /**
     * Checks whether a string consists entirely of numeric digits.
     */
    public static boolean isNumeric(String value) {
        return value != null && value.matches("\\d+");
    }
}
