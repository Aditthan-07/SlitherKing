import java.util.Objects;

/** Lightweight assertion helpers for headless Java unit tests. */
public final class TestAssert {
    private TestAssert() {}

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Expected true: " + message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError("Expected false: " + message);
        }
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    public static void assertNotNull(Object value, String message) {
        if (value == null) {
            throw new AssertionError("Expected non-null: " + message);
        }
    }

    public static void assertNull(Object value, String message) {
        if (value != null) {
            throw new AssertionError("Expected null: " + message + " (got=" + value + ")");
        }
    }

    public static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                return;
            }
            throw new AssertionError(message + " (threw " + ex.getClass().getName() + " instead of " + expectedType.getName() + ")", ex);
        }
        throw new AssertionError(message + " (expected " + expectedType.getName() + " but nothing was thrown)");
    }
}
