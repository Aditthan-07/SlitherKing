/** Entrypoint running all headless SlitherKing unit tests. */
public final class SlitherKingTestSuite {
    private SlitherKingTestSuite() {}

    public static void main(String[] args) {
        int passed = 0;
        passed += CoreLogicTest.runAll();
        passed += ManagersTest.runAll();
        System.out.println("SlitherKing headless test suite passed: " + passed + " test groups.");
    }
}
